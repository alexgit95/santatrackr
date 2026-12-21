package com.alexgit95.santatrackr.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Règles métier de la saisie des destinations réelles. */
public final class TourValidator {

    public static final int MAX_ANCHORS = 3;

    private TourValidator() {
    }

    public static List<String> validate(List<AnchorInput> anchors) {
        List<String> errors = new ArrayList<>();
        if (anchors.isEmpty()) {
            errors.add("Au moins une destination est requise.");
            return errors;
        }
        if (anchors.size() > MAX_ANCHORS) {
            errors.add("Trois destinations maximum.");
            return errors;
        }

        List<AnchorInput> sorted = anchors.stream().sorted(Comparator.comparing(AnchorInput::arrival)).toList();

        for (int i = 1; i < sorted.size(); i++) {
            if (sorted.get(i).arrival().equals(sorted.get(i - 1).arrival())) {
                errors.add("Deux destinations ont la même heure : " + sorted.get(i - 1).name() + " et "
                        + sorted.get(i).name() + ".");
            }
        }

        double previousLongitude = TourPlaces.START.longitude();
        String previousName = TourPlaces.START.country();
        for (AnchorInput anchor : sorted) {
            if (anchor.longitude() <= TourPlaces.END.longitude()) {
                errors.add(anchor.name() + " doit être à l'est de San Francisco.");
            }
            if (anchor.longitude() >= previousLongitude) {
                errors.add(anchor.name() + " doit être à l'ouest de " + previousName
                        + " : le Père Noël se déplace d'est en ouest.");
            }
            previousLongitude = anchor.longitude();
            previousName = anchor.name();
        }

        Instant end = TourTimelineGenerator.endTime(sorted.get(0).arrival());
        for (AnchorInput anchor : sorted) {
            if (!anchor.arrival().isBefore(end)) {
                errors.add(anchor.name() + " doit être atteinte avant minuit (heure de Paris) le jour de la première destination.");
            }
        }
        return errors;
    }
}
