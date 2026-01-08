package sdiss.storage;

import sdiss.model.CustomSignal;
import sdiss.model.SignalEvent;
import sdiss.model.SignalType;
import sdiss.parser.SignalParser;

import java.io.*;
import java.util.*;

/**
 * Stores and manages custom distress signal messages.
 * Saves to a simple text file for persistence.
 */
public class CustomSignalStorage {

    private static final String STORAGE_FILE = "custom_signals.txt";
    private final Map<String, CustomSignal> customSignals;

    public CustomSignalStorage() {
        this.customSignals = new LinkedHashMap<>();
        loadFromFile();
    }

    /**
     * Save a new custom signal.
     */
    public void saveSignal(CustomSignal signal) {
        customSignals.put(signal.getName().toUpperCase(), signal);
        saveToFile();
        System.out.println("✓ Custom signal '" + signal.getName() + "' saved!");
    }

    /**
     * Get a custom signal by name.
     */
    public CustomSignal getSignal(String name) {
        return customSignals.get(name.toUpperCase());
    }

    /**
     * Get all custom signals.
     */
    public List<CustomSignal> getAllSignals() {
        return new ArrayList<>(customSignals.values());
    }

    /**
     * Delete a custom signal.
     */
    public boolean deleteSignal(String name) {
        CustomSignal removed = customSignals.remove(name.toUpperCase());
        if (removed != null) {
            saveToFile();
            System.out.println("✓ Custom signal '" + name + "' deleted!");
            return true;
        }
        return false;
    }

    /**
     * Check if a signal with given name exists.
     */
    public boolean hasSignal(String name) {
        return customSignals.containsKey(name.toUpperCase());
    }

    /**
     * Get count of saved signals.
     */
    public int getCount() {
        return customSignals.size();
    }

    /**
     * Save all custom signals to file.
     */
    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(STORAGE_FILE))) {
            writer.write("# SWW Custom Distress Signals\n");
            writer.write("# Format: NAME|Description|Pattern\n");
            writer.write("# Example: DANGER|Emergency danger signal|TAP TAP TAP PAUSE:1 TAP\n\n");

            for (CustomSignal signal : customSignals.values()) {
                String line = String.format("%s|%s|%s\n",
                    signal.getName(),
                    signal.getDescription(),
                    signal.getPatternString()
                );
                writer.write(line);
            }
        } catch (IOException e) {
            System.err.println("⚠ Warning: Could not save custom signals: " + e.getMessage());
        }
    }

    /**
     * Load custom signals from file.
     */
    private void loadFromFile() {
        File file = new File(STORAGE_FILE);
        if (!file.exists()) {
            return; // No saved signals yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();

                // Skip comments and empty lines
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                // Parse: NAME|Description|Pattern
                String[] parts = line.split("\\|", 3);
                if (parts.length == 3) {
                    String name = parts[0].trim();
                    String description = parts[1].trim();
                    String patternStr = parts[2].trim();

                    try {
                        List<SignalEvent> pattern = SignalParser.parse(patternStr);
                        CustomSignal signal = new CustomSignal(name, description, pattern);
                        customSignals.put(name.toUpperCase(), signal);
                    } catch (Exception e) {
                        System.err.println("⚠ Warning: Could not parse signal '" + name + "': " + e.getMessage());
                    }
                }
            }

            if (!customSignals.isEmpty()) {
                System.out.println("✓ Loaded " + customSignals.size() + " custom signal(s)");
            }
        } catch (IOException e) {
            System.err.println("⚠ Warning: Could not load custom signals: " + e.getMessage());
        }
    }
}

