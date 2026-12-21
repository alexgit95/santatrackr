# Instructions Générales du Projet

## Contexte
- **Application :** PWA publique de suivi fictif du Père Noël le soir du 24 décembre : carte, décomptes, étapes fictives. Un administrateur unique renseigne 1 à 3 destinations réelles (lieu + heure) ; le reste du parcours est simulé. Cible de déploiement : Raspberry Pi (arm64, ressources limitées).
- **Backend :** Java 25, Spring Boot 4.x, Spring Data JPA, Bean Validation. Pas de Spring Security.
- **Front :** Thymeleaf + Leaflet (carte) + JavaScript léger, CSS maison, PWA (manifest + service worker minimal). Pas de SPA, pas de chaîne de build front.
- **Conteneurisation :** Dockerfile + docker-compose.yml.
- **Spécifications :** le dossier `openspec/` fait foi (changes, specs, design, tasks).

## Profils Spring (deux modes uniquement)
- `dev` (défaut) : développement local, **SQLite**, HTTP, sans Docker.
- `prod` : Docker Compose + **PostgreSQL**, HTTPS terminé par Cloudflare (`X-Forwarded-*`). Variables obligatoires : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.
- Configuration : `application.properties` (commun), `application-dev.properties`, `application-prod.properties`.

## Accès et sécurité
- **Aucune authentification applicative** : pas de login, de compte, de rôle, de session ni de CSRF. L'application est entièrement ouverte (pages publiques et `/admin`) et protégée en amont par Cloudflare.
- Ne jamais ajouter Spring Security ni de logique d'identité sans demande explicite.
- Le port applicatif est publié dans docker-compose.yml (`8080:8080`, toutes interfaces) : toute personne connaissant l'IP du Raspberry Pi y accède directement, y compris à `/admin`. Ce choix est assumé ; ne pas restreindre le port à la boucle locale ni ajouter de contrôle d'accès sans demande explicite. Un tunnel Cloudflare Zero Trust installé sur la machine hôte reste l'accès externe. Ne jamais ouvrir ce port sur Internet (pas de redirection de port sur la box).
- Valider côté serveur toutes les saisies de l'admin (Bean Validation) ; ne jamais faire confiance au client.
- Aucune requête sortante vers une URL saisie par l'utilisateur.

## Règles métier du parcours
- Départ fixe : Nouvelle-Zélande. Avant le décollage (3 h avant la première heure), affichage « prépare son traîneau » à Rovaniemi. Arrivée fixe : San Francisco à minuit, heure de Paris (`Europe/Paris`).
- 1 à 3 destinations réelles, triées par heure ; longitude strictement décroissante avec l'heure (déplacement d'est en ouest) ; toutes à l'est de San Francisco ; dernière arrivée avant minuit (Paris).
- Les capitales intermédiaires sont tirées au sort **une seule fois à l'enregistrement**, figées en base, cohérentes avec le trajet (longitude entre deux points, latitude proche de l'arc).
- Heures stockées en UTC. La position se déduit de l'heure courante (aucun état serveur évolutif).
- Mode test : simulation de l'heure (`?at=` et accélération) sans modifier les données réelles.

## CI/CD
- Le déploiement est automatisé par la GitHub Action de `.github/workflows/` (image arm64 sur Docker Hub). Ne propose aucune modification des pipelines sans demande explicite.

## Base de données
- Aucun outil de migration (pas de Liquibase/Flyway) : le schéma est généré par Hibernate (`ddl-auto`).
- Les entités `@Entity` doivent rester 100 % compatibles **SQLite** et **PostgreSQL** (types et SQL standards uniquement).
- **Modélisation (PlantUML) :** à chaque modification de la structure (entités, colonnes, relations, contraintes), mettre à jour `docs/database.puml`.

## Règles de codage
### 1. Documentation API
- Si un contrôleur REST est créé ou modifié, ajouter les annotations OpenAPI 3 (`@Tag`, `@Operation`, `@ApiResponse`) avec codes HTTP et DTO. Les contrôleurs MVC rendant du HTML n'y sont pas soumis.

### 2. Tests unitaires obligatoires
- À chaque modification ou ajout de code Java, écrire ou mettre à jour les tests (JUnit 5 + Mockito), avec une couverture complète des nouvelles règles métier (génération du parcours, validations, calcul de position).
- Exécuter Maven exclusivement avec le binaire de **`C:\USINE_LOGICIELLE\apache-maven\bin`**.

### 3. Documentation fonctionnelle
- À chaque modification de fonctionnalité, mettre à jour `README.md` à la racine, de façon claire et structurée.

### 4. Journal des modifications
- À chaque tâche de code terminée, mettre à jour `CHANGELOG.md` (format Keep a Changelog : `[Added]`, `[Changed]`, `[Fixed]`) et incrémenter la version dans le `pom.xml` et dans le changelog à **chaque modification** (les deux versions doivent rester identiques).
- Signaler tout **breaking change** dans une rubrique `[BREAKING CHANGE]` avec la marche à suivre pour migrer ; il implique une version majeure.

### 5. Ressources
- Code sobre en mémoire : pas de chargement massif de collections, pas de fuite mémoire.
- Cible Raspberry Pi (arm64) : limiter le tas JVM avec `-Xmx` dans le Dockerfile, JVM en mode headless.
