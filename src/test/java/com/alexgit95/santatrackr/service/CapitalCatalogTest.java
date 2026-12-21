package com.alexgit95.santatrackr.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class CapitalCatalogTest {

    @Test
    void loadsCapitalsFromClasspath() {
        List<Capital> capitals = new CapitalCatalog().load();

        assertThat(capitals).hasSizeGreaterThan(150);
        assertThat(capitals).anySatisfy(c -> {
            assertThat(c.name()).isEqualTo("Tokyo");
            assertThat(c.country()).isEqualTo("Japon");
            assertThat(c.latitude()).isBetween(35.0, 36.0);
            assertThat(c.longitude()).isBetween(139.0, 140.0);
        });
    }

    @Test
    void allCoordinatesAreValid() {
        assertThat(new CapitalCatalog().load()).allSatisfy(c -> {
            assertThat(c.latitude()).isBetween(-90.0, 90.0);
            assertThat(c.longitude()).isBetween(-180.0, 180.0);
        });
    }
}
