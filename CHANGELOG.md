# Changelog

Format : [Keep a Changelog](https://keepachangelog.com/fr/1.1.0/).

## [0.5.0] - 2026-12-21

### Added
- Vidéo YouTube d'attente (`https://www.youtube.com/watch?v=5QpMfUb51I0`, intégrée via `youtube-nocookie.com`) affichée tant que la tournée n'est pas lancée : avant le décollage et lorsqu'aucune tournée n'est enregistrée. Elle n'est pas lancée automatiquement et disparaît au décollage. Un lien « Ouvrir sur YouTube » sert de secours si l'intégration est refusée.

## [0.4.5] - 2026-12-21

### Fixed
- Le zoom manuel était annulé dès qu'on le relâchait (le cadrage automatique recadrait chaque seconde). Un zoom manuel est maintenant conservé : la carte suit toujours le traîneau mais au niveau choisi, et le bouton « Recentrer » réactive le cadrage automatique.

### Changed
- Le bouton du chemin restant est une bascule (« Afficher / Masquer le chemin restant ») au lieu d'un bouton à maintenir. Tant que le chemin est affiché, la carte cadre l'ensemble de ce chemin.

## [0.4.4] - 2026-12-21

### Fixed
- Démarrage en échec (`DuplicateKeyException ... TourStop with id '1'`) lors du réalignement du décollage ou d'un nouvel enregistrement sur SQLite : la suppression groupée des anciennes étapes laissait des entités périmées dans le contexte de persistance, en conflit avec les nouvelles (identifiants réutilisés par SQLite). Le contexte est désormais vidé entre la suppression et l'insertion. Test d'intégration ajouté sur SQLite.

## [0.4.3] - 2026-12-21

### Fixed
- Une tournée enregistrée avec l'ancien délai (décollage 3 h avant la première destination) n'était pas mise à jour après le passage à 6 h. Au démarrage, l'application régénère désormais la timeline (destinations réelles conservées, nouveau tirage des escales fictives) si le décollage ne correspond pas au délai configuré. Plus besoin de ressaisir la tournée dans `/admin` pour ce cas.

## [0.4.2] - 2026-12-21

### Changed
- L'écart visé entre deux escales passe de 5 à 2 minutes (environ 170 escales pour une tournée d'une destination, soit une escale toutes les 3 minutes en moyenne). Dans la fenêtre de 2 minutes, les villes à plus de 40° de latitude de la route sont refusées pour éviter les zigzags ; l'écart est alors plus long. La tournée déjà enregistrée garde l'ancien rythme : la ré-enregistrer dans `/admin`.

## [0.4.1] - 2026-12-21

### Changed
- L'écart visé entre deux escales passe de 10 à 5 minutes. Là où aucune ville n'existe (océans), l'écart reste plus long. Table de villes complétée (golfe du Bengale, Sri Lanka). La tournée déjà enregistrée garde l'ancien rythme : la ré-enregistrer dans `/admin`.

## [0.4.0] - 2026-12-21

### Changed
- Le décollage de Nouvelle-Zélande a lieu 6 heures (au lieu de 3) avant la première destination réelle ; la page affiche « prépare son traîneau » à Rovaniemi jusque-là. La tournée déjà enregistrée garde l'ancien départ : la ré-enregistrer dans `/admin` pour l'appliquer.
- `docker-compose.yml` utilise l'image publiée sur Docker Hub (`SANTATRACKR_IMAGE`, obligatoire) au lieu de la construire.

### Added
- Table de villes élargie à ~390 entrées (Pacifique sud, Asie du Sud-Est, mer d'Arabie notamment) pour garder des escales fréquentes avec un départ 6 h avant la première destination.
- `docker-compose.build.yml` : surcharge optionnelle pour construire l'image en local (`-f docker-compose.yml -f docker-compose.build.yml up --build`).

### Fixed
- Lancement impossible depuis Arcane (`/app/data/projets/santatrackr/Dockerfile: no such file or directory`) : le compose ne réclame plus le `Dockerfile`.

## [0.3.0] - 2026-12-21

### Added
- Les destinations enregistrées sont toujours visibles sur la carte (maison animée avec son nom), même avant l'arrivée du Père Noël, pour que les enfants voient qu'il approche.

### Changed
- Le zoom de la carte s'ajuste en continu (au plus une fois par seconde) pour cadrer le traîneau et la prochaine destination enregistrée : plus il approche, plus la carte zoome (jusqu'au niveau 12). Après la dernière destination, le cadrage vise la prochaine escale. Le bouton « Recentrer » réactive ce cadrage après un déplacement manuel.

## [0.2.1] - 2026-12-21

### Changed
- Les escales fictives sont désormais générées pour viser un écart maximal de 10 minutes entre deux escales consécutives (auparavant une escale toutes les 30 minutes au mieux, avec de longs trous). Chaque pas choisit une ville dans la fenêtre de longitude correspondante, en élargissant le corridor de latitude si besoin.
- La table de villes passe de ~190 capitales à ~320 entrées (grandes villes d'Europe, d'Asie, d'Amérique, de l'Atlantique nord). Le tirage est refait à chaque enregistrement dans `/admin` : re-enregistrer la tournée pour bénéficier du nouveau rythme.

## [0.2.0] - 2026-12-21

### Added
- Bouton « Maintenir : voir le chemin restant » : tant qu'il est pressé, la carte se cadre sur le trajet restant jusqu'à la prochaine destination réelle et le trace ; au relâchement, la vue précédente est restaurée.

## [0.1.1] - 2026-12-21

### Fixed
- La carte ne s'affichait plus : les tuiles CARTO exigent désormais une clé d'API. Passage aux tuiles OpenStreetMap, rendu sombre par filtre CSS.

### Added
- Second décompte permanent jusqu'à la prochaine destination réelle (« Arrivée à X dans »), en plus du décompte de la prochaine escale.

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
