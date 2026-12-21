package com.alexgit95.santatrackr.web;

import java.util.ArrayList;
import java.util.List;

public class TourForm {

    public static final int SLOTS = 3;

    private List<DestinationForm> destinations = emptySlots();

    public static TourForm empty() {
        return new TourForm();
    }

    private static List<DestinationForm> emptySlots() {
        List<DestinationForm> slots = new ArrayList<>();
        for (int i = 0; i < SLOTS; i++) {
            slots.add(new DestinationForm());
        }
        return slots;
    }

    public List<DestinationForm> getDestinations() {
        return destinations;
    }

    public void setDestinations(List<DestinationForm> destinations) {
        List<DestinationForm> slots = emptySlots();
        for (int i = 0; i < Math.min(destinations.size(), SLOTS); i++) {
            slots.set(i, destinations.get(i));
        }
        this.destinations = slots;
    }
}
