package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.Test;

class TourTimelineGeneratorTest {

    private static final Instant ROME_TIME = paris(2026, 12, 24, 19, 0);
    private static final Instant PARIS_TIME = paris(2026, 12, 24, 21, 0);

    private final TourTimelineGenerator generator = new TourTimelineGenerator(new CapitalCatalog());

    private static Instant paris(int year, int month, int day, int hour, int minute) {
        return LocalDateTime.of(year, month, day, hour, minute).atZone(TourPlaces.PARIS).toInstant();
    }

    private static List<AnchorInput> twoAnchors() {
        return List.of(
                new AnchorInput("Rome", "Italie", 41.9, 12.5, ROME_TIME),
                new AnchorInput("Lyon", "France", 45.76, 4.84, PARIS_TIME));
    }

    @Test
    void startsInNewZealandSixHoursBeforeFirstAnchor() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(1));

        TourStop start = timeline.get(0);
        assertThat(start.getType()).isEqualTo(StopType.START);
        assertThat(start.getName()).isEqualTo("Wellington");
        assertThat(start.getArrivalTime()).isEqualTo(ROME_TIME.minus(Duration.ofHours(6)));
    }

    @Test
    void endsInSanFranciscoAtMidnightInParis() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(1));

        TourStop end = timeline.get(timeline.size() - 1);
        assertThat(end.getType()).isEqualTo(StopType.END);
        assertThat(end.getName()).isEqualTo("San Francisco");
        assertThat(end.getArrivalTime()).isEqualTo(paris(2026, 12, 25, 0, 0));
    }

    @Test
    void keepsRealAnchorsAtExactTimes() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(1));

        List<TourStop> anchors = timeline.stream().filter(s -> s.getType() == StopType.ANCHOR).toList();
        assertThat(anchors).extracting(TourStop::getName).containsExactly("Rome", "Lyon");
        assertThat(anchors).extracting(TourStop::getArrivalTime).containsExactly(ROME_TIME, PARIS_TIME);
    }

    @Test
    void movesStrictlyFromEastToWestAndForwardInTime() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(7));

        for (int i = 1; i < timeline.size(); i++) {
            assertThat(timeline.get(i).getLongitude()).isLessThan(timeline.get(i - 1).getLongitude());
            assertThat(timeline.get(i).getArrivalTime()).isAfterOrEqualTo(timeline.get(i - 1).getArrivalTime());
        }
    }

    @Test
    void generatesFakeStopsWithoutDuplicates() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(3));

        List<TourStop> fakes = timeline.stream().filter(s -> s.getType() == StopType.FAKE).toList();
        assertThat(fakes).isNotEmpty();
        assertThat(new HashSet<>(fakes.stream().map(TourStop::getName).toList())).hasSameSizeAs(fakes);
        assertThat(fakes).allSatisfy(f -> {
            assertThat(f.getCountry()).isNotBlank();
            assertThat(f.getArrivalTime()).isAfter(timeline.get(0).getArrivalTime());
        });
    }

    @Test
    void fakeStopsAreKeptInsideTheirSegment() {
        List<TourStop> timeline = generator.generate(twoAnchors(), new Random(5));

        int rome = indexOf(timeline, "Rome");
        int lyon = indexOf(timeline, "Lyon");
        for (int i = rome + 1; i < lyon; i++) {
            assertThat(timeline.get(i).getLongitude()).isBetween(4.84, 12.5);
        }
    }

    @Test
    void sameSeedGivesSameTimeline() {
        List<TourStop> first = generator.generate(twoAnchors(), new Random(42));
        List<TourStop> second = generator.generate(twoAnchors(), new Random(42));

        assertThat(first).extracting(TourStop::getName).containsExactlyElementsOf(
                second.stream().map(TourStop::getName).toList());
    }

    @Test
    void segmentWithoutCandidateHasNoFakeStop() {
        List<AnchorInput> anchors = List.of(
                new AnchorInput("A", "X", 48.0, 2.35, ROME_TIME),
                new AnchorInput("B", "X", 48.0, 2.30, ROME_TIME.plus(Duration.ofHours(1))));

        List<TourStop> timeline = generator.generate(anchors, new Random(1));

        int a = indexOf(timeline, "A");
        assertThat(timeline.get(a + 1).getName()).isEqualTo("B");
    }

    @Test
    void stopsAreAlmostAlwaysAtMostFiveMinutesApartBetweenNewZealandAndFirstAnchor() {
        int gaps = 0;
        int tooLong = 0;
        for (int seed = 0; seed < 30; seed++) {
            List<TourStop> timeline = generator.generate(twoAnchors(), new Random(seed));

            int rome = indexOf(timeline, "Rome");
            for (int i = 1; i <= rome; i++) {
                long gap = Duration.between(timeline.get(i - 1).getArrivalTime(), timeline.get(i).getArrivalTime())
                        .toMinutes();
                gaps++;
                if (gap > TourTimelineGenerator.MAX_GAP_MINUTES) {
                    tooLong++;
                }
                // Les océans sans ville imposent des écarts plus longs, mais jamais démesurés.
                assertThat(gap).as("seed %d, %s -> %s", seed, timeline.get(i - 1).getName(),
                        timeline.get(i).getName()).isLessThanOrEqualTo(40);
            }
        }
        assertThat(tooLong).isLessThanOrEqualTo(gaps / 4);
    }

    @Test
    void endTimeIsMidnightInParisAfterTheGivenDay() {
        assertThat(TourTimelineGenerator.endTime(paris(2026, 12, 24, 23, 59))).isEqualTo(paris(2026, 12, 25, 0, 0));
    }

    private static int indexOf(List<TourStop> timeline, String name) {
        for (int i = 0; i < timeline.size(); i++) {
            if (timeline.get(i).getName().equals(name)) {
                return i;
            }
        }
        throw new AssertionError("Étape absente : " + name);
    }
}
