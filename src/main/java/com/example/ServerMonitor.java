package com.example;

import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.net.ConnectException;
import java.nio.file.*;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import org.apache.hc.core5.http.ParseException;

/**
 * ServerMonitor class that monitors server endpoints for JSON data
 * and watches for new JSON files in a specified directory
 */
public class ServerMonitor {
    private static final Logger logger = LoggerFactory.getLogger(ServerMonitor.class);
    
    private final String serverUrl;
    private final String watchDirectory;
    private final JsonParser jsonParser;
    private final CloseableHttpClient httpClient;
    private final ScheduledExecutorService scheduler;
    private WatchService watchService;
    private volatile boolean isRunning = false;
    
    public ServerMonitor(String serverUrl, String watchDirectory) {
        this.serverUrl = serverUrl;
        this.watchDirectory = watchDirectory;
        this.jsonParser = new JsonParser();
        this.httpClient = HttpClients.createDefault();
        this.scheduler = Executors.newScheduledThreadPool(2);
    }
    
    /**
     * Start monitoring the server and watching for file changes
     */
    public void startMonitoring() {
        if (isRunning) {
            logger.warn("Monitor is already running");
            return;
        }
        
        isRunning = true;
        logger.info("Starting server monitoring...");
        
        // Start server polling
        startServerPolling();
        
        // Start file watching
        startFileWatching();
        
        logger.info("Server monitoring started successfully");
    }
    
    /**
     * Stop monitoring
     */
    public void stopMonitoring() {
        if (!isRunning) {
            return;
        }
        
        logger.info("Stopping server monitoring...");
        isRunning = false;
        
        scheduler.shutdown();
        try {
            if (watchService != null) {
                watchService.close();
            }
            httpClient.close();
        } catch (IOException e) {
            logger.error("Error during cleanup: {}", e.getMessage());
        }
        
        logger.info("Server monitoring stopped");
    }
    
    /**
     * Start polling the server for JSON data
     */
    private void startServerPolling() {
        scheduler.scheduleWithFixedDelay(() -> {
            if (!isRunning) return;
            
            try {
                fetchJsonFromServer();
            } catch (Exception e) {
                logger.error("Error during server polling: {}", e.getMessage());
            }
        }, 0, 5, TimeUnit.SECONDS); // Poll every 5 seconds
    }
    
    /**
     * Start watching the directory for new JSON files
     */
    private void startFileWatching() {
        scheduler.submit(() -> {
            try {
                setupFileWatcher();
                watchForFileChanges();
            } catch (Exception e) {
                logger.error("Error in file watching: {}", e.getMessage());
            }
        });
    }
    
    /**
     * Setup the file watcher for the specified directory
     */
    private void setupFileWatcher() throws IOException {
        Path watchPath = Paths.get(watchDirectory);
        
        // Create directory if it doesn't exist
        if (!Files.exists(watchPath)) {
            Files.createDirectories(watchPath);
            logger.info("Created watch directory: {}", watchDirectory);
        }
        
        watchService = FileSystems.getDefault().newWatchService();
        watchPath.register(watchService, 
            StandardWatchEventKinds.ENTRY_CREATE,
            StandardWatchEventKinds.ENTRY_MODIFY);
        
        logger.info("Started watching directory: {}", watchDirectory);
    }
    
    /**
     * Watch for file changes in the directory
     */
    private void watchForFileChanges() {
        while (isRunning) {
            try {
                WatchKey key = watchService.poll(1, TimeUnit.SECONDS);
                if (key == null) continue;
                
                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();
                    
                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        continue;
                    }
                    
                    @SuppressWarnings("unchecked")
                    WatchEvent<Path> ev = (WatchEvent<Path>) event;
                    Path filename = ev.context();
                    
                    if (filename.toString().toLowerCase().endsWith(".json")) {
                        Path fullPath = Paths.get(watchDirectory).resolve(filename);
                        logger.info("Detected JSON file change: {}", fullPath);
                        
                        // Wait a bit to ensure file is fully written
                        Thread.sleep(500);
                        
                        // Process the JSON file
                        processJsonFile(fullPath.toString());
                    }
                }
                
                boolean valid = key.reset();
                if (!valid) {
                    logger.warn("Watch key no longer valid");
                    break;
                }
                
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            } catch (Exception e) {
                logger.error("Error in file watching: {}", e.getMessage());
            }
        }
    }
    
    /**
     * Fetch JSON from the server endpoint
     */
    private void fetchJsonFromServer() {
        try {
            HttpGet request = new HttpGet(serverUrl);
            request.setHeader("Accept", "application/json");
            
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                int statusCode = response.getCode();
                
                if (statusCode == 200) {
                    HttpEntity entity = response.getEntity();
                    if (entity != null) {
                        String jsonContent = EntityUtils.toString(entity);
                        logger.info("Fetched JSON from server: {}", serverUrl);
                        
                        // Call the parse method
                        boolean parseResult = jsonParser.parse(jsonContent);
                        if (parseResult) {
                            logger.info("Successfully processed JSON from server");
                        } else {
                            logger.warn("Failed to process JSON from server");
                        }
                    }
                } else if (statusCode == 404) {
                    logger.debug("JSON endpoint not found (404) - server may not have data yet");
                } else {
                    logger.warn("Server returned status code: {}", statusCode);
                }
            }
            
        } catch (ConnectException e) {
            logger.debug("Cannot connect to server - server may not be running yet");
        } catch (ParseException e) {
            logger.error("Error parsing response from server: {}", e.getMessage());
        } catch (IOException e) {
            logger.error("Error fetching JSON from server: {}", e.getMessage());
        }
    }
    
    /**
     * Process a JSON file that was detected in the watch directory
     */
    private void processJsonFile(String filePath) {
        try {
            logger.info("Processing JSON file: {}", filePath);
            boolean parseResult = jsonParser.parseFile(filePath);
            
            if (parseResult) {
                logger.info("Successfully processed JSON file: {}", filePath);
            } else {
                logger.warn("Failed to process JSON file: {}", filePath);
            }
            
        } catch (Exception e) {
            logger.error("Error processing JSON file {}: {}", filePath, e.getMessage());
        }
    }
    
    /**
     * Check if the server is available
     */
    public boolean isServerAvailable() {
        try {
            HttpGet request = new HttpGet(serverUrl);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                return response.getCode() < 500; // Consider 4xx as available but no content
            }
        } catch (Exception e) {
            return false;
        }
    }
}