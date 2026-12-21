package com.alexgit95.santatrackr.service;

import com.alexgit95.santatrackr.model.TourStop;

public record TourPosition(Phase phase, double latitude, double longitude, TourStop previous, TourStop next) {

    public enum Phase {
        PREPARATION,
        EN_VOL,
        TERMINE
    }
}
