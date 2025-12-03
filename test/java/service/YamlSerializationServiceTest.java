package service;

import exception.DataSerializationException;
import model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("YamlSerializationService Tests")
public class YamlSerializationServiceTest {
    
    private YamlSerializationService yamlService;
    
    @BeforeEach
    void setUp() {
        yamlService = new YamlSerializationService();
    }
    
    @Test
    @DisplayName("Should serialize and deserialize users correctly")
    void testSerializeDeserializeUsers(@TempDir Path tempDir) {
        List<User> originalUsers = new ArrayList<>();
        originalUsers.add(new User("John", "Doe", "john.doe@university.edu"));
        originalUsers.add(new User("Jane", "Smith", "jane.smith@university.edu"));
        
        File testFile = tempDir.resolve("test_users.yaml").toFile();
        
        yamlService.serializeToFile(originalUsers, testFile.getAbsolutePath(), User.class);
        List<User> deserializedUsers = yamlService.deserializeFromFile(testFile.getAbsolutePath(), User.class);
        
        assertNotNull(deserializedUsers);
        assertEquals(originalUsers.size(), deserializedUsers.size());
        assertEquals(originalUsers, deserializedUsers);
    }
    
    @Test
    @DisplayName("Should serialize and deserialize empty list")
    void testSerializeDeserializeEmptyList(@TempDir Path tempDir) {
        List<User> emptyList = new ArrayList<>();
        File testFile = tempDir.resolve("test_empty.yaml").toFile();
        
        yamlService.serializeToFile(emptyList, testFile.getAbsolutePath(), User.class);
        List<User> deserialized = yamlService.deserializeFromFile(testFile.getAbsolutePath(), User.class);
        
        assertNotNull(deserialized);
        assertTrue(deserialized.isEmpty());
    }
    
    @Test
    @DisplayName("Should throw exception when serializing null collection")
    void testSerializeNullCollection(@TempDir Path tempDir) {
        File testFile = tempDir.resolve("test.yaml").toFile();
        
        assertThrows(DataSerializationException.class, () -> {
            yamlService.serializeToFile(null, testFile.getAbsolutePath(), User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when file path is null")
    void testSerializeWithNullPath() {
        List<User> users = new ArrayList<>();
        users.add(new User("John", "Doe", "john.doe@university.edu"));
        
        assertThrows(DataSerializationException.class, () -> {
            yamlService.serializeToFile(users, null, User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when file path is empty")
    void testSerializeWithEmptyPath() {
        List<User> users = new ArrayList<>();
        users.add(new User("John", "Doe", "john.doe@university.edu"));
        
        assertThrows(DataSerializationException.class, () -> {
            yamlService.serializeToFile(users, "", User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when deserializing from non-existent file")
    void testDeserializeFromNonExistentFile() {
        assertThrows(DataSerializationException.class, () -> {
            yamlService.deserializeFromFile("nonexistent.yaml", User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when deserializing with null path")
    void testDeserializeWithNullPath() {
        assertThrows(DataSerializationException.class, () -> {
            yamlService.deserializeFromFile(null, User.class);
        });
    }
    
    @Test
    @DisplayName("Should serialize to string and deserialize from string")
    void testSerializeDeserializeString() {
        List<User> originalUsers = new ArrayList<>();
        originalUsers.add(new User("John", "Doe", "john.doe@university.edu"));
        originalUsers.add(new User("Jane", "Smith", "jane.smith@university.edu"));
        
        String yamlString = yamlService.serializeToString(originalUsers);
        List<User> deserializedUsers = yamlService.deserializeFromString(yamlString, User.class);
        
        assertNotNull(yamlString);
        assertFalse(yamlString.isEmpty());
        assertNotNull(deserializedUsers);
        assertEquals(originalUsers.size(), deserializedUsers.size());
        assertEquals(originalUsers, deserializedUsers);
    }
    
    @Test
    @DisplayName("Should throw exception when deserializing from null string")
    void testDeserializeFromNullString() {
        assertThrows(DataSerializationException.class, () -> {
            yamlService.deserializeFromString(null, User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when deserializing from empty string")
    void testDeserializeFromEmptyString() {
        assertThrows(DataSerializationException.class, () -> {
            yamlService.deserializeFromString("", User.class);
        });
    }
    
    @Test
    @DisplayName("Should throw exception when deserializing from invalid YAML")
    void testDeserializeFromInvalidYaml(@TempDir Path tempDir) {
        File testFile = tempDir.resolve("invalid.yaml").toFile();
        try {
            java.nio.file.Files.write(testFile.toPath(), "invalid: yaml: content: [".getBytes());
        } catch (Exception e) {
            fail("Failed to create test file");
        }
        
        assertThrows(DataSerializationException.class, () -> {
            yamlService.deserializeFromFile(testFile.getAbsolutePath(), User.class);
        });
    }
}

