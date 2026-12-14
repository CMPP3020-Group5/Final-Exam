package com.sait.parking;

import com.sait.parking.model.Vehicle;
import com.sait.parking.repository.Repository;
import com.sait.parking.repository.impl.InMemoryRepository;
import com.sait.parking.task.ParallelExecutor;
import com.sait.parking.utils.InputHelper;
import com.sait.parking.utils.Menu;
import com.sait.parking.utils.Output;
import com.sait.parking.utils.exception.InputEndedException;

public class Application {
    public static void main(String[] args) {
        runMenu();
    }

    private static void runMenu() {
        try (ParallelExecutor executor = new ParallelExecutor(4)) {
            InputHelper inputHelper = new InputHelper(System.in);
            Repository<Vehicle> repository = new InMemoryRepository<>(Vehicle.class);
            Menu menu = new Menu("===== Smart Parking System =====", inputHelper);

            // Load Sample Data
            menu.add("Load sample data", () -> {
            });

            //Park a vehicle
            menu.add("Park a vehicle", () -> {
            });

            //Release a vehicle
            menu.add("Release a vehicle", () -> {
            });

            //Add a parking spot
            menu.add("Add a parking spot", () -> {
            });

            //Show status
            menu.add("Show status", () -> {
            });

            //Check available spots
            menu.add("Check available spots", () -> {
            });

            menu.run();
        } catch (InputEndedException e) {
            System.out.println();
            System.out.println(e.getMessage());
        } finally {
            Output.info("Goodbye.");
        }
    }
}
