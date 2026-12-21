## ADDED Requirements

### Requirement: Page publique de suivi
Le système SHALL fournir une page publique, sans authentification, affichant une carte Leaflet avec le traîneau du Père Noël.

#### Scenario: Ouverture de la page
- **WHEN** un visiteur ouvre la page d'accueil
- **THEN** la carte et le traîneau à la position correspondant à l'heure courante sont affichés

### Requirement: Attente avant le décollage
Le système SHALL afficher « Le Père Noël prépare son traîneau » à Rovaniemi avec un décompte jusqu'au décollage tant que l'heure courante précède le décollage.

#### Scenario: Avant le décollage
- **WHEN** l'heure courante est antérieure au décollage
- **THEN** le message de préparation, Rovaniemi sur la carte et le décompte jusqu'au décollage sont affichés

### Requirement: Déplacement animé d'est en ouest
Le système SHALL déplacer le traîneau sur la carte selon la timeline, d'est en ouest, en arrivant à l'heure exacte de chaque destination réelle.

#### Scenario: Arrivée à une destination réelle
- **WHEN** l'heure courante atteint l'heure d'une destination réelle
- **THEN** le traîneau est positionné sur ce lieu

#### Scenario: Après le décollage
- **WHEN** l'heure courante dépasse le décollage
- **THEN** le traîneau part de Nouvelle-Zélande

### Requirement: Décompte vers la prochaine étape
Le système SHALL afficher un décompte jusqu'à la prochaine étape avec son nom et son pays, pour toutes les étapes (réelles et fictives).

#### Scenario: Prochaine capitale fictive
- **WHEN** la prochaine étape est une capitale fictive
- **THEN** son nom, son pays et le temps restant sont affichés

#### Scenario: Arrivée à une étape
- **WHEN** le décompte atteint zéro
- **THEN** l'étape visitée est affichée et le décompte passe à l'étape suivante

### Requirement: Fin du voyage
Le système SHALL afficher la fin du voyage à San Francisco après l'arrivée finale.

#### Scenario: Voyage terminé
- **WHEN** l'heure courante est postérieure à l'arrivée à San Francisco
- **THEN** le traîneau est à San Francisco et un message de fin est affiché

### Requirement: Horloge serveur
Le système SHALL corriger l'heure du navigateur avec l'heure serveur fournie par l'API.

#### Scenario: Horloge locale décalée
- **WHEN** l'horloge du navigateur est décalée
- **THEN** la position et les décomptes suivent l'heure serveur

### Requirement: Mode test
Le système SHALL permettre de simuler l'heure via `?at=<date ISO>` et un facteur d'accélération, sans modifier les données enregistrées.

#### Scenario: Heure simulée
- **WHEN** le visiteur ouvre la page avec `?at=2026-12-24T21:00:00+01:00`
- **THEN** la page affiche l'état du parcours à cet instant avec un bandeau « MODE TEST »

#### Scenario: Accélération
- **WHEN** le visiteur choisit un facteur ×60
- **THEN** l'heure simulée avance 60 fois plus vite et aucune donnée n'est écrite

### Requirement: Aucune tournée configurée
Le système SHALL afficher un message d'attente lorsqu'aucune tournée n'est enregistrée.

#### Scenario: Base vide
- **WHEN** aucune tournée n'est enregistrée
- **THEN** la page affiche un message indiquant que la tournée n'est pas encore annoncée

### Requirement: Installation PWA
Le système SHALL fournir un manifest et un service worker minimal mettant en cache les ressources statiques, sans mettre en cache `/api/tour`.

#### Scenario: Installation
- **WHEN** un visiteur installe l'application depuis son navigateur
- **THEN** elle s'ouvre en mode autonome avec les ressources statiques disponibles
