package com.sait.parking;

import com.sait.parking.model.ParkingSpot;
import com.sait.parking.model.Vehicle;
import com.sait.parking.repository.Repository;
import com.sait.parking.repository.impl.InMemoryRepository;
import com.sait.parking.service.ParkingService;
import com.sait.parking.service.impl.ParkingServiceImpl;
import com.sait.parking.task.ParallelExecutor;
import com.sait.parking.utils.*;
import com.sait.parking.utils.exception.InputEndedException;

import java.util.Optional;

public class Application {
    public static void main(String[] args) {
        runMenu();
    }

    private static void runMenu() {
        try (ParallelExecutor executor = new ParallelExecutor(4)) {
            InputHelper inputHelper = new InputHelper(System.in);
            Repository<Vehicle> repository = new InMemoryRepository<>(Vehicle.class);
            Menu menu = new Menu("===== Smart Parking System =====", inputHelper);

            final ParkingService parkingService = new ParkingServiceImpl();

            // Load Sample Data
            menu.add("Load sample data", () -> {
                parkingService.reset();
                parkingService.addSpot("COMPACT");
                parkingService.addSpot("COMPACT");
                parkingService.addSpot("COMPACT");
                parkingService.addSpot("LARGE");
                parkingService.addSpot("LARGE");
                parkingService.addSpot("LARGE");

                showParkingSpotState(parkingService);
            });

            //Park a vehicle
            menu.add("Park a vehicle", () -> {
                Form form = new Form(inputHelper);
                form.text("plate", "Plate");
                form.text("size", "Size (Compact or Large)");
                Optional<FormData> result = form.run();
                if (result.isPresent()) {
                    FormData data = result.get();
                    parkingService.park(data.getString("plate"), data.getString("size"));
                    showParkingSpotState(parkingService);
                } else {
                    Output.info("cancelled.");
                }
            });

            //Release a vehicle
            menu.add("Release a vehicle", () -> {
                Form form = new Form(inputHelper);
                form.text("plate", "Plate");
                Optional<FormData> result = form.run();
                if (result.isPresent()) {
                    FormData data = result.get();
                    parkingService.release(data.getString("plate"));
                    showParkingSpotState(parkingService);
                } else {
                    Output.info("cancelled.");
                }
            });

            //Add a parking spot
            menu.add("Add a parking spot", () -> {
                Form form = new Form(inputHelper);
                form.text("size", "Size (Compact or Large)");
                Optional<FormData> result = form.run();
                if (result.isPresent()) {
                    FormData data = result.get();
                    parkingService.addSpot(data.getString("size"));
                    showParkingSpotState(parkingService);
                } else {
                    Output.info("cancelled.");
                }
            });

            //Show status
            menu.add("Show status", () -> {
                showState(parkingService);
            });

//            //Check available spots
//            menu.add("Check available spots", () -> {
//            });

            menu.run();
        } catch (InputEndedException e) {
            System.out.println();
            System.out.println(e.getMessage());
        } finally {
            Output.info("Goodbye.");
        }
    }

    private static void showState(ParkingService service) {
        for (ParkingSpot spot : service.getAllSpots()) {
            Output.info(spot.toString());
        }
        for (Vehicle vehicle : service.getWaitingQueue()) {
            Output.info("Waiting Queue: " + vehicle.toString());
        }
        Output.info("Overflow count: " + service.getOverflowCount());
    }

    private static void showParkingSpotState(ParkingService service) {
        for (ParkingSpot spot : service.getAllSpots()) {
            Output.info(spot.toString());
        }
    }

}
