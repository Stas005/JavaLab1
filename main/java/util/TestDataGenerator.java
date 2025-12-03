package util;

import model.*;
import service.ConfigLoader;
import exception.InvalidDataException;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.Logger;

public class TestDataGenerator {
    private static final Logger logger = Logger.getLogger(TestDataGenerator.class.getName());
    private final int testDataCount;
    
    private static final String[] FIRST_NAMES = {
        "John", "Jane", "Bob", "Alice", "Charlie", "David", "Emma", "Frank",
        "Grace", "Henry", "Ivy", "Jack", "Kate", "Liam", "Mia", "Noah",
        "Olivia", "Paul", "Quinn", "Rachel", "Sam", "Tina", "Victor", "Wendy"
    };
    
    private static final String[] LAST_NAMES = {
        "Smith", "Johnson", "Williams", "Brown", "Jones", "Garcia", "Miller",
        "Davis", "Rodriguez", "Martinez", "Hernandez", "Lopez", "Wilson",
        "Anderson", "Thomas", "Taylor", "Moore", "Jackson", "Martin", "Lee"
    };
    
    private static final String[] EXERCISE_NAMES = {
        "Push-ups", "Sit-ups", "Squats", "Pull-ups", "Lunges", "Burpees",
        "Plank", "Jumping Jacks", "Mountain Climbers", "Deadlifts", "Bench Press",
        "Shoulder Press", "Bicep Curls", "Tricep Dips", "Leg Press"
    };
    
    private static final String[] WORKOUT_TITLES = {
        "Cardio Blast", "Strength Builder", "Full Body Workout", "Cardio Session",
        "Upper Body Focus", "Lower Body Focus", "Core Strength", "HIIT Training",
        "Endurance Builder", "Flexibility Flow"
    };
    
    public TestDataGenerator(ConfigLoader configLoader) {
        this.testDataCount = configLoader.getTestDataCount();
    }
    
    public List<User> generateUsers() {
        List<User> users = new ArrayList<>();
        for (int i = 0; i < testDataCount; i++) {
            try {
                String firstName = FIRST_NAMES[i % FIRST_NAMES.length];
                String lastName = LAST_NAMES[i % LAST_NAMES.length];
                String email = UserUtils.generateEmailFromNames(firstName, lastName);
                User user = new User(firstName, lastName, email);
                users.add(user);
            } catch (InvalidDataException e) {
                logger.warning("Failed to generate user " + i + ": " + e.getMessage());
            }
        }
        return users;
    }
    
    public List<Coach> generateCoaches() {
        List<Coach> coaches = new ArrayList<>();
        for (int i = 0; i < testDataCount; i++) {
            try {
                String firstName = FIRST_NAMES[i % FIRST_NAMES.length];
                String lastName = LAST_NAMES[(i + 1) % LAST_NAMES.length];
                String email = UserUtils.generateEmailFromNames(firstName, lastName);
                int experienceYears = 3 + (i % 15); // 3-17 years
                Coach coach = new Coach(firstName, lastName, email, experienceYears);
                coaches.add(coach);
            } catch (InvalidDataException e) {
                logger.warning("Failed to generate coach " + i + ": " + e.getMessage());
            }
        }
        return coaches;
    }
    
    public List<Exercise> generateExercises() {
        List<Exercise> exercises = new ArrayList<>();
        for (int i = 0; i < testDataCount; i++) {
            try {
                String name = EXERCISE_NAMES[i % EXERCISE_NAMES.length];
                int reps = 5 + (i % 20); // 5-24 reps
                int sets = 2 + (i % 4); // 2-5 sets
                Exercise exercise = new Exercise(name, reps, sets);
                exercises.add(exercise);
            } catch (RuntimeException e) {
                if (e.getCause() instanceof InvalidDataException) {
                    logger.warning("Failed to generate exercise " + i + ": " + e.getCause().getMessage());
                } else {
                    logger.warning("Failed to generate exercise " + i + ": " + e.getMessage());
                }
            }
        }
        return exercises;
    }
    
