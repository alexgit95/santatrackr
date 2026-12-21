package com.alexgit95.santatrackr.service;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import java.time.Duration;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import org.springframework.stereotype.Component;

/** Construit le parcours complet : départ, destinations réelles, capitales fictives, arrivée. */
@Component
public class TourTimelineGenerator {

    /** Dans la fenêtre de 2 minutes, on refuse les villes trop éloignées de la route. */
    private static final double[] WINDOW_TOLERANCES = {12, 18, 25, 40};
    /** Corridors de latitude essayés tour à tour hors fenêtre ; le dernier accepte n'importe quelle latitude. */
    private static final double[] LATITUDE_TOLERANCES = {12, 18, 25, 40, 180};
    private static final double LONGITUDE_MARGIN = 0.3;
    /** Écart maximal visé entre deux escales consécutives. */
    public static final long MAX_GAP_MINUTES = 2;

    private final CapitalCatalog catalog;

    public TourTimelineGenerator(CapitalCatalog catalog) {
        this.catalog = catalog;
    }

    /** Minuit à Paris suivant la première destination : heure d'arrivée à San Francisco. */
    public static Instant endTime(Instant firstAnchor) {
        return firstAnchor.atZone(TourPlaces.PARIS).toLocalDate().plusDays(1)
                .atStartOfDay(TourPlaces.PARIS).toInstant();
    }

    public List<TourStop> generate(List<AnchorInput> anchors) {
        return generate(anchors, new Random());
    }

    /** Les destinations doivent être triées par heure, validées au préalable. */
    public List<TourStop> generate(List<AnchorInput> anchors, Random random) {
        Instant first = anchors.get(0).arrival();
        List<TourStop> fixed = new ArrayList<>();
        fixed.add(toStop(StopType.START, TourPlaces.START,
                first.minus(TourPlaces.TAKEOFF_OFFSET_HOURS, ChronoUnit.HOURS)));
        for (AnchorInput anchor : anchors) {
            fixed.add(new TourStop(StopType.ANCHOR, anchor.name(), anchor.country(),
                    anchor.latitude(), anchor.longitude(), anchor.arrival()));
        }
        fixed.add(toStop(StopType.END, TourPlaces.END, endTime(first)));

        List<Capital> pool = catalog.load();
        Set<String> used = new HashSet<>();
        fixed.forEach(stop -> used.add(normalize(stop.getName())));

        List<TourStop> timeline = new ArrayList<>();
        for (int i = 0; i < fixed.size() - 1; i++) {
            timeline.add(fixed.get(i));
            timeline.addAll(fakeStops(fixed.get(i), fixed.get(i + 1), pool, used, random));
        }
        timeline.add(fixed.get(fixed.size() - 1));
        return timeline;
    }

    private List<TourStop> fakeStops(TourStop from, TourStop to, List<Capital> pool, Set<String> used,
                                     Random random) {
        double lonFrom = from.getLongitude();
        double lonTo = to.getLongitude();
        if (lonFrom <= lonTo) {
            return List.of();
        }
        Duration duration = Duration.between(from.getArrivalTime(), to.getArrivalTime());
        double total = lonFrom - lonTo;
        double step = total * MAX_GAP_MINUTES / Math.max(1, duration.toMinutes());

        List<TourStop> stops = new ArrayList<>();
        double current = lonFrom;
        while (current - lonTo > step) {
            Capital next = nextCapital(pool, used, random, from, to, current, step);
            if (next == null) {
                break;
            }
            current = next.longitude();
            used.add(normalize(next.name()));
            double fraction = (lonFrom - current) / total;
            stops.add(toStop(StopType.FAKE, next,
                    from.getArrivalTime().plusMillis(Math.round(duration.toMillis() * fraction))));
        }
        return stops;
    }

    /**
     * Choisit la prochaine escale dans la fenêtre de {@code step} degrés devant {@code current} (en privilégiant
     * sa moitié lointaine, pour limiter le nombre d'escales), en élargissant le corridor de latitude si besoin.
     * Sans candidat dans la fenêtre, prend la plus proche au-delà : l'écart dépasse alors le maximum visé.
     */
    private Capital nextCapital(List<Capital> pool, Set<String> used, Random random, TourStop from, TourStop to,
                                double current, double step) {
        double lonTo = to.getLongitude();
        for (double tolerance : WINDOW_TOLERANCES) {
            List<Capital> window = pool.stream()
                    .filter(c -> c.longitude() < current - LONGITUDE_MARGIN && c.longitude() >= current - step)
                    .filter(c -> c.longitude() > lonTo + LONGITUDE_MARGIN)
                    .filter(c -> !used.contains(normalize(c.name())))
                    .filter(c -> Math.abs(c.latitude() - GeoUtils.latitudeAt(from.getLatitude(), from.getLongitude(),
                            to.getLatitude(), lonTo, c.longitude())) <= tolerance)
                    .toList();
            if (window.isEmpty()) {
                continue;
            }
            List<Capital> far = window.stream().filter(c -> c.longitude() <= current - step / 2).toList();
            List<Capital> choices = far.isEmpty() ? window : far;
            return choices.get(random.nextInt(choices.size()));
        }
        for (double tolerance : LATITUDE_TOLERANCES) {
            Capital beyond = pool.stream()
                    .filter(c -> c.longitude() < current - step && c.longitude() > lonTo + LONGITUDE_MARGIN)
                    .filter(c -> !used.contains(normalize(c.name())))
                    .filter(c -> Math.abs(c.latitude() - GeoUtils.latitudeAt(from.getLatitude(), from.getLongitude(),
                            to.getLatitude(), lonTo, c.longitude())) <= tolerance)
                    .max(Comparator.comparingDouble(Capital::longitude))
                    .orElse(null);
            if (beyond != null) {
                return beyond;
            }
        }
        return null;
    }

    private static TourStop toStop(StopType type, Capital capital, Instant arrival) {
        return new TourStop(type, capital.name(), capital.country(), capital.latitude(), capital.longitude(),
                arrival);
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
