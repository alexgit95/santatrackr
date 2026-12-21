package com.alexgit95.santatrackr.service;

import java.time.Instant;

public record AnchorInput(String name, String country, double latitude, double longitude, Instant arrival) {
}
