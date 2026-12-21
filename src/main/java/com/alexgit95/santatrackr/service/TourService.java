package com.alexgit95.santatrackr.service;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourConfig;
import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.repository.TourConfigRepository;
import com.alexgit95.santatrackr.repository.TourStopRepository;
import java.time.Instant;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TourService {

    private final TourStopRepository stopRepository;
    private final TourConfigRepository configRepository;
    private final TourTimelineGenerator generator;

    public TourService(TourStopRepository stopRepository, TourConfigRepository configRepository,
                       TourTimelineGenerator generator) {
        this.stopRepository = stopRepository;
        this.configRepository = configRepository;
        this.generator = generator;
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

    /** Remplace la timeline existante par une nouvelle, tirage des capitales fictives compris. */
    @Transactional
    public void replace(List<AnchorInput> anchors, Instant now) {
        List<TourStop> timeline = generator.generate(anchors);
        stopRepository.deleteAllInBatch();
        stopRepository.saveAll(timeline);

        TourConfig config = configRepository.findAll().stream().findFirst()
                .orElseGet(() -> new TourConfig(TourPlaces.TAKEOFF_OFFSET_HOURS, now));
        config.setTakeoffOffsetHours(TourPlaces.TAKEOFF_OFFSET_HOURS);
        config.setUpdatedAt(now);
        configRepository.save(config);
    }
}
