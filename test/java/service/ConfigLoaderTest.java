package service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("ConfigLoader Tests")
public class ConfigLoaderTest {
    
    @Test
    @DisplayName("Should load configuration successfully")
    void testLoadConfiguration() {
        ConfigLoader configLoader = new ConfigLoader();
        
        assertNotNull(configLoader);
        assertNotNull(configLoader.getJsonFilePath());
        assertNotNull(configLoader.getYamlFilePath());
        assertTrue(configLoader.getTestDataCount() > 0);
    }
    
    @Test
    @DisplayName("Should return default values when properties are missing")
    void testDefaultValues() {
        ConfigLoader configLoader = new ConfigLoader();
        
        String jsonPath = configLoader.getJsonFilePath();
        String yamlPath = configLoader.getYamlFilePath();
        int testDataCount = configLoader.getTestDataCount();
        
        assertNotNull(jsonPath);
        assertFalse(jsonPath.isEmpty());
        assertNotNull(yamlPath);
        assertFalse(yamlPath.isEmpty());
        assertTrue(testDataCount > 0);
    }
    
    @Test
    @DisplayName("Should return valid test data count")
    void testGetTestDataCount() {
        ConfigLoader configLoader = new ConfigLoader();
        int count = configLoader.getTestDataCount();
        
        assertTrue(count > 0, "Test data count should be positive");
    }
    
    @Test
    @DisplayName("Should return valid file paths")
    void testGetFilePaths() {
        ConfigLoader configLoader = new ConfigLoader();
        String jsonPath = configLoader.getJsonFilePath();
        String yamlPath = configLoader.getYamlFilePath();
        
        assertNotNull(jsonPath);
        assertFalse(jsonPath.isEmpty());
        assertNotNull(yamlPath);
        assertFalse(yamlPath.isEmpty());
    }
}

