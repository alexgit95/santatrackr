package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class PositionCalculatorTest {

    private static final Instant T0 = Instant.parse("2026-12-24T16:00:00Z");

    private final List<TourStop> stops = List.of(
            new TourStop(StopType.START, "Wellington", "Nouvelle-Zélande", 0, 100, T0),
            new TourStop(StopType.ANCHOR, "Paris", "France", 10, 80, T0.plusSeconds(600)),
            new TourStop(StopType.END, "San Francisco", "États-Unis", 20, 60, T0.plusSeconds(1200)));

    @Test
    void beforeTakeoffIsPreparationInRovaniemi() {
        TourPosition position = PositionCalculator.compute(stops, T0.minusSeconds(1));

        assertThat(position.phase()).isEqualTo(TourPosition.Phase.PREPARATION);
        assertThat(position.latitude()).isEqualTo(TourPlaces.ROVANIEMI.latitude());
        assertThat(position.longitude()).isEqualTo(TourPlaces.ROVANIEMI.longitude());
        assertThat(position.previous()).isNull();
        assertThat(position.next().getName()).isEqualTo("Wellington");
    }

    @Test
    void atTakeoffTheSleighIsAtTheStart() {
        TourPosition position = PositionCalculator.compute(stops, T0);

        assertThat(position.phase()).isEqualTo(TourPosition.Phase.EN_VOL);
        assertThat(position.longitude()).isEqualTo(100);
        assertThat(position.next().getName()).isEqualTo("Paris");
    }

    @Test
    void inFlightInterpolatesBetweenStops() {
        TourPosition position = PositionCalculator.compute(stops, T0.plusSeconds(300));

        assertThat(position.phase()).isEqualTo(TourPosition.Phase.EN_VOL);
        assertThat(position.latitude()).isEqualTo(5);
        assertThat(position.longitude()).isEqualTo(90);
        assertThat(position.previous().getName()).isEqualTo("Wellington");
        assertThat(position.next().getName()).isEqualTo("Paris");
    }

    @Test
    void atAnchorTimeThePositionIsTheAnchor() {
        TourPosition position = PositionCalculator.compute(stops, T0.plusSeconds(600));

        assertThat(position.latitude()).isEqualTo(10);
        assertThat(position.longitude()).isEqualTo(80);
        assertThat(position.previous().getName()).isEqualTo("Paris");
        assertThat(position.next().getName()).isEqualTo("San Francisco");
    }

    @Test
    void atAndAfterArrivalTheTourIsFinished() {
        TourPosition atEnd = PositionCalculator.compute(stops, T0.plusSeconds(1200));
        TourPosition after = PositionCalculator.compute(stops, T0.plusSeconds(5000));

        assertThat(atEnd.phase()).isEqualTo(TourPosition.Phase.TERMINE);
        assertThat(after.phase()).isEqualTo(TourPosition.Phase.TERMINE);
        assertThat(after.longitude()).isEqualTo(60);
        assertThat(after.next()).isNull();
    }
}
