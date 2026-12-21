package com.alexgit95.santatrackr.web;

import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.service.TourPlaces;
import com.alexgit95.santatrackr.service.TourService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Clock;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tour")
@Tag(name = "Tournée", description = "Lecture du parcours du Père Noël")
public class TourApiController {

    private final TourService tourService;
    private final Clock clock;

    public TourApiController(TourService tourService, Clock clock) {
        this.tourService = tourService;
        this.clock = clock;
    }

    @GetMapping
    @Operation(summary = "Parcours complet", description = "Heure serveur (UTC) et étapes triées par heure d'arrivée.")
    @ApiResponse(responseCode = "200", description = "Parcours disponible",
            content = @Content(schema = @Schema(implementation = TourResponse.class)))
    @ApiResponse(responseCode = "404", description = "Aucune tournée enregistrée", content = @Content)
    @ApiResponse(responseCode = "500", description = "Erreur interne", content = @Content)
    public ResponseEntity<TourResponse> tour() {
        List<TourStop> stops = tourService.findStops();
        if (stops.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        TourResponse response = new TourResponse(clock.instant(), PlaceDto.from(TourPlaces.ROVANIEMI),
                stops.stream().map(StopDto::from).toList());
        return ResponseEntity.ok().header("Cache-Control", "no-store").body(response);
    }
}
