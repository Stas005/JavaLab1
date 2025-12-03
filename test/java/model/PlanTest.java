package model;

import exception.InvalidDataException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

@DisplayName("Plan Tests")
public class PlanTest {

    @Nested
    @DisplayName("Constructor Tests")
    class ConstructorTests {

        @Test
        @DisplayName("Should create plan with default constructor")
        void testDefaultConstructor() {
            Plan plan = new Plan();
            
            assertNull(plan.getStartDate());
            assertNull(plan.getClient());
            assertNotNull(plan.getWorkouts());
            assertTrue(plan.getWorkouts().isEmpty());
        }

        @Test
        @DisplayName("Should create plan with valid data")
        void testParameterizedConstructorWithValidData() throws InvalidDataException {
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            Client client = new Client("john", "doe", "john.doe@university.edu", 
                                     model.Level.BEGINNER, null);
            List<Workout> workouts = new ArrayList<>();
            
            Plan plan = new Plan(workouts, startDate, client);
            
            assertEquals(startDate, plan.getStartDate());
            assertEquals(client, plan.getClient());
            assertEquals(workouts, plan.getWorkouts());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null startDate")
        void testConstructorWithNullStartDate() {
            assertThrows(InvalidDataException.class, () -> {
                new Plan(new ArrayList<>(), null, new Client("john", "doe", "john.doe@university.edu", Level.BEGINNER, null));
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null client")
        void testConstructorWithNullClient() {
            assertThrows(InvalidDataException.class, () -> {
                new Plan(new ArrayList<>(), new Date(System.currentTimeMillis() + 86400000), null);
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null workouts")
        void testConstructorWithNullWorkouts() {
            assertThrows(InvalidDataException.class, () -> {
                new Plan(null, new Date(System.currentTimeMillis() + 86400000), new Client("john", "doe", "john.doe@university.edu", Level.BEGINNER, null));
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException with multiple errors")
        void testConstructorWithMultipleErrors() {
            try {
                new Plan(null, null, null);
                fail("Should have thrown InvalidDataException");
            } catch (InvalidDataException e) {
                Map<String, String> errors = e.getErrors();
                assertTrue(errors.size() >= 2);
            }
        }
    }

    @Nested
    @DisplayName("Setter Tests")
    class SetterTests {

        @Test
        @DisplayName("Should set valid start date")
        void testSetStartDate() throws InvalidDataException {
            Plan plan = new Plan();
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            
            plan.setStartDate(startDate);
            
            assertEquals(startDate, plan.getStartDate());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null startDate")
        void testSetNullStartDate() {
            Plan plan = new Plan();
            assertThrows(InvalidDataException.class, () -> {
                plan.setStartDate(null);
            });
        }

        @Test
        @DisplayName("Should throw InvalidDataException for past startDate")
        void testSetPastStartDate() {
            Plan plan = new Plan();
            Date pastDate = new Date(System.currentTimeMillis() - 86400000); // Yesterday
            assertThrows(InvalidDataException.class, () -> {
                plan.setStartDate(pastDate);
            });
        }

        @Test
        @DisplayName("Should set valid client")
        void testSetClient() throws InvalidDataException {
            Plan plan = new Plan();
            Client client = new Client("jane", "smith", "jane.smith@university.edu", 
                                     model.Level.INTERMEDIATE, null);
            
            plan.setClient(client);
            
            assertEquals(client, plan.getClient());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null client")
        void testSetNullClient() {
            Plan plan = new Plan();
            assertThrows(InvalidDataException.class, () -> {
                plan.setClient(null);
            });
        }

        @Test
        @DisplayName("Should set valid workouts")
        void testSetWorkouts() throws InvalidDataException {
            Plan plan = new Plan();
            List<Workout> workouts = new ArrayList<>();
            workouts.add(new Workout("Workout 1", 30, Intensity.LOW, new ArrayList<>()));
            
            plan.setWorkouts(workouts);
            
            assertEquals(workouts, plan.getWorkouts());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for null workouts")
        void testSetNullWorkouts() {
            Plan plan = new Plan();
            assertThrows(InvalidDataException.class, () -> {
                plan.setWorkouts(null);
            });
        }
    }

    @Nested
    @DisplayName("Getter Tests")
    class GetterTests {

        @Test
        @DisplayName("Should return start date")
        void testGetStartDate() throws InvalidDataException {
            Plan plan = new Plan();
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            plan.setStartDate(startDate);
            
            assertEquals(startDate, plan.getStartDate());
        }

        @Test
        @DisplayName("Should return client")
        void testGetClient() throws InvalidDataException {
            Plan plan = new Plan();
            Client client = new Client("alice", "bob", "alice.bob@university.edu", 
                                     model.Level.ADVANCED, null);
            plan.setClient(client);
            
            assertEquals(client, plan.getClient());
        }

        @Test
        @DisplayName("Should return workouts")
        void testGetWorkouts() throws InvalidDataException {
            Plan plan = new Plan();
            List<Workout> workouts = new ArrayList<>();
            workouts.add(new Workout("Morning Workout", 45, Intensity.MEDIUM, new ArrayList<>()));
            workouts.add(new Workout("Evening Workout", 30, Intensity.HIGH, new ArrayList<>()));
            plan.setWorkouts(workouts);
            
            assertEquals(workouts, plan.getWorkouts());
            assertEquals(2, plan.getWorkouts().size());
        }
    }

    @Nested
    @DisplayName("Validation Tests")
    class ValidationTests {

        @Test
        @DisplayName("Should validate start date in future")
        void testValidateStartDateFuture() throws InvalidDataException {
            Plan plan = new Plan();
            Date futureDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            
            plan.setStartDate(futureDate);
            
            assertEquals(futureDate, plan.getStartDate());
        }

        @Test
        @DisplayName("Should throw InvalidDataException for start date in past")
        void testValidateStartDatePast() {
            Plan plan = new Plan();
            Date pastDate = new Date(System.currentTimeMillis() - 86400000); // Yesterday
            
            assertThrows(InvalidDataException.class, () -> {
                plan.setStartDate(pastDate);
            });
        }

        @Test
        @DisplayName("Should handle start date tomorrow")
        void testValidateStartDateTomorrow() throws InvalidDataException {
            Plan plan = new Plan();
            Date tomorrow = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            
            plan.setStartDate(tomorrow);
            
            assertEquals(tomorrow, plan.getStartDate());
        }
    }

    @Nested
    @DisplayName("String Representation Tests")
    class StringRepresentationTests {

        @Test
        @DisplayName("Should return correct toString format")
        void testToString() throws InvalidDataException {
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            Client client = new Client("john", "doe", "john.doe@university.edu", 
                                     model.Level.BEGINNER, null);
            List<Workout> workouts = new ArrayList<>();
            workouts.add(new Workout("Workout 1", 30, Intensity.LOW, new ArrayList<>()));
            
            Plan plan = new Plan(workouts, startDate, client);
            String result = plan.toString();
            
            assertTrue(result.contains("Plan{"));
            assertTrue(result.contains("startDate=" + startDate));
            assertTrue(result.contains("client=" + client.getFullName()));
            assertTrue(result.contains("workouts=" + workouts.size()));
        }

        @Test
        @DisplayName("Should handle null values in toString")
        void testToStringWithNullValues() {
            Plan plan = new Plan();
            String result = plan.toString();
            
            assertTrue(result.contains("Plan{"));
            assertTrue(result.contains("startDate=null"));
            assertTrue(result.contains("client=No Client"));
            assertTrue(result.contains("workouts=0"));
        }
    }

    @Nested
    @DisplayName("Equality Tests")
    class EqualityTests {

        @Test
        @DisplayName("Should be equal to identical plan")
        void testEquals() throws InvalidDataException {
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            Client client = new Client("john", "doe", "john.doe@university.edu", 
                                     model.Level.BEGINNER, null);
            List<Workout> workouts = new ArrayList<>();
            
            Plan plan1 = new Plan(workouts, startDate, client);
            Plan plan2 = new Plan(workouts, startDate, client);
            Plan plan3 = new Plan(workouts, new Date(System.currentTimeMillis() + 172800000), client); // Day after tomorrow
            
            assertEquals(plan1, plan2);
            assertNotEquals(plan1, plan3);
            assertNotEquals(plan1, null);
            assertEquals(plan1, plan1);
        }

        @Test
        @DisplayName("Should have same hash code for equal plans")
        void testHashCode() throws InvalidDataException {
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            Client client = new Client("john", "doe", "john.doe@university.edu", 
                                     model.Level.BEGINNER, null);
            List<Workout> workouts = new ArrayList<>();
            
            Plan plan1 = new Plan(workouts, startDate, client);
            Plan plan2 = new Plan(workouts, startDate, client);
            
            assertEquals(plan1.hashCode(), plan2.hashCode());
        }

        @Test
        @DisplayName("Should not be equal to different type")
        void testEqualsWithDifferentType() {
            Plan plan = new Plan();
            String notPlan = "not a plan";
            
            assertNotEquals(plan, notPlan);
        }

        @Test
        @DisplayName("Should not be equal to plan with different start date")
        void testEqualsWithDifferentStartDate() throws InvalidDataException {
            Client client = new Client("john", "doe", "john.doe@university.edu", 
                                     model.Level.BEGINNER, null);
            List<Workout> workouts = new ArrayList<>();
            
            Plan plan1 = new Plan(workouts, new Date(System.currentTimeMillis() + 86400000), client);
            Plan plan2 = new Plan(workouts, new Date(System.currentTimeMillis() + 172800000), client); // Day after tomorrow
            
            assertNotEquals(plan1, plan2);
        }

        @Test
        @DisplayName("Should not be equal to plan with different client")
        void testEqualsWithDifferentClient() throws InvalidDataException {
            Date startDate = new Date(System.currentTimeMillis() + 86400000); // Tomorrow
            Client client1 = new Client("john", "doe", "john.doe@university.edu", 
                                      model.Level.BEGINNER, null);
            Client client2 = new Client("jane", "smith", "jane.smith@university.edu", 
                                      model.Level.INTERMEDIATE, null);
            List<Workout> workouts = new ArrayList<>();
            
            Plan plan1 = new Plan(workouts, startDate, client1);
            Plan plan2 = new Plan(workouts, startDate, client2);
            
            assertNotEquals(plan1, plan2);
        }
    }

    @Nested
    @DisplayName("Comparable Tests")
    class ComparableTests {

        @Test
        @DisplayName("Plans should be ordered by start date then client name")
        void testCompareTo() throws InvalidDataException {
            Client clientA = new Client("Alice", "Alpha", "alice@example.com", Level.BEGINNER, null);
            Client clientB = new Client("Bob", "Beta", "bob@example.com", Level.BEGINNER, null);

            Plan planEarlier = new Plan(new ArrayList<>(), new Date(System.currentTimeMillis() + 1000), clientB);
            Plan planLater = new Plan(new ArrayList<>(), new Date(System.currentTimeMillis() + 2000), clientA);

            assertTrue(planEarlier.compareTo(planLater) < 0);

            Plan sameDateAlpha = new Plan(new ArrayList<>(), new Date(System.currentTimeMillis() + 3000), clientA);
            Plan sameDateBeta = new Plan(new ArrayList<>(), new Date(System.currentTimeMillis() + 3000), clientB);

            assertTrue(sameDateAlpha.compareTo(sameDateBeta) < 0);
        }
    }
}