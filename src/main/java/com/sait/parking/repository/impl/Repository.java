package com.sait.parking.repository;

import com.sait.parking.model.Identifiable;
import com.sait.parking.utils.exception.VehicleNotFoundException;

import java.util.List;
import java.util.function.Predicate;

public interface Repository<T extends Identifiable> {

    T add(T item);

    T findById(int id) throws VehicleNotFoundException;

    List<T> findAll();

    T update(int id, T item) throws VehicleNotFoundException;

    void remove(int id) throws VehicleNotFoundException;

    List<T> findBy(Predicate<T> condition);

    void clear();
}
