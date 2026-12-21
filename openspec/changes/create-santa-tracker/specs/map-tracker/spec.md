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

### Requirement: Vidéo d'attente
Le système SHALL afficher une vidéo YouTube intégrée (lecture manuelle) tant que la tournée n'est pas lancée, c'est-à-dire avant le décollage ou lorsqu'aucune tournée n'est enregistrée, et SHALL la retirer dès le décollage.

#### Scenario: Avant le décollage
- **WHEN** l'heure courante est antérieure au décollage
- **THEN** la vidéo d'attente est affichée sans démarrer automatiquement

#### Scenario: Aucune tournée
- **WHEN** aucune tournée n'est enregistrée
- **THEN** la vidéo d'attente est affichée avec le message d'attente

#### Scenario: Décollage
- **WHEN** l'heure courante atteint le décollage
- **THEN** la vidéo est retirée et sa lecture s'arrête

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

### Requirement: Décompte vers la destination réelle
Le système SHALL afficher en permanence un décompte jusqu'à la prochaine destination réelle, distinct de celui de la prochaine escale.

#### Scenario: Escale fictive en cours
- **WHEN** la prochaine escale est une capitale fictive et qu'une destination réelle est à venir
- **THEN** un second décompte indique le temps restant avant cette destination réelle

### Requirement: Destinations visibles et cadrage automatique
Le système SHALL afficher en permanence sur la carte les destinations réelles enregistrées avec leur nom, et SHALL ajuster le zoom pour cadrer le traîneau et la prochaine destination réelle (ou la prochaine escale s'il n'en reste aucune), tant que le visiteur n'a pas déplacé la carte.

#### Scenario: Destination à venir
- **WHEN** la page est ouverte avant l'arrivée à une destination réelle
- **THEN** cette destination est visible sur la carte avec son nom

#### Scenario: Approche
- **WHEN** le traîneau se rapproche de la prochaine destination réelle
- **THEN** le zoom augmente pour garder le traîneau et la destination dans la vue

#### Scenario: Carte déplacée manuellement
- **WHEN** le visiteur déplace la carte
- **THEN** le cadrage automatique est suspendu jusqu'à l'appui sur « Recentrer »

#### Scenario: Zoom manuel
- **WHEN** le visiteur modifie le zoom
- **THEN** son niveau de zoom est conservé, la carte continue de suivre le traîneau, et le cadrage automatique ne reprend qu'après l'appui sur « Recentrer »

### Requirement: Aperçu du chemin restant
Le système SHALL proposer un bouton qui affiche ou masque, à chaque appui, le chemin restant jusqu'à la prochaine destination réelle ; tant que le chemin est affiché, la carte cadre l'ensemble de ce chemin.

#### Scenario: Affichage du chemin
- **WHEN** le visiteur appuie sur le bouton alors qu'une destination réelle est à venir
- **THEN** le chemin restant est tracé et la carte se cadre sur l'ensemble de ce chemin

#### Scenario: Masquage du chemin
- **WHEN** le visiteur appuie de nouveau sur le bouton
- **THEN** le tracé disparaît et le cadrage habituel reprend

#### Scenario: Plus de destination réelle à venir
- **WHEN** toutes les destinations réelles ont été atteintes
- **THEN** le bouton n'est pas affiché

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
