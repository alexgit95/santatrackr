package com.alexgit95.santatrackr.web;

import com.alexgit95.santatrackr.service.Capital;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Lieu fixe affiché avant le décollage")
public record PlaceDto(String name, String country, double latitude, double longitude) {

    public static PlaceDto from(Capital capital) {
        return new PlaceDto(capital.name(), capital.country(), capital.latitude(), capital.longitude());
    }
}
