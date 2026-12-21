## ADDED Requirements

### Requirement: Saisie des destinations réelles
Le système SHALL fournir une page `/admin`, sans authentification applicative, permettant de saisir de 1 à 3 destinations réelles, chacune composée d'un lieu (nom, pays, latitude, longitude) et d'une heure d'arrivée.

#### Scenario: Enregistrement valide
- **WHEN** l'administrateur soumet 1 à 3 destinations valides
- **THEN** le système enregistre les destinations et régénère la timeline

#### Scenario: Aucune destination
- **WHEN** l'administrateur soumet le formulaire sans destination
- **THEN** le système refuse l'enregistrement avec un message d'erreur

#### Scenario: Plus de trois destinations
- **WHEN** l'administrateur soumet plus de 3 destinations
- **THEN** le système refuse l'enregistrement avec un message d'erreur

### Requirement: Validation du sens de déplacement
Le système SHALL valider côté serveur que les destinations, triées par heure, ont une longitude strictement décroissante et sont toutes à l'est de San Francisco.

#### Scenario: Longitudes incohérentes avec les heures
- **WHEN** une destination plus tardive a une longitude supérieure ou égale à la précédente
- **THEN** le système refuse l'enregistrement et indique les destinations en cause

#### Scenario: Destination à l'ouest de San Francisco
- **WHEN** une destination a une longitude inférieure ou égale à celle de San Francisco
- **THEN** le système refuse l'enregistrement

### Requirement: Validation des heures
Le système SHALL valider que les heures sont distinctes, que la dernière arrivée précède minuit (Europe/Paris) du jour concerné, et que l'écart entre deux destinations est strictement positif.

#### Scenario: Dernière arrivée après minuit
- **WHEN** l'heure de la dernière destination est postérieure à minuit heure de Paris
- **THEN** le système refuse l'enregistrement

#### Scenario: Heures identiques
- **WHEN** deux destinations ont la même heure
- **THEN** le système refuse l'enregistrement

### Requirement: Stockage des heures en UTC
Le système SHALL convertir les heures saisies (Europe/Paris) et les stocker en UTC.

#### Scenario: Saisie en heure de Paris
- **WHEN** l'administrateur saisit 22:00 heure de Paris
- **THEN** l'heure stockée correspond à l'instant UTC équivalent

### Requirement: Rechargement du formulaire
Le système SHALL réafficher les destinations enregistrées dans le formulaire pour modification.

#### Scenario: Ouverture de /admin
- **WHEN** l'administrateur ouvre `/admin` après un enregistrement
- **THEN** les destinations enregistrées sont préremplies
