package com.sait.parking.model;

import com.sait.parking.utils.exception.InvalidSpotException;

public class ParkingSpot implements Identifiable {
    private int id;
    private final String spotID;
    private final String size;
    private boolean available = true;

    public ParkingSpot(String spotID, String size) throws InvalidSpotException {
        if (spotID == null || spotID.isBlank()) {
            throw new InvalidSpotException("Spot ID is required.");
        }
        if (size == null || (!"compact".equalsIgnoreCase(size.trim())
                && !"large".equalsIgnoreCase(size.trim()))) {
            throw new InvalidSpotException("Spot size must be compact or large.");
        }
        this.spotID = spotID.trim();
        this.size = size.trim().toLowerCase(java.util.Locale.ROOT);
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getSpotID() {
        return spotID;
    }

    public String getSize() {
        return size;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}