package com.cloudkitchen.repository;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Generic Java Serialization helper for safely reading and writing domain lists to disk.
 * Handles missing, empty, or corrupted files gracefully and writes via temp file replacement.
 */
public final class FileStorageHelper {
    private FileStorageHelper() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Serializable> List<T> loadList(String filePath) {
        File file = new File(filePath);
        if (!file.exists() || file.length() == 0) {
            return new ArrayList<>();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = ois.readObject();
            if (obj instanceof List<?> list) {
                return new ArrayList<>((List<T>) list);
            }
            System.err.println("[Storage Warning] Unexpected data format in " + filePath + ". Starting fresh.");
            return new ArrayList<>();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("[Storage Warning] Could not read " + filePath + " (" + e.getMessage() + "). Starting fresh.");
            return new ArrayList<>();
        }
    }

    public static <T extends Serializable> void saveList(String filePath, List<T> items) {
        File target = new File(filePath);
        File parent = target.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        File tempFile = new File(filePath + ".tmp");
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(tempFile))) {
            oos.writeObject(new ArrayList<>(items));
            oos.flush();
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to write " + filePath + ": " + e.getMessage());
            if (tempFile.exists()) {
                tempFile.delete();
            }
            return;
        }
        try {
            Files.move(tempFile.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            System.err.println("[Storage Error] Failed to replace " + filePath + ": " + e.getMessage());
        }
    }
}
