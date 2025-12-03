package model;


import exception.InvalidDataException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Client Tests")
public class ClientTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create client with default constructor")
        void testDefaultConstructor() {
            Client client = new Client();
            
            assertNull(client.getFirstName());
            assertNull(client.getLastName());
            assertNull(client.getEmail());
            assertNull(client.getLevel());
            assertNull(client.getCoach());
        }

        @Test
        @DisplayName("Should create client with valid data")
        void testParameterizedConstructorWithValidData() throws InvalidDataException {
            String firstName = "john";
            String lastName = "doe";
            String email = "john.doe@university.edu";
            Level level = Level.BEGINNER;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client = new Client(firstName, lastName, email, level, coach);
            
            assertEquals("John", client.getFirstName());
            assertEquals("Doe", client.getLastName());
            assertEquals(email, client.getEmail());
            assertEquals(level, client.getLevel());
            assertEquals(coach, client.getCoach());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null level")
        void testConstructorWithNullLevel() {
            assertThrows(InvalidDataException.class, () -> {
                new Client("john", "doe", "john.doe@university.edu", null, null);
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors")
        void testConstructorWithMultipleErrors() {
            try {
                new Client("", "", "invalid-email", null, null);
                fail("Should have thrown InvalidDataException");
            } catch (InvalidDataException e) {
                Map<String, String> errors = e.getErrors();
                assertTrue(errors.containsKey("firstName") || errors.containsKey("lastName") || errors.containsKey("email") || errors.containsKey("level"));
            }
        }

        @ParameterizedTest
        @EnumSource(Level.class)
        @DisplayName("Should create client with different levels")
        void testConstructorWithDifferentLevels(Level level) throws InvalidDataException {
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Client client = new Client("john", "doe", "john.doe@university.edu", level, coach);
            
            assertEquals(level, client.getLevel());
        }
    }

    @Nested
    @DisplayName("Setter Tests")
    class SetterTests {

        @Test
        @DisplayName("Should set valid level")
        void testSetLevel() throws InvalidDataException {
            Client client = new Client();
            Level level = Level.INTERMEDIATE;
            
            client.setLevel(level);
            
            assertEquals(level, client.getLevel());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null level")
        void testSetNullLevel() {
            Client client = new Client();
            assertThrows(InvalidDataException.class, () -> {
                client.setLevel(null);
            });
        }

        @Test
        @DisplayName("Should set coach")
        void testSetCoach() throws InvalidDataException {
            Client client = new Client();
            Coach coach = new Coach("alice", "bob", "alice.bob@university.edu", 3);
            
            client.setCoach(coach);
            
            assertEquals(coach, client.getCoach());
        }

        @Test
        @DisplayName("Should set null coach")
        void testSetNullCoach() {
            Client client = new Client();
            client.setCoach(null);
            
            assertNull(client.getCoach());
        }
    }

    @Nested
    @DisplayName("Factory Method Tests")
    class FactoryMethodTests {

        @Test
        @DisplayName("Should create client with level object")
        void testCreateClientWithLevelObject() throws InvalidDataException {
            Level level = Level.ADVANCED;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 10);
            
            Client client = Client.createClient("john", "doe", level, coach);
            
            assertNotNull(client);
            assertEquals("John", client.getFirstName());
            assertEquals("Doe", client.getLastName());
            assertEquals("john.doe@university.edu", client.getEmail());
            assertEquals(level, client.getLevel());
            assertEquals(coach, client.getCoach());
        }

        @Test
        @DisplayName("Should create client with level string")
        void testCreateClientWithLevelString() throws InvalidDataException {
            String levelString = "beginner";
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client = Client.createClient("john", "doe", levelString, coach);
            
            assertNotNull(client);
            assertEquals("John", client.getFirstName());
            assertEquals("Doe", client.getLastName());
            assertEquals("john.doe@university.edu", client.getEmail());
            assertEquals(Level.BEGINNER, client.getLevel());
            assertEquals(coach, client.getCoach());
        }

        @Test
        @DisplayName("Should return null for invalid level string")
        void testCreateClientWithInvalidLevelString() throws InvalidDataException {
            String levelString = "invalid";
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client = Client.createClient("john", "doe", levelString, coach);
            
            assertNull(client);
        }

        @Test
        @DisplayName("Should return null for invalid names")
        void testCreateClientWithInvalidNames() throws InvalidDataException {
            Level level = Level.BEGINNER;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client = Client.createClient("a", "b", level, coach);
            
            assertNull(client);
        }

        @Test
        @DisplayName("Should return null for null level")
        void testCreateClientWithNullLevel() throws InvalidDataException {
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client = Client.createClient("john", "doe", (Level) null, coach);
            
            assertNull(client);
        }

        @ParameterizedTest
        @CsvSource({
            "beginner, BEGINNER",
            "intermediate, INTERMEDIATE", 
            "advanced, ADVANCED",
            "beg, BEGINNER",
            "inter, INTERMEDIATE",
            "adv, ADVANCED"
        })
        @DisplayName("Should create client with various level string formats")
        void testCreateClientWithVariousLevelStrings(String levelString, Level expectedLevel) throws InvalidDataException {
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Client client = Client.createClient("john", "doe", levelString, coach);
            
            assertNotNull(client);
            assertEquals(expectedLevel, client.getLevel());
        }
    }

    @Nested
    @DisplayName("String Representation Tests")
    class StringRepresentationTests {

        @Test
        @DisplayName("Should return correct toString format")
        void testToString() throws InvalidDataException {
            Level level = Level.INTERMEDIATE;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 7);
            Client client = new Client("john", "doe", "john.doe@university.edu", level, coach);
            
            String result = client.toString();
            
            assertTrue(result.contains("Client{"));
            assertTrue(result.contains("firstName='John'"));
            assertTrue(result.contains("lastName='Doe'"));
            assertTrue(result.contains("email='john.doe@university.edu'"));
            assertTrue(result.contains("level='INTERMEDIATE'"));
            assertTrue(result.contains("coach=Jane Smith"));
        }

        @Test
        @DisplayName("Should handle null coach in toString")
        void testToStringWithNullCoach() throws InvalidDataException {
            Level level = Level.BEGINNER;
            Client client = new Client("john", "doe", "john.doe@university.edu", level, null);
            
            String result = client.toString();
            
            assertTrue(result.contains("coach=No Coach"));
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("Should be equal to identical client")
        void testEquals() throws InvalidDataException {
            Level level1 = Level.BEGINNER;
            Level level2 = Level.BEGINNER;
            Coach coach1 = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Coach coach2 = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            
            Client client1 = new Client("john", "doe", "john.doe@university.edu", level1, coach1);
            Client client2 = new Client("john", "doe", "john.doe@university.edu", level2, coach2);
            Client client3 = new Client("jane", "doe", "jane.doe@university.edu", level1, coach1);
            
            assertEquals(client1, client2);
            assertNotEquals(client1, client3);
            assertNotEquals(client1, null);
            assertEquals(client1, client1);
        }

        @Test
        @DisplayName("Should have same hash code for equal clients")
        void testHashCode() throws InvalidDataException {
            Level level = Level.ADVANCED;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 10);
            
            Client client1 = new Client("john", "doe", "john.doe@university.edu", level, coach);
            Client client2 = new Client("john", "doe", "john.doe@university.edu", level, coach);
            
            assertEquals(client1.hashCode(), client2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal to different type")
        void testEqualsWithDifferentType() throws InvalidDataException {
            Level level = Level.BEGINNER;
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Client client = new Client("john", "doe", "john.doe@university.edu", level, coach);
            String notClient = "not a client";
            
            assertNotEquals(client, notClient);
        }

        @Test
        @DisplayName("Should not be equal to client with different level")
        void testEqualsWithDifferentLevel() throws InvalidDataException {
            Coach coach = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Client client1 = new Client("john", "doe", "john.doe@university.edu", Level.BEGINNER, coach);
            Client client2 = new Client("john", "doe", "john.doe@university.edu", Level.ADVANCED, coach);
            
            assertNotEquals(client1, client2);
        }

        @Test
        @DisplayName("Should not be equal to client with different coach")
        void testEqualsWithDifferentCoach() throws InvalidDataException {
            Level level = Level.BEGINNER;
            Coach coach1 = new Coach("jane", "smith", "jane.smith@university.edu", 5);
            Coach coach2 = new Coach("alice", "bob", "alice.bob@university.edu", 3);
            Client client1 = new Client("john", "doe", "john.doe@university.edu", level, coach1);
            Client client2 = new Client("john", "doe", "john.doe@university.edu", level, coach2);
            
            assertNotEquals(client1, client2);
        }
    }

    @Nested
    @DisplayName("Comparable Tests")
    class ComparableTests {

        @Test
        @DisplayName("Clients inherit email ordering")
        void testCompareTo() throws InvalidDataException {
            Coach coach = new Coach("Jane", "Smith", "jane.smith@example.com", 5);
            Client clientA = new Client("Alice", "Alpha", "alice@example.com", Level.BEGINNER, coach);
            Client clientB = new Client("Bob", "Beta", "bob@example.com", Level.ADVANCED, coach);

            List<Client> clients = Arrays.asList(clientB, clientA);
            Collections.sort(clients);

            assertEquals(List.of(clientA, clientB), clients);
        }
    }
}
