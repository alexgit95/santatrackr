package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class GeoUtilsTest {

    @Test
    void lerpInterpolatesBetweenBounds() {
        assertThat(GeoUtils.lerp(10, 20, 0)).isEqualTo(10);
        assertThat(GeoUtils.lerp(10, 20, 0.5)).isEqualTo(15);
        assertThat(GeoUtils.lerp(10, 20, 1)).isEqualTo(20);
    }

    @Test
    void latitudeAtFollowsTheStraightLine() {
        assertThat(GeoUtils.latitudeAt(0, 100, 10, 80, 90)).isEqualTo(5);
    }

    @Test
    void latitudeAtWithSameLongitudeReturnsFirstLatitude() {
        assertThat(GeoUtils.latitudeAt(12, 50, 30, 50, 50)).isEqualTo(12);
    }
}
