package com.bank.util;

import com.bank.service.BankingSystem;
import com.bank.util.Logger;

import java.io.*;

/**
 * Singleton class to handle persistence of the BankingSystem state.
 */
public class FilePersistenceManager {
    private static volatile FilePersistenceManager instance;
    private static final String DATA_FILE = "data/bank_data.dat";
    private final Logger logger = Logger.getInstance();

    private FilePersistenceManager() {}

    public static FilePersistenceManager getInstance() {
        if (instance == null) {
            synchronized (FilePersistenceManager.class) {
                if (instance == null) {
                    instance = new FilePersistenceManager();
                }
            }
        }
        return instance;
    }

    public void saveData(BankingSystem bankingSystem) {
        long startTime = System.nanoTime();
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            oos.writeObject(bankingSystem);
            logger.info("Data successfully saved to " + DATA_FILE);
        } catch (IOException e) {
            logger.error("Failed to save data to file", e);
        }
        logger.performance("saveData", (System.nanoTime() - startTime) / 1_000_000);
    }

    public BankingSystem loadData() {
        long startTime = System.nanoTime();
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            logger.info("No existing data file found. Starting fresh.");
            return null;
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            BankingSystem system = (BankingSystem) ois.readObject();
            logger.info("Data successfully loaded from " + DATA_FILE);
            logger.performance("loadData", (System.nanoTime() - startTime) / 1_000_000);
            return system;
        } catch (IOException | ClassNotFoundException e) {
            logger.error("Failed to load data from file", e);
            return null;
        }
    }
}
