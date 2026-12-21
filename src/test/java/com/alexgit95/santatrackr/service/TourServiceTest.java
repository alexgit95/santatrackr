package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourConfig;
import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.repository.TourConfigRepository;
import com.alexgit95.santatrackr.repository.TourStopRepository;
import jakarta.persistence.EntityManager;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TourServiceTest {

    private static final Instant NOW = Instant.parse("2026-12-24T12:00:00Z");

    @Mock
    private TourStopRepository stopRepository;
    @Mock
    private TourConfigRepository configRepository;
    @Mock
    private TourTimelineGenerator generator;
    @Mock
    private EntityManager entityManager;

    private TourService service() {
        return new TourService(stopRepository, configRepository, generator, entityManager);
    }

    private static TourStop stop(StopType type, Instant arrival) {
        return new TourStop(type, type.name(), "Pays", 0, 0, arrival);
    }

    @Test
    void replaceDeletesOldStopsAndSavesGeneratedTimeline() {
        List<AnchorInput> anchors = List.of(new AnchorInput("Paris", "France", 48.8, 2.3, NOW));
        List<TourStop> timeline = List.of(stop(StopType.START, NOW), stop(StopType.END, NOW.plusSeconds(60)));
        when(generator.generate(anchors)).thenReturn(timeline);
        when(configRepository.findAll()).thenReturn(List.of());

        service().replace(anchors, NOW);

        InOrder order = inOrder(stopRepository, entityManager);
        order.verify(stopRepository).deleteAllInBatch();
        order.verify(entityManager).clear();
        order.verify(stopRepository).saveAll(timeline);
    }

    @Test
    void replaceCreatesConfigWithSixHoursTakeoffOffset() {
        List<AnchorInput> anchors = List.of(new AnchorInput("Paris", "France", 48.8, 2.3, NOW));
        when(generator.generate(anchors)).thenReturn(List.of());
        when(configRepository.findAll()).thenReturn(List.of());

        service().replace(anchors, NOW);

        ArgumentCaptor<TourConfig> captor = ArgumentCaptor.forClass(TourConfig.class);
        verify(configRepository).save(captor.capture());
        assertThat(captor.getValue().getTakeoffOffsetHours()).isEqualTo(6);
        assertThat(captor.getValue().getUpdatedAt()).isEqualTo(NOW);
    }

    @Test
    void replaceUpdatesExistingConfig() {
        TourConfig existing = new TourConfig(3, NOW.minusSeconds(100));
        when(generator.generate(any())).thenReturn(List.of());
        when(configRepository.findAll()).thenReturn(List.of(existing));

        service().replace(List.of(new AnchorInput("Paris", "France", 48.8, 2.3, NOW)), NOW);

        verify(configRepository).save(existing);
        assertThat(existing.getUpdatedAt()).isEqualTo(NOW);
        assertThat(existing.getTakeoffOffsetHours()).isEqualTo(6);
    }

    @Test
    void findAnchorsKeepsOnlyRealDestinations() {
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of(
                stop(StopType.START, NOW), stop(StopType.ANCHOR, NOW.plusSeconds(10)),
                stop(StopType.FAKE, NOW.plusSeconds(20)), stop(StopType.END, NOW.plusSeconds(30))));

        assertThat(service().findAnchors()).extracting(TourStop::getType).containsExactly(StopType.ANCHOR);
    }

    @Test
    void isStartedDependsOnFirstStopTime() {
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of(stop(StopType.START, NOW)));

        assertThat(service().isStarted(NOW.minusSeconds(1))).isFalse();
        assertThat(service().isStarted(NOW)).isTrue();
    }

    @Test
    void isStartedIsFalseWithoutTour() {
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of());

        assertThat(service().isStarted(NOW)).isFalse();
    }

    @Test
    void realignTakeoffKeepsTourWhenTakeoffIsSixHoursBeforeFirstAnchor() {
        Instant anchor = NOW.plus(Duration.ofHours(10));
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of(
                stop(StopType.START, anchor.minus(Duration.ofHours(6))), stop(StopType.ANCHOR, anchor),
                stop(StopType.END, anchor.plus(Duration.ofHours(3)))));

        assertThat(service().realignTakeoff(NOW)).isFalse();

        verify(stopRepository, never()).deleteAllInBatch();
    }

    @Test
    void realignTakeoffRegeneratesTourSavedWithAnOlderDelay() {
        Instant anchor = NOW.plus(Duration.ofHours(10));
        TourStop real = new TourStop(StopType.ANCHOR, "Paris", "France", 48.8, 2.3, anchor);
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of(
                stop(StopType.START, anchor.minus(Duration.ofHours(3))), real,
                stop(StopType.END, anchor.plus(Duration.ofHours(3)))));
        List<TourStop> timeline = List.of(stop(StopType.START, anchor.minus(Duration.ofHours(6))), real);
        when(generator.generate(List.of(new AnchorInput("Paris", "France", 48.8, 2.3, anchor))))
                .thenReturn(timeline);
        when(configRepository.findAll()).thenReturn(List.of());

        assertThat(service().realignTakeoff(NOW)).isTrue();

        verify(stopRepository).deleteAllInBatch();
        verify(stopRepository).saveAll(timeline);
    }

    @Test
    void realignTakeoffDoesNothingWithoutAnchors() {
        when(stopRepository.findAllByOrderByArrivalTimeAsc()).thenReturn(List.of());

        assertThat(service().realignTakeoff(NOW)).isFalse();

        verify(stopRepository, never()).deleteAllInBatch();
    }
}
