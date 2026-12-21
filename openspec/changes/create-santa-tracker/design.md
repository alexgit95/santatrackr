## Context

Dépôt vierge. Application publique et mono-administrateur, sans authentification applicative (Cloudflare en amont, port `8080:8080` publié). Cible : Raspberry Pi arm64, ressources limitées. Seules 1 à 3 étapes sont réelles ; le reste du voyage est une illusion déterministe.

## Goals / Non-Goals

**Goals:**
- Timeline figée en base à l'enregistrement : tous les spectateurs voient la même chose, stable au rechargement.
- Position calculée uniquement à partir de l'heure courante (aucun état serveur évolutif).
- Mode test sans effet sur les données réelles.
- Empreinte mémoire faible, schéma compatible SQLite et PostgreSQL.

**Non-Goals:**
- Authentification, comptes, rôles, CSRF.
- Temps réel serveur (WebSocket, SSE) ; SPA ; chaîne de build front.
- Géocodage en ligne ou requête sortante vers une URL saisie.
- Plusieurs tournées ou historique des années précédentes.

## Decisions

**1. Une table `tour_stop` unique, triée par `arrival_time`**
Chaque ligne a un `type` (`START`, `ANCHOR`, `FAKE`, `END`), nom, pays, latitude, longitude, heure UTC. Une table `tour_config` (une ligne) porte le décalage de décollage (3 h) et la fin. Alternative écartée : tables séparées par type, plus lourdes pour un parcours linéaire.

**2. Longitude continue, monotone décroissante**
NZ ≈ +175°, San Francisco ≈ −122°. Pas de saut de ligne de date : la validation « heure croissante ⇒ longitude strictement décroissante » est une simple comparaison. Les ancres doivent avoir une longitude > −122°.

**3. Génération à l'enregistrement, seed non nécessaire**
Les capitales fictives sont tirées une fois (`Random` standard) puis persistées. Une régénération n'a lieu que si l'admin modifie les ancres. Alternative écartée : tirage seedé à la lecture, inutile puisque le résultat est stocké.

**4. Choix des capitales par segment**
Pour chaque segment entre deux points (NZ→A1, A1→A2, …, dernière ancre→San Francisco), le trajet est une droite en longitude/latitude continues (un grand cercle emprunterait le chemin le plus court, parfois vers l est). On retient les capitales de la table statique dont la longitude est strictement comprise entre les deux bouts et dont la latitude est à moins de 12° (puis 18°, 25°) de cette droite. Progression par pas : à chaque étape, on choisit une ville dans la fenêtre de longitude correspondant à 2 minutes de trajet (en privilégiant sa moitié lointaine), le corridor de latitude s élargissant si la fenêtre est vide ; sans candidat, on prend la plus proche au-delà (océan). Heures d arrivée interpolées linéairement selon la longitude. Segment sans candidat : aucune étape fictive.

**5. Table de capitales statique en ressource**
Fichier JSON/CSV du classpath (~200 lignes : nom, pays, lat, lon), chargé à la demande lors de la génération, jamais en cache permanent. Alternative écartée : table en base, inutile pour des données constantes.

**6. Position = interpolation linéaire entre deux étapes**
Un service pur calcule, à partir d'un instant et de la liste triée des étapes, la position (lat/lon), l'étape précédente, la prochaine étape et les durées restantes. Avant T1−6 h : état `PREPARATION` (Rovaniemi). Après l'arrivée à San Francisco : état `TERMINE`. Cette logique est pure et testable sans Spring.

**7. Front : endpoint JSON de lecture + JavaScript léger**
`GET /api/tour` renvoie la liste des étapes (UTC) et l'heure serveur. Le navigateur calcule la position avec l'heure serveur corrigée du décalage d'horloge. Contrôleur REST documenté en OpenAPI (`@Tag`, `@Operation`, `@ApiResponse`).

**8. Mode test côté navigateur**
`?at=<ISO>` fixe l'instant simulé ; un facteur d'accélération (×1, ×60, ×600) fait avancer l'heure simulée. Aucun écrit serveur. Un bandeau « MODE TEST » est affiché.

**9. Pas de sécurité applicative**
Aucune dépendance Spring Security. Validation Bean Validation côté serveur sur le formulaire admin. Le port est publié sur toutes les interfaces (assumé par `copilot-instructions.md`).

**10. PWA minimale**
`manifest.webmanifest` + service worker qui met en cache les ressources statiques ; l'API n'est pas mise en cache (l'heure doit rester fraîche).

**11. Packaging**
`pom.xml` allégé, JaCoCo ajouté, `mvnw` committé (requis par le workflow), `Dockerfile` multi-étapes (Temurin 25, `-Xmx`, `-Djava.awt.headless=true`), `docker-compose.yml` avec PostgreSQL pour le profil `prod`.

## Risks / Trade-offs

- [`/admin` accessible à quiconque joint l'IP du Pi] → Choix assumé ; documenté dans le README, pas de contrôle d'accès ajouté.
- [Horloge du navigateur décalée] → L'heure serveur est fournie par `/api/tour` ; le client applique le décalage.
- [Segment très court sans capitale intermédiaire] → Le mini-décompte affiche directement la prochaine ancre.
- [Corridor de latitude trop strict, peu de candidats] → Tolérance élargie progressivement jusqu'à trouver des candidats, sinon aucune étape fictive.
- [Données de tournée modifiées après T1−6 h] → La régénération reste autorisée mais un avertissement s'affiche si la tournée est déjà commencée.
- [Dépendance native SQLite sur arm64] → `sqlite-jdbc` fournit les binaires arm64 ; vérifié au build Docker.
