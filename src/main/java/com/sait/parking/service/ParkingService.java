package com.sait.parking.service;

import com.sait.parking.model.ParkingSpot;
import com.sait.parking.model.Size;
import com.sait.parking.model.Vehicle;
import com.sait.parking.utils.exception.InvalidSpotException;
import com.sait.parking.utils.exception.InvalidVehicleException;
import com.sait.parking.utils.exception.ParkingFullException;
import com.sait.parking.utils.exception.VehicleNotFoundException;

import java.util.List;

public interface ParkingService {
    /**
     * Menu 1: clears all spots, vehicles, the queue and counters.
     */
    void reset();

    /**
     * Menu 1 / Menu 4: adds a free spot; the repository assigns its ID.
     * If a queued vehicle fits, it takes the new spot at once (check getOccupant()).
     */
    ParkingSpot addSpot(String size) throws InvalidSpotException;

    /**
     * Menu 2: parks a vehicle in the best free spot (searched in parallel).
     *
     * @return the assigned spot
     * @throws InvalidVehicleException bad plate/size, or the plate is already inside
     * @throws ParkingFullException    no free spot fits; the message says whether
     *                                 the vehicle was queued or rejected because the queue is full
     */
    ParkingSpot park(String plate, String size)
            throws InvalidVehicleException, ParkingFullException;

    /**
     * Menu 3: removes a parked or queued vehicle.
     *
     * @return the freed spot; if a queued vehicle took it, getOccupant() is that vehicle.
     * Returns null when the vehicle was only waiting in the queue.
     * @throws VehicleNotFoundException the plate is not in the lot or the queue
     */
    ParkingSpot release(String plate) throws VehicleNotFoundException;

    /**
     * Menu 6: every free spot that fits this size, found with a parallel scan.
     */
    List<ParkingSpot> findAvailableSpots(Size size);

//    /**
//     * Menu 6 (y): times a sequential and a parallel scan over generated spots.
//     */
//    ScanBenchmark benchmark(int spotCount, Size size);
//

    /**
     * Menu 5.
     */
    List<ParkingSpot> getAllSpots();
//

    /**
     * Menu 5: vehicles in arrival order.
     */
    List<Vehicle> getWaitingQueue();

    /**
     * Menu 5.
     */
    int getOverflowCount();

    /**
     * Menu 2: lets Main warn when no spots have been loaded yet.
     */
    boolean hasSpots();


    /**
     * Result of the benchmark; both scans must find the same number of spots.
     */
    record ScanBenchmark(int spotCount, long sequentialMs, long parallelMs,
                         int sequentialFound, int parallelFound) {
        public boolean resultsMatch() {
            return sequentialFound == parallelFound;
        }
    }
}
