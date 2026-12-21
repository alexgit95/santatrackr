package com.alexgit95.santatrackr.config;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.alexgit95.santatrackr.service.TourService;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TakeoffRealignerTest {

    private static final Instant NOW = Instant.parse("2026-12-20T10:00:00Z");

    @Mock
    private TourService tourService;

    @Test
    void realignsAtStartupWithCurrentInstant() {
        when(tourService.realignTakeoff(NOW)).thenReturn(true);

        new TakeoffRealigner(tourService, Clock.fixed(NOW, ZoneOffset.UTC)).run(null);

        verify(tourService).realignTakeoff(NOW);
    }

    @Test
    void doesNothingMoreWhenTourIsAlreadyAligned() {
        when(tourService.realignTakeoff(NOW)).thenReturn(false);

        new TakeoffRealigner(tourService, Clock.fixed(NOW, ZoneOffset.UTC)).run(null);

        verify(tourService).realignTakeoff(NOW);
    }
}
