package com.sait.parking.utils;

public class Output {

    public static void error(String message) {
        System.out.println("[ERROR]: " + message);
    }

    public static void info(String message) {
        System.out.println("[INFO]: " + message);
    }

    public static void blank() {
        System.out.println();
    }
}
