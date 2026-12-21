# Changelog

Format : [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [0.1.0] - 2026-12-21

### Added
- Socle du projet : Spring Boot 4, profils `dev` (SQLite, `./santatrackr-dev.db`) et `prod` (PostgreSQL), Dockerfile, docker-compose.yml, Maven wrapper, JaCoCo.
- Modèle de données `TourConfig` / `TourStop` et `docs/database.puml`.
- Génération de la timeline : départ Nouvelle-Zélande 3 h avant la première destination, destinations réelles, capitales fictives figées (table de ~190 capitales), arrivée à San Francisco à minuit (Paris), calcul de position selon l'heure.
- Page `/admin` pour saisir 1 à 3 destinations réelles, avec validation serveur (heures distinctes, longitude décroissante, à l'est de San Francisco, avant minuit Paris).
- `GET /api/tour` (annotations OpenAPI) : heure serveur et étapes en UTC.
- Page publique : carte Leaflet, traîneau animé, décomptes, attente à Rovaniemi, message de fin, mode test (`?at=`, `?test`, vitesses x1/x60/x600).
- PWA : manifest, icônes, service worker minimal.

### Changed
- `pom.xml` allégé : suppression de Spring Security et des dépendances héritées d'un autre projet.
