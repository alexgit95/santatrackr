package com.alexgit95.santatrackr.web;

import com.alexgit95.santatrackr.model.TourStop;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Étape du parcours (heure d'arrivée en UTC)")
public record StopDto(
        @Schema(description = "START, ANCHOR, FAKE ou END") String type,
        String name,
        String country,
        double latitude,
        double longitude,
        Instant arrival) {

    public static StopDto from(TourStop stop) {
        return new StopDto(stop.getType().name(), stop.getName(), stop.getCountry(), stop.getLatitude(),
                stop.getLongitude(), stop.getArrivalTime());
    }
}
