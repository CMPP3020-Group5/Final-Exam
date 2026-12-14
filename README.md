# Smart Parking Allocation System

## Project Description

The Smart Parking Allocation System assigns parking spots to vehicles based on **vehicle size**, **spot availability** and **arrival order**. Vehicles can park and leave, and the lot can get new spots. When no suitable spot is free (overflow), the vehicle waits in a FIFO queue. When a spot is freed or added, the earliest-arrived waiting vehicle that fits gets it. Invalid vehicle and spot data are detected and reported with a clear error message.

## Chosen Language and Justification

We chose **Java**. Everyone on the team is comfortable with it. Its classes, interfaces and enums suit an object-oriented design. Its standard library (`java.util.concurrent`) gives us thread pools and atomic types for the parallel part without any third-party library. Checked exceptions also force callers to handle errors.

## System Design Overview

The program uses a layered design: **Application (menu) → Service → Repository / Model**.

| Class | Responsibility |
| --- | --- |
| `Size` (enum) | `COMPACT`, `LARGE`. A vehicle fits a spot when the spot's rank ≥ the vehicle's rank. |
| `Vehicle` | Plate and size. `Vehicle.of(...)` validates the plate (2–8 letters/digits) and the size. |
| `ParkingSpot` | ID, size and current occupant. `tryOccupy()` uses an atomic compare-and-set so a spot can never be taken twice. |
| `ParkingService` / `ParkingServiceImpl` | Core logic: add spots, park, release, overflow queue, status. |
| `AvailabilityChecker` | Finds free spots that fit a vehicle, in parallel. |
| `Repository` / `InMemoryRepository` | Stores objects in memory and assigns auto-increment IDs (P1, P2, ...). |
| `ParallelExecutor` / `TaskResult` | Thread pool wrapper that runs tasks and returns success/failure per task. |
| `Menu`, `Form`, `InputHelper`, `Output` | Command-line menu, input and output. |

**Allocation rules**

- **Size:** compact vehicles can use compact or large spots; large vehicles need large spots.
- **Best fit:** the smallest suitable spot is chosen first, then the lowest ID.
- **Arrival order:** when the lot is full, vehicles wait in a FIFO queue (max 10). When a spot is released or added, the first waiting vehicle that fits takes it.

## Parallel Component Description

Every time a vehicle parks, the system must check all spots to find the best free one. This check is done in parallel in `AvailabilityChecker`:

1. The spot list is split into chunks (about two per thread, at least 1000 spots each, so a small lot uses only one task).
2. `ParallelExecutor` runs one task per chunk on a fixed thread pool (one thread per CPU core). Each task returns the best spot in its chunk.
3. The results are combined to pick the overall best spot.

The scan only reads spot state. The actual occupation uses an atomic compare-and-set (`tryOccupy`), so two threads can never assign the same spot. If a task fails, it is logged and the other chunks' results are still used. If the scan is interrupted, the checker falls back to a sequential scan.

## Exception Handling Strategy

All custom exceptions extend `AppException`. The menu catches `AppException`, prints the error and returns to the menu, so one bad input never stops the program.

| Exception | When it is thrown |
| --- | --- |
| `InvalidVehicleException` | Plate is blank or wrong format, size is not compact/large, or the plate is already in the lot |
| `InvalidSpotException` | Spot size is blank or not compact/large |
| `ParkingFullException` | No free spot fits the vehicle (overflow). The service catches the overflow internally, queues the vehicle (or rejects it if the queue is full), then reports the result |
| `VehicleNotFoundException` | Releasing a plate that is not parked or waiting |
| `InvalidInputException` | Invalid menu or form input |

Unexpected runtime errors are caught by the menu and shown as `unexpected error.`

## How to Run

Requires **Java 17 or later**.

**IntelliJ IDEA:** open the project, mark `src/main/java` as Sources Root, then run `com.sait.parking.Application`.

**Command line (macOS / Linux)**, from the project root:

```bash
javac -d out $(find src/main/java -name "*.java")
java -cp out com.sait.parking.Application
```

**Menu**

```
1. Load sample data      - resets the lot and creates spots P1–P6
2. Park a vehicle        - enter plate and size
3. Release a vehicle     - enter plate
4. Add a parking spot    - enter size; the ID is generated
5. Show status           - spots, waiting queue and overflow count
0. Exit
```

Suggested demo: 1 → park a few vehicles until the lot is full (overflow → queue) → 3 release one (a queued vehicle takes the spot) → try an invalid plate or size → 5.
