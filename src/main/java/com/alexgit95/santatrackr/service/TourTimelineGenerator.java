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

    private static final double[] LATITUDE_TOLERANCES = {12, 18, 25};
    private static final double LONGITUDE_MARGIN = 0.5;
    private static final long MINUTES_PER_STOP = 30;
    private static final int MAX_STOPS_PER_SEGMENT = 12;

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
        int desired = (int) Math.min(MAX_STOPS_PER_SEGMENT, duration.toMinutes() / MINUTES_PER_STOP);
        if (desired == 0) {
            return List.of();
        }

        List<Capital> candidates = List.of();
        for (double tolerance : LATITUDE_TOLERANCES) {
            candidates = pool.stream()
                    .filter(c -> c.longitude() < lonFrom - LONGITUDE_MARGIN && c.longitude() > lonTo + LONGITUDE_MARGIN)
                    .filter(c -> !used.contains(normalize(c.name())))
                    .filter(c -> Math.abs(c.latitude() - GeoUtils.latitudeAt(from.getLatitude(), lonFrom,
                            to.getLatitude(), lonTo, c.longitude())) <= tolerance)
                    .toList();
            if (candidates.size() >= desired) {
                break;
            }
        }

        List<Capital> shuffled = new ArrayList<>(candidates);
        for (int i = shuffled.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Capital swap = shuffled.get(i);
            shuffled.set(i, shuffled.get(j));
            shuffled.set(j, swap);
        }
        List<Capital> picked = new ArrayList<>(shuffled.subList(0, Math.min(desired, shuffled.size())));
        picked.sort(Comparator.comparingDouble(Capital::longitude).reversed());

        List<TourStop> stops = new ArrayList<>();
        double previousLon = lonFrom;
        for (Capital capital : picked) {
            if (capital.longitude() >= previousLon) {
                continue;
            }
            previousLon = capital.longitude();
            used.add(normalize(capital.name()));
            double fraction = (lonFrom - capital.longitude()) / (lonFrom - lonTo);
            Instant arrival = from.getArrivalTime()
                    .plusMillis(Math.round(duration.toMillis() * fraction));
            stops.add(toStop(StopType.FAKE, capital, arrival));
        }
        return stops;
    }

    private static TourStop toStop(StopType type, Capital capital, Instant arrival) {
        return new TourStop(type, capital.name(), capital.country(), capital.latitude(), capital.longitude(),
                arrival);
    }

    private static String normalize(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
