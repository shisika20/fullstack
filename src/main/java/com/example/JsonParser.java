package com.example;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

/**
 * JsonParser class responsible for parsing JSON data
 */
public class JsonParser {
    private static final Logger logger = LoggerFactory.getLogger(JsonParser.class);
    private final ObjectMapper objectMapper;
    
    public JsonParser() {
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * Parse method that processes JSON content
     * @param jsonContent The JSON content as a string
     * @return true if parsing was successful, false otherwise
     */
    public boolean parse(String jsonContent) {
        try {
            if (jsonContent == null || jsonContent.trim().isEmpty()) {
                logger.warn("Received empty or null JSON content");
                return false;
            }
            
            logger.info("Starting to parse JSON content...");
            
            // Parse the JSON
            JsonNode rootNode = objectMapper.readTree(jsonContent);
            
            // Process the JSON data (customize this based on your needs)
            processJsonData(rootNode);
            
            logger.info("JSON parsing completed successfully");
            return true;
            
        } catch (IOException e) {
            logger.error("Error parsing JSON content: {}", e.getMessage(), e);
            return false;
        } catch (Exception e) {
            logger.error("Unexpected error during JSON parsing: {}", e.getMessage(), e);
            return false;
        }
    }
    
    /**
     * Process the parsed JSON data
     * @param rootNode The root node of the parsed JSON
     */
    private void processJsonData(JsonNode rootNode) {
        logger.info("Processing JSON data...");
        
        // Example processing - customize based on your JSON structure
        if (rootNode.isObject()) {
            rootNode.fieldNames().forEachRemaining(fieldName -> {
                JsonNode fieldValue = rootNode.get(fieldName);
                logger.info("Field: {} = {}", fieldName, fieldValue.toString());
            });
        } else if (rootNode.isArray()) {
            for (int i = 0; i < rootNode.size(); i++) {
                JsonNode arrayItem = rootNode.get(i);
                logger.info("Array item {}: {}", i, arrayItem.toString());
            }
        } else {
            logger.info("JSON root is a simple value: {}", rootNode.toString());
        }
        
        // Add your custom processing logic here
        // For example: validate data, transform data, save to database, etc.
    }
    
    /**
     * Parse method overload that accepts a file path
     * @param jsonFilePath Path to the JSON file
     * @return true if parsing was successful, false otherwise
     */
    public boolean parseFile(String jsonFilePath) {
        try {
            logger.info("Parsing JSON file: {}", jsonFilePath);
            JsonNode rootNode = objectMapper.readTree(new java.io.File(jsonFilePath));
            processJsonData(rootNode);
            logger.info("JSON file parsing completed successfully");
            return true;
        } catch (IOException e) {
            logger.error("Error parsing JSON file {}: {}", jsonFilePath, e.getMessage(), e);
            return false;
        }
    }
}