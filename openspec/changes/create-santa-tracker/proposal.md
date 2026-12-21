## Why

Le soir du 24 décembre, offrir à la famille une expérience ludique : suivre le Père Noël sur une carte, avec décomptes, comme s'il faisait le tour du monde. Seules 1 à 3 étapes sont réelles (lieux proches de la famille) ; tout le reste est simulé de façon crédible. Le dépôt est vierge, il faut construire l'application de zéro.

## What Changes

- Nouvelle application Spring Boot 4 / Java 25 (Thymeleaf, Leaflet, PWA légère), SQLite en `dev`, PostgreSQL en `prod`, déployée par Docker Compose sur Raspberry Pi arm64.
- Page `/admin` ouverte (pas d'authentification applicative) pour saisir 1 à 3 destinations réelles (lieu + heure) avec validation serveur.
- Génération, à l'enregistrement, d'une timeline figée : départ Nouvelle-Zélande à T1−6 h, ancres réelles, capitales fictives intermédiaires, arrivée à San Francisco à minuit (Europe/Paris).
- Page publique de suivi : carte avec traîneau animé d'est en ouest, décompte principal, mini-décompte de la prochaine capitale (nom + pays), écran « prépare son traîneau » à Rovaniemi avant le décollage.
- Mode test : simulation de l'heure (`?at=` et accélération) sans altérer les données réelles.
- Nettoyage du `pom.xml` hérité d'un autre projet (retrait de Spring Security, oauth2-jose, imageio-webp, httpclient5, zxing, propriétés `ludalex.*`) et ajout de JaCoCo, du `mvnw`, du Dockerfile et du `docker-compose.yml`.
- Ajout de `README.md`, `CHANGELOG.md` et `docs/database.puml`.

## Capabilities

### New Capabilities
- `admin-tour-config`: saisie et validation des 1 à 3 destinations réelles, enregistrement et régénération de la timeline.
- `tour-timeline`: génération figée du parcours (départ NZ, ancres, capitales fictives, arrivée San Francisco) et calcul de la position selon l'heure.
- `map-tracker`: page publique (carte, traîneau animé, décomptes, attente à Rovaniemi, mode test, PWA).

### Modified Capabilities

## Impact

- Code : tout le code applicatif est à créer (`src/`), ainsi que `Dockerfile`, `docker-compose.yml`, `mvnw`, `README.md`, `CHANGELOG.md`, `docs/database.puml`.
- Dépendances : `pom.xml` allégé, ajout de JaCoCo ; table statique de capitales (nom, pays, latitude, longitude).
- Déploiement : le workflow GitHub existant est conservé tel quel. Le port est publié (`8080:8080`), assumé par les instructions du projet.
