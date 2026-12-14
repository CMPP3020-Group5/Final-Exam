package com.sait.parking.service.impl;

import com.sait.parking.model.ParkingSpot;
import com.sait.parking.model.Size;
import com.sait.parking.model.Vehicle;
import com.sait.parking.task.ParallelExecutor;
import com.sait.parking.task.TaskResult;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Callable;

public class AvailabilityChecker implements AutoCloseable {
    /**
     * Best fit: smallest spot size first, then lowest ID.
     */
    private static final Comparator<ParkingSpot> BEST_FIT =
            Comparator.comparingInt((ParkingSpot s) -> s.getSize().getRank())
                    .thenComparing(ParkingSpot::getId);

    private final ParallelExecutor executor;
    private final int threads;
    private final int minChunkSize;

    /**
     * @param threads      number of worker threads (also used to size the chunks)
     * @param minChunkSize keeps small lots in one task, so a 2-spot lot does not pay for many threads
     */
    public AvailabilityChecker(int threads, int minChunkSize) {
        this.threads = threads > 0 ? threads : 4;
        this.executor = new ParallelExecutor(this.threads);
        this.minChunkSize = minChunkSize;
    }

    /**
     * Used by park(): the single best free spot. Each chunk returns only its own best.
     */
    public Optional<ParkingSpot> findBestSpot(List<ParkingSpot> spots, Vehicle vehicle) {
        Size size = vehicle.getSize();
        List<Callable<Optional<ParkingSpot>>> tasks = new ArrayList<>();
        for (List<ParkingSpot> chunk : split(spots)) {
            tasks.add(() -> bestInChunk(chunk, size));
        }

        List<TaskResult<Optional<ParkingSpot>>> results = executor.runAll(tasks);
        if (wasInterrupted(results)) {
            System.out.println("WARNING: parallel scan interrupted, falling back to sequential scan");
            return bestInChunk(spots, size);
        }

        Optional<ParkingSpot> best = Optional.empty();
        for (TaskResult<Optional<ParkingSpot>> result : results) {
            if (result.isSuccess()) {
                best = better(best, result.getValue());
            } else {
                // One chunk failed: log it and keep the results of the others.
                System.out.println("WARNING: a scan task failed: " + result.getError());
            }
        }
        return best;
    }

    /**
     * Single-thread version of findBestSpot, used only for the benchmark comparison.
     */
    public Optional<ParkingSpot> findBestSpotSequential(List<ParkingSpot> spots, Vehicle vehicle) {
        return bestInChunk(spots, vehicle.getSize());
    }

    /**
     * Used by menu 6: every free spot that fits this size, sorted by best fit.
     */
    public List<ParkingSpot> findAvailable(List<ParkingSpot> spots, Size size) {
        List<Callable<List<ParkingSpot>>> tasks = new ArrayList<>();
        for (List<ParkingSpot> chunk : split(spots)) {
            tasks.add(() -> availableInChunk(chunk, size));
        }

        List<TaskResult<List<ParkingSpot>>> results = executor.runAll(tasks);
        if (wasInterrupted(results)) {
            System.out.println("WARNING: parallel scan interrupted, falling back to sequential scan");
            List<ParkingSpot> found = availableInChunk(spots, size);
            found.sort(BEST_FIT);
            return found;
        }

        List<ParkingSpot> found = new ArrayList<>();
        for (TaskResult<List<ParkingSpot>> result : results) {
            if (result.isSuccess()) {
                found.addAll(result.getValue());
            } else {
                System.out.println("WARNING: a scan task failed: " + result.getError());
            }
        }
        found.sort(BEST_FIT);
        return found;
    }

    /**
     * Menu 0: stops the thread pool.
     */
    @Override
    public void close() {
        executor.close();
    }

    // ---------- helpers ----------

    /**
     * Splits the list into about two chunks per thread, never smaller than minChunkSize.
     */
    private List<List<ParkingSpot>> split(List<ParkingSpot> spots) {
        int perThread = (spots.size() + threads * 2 - 1) / (threads * 2);
        int chunkSize = Math.max(minChunkSize, perThread);
        List<List<ParkingSpot>> chunks = new ArrayList<>();
        for (int start = 0; start < spots.size(); start += chunkSize) {
            chunks.add(spots.subList(start, Math.min(start + chunkSize, spots.size())));
        }
        return chunks;
    }

    private static boolean wasInterrupted(List<? extends TaskResult<?>> results) {
        for (TaskResult<?> result : results) {
            if (result.getError() instanceof InterruptedException) {
                return true;
            }
        }
        return false;
    }

    private static Optional<ParkingSpot> bestInChunk(List<ParkingSpot> chunk, Size size) {
        ParkingSpot best = null;
        for (ParkingSpot spot : chunk) {
            if (spot.isAvailable() && size.canFitIn(spot.getSize())
                    && (best == null || BEST_FIT.compare(spot, best) < 0)) {
                best = spot;
            }
        }
        return Optional.ofNullable(best);
    }

    private static List<ParkingSpot> availableInChunk(List<ParkingSpot> chunk, Size size) {
        List<ParkingSpot> found = new ArrayList<>();
        for (ParkingSpot spot : chunk) {
            if (spot.isAvailable() && size.canFitIn(spot.getSize())) {
                found.add(spot);
            }
        }
        return found;
    }

    private static Optional<ParkingSpot> better(Optional<ParkingSpot> a, Optional<ParkingSpot> b) {
        if (a.isEmpty()) {
            return b;
        }
        if (b.isEmpty()) {
            return a;
        }
        return BEST_FIT.compare(a.get(), b.get()) <= 0 ? a : b;
    }
}
