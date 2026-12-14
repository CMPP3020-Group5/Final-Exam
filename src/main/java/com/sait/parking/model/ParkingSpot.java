package com.sait.parking.model;

import com.sait.parking.utils.exception.InvalidSpotException;

import java.util.concurrent.atomic.AtomicReference;

public class ParkingSpot implements Identifiable {

    private int id;

    private final Size size;
    // null = free. Atomic so parallel scans read a consistent value
    // and two threads can never occupy the same spot.
    private final AtomicReference<Vehicle> occupant = new AtomicReference<>();

    private ParkingSpot(Size size) {
        this.size = size;
    }

    /**
     * Validates the size and creates a free spot without an ID.
     */
    public static ParkingSpot of(String sizeText) throws InvalidSpotException {
        try {
            return new ParkingSpot(Size.parse(sizeText));
        } catch (IllegalArgumentException e) {
            throw new InvalidSpotException("invalid spot: " + e.getMessage());
        }
    }

    public boolean isAvailable() {
        return occupant.get() == null;
    }

    public boolean canFit(Vehicle vehicle) {
        return vehicle.getSize().canFitIn(size);
    }

    /**
     * Occupies the spot only if it is still free. Returns false if another thread got it first.
     */
    public boolean tryOccupy(Vehicle vehicle) {
        return canFit(vehicle) && occupant.compareAndSet(null, vehicle);
    }

    /**
     * Frees the spot and returns the vehicle that was parked (null if it was already free).
     */
    public Vehicle release() {
        return occupant.getAndSet(null);
    }

    public Size getSize() {
        return size;
    }

    public Vehicle getOccupant() {
        return occupant.get();
    }

    @Override
    public String toString() {
        Vehicle v = occupant.get();
        String state = (v == null) ? "free" : "occupied by " + v.getPlate();
        return getStringId() + " [" + size.name().toLowerCase() + "] " + state;
    }

    public String getStringId() {
        return "P" + getId();
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public void setId(int id) {
        this.id = id;
    }
}
