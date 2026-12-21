package com.alexgit95.santatrackr.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "tour_config")
public class TourConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "takeoff_offset_hours", nullable = false)
    private int takeoffOffsetHours;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TourConfig() {
    }

    public TourConfig(int takeoffOffsetHours, Instant updatedAt) {
        this.takeoffOffsetHours = takeoffOffsetHours;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public int getTakeoffOffsetHours() {
        return takeoffOffsetHours;
    }

    public void setTakeoffOffsetHours(int takeoffOffsetHours) {
        this.takeoffOffsetHours = takeoffOffsetHours;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
}
