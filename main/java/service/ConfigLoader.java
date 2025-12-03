package service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

public class ConfigLoader {
    private static final Logger logger = Logger.getLogger(ConfigLoader.class.getName());
    private static final String CONFIG_FILE = "config.properties";
    
    private final Properties properties;
    
    public ConfigLoader() {
        this.properties = new Properties();
        loadConfig();
    }
    
    private void loadConfig() {
        try {
            java.io.File configFile = new java.io.File(CONFIG_FILE);
            if (configFile.exists()) {
                try (InputStream inputStream = new java.io.FileInputStream(configFile)) {
                    properties.load(inputStream);
                    logger.info("Configuration loaded successfully from " + CONFIG_FILE);
                    return;
                }
            }
            
            try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
                if (inputStream == null) {
                    throw new IOException("Config file not found: " + CONFIG_FILE);
                }
                properties.load(inputStream);
                logger.info("Configuration loaded successfully from classpath: " + CONFIG_FILE);
            }
        } catch (IOException e) {
            logger.severe("Failed to load configuration file: " + e.getMessage());
            throw new RuntimeException("Failed to load configuration", e);
        }
    }
    
    public String getJsonFilePath() {
        String path = properties.getProperty("json.file.path");
        if (path == null || path.trim().isEmpty()) {
            logger.warning("json.file.path not found in config, using default: data/repositories.json");
            return "data/repositories.json";
        }
        return path;
    }
    
    public String getYamlFilePath() {
        String path = properties.getProperty("yaml.file.path");
        if (path == null || path.trim().isEmpty()) {
            logger.warning("yaml.file.path not found in config, using default: data/repositories.yaml");
            return "data/repositories.yaml";
        }
        return path;
    }
    
    public int getTestDataCount() {
        String countStr = properties.getProperty("test.data.count");
        if (countStr == null || countStr.trim().isEmpty()) {
            logger.warning("test.data.count not found in config, using default: 5");
            return 5;
        }
        try {
            int count = Integer.parseInt(countStr);
            if (count < 1) {
                logger.warning("test.data.count must be positive, using default: 5");
                return 5;
            }
            return count;
        } catch (Exception e) {
            logger.warning("Invalid test.data.count value: " + countStr + ", using default: 5");
            return 5;
        }
    }
}

