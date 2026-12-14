package com.sait.parking.service.impl;

import com.sait.parking.model.ParkingLot;
import com.sait.parking.model.ParkingSpot;
import com.sait.parking.model.Size;
import com.sait.parking.model.Vehicle;
import com.sait.parking.repository.Repository;
import com.sait.parking.repository.impl.InMemoryRepository;
import com.sait.parking.service.ParkingService;
import com.sait.parking.utils.exception.InvalidSpotException;
import com.sait.parking.utils.exception.InvalidVehicleException;
import com.sait.parking.utils.exception.ParkingFullException;
import com.sait.parking.utils.exception.VehicleNotFoundException;

import java.util.*;

public class ParkingServiceImpl implements ParkingService {
    private static final int MAX_ASSIGN_ATTEMPTS = 3;
    private static final int BENCHMARK_ROUNDS = 50;

    private final Repository<Vehicle> vehicleRepository = new InMemoryRepository<>(Vehicle.class);
    private final Repository<ParkingLot> parkingLotRepository = new InMemoryRepository<>(ParkingLot.class);
    private static final Repository<ParkingSpot> parkingSpotRepository = new InMemoryRepository<>(ParkingSpot.class);
    private final AvailabilityChecker checker = new AvailabilityChecker(Runtime.getRuntime().availableProcessors(), 1000);
    private final int maxQueueSize = 10;
    private final Map<String, ParkingSpot> byPlate = new HashMap<>();
    private final Queue<Vehicle> waitingQueue = new ArrayDeque<>();
    private int overflowCount = 0;

//    public ParkingServiceImpl(SpotRepository spotRepository, AvailabilityChecker checker, int maxQueueSize) {
//        this.spotRepository = spotRepository;
//        this.checker = checker;
//        this.maxQueueSize = maxQueueSize;
//    }

    @Override
    public synchronized void reset() {
        vehicleRepository.clear();
        parkingLotRepository.clear();
        parkingSpotRepository.clear();
        byPlate.clear();
        waitingQueue.clear();
        overflowCount = 0;
    }

    @Override
    public synchronized ParkingSpot addSpot(String size) throws InvalidSpotException {
        ParkingSpot spot = ParkingSpot.of(size);   // invalid size throws here, no ID used up
        parkingSpotRepository.add(spot);                  // repository assigns the ID
        serveQueue(spot);
        return spot;
    }

    //
    @Override
    public synchronized ParkingSpot park(String plate, String size)
            throws InvalidVehicleException, ParkingFullException {
        Vehicle vehicle = Vehicle.of(plate, size);
        if (isInside(vehicle.getPlate())) {
            throw new InvalidVehicleException("vehicle " + vehicle.getPlate() + " is already in the lot");
        }

        try {
            vehicleRepository.add(vehicle);
            return assign(vehicle);
        } catch (ParkingFullException e) {
            // Overflow recovery: queue the vehicle, or reject it if the queue is full.
            overflowCount++;
            if (waitingQueue.size() < maxQueueSize) {
                waitingQueue.offer(vehicle);
                throw new ParkingFullException(e.getMessage() + "; " + vehicle
                        + " queued at position " + waitingQueue.size());
            }
            throw new ParkingFullException(e.getMessage() + "; " + vehicle
                    + " rejected, waiting queue is full (" + maxQueueSize + ")");
        }
    }


    @Override
    public synchronized ParkingSpot release(String plateText) throws VehicleNotFoundException {
        String plate = (plateText == null) ? "" : plateText.trim().toUpperCase();

        ParkingSpot spot = byPlate.remove(plate);
        if (spot != null) {
            spot.release();
            serveQueue(spot);   // the freed spot goes to the earliest queued vehicle that fits
            return spot;
        }

        // Not parked: it may still be waiting in the queue.
        Iterator<Vehicle> it = waitingQueue.iterator();
        while (it.hasNext()) {
            if (it.next().getPlate().equals(plate)) {
                it.remove();
                return null;
            }
        }
        throw new VehicleNotFoundException("vehicle " + plate + " is not parked here");
    }

