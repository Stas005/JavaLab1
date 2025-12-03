package service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator;
import exception.DataSerializationException;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Logger;

public class YamlSerializationService {
    private static final Logger logger = Logger.getLogger(YamlSerializationService.class.getName());
    private final ObjectMapper yamlMapper;
    
    public YamlSerializationService() {
        YAMLFactory yamlFactory = new YAMLFactory();
        yamlFactory.disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER);
        this.yamlMapper = new ObjectMapper(yamlFactory);
        yamlMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        yamlMapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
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
            
            yamlMapper.writeValue(file, items);
            logger.info("Successfully serialized " + items.size() + " items to YAML file: " + filePath);
        } catch (IOException e) {
            logger.severe("Failed to serialize to YAML file: " + filePath + " - " + e.getMessage());
            throw new DataSerializationException("Failed to serialize to YAML file: " + filePath, e);
        }
    }
    
    public <T> List<T> deserializeFromFile(String filePath, Class<T> itemClass) {
        if (filePath == null || filePath.trim().isEmpty()) {
            logger.warning("File path is null or empty");
            throw new DataSerializationException("File path cannot be null or empty");
        }
        
        File file = new File(filePath);
        if (!file.exists()) {
            logger.warning("YAML file does not exist: " + filePath);
            throw new DataSerializationException("YAML file does not exist: " + filePath);
        }
        
        try {
            YAMLFactory yamlFactory = new YAMLFactory();
            yamlFactory.disable(YAMLGenerator.Feature.WRITE_DOC_START_MARKER);
            ObjectMapper deserializationMapper = new ObjectMapper(yamlFactory);
            deserializationMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            deserializationMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            
            List<T> items = deserializationMapper.readValue(
                file,
                deserializationMapper.getTypeFactory().constructCollectionType(List.class, itemClass)
            );
            logger.info("Successfully deserialized " + items.size() + " items from YAML file: " + filePath);
            return items;
        } catch (IOException e) {
            logger.severe("Failed to deserialize from YAML file: " + filePath + " - " + e.getMessage());
            throw new DataSerializationException("Failed to deserialize from YAML file: " + filePath, e);
        }
    }
    
    public <T> String serializeToString(List<T> items) {
        if (items == null) {
            logger.warning("Attempting to serialize null collection");
            throw new DataSerializationException("Cannot serialize null collection");
        }
        
        try {
            String yaml = yamlMapper.writeValueAsString(items);
            logger.info("Successfully serialized " + items.size() + " items to YAML string");
            return yaml;
        } catch (JsonProcessingException e) {
            logger.severe("YAML processing error during serialization to string: " + e.getMessage());
            throw new DataSerializationException("YAML processing error during serialization to string", e);
        }
    }
    
    public <T> List<T> deserializeFromString(String yaml, Class<T> itemClass) {
        if (yaml == null || yaml.trim().isEmpty()) {
            logger.warning("YAML string is null or empty");
            throw new DataSerializationException("YAML string cannot be null or empty");
        }
        
        try {
            List<T> items = yamlMapper.readValue(
                yaml,
                yamlMapper.getTypeFactory().constructCollectionType(List.class, itemClass)
            );
            logger.info("Successfully deserialized " + items.size() + " items from YAML string");
            return items;
        } catch (JsonProcessingException e) {
            logger.severe("YAML processing error during deserialization from string: " + e.getMessage());
            throw new DataSerializationException("YAML processing error during deserialization from string", e);
        }
    }
}

