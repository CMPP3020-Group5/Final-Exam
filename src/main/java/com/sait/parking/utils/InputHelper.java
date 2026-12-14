package com.sait.parking.utils;

import com.sait.parking.utils.exception.InputEndedException;
import com.sait.parking.utils.exception.InvalidInputException;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InputHelper {

    private final Scanner scanner;

    public InputHelper(InputStream inputStream) {
        this.scanner = new Scanner(inputStream);
    }

    public int readInt(String prompt, int min, int max) {
        return read(prompt, input -> {
            try {
                int number = Integer.parseInt(input);
                if (number < min || number > max) {
                    throw new InvalidInputException("must be between " + min + " and " + max + ".");
                }
                return number;
            } catch (NumberFormatException e) {
                throw new InvalidInputException("must be a whole number.");
            }
        });
    }

    public String readNonEmpty(String prompt) {
        return read(prompt, input -> {
            if (input.isEmpty()) {
                throw new InvalidInputException("must not be empty.");
            }
            return input;
        });
    }

    public double readDouble(String prompt, double min, double max) {
        return read(prompt, input -> {
            try {
                double number = Double.parseDouble(input);
                if (!Double.isFinite(number)) {
                    throw new InvalidInputException("must be a number.");
                }
                if (number < min || number > max) {
                    throw new InvalidInputException("must be between " + min + " and " + max + ".");
                }
                return number;
            } catch (NumberFormatException e) {
                throw new InvalidInputException("must be a number.");
            }
        });
    }

    public boolean readYesNo(String prompt) {
        return read(prompt, input -> {
            if (input.equalsIgnoreCase("y") || input.equalsIgnoreCase("yes")) {
                return true;
            } else if (input.equalsIgnoreCase("n") || input.equalsIgnoreCase("no")) {
                return false;
            } else {
                throw new InvalidInputException("must be y or n.");
            }
        });
    }

    public <E extends Enum<E>> E readEnum(String prompt, Class<E> type) {
        return read(prompt, input -> {
            List<String> enumConstants = new ArrayList<>();
            for (E e : type.getEnumConstants()) {
                enumConstants.add(e.name());
                if (e.name().equalsIgnoreCase(input)) {
                    return e;
                }
            }
            throw new InvalidInputException("must be one of: " + String.join(", ", enumConstants) + ".");
        });
    }

    public LocalDate readDate(String prompt) {
        return read(prompt, input -> {
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                throw new InvalidInputException("invalid date, use yyyy-MM-dd.");
            }
        });
    }

    private String readLine(String prompt) {
        System.out.print(prompt + ": ");
        System.out.flush();
        if (!scanner.hasNextLine()) {
            throw new InputEndedException("Input ended.");
        }
        return scanner.nextLine().trim();
    }

    private <T> T read(String prompt, Parser<T> parser) {
        while (true) {
            String input = readLine(prompt);
            try {
                return parser.parse(input);
            } catch (InvalidInputException e) {
                Output.error(e.getMessage());
            }
        }
    }
}
