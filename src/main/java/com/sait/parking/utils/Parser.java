package com.sait.parking.utils;

import com.sait.parking.utils.exception.InvalidInputException;

public interface Parser<T> {

    T parse(String input) throws InvalidInputException;
}