    public List<Client> generateClients(List<Coach> coaches) {
        List<Client> clients = new ArrayList<>();
        Level[] levels = Level.values();
        
        for (int i = 0; i < testDataCount; i++) {
            try {
                String firstName = FIRST_NAMES[(i + 2) % FIRST_NAMES.length];
                String lastName = LAST_NAMES[(i + 2) % LAST_NAMES.length];
                String email = UserUtils.generateEmailFromNames(firstName, lastName);
                Level level = levels[i % levels.length];
                Coach coach = coaches != null && !coaches.isEmpty() 
                    ? coaches.get(i % coaches.size()) 
                    : null;
                Client client = new Client(firstName, lastName, email, level, coach);
                clients.add(client);
            } catch (InvalidDataException e) {
                logger.warning("Failed to generate client " + i + ": " + e.getMessage());
            }
        }
        return clients;
    }
    
    public List<Workout> generateWorkouts(List<Exercise> exercises) {
        List<Workout> workouts = new ArrayList<>();
        Intensity[] intensities = Intensity.values();
        
        for (int i = 0; i < testDataCount; i++) {
            try {
                String title = WORKOUT_TITLES[i % WORKOUT_TITLES.length];
                int durationMinutes = 20 + (i % 40); // 20-59 minutes
                Intensity intensity = intensities[i % intensities.length];
                
                List<Exercise> workoutExercises = new ArrayList<>();
                if (exercises != null && !exercises.isEmpty()) {
                    int numExercises = 2 + (i % 3); // 2-4 exercises per workout
                    for (int j = 0; j < numExercises && j < exercises.size(); j++) {
                        workoutExercises.add(exercises.get((i + j) % exercises.size()));
                    }
                }
                
                Workout workout = new Workout(title, durationMinutes, intensity, workoutExercises);
                workouts.add(workout);
            } catch (RuntimeException e) {
                if (e.getCause() instanceof InvalidDataException) {
                    logger.warning("Failed to generate workout " + i + ": " + e.getCause().getMessage());
                } else {
                    logger.warning("Failed to generate workout " + i + ": " + e.getMessage());
                }
            }
        }
        return workouts;
    }
    
    public List<Plan> generatePlans(List<Workout> workouts, List<Client> clients) {
        List<Plan> plans = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        
        for (int i = 0; i < testDataCount; i++) {
            try {
                Client client = clients != null && !clients.isEmpty() 
                    ? clients.get(i % clients.size()) 
                    : null;
                
                List<Workout> planWorkouts = new ArrayList<>();
                if (workouts != null && !workouts.isEmpty()) {
                    int numWorkouts = 1 + (i % 3); // 1-3 workouts per plan
                    for (int j = 0; j < numWorkouts && j < workouts.size(); j++) {
                        planWorkouts.add(workouts.get((i + j) % workouts.size()));
                    }
                }
                
                Date startDate = new Date(currentTime + (1 + i % 30) * 24L * 60 * 60 * 1000);
                
                Plan plan = new Plan(planWorkouts, startDate, client);
                plans.add(plan);
            } catch (InvalidDataException e) {
                logger.warning("Failed to generate plan " + i + ": " + e.getMessage());
            }
        }
        return plans;
    }
    
    public List<Progress> generateProgress(List<Client> clients) {
        List<Progress> progressList = new ArrayList<>();
        long currentTime = System.currentTimeMillis();
        
        for (int i = 0; i < testDataCount; i++) {
            try {
                Client client = clients != null && !clients.isEmpty() 
                    ? clients.get(i % clients.size()) 
                    : null;
                
                Date date = new Date(currentTime - (1 + i % 90) * 24L * 60 * 60 * 1000);
                double weight = 60.0 + (i % 20); 
                double bmi = 20.0 + (i % 10) * 0.5; 
                
                Progress progress = new Progress(date, weight, bmi, client);
                progressList.add(progress);
            } catch (InvalidDataException e) {
                logger.warning("Failed to generate progress " + i + ": " + e.getMessage());
            }
        }
        return progressList;
    }
}

