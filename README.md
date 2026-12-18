# Gestion Pièces Auto — Spring Boot + JSF (PrimeFaces)

Application de gestion des magasins de vente de pièces automobiles (Côte d'Ivoire).
Elle couvre les 44 tables du schéma PostgreSQL `pieces_auto`. Chacune a son entité JPA, son repository, son service, son bean de page JSF, son API REST et son écran.

## Technologies

| Couche | Choix |
|---|---|
| Langage | Java 17 (ou plus récent) |
| Framework | Spring Boot 3.3 |
| Interface | Jakarta Faces 4 + PrimeFaces (via JoinFaces 5.3) |
| Données | Spring Data JPA / Hibernate 6, PostgreSQL 13 (ou plus récent) |
| Schéma | Flyway (`src/main/resources/db/migration`) |
| Sécurité | Spring Security (formulaire + HTTP Basic pour l'API, BCrypt) |

## Démarrage rapide (poste de développement)

1. **Créer la base PostgreSQL** (une seule fois) :
   ```sql
   CREATE USER pieces_app WITH PASSWORD 'changeMoi';
   CREATE DATABASE gestion_pieces OWNER pieces_app;
   ```
   L'utilisateur doit être **propriétaire** de la base, pour que Flyway puisse créer le schéma et l'extension `pg_trgm`.

2. **Lancer l'application** :
   ```bash
   mvn spring-boot:run
   ```
   Au premier démarrage, Flyway crée les 44 tables, les triggers, les vues et les données de base. Le compte administrateur est ensuite créé.

3. Ouvrir **http://localhost:8080** et se connecter :
   - identifiant : `admin`
   - mot de passe : `Admin@2026!` (variable `ADMIN_PASSWORD`). **Changez-le** dans Référentiel › Utilisateurs.

Paramètres modifiables par variables d'environnement : `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `ADMIN_PASSWORD`, `PORT`.

## Organisation du code

```
src/main/java/ci/globux/pieces/
├── GestionPiecesApplication.java
├── config/          JPA (audit), redirection de l'accueil
├── securite/        Spring Security, connexion, utilisateur connecté, compte admin initial
├── commun/          Classes génériques réutilisées par tous les modules
│   ├── EntiteAuditee / EntiteBase   champs communs (audit, version) et identifiant
│   ├── CrudService                  recherche paginée, enregistrement, suppression, journal
│   ├── CrudBean                     bean de page générique (rôle du ManagedBean)
│   ├── ModeleParesseux              pagination côté serveur des tableaux PrimeFaces
│   ├── EntiteConverter              convertisseur JSF universel pour les entités
│   ├── LectureApi / CrudApi         API REST génériques
│   └── Messages, RegleMetierException, JournalService
├── tableaubord/     indicateurs de la page d'accueil
└── <module>/        referentiel, catalogue, tiers, achat, vente, caisse, stock, audit
    ├── entite/      entités JPA (@Entity)
    ├── depot/       repositories Spring Data
    ├── service/     services métier (@Service)  ← vos règles de gestion ici
    ├── web/         beans de page JSF (@Component + @ViewScoped)
    └── api/         contrôleurs REST (/api/...)

src/main/resources/
├── application.yml
├── db/migration/V1__creation_schema.sql      script SQL (Flyway)
└── META-INF/resources/
    ├── WEB-INF/template.xhtml                 mise en page + menu
    ├── login.xhtml, index.xhtml               connexion, tableau de bord
    └── <module>/<table>.xhtml                 un écran par table (liste + fiche)
```

## À propos des « ManagedBean »

Depuis Jakarta Faces 4, l'annotation `@ManagedBean` n'existe plus. Les beans de page sont donc des **beans Spring** :

```java
@Component("articleBean")
@ViewScoped                       // jakarta.faces.view.ViewScoped (géré par JoinFaces)
public class ArticleBean extends CrudBean<Article, Long> { ... }
```

Ils s'utilisent dans les pages comme avant : `#{articleBean.selection.designation}`, `#{articleBean.enregistrer}`.

## Images (logo de la société, photos des articles)

Dans la fiche **Référentiel › Sociétés** (champ *Logo*) et **Catalogue › Articles** (champ *Photo*), le bouton **Choisir une image** charge un fichier PNG, JPG ou GIF de 2 Mo au maximum. L'aperçu s'affiche aussitôt. Cliquez ensuite sur **Enregistrer** pour valider.

- Les fichiers sont enregistrés dans `${FICHIERS_DIR}/images`, par défaut `./fichiers/images`.
- La colonne `logo` ou `photo` contient uniquement le nom du fichier.
- Les images sont servies par `GET /fichiers/images/{nom}`, réservé aux utilisateurs connectés.
- Le serveur vérifie que le fichier est bien une image et refuse les noms de fichiers suspects.
- **Pensez à sauvegarder** ce dossier en même temps que la base de données.

Pour ajouter une image à une autre table, ajoutez le couple `(table, colonne)` dans `IMAGES` du générateur, ou copiez le code de `SocieteBean` et de `referentiel/societe.xhtml`.

## Saisie des documents, encaissement, impressions et états

- **Ventes › Devis, commandes et factures** et **Achats › Commandes fournisseurs** : l'en-tête et les lignes se saisissent sur la même page. La numérotation est automatique (`FAC-2026-00001`…).
- **Valider** une facture ou un ticket la rend non modifiable et fait sortir le stock, après contrôle du stock disponible. Un avoir remet les articles en stock.
- **Encaisser** : espèces (avec calcul de la monnaie à rendre), Orange Money, MTN MoMo, Moov Money, Wave, carte, chèque ou virement. Le paiement peut être partiel. La référence de transaction est obligatoire, sauf pour les espèces.
- **Impressions** (nouvel onglet, puis « Imprimer » ou « Enregistrer en PDF ») :
  - `/impression/document_vente.xhtml?id=…` : facture, devis, avoir ou BL au format A4, avec le logo et le montant en lettres ;
  - `/impression/ticket.xhtml?id=…` : ticket de caisse **80 mm** pour imprimante thermique. Pour du 58 mm, remplacez `72mm` par `48mm` dans le style `.ticket` ;
  - `/impression/commande_achat.xhtml?id=…` : bon de commande fournisseur.

  Ajoutez `&auto=1` à l'adresse pour lancer l'impression automatiquement.
- **Menu États** : journal des ventes, ventes et marges par article, journal de caisse, stock valorisé, balance âgée des créances, achats par fournisseur. Chaque état propose des filtres de période, de magasin ou de dépôt, des totaux, l'impression (A4 paysage) et l'**export CSV**.

**Achats › Réceptions fournisseurs** (en-tête et lignes sur la même page) :

1. Choisir la commande (envoyée ou partielle) : les lignes restant à recevoir se chargent, au prix converti en FCFA au taux de la commande.
2. Ajuster les quantités reçues et les emplacements, puis **Répartir les frais du dossier d'importation** (fret, douane, transit…) selon la clé du dossier : valeur, poids ou quantité.
3. **Valider** : entrée en stock au coût de revient (prix + frais), recalcul du CUMP, mise à jour des quantités reçues et passage de la commande en statut PARTIELLE ou RECUE.

Il est impossible de recevoir plus que le reste à recevoir. Une réception validée n'est plus modifiable.

**Stock › Transferts entre dépôts** : en-tête et lignes, puis **Expédier** (contrôle du stock et sortie du dépôt de départ) et **Réceptionner** (quantités réellement reçues au dépôt d'arrivée, avec l'écart affiché). Un brouillon peut être annulé.

**Menu latéral** : le menu est à gauche, en accordéon. Le bouton ☰ le replie, et ce choix est mémorisé sur l'ordinateur. Sur mobile, il s'ouvre en tiroir. La page en cours est mise en évidence, et le menu est masqué à l'impression.

**QR codes de vérification** (factures, devis, avoirs, BL, tickets, bons de commande) :

- Chaque document imprimé porte un QR code. Il contient un lien vers la page publique `/verification.xhtml`, signé avec la clé secrète du serveur (HMAC-SHA256) sur le type, le numéro et le montant.
- En scannant le QR code avec un téléphone, on voit « **Document authentique** » avec le type, le numéro, la date, le montant, le statut et le nom du client masqué (`G***** Y*******`). Si le document a été falsifié, ou modifié après son impression, on voit « **Document non vérifié** ». Aucun détail n'est alors affiché, même pour un numéro existant.
- **À configurer en production** :
  - `APP_URL` : l'adresse publique du site, par exemple `https://pieces.votredomaine.ci` ;
  - `QR_SECRET` : une longue chaîne aléatoire, à garder secrète et à ne plus changer, sinon les anciens QR codes deviennent invalides.
- Le générateur de QR code (`commun/QrCode.java`) est écrit en Java pur, sans dépendance externe. Il gère le niveau de correction M et les versions 1 à 40.
- Si une facture a reçu un QR code **FNE** de la DGI (champ `fne_qr_code`), il est aussi imprimé. Le QR code de vérification interne **ne remplace pas** celui de la DGI.

**Caisse › Ma caisse** (ouverture et clôture) :

1. **Ouverture** : le caissier choisit sa caisse et saisit le fond de caisse. Il ne peut y avoir qu'une session ouverte par caisse et par caissier. **Aucun encaissement n'est possible sans caisse ouverte** (règle RG12).
2. **Pendant la journée** : encaissements par mode de paiement, espèces attendues dans le tiroir, et saisie des dépenses, apports, retraits et versements en banque. On ne peut pas sortir plus d'espèces qu'il n'y en a dans le tiroir.
3. **État X** : récapitulatif provisoire imprimable à tout moment.
4. **Clôture** : comptage des billets (10 000, 5 000, 2 000, 1 000, 500) et des pièces (500 à 5 F). Le montant compté et l'écart se calculent automatiquement. Ensuite, impression du **ticket Z**.

Les espèces attendues valent : fond + espèces encaissées + apports − dépenses − retraits − versements. L'historique des 10 dernières sessions permet de réimprimer un ticket Z. Un caissier ne voit que ses propres sessions ; un gérant, un administrateur ou un comptable les voit toutes.

**Conseil pour l'imprimante thermique** : dans la boîte d'impression du navigateur, choisissez l'imprimante ticket, mettez les marges à « Aucune » et décochez « En-têtes et pieds de page ».

## Ajouter une règle de gestion

Redéfinissez `valider()` dans le service concerné. L'erreur s'affiche automatiquement à l'écran.

```java
@Override
protected void valider(Article a) {
    if (a.getPrixPlancher() != null && a.getPrixPlancher().signum() < 0) {
        throw new RegleMetierException("Le prix plancher ne peut pas être négatif.");
    }
}
```

Certaines règles sont **déjà appliquées par PostgreSQL** (triggers) :

- facture validée non supprimable ni modifiable ;
- mouvements de stock et journal d'audit non modifiables ;
- mise à jour automatique du stock et du CUMP à chaque mouvement ;
- référence normalisée.

Leurs messages d'erreur s'affichent tels quels.

## Droits d'accès (SecurityConfig)

| Écrans | Rôles |
|---|---|
| /referentiel | ADMIN, GERANT |
| /audit | ADMIN |
| /achat | ADMIN, GERANT, ACHETEUR, COMPTABLE |
| /stock | ADMIN, GERANT, MAGASINIER, ACHETEUR |
| /caisse | ADMIN, GERANT, CAISSIER, COMPTABLE |
| /vente | ADMIN, GERANT, VENDEUR, CAISSIER, COMPTABLE |
| /catalogue, /tiers, /api | tout utilisateur connecté |

Les rôles sont attribués dans Référentiel › Rôles des utilisateurs.

## API REST

Chaque table est exposée sous `/api/<table>`, avec les tirets à la place des « _ » (exemple : `/api/document-vente`). L'authentification se fait en HTTP Basic.

```bash
curl -u admin:MotDePasse "http://localhost:8080/api/article?q=plaquette&page=0&size=20"
```

`mouvement-stock` et `journal-audit` sont en lecture seule.

## Mise en production (serveur Linux + Plesk)

```bash
mvn clean package                       # produit target/gestion-pieces.jar
```

1. Copier `gestion-pieces.jar` dans `/opt/gestion-pieces/`.
2. Créer `/opt/gestion-pieces/.env` à partir de `deploiement/env.exemple` (`chmod 600`).
3. Créer l'utilisateur système, puis installer et démarrer le service :
   ```bash
   useradd -r -s /usr/sbin/nologin pieces && chown -R pieces: /opt/gestion-pieces
   cp deploiement/gestion-pieces.service /etc/systemd/system/
   systemctl daemon-reload && systemctl enable --now gestion-pieces
   journalctl -u gestion-pieces -f
   ```
4. Dans Plesk, configurer le domaine en HTTPS (Let's Encrypt), puis coller `deploiement/nginx-plesk.conf` dans les directives nginx.

## Écrans fournis et suites conseillées

Les écrans générés sont des écrans de **gestion des données** : liste paginée avec recherche, puis création, modification et suppression dans une fiche.

Pour un usage quotidien au magasin, voici les écrans métier à développer ensuite, en s'appuyant sur les services existants :

1. **Vente au comptoir** : recherche par véhicule ou référence, panier, encaissement, ticket. Elle crée le document de vente, ses lignes, les mouvements de stock et le règlement dans une seule transaction.
2. **Réception d'un dossier d'importation** : répartition des frais d'approche, puis entrées en stock.
3. **Clôture de caisse** et **inventaire** sur mobile.
4. **Factures PDF** (JasperReports) et transmission FNE à la DGI.
