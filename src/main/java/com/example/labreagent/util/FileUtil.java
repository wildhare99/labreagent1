package com.example.labreagent.util;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FileUtil {

    public static boolean saveToFile(Object object, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(object);
            return true;
        } catch (IOException e) {
            System.err.println("Error saving to file " + filename + ": " + e.getMessage());
            return false;
        }
    }

    public static <T> T loadFromFile(String filename, Class<T> clazz) {
        File file = new File(filename);
        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return clazz.cast(ois.readObject());
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error loading from file " + filename + ": " + e.getMessage());
            return null;
        }
    }

    public static List<String> readLines(String filename) {
        List<String> lines = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading file " + filename + ": " + e.getMessage());
        }
        return lines;
    }

    public static boolean writeLines(List<String> lines, String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (String line : lines) {
                bw.write(line);
                bw.newLine();
            }
            return true;
        } catch (IOException e) {
            System.err.println("Error writing to file " + filename + ": " + e.getMessage());
            return false;
        }
    }

    public static boolean createDirectoryIfNotExists(String directoryPath) {
        Path path = Paths.get(directoryPath);
        if (!Files.exists(path)) {
            try {
                Files.createDirectories(path);
                return true;
            } catch (IOException e) {
                System.err.println("Error creating directory " + directoryPath + ": " + e.getMessage());
                return false;
            }
        }
        return true;
    }

    public static boolean fileExists(String filename) {
        return new File(filename).exists();
    }

    public static boolean deleteFile(String filename) {
        File file = new File(filename);
        if (file.exists()) {
            return file.delete();
        }
        return true;
    }
}