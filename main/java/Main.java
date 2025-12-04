import model.*;
import repositories.*;
import service.*;
import util.TestDataGenerator;
import exception.DataSerializationException;
import exception.InvalidDataException;

import java.util.*;
import java.util.stream.Collectors;
import java.util.logging.Logger;
import java.util.logging.FileHandler;
import java.util.logging.SimpleFormatter;

public class Main {
    private static final Logger logger = Logger.getLogger(Main.class.getName());

    private static void setupLogging() {
        try {
            FileHandler fileHandler = new FileHandler("logs/application.log");
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (Exception e) {
            System.err.println("Could not create log file: " + e.getMessage());
        }
    }
    
    public static void main(String[] args) {
        setupLogging();
        logger.info("Generic Repository Demonstration");
        
        try {
            demonstrateParallelLoadingAndProcessing();
            demonstrateAsyncProcessingComparison();
            
            logger.info("Application completed successfully");
            
        } catch (Exception e) {
            logger.severe("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void demonstrateValidation() {
        
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();
        
        System.out.println("--- Test 1: Creating objects with VALID data ---");
        try {
            User validUser = new User("John", "Doe", "john.doe@university.edu");
            System.out.println("✓ Successfully created User: " + validUser.getFullName());
            userRepository.add(validUser);
            System.out.println("✓ Successfully added User to repository\n");
            
            Coach validCoach = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
            System.out.println("✓ Successfully created Coach: " + validCoach.getFullName());
            coachRepository.add(validCoach);
            System.out.println("✓ Successfully added Coach to repository\n");
            
            Exercise validExercise = new Exercise("Push-ups", 10, 3);
            System.out.println("✓ Successfully created Exercise: " + validExercise.name());
            exerciseRepository.add(validExercise);
            System.out.println("✓ Successfully added Exercise to repository\n");
            
        } catch (InvalidDataException e) {
            System.out.println("✗ Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
        
        System.out.println("--- Test 2: Creating objects with INVALID data (single field) ---");
        try {
            User invalidUser = new User("", "Doe", "invalid-email");
            System.out.println("✗ ERROR: Should not have created invalid User");
        } catch (InvalidDataException e) {
            System.out.println("✓ Correctly caught InvalidDataException:");
            System.out.println("  " + e.getMessage());
            System.out.println("  Errors: " + e.getErrors() + "\n");
        }
        
        System.out.println("--- Test 3: Creating objects with INVALID data (multiple fields) ---");
        try {
            User invalidUser2 = new User("", "", "not-an-email");
            System.out.println("✗ ERROR: Should not have created invalid User");
        } catch (InvalidDataException e) {
            System.out.println("✓ Correctly caught InvalidDataException with multiple errors:");
            System.out.println("  " + e.getMessage());
            Map<String, String> errors = e.getErrors();
            System.out.println("  Total errors: " + errors.size());
            for (Map.Entry<String, String> error : errors.entrySet()) {
                System.out.println("    - " + error.getKey() + ": " + error.getValue());
            }
            System.out.println();
        }
        
        System.out.println("--- Test 4: Testing setters with INVALID data ---");
        try {
            User user = new User("Valid", "Name", "valid@university.edu");
            System.out.println("✓ Created valid User");
            
            try {
                user.setFirstName("");
                System.out.println("✗ ERROR: Should not have set invalid firstName");
            } catch (InvalidDataException e) {
                System.out.println("✓ Correctly caught InvalidDataException in setFirstName:");
                System.out.println("  " + e.getMessage() + "\n");
            }
            
            try {
                user.setEmail("invalid-email");
                System.out.println("✗ ERROR: Should not have set invalid email");
            } catch (InvalidDataException e) {
                System.out.println("✓ Correctly caught InvalidDataException in setEmail:");
                System.out.println("  " + e.getMessage() + "\n");
            }
            
        } catch (InvalidDataException e) {
            System.out.println("✗ Unexpected error: " + e.getMessage());
        }
        
        System.out.println("--- Test 5: Testing record constructors with INVALID data ---");
        try {
            Exercise invalidExercise = new Exercise("", -1, 0);
            System.out.println("✗ ERROR: Should not have created invalid Exercise");
        } catch (RuntimeException e) {
            if (e.getCause() instanceof InvalidDataException) {
                InvalidDataException ide = (InvalidDataException) e.getCause();
                System.out.println("✓ Correctly caught InvalidDataException for Exercise:");
                System.out.println("  " + ide.getMessage());
                Map<String, String> errors = ide.getErrors();
                System.out.println("  Total errors: " + errors.size());
                for (Map.Entry<String, String> error : errors.entrySet()) {
                    System.out.println("    - " + error.getKey() + ": " + error.getValue());
                }
            } else {
                System.out.println("✗ Unexpected exception: " + e.getClass().getName());
            }
            System.out.println();
        }
        
        System.out.println("--- Test 6: Testing repository validation ---");
        try {
            User validUser2 = new User("Jane", "Smith", "jane.smith@university.edu");
            userRepository.add(validUser2);
            System.out.println("✓ Successfully added valid User to repository");
            
            try {
                User duplicate = new User("Jane", "Smith", "jane.smith@university.edu");
                userRepository.add(duplicate);
                System.out.println("✗ ERROR: Should not have added duplicate");
            } catch (InvalidDataException e) {
                System.out.println("✓ Correctly caught InvalidDataException for duplicate:");
                System.out.println("  " + e.getMessage() + "\n");
            }
            
        } catch (InvalidDataException e) {
            System.out.println("✗ Unexpected error: " + e.getMessage());
        }
        
        System.out.println("--- Test 7: Complex object validation ---");
        try {
            Coach coach = new Coach("Bob", "Johnson", "bob.johnson@university.edu", 10);
            Client invalidClient = new Client("", "Client", "invalid@email", null, coach);
            System.out.println("✗ ERROR: Should not have created invalid Client");
        } catch (InvalidDataException e) {
            System.out.println("✓ Correctly caught InvalidDataException for Client:");
            System.out.println("  " + e.getMessage());
            Map<String, String> errors = e.getErrors();
            System.out.println("  Total errors: " + errors.size());
            for (Map.Entry<String, String> error : errors.entrySet()) {
                System.out.println("    - " + error.getKey() + ": " + error.getValue());
            }
            System.out.println();
        }
        
        System.out.println("=== VALIDATION DEMONSTRATION COMPLETE ===\n");
    }
    
    private static void demonstrateGenericRepository() {
        
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();
        
        System.out.println("--- Creating Different Object Types ---");
        
        try {
            User user1 = new User("John", "Doe", "john.doe@university.edu");
            User user2 = new User("Jane", "Smith", "jane.smith@university.edu");
            User user3 = new User("Bob", "Johnson", "bob.johnson@university.edu");
            
            Coach coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
            Coach coach2 = new Coach("Charlie", "Brown", "charlie.brown@university.edu", 10);
            
            Exercise exercise1 = new Exercise("Push-ups", 10, 3);
            Exercise exercise2 = new Exercise("Sit-ups", 15, 3);
            Exercise exercise3 = new Exercise("Squats", 12, 4);

            Client client1 = new Client("Laura", "Lopez", "laura.lopez@university.edu", Level.BEGINNER, coach1);
            Client client2 = new Client("Kevin", "Kim", "kevin.kim@university.edu", Level.ADVANCED, coach2);

            Workout workout1 = new Workout("Cardio Blast", 30, Intensity.HIGH, Arrays.asList(exercise1, exercise2));
            Workout workout2 = new Workout("Strength Builder", 45, Intensity.MEDIUM, Arrays.asList(exercise2, exercise3));

            Plan plan1 = new Plan(new ArrayList<>(List.of(workout1)), new Date(System.currentTimeMillis() + 86_400_000L), client1);
            Plan plan2 = new Plan(new ArrayList<>(List.of(workout2)), new Date(System.currentTimeMillis() + 172_800_000L), client2);

            Progress progress1 = new Progress(new Date(System.currentTimeMillis() - 86_400_000L), 72.5, 23.1, client1);
            Progress progress2 = new Progress(new Date(System.currentTimeMillis()), 70.0, 22.4, client1);
            
            System.out.println("\n--- Adding Objects to Repositories ---");
            
            System.out.println("Adding users...");
            userRepository.add(user1);
            userRepository.add(user2);
            userRepository.add(user3);
            
            System.out.println("\nAdding coaches...");
            coachRepository.add(coach1);
            coachRepository.add(coach2);

            System.out.println("\nAdding clients...");
            clientRepository.add(client1);
            clientRepository.add(client2);
            
            System.out.println("\nAdding exercises...");
            exerciseRepository.add(exercise1);
            exerciseRepository.add(exercise2);
            exerciseRepository.add(exercise3);

            System.out.println("\nAdding workouts...");
            workoutRepository.add(workout1);
            workoutRepository.add(workout2);

            System.out.println("\nAdding plans...");
            planRepository.add(plan1);
            planRepository.add(plan2);

            System.out.println("\nAdding progress entries...");
            progressRepository.add(progress1);
            progressRepository.add(progress2);
        } catch (InvalidDataException e) {
            logger.severe("Validation error in demonstrateGenericRepository: " + e.getMessage());
            System.err.println("Validation error: " + e.getMessage());
            e.printStackTrace();
            return;
        }
        
        System.out.println("\nFind by Identity");
        
        User foundUser = userRepository.findByIdentity("john.doe@university.edu");
        if (foundUser != null) {
            System.out.println("Found user: " + foundUser.getFullName() + " (" + foundUser.getEmail() + ")");
        }
        
        User foundUser2 = userRepository.findByIdentity("jane.smith@university.edu");
        if (foundUser2 != null) {
            System.out.println("Found user: " + foundUser2.getFullName() + " (" + foundUser2.getEmail() + ")");
        }
        
        Coach foundCoach = coachRepository.findByIdentity("alice.williams@university.edu");
        if (foundCoach != null) {
            System.out.println("Found coach: " + foundCoach.getFullName() + " (" + foundCoach.getEmail() + ", " + foundCoach.getExperienceYears() + " years)");
        }
        
        Exercise foundExercise = exerciseRepository.findByIdentity("Push-ups");
        if (foundExercise != null) {
            System.out.println("Found exercise: " + foundExercise.name() + " (" + foundExercise.reps() + " reps, " + foundExercise.sets() + " sets)");
        }
        
        System.out.println("\n--- Demonstrating Duplicate Handling ---");
        
        try {
            User duplicateUser = new User("John", "Doe", "john.doe@university.edu");
            System.out.println("\nTry to add duplicate user with email: john.doe@university.edu");
            System.out.println("User to add: " + duplicateUser.getFullName() + " (" + duplicateUser.getEmail() + ")");
            try {
                userRepository.add(duplicateUser);
                System.out.println("ERROR: Should have thrown exception for duplicate");
            } catch (InvalidDataException e) {
                System.out.println("Correctly caught InvalidDataException for duplicate: " + e.getMessage());
            }
            System.out.println(userRepository.getAll().size());
            System.out.println("Original user still in repository: " + userRepository.findByIdentity("john.doe@university.edu").getFullName());
            
            Exercise duplicateExercise = new Exercise("Push-ups", 20, 5);
            System.out.println("\nTry to add duplicate exercise with name: Push-ups");
            try {
                exerciseRepository.add(duplicateExercise);
                System.out.println("ERROR: Should have thrown exception for duplicate");
            } catch (InvalidDataException e) {
                System.out.println("Correctly caught InvalidDataException for duplicate: " + e.getMessage());
            }
            System.out.println(exerciseRepository.getAll().size());
            Exercise existingExercise = exerciseRepository.findByIdentity("Push-ups");
            System.out.println("Original exercise still in repository: " + existingExercise.name() + " (" + existingExercise.reps() + " reps, " + existingExercise.sets() + " sets)");
        } catch (InvalidDataException e) {
            logger.warning("Error creating duplicate objects: " + e.getMessage());
        }
        
        System.out.println("\n--- Sorting Demonstrations ---");

        printCollection("Users sorted by identity", userRepository.sortByIdentity(SortOrder.ASCENDING));
        printCollection("Users sorted by first name", userRepository.sortByFirstName(SortOrder.ASCENDING));
        printCollection("Users sorted by last name desc", userRepository.sortByLastName(SortOrder.DESCENDING));

        printCollection("Coaches by experience desc", coachRepository.sortByExperience(SortOrder.DESCENDING));
        printCollection("Clients by level asc", clientRepository.sortByLevel(SortOrder.ASCENDING));
        printCollection("Clients by coach name desc", clientRepository.sortByCoachName(SortOrder.DESCENDING));

        printCollection("Exercises by reps asc", exerciseRepository.sortByReps(SortOrder.ASCENDING));
        printCollection("Workouts by intensity asc", workoutRepository.sortByIntensity(SortOrder.ASCENDING));

        printCollection("Plans by start date asc", planRepository.sortByStartDate(SortOrder.ASCENDING));
        printCollection("Progress entries by BMI desc", progressRepository.sortByBmi(SortOrder.DESCENDING));

        System.out.println("\n--- GetAll ---");
        
        List<User> allUsers = userRepository.getAll();
        System.out.println("\nAll users in repository (" + allUsers.size() + "):");
        for (User user : allUsers) {
            System.out.println("  - " + user.getFullName() + " (" + user.getEmail() + ")");
        }
        
        List<Coach> allCoaches = coachRepository.getAll();
        System.out.println("\nAll coaches in repository (" + allCoaches.size() + "):");
        for (Coach coach : allCoaches) {
            System.out.println("  - " + coach.getFullName() + " (" + coach.getEmail() + ", " + coach.getExperienceYears() + " years)");
        }
        
        List<Exercise> allExercises = exerciseRepository.getAll();
        System.out.println("\nAll exercises in repository (" + allExercises.size() + "):");
        for (Exercise exercise : allExercises) {
            System.out.println("  - " + exercise.name() + " (" + exercise.reps() + " reps, " + exercise.sets() + " sets)");
        }
        
        System.out.println("\n--- Delete ---");
        
        boolean deleted = userRepository.delete("bob.johnson@university.edu");
        System.out.println("Deleted user with email 'bob.johnson@university.edu': " + deleted);
        System.out.println(userRepository.getAll().size());
        
        boolean deletedCoach = coachRepository.delete("charlie.brown@university.edu");
        System.out.println("Deleted coach with email 'charlie.brown@university.edu': " + deletedCoach);
        System.out.println(coachRepository.getAll().size());
        
        boolean deletedExercise = exerciseRepository.delete("Squats");
        System.out.println("Deleted exercise with name 'Squats': " + deletedExercise);
        System.out.println(exerciseRepository.getAll().size());
        
        System.out.println("\n--- COMPLETE ---");
    }

    private static void demonstrateSearchMethods() {
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();
        
        Client client3 = null;
        try {
            User user4 = new User("John", "Smith", "john.smith@university.edu");
            User user5 = new User("Alice", "Doe", "alice.doe@university.edu");
            userRepository.add(user4);
            userRepository.add(user5);
            
            Coach coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
            Coach coach3 = new Coach("David", "Wilson", "david.wilson@university.edu", 7);
            Coach coach4 = new Coach("Emma", "Brown", "emma.brown@university.edu", 3);
            coachRepository.add(coach1);
            coachRepository.add(coach3);
            coachRepository.add(coach4);
            
            Exercise exercise4 = new Exercise("Pull-ups", 8, 3);
            Exercise exercise5 = new Exercise("Push-ups Advanced", 20, 4);
            Exercise exercise6 = new Exercise("Lunges", 12, 3);
            exerciseRepository.add(exercise4);
            exerciseRepository.add(exercise5);
            exerciseRepository.add(exercise6);
            
            client3 = new Client("Sarah", "Johnson", "sarah.johnson@university.edu", Level.INTERMEDIATE, coach3);
            Client client4 = new Client("Mike", "Doe", "mike.doe@university.edu", Level.BEGINNER, coach1);
            clientRepository.add(client3);
            clientRepository.add(client4);
            
            Workout workout3 = new Workout("Full Body Workout", 60, Intensity.HIGH, Arrays.asList(exercise4, exercise5));
            Workout workout4 = new Workout("Cardio Session", 25, Intensity.LOW, Arrays.asList(exercise6));
            workoutRepository.add(workout3);
            workoutRepository.add(workout4);
            
            Plan plan3 = new Plan(new ArrayList<>(Arrays.asList(workout3, workout4)), 
                    new Date(System.currentTimeMillis() + 259_200_000L), client3);
            planRepository.add(plan3);
            
            Progress progress3 = new Progress(new Date(System.currentTimeMillis() - 43_200_000L), 75.0, 24.0, client3);
            progressRepository.add(progress3);
        } catch (InvalidDataException e) {
            logger.severe("Validation error in demonstrateSearchMethods: " + e.getMessage());
            System.err.println("Validation error: " + e.getMessage());
            return;
        }
        
        System.out.println("\n--- Search by First Name ---");
        List<User> usersNamedJohn = userRepository.findByFirstName("John");
        System.out.println("Users named John: " + usersNamedJohn.size());
        usersNamedJohn.forEach(u -> System.out.println("  - " + u.getFullName()));
        
        System.out.println("\n--- Search by Last Name ---");
        List<User> usersNamedDoe = userRepository.findByLastName("Doe");
        System.out.println("Users named Doe: " + usersNamedDoe.size());
        usersNamedDoe.forEach(u -> System.out.println("  - " + u.getFullName()));
        
        System.out.println("\n--- Search by Email Containing ---");
        List<User> usersWithEdu = userRepository.findByEmailContaining("university");
        System.out.println("Users with 'university' in email: " + usersWithEdu.size());
        
        System.out.println("\n--- Search Coaches by Experience Range ---");
        List<Coach> experiencedCoaches = coachRepository.findByExperienceRange(5, 10);
        System.out.println("Coaches with 5-10 years experience: " + experiencedCoaches.size());
        experiencedCoaches.forEach(c -> System.out.println("  - " + c.getFullName() + " (" + c.getExperienceYears() + " years)"));
        
        System.out.println("\n--- Search Exercises by Name Containing ---");
        List<Exercise> pushUpExercises = exerciseRepository.findByNameContaining("Push");
        System.out.println("Exercises with 'Push' in name: " + pushUpExercises.size());
        pushUpExercises.forEach(e -> System.out.println("  - " + e.name()));
        
        System.out.println("\n--- Search Exercises by Reps Range ---");
        List<Exercise> exercisesWithReps = exerciseRepository.findByRepsRange(10, 15);
        System.out.println("Exercises with 10-15 reps: " + exercisesWithReps.size());
        exercisesWithReps.forEach(e -> System.out.println("  - " + e.name() + " (" + e.reps() + " reps)"));
        
        System.out.println("\n--- Search Clients by Level ---");
        List<Client> beginnerClients = clientRepository.findByLevel(Level.BEGINNER);
        System.out.println("Beginner clients: " + beginnerClients.size());
        beginnerClients.forEach(c -> System.out.println("  - " + c.getFullName()));
        
        System.out.println("\n--- Search Workouts by Duration Range ---");
        List<Workout> shortWorkouts = workoutRepository.findByDurationRange(20, 35);
        System.out.println("Workouts 20-35 minutes: " + shortWorkouts.size());
        shortWorkouts.forEach(w -> System.out.println("  - " + w.title() + " (" + w.durationMinutes() + " min)"));
        
        System.out.println("\n--- Search Workouts by Intensity ---");
        List<Workout> highIntensityWorkouts = workoutRepository.findByIntensity(Intensity.HIGH);
        System.out.println("High intensity workouts: " + highIntensityWorkouts.size());
        highIntensityWorkouts.forEach(w -> System.out.println("  - " + w.title()));
        
        System.out.println("\n--- Find All Exercises in Workouts (flatMap) ---");
        List<Exercise> allExercisesInWorkouts = workoutRepository.findExercisesInWorkouts();
        System.out.println("All unique exercises in workouts: " + allExercisesInWorkouts.size());
        allExercisesInWorkouts.forEach(e -> System.out.println("  - " + e.name()));
        
        System.out.println("\n--- Search Plans by Client ---");
        if (client3 != null) {
            List<Plan> client3Plans = planRepository.findByClient(client3);
            System.out.println("Plans for " + client3.getFullName() + ": " + client3Plans.size());
        } else if (!clientRepository.getAll().isEmpty()) {
            Client firstClient = clientRepository.getAll().get(0);
            List<Plan> clientPlans = planRepository.findByClient(firstClient);
            System.out.println("Plans for " + firstClient.getFullName() + ": " + clientPlans.size());
        }
        
        System.out.println("\n--- Search Progress by Weight Range ---");
        List<Progress> progressInRange = progressRepository.findByWeightRange(70.0, 75.0);
        System.out.println("Progress entries with weight 70-75 kg: " + progressInRange.size());
        progressInRange.forEach(p -> System.out.println("  - " + p.getWeight() + " kg, BMI: " + p.getBmi()));
    }
    
    private static void demonstrateTerminalOperations() {
        UserRepository userRepository = new UserRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        CoachRepository coachRepository = new CoachRepository();
        
        try {
            userRepository.add(new User("Test1", "User1", "test1@test.com"));
            userRepository.add(new User("Test2", "User2", "test2@test.com"));
            userRepository.add(new User("Test3", "User3", "test3@test.com"));
            
            exerciseRepository.add(new Exercise("Exercise1", 10, 3));
            exerciseRepository.add(new Exercise("Exercise2", 15, 4));
            exerciseRepository.add(new Exercise("Exercise3", 20, 5));
            
            coachRepository.add(new Coach("Coach1", "Last1", "coach1@test.com", 5));
            coachRepository.add(new Coach("Coach2", "Last2", "coach2@test.com", 10));
            coachRepository.add(new Coach("Coach3", "Last3", "coach3@test.com", 15));
        } catch (InvalidDataException e) {
            logger.severe("Validation error in demonstrateTerminalOperations: " + e.getMessage());
            System.err.println("Validation error: " + e.getMessage());
            return;
        }
        
        Set<String> userEmails = userRepository.getAll().stream()
                .map(User::getEmail)
                .collect(Collectors.toSet());
        System.out.println("User emails as Set: " + userEmails);
        
        Map<String, Integer> exerciseRepsMap = exerciseRepository.getAll().stream()
                .collect(Collectors.toMap(Exercise::name, Exercise::reps));
        System.out.println("Exercise name -> reps Map: " + exerciseRepsMap);
        
        List<String> coachNames = coachRepository.getAll().stream()
                .filter(c -> c.getExperienceYears() >= 10)
                .map(Coach::getFullName)
                .collect(Collectors.toList());
        System.out.println("Experienced coaches (10+ years): " + coachNames);
        
        System.out.println("\n--- FOREACH Operation ---");
        System.out.println("Printing all exercises:");
        exerciseRepository.getAll().stream()
                .forEach(exercise -> System.out.println("  - " + exercise.name() + 
                        " (" + exercise.reps() + " reps, " + exercise.sets() + " sets)"));
        
        System.out.println("\nPrinting coaches with experience:");
        coachRepository.getAll().stream()
                .forEach(coach -> System.out.println("  - " + coach.getFullName() + 
                        ": " + coach.getExperienceYears() + " years"));
        
        System.out.println("\n--- REDUCE Operation ---");

        int totalReps = exerciseRepository.getAll().stream()
                .map(Exercise::reps)
                .reduce(0, Integer::sum);
        System.out.println("Total reps across all exercises: " + totalReps);
        
        int totalExperience = coachRepository.getAll().stream()
                .map(Coach::getExperienceYears)
                .reduce(0, Integer::sum);
        System.out.println("Total experience years: " + totalExperience);
        
        Optional<Integer> maxReps = exerciseRepository.getAll().stream()
                .map(Exercise::reps)
                .reduce(Integer::max);
        maxReps.ifPresent(max -> System.out.println("Maximum reps: " + max));
        
        double avgExperience = coachRepository.getAll().stream()
                .mapToInt(Coach::getExperienceYears)
                .average()
                .orElse(0.0);
        System.out.println("Average experience years: " + avgExperience);
    }
    
    private static void compareStreamPerformance() {
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        
        System.out.println("\n--- Creating Large Dataset ---");
        try {
            for (int i = 1; i <= 10000; i++) {
                Exercise exercise = new Exercise("Exercise" + i, 
                        (i % 50) + 1, 
                        (i % 10) + 1);
                exerciseRepository.add(exercise);
            }
        } catch (InvalidDataException e) {
            logger.severe("Validation error in compareStreamPerformance: " + e.getMessage());
            System.err.println("Validation error: " + e.getMessage());
            return;
        }
        
        System.out.println("Created " + exerciseRepository.getAll().size() + " exercises");
        
        long startTime = System.nanoTime();
        List<Exercise> streamResults = exerciseRepository.getAll().stream()
                .filter(e -> e.reps() >= 20 && e.reps() <= 30)
                .filter(e -> e.sets() >= 3 && e.sets() <= 5)
                .toList();
        long streamTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        List<Exercise> parallelResults = exerciseRepository.getAll().parallelStream()
                .filter(e -> e.reps() >= 20 && e.reps() <= 30)
                .filter(e -> e.sets() >= 3 && e.sets() <= 5)
                .toList();
        long parallelTime = System.nanoTime() - startTime;
        
        System.out.println("\n--- Performance Results ---");
        System.out.println("Regular stream time: " + (streamTime / 1000000.0) + " ms");
        System.out.println("Parallel stream time: " + (parallelTime / 1000000.0) + " ms");
        System.out.println("Results count (stream): " + streamResults.size());
        System.out.println("Results count (parallel): " + parallelResults.size());
        
        if (streamTime > 0) {
            double speedup = (double) streamTime / parallelTime;
            System.out.println("Speedup: " + String.format("%.2f", speedup) + "x");
        }
        
        System.out.println("\n--- Parallel Stream: Sum of Reps ---");
        startTime = System.nanoTime();
        int sumRepsStream = exerciseRepository.getAll().stream()
                .mapToInt(Exercise::reps)
                .sum();
        long streamSumTime = System.nanoTime() - startTime;
        
        startTime = System.nanoTime();
        int sumRepsParallel = exerciseRepository.getAll().parallelStream()
                .mapToInt(Exercise::reps)
                .sum();
        long parallelSumTime = System.nanoTime() - startTime;
        
        System.out.println("Sum of reps (stream): " + sumRepsStream + " in " + 
                (streamSumTime / 1_000_000.0) + " ms");
        System.out.println("Sum of reps (parallel): " + sumRepsParallel + " in " + 
                (parallelSumTime / 1_000_000.0) + " ms");
    }

    private static void printCollection(String title, List<?> items) {
        System.out.println("\n" + title + " (" + items.size() + "):");
        for (Object item : items) {
            System.out.println("  - " + item);
        }
    }
    
    private static void demonstrateSerialization() {
        
        try {
            ConfigLoader configLoader = new ConfigLoader();
            String jsonPath = configLoader.getJsonFilePath();
            String yamlPath = configLoader.getYamlFilePath();
            int testDataCount = configLoader.getTestDataCount();
            
            System.out.println("\nConfiguration loaded:");
            System.out.println("  JSON file path: " + jsonPath);
            System.out.println("  YAML file path: " + yamlPath);
            System.out.println("  Test data count: " + testDataCount);
            
            System.out.println("\n--- Creating Repositories and Generating Test Data ---");
            TestDataGenerator generator = new TestDataGenerator(configLoader);
            
            UserRepository userRepository = new UserRepository();
            CoachRepository coachRepository = new CoachRepository();
            ClientRepository clientRepository = new ClientRepository();
            ExerciseRepository exerciseRepository = new ExerciseRepository();
            WorkoutRepository workoutRepository = new WorkoutRepository();
            PlanRepository planRepository = new PlanRepository();
            ProgressRepository progressRepository = new ProgressRepository();
            
            List<User> users = generator.generateUsers();
            users.forEach(u -> {
                try {
                    userRepository.add(u);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add user: " + e.getMessage());
                }
            });
            System.out.println("Generated " + users.size() + " users");
            
            List<Coach> coaches = generator.generateCoaches();
            coaches.forEach(c -> {
                try {
                    coachRepository.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add coach: " + e.getMessage());
                }
            });
            System.out.println("Generated " + coaches.size() + " coaches");
            
            List<Exercise> exercises = generator.generateExercises();
            exercises.forEach(e -> {
                try {
                    exerciseRepository.add(e);
                } catch (InvalidDataException ex) {
                    logger.warning("Failed to add exercise: " + ex.getMessage());
                }
            });
            System.out.println("Generated " + exercises.size() + " exercises");
            
            List<Client> clients = generator.generateClients(coaches);
            clients.forEach(c -> {
                try {
                    clientRepository.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add client: " + e.getMessage());
                }
            });
            System.out.println("Generated " + clients.size() + " clients");
            
            List<Workout> workouts = generator.generateWorkouts(exercises);
            workouts.forEach(w -> {
                try {
                    workoutRepository.add(w);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add workout: " + e.getMessage());
                }
            });
            System.out.println("Generated " + workouts.size() + " workouts");
            
            List<Plan> plans = generator.generatePlans(workouts, clients);
            plans.forEach(p -> {
                try {
                    planRepository.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add plan: " + e.getMessage());
                }
            });
            System.out.println("Generated " + plans.size() + " plans");
            
            List<Progress> progressList = generator.generateProgress(clients);
            progressList.forEach(p -> {
                try {
                    progressRepository.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add progress: " + e.getMessage());
                }
            });
            System.out.println("Generated " + progressList.size() + " progress entries");
            
            System.out.println("\n--- Serializing to JSON ---");
            JsonSerializationService jsonService = new JsonSerializationService();
            
            jsonService.serializeToFile(userRepository.getAll(), jsonPath.replace(".json", "_users.json"), User.class);
            jsonService.serializeToFile(coachRepository.getAll(), jsonPath.replace(".json", "_coaches.json"), Coach.class);
            jsonService.serializeToFile(exerciseRepository.getAll(), jsonPath.replace(".json", "_exercises.json"), Exercise.class);
            jsonService.serializeToFile(clientRepository.getAll(), jsonPath.replace(".json", "_clients.json"), Client.class);
            jsonService.serializeToFile(workoutRepository.getAll(), jsonPath.replace(".json", "_workouts.json"), Workout.class);
            jsonService.serializeToFile(planRepository.getAll(), jsonPath.replace(".json", "_plans.json"), Plan.class);
            jsonService.serializeToFile(progressRepository.getAll(), jsonPath.replace(".json", "_progress.json"), Progress.class);
            
            System.out.println("All repositories serialized to JSON files");
            
            System.out.println("\n--- Serializing to YAML ---");
            YamlSerializationService yamlService = new YamlSerializationService();
            
            yamlService.serializeToFile(userRepository.getAll(), yamlPath.replace(".yaml", "_users.yaml"), User.class);
            yamlService.serializeToFile(coachRepository.getAll(), yamlPath.replace(".yaml", "_coaches.yaml"), Coach.class);
            yamlService.serializeToFile(exerciseRepository.getAll(), yamlPath.replace(".yaml", "_exercises.yaml"), Exercise.class);
            yamlService.serializeToFile(clientRepository.getAll(), yamlPath.replace(".yaml", "_clients.yaml"), Client.class);
            yamlService.serializeToFile(workoutRepository.getAll(), yamlPath.replace(".yaml", "_workouts.yaml"), Workout.class);
            yamlService.serializeToFile(planRepository.getAll(), yamlPath.replace(".yaml", "_plans.yaml"), Plan.class);
            yamlService.serializeToFile(progressRepository.getAll(), yamlPath.replace(".yaml", "_progress.yaml"), Progress.class);
            
            System.out.println("All repositories serialized to YAML files");
            
            System.out.println("\n--- Deserializing from JSON ---");
            UserRepository userRepositoryFromJson = new UserRepository();
            CoachRepository coachRepositoryFromJson = new CoachRepository();
            ExerciseRepository exerciseRepositoryFromJson = new ExerciseRepository();
            ClientRepository clientRepositoryFromJson = new ClientRepository();
            WorkoutRepository workoutRepositoryFromJson = new WorkoutRepository();
            PlanRepository planRepositoryFromJson = new PlanRepository();
            ProgressRepository progressRepositoryFromJson = new ProgressRepository();
            
            List<User> usersFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_users.json"), User.class);
            usersFromJson.forEach(u -> {
                try {
                    userRepositoryFromJson.add(u);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add user from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + usersFromJson.size() + " users from JSON");
            
            List<Coach> coachesFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_coaches.json"), Coach.class);
            coachesFromJson.forEach(c -> {
                try {
                    coachRepositoryFromJson.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add coach from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + coachesFromJson.size() + " coaches from JSON");
            
            List<Exercise> exercisesFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_exercises.json"), Exercise.class);
            exercisesFromJson.forEach(e -> {
                try {
                    exerciseRepositoryFromJson.add(e);
                } catch (InvalidDataException ex) {
                    logger.warning("Failed to add exercise from JSON: " + ex.getMessage());
                }
            });
            System.out.println("Deserialized " + exercisesFromJson.size() + " exercises from JSON");
            
            List<Client> clientsFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_clients.json"), Client.class);
            clientsFromJson.forEach(c -> {
                try {
                    clientRepositoryFromJson.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add client from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + clientsFromJson.size() + " clients from JSON");
            
            List<Workout> workoutsFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_workouts.json"), Workout.class);
            workoutsFromJson.forEach(w -> {
                try {
                    workoutRepositoryFromJson.add(w);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add workout from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + workoutsFromJson.size() + " workouts from JSON");
            
            List<Plan> plansFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_plans.json"), Plan.class);
            plansFromJson.forEach(p -> {
                try {
                    planRepositoryFromJson.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add plan from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + plansFromJson.size() + " plans from JSON");
            
            List<Progress> progressFromJson = jsonService.deserializeFromFile(jsonPath.replace(".json", "_progress.json"), Progress.class);
            progressFromJson.forEach(p -> {
                try {
                    progressRepositoryFromJson.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add progress from JSON: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + progressFromJson.size() + " progress entries from JSON");
            
            System.out.println("\n--- Deserializing from YAML ---");
            UserRepository userRepositoryFromYaml = new UserRepository();
            CoachRepository coachRepositoryFromYaml = new CoachRepository();
            ExerciseRepository exerciseRepositoryFromYaml = new ExerciseRepository();
            ClientRepository clientRepositoryFromYaml = new ClientRepository();
            WorkoutRepository workoutRepositoryFromYaml = new WorkoutRepository();
            PlanRepository planRepositoryFromYaml = new PlanRepository();
            ProgressRepository progressRepositoryFromYaml = new ProgressRepository();
            
            List<User> usersFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_users.yaml"), User.class);
            usersFromYaml.forEach(u -> {
                try {
                    userRepositoryFromYaml.add(u);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add user from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + usersFromYaml.size() + " users from YAML");
            
            List<Coach> coachesFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_coaches.yaml"), Coach.class);
            coachesFromYaml.forEach(c -> {
                try {
                    coachRepositoryFromYaml.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add coach from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + coachesFromYaml.size() + " coaches from YAML");
            
            List<Exercise> exercisesFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_exercises.yaml"), Exercise.class);
            exercisesFromYaml.forEach(e -> {
                try {
                    exerciseRepositoryFromYaml.add(e);
                } catch (InvalidDataException ex) {
                    logger.warning("Failed to add exercise from YAML: " + ex.getMessage());
                }
            });
            System.out.println("Deserialized " + exercisesFromYaml.size() + " exercises from YAML");
            
            List<Client> clientsFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_clients.yaml"), Client.class);
            clientsFromYaml.forEach(c -> {
                try {
                    clientRepositoryFromYaml.add(c);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add client from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + clientsFromYaml.size() + " clients from YAML");
            
            List<Workout> workoutsFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_workouts.yaml"), Workout.class);
            workoutsFromYaml.forEach(w -> {
                try {
                    workoutRepositoryFromYaml.add(w);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add workout from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + workoutsFromYaml.size() + " workouts from YAML");
            
            List<Plan> plansFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_plans.yaml"), Plan.class);
            plansFromYaml.forEach(p -> {
                try {
                    planRepositoryFromYaml.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add plan from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + plansFromYaml.size() + " plans from YAML");
            
            List<Progress> progressFromYaml = yamlService.deserializeFromFile(yamlPath.replace(".yaml", "_progress.yaml"), Progress.class);
            progressFromYaml.forEach(p -> {
                try {
                    progressRepositoryFromYaml.add(p);
                } catch (InvalidDataException e) {
                    logger.warning("Failed to add progress from YAML: " + e.getMessage());
                }
            });
            System.out.println("Deserialized " + progressFromYaml.size() + " progress entries from YAML");
            
            System.out.println("\n--- Comparing Original and Deserialized Data ---");
            
            compareRepositories("Users", userRepository.getAll(), userRepositoryFromJson.getAll(), userRepositoryFromYaml.getAll());
            compareRepositories("Coaches", coachRepository.getAll(), coachRepositoryFromJson.getAll(), coachRepositoryFromYaml.getAll());
            compareRepositories("Exercises", exerciseRepository.getAll(), exerciseRepositoryFromJson.getAll(), exerciseRepositoryFromYaml.getAll());
            compareRepositories("Clients", clientRepository.getAll(), clientRepositoryFromJson.getAll(), clientRepositoryFromYaml.getAll());
            compareRepositories("Workouts", workoutRepository.getAll(), workoutRepositoryFromJson.getAll(), workoutRepositoryFromYaml.getAll());
            compareRepositories("Plans", planRepository.getAll(), planRepositoryFromJson.getAll(), planRepositoryFromYaml.getAll());
            compareRepositories("Progress", progressRepository.getAll(), progressRepositoryFromJson.getAll(), progressRepositoryFromYaml.getAll());
            
            System.out.println("\n--- Demonstrating Exception Handling ---");
            demonstrateExceptionHandling(jsonService, yamlService);
            
            
        } catch (DataSerializationException e) {
            logger.severe("Serialization error: " + e.getMessage());
            System.err.println("Serialization error: " + e.getMessage());
            if (e.getCause() != null) {
                e.getCause().printStackTrace();
            }
        } catch (Exception e) {
            logger.severe("Unexpected error during serialization demonstration: " + e.getMessage());
            System.err.println("Unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void demonstrateParallelLoadingAndProcessing() {
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();

        RepositoryDataLoader loader = new RepositoryDataLoader();

        System.out.println("--- Loading repositories from JSON using parallelStream ---");
        long start = System.nanoTime();
        loader.loadAllFromJsonWithParallelStream(
                userRepository,
                coachRepository,
                clientRepository,
                exerciseRepository,
                workoutRepository,
                planRepository,
                progressRepository
        );
        long durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("parallelStream loading completed in " + durationMs + " ms");
        System.out.println("Users: " + userRepository.getAll().size());
        System.out.println("Coaches: " + coachRepository.getAll().size());
        System.out.println("Clients: " + clientRepository.getAll().size());
        System.out.println("Exercises: " + exerciseRepository.getAll().size());
        System.out.println("Workouts: " + workoutRepository.getAll().size());
        System.out.println("Plans: " + planRepository.getAll().size());
        System.out.println("Progress entries: " + progressRepository.getAll().size());

        System.out.println("\n--- Loading repositories from JSON using CompletableFuture ---");
        UserRepository cfUserRepository = new UserRepository();
        CoachRepository cfCoachRepository = new CoachRepository();
        ClientRepository cfClientRepository = new ClientRepository();
        ExerciseRepository cfExerciseRepository = new ExerciseRepository();
        WorkoutRepository cfWorkoutRepository = new WorkoutRepository();
        PlanRepository cfPlanRepository = new PlanRepository();
        ProgressRepository cfProgressRepository = new ProgressRepository();

        start = System.nanoTime();
        loader.loadAllFromJsonWithCompletableFuture(
                cfUserRepository,
                cfCoachRepository,
                cfClientRepository,
                cfExerciseRepository,
                cfWorkoutRepository,
                cfPlanRepository,
                cfProgressRepository
        );
        durationMs = (System.nanoTime() - start) / 1_000_000;
        System.out.println("CompletableFuture loading completed in " + durationMs + " ms");
        System.out.println("Users: " + cfUserRepository.getAll().size());
        System.out.println("Coaches: " + cfCoachRepository.getAll().size());
        System.out.println("Clients: " + cfClientRepository.getAll().size());
        System.out.println("Exercises: " + cfExerciseRepository.getAll().size());
        System.out.println("Workouts: " + cfWorkoutRepository.getAll().size());
        System.out.println("Plans: " + cfPlanRepository.getAll().size());
        System.out.println("Progress entries: " + cfProgressRepository.getAll().size());
    }

    private static void demonstrateAsyncProcessingComparison() {

        ExerciseRepository exerciseRepository = new ExerciseRepository();
        DataProcessingService processingService = new DataProcessingService(
                Runtime.getRuntime().availableProcessors()
        );

        processingService.populateExercises(exerciseRepository, 10000);
        var source = exerciseRepository.getAll();

        long start;
        long durationParallelStream;
        long durationExecutor;
        long durationCompletableFuture;

        start = System.nanoTime();
        var parallelResult = processingService.filterWithParallelStream(source);
        durationParallelStream = System.nanoTime() - start;

        try {
            start = System.nanoTime();
            var executorResult = processingService.filterWithExecutorService(source);
            durationExecutor = System.nanoTime() - start;

            start = System.nanoTime();
            var cfResult = processingService.filterWithCompletableFuture(source).join();
            durationCompletableFuture = System.nanoTime() - start;

            System.out.println("parallelStream result size: " + parallelResult.size());
            System.out.println("ExecutorService result size: " + executorResult.size());
            System.out.println("CompletableFuture result size: " + cfResult.size());

            System.out.println("\n--- Time comparison (ms) ---");
            System.out.println("parallelStream: " + durationParallelStream / 1_000_000.0);
            System.out.println("ExecutorService: " + durationExecutor / 1_000_000.0);
            System.out.println("CompletableFuture: " + durationCompletableFuture / 1_000_000.0);

        } catch (InterruptedException e) {
            logger.severe("ExecutorService processing interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        } finally {
            processingService.shutdown();
        }

    }
    
    private static <T> void compareRepositories(String name, List<T> original, List<T> fromJson, List<T> fromYaml) {
        System.out.println("\n" + name + ":");
        System.out.println("  Original count: " + original.size());
        System.out.println("  From JSON count: " + fromJson.size());
        System.out.println("  From YAML count: " + fromYaml.size());
        
        boolean jsonMatch = original.size() == fromJson.size() && original.equals(fromJson);
        boolean yamlMatch = original.size() == fromYaml.size() && original.equals(fromYaml);
        
        System.out.println("  JSON data matches: " + jsonMatch);
        System.out.println("  YAML data matches: " + yamlMatch);
        
        if (!jsonMatch && original.size() == fromJson.size()) {
            System.out.println("  Warning: JSON data count matches but content differs");
        }
        if (!yamlMatch && original.size() == fromYaml.size()) {
            System.out.println("  Warning: YAML data count matches but content differs");
        }
    }
    
    private static void demonstrateExceptionHandling(JsonSerializationService jsonService, YamlSerializationService yamlService) {
        try {
            System.out.println("Testing deserialization from non-existent file...");
            jsonService.deserializeFromFile("nonexistent.json", User.class);
            System.out.println("ERROR: Should have thrown exception");
        } catch (DataSerializationException e) {
            System.out.println("  ✓ Correctly caught DataSerializationException: " + e.getMessage());
        }
        
        try {
            System.out.println("Testing serialization with null file path...");
            jsonService.serializeToFile(new ArrayList<>(), null, User.class);
            System.out.println("ERROR: Should have thrown exception");
        } catch (DataSerializationException e) {
            System.out.println("  ✓ Correctly caught DataSerializationException: " + e.getMessage());
        }
        
        try {
            System.out.println("Testing serialization with null collection...");
            jsonService.serializeToFile(null, "test.json", User.class);
            System.out.println("ERROR: Should have thrown exception");
        } catch (DataSerializationException e) {
            System.out.println("  ✓ Correctly caught DataSerializationException: " + e.getMessage());
        }
        
        try {
            System.out.println("Testing YAML deserialization from non-existent file...");
            yamlService.deserializeFromFile("nonexistent.yaml", User.class);
            System.out.println("ERROR: Should have thrown exception");
        } catch (DataSerializationException e) {
            System.out.println("  ✓ Correctly caught DataSerializationException: " + e.getMessage());
        }
    }
}