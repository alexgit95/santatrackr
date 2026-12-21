package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class TourValidatorTest {

    private static Instant paris(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute).atZone(TourPlaces.PARIS).toInstant();
    }

    private static AnchorInput anchor(String name, double lon, Instant arrival) {
        return new AnchorInput(name, "Pays", 45.0, lon, arrival);
    }

    @Test
    void acceptsValidTour() {
        List<AnchorInput> anchors = List.of(
                anchor("Rome", 12.5, paris(24, 19, 0)),
                anchor("Paris", 2.35, paris(24, 21, 0)),
                anchor("Brest", -4.5, paris(24, 23, 30)));

        assertThat(TourValidator.validate(anchors)).isEmpty();
    }

    @Test
    void acceptsUnsortedInput() {
        List<AnchorInput> anchors = List.of(
                anchor("Paris", 2.35, paris(24, 21, 0)),
                anchor("Rome", 12.5, paris(24, 19, 0)));

        assertThat(TourValidator.validate(anchors)).isEmpty();
    }

    @Test
    void rejectsNoDestination() {
        assertThat(TourValidator.validate(List.of())).containsExactly("Au moins une destination est requise.");
    }

    @Test
    void rejectsMoreThanThreeDestinations() {
        List<AnchorInput> anchors = List.of(
                anchor("A", 50, paris(24, 18, 0)), anchor("B", 40, paris(24, 19, 0)),
                anchor("C", 30, paris(24, 20, 0)), anchor("D", 20, paris(24, 21, 0)));

        assertThat(TourValidator.validate(anchors)).containsExactly("Trois destinations maximum.");
    }

    @Test
    void rejectsIdenticalTimes() {
        List<AnchorInput> anchors = List.of(
                anchor("Rome", 12.5, paris(24, 20, 0)), anchor("Paris", 2.35, paris(24, 20, 0)));

        assertThat(TourValidator.validate(anchors)).anyMatch(e -> e.contains("même heure"));
    }

    @Test
    void rejectsLongitudeThatDoesNotDecreaseWithTime() {
        List<AnchorInput> anchors = List.of(
                anchor("Paris", 2.35, paris(24, 19, 0)), anchor("Rome", 12.5, paris(24, 21, 0)));

        assertThat(TourValidator.validate(anchors)).anyMatch(e -> e.contains("Rome") && e.contains("ouest"));
    }

    @Test
    void rejectsDestinationEastOfNewZealand() {
        List<AnchorInput> anchors = List.of(anchor("Fidji", 178.0, paris(24, 20, 0)));

        assertThat(TourValidator.validate(anchors)).anyMatch(e -> e.contains("Fidji"));
    }

    @Test
    void rejectsDestinationWestOfSanFrancisco() {
        List<AnchorInput> anchors = List.of(anchor("Honolulu", -157.8, paris(24, 20, 0)));

        assertThat(TourValidator.validate(anchors)).anyMatch(e -> e.contains("est de San Francisco"));
    }

    @Test
    void rejectsArrivalAfterMidnightInParis() {
        List<AnchorInput> anchors = List.of(
                anchor("Rome", 12.5, paris(24, 22, 0)), anchor("Paris", 2.35, paris(25, 0, 30)));

        assertThat(TourValidator.validate(anchors)).anyMatch(e -> e.contains("Paris") && e.contains("minuit"));
    }

    @Test
    void acceptsLastMinuteBeforeMidnight() {
        List<AnchorInput> anchors = List.of(anchor("Paris", 2.35, paris(24, 23, 59)));

        assertThat(TourValidator.validate(anchors)).isEmpty();
    }
}
