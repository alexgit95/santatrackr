package com.alexgit95.santatrackr.web;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "Parcours complet et heure serveur")
public record TourResponse(
        @Schema(description = "Heure serveur (UTC), référence pour corriger l'horloge du navigateur") Instant serverTime,
        @Schema(description = "Lieu affiché avant le décollage") PlaceDto preparation,
        @Schema(description = "Étapes triées par heure d'arrivée") List<StopDto> stops) {
}
