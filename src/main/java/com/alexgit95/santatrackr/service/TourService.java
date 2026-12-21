package com.alexgit95.santatrackr.service;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourConfig;
import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.repository.TourConfigRepository;
import com.alexgit95.santatrackr.repository.TourStopRepository;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TourService {

    private final TourStopRepository stopRepository;
    private final TourConfigRepository configRepository;
    private final TourTimelineGenerator generator;
    private final EntityManager entityManager;

    public TourService(TourStopRepository stopRepository, TourConfigRepository configRepository,
                       TourTimelineGenerator generator, EntityManager entityManager) {
        this.stopRepository = stopRepository;
        this.configRepository = configRepository;
        this.generator = generator;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<TourStop> findStops() {
        return stopRepository.findAllByOrderByArrivalTimeAsc();
    }

    @Transactional(readOnly = true)
    public List<TourStop> findAnchors() {
        return findStops().stream().filter(stop -> stop.getType() == StopType.ANCHOR).toList();
    }

    @Transactional(readOnly = true)
    public boolean isStarted(Instant now) {
        List<TourStop> stops = findStops();
        return !stops.isEmpty() && !now.isBefore(stops.get(0).getArrivalTime());
    }

    /**
     * Regénère la timeline si le décollage enregistré ne correspond plus au délai configuré
     * (tournée saisie avant un changement de délai). Les destinations réelles sont conservées.
     *
     * @return {@code true} si la timeline a été regénérée
     */
    @Transactional
    public boolean realignTakeoff(Instant now) {
        List<TourStop> stops = findStops();
        List<TourStop> anchors = stops.stream().filter(stop -> stop.getType() == StopType.ANCHOR).toList();
        if (anchors.isEmpty()) {
            return false;
        }
        Instant expected = anchors.get(0).getArrivalTime().minus(TourPlaces.TAKEOFF_OFFSET_HOURS, ChronoUnit.HOURS);
        TourStop first = stops.get(0);
        if (first.getType() == StopType.START && first.getArrivalTime().equals(expected)) {
            return false;
        }
        replace(anchors.stream().map(a -> new AnchorInput(a.getName(), a.getCountry(), a.getLatitude(),
                a.getLongitude(), a.getArrivalTime())).toList(), now);
        return true;
    }

    /** Remplace la timeline existante par une nouvelle, tirage des capitales fictives compris. */
    @Transactional
    public void replace(List<AnchorInput> anchors, Instant now) {
        List<TourStop> timeline = generator.generate(anchors);
        stopRepository.deleteAllInBatch();
        // La suppression groupée ignore le contexte : sans cela, les anciennes entités entrent en conflit avec les nouvelles (ids réutilisés par SQLite).
        entityManager.clear();
        stopRepository.saveAll(timeline);

        TourConfig config = configRepository.findAll().stream().findFirst()
                .orElseGet(() -> new TourConfig(TourPlaces.TAKEOFF_OFFSET_HOURS, now));
        config.setTakeoffOffsetHours(TourPlaces.TAKEOFF_OFFSET_HOURS);
        config.setUpdatedAt(now);
        configRepository.save(config);
    }
}
