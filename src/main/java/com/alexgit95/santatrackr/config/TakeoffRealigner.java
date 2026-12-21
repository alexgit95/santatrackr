package com.alexgit95.santatrackr.config;

import com.alexgit95.santatrackr.service.TourService;
import java.time.Clock;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/** Applique au démarrage le délai de décollage courant à une tournée enregistrée avec un ancien délai. */
@Component
public class TakeoffRealigner implements ApplicationRunner {

    private static final Logger LOG = LoggerFactory.getLogger(TakeoffRealigner.class);

    private final TourService tourService;
    private final Clock clock;

    public TakeoffRealigner(TourService tourService, Clock clock) {
        this.tourService = tourService;
        this.clock = clock;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (tourService.realignTakeoff(clock.instant())) {
            LOG.info("Tournée régénérée : décollage réaligné sur le délai configuré");
        }
    }
}
