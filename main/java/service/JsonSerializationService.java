package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import exception.DataSerializationException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class JsonSerializationService {
    private static final Logger logger = Logger.getLogger(JsonSerializationService.class.getName());
    private final ObjectMapper objectMapper;
    
    public JsonSerializationService() {
        this.objectMapper = new ObjectMapper();
        objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        objectMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    }
    
    public <T> void serializeToFile(List<T> items, String filePath, Class<T> itemClass) {
        if (items == null) {
            logger.warning("Attempting to serialize null collection");
            throw new DataSerializationException("Cannot serialize null collection");
        }
        
        if (filePath == null || filePath.trim().isEmpty()) {
            logger.warning("File path is null or empty");
            throw new DataSerializationException("File path cannot be null or empty");
        }
        
        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null && !parentDir.exists()) {
                boolean created = parentDir.mkdirs();
                if (!created) {
                    logger.warning("Failed to create parent directories for: " + filePath);
                }
            }
            
            objectMapper.writeValue(file, items);
            logger.info("Successfully serialized " + items.size() + " items to JSON file: " + filePath);
        } catch (IOException e) {
            logger.severe("Failed to serialize to JSON file: " + filePath + " - " + e.getMessage());
            throw new DataSerializationException("Failed to serialize to JSON file: " + filePath, e);
        }
    }
    
    public <T> List<T> deserializeFromFile(String filePath, Class<T> itemClass) {
        if (filePath == null || filePath.trim().isEmpty()) {
            logger.warning("File path is null or empty");
            throw new DataSerializationException("File path cannot be null or empty");
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            logger.warning("JSON file does not exist: " + filePath);
            throw new DataSerializationException("JSON file does not exist: " + filePath);
        }
        
        try {
            ObjectMapper deserializationMapper = new ObjectMapper();
            deserializationMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            deserializationMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            
            List<T> items = deserializationMapper.readValue(
                file,
                deserializationMapper.getTypeFactory().constructCollectionType(List.class, itemClass)
            );
            logger.info("Successfully deserialized " + items.size() + " items from JSON file: " + filePath);
            return items;
        } catch (IOException e) {
            logger.severe("Failed to deserialize from JSON file: " + filePath + " - " + e.getMessage());
            throw new DataSerializationException("Failed to deserialize from JSON file: " + filePath, e);
        }
    }
    
    public <T> String serializeToString(List<T> items) {
        if (items == null) {
            logger.warning("Attempting to serialize null collection");
            throw new DataSerializationException("Cannot serialize null collection");
        }
        
        try {
            String json = objectMapper.writeValueAsString(items);
            logger.info("Successfully serialized " + items.size() + " items to JSON string");
            return json;
        } catch (JsonProcessingException e) {
            logger.severe("JSON processing error during serialization to string: " + e.getMessage());
            throw new DataSerializationException("JSON processing error during serialization to string", e);
        }
    }
    
    public <T> List<T> deserializeFromString(String json, Class<T> itemClass) {
        if (json == null || json.trim().isEmpty()) {
            logger.warning("JSON string is null or empty");
            throw new DataSerializationException("JSON string cannot be null or empty");
        }
        
        try {
            List<T> items = objectMapper.readValue(
                json,
                objectMapper.getTypeFactory().constructCollectionType(List.class, itemClass)
            );
            logger.info("Successfully deserialized " + items.size() + " items from JSON string");
            return items;
        } catch (JsonProcessingException e) {
            logger.severe("JSON processing error during deserialization from string: " + e.getMessage());
            throw new DataSerializationException("JSON processing error during deserialization from string", e);
        }
    }
}

