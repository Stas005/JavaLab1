import model.*;
import repositories.*;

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
            demonstrateGenericRepository();
            demonstrateSearchMethods();
            demonstrateTerminalOperations();
            compareStreamPerformance();
            
            logger.info("Application completed successfully");
            
        } catch (Exception e) {
            logger.severe("Error: " + e.getMessage());
            e.printStackTrace();
        }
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
        
        User user1 = new User("John", "Doe", "john.doe@university.edu");
        User user2 = new User("Jane", "Smith", "jane.smith@university.edu");
        User user3 = new User("Bob", "Johnson", "bob.johnson@university.edu");
        
        Coach coach1 = new Coach("Alice", "Williams", "alice.williams@university.edu", 5);
        Coach coach2 = new Coach("Charlie", "Brown", "charlie.brown@university.edu", 10);
        
        Exercise exercise1 = Exercise.createExercise("Push-ups", 10, 3);
        Exercise exercise2 = Exercise.createExercise("Sit-ups", 15, 3);
        Exercise exercise3 = Exercise.createExercise("Squats", 12, 4);

        Client client1 = new Client("Laura", "Lopez", "laura.lopez@university.edu", Level.BEGINNER, coach1);
        Client client2 = new Client("Kevin", "Kim", "kevin.kim@university.edu", Level.ADVANCED, coach2);

        Workout workout1 = Workout.createWorkout("Cardio Blast", 30, Intensity.HIGH, Arrays.asList(exercise1, exercise2));
        Workout workout2 = Workout.createWorkout("Strength Builder", 45, Intensity.MEDIUM, Arrays.asList(exercise2, exercise3));
        Objects.requireNonNull(workout1, "Workout1 should not be null");
        Objects.requireNonNull(workout2, "Workout2 should not be null");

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
        
        User duplicateUser = new User("John", "Doe", "john.doe@university.edu");
        System.out.println("\nTry to add duplicate user with email: john.doe@university.edu");
        System.out.println("User to add: " + duplicateUser.getFullName() + " (" + duplicateUser.getEmail() + ")");
        userRepository.add(duplicateUser);
        System.out.println(userRepository.getAll().size());
        System.out.println("Original user still in repository: " + userRepository.findByIdentity("john.doe@university.edu").getFullName());
        
        Exercise duplicateExercise = Exercise.createExercise("Push-ups", 20, 5);
        System.out.println("\nTry to add duplicate exercise with name: Push-ups");
        exerciseRepository.add(duplicateExercise);
        System.out.println(exerciseRepository.getAll().size());
        Exercise existingExercise = exerciseRepository.findByIdentity("Push-ups");
        System.out.println("Original exercise still in repository: " + existingExercise.name() + " (" + existingExercise.reps() + " reps, " + existingExercise.sets() + " sets)");
        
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
        
        Exercise exercise4 = Exercise.createExercise("Pull-ups", 8, 3);
        Exercise exercise5 = Exercise.createExercise("Push-ups Advanced", 20, 4);
        Exercise exercise6 = Exercise.createExercise("Lunges", 12, 3);
        exerciseRepository.add(exercise4);
        exerciseRepository.add(exercise5);
        exerciseRepository.add(exercise6);
        
        Client client3 = new Client("Sarah", "Johnson", "sarah.johnson@university.edu", Level.INTERMEDIATE, coach3);
        Client client4 = new Client("Mike", "Doe", "mike.doe@university.edu", Level.BEGINNER, coach1);
        clientRepository.add(client3);
        clientRepository.add(client4);
        
        Workout workout3 = Workout.createWorkout("Full Body Workout", 60, Intensity.HIGH, Arrays.asList(exercise4, exercise5));
        Workout workout4 = Workout.createWorkout("Cardio Session", 25, Intensity.LOW, Arrays.asList(exercise6));
        workoutRepository.add(workout3);
        workoutRepository.add(workout4);
        
        Plan plan3 = new Plan(new ArrayList<>(Arrays.asList(workout3, workout4)), 
                new Date(System.currentTimeMillis() + 259_200_000L), client3);
        planRepository.add(plan3);
        
        Progress progress3 = new Progress(new Date(System.currentTimeMillis() - 43_200_000L), 75.0, 24.0, client3);
        progressRepository.add(progress3);
        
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
        List<Plan> client3Plans = planRepository.findByClient(client3);
        System.out.println("Plans for " + client3.getFullName() + ": " + client3Plans.size());
        
        System.out.println("\n--- Search Progress by Weight Range ---");
        List<Progress> progressInRange = progressRepository.findByWeightRange(70.0, 75.0);
        System.out.println("Progress entries with weight 70-75 kg: " + progressInRange.size());
        progressInRange.forEach(p -> System.out.println("  - " + p.getWeight() + " kg, BMI: " + p.getBmi()));
    }
    
    private static void demonstrateTerminalOperations() {
        UserRepository userRepository = new UserRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        CoachRepository coachRepository = new CoachRepository();
        
        userRepository.add(new User("Test1", "User1", "test1@test.com"));
        userRepository.add(new User("Test2", "User2", "test2@test.com"));
        userRepository.add(new User("Test3", "User3", "test3@test.com"));
        
        exerciseRepository.add(Exercise.createExercise("Exercise1", 10, 3));
        exerciseRepository.add(Exercise.createExercise("Exercise2", 15, 4));
        exerciseRepository.add(Exercise.createExercise("Exercise3", 20, 5));
        
        coachRepository.add(new Coach("Coach1", "Last1", "coach1@test.com", 5));
        coachRepository.add(new Coach("Coach2", "Last2", "coach2@test.com", 10));
        coachRepository.add(new Coach("Coach3", "Last3", "coach3@test.com", 15));
        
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
        for (int i = 1; i <= 10000; i++) {
            Exercise exercise = Exercise.createExercise("Exercise" + i, 
                    (i % 50) + 1, 
                    (i % 10) + 1);
            if (exercise != null) {
                exerciseRepository.add(exercise);
            }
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
}