    @Override
    public synchronized List<ParkingSpot> findAvailableSpots(Size size) {
        return checker.findAvailable(parkingSpotRepository.findAll(), size);
    }


//    @Override
//    public ScanBenchmark benchmark(int spotCount, Size size) {
//        List<ParkingSpot> spots = generateSpots(spotCount);
//        Vehicle probe = probeVehicle(size);
//
//        // Warm up once so JIT compilation does not distort the timing.
//        checker.findBestSpotSequential(spots, probe);
//        checker.findBestSpot(spots, probe);
//
//        // Each round = one park() lookup over the whole lot.
//        String sequentialBest = null;
//        long start = System.nanoTime();
//        for (int i = 0; i < BENCHMARK_ROUNDS; i++) {
//            sequentialBest = checker.findBestSpotSequential(spots, probe).map(ParkingSpot::getId).orElse(null);
//        }
//        long sequentialMs = (System.nanoTime() - start) / 1_000_000;
//
//        String parallelBest = null;
//        start = System.nanoTime();
//        for (int i = 0; i < BENCHMARK_ROUNDS; i++) {
//            parallelBest = checker.findBestSpot(spots, probe).map(ParkingSpot::getId).orElse(null);
//        }
//        long parallelMs = (System.nanoTime() - start) / 1_000_000;
//
//        return new ScanBenchmark(spotCount, BENCHMARK_ROUNDS, sequentialMs, parallelMs,
//                sequentialBest, parallelBest);
//    }

    @Override
    public synchronized List<ParkingSpot> getAllSpots() {
        return parkingSpotRepository.findAll();
    }


    @Override
    public synchronized List<Vehicle> getWaitingQueue() {
        return List.copyOf(waitingQueue);
    }

    @Override
    public synchronized int getOverflowCount() {
        return overflowCount;
    }

    @Override
    public synchronized boolean hasSpots() {
        return !parkingSpotRepository.findAll().isEmpty();
    }

//    @Override
//    public void shutdown() {
//        checker.shutdown();
//    }
//
    // ---------- private helpers ----------

    /**
     * Finds the best free spot in parallel and occupies it. Retries if another thread took it first.
     */
    private ParkingSpot assign(Vehicle vehicle) throws ParkingFullException {
        for (int attempt = 0; attempt < MAX_ASSIGN_ATTEMPTS; attempt++) {
            Optional<ParkingSpot> best = checker.findBestSpot(parkingSpotRepository.findAll(), vehicle);
            if (best.isEmpty()) {
                throw new ParkingFullException("no free spot fits a "
                        + vehicle.getSize().name().toLowerCase() + " vehicle");
            }
            ParkingSpot spot = best.get();
            if (spot.tryOccupy(vehicle)) {
                byPlate.put(vehicle.getPlate(), spot);
                return spot;
            }
        }
        throw new ParkingFullException("could not lock a spot after " + MAX_ASSIGN_ATTEMPTS + " attempts");
    }

    //
//    /**
//     * Gives a free spot to the earliest-arrived queued vehicle that fits it.
//     */
    private void serveQueue(ParkingSpot spot) {
        if (!spot.isAvailable()) {
            return;
        }
        Iterator<Vehicle> it = waitingQueue.iterator();
        while (it.hasNext()) {
            Vehicle v = it.next();
            if (spot.canFit(v)) {
                if (spot.tryOccupy(v)) {
                    it.remove();
                    byPlate.put(v.getPlate(), spot);
                }
                return;
            }
        }
    }

    private boolean isInside(String plate) {
        if (byPlate.containsKey(plate)) {
            return true;
        }
        for (Vehicle v : waitingQueue) {
            if (v.getPlate().equals(plate)) {
                return true;
            }
        }
        return false;
    }

    private static Vehicle probeVehicle(Size size) {
        try {
            return Vehicle.of("PROBE1", size.name());
        } catch (InvalidVehicleException e) {
            throw new IllegalStateException("probe vehicle is invalid", e);  // cannot happen: data is hard-coded
        }
    }

    /**
     * Random spots for the benchmark, about half of them occupied. Not stored in the repository.
     */
    private static List<ParkingSpot> generateSpots(int count) {
        Random random = new Random(42);   // fixed seed: same data every run
        List<ParkingSpot> spots = new ArrayList<>(count);
        try {
            Vehicle dummy = Vehicle.of("BENCH1", "compact");
            for (int i = 1; i <= count; i++) {
                ParkingSpot spot = ParkingSpot.of(random.nextBoolean() ? "compact" : "large");
                parkingSpotRepository.add(spot);
                if (random.nextBoolean()) {
                    spot.tryOccupy(dummy);
                }
                spots.add(spot);
            }
        } catch (InvalidSpotException | InvalidVehicleException e) {
            throw new IllegalStateException("benchmark data is invalid", e);  // cannot happen: data is hard-coded
        }
        return spots;
    }
}
