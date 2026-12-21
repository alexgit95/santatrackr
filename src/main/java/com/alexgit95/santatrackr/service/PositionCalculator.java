package com.alexgit95.santatrackr.service;

import com.alexgit95.santatrackr.model.TourStop;
import java.time.Instant;
import java.util.List;

/** Calcule la position à partir de l'heure uniquement, sans état. */
public final class PositionCalculator {

    private PositionCalculator() {
    }

    /** {@code stops} doit être non vide et trié par heure d'arrivée. */
    public static TourPosition compute(List<TourStop> stops, Instant now) {
        TourStop first = stops.get(0);
        TourStop last = stops.get(stops.size() - 1);

        if (now.isBefore(first.getArrivalTime())) {
            return new TourPosition(TourPosition.Phase.PREPARATION, TourPlaces.ROVANIEMI.latitude(),
                    TourPlaces.ROVANIEMI.longitude(), null, first);
        }
        if (!now.isBefore(last.getArrivalTime())) {
            return new TourPosition(TourPosition.Phase.TERMINE, last.getLatitude(), last.getLongitude(), last, null);
        }

        for (int i = 0; i < stops.size() - 1; i++) {
            TourStop from = stops.get(i);
            TourStop to = stops.get(i + 1);
            if (now.isBefore(to.getArrivalTime())) {
                long total = to.getArrivalTime().toEpochMilli() - from.getArrivalTime().toEpochMilli();
                long elapsed = now.toEpochMilli() - from.getArrivalTime().toEpochMilli();
                double fraction = total == 0 ? 1 : (double) elapsed / total;
                return new TourPosition(TourPosition.Phase.EN_VOL,
                        GeoUtils.lerp(from.getLatitude(), to.getLatitude(), fraction),
                        GeoUtils.lerp(from.getLongitude(), to.getLongitude(), fraction), from, to);
            }
        }
        return new TourPosition(TourPosition.Phase.TERMINE, last.getLatitude(), last.getLongitude(), last, null);
    }
}
