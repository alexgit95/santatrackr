## ADDED Requirements

### Requirement: Structure du parcours
Le système SHALL construire un parcours ordonné par heure : départ en Nouvelle-Zélande, destinations réelles, capitales fictives intermédiaires, arrivée à San Francisco à minuit heure de Paris.

#### Scenario: Parcours avec une destination
- **WHEN** une seule destination réelle est enregistrée
- **THEN** le parcours contient le départ, des capitales fictives, la destination et l'arrivée à San Francisco

#### Scenario: Arrivée finale
- **WHEN** le parcours est généré
- **THEN** l'étape finale est San Francisco avec l'heure correspondant à minuit à Paris

### Requirement: Heure de décollage
Le système SHALL fixer le décollage de Nouvelle-Zélande 3 heures avant l'heure de la première destination réelle.

#### Scenario: Calcul du décollage
- **WHEN** la première destination est à 20:00 heure de Paris
- **THEN** le décollage est à 17:00 heure de Paris

### Requirement: Capitales fictives figées
Le système SHALL tirer au sort les capitales intermédiaires une seule fois à l'enregistrement et les persister avec nom, pays, coordonnées et heure d'arrivée.

#### Scenario: Stabilité
- **WHEN** la timeline est consultée plusieurs fois
- **THEN** les mêmes capitales aux mêmes heures sont renvoyées

#### Scenario: Régénération
- **WHEN** l'administrateur modifie les destinations
- **THEN** les capitales fictives précédentes sont remplacées par un nouveau tirage

### Requirement: Cohérence géographique des capitales
Le système SHALL choisir pour chaque segment des capitales dont la longitude est comprise entre celles des deux extrémités du segment, triées par longitude décroissante, et dont la latitude est proche de l'arc entre ces extrémités.

#### Scenario: Ordre est vers ouest
- **WHEN** la timeline est générée
- **THEN** la longitude des étapes est strictement décroissante selon l'heure

#### Scenario: Segment sans candidat
- **WHEN** aucune capitale ne convient pour un segment
- **THEN** le segment ne contient aucune étape fictive

### Requirement: Heures d'arrivée exactes aux étapes réelles
Le système SHALL conserver exactement l'heure saisie pour les destinations réelles et interpoler les heures des capitales fictives entre leurs voisines.

#### Scenario: Heure d'une destination réelle
- **WHEN** la timeline est générée
- **THEN** l'heure de chaque destination réelle est identique à l'heure saisie

### Requirement: Calcul de position selon l'heure
Le système SHALL déterminer, pour un instant donné et sans état serveur évolutif, l'état du parcours (PREPARATION, EN_VOL, TERMINE), la position interpolée, l'étape précédente et la prochaine étape.

#### Scenario: Avant le décollage
- **WHEN** l'instant est antérieur au décollage
- **THEN** l'état est PREPARATION et le lieu affiché est Rovaniemi

#### Scenario: En vol entre deux étapes
- **WHEN** l'instant se situe entre deux étapes
- **THEN** la position est interpolée entre elles et la prochaine étape est identifiée

#### Scenario: Après l'arrivée
- **WHEN** l'instant est postérieur à l'arrivée à San Francisco
- **THEN** l'état est TERMINE et la position est San Francisco

### Requirement: Heures en UTC
Le système SHALL stocker toutes les heures de la timeline en UTC.

#### Scenario: Lecture de l'API
- **WHEN** un client lit la timeline
- **THEN** les heures sont fournies en UTC (ISO 8601)

### Requirement: API de lecture
Le système SHALL exposer `GET /api/tour` renvoyant l'heure serveur et la liste des étapes (type, nom, pays, latitude, longitude, heure UTC), documenté en OpenAPI.

#### Scenario: Timeline disponible
- **WHEN** un client appelle `GET /api/tour` et qu'une tournée est enregistrée
- **THEN** la réponse est 200 avec l'heure serveur et les étapes

#### Scenario: Aucune tournée
- **WHEN** aucune tournée n'est enregistrée
- **THEN** la réponse est 404
