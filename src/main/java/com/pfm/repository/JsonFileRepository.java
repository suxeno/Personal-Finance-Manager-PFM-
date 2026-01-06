package com.pfm.repository;

import com.google.gson.Gson;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;
import java.util.function.Function;

public class JsonFileRepository<T> extends InMemoryRepository<T> {
    private final String filePath;
    private final Gson gson;
    private final Type listType;

    public JsonFileRepository(String filePath, Function<T, String> idExtractor, Gson gson, Type listType) {
        super(idExtractor);
        this.filePath = filePath;
        this.gson = gson;
        this.listType = listType;
        load(); // Load data on startup
    }

    private void load() {
        try (FileReader reader = new FileReader(filePath)) {
            List<T> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                loaded.forEach(super::save);
            }
        } catch (Exception e) {
            // File might not exist or data is corrupted.
            // Print error but allow app to start empty to fix itself.
            System.err.println("Error loading data from " + filePath + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    // I need to correct the usage of idExtractor in load().
    // InMemoryRepository fields are protected? I made storage protected, but
    // idExtractor is private.
    // I will modify InMemoryRepository to make idExtractor protected.

    @Override
    public void save(T entity) {
        super.save(entity);
        persist();
    }

    @Override
    public void delete(String id) {
        super.delete(id);
        persist();
    }

    private void persist() {
        try (FileWriter writer = new FileWriter(filePath)) {
            gson.toJson(findAll(), writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
