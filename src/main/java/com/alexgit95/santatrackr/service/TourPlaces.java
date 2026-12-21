package com.alexgit95.santatrackr.service;

import java.time.ZoneId;

/** Constantes géographiques et horaires du parcours. */
public final class TourPlaces {

    public static final ZoneId PARIS = ZoneId.of("Europe/Paris");
    public static final int TAKEOFF_OFFSET_HOURS = 6;

    public static final Capital START = new Capital("Wellington", "Nouvelle-Zélande", -41.29, 174.78);
    public static final Capital END = new Capital("San Francisco", "États-Unis", 37.77, -122.42);
    public static final Capital ROVANIEMI = new Capital("Rovaniemi", "Finlande", 66.50, 25.73);

    private TourPlaces() {
    }
}
