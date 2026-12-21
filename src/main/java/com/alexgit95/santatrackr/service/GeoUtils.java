package com.alexgit95.santatrackr.service;

/** Géométrie du trajet : interpolation linéaire en longitude/latitude (droite sur la carte Leaflet). */
public final class GeoUtils {

    private GeoUtils() {
    }

    public static double lerp(double from, double to, double fraction) {
        return from + (to - from) * fraction;
    }

    /** Latitude de la droite entre deux points pour une longitude donnée. */
    public static double latitudeAt(double lat1, double lon1, double lat2, double lon2, double lon) {
        if (lon1 == lon2) {
            return lat1;
        }
        return lerp(lat1, lat2, (lon - lon1) / (lon2 - lon1));
    }
}
