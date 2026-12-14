package com.sait.parking.model;

import com.sait.parking.utils.exception.InvalidVehicleException;

public class Vehicle implements Identifiable {
    private static final String PLATE_PATTERN = "^[A-Z0-9]{2,8}$";

    private int id;
    private final String plate;
    private final Size size;

    private Vehicle(String plate, Size size) {
        this.plate = plate;
        this.size = size;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }

    public String getPlate() {
        return plate;
    }

    public Size getSize() {
        return size;
    }

    /**
     * Validates raw input and creates a vehicle.
     */
    public static Vehicle of(String plateText, String sizeText)
            throws InvalidVehicleException {
        if (plateText == null || plateText.isBlank()) {
            throw new InvalidVehicleException("plate is blank");
        }
        String plate = plateText.trim().toUpperCase();
        if (!plate.matches(PLATE_PATTERN)) {
            throw new InvalidVehicleException(
                    "plate '" + plateText + "' must be 2-8 letters or digits");
        }
        try {
            Size size = Size.parse(sizeText);
            return new Vehicle(plate, size);
        } catch (IllegalArgumentException e) {
            throw new InvalidVehicleException(
                    "vehicle " + plate + ": " + e.getMessage());
        }
    }

    @Override
    public String toString() {
        return "#" + getId() + " " + plate + " [" + size.name().toLowerCase() + "]";
    }
}
