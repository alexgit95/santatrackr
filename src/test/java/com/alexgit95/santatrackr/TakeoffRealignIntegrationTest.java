package com.alexgit95.santatrackr;

import static org.assertj.core.api.Assertions.assertThat;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import com.alexgit95.santatrackr.repository.TourStopRepository;
import com.alexgit95.santatrackr.service.TourService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Rejoué sur SQLite (profil dev) : c'est lui qui réutilise les identifiants après une suppression. */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:sqlite:target/realign-test.db",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
@ActiveProfiles("dev")
class TakeoffRealignIntegrationTest {

    @Autowired
    private TourStopRepository stopRepository;
    @Autowired
    private TourService tourService;

    @Test
    void regeneratesTourSavedWithAThreeHoursTakeoffOnSqlite() {
        Instant anchor = Instant.parse("2026-12-24T20:00:00Z");
        stopRepository.saveAll(List.of(
                new TourStop(StopType.START, "Wellington", "Nouvelle-Zélande", -41.29, 174.78,
                        anchor.minus(Duration.ofHours(3))),
                new TourStop(StopType.ANCHOR, "Paris", "France", 48.86, 2.35, anchor),
                new TourStop(StopType.END, "San Francisco", "États-Unis", 37.77, -122.42,
                        Instant.parse("2026-12-24T23:00:00Z"))));

        boolean regenerated = tourService.realignTakeoff(Instant.parse("2026-12-20T10:00:00Z"));

        assertThat(regenerated).isTrue();
        List<TourStop> stops = tourService.findStops();
        assertThat(stops.get(0).getArrivalTime()).isEqualTo(anchor.minus(Duration.ofHours(6)));
        assertThat(stops).hasSizeGreaterThan(3);
        assertThat(tourService.realignTakeoff(Instant.parse("2026-12-20T10:00:00Z"))).isFalse();
    }
}
