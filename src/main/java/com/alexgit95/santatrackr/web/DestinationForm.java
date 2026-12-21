package com.alexgit95.santatrackr.web;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import org.springframework.format.annotation.DateTimeFormat;

public class DestinationForm {

    @NotBlank(message = "le nom est obligatoire")
    @Size(max = 120, message = "le nom est limité à 120 caractères")
    private String name;

    @NotBlank(message = "le pays est obligatoire")
    @Size(max = 120, message = "le pays est limité à 120 caractères")
    private String country;

    @NotNull(message = "la latitude est obligatoire")
    @DecimalMin(value = "-90.0", message = "la latitude doit être comprise entre -90 et 90")
    @DecimalMax(value = "90.0", message = "la latitude doit être comprise entre -90 et 90")
    private Double latitude;

    @NotNull(message = "la longitude est obligatoire")
    @DecimalMin(value = "-180.0", message = "la longitude doit être comprise entre -180 et 180")
    @DecimalMax(value = "180.0", message = "la longitude doit être comprise entre -180 et 180")
    private Double longitude;

    @NotNull(message = "l'heure d'arrivée est obligatoire")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime arrival;

    public boolean isBlank() {
        return (name == null || name.isBlank()) && (country == null || country.isBlank())
                && latitude == null && longitude == null && arrival == null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public LocalDateTime getArrival() {
        return arrival;
    }

    public void setArrival(LocalDateTime arrival) {
        this.arrival = arrival;
    }
}
