package com.sait.parking.repository.impl;

import com.sait.parking.model.Identifiable;
import com.sait.parking.repository.Repository;
import com.sait.parking.utils.exception.VehicleNotFoundException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Predicate;

public class InMemoryRepository<T extends Identifiable> implements Repository<T> {

    private final AtomicInteger nextId = new AtomicInteger(0);
    private final Map<Integer, T> store = new LinkedHashMap<Integer, T>();

    private final Class<T> type;

    public InMemoryRepository(Class<T> type) {
        this.type = type;
    }

    @Override
    public synchronized T add(T item) {
        int id = nextId.incrementAndGet();
        item.setId(id);
        store.put(id, item);
        return item;
    }

    @Override
    public synchronized T findById(int id) throws VehicleNotFoundException {
        T item = store.get(id);
        if (item == null) {
            throwNotFoundException(id);
        }
        return item;
    }

    @Override
    public synchronized List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public synchronized T update(int id, T item) throws VehicleNotFoundException {
        findById(id);
        item.setId(id);
        store.put(id, item);
        return item;
    }

    @Override
    public synchronized void remove(int id) throws VehicleNotFoundException {
        T item = store.remove(id);
        if (item == null) {
            throwNotFoundException(id);
        }
    }

    @Override
    public synchronized List<T> findBy(Predicate<T> condition) {
        return findAll().stream().filter(condition).toList();
    }

    @Override
    public void clear() {
        nextId.set(0);
        store.clear();
    }

    private void throwNotFoundException(int id) throws VehicleNotFoundException {
        throw new VehicleNotFoundException(type.getSimpleName() + " with id " + id + " not found");
    }
}
