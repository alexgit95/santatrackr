package com.alexgit95.santatrackr.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tour_stop")
public class TourStop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "stop_type", nullable = false, length = 10)
    private StopType type;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 120)
    private String country;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @Column(name = "arrival_time", nullable = false)
    private Instant arrivalTime;

    protected TourStop() {
    }

    public TourStop(StopType type, String name, String country, double latitude, double longitude,
                    Instant arrivalTime) {
        this.type = type;
        this.name = name;
        this.country = country;
        this.latitude = latitude;
        this.longitude = longitude;
        this.arrivalTime = arrivalTime;
    }

    public Long getId() {
        return id;
    }

    public StopType getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public String getCountry() {
        return country;
    }

    public double getLatitude() {
        return latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public Instant getArrivalTime() {
        return arrivalTime;
    }
}
