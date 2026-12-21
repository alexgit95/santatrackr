# Santatrackr

Application publique de suivi fictif du Père Noël le soir du 24 décembre : carte, décomptes et étapes fictives. L'administrateur renseigne 1 à 3 destinations réelles (lieu + heure) ; le reste du parcours est simulé.

## Principe du parcours

- Avant le décollage (6 h avant la première heure) : « le Père Noël prépare son traîneau » à Rovaniemi. Une vidéo YouTube d'attente est affichée (lecture manuelle) jusqu'au décollage ; elle l'est aussi quand aucune tournée n'est enregistrée. L'identifiant de la vidéo se change dans `templates/index.html` (`data-src` et lien de secours).
- Départ de Nouvelle-Zélande, déplacement d'est en ouest, arrivée à San Francisco à minuit (heure de Paris).
- Les destinations réelles sont atteintes à l'heure exacte saisie ; les escales intermédiaires (capitales et grandes villes) sont tirées au sort une seule fois à l'enregistrement et figées en base.
- Le générateur vise une escale au maximum toutes les 2 minutes. Cet écart peut être dépassé là où aucune ville n'existe (traverse de l'Atlantique, par exemple).

## Administration (`/admin`)

Saisie de 1 à 3 destinations (nom, pays, latitude, longitude, heure en Europe/Paris). Règles vérifiées côté serveur :

- 1 à 3 destinations, heures distinctes ;
- longitude strictement décroissante quand l'heure augmente ;
- toutes à l'est de San Francisco (longitude > -122,4194) ;
- dernière arrivée avant minuit (Paris) du jour de la dernière destination.

Chaque enregistrement régénère la timeline (nouveau tirage des capitales fictives). Au démarrage, une tournée dont le décollage ne correspond pas au délai configuré (6 h) est régénérée automatiquement ; les destinations réelles sont conservées.

## Page publique (`/`)

- Carte OpenStreetMap assombrie (Leaflet) avec le traîneau, la trace du trajet déjà parcouru et les escales visitées.
- Avant le décollage : « Le Père Noël prépare son traîneau » à Rovaniemi, avec le décompte jusqu'au décollage.
- En vol : décompte jusqu'à la prochaine escale (nom + pays), second décompte permanent jusqu'à la prochaine destination réelle (masqué quand c'est déjà la prochaine escale), message à chaque arrivée, bouton « Recentrer » si la carte a été déplacée.
- Les destinations enregistrées sont toujours affichées (maison animée + nom). Le zoom cadre en continu le traîneau et la prochaine destination : plus le Père Noël approche, plus la carte zoome. Un déplacement manuel de la carte suspend ce cadrage jusqu'au bouton « Recentrer ».
- Bouton « Afficher / Masquer le chemin restant » : un appui trace le trajet restant jusqu'à la prochaine destination réelle et cadre la carte dessus ; un second appui le masque.
- Un zoom manuel est conservé : la carte continue de suivre le traîneau au niveau choisi, jusqu'à l'appui sur « Recentrer ».
- Après l'arrivée à San Francisco : message de fin.
- Sans tournée enregistrée : message d'attente.
- L'heure de référence est celle du serveur (l'horloge du navigateur n'a pas d'importance).

### Mode test

Sans effet sur les données enregistrées, tout se passe dans le navigateur :

- `/?at=2026-12-24T21:00:00%2B01:00` : simule cet instant (ISO 8601 avec décalage ; `+` s'écrit `%2B` dans l'URL) ;
- `/?test` : mode test à l'heure actuelle ;
- `speed=60` dans l'URL, ou les boutons x1 / x60 / x600 du bandeau jaune « MODE TEST », accélère le temps.

## API

`GET /api/tour` renvoie l'heure serveur (UTC), le lieu d'attente et les étapes (type `START`, `ANCHOR`, `FAKE`, `END`, heures UTC). Réponse `404` si aucune tournée n'est enregistrée. Aucune documentation en ligne n'est exposée : les annotations OpenAPI restent dans le code.

## PWA

Manifest et service worker minimal : les ressources statiques sont servies en priorité par le réseau, avec le cache en secours. `/api/*` et `/admin` ne sont jamais mis en cache. La carte (tuiles OpenStreetMap) et Leaflet (unpkg) sont chargés depuis Internet.

## Accès et sécurité

Aucune authentification applicative : l'application est protégée en amont par Cloudflare. Le port `8080` est publié sur toutes les interfaces : toute personne connaissant l'IP de la machine accède aussi à `/admin`. Ne jamais rediriger ce port vers Internet.

## Profils

| Profil | Base | Usage |
|---|---|---|
| `dev` (défaut) | SQLite (`./santatrackr-dev.db`) | développement local |
| `prod` | PostgreSQL | Docker Compose |

Variables du profil `prod` : `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`.

## Lancer

```bash
# Développement
./mvnw spring-boot:run

# Production (Docker Compose, image publiée sur Docker Hub par la GitHub Action)
SANTATRACKR_IMAGE=moncompte/santatrackr:latest DB_PASSWORD=change-me docker compose up -d

# Construire l'image en local au lieu de la télécharger (Dockerfile requis)
SANTATRACKR_IMAGE=santatrackr:local DB_PASSWORD=change-me \
  docker compose -f docker-compose.yml -f docker-compose.build.yml up -d --build
```

Avec un gestionnaire comme Arcane, seul `docker-compose.yml` est copié dans le dossier du projet : il télécharge l'image publiée et n'a pas besoin du `Dockerfile`. Renseigner `SANTATRACKR_IMAGE` et `DB_PASSWORD` dans les variables d'environnement du projet.

## Tests

```bash
./mvnw clean test   # rapport JaCoCo : target/site/jacoco/
```
