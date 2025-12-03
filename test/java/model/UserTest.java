package model;

import exception.InvalidDataException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Tests")
public class UserTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create user with default constructor")
        void testDefaultConstructor() {
            User user = new User();
            
            assertNull(user.getFirstName());
            assertNull(user.getLastName());
            assertNull(user.getEmail());
        }

        @Test
        @DisplayName("Should create user with valid data")
        void testParameterizedConstructorWithValidData() throws InvalidDataException {
            String firstName = "john";
            String lastName = "doe";
            String email = "john.doe@university.edu";
            
            User user = new User(firstName, lastName, email);
            
            assertEquals("John", user.getFirstName());
            assertEquals("Doe", user.getLastName());
            assertEquals(email, user.getEmail());
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors for invalid data")
        void testParameterizedConstructorWithInvalidData() {
            assertThrows(InvalidDataException.class, () -> {
                new User("", "", "invalid-email");
            });
        }

        @Test
        @DisplayName("Should contain all validation errors in exception")
        void testConstructorWithMultipleErrors() {
            try {
                new User("", "", "not-an-email");
                fail("Should have thrown InvalidDataException");
            } catch (InvalidDataException e) {
                Map<String, String> errors = e.getErrors();
                assertTrue(errors.containsKey("firstName"));
                assertTrue(errors.containsKey("lastName"));
                assertTrue(errors.containsKey("email"));
                assertTrue(e.getMessage().contains("firstName"));
                assertTrue(e.getMessage().contains("lastName"));
                assertTrue(e.getMessage().contains("email"));
            }
        }

        @ParameterizedTest
        @CsvSource({
            "john, doe, john.doe@university.edu",
            "JANE, SMITH, jane.smith@university.edu",
            "  alice  ,  bob  , alice.bob@university.edu"
        })
        @DisplayName("Should create user with various name formats")
        void testParameterizedConstructorWithVariousInputs(String firstName, String lastName, String email) throws InvalidDataException {
            User user = new User(firstName, lastName, email);
            
            assertNotNull(user.getFirstName());
            assertNotNull(user.getLastName());
            assertEquals(email, user.getEmail());
        }
    }

    @Nested
    @DisplayName("Setter Tests")
    class SetterTests {

        @Test
        @DisplayName("Should set valid first name")
        void testSetFirstNameValid() throws InvalidDataException {
            User user = new User();
            user.setFirstName("jane");
            
            assertEquals("Jane", user.getFirstName());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for invalid first name")
        void testSetFirstNameInvalid() {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setFirstName("a");
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null first name")
        void testSetFirstNameNull() {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setFirstName(null);
            });
        }

        @Test
        @DisplayName("Should set valid last name")
        void testSetLastNameValid() throws InvalidDataException {
            User user = new User();
            user.setLastName("smith");
            
            assertEquals("Smith", user.getLastName());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for invalid last name")
        void testSetLastNameInvalid() {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setLastName("");
            });
        }

        @Test
        @DisplayName("Should set valid email")
        void testSetEmailValid() throws InvalidDataException {
            User user = new User();
            user.setEmail("test@example.com");
            
            assertEquals("test@example.com", user.getEmail());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for invalid email")
        void testSetEmailInvalid() {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setEmail("invalid-email");
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null email")
        void testSetEmailNull() {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setEmail(null);
            });
        }

        @ParameterizedTest
        @ValueSource(strings = {"a", "", "   ", "VeryLongNameThatExceedsTheMaximumAllowedLengthForNames"})
        @DisplayName("Should throw InvalidDataException for invalid first names")
        void testSetFirstNameWithInvalidValues(String invalidName) {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setFirstName(invalidName);
            });
        }

        @ParameterizedTest
        @ValueSource(strings = {"invalid-email", "@example.com", "test@", "test.example.com"})
        @DisplayName("Should throw InvalidDataException for invalid emails")
        void testSetEmailWithInvalidValues(String invalidEmail) {
            User user = new User();
            assertThrows(InvalidDataException.class, () -> {
                user.setEmail(invalidEmail);
            });
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return full name correctly")
        void testGetFullName() throws InvalidDataException {
            User user = new User("john", "doe", "john.doe@university.edu");
            
            assertEquals("John Doe", user.getFullName());
        }
    }

    @Nested
    @DisplayName("Factory Method Tests")
    class FactoryMethodTests {

        @Test
        @DisplayName("Should create user with valid names")
        void testCreateUserValid() {
            User user = User.createUser("alice", "bob");
            
            assertNotNull(user);
            assertEquals("Alice", user.getFirstName());
            assertEquals("Bob", user.getLastName());
            assertEquals("alice.bob@university.edu", user.getEmail());
        }

        @Test
        @DisplayName("Should return null for invalid names")
        void testCreateUserInvalid() {
            User user = User.createUser("a", "b");
            
            assertNull(user);
        }

        @ParameterizedTest
        @CsvSource({
            "alice, bob",
            "JOHN, DOE",
            "  jane  ,  smith  "
        })
        @DisplayName("Should create user with various valid name formats")
        void testCreateUserWithValidNames(String firstName, String lastName) {
            User user = User.createUser(firstName, lastName);
            
            assertNotNull(user);
            assertNotNull(user.getFirstName());
            assertNotNull(user.getLastName());
            assertNotNull(user.getEmail());
        }
    }

    @Nested
    @DisplayName("String Representation Tests")
    class StringRepresentationTests {

        @Test
        @DisplayName("Should return correct toString format")
        void testToString() throws InvalidDataException {
            User user = new User("john", "doe", "john.doe@university.edu");
            String result = user.toString();
            
            assertTrue(result.contains("User{"));
            assertTrue(result.contains("firstName='John'"));
            assertTrue(result.contains("lastName='Doe'"));
            assertTrue(result.contains("email='john.doe@university.edu'"));
        }

        @Test
        @DisplayName("Should handle null values in toString")
        void testToStringWithNullValues() {
            User user = new User();
            String result = user.toString();
            
            assertTrue(result.contains("User{"));
            assertTrue(result.contains("firstName='null'"));
            assertTrue(result.contains("lastName='null'"));
            assertTrue(result.contains("email='null'"));
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("Should be equal to identical user")
        void testEquals() throws InvalidDataException {
            User user1 = new User("john", "doe", "john.doe@university.edu");
            User user2 = new User("john", "doe", "john.doe@university.edu");
            User user3 = new User("jane", "doe", "jane.doe@university.edu");
            
            assertEquals(user1, user2);
            assertNotEquals(user1, user3);
            assertNotEquals(user1, null);
            assertEquals(user1, user1);
        }

        @Test
        @DisplayName("Should have same hash code for equal users")
        void testHashCode() throws InvalidDataException {
            User user1 = new User("john", "doe", "john.doe@university.edu");
            User user2 = new User("john", "doe", "john.doe@university.edu");
            
            assertEquals(user1.hashCode(), user2.hashCode());
        }
    }

    @Nested
    @DisplayName("Comparable Tests")
    class ComparableTests {

        @Test
        @DisplayName("Users should be ordered by email ignoring case")
        void testCompareTo() throws InvalidDataException {
            User userA = new User("Alice", "Anderson", "alice@example.com");
            User userB = new User("Bob", "Brown", "bob@example.com");

            List<User> users = Arrays.asList(userB, userA);
            Collections.sort(users);

            assertEquals(List.of(userA, userB), users);
        }

        @Test
        @DisplayName("Null emails should be handled last")
        void testCompareToHandlesNullEmail() throws InvalidDataException {
            User userWithEmail = new User("Alice", "Anderson", "alice@example.com");
            User userWithoutEmail = new User();
            userWithoutEmail.setEmail(null);

            int comparison = userWithEmail.compareTo(userWithoutEmail);

            assertTrue(comparison > 0);
        }
    }
}
