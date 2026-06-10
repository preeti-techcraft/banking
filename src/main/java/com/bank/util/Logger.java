package com.bank.service;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;

/**
 * Singleton Logger class for application-wide logging.
 */
public class Logger {
    private static volatile Logger instance;
    private static final String LOG_FILE = "logs/bank.log";
    private PrintWriter writer;

    private Logger() {
        try {
            writer = new PrintWriter(new FileWriter(LOG_FILE, true), true);
        } catch (IOException e) {
            System.err.println("Failed to initialize logger: " + e.getMessage());
        }
    }

    public static Logger getInstance() {
        if (instance == null) {
            synchronized (Logger.class) {
                if (instance == null) {
                    instance = new Logger();
                }
            }
        }
        return instance;
    }

    public void info(String message) {
        log("INFO", message);
    }

    public void error(String message, Throwable t) {
        log("ERROR", message + " - " + t.toString());
    }
    
    public void error(String message) {
        log("ERROR", message);
    }

    public void performance(String operation, long durationMs) {
        log("PERFORMANCE", operation + " took " + durationMs + " ms");
    }

    private void log(String level, String message) {
        String logEntry = String.format("[%s] [%s] %s", LocalDateTime.now(), level, message);
        System.out.println(logEntry); // Print to console
        if (writer != null) {
            writer.println(logEntry); // Write to file
        }
    }

    public void close() {
        if (writer != null) {
            writer.close();
        }
    }
}
