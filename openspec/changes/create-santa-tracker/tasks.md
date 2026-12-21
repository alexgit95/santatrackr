## 1. Socle du projet

- [x] 1.1 Nettoyer `pom.xml` : retirer Spring Security, oauth2-jose, imageio-webp, httpclient5, zxing, propriétés surefire `ludalex.*` ; renseigner la description
- [x] 1.2 Ajouter le plugin JaCoCo (rapport dans `target/site/jacoco/`) et le Maven wrapper (`mvnw`, `.mvn/`)
- [x] 1.3 Créer la classe `SantatrackrApplication` et les fichiers `application.properties`, `application-dev.properties` (SQLite) et `application-prod.properties` (PostgreSQL, `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)
- [x] 1.4 Créer le `Dockerfile` (Temurin 25, `-Xmx`, headless, arg `GIT_COMMIT`) et `docker-compose.yml` (application `8080:8080` + PostgreSQL en `prod`)
- [x] 1.5 Créer `README.md`, `CHANGELOG.md` (version identique au `pom.xml`) et `.gitignore`

## 2. Modèle de données

- [x] 2.1 Créer les entités `TourConfig` et `TourStop` (type `START`/`ANCHOR`/`FAKE`/`END`, heures UTC) compatibles SQLite et PostgreSQL
- [x] 2.2 Créer les repositories Spring Data JPA
- [x] 2.3 Rédiger `docs/database.puml`

## 3. Géographie et timeline

- [x] 3.1 Créer la ressource statique des capitales (nom, pays, latitude, longitude, ~200 entrées) et son lecteur
- [x] 3.2 Implémenter les utilitaires géographiques (interpolation linéaire lon/lat, latitude de la droite à une longitude donnée)
- [x] 3.3 Implémenter le service de génération de timeline (départ NZ, décollage T1−6 h, segments, capitales fictives figées, arrivée San Francisco à minuit Paris)
- [x] 3.4 Implémenter le service pur de calcul de position (PREPARATION, EN_VOL, TERMINE, étape précédente/suivante)
- [x] 3.5 Tests unitaires : génération (ordre est-ouest, heures exactes des ancres, segment sans candidat, stabilité), calcul de position (avant, pendant, après), utilitaires géographiques

## 4. Administration

- [x] 4.1 Créer le formulaire `/admin` (Thymeleaf) pour 1 à 3 destinations (nom, pays, latitude, longitude, heure Europe/Paris)
- [x] 4.2 Implémenter la validation : 1 à 3 destinations, heures distinctes, longitude strictement décroissante, à l'est de San Francisco, dernière arrivée avant minuit Paris
- [x] 4.3 Implémenter le contrôleur MVC et le service d'enregistrement (conversion UTC, régénération de la timeline, transaction)
- [x] 4.4 Préremplir le formulaire avec les destinations enregistrées et avertir si la tournée est déjà commencée
- [x] 4.5 Tests unitaires et MVC : validations, conversion UTC, régénération

## 5. API de lecture

- [x] 5.1 Créer `GET /api/tour` (heure serveur + étapes UTC, DTO) avec annotations OpenAPI (`@Tag`, `@Operation`, `@ApiResponse` 200/404)
- [x] 5.2 Tests : réponse 200 avec tournée, 404 sans tournée

## 6. Page publique

- [x] 6.1 Créer la page Thymeleaf avec la carte Leaflet (fond sombre) et le CSS maison
- [x] 6.2 Implémenter le JavaScript : récupération de `/api/tour`, correction d'horloge, position interpolée, animation du traîneau
- [x] 6.3 Implémenter l'état PREPARATION (Rovaniemi, « prépare son traîneau », décompte du décollage) et l'état TERMINE
- [x] 6.4 Implémenter le décompte vers la prochaine étape (nom, pays) et le message d'arrivée à chaque étape
- [x] 6.5 Implémenter le mode test (`?at=`, accélération ×1/×60/×600, bandeau « MODE TEST ») et le message « aucune tournée »
- [x] 6.6 Ajouter le manifest, les icônes et le service worker minimal (statique uniquement, pas `/api/tour`)

## 7. Finalisation

- [x] 7.1 Exécuter la suite de tests avec le Maven de `C:\USINE_LOGICIELLE\apache-maven\bin` et vérifier le rapport JaCoCo
- [ ] 7.2 Vérifier le build Docker local et le démarrage en profil `prod` avec PostgreSQL
- [x] 7.3 Compléter `README.md` (fonctionnement, admin, mode test, déploiement, port publié et risque associé) et `CHANGELOG.md`
