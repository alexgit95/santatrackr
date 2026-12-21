package com.alexgit95.santatrackr.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.alexgit95.santatrackr.model.StopType;
import com.alexgit95.santatrackr.model.TourStop;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import com.alexgit95.santatrackr.service.TourService;

@ExtendWith(MockitoExtension.class)
class TourApiControllerTest {

    private static final Instant NOW = Instant.parse("2026-12-24T12:00:00Z");

    @Mock
    private TourService tourService;

    @Test
    void returnsServerTimeAndStopsInUtc() {
        Instant arrival = Instant.parse("2026-12-24T20:00:00Z");
        when(tourService.findStops()).thenReturn(List.of(
                new TourStop(StopType.START, "Wellington", "Nouvelle-Zélande", -41.29, 174.78, arrival)));
        TourApiController controller = new TourApiController(tourService, Clock.fixed(NOW, ZoneOffset.UTC));

        ResponseEntity<TourResponse> response = controller.tour();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        TourResponse body = response.getBody();
        assertThat(body.serverTime()).isEqualTo(NOW);
        assertThat(body.preparation().name()).isEqualTo("Rovaniemi");
        assertThat(body.stops()).hasSize(1);
        assertThat(body.stops().get(0).type()).isEqualTo("START");
        assertThat(body.stops().get(0).arrival()).isEqualTo(arrival);
        assertThat(response.getHeaders().getCacheControl()).isEqualTo("no-store");
    }

    @Test
    void returnsNotFoundWithoutTour() {
        when(tourService.findStops()).thenReturn(List.of());
        TourApiController controller = new TourApiController(tourService, Clock.fixed(NOW, ZoneOffset.UTC));

        ResponseEntity<TourResponse> response = controller.tour();

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isNull();
    }
}
