-- =====================================================================
--  V2 : les mouvements de stock doivent mettre à jour la table stock.   [version 3 – sans ON CONFLICT]
--
--  Constat (base du VPS) : le trigger trg_mouvement_stock_appliquer et l'index unique de la table stock
--  sont absents. Les mouvements sont créés mais le stock ne bouge pas.
--
--  Ce script :
--   0. fusionne les doublons de stock et crée l'index unique article / dépôt / emplacement ;
--   1. recrée la fonction du trigger SANS « ON CONFLICT » (UPDATE puis INSERT si la ligne n'existe pas) ;
--   2. recrée le trigger ;
--   3. si le trigger manquait ou était désactivé, recalcule la table stock à partir des mouvements.
-- =====================================================================

SET search_path = pieces_auto, public;

-- ---------------------------------------------------------------------
-- 0. Doublons + index unique
-- ---------------------------------------------------------------------
WITH groupes AS (
    SELECT min(id) AS garde, article_id, depot_id, COALESCE(emplacement_id, 0) AS empl,
           sum(quantite) AS qte, sum(quantite_reservee) AS reservee,
           max(stock_min) AS smin, max(stock_max) AS smax
      FROM pieces_auto.stock
     GROUP BY article_id, depot_id, COALESCE(emplacement_id, 0)
    HAVING count(*) > 1
)
UPDATE pieces_auto.stock s
   SET quantite = g.qte, quantite_reservee = g.reservee,
       stock_min = COALESCE(s.stock_min, g.smin), stock_max = COALESCE(s.stock_max, g.smax)
  FROM groupes g
 WHERE s.id = g.garde;

DELETE FROM pieces_auto.stock s
 USING pieces_auto.stock d
 WHERE s.article_id = d.article_id
   AND s.depot_id   = d.depot_id
   AND COALESCE(s.emplacement_id, 0) = COALESCE(d.emplacement_id, 0)
   AND s.id > d.id;

CREATE UNIQUE INDEX IF NOT EXISTS ux_stock_article_depot_emplacement
    ON pieces_auto.stock (article_id, depot_id, COALESCE(emplacement_id, 0));

-- ---------------------------------------------------------------------
-- 1. Fonction du trigger (indépendante de la présence de l'index)
-- ---------------------------------------------------------------------
CREATE OR REPLACE FUNCTION pieces_auto.fn_appliquer_mouvement_stock() RETURNS trigger AS $$
DECLARE
    v_qte_totale NUMERIC(12,3);
BEGIN
    IF NEW.type = 'ENTREE_ACHAT' THEN
        SELECT COALESCE(SUM(quantite), 0) INTO v_qte_totale FROM stock WHERE article_id = NEW.article_id;
        UPDATE article
           SET cump = CASE WHEN v_qte_totale + NEW.quantite > 0
                           THEN round((GREATEST(v_qte_totale, 0) * cump + NEW.quantite * NEW.cout_unitaire)
                                      / (GREATEST(v_qte_totale, 0) + NEW.quantite), 2)
                           ELSE NEW.cout_unitaire END
         WHERE id = NEW.article_id;
    END IF;

    UPDATE stock
       SET quantite = quantite + NEW.quantite
     WHERE article_id = NEW.article_id
       AND depot_id   = NEW.depot_id
       AND emplacement_id IS NOT DISTINCT FROM NEW.emplacement_id;

    IF NOT FOUND THEN
        INSERT INTO stock (article_id, depot_id, emplacement_id, quantite)
        VALUES (NEW.article_id, NEW.depot_id, NEW.emplacement_id, NEW.quantite);
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql SET search_path = pieces_auto, public;

-- ---------------------------------------------------------------------
-- 2 et 3. Trigger + recalcul éventuel
-- ---------------------------------------------------------------------
DO $$
DECLARE
    v_a_resynchroniser BOOLEAN;
BEGIN
    SELECT NOT EXISTS (
        SELECT 1
          FROM pg_trigger t
          JOIN pg_class c     ON c.oid = t.tgrelid
          JOIN pg_namespace n ON n.oid = c.relnamespace
         WHERE n.nspname = 'pieces_auto'
           AND c.relname = 'mouvement_stock'
           AND t.tgname  = 'trg_mouvement_stock_appliquer'
           AND t.tgenabled <> 'D')
      INTO v_a_resynchroniser;

    DROP TRIGGER IF EXISTS trg_mouvement_stock_appliquer ON pieces_auto.mouvement_stock;
    CREATE TRIGGER trg_mouvement_stock_appliquer AFTER INSERT ON pieces_auto.mouvement_stock
        FOR EACH ROW EXECUTE FUNCTION pieces_auto.fn_appliquer_mouvement_stock();

    IF v_a_resynchroniser THEN
        RAISE NOTICE 'Trigger absent ou désactivé : recalcul de la table stock depuis les mouvements.';

        -- Lignes de stock manquantes (sans ON CONFLICT)
        INSERT INTO pieces_auto.stock (article_id, depot_id, emplacement_id, quantite)
        SELECT m.article_id, m.depot_id, m.emplacement_id, 0
          FROM pieces_auto.mouvement_stock m
         WHERE NOT EXISTS (SELECT 1 FROM pieces_auto.stock s
                            WHERE s.article_id = m.article_id
                              AND s.depot_id   = m.depot_id
                              AND s.emplacement_id IS NOT DISTINCT FROM m.emplacement_id)
         GROUP BY m.article_id, m.depot_id, m.emplacement_id;

        -- Quantité = somme des mouvements
        UPDATE pieces_auto.stock s
           SET quantite = COALESCE(t.total, 0)
          FROM (SELECT s2.id, SUM(m.quantite) AS total
                  FROM pieces_auto.stock s2
                  LEFT JOIN pieces_auto.mouvement_stock m
                         ON m.article_id = s2.article_id
                        AND m.depot_id   = s2.depot_id
                        AND m.emplacement_id IS NOT DISTINCT FROM s2.emplacement_id
                 GROUP BY s2.id) t
         WHERE t.id = s.id
           AND s.quantite IS DISTINCT FROM COALESCE(t.total, 0);
    END IF;
END $$;
