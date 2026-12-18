-- =====================================================================
--  Base de données : Gestion des magasins de pièces automobiles (Côte d'Ivoire)
--  SGBD           : PostgreSQL 13 ou plus (compatible 13, 14, 15, 16)
--  Schéma         : pieces_auto
--  Contenu        : 44 tables, contraintes, index, triggers, vues, données de base
--
--  Exécuté automatiquement par Flyway au démarrage (le schéma est créé par Flyway).
--  Utilisation manuelle :
--    createdb -U postgres gestion_pieces
--    psql -U postgres -d gestion_pieces -f creation_bd_pieces_auto.sql
-- =====================================================================


CREATE EXTENSION IF NOT EXISTS pg_trgm;      -- recherche approchée sur les références / désignations

SET search_path TO pieces_auto, public;

-- =====================================================================
-- 1. RÉFÉRENTIEL ET SÉCURITÉ
-- =====================================================================

CREATE TABLE devise (
    code            CHAR(3)        PRIMARY KEY,
    libelle         VARCHAR(40)    NOT NULL,
    taux_vers_xof   NUMERIC(15,6)  NOT NULL CHECK (taux_vers_xof > 0),
    date_taux       DATE           NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE societe (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    raison_sociale  VARCHAR(150)   NOT NULL,
    ncc             VARCHAR(20)    NOT NULL UNIQUE,
    rccm            VARCHAR(30),
    regime_fiscal   VARCHAR(20)    NOT NULL CHECK (regime_fiscal IN ('RNI','RSI','RME','TEE','AUTRE')),
    adresse         VARCHAR(255),
    telephone       VARCHAR(20),
    email           VARCHAR(120),
    logo            VARCHAR(255),
    devise_defaut   CHAR(3)        NOT NULL DEFAULT 'XOF' REFERENCES devise(code)
);

CREATE TABLE magasin (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    societe_id      BIGINT         NOT NULL REFERENCES societe(id),
    code            VARCHAR(10)    NOT NULL UNIQUE,
    nom             VARCHAR(100)   NOT NULL,
    ville           VARCHAR(60)    NOT NULL,
    commune         VARCHAR(60),
    adresse         VARCHAR(255),
    telephone       VARCHAR(20),
    actif           BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE depot (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    magasin_id      BIGINT         NOT NULL REFERENCES magasin(id),
    code            VARCHAR(10)    NOT NULL UNIQUE,
    nom             VARCHAR(100)   NOT NULL,
    type            VARCHAR(10)    NOT NULL CHECK (type IN ('VENTE','RESERVE','TRANSIT','REBUT')),
    actif           BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE emplacement (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    depot_id        BIGINT         NOT NULL REFERENCES depot(id),
    code            VARCHAR(20)    NOT NULL,
    allee           VARCHAR(10),
    rayon           VARCHAR(10),
    etagere         VARCHAR(10),
    code_barre      VARCHAR(50)    UNIQUE,
    UNIQUE (depot_id, code)
);

CREATE TABLE utilisateur (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom                 VARCHAR(80)    NOT NULL,
    prenom              VARCHAR(80),
    login               VARCHAR(50)    NOT NULL UNIQUE,
    mot_de_passe_hash   VARCHAR(255)   NOT NULL,             -- bcrypt, jamais en clair
    telephone           VARCHAR(20),
    magasin_id          BIGINT         REFERENCES magasin(id),
    plafond_remise_pct  NUMERIC(5,2)   NOT NULL DEFAULT 0 CHECK (plafond_remise_pct BETWEEN 0 AND 100),
    actif               BOOLEAN        NOT NULL DEFAULT TRUE,
    derniere_connexion  TIMESTAMPTZ
);

CREATE TABLE role (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(30)    NOT NULL UNIQUE,
    libelle         VARCHAR(80)    NOT NULL,
    permissions     JSONB          NOT NULL DEFAULT '[]'::jsonb
);

CREATE TABLE utilisateur_role (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    utilisateur_id  BIGINT         NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
    role_id         BIGINT         NOT NULL REFERENCES role(id),
    magasin_id      BIGINT         REFERENCES magasin(id)      -- NULL = tous les magasins
);
CREATE UNIQUE INDEX ux_utilisateur_role ON utilisateur_role (utilisateur_id, role_id, COALESCE(magasin_id, 0));

CREATE TABLE taxe (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(10)    NOT NULL UNIQUE,
    libelle         VARCHAR(60)    NOT NULL,
    taux            NUMERIC(5,2)   NOT NULL CHECK (taux BETWEEN 0 AND 100),
    actif           BOOLEAN        NOT NULL DEFAULT TRUE
);

-- =====================================================================
-- 2. CATALOGUE ET VÉHICULES
-- =====================================================================

CREATE TABLE famille (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    parent_id         BIGINT         REFERENCES famille(id),
    code              VARCHAR(20)    NOT NULL UNIQUE,
    libelle           VARCHAR(100)   NOT NULL,
    taux_marge_cible  NUMERIC(5,2)
);

CREATE TABLE marque_piece (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom             VARCHAR(80)    NOT NULL UNIQUE,
    pays            VARCHAR(40),
    type            VARCHAR(15)    NOT NULL CHECK (type IN ('ORIGINE','EQUIPEMENTIER','ADAPTABLE'))
);

CREATE TABLE article (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reference_interne  VARCHAR(30)    NOT NULL UNIQUE,
    designation        VARCHAR(200)   NOT NULL,
    famille_id         BIGINT         NOT NULL REFERENCES famille(id),
    marque_piece_id    BIGINT         REFERENCES marque_piece(id),
    etat               VARCHAR(15)    NOT NULL DEFAULT 'NEUF_ORIGINE'
                       CHECK (etat IN ('NEUF_ORIGINE','NEUF_ADAPTABLE','OCCASION','RECONDITIONNE')),
    unite              VARCHAR(10)    NOT NULL DEFAULT 'PIECE',
    code_barre         VARCHAR(50)    UNIQUE,
    cump               NUMERIC(15,2)  NOT NULL DEFAULT 0 CHECK (cump >= 0),
    prix_plancher      NUMERIC(15,2)  CHECK (prix_plancher >= 0),
    taxe_id            BIGINT         REFERENCES taxe(id),
    poids_kg           NUMERIC(10,3),
    garantie_mois      INT            CHECK (garantie_mois >= 0),
    suivi_serie        BOOLEAN        NOT NULL DEFAULT FALSE,
    photo              VARCHAR(255),
    actif              BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE reference_article (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id            BIGINT        NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    type                  VARCHAR(12)   NOT NULL CHECK (type IN ('OEM','EQUIVALENTE','FOURNISSEUR')),
    reference             VARCHAR(50)   NOT NULL,
    -- RG10 : référence sans espace, tiret ni point, en majuscules (ex. 04465-0K090 -> 044650K090)
    reference_normalisee  VARCHAR(50)   GENERATED ALWAYS AS
                          (upper(regexp_replace(reference, '[^A-Za-z0-9]', '', 'g'))) STORED,
    marque_piece_id       BIGINT        REFERENCES marque_piece(id),
    UNIQUE (article_id, type, reference)
);

CREATE TABLE categorie_prix (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                VARCHAR(20)    NOT NULL UNIQUE,
    libelle             VARCHAR(60)    NOT NULL,
    coefficient_defaut  NUMERIC(6,3)
);

CREATE TABLE prix_article (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id         BIGINT         NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    categorie_prix_id  BIGINT         NOT NULL REFERENCES categorie_prix(id),
    prix_ht            NUMERIC(15,2)  NOT NULL CHECK (prix_ht >= 0),
    date_debut         DATE           NOT NULL DEFAULT CURRENT_DATE,
    date_fin           DATE,
    CHECK (date_fin IS NULL OR date_fin >= date_debut),
    UNIQUE (article_id, categorie_prix_id, date_debut)
);

CREATE TABLE marque_vehicule (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nom             VARCHAR(60)    NOT NULL UNIQUE
);

CREATE TABLE modele_vehicule (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    marque_vehicule_id  BIGINT         NOT NULL REFERENCES marque_vehicule(id),
    modele              VARCHAR(80)    NOT NULL,
    version_vehicule    VARCHAR(80),                -- ex. 1.6 VVT-i ("version" est réservé au verrouillage optimiste)
    code_moteur         VARCHAR(30),
    carburant           VARCHAR(12)    CHECK (carburant IN ('ESSENCE','DIESEL','HYBRIDE','ELECTRIQUE','GPL')),
    annee_debut         SMALLINT,
    annee_fin           SMALLINT,
    type                VARCHAR(12)    NOT NULL DEFAULT 'VL'
                        CHECK (type IN ('VL','4X4','UTILITAIRE','POIDS_LOURD','MOTO')),
    CHECK (annee_fin IS NULL OR annee_debut IS NULL OR annee_fin >= annee_debut)
);

CREATE TABLE compatibilite (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id          BIGINT         NOT NULL REFERENCES article(id) ON DELETE CASCADE,
    modele_vehicule_id  BIGINT         NOT NULL REFERENCES modele_vehicule(id) ON DELETE CASCADE,
    position            VARCHAR(30),
    remarque            VARCHAR(255)
);
CREATE UNIQUE INDEX ux_compatibilite ON compatibilite (article_id, modele_vehicule_id, COALESCE(position, ''));

-- =====================================================================
-- 3. TIERS : CLIENTS ET FOURNISSEURS
-- =====================================================================

CREATE TABLE client (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                  VARCHAR(20)    NOT NULL UNIQUE,
    type                  VARCHAR(12)    NOT NULL CHECK (type IN ('PARTICULIER','GARAGE','REVENDEUR','ENTREPRISE')),
    nom                   VARCHAR(150)   NOT NULL,
    telephone             VARCHAR(20),
    email                 VARCHAR(120),
    adresse               VARCHAR(255),
    ncc                   VARCHAR(20),
    rccm                  VARCHAR(30),
    categorie_prix_id     BIGINT         NOT NULL REFERENCES categorie_prix(id),
    plafond_credit        NUMERIC(15,2)  NOT NULL DEFAULT 0 CHECK (plafond_credit >= 0),  -- 0 = comptant
    delai_paiement_jours  INT            NOT NULL DEFAULT 0 CHECK (delai_paiement_jours >= 0),
    solde                 NUMERIC(15,2)  NOT NULL DEFAULT 0,
    bloque                BOOLEAN        NOT NULL DEFAULT FALSE
);

CREATE TABLE vehicule_client (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    client_id           BIGINT         NOT NULL REFERENCES client(id) ON DELETE CASCADE,
    modele_vehicule_id  BIGINT         REFERENCES modele_vehicule(id),
    immatriculation     VARCHAR(20),
    vin                 CHAR(17),
    annee               SMALLINT
);

CREATE TABLE fournisseur (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code                   VARCHAR(20)    NOT NULL UNIQUE,
    nom                    VARCHAR(150)   NOT NULL,
    pays                   VARCHAR(40)    NOT NULL DEFAULT 'Côte d''Ivoire',
    devise_code            CHAR(3)        NOT NULL DEFAULT 'XOF' REFERENCES devise(code),
    telephone              VARCHAR(20),
    email                  VARCHAR(120),
    ncc                    VARCHAR(20),
    delai_livraison_jours  INT,
    conditions_paiement    VARCHAR(100),
    solde                  NUMERIC(15,2)  NOT NULL DEFAULT 0
);

-- =====================================================================
-- 4. ACHATS ET IMPORTATIONS
-- =====================================================================

CREATE TABLE dossier_import (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero              VARCHAR(20)    NOT NULL UNIQUE,
    numero_conteneur    VARCHAR(20),
    numero_bl           VARCHAR(30),
    pays_origine        VARCHAR(40),
    date_depart         DATE,
    date_arrivee_port   DATE,
    date_dedouanement   DATE,
    transitaire         VARCHAR(100),
    cle_repartition     VARCHAR(10)    NOT NULL DEFAULT 'VALEUR'
                        CHECK (cle_repartition IN ('VALEUR','POIDS','VOLUME','QUANTITE')),
    statut              VARCHAR(10)    NOT NULL DEFAULT 'EN_COURS'
                        CHECK (statut IN ('EN_COURS','ARRIVE','DEDOUANE','CLOTURE'))
);

CREATE TABLE frais_import (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    dossier_import_id    BIGINT         NOT NULL REFERENCES dossier_import(id) ON DELETE CASCADE,
    type                 VARCHAR(15)    NOT NULL CHECK (type IN ('FRET','ASSURANCE','DROITS_DOUANE','TVA_IMPORT',
                                                                 'TRANSIT','MANUTENTION','TRANSPORT','AUTRE')),
    montant_xof          NUMERIC(15,2)  NOT NULL CHECK (montant_xof >= 0),
    fournisseur_id       BIGINT         REFERENCES fournisseur(id),
    piece_justificative  VARCHAR(255)
);

CREATE TABLE commande_achat (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero             VARCHAR(20)    NOT NULL UNIQUE,
    fournisseur_id     BIGINT         NOT NULL REFERENCES fournisseur(id),
    date_commande      DATE           NOT NULL DEFAULT CURRENT_DATE,
    date_prevue        DATE,
    devise_code        CHAR(3)        NOT NULL REFERENCES devise(code),
    taux_change        NUMERIC(15,6)  NOT NULL DEFAULT 1 CHECK (taux_change > 0),
    dossier_import_id  BIGINT         REFERENCES dossier_import(id),
    statut             VARCHAR(10)    NOT NULL DEFAULT 'BROUILLON'
                       CHECK (statut IN ('BROUILLON','ENVOYEE','PARTIELLE','RECUE','ANNULEE')),
    total_devise       NUMERIC(15,2)  NOT NULL DEFAULT 0
);

CREATE TABLE ligne_commande_achat (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    commande_achat_id     BIGINT         NOT NULL REFERENCES commande_achat(id) ON DELETE CASCADE,
    article_id            BIGINT         NOT NULL REFERENCES article(id),
    quantite              NUMERIC(12,3)  NOT NULL CHECK (quantite > 0),
    prix_unitaire_devise  NUMERIC(15,4)  NOT NULL CHECK (prix_unitaire_devise >= 0),
    quantite_recue        NUMERIC(12,3)  NOT NULL DEFAULT 0 CHECK (quantite_recue >= 0)
);

CREATE TABLE reception (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero             VARCHAR(20)    NOT NULL UNIQUE,
    commande_achat_id  BIGINT         NOT NULL REFERENCES commande_achat(id),
    depot_id           BIGINT         NOT NULL REFERENCES depot(id),
    date_reception     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    recu_par           BIGINT         NOT NULL REFERENCES utilisateur(id),
    statut             VARCHAR(10)    NOT NULL DEFAULT 'BROUILLON' CHECK (statut IN ('BROUILLON','VALIDEE'))
);

CREATE TABLE ligne_reception (
    id                       BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reception_id             BIGINT         NOT NULL REFERENCES reception(id) ON DELETE CASCADE,
    ligne_commande_id        BIGINT         NOT NULL REFERENCES ligne_commande_achat(id),
    article_id               BIGINT         NOT NULL REFERENCES article(id),
    quantite                 NUMERIC(12,3)  NOT NULL CHECK (quantite > 0),
    emplacement_id           BIGINT         REFERENCES emplacement(id),
    prix_achat_xof           NUMERIC(15,2)  NOT NULL CHECK (prix_achat_xof >= 0),
    frais_approche_unitaire  NUMERIC(15,2)  NOT NULL DEFAULT 0 CHECK (frais_approche_unitaire >= 0),
    cout_revient_unitaire    NUMERIC(15,2)  GENERATED ALWAYS AS (prix_achat_xof + frais_approche_unitaire) STORED
);

CREATE TABLE facture_fournisseur (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    fournisseur_id      BIGINT         NOT NULL REFERENCES fournisseur(id),
    numero_fournisseur  VARCHAR(40)    NOT NULL,
    date_facture        DATE           NOT NULL,
    date_echeance       DATE,
    montant_devise      NUMERIC(15,2)  NOT NULL,
    montant_xof         NUMERIC(15,2)  NOT NULL,
    statut              VARCHAR(10)    NOT NULL DEFAULT 'A_PAYER' CHECK (statut IN ('A_PAYER','PARTIELLE','PAYEE')),
    UNIQUE (fournisseur_id, numero_fournisseur)
);

-- =====================================================================
-- 5. VENTES, CAISSE ET FACTURATION
-- =====================================================================

CREATE TABLE mode_paiement (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    code            VARCHAR(20)    NOT NULL UNIQUE,
    libelle         VARCHAR(60)    NOT NULL,
    frais_pct       NUMERIC(5,2)   NOT NULL DEFAULT 0,
    actif           BOOLEAN        NOT NULL DEFAULT TRUE
);

CREATE TABLE caisse (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    magasin_id      BIGINT         NOT NULL REFERENCES magasin(id),
    nom             VARCHAR(50)    NOT NULL,
    actif           BOOLEAN        NOT NULL DEFAULT TRUE,
    UNIQUE (magasin_id, nom)
);

CREATE TABLE session_caisse (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    caisse_id          BIGINT         NOT NULL REFERENCES caisse(id),
    caissier_id        BIGINT         NOT NULL REFERENCES utilisateur(id),
    date_ouverture     TIMESTAMPTZ    NOT NULL DEFAULT now(),
    fond_initial       NUMERIC(15,2)  NOT NULL DEFAULT 0,
    date_cloture       TIMESTAMPTZ,
    montant_theorique  NUMERIC(15,2),
    montant_compte     NUMERIC(15,2),
    ecart              NUMERIC(15,2)  GENERATED ALWAYS AS (montant_compte - montant_theorique) STORED,
    statut             VARCHAR(10)    NOT NULL DEFAULT 'OUVERTE' CHECK (statut IN ('OUVERTE','CLOTUREE'))
);
-- RG12 : une seule session ouverte par caisse
CREATE UNIQUE INDEX ux_session_caisse_ouverte ON session_caisse(caisse_id) WHERE statut = 'OUVERTE';

CREATE TABLE document_vente (
    id                   BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    type                 VARCHAR(15)    NOT NULL CHECK (type IN ('DEVIS','COMMANDE','BON_LIVRAISON','FACTURE','AVOIR','TICKET')),
    numero               VARCHAR(25)    NOT NULL,
    magasin_id           BIGINT         NOT NULL REFERENCES magasin(id),
    client_id            BIGINT         REFERENCES client(id),          -- NULL = client comptoir
    vehicule_client_id   BIGINT         REFERENCES vehicule_client(id),
    vendeur_id           BIGINT         NOT NULL REFERENCES utilisateur(id),
    date_document        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    document_origine_id  BIGINT         REFERENCES document_vente(id),
    total_ht             NUMERIC(15,2)  NOT NULL DEFAULT 0,
    total_remise         NUMERIC(15,2)  NOT NULL DEFAULT 0,
    total_tva            NUMERIC(15,2)  NOT NULL DEFAULT 0,
    total_ttc            NUMERIC(15,2)  NOT NULL DEFAULT 0,
    montant_regle        NUMERIC(15,2)  NOT NULL DEFAULT 0,
    statut               VARCHAR(10)    NOT NULL DEFAULT 'BROUILLON'
                         CHECK (statut IN ('BROUILLON','VALIDE','PAYE','PARTIEL','ANNULE')),
    date_echeance        DATE,
    fne_numero           VARCHAR(60),
    fne_qr_code          TEXT,
    fne_statut           VARCHAR(12)    CHECK (fne_statut IN ('NON_ENVOYE','CERTIFIE','ERREUR')),
    uuid_hors_ligne      UUID           UNIQUE,
    UNIQUE (type, numero)                                            -- RG03
);

CREATE TABLE ligne_document_vente (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    document_vente_id   BIGINT         NOT NULL REFERENCES document_vente(id) ON DELETE CASCADE,
    article_id          BIGINT         NOT NULL REFERENCES article(id),
    designation         VARCHAR(200)   NOT NULL,
    quantite            NUMERIC(12,3)  NOT NULL CHECK (quantite > 0),
    prix_unitaire_ht    NUMERIC(15,2)  NOT NULL CHECK (prix_unitaire_ht >= 0),
    remise_pct          NUMERIC(5,2)   NOT NULL DEFAULT 0 CHECK (remise_pct BETWEEN 0 AND 100),
    taxe_id             BIGINT         REFERENCES taxe(id),
    montant_ht          NUMERIC(15,2)  GENERATED ALWAYS AS
                        (round(quantite * prix_unitaire_ht * (1 - remise_pct / 100), 2)) STORED,
    cout_unitaire       NUMERIC(15,2)  NOT NULL DEFAULT 0,
    depot_id            BIGINT         NOT NULL REFERENCES depot(id),
    remise_validee_par  BIGINT         REFERENCES utilisateur(id)
);

CREATE TABLE reglement (
    id                     BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero                 VARCHAR(20)    NOT NULL UNIQUE,
    client_id              BIGINT         REFERENCES client(id),
    mode_paiement_id       BIGINT         NOT NULL REFERENCES mode_paiement(id),
    montant                NUMERIC(15,2)  NOT NULL CHECK (montant > 0),
    date_reglement         TIMESTAMPTZ    NOT NULL DEFAULT now(),
    reference_transaction  VARCHAR(60),
    session_caisse_id      BIGINT         REFERENCES session_caisse(id),
    statut                 VARCHAR(10)    NOT NULL DEFAULT 'VALIDE' CHECK (statut IN ('VALIDE','EN_ATTENTE','ANNULE'))
);

CREATE TABLE affectation_reglement (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    reglement_id       BIGINT         NOT NULL REFERENCES reglement(id) ON DELETE CASCADE,
    document_vente_id  BIGINT         NOT NULL REFERENCES document_vente(id),
    montant            NUMERIC(15,2)  NOT NULL CHECK (montant > 0),
    UNIQUE (reglement_id, document_vente_id)
);

CREATE TABLE mouvement_caisse (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_caisse_id  BIGINT         NOT NULL REFERENCES session_caisse(id),
    type               VARCHAR(16)    NOT NULL CHECK (type IN ('DEPENSE','APPORT','RETRAIT','VERSEMENT_BANQUE')),
    montant            NUMERIC(15,2)  NOT NULL CHECK (montant > 0),
    motif              VARCHAR(255)   NOT NULL,
    utilisateur_id     BIGINT         NOT NULL REFERENCES utilisateur(id),
    date_mouvement     TIMESTAMPTZ    NOT NULL DEFAULT now()
);

-- =====================================================================
-- 6. STOCK
-- =====================================================================

CREATE TABLE stock (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id         BIGINT         NOT NULL REFERENCES article(id),
    depot_id           BIGINT         NOT NULL REFERENCES depot(id),
    emplacement_id     BIGINT         REFERENCES emplacement(id),
    quantite           NUMERIC(12,3)  NOT NULL DEFAULT 0,
    quantite_reservee  NUMERIC(12,3)  NOT NULL DEFAULT 0 CHECK (quantite_reservee >= 0),
    stock_min          NUMERIC(12,3),
    stock_max          NUMERIC(12,3)
);
-- Unicité article / dépôt / emplacement (emplacement NULL compris) – compatible PostgreSQL 13+
CREATE UNIQUE INDEX ux_stock ON stock (article_id, depot_id, COALESCE(emplacement_id, 0));

CREATE TABLE mouvement_stock (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_mouvement  TIMESTAMPTZ    NOT NULL DEFAULT now(),
    type            VARCHAR(20)    NOT NULL CHECK (type IN ('ENTREE_ACHAT','SORTIE_VENTE','RETOUR_CLIENT',
                                   'RETOUR_FOURNISSEUR','TRANSFERT','AJUSTEMENT','INVENTAIRE','REBUT')),
    article_id      BIGINT         NOT NULL REFERENCES article(id),
    depot_id        BIGINT         NOT NULL REFERENCES depot(id),
    emplacement_id  BIGINT         REFERENCES emplacement(id),
    quantite        NUMERIC(12,3)  NOT NULL CHECK (quantite <> 0),  -- + entrée / - sortie
    cout_unitaire   NUMERIC(15,2)  NOT NULL DEFAULT 0,
    document_type   VARCHAR(30),
    document_id     BIGINT,
    utilisateur_id  BIGINT         NOT NULL REFERENCES utilisateur(id),
    motif           VARCHAR(255),
    -- RG09 : motif obligatoire pour ajustement et rebut
    CHECK (type NOT IN ('AJUSTEMENT','REBUT') OR motif IS NOT NULL)
);

CREATE TABLE numero_serie (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    article_id      BIGINT         NOT NULL REFERENCES article(id),
    numero          VARCHAR(60)    NOT NULL,
    statut          VARCHAR(10)    NOT NULL DEFAULT 'EN_STOCK' CHECK (statut IN ('EN_STOCK','VENDU','RETOURNE','REBUT')),
    depot_id        BIGINT         REFERENCES depot(id),
    date_vente      DATE,
    fin_garantie    DATE,
    ligne_vente_id  BIGINT         REFERENCES ligne_document_vente(id),
    UNIQUE (article_id, numero)
);

CREATE TABLE transfert (
    id                    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero                VARCHAR(20)    NOT NULL UNIQUE,
    depot_source_id       BIGINT         NOT NULL REFERENCES depot(id),
    depot_destination_id  BIGINT         NOT NULL REFERENCES depot(id),
    date_envoi            TIMESTAMPTZ,
    date_reception        TIMESTAMPTZ,
    statut                VARCHAR(10)    NOT NULL DEFAULT 'BROUILLON'
                          CHECK (statut IN ('BROUILLON','EXPEDIE','RECU','ANNULE')),
    CHECK (depot_source_id <> depot_destination_id)
);

CREATE TABLE ligne_transfert (
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    transfert_id      BIGINT         NOT NULL REFERENCES transfert(id) ON DELETE CASCADE,
    article_id        BIGINT         NOT NULL REFERENCES article(id),
    quantite_envoyee  NUMERIC(12,3)  NOT NULL CHECK (quantite_envoyee > 0),
    quantite_recue    NUMERIC(12,3)  CHECK (quantite_recue >= 0)
);

CREATE TABLE inventaire (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    numero           VARCHAR(20)    NOT NULL UNIQUE,
    depot_id         BIGINT         NOT NULL REFERENCES depot(id),
    type             VARCHAR(10)    NOT NULL CHECK (type IN ('COMPLET','TOURNANT')),
    date_debut       TIMESTAMPTZ    NOT NULL DEFAULT now(),
    date_validation  TIMESTAMPTZ,
    statut           VARCHAR(10)    NOT NULL DEFAULT 'EN_COURS' CHECK (statut IN ('EN_COURS','VALIDE','ANNULE')),
    valide_par       BIGINT         REFERENCES utilisateur(id)
);

CREATE TABLE ligne_inventaire (
    id                  BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    inventaire_id       BIGINT         NOT NULL REFERENCES inventaire(id) ON DELETE CASCADE,
    article_id          BIGINT         NOT NULL REFERENCES article(id),
    emplacement_id      BIGINT         REFERENCES emplacement(id),
    quantite_theorique  NUMERIC(12,3)  NOT NULL,
    quantite_comptee    NUMERIC(12,3),
    ecart               NUMERIC(12,3)  GENERATED ALWAYS AS (quantite_comptee - quantite_theorique) STORED,
    compte_par          BIGINT         REFERENCES utilisateur(id)
);
CREATE UNIQUE INDEX ux_ligne_inventaire ON ligne_inventaire (inventaire_id, article_id, COALESCE(emplacement_id, 0));

-- =====================================================================
-- 7. TRAÇABILITÉ
-- =====================================================================

CREATE TABLE journal_audit (
    id                 BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    date_action        TIMESTAMPTZ    NOT NULL DEFAULT now(),
    utilisateur_id     BIGINT         NOT NULL REFERENCES utilisateur(id),
    action             VARCHAR(50)    NOT NULL,
    entite             VARCHAR(50)    NOT NULL,
    entite_id          BIGINT,
    anciennes_valeurs  JSONB,
    nouvelles_valeurs  JSONB,
    adresse_ip         INET
);

-- =====================================================================
-- 8. CHAMPS COMMUNS (created_at, created_by, updated_at, updated_by, version)
--    ajoutés automatiquement à toutes les tables + trigger de mise à jour
-- =====================================================================

CREATE OR REPLACE FUNCTION fn_maj_horodatage() RETURNS trigger AS $$
BEGIN
    NEW.updated_at := now();
    NEW.version    := OLD.version + 1;   -- verrouillage optimiste (compatible JPA @Version)
    RETURN NEW;
END;
$$ LANGUAGE plpgsql SET search_path = pieces_auto, public;

DO $$
DECLARE t TEXT;
BEGIN
    FOR t IN SELECT table_name FROM information_schema.tables
             WHERE table_schema = 'pieces_auto' AND table_type = 'BASE TABLE'
               AND table_name NOT IN ('journal_audit', 'flyway_schema_history')
    LOOP
        EXECUTE format('ALTER TABLE pieces_auto.%I
            ADD COLUMN created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
            ADD COLUMN created_by BIGINT,
            ADD COLUMN updated_at TIMESTAMPTZ,
            ADD COLUMN updated_by BIGINT,
            ADD COLUMN version    INT NOT NULL DEFAULT 0', t);
        EXECUTE format('CREATE TRIGGER trg_%s_maj BEFORE UPDATE ON pieces_auto.%I
            FOR EACH ROW EXECUTE FUNCTION fn_maj_horodatage()', t, t);
    END LOOP;
END $$;

-- =====================================================================
-- 9. RÈGLES DE GESTION (triggers)
-- =====================================================================

-- Historiques non modifiables : mouvements de stock et journal d'audit
CREATE OR REPLACE FUNCTION fn_interdire_modification() RETURNS trigger AS $$
BEGIN
    RAISE EXCEPTION 'La table % est en lecture seule : aucune modification ni suppression autorisée.', TG_TABLE_NAME;
END;
$$ LANGUAGE plpgsql SET search_path = pieces_auto, public;

CREATE TRIGGER trg_mouvement_stock_ro BEFORE UPDATE OR DELETE ON mouvement_stock
    FOR EACH ROW EXECUTE FUNCTION fn_interdire_modification();
CREATE TRIGGER trg_journal_audit_ro BEFORE UPDATE OR DELETE ON journal_audit
    FOR EACH ROW EXECUTE FUNCTION fn_interdire_modification();

-- RG02 : une facture / un avoir / un ticket validé ne peut être ni supprimé ni modifié (sauf paiement et FNE)
CREATE OR REPLACE FUNCTION fn_proteger_facture() RETURNS trigger AS $$
BEGIN
    IF OLD.type IN ('FACTURE','AVOIR','TICKET') AND OLD.statut <> 'BROUILLON' THEN
        IF TG_OP = 'DELETE' THEN
            RAISE EXCEPTION 'Facture % validée : suppression interdite, établir un avoir.', OLD.numero;
        END IF;
        IF NEW.total_ttc IS DISTINCT FROM OLD.total_ttc
           OR NEW.client_id IS DISTINCT FROM OLD.client_id
           OR NEW.numero    IS DISTINCT FROM OLD.numero
           OR NEW.date_document IS DISTINCT FROM OLD.date_document THEN
            RAISE EXCEPTION 'Facture % validée : modification interdite, établir un avoir.', OLD.numero;
        END IF;
    END IF;
    RETURN COALESCE(NEW, OLD);
END;
$$ LANGUAGE plpgsql SET search_path = pieces_auto, public;

CREATE TRIGGER trg_document_vente_protection BEFORE UPDATE OR DELETE ON document_vente
    FOR EACH ROW EXECUTE FUNCTION fn_proteger_facture();

-- Chaque mouvement de stock met à jour la table stock ; à l'entrée d'achat, recalcul du CUMP (RG07)
CREATE OR REPLACE FUNCTION fn_appliquer_mouvement_stock() RETURNS trigger AS $$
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

    INSERT INTO stock (article_id, depot_id, emplacement_id, quantite)
    VALUES (NEW.article_id, NEW.depot_id, NEW.emplacement_id, NEW.quantite)
    ON CONFLICT (article_id, depot_id, (COALESCE(emplacement_id, 0)))
    DO UPDATE SET quantite = stock.quantite + EXCLUDED.quantite;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql SET search_path = pieces_auto, public;

CREATE TRIGGER trg_mouvement_stock_appliquer AFTER INSERT ON mouvement_stock
    FOR EACH ROW EXECUTE FUNCTION fn_appliquer_mouvement_stock();

-- =====================================================================
-- 10. INDEX (clés étrangères et recherches fréquentes)
-- =====================================================================

CREATE INDEX ix_article_famille        ON article(famille_id);
CREATE INDEX ix_article_designation    ON article USING gin (designation gin_trgm_ops);
CREATE INDEX ix_refart_normalisee      ON reference_article(reference_normalisee);
CREATE INDEX ix_refart_normalisee_trgm ON reference_article USING gin (reference_normalisee gin_trgm_ops);
CREATE INDEX ix_refart_article         ON reference_article(article_id);
CREATE INDEX ix_compat_vehicule        ON compatibilite(modele_vehicule_id);
CREATE INDEX ix_modele_marque          ON modele_vehicule(marque_vehicule_id);
CREATE INDEX ix_prix_article           ON prix_article(article_id, categorie_prix_id);
CREATE INDEX ix_stock_depot            ON stock(depot_id);
CREATE INDEX ix_mvt_article_date       ON mouvement_stock(article_id, date_mouvement);
CREATE INDEX ix_mvt_document           ON mouvement_stock(document_type, document_id);
CREATE INDEX ix_client_nom             ON client USING gin (nom gin_trgm_ops);
CREATE INDEX ix_client_telephone       ON client(telephone);
CREATE INDEX ix_vehicule_client_immat  ON vehicule_client(immatriculation);
CREATE INDEX ix_docvente_client        ON document_vente(client_id);
CREATE INDEX ix_docvente_date          ON document_vente(magasin_id, date_document);
CREATE INDEX ix_docvente_statut        ON document_vente(type, statut);
CREATE INDEX ix_lignevente_document    ON ligne_document_vente(document_vente_id);
CREATE INDEX ix_lignevente_article     ON ligne_document_vente(article_id);
CREATE INDEX ix_reglement_client       ON reglement(client_id);
CREATE INDEX ix_reglement_session      ON reglement(session_caisse_id);
CREATE INDEX ix_cmdachat_fournisseur   ON commande_achat(fournisseur_id);
CREATE INDEX ix_lignecmd_commande      ON ligne_commande_achat(commande_achat_id);
CREATE INDEX ix_lignerecep_reception   ON ligne_reception(reception_id);
CREATE INDEX ix_frais_dossier          ON frais_import(dossier_import_id);
CREATE INDEX ix_audit_entite           ON journal_audit(entite, entite_id);
CREATE INDEX ix_audit_date             ON journal_audit(date_action);

-- =====================================================================
-- 11. VUES UTILES
-- =====================================================================

-- Stock disponible par article et par dépôt
CREATE VIEW v_stock_disponible AS
SELECT a.id AS article_id, a.reference_interne, a.designation, d.id AS depot_id, d.nom AS depot,
       SUM(s.quantite) AS quantite, SUM(s.quantite_reservee) AS reservee,
       SUM(s.quantite - s.quantite_reservee) AS disponible,
       round(SUM(s.quantite) * a.cump, 2) AS valeur_stock
FROM stock s
JOIN article a ON a.id = s.article_id
JOIN depot d   ON d.id = s.depot_id
GROUP BY a.id, a.reference_interne, a.designation, a.cump, d.id, d.nom;

-- Articles à réapprovisionner (sous le stock minimum)
CREATE VIEW v_alerte_stock AS
SELECT a.reference_interne, a.designation, d.nom AS depot, s.quantite, s.stock_min
FROM stock s
JOIN article a ON a.id = s.article_id
JOIN depot d   ON d.id = s.depot_id
WHERE s.stock_min IS NOT NULL AND s.quantite <= s.stock_min;

-- Factures clients non soldées (balance âgée)
CREATE VIEW v_creances_clients AS
SELECT c.code, c.nom, dv.numero, dv.date_document::date AS date_facture, dv.date_echeance,
       dv.total_ttc, dv.montant_regle, dv.total_ttc - dv.montant_regle AS reste_du,
       GREATEST(CURRENT_DATE - dv.date_echeance, 0) AS jours_retard
FROM document_vente dv
JOIN client c ON c.id = dv.client_id
WHERE dv.type = 'FACTURE' AND dv.statut IN ('VALIDE','PARTIEL')
  AND dv.total_ttc > dv.montant_regle;

-- Recherche de pièces par référence (interne, OEM ou équivalente)
CREATE VIEW v_recherche_reference AS
SELECT a.id AS article_id, a.reference_interne, a.designation, r.type AS type_reference,
       r.reference, r.reference_normalisee, mp.nom AS marque
FROM reference_article r
JOIN article a ON a.id = r.article_id
LEFT JOIN marque_piece mp ON mp.id = r.marque_piece_id;

-- =====================================================================
-- 12. DONNÉES DE BASE
-- =====================================================================

INSERT INTO devise (code, libelle, taux_vers_xof) VALUES
 ('XOF', 'Franc CFA (UEMOA)', 1),
 ('EUR', 'Euro', 655.957),               -- parité fixe
 ('USD', 'Dollar américain', 600),       -- à mettre à jour
 ('AED', 'Dirham des Émirats', 165),     -- à mettre à jour
 ('CNY', 'Yuan chinois', 85),            -- à mettre à jour
 ('JPY', 'Yen japonais', 4);             -- à mettre à jour

INSERT INTO taxe (code, libelle, taux) VALUES
 ('TVA18', 'TVA taux normal', 18.00),
 ('EXO',   'Exonéré', 0.00);

INSERT INTO categorie_prix (code, libelle, coefficient_defaut) VALUES
 ('PUBLIC',    'Prix public',      1.400),
 ('GARAGE',    'Prix garage',      1.300),
 ('REVENDEUR', 'Prix revendeur',   1.200),
 ('FLOTTE',    'Prix flotte',      1.250);

INSERT INTO mode_paiement (code, libelle) VALUES
 ('ESPECES',      'Espèces'),
 ('ORANGE_MONEY', 'Orange Money'),
 ('MTN_MOMO',     'MTN Mobile Money'),
 ('MOOV_MONEY',   'Moov Money'),
 ('WAVE',         'Wave'),
 ('CARTE',        'Carte bancaire'),
 ('CHEQUE',       'Chèque'),
 ('VIREMENT',     'Virement bancaire');

INSERT INTO role (code, libelle) VALUES
 ('ADMIN',      'Administrateur'),
 ('GERANT',     'Gérant / Direction'),
 ('VENDEUR',    'Vendeur comptoir'),
 ('CAISSIER',   'Caissier'),
 ('MAGASINIER', 'Magasinier'),
 ('ACHETEUR',   'Acheteur'),
 ('COMPTABLE',  'Comptable');

INSERT INTO famille (code, libelle) VALUES
 ('MOT', 'Moteur'), ('FRE', 'Freinage'), ('SUS', 'Suspension et direction'),
 ('FIL', 'Filtration'), ('ELE', 'Électricité et allumage'), ('CAR', 'Carrosserie et éclairage'),
 ('TRA', 'Transmission et embrayage'), ('REF', 'Refroidissement'), ('PNE', 'Pneumatiques'),
 ('LUB', 'Lubrifiants et liquides'), ('ACC', 'Accessoires');

INSERT INTO marque_vehicule (nom) VALUES
 ('Toyota'), ('Nissan'), ('Mitsubishi'), ('Hyundai'), ('Kia'), ('Peugeot'), ('Renault'),
 ('Mercedes-Benz'), ('Isuzu'), ('Suzuki'), ('Ford'), ('Honda'), ('Mazda'), ('Volkswagen');


-- Fin du script. Vérification rapide :
--   SET search_path TO pieces_auto;
--   SELECT count(*) FROM information_schema.tables WHERE table_schema = 'pieces_auto' AND table_type = 'BASE TABLE';  -- 44
