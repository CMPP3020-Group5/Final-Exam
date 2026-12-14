package com.sait.parking.utils;

import com.sait.parking.utils.exception.AppException;
import com.sait.parking.utils.exception.InputEndedException;

import java.util.ArrayList;
import java.util.List;

public class Menu {

    private final String title;

    private final InputHelper inputHelper;

    private final List<String> labels = new ArrayList<>();

    private final List<MenuAction> menuActions = new ArrayList<>();

    public Menu(String title, InputHelper inputHelper) {
        this.title = title;
        this.inputHelper = inputHelper;
    }

    public void add(String label, MenuAction menuAction) {
        labels.add(label);
        menuActions.add(menuAction);
    }

    public void run() {
        while (true) {
            Output.blank();
            System.out.println(title);

            for (int i = 1; i <= labels.size(); i++) {
                System.out.println(i + ". " + labels.get(i - 1));
            }
            System.out.println("0. Exit");
            int choice = inputHelper.readInt("Choose", 0, labels.size());
            if (choice == 0) {
                break;
            } else {
                MenuAction menuAction = menuActions.get(choice - 1);
                if (menuAction != null) {
                    try {
                        menuAction.run();
                    } catch (AppException e) {
                        Output.error(e.getMessage());
                    } catch (InputEndedException e) {
                        throw e;
                    } catch (RuntimeException e) {
                        Output.error("unexpected error.");
                    }
                }
            }
        }
    }
}
