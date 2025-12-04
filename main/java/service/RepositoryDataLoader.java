package service;

import exception.DataSerializationException;
import exception.InvalidDataException;
import model.Client;
import model.Coach;
import model.Exercise;
import model.Plan;
import model.Progress;
import model.User;
import model.Workout;
import repositories.ClientRepository;
import repositories.CoachRepository;
import repositories.ExerciseRepository;
import repositories.GenericRepository;
import repositories.PlanRepository;
import repositories.ProgressRepository;
import repositories.UserRepository;
import repositories.WorkoutRepository;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

public class RepositoryDataLoader {

    private static final Logger logger = Logger.getLogger(RepositoryDataLoader.class.getName());

    private final JsonSerializationService jsonService;
    private final YamlSerializationService yamlService;

    public RepositoryDataLoader() {
        this.jsonService = new JsonSerializationService();
        this.yamlService = new YamlSerializationService();
    }

    public void loadAllFromJsonWithParallelStream(
            UserRepository userRepository,
            CoachRepository coachRepository,
            ClientRepository clientRepository,
            ExerciseRepository exerciseRepository,
            WorkoutRepository workoutRepository,
            PlanRepository planRepository,
            ProgressRepository progressRepository
    ) {
        logger.info("Starting parallelStream JSON loading for all repositories");

        List<Runnable> tasks = Arrays.asList(
                () -> loadUsersFromJson(userRepository),
                () -> loadCoachesFromJson(coachRepository),
                () -> loadExercisesFromJson(exerciseRepository),
                () -> loadClientsFromJson(clientRepository),
                () -> loadWorkoutsFromJson(workoutRepository),
                () -> loadPlansFromJson(planRepository),
                () -> loadProgressFromJson(progressRepository)
        );

        tasks.parallelStream().forEach(Runnable::run);

        logger.info("Completed parallelStream JSON loading for all repositories");
    }

    public void loadAllFromJsonWithCompletableFuture(
            UserRepository userRepository,
            CoachRepository coachRepository,
            ClientRepository clientRepository,
            ExerciseRepository exerciseRepository,
            WorkoutRepository workoutRepository,
            PlanRepository planRepository,
            ProgressRepository progressRepository
    ) {
        logger.info("Starting CompletableFuture JSON loading for all repositories");

        CompletableFuture<Void> usersFuture =
                CompletableFuture.runAsync(() -> loadUsersFromJson(userRepository));
        CompletableFuture<Void> coachesFuture =
                CompletableFuture.runAsync(() -> loadCoachesFromJson(coachRepository));
        CompletableFuture<Void> exercisesFuture =
                CompletableFuture.runAsync(() -> loadExercisesFromJson(exerciseRepository));
        CompletableFuture<Void> clientsFuture =
                CompletableFuture.runAsync(() -> loadClientsFromJson(clientRepository));
        CompletableFuture<Void> workoutsFuture =
                CompletableFuture.runAsync(() -> loadWorkoutsFromJson(workoutRepository));
        CompletableFuture<Void> plansFuture =
                CompletableFuture.runAsync(() -> loadPlansFromJson(planRepository));
        CompletableFuture<Void> progressFuture =
                CompletableFuture.runAsync(() -> loadProgressFromJson(progressRepository));

        CompletableFuture<Void> all =
                CompletableFuture.allOf(usersFuture, coachesFuture, exercisesFuture,
                        clientsFuture, workoutsFuture, plansFuture, progressFuture);

        try {
            all.join();
            logger.info("Completed CompletableFuture JSON loading for all repositories");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during CompletableFuture JSON loading", e);
        }
    }

    public void loadAllFromYamlWithParallelStream(
            UserRepository userRepository,
            CoachRepository coachRepository,
            ClientRepository clientRepository,
            ExerciseRepository exerciseRepository,
            WorkoutRepository workoutRepository,
            PlanRepository planRepository,
            ProgressRepository progressRepository
    ) {
        logger.info("Starting parallelStream YAML loading for all repositories");

        List<Runnable> tasks = Arrays.asList(
                () -> loadUsersFromYaml(userRepository),
                () -> loadCoachesFromYaml(coachRepository),
                () -> loadExercisesFromYaml(exerciseRepository),
                () -> loadClientsFromYaml(clientRepository),
                () -> loadWorkoutsFromYaml(workoutRepository),
                () -> loadPlansFromYaml(planRepository),
                () -> loadProgressFromYaml(progressRepository)
        );

        tasks.parallelStream().forEach(Runnable::run);

        logger.info("Completed parallelStream YAML loading for all repositories");
    }

    public void loadAllFromYamlWithCompletableFuture(
            UserRepository userRepository,
            CoachRepository coachRepository,
            ClientRepository clientRepository,
            ExerciseRepository exerciseRepository,
            WorkoutRepository workoutRepository,
            PlanRepository planRepository,
            ProgressRepository progressRepository
    ) {
        logger.info("Starting CompletableFuture YAML loading for all repositories");

        CompletableFuture<Void> usersFuture =
                CompletableFuture.runAsync(() -> loadUsersFromYaml(userRepository));
        CompletableFuture<Void> coachesFuture =
                CompletableFuture.runAsync(() -> loadCoachesFromYaml(coachRepository));
        CompletableFuture<Void> exercisesFuture =
                CompletableFuture.runAsync(() -> loadExercisesFromYaml(exerciseRepository));
        CompletableFuture<Void> clientsFuture =
                CompletableFuture.runAsync(() -> loadClientsFromYaml(clientRepository));
        CompletableFuture<Void> workoutsFuture =
                CompletableFuture.runAsync(() -> loadWorkoutsFromYaml(workoutRepository));
        CompletableFuture<Void> plansFuture =
                CompletableFuture.runAsync(() -> loadPlansFromYaml(planRepository));
        CompletableFuture<Void> progressFuture =
                CompletableFuture.runAsync(() -> loadProgressFromYaml(progressRepository));

        CompletableFuture<Void> all =
                CompletableFuture.allOf(usersFuture, coachesFuture, exercisesFuture,
                        clientsFuture, workoutsFuture, plansFuture, progressFuture);

        try {
            all.join();
            logger.info("Completed CompletableFuture YAML loading for all repositories");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Error during CompletableFuture YAML loading", e);
        }
    }

    private void loadUsersFromJson(UserRepository userRepository) {
        String filePath = "data/repositories_users.json";
        loadFrom("User", filePath, userRepository, path -> jsonService.deserializeFromFile(path, User.class), "JSON");
    }

    private void loadCoachesFromJson(CoachRepository coachRepository) {
        String filePath = "data/repositories_coaches.json";
        loadFrom("Coach", filePath, coachRepository, path -> jsonService.deserializeFromFile(path, Coach.class), "JSON");
    }

    private void loadClientsFromJson(ClientRepository clientRepository) {
        String filePath = "data/repositories_clients.json";
        loadFrom("Client", filePath, clientRepository, path -> jsonService.deserializeFromFile(path, Client.class), "JSON");
    }

    private void loadExercisesFromJson(ExerciseRepository exerciseRepository) {
        String filePath = "data/repositories_exercises.json";
        loadFrom("Exercise", filePath, exerciseRepository, path -> jsonService.deserializeFromFile(path, Exercise.class), "JSON");
    }

    private void loadWorkoutsFromJson(WorkoutRepository workoutRepository) {
        String filePath = "data/repositories_workouts.json";
        loadFrom("Workout", filePath, workoutRepository, path -> jsonService.deserializeFromFile(path, Workout.class), "JSON");
    }

    private void loadPlansFromJson(PlanRepository planRepository) {
        String filePath = "data/repositories_plans.json";
        loadFrom("Plan", filePath, planRepository, path -> jsonService.deserializeFromFile(path, Plan.class), "JSON");
    }

    private void loadProgressFromJson(ProgressRepository progressRepository) {
        String filePath = "data/repositories_progress.json";
        loadFrom("Progress", filePath, progressRepository, path -> jsonService.deserializeFromFile(path, Progress.class), "JSON");
    }

    private void loadUsersFromYaml(UserRepository userRepository) {
        String filePath = "data/repositories_users.yaml";
        loadFrom("User", filePath, userRepository, path -> yamlService.deserializeFromFile(path, User.class), "YAML");
    }

    private void loadCoachesFromYaml(CoachRepository coachRepository) {
        String filePath = "data/repositories_coaches.yaml";
        loadFrom("Coach", filePath, coachRepository, path -> yamlService.deserializeFromFile(path, Coach.class), "YAML");
    }

    private void loadClientsFromYaml(ClientRepository clientRepository) {
        String filePath = "data/repositories_clients.yaml";
        loadFrom("Client", filePath, clientRepository, path -> yamlService.deserializeFromFile(path, Client.class), "YAML");
    }

    private void loadExercisesFromYaml(ExerciseRepository exerciseRepository) {
        String filePath = "data/repositories_exercises.yaml";
        loadFrom("Exercise", filePath, exerciseRepository, path -> yamlService.deserializeFromFile(path, Exercise.class), "YAML");
    }

    private void loadWorkoutsFromYaml(WorkoutRepository workoutRepository) {
        String filePath = "data/repositories_workouts.yaml";
        loadFrom("Workout", filePath, workoutRepository, path -> yamlService.deserializeFromFile(path, Workout.class), "YAML");
    }

    private void loadPlansFromYaml(PlanRepository planRepository) {
        String filePath = "data/repositories_plans.yaml";
        loadFrom("Plan", filePath, planRepository, path -> yamlService.deserializeFromFile(path, Plan.class), "YAML");
    }

    private void loadProgressFromYaml(ProgressRepository progressRepository) {
        String filePath = "data/repositories_progress.yaml";
        loadFrom("Progress", filePath, progressRepository, path -> yamlService.deserializeFromFile(path, Progress.class), "YAML");
    }

    private <T> void loadFrom(
            String name,
            String filePath,
            GenericRepository<T> repository,
            Function<String, List<T>> deserializer,
            String formatName
    ) {
        String threadName = Thread.currentThread().getName();
        logger.info(() -> String.format("Thread %s: starting %s load for %s from %s",
                threadName, formatName, name, filePath));
        try {
            List<T> items = deserializer.apply(filePath);
            final int total = items.size();
            int[] successCount = {0};
            items.forEach(item -> {
                try {
                    repository.add(item);
                    successCount[0]++;
                } catch (InvalidDataException e) {
                    logger.log(Level.WARNING,
                            "Thread " + threadName + ": failed to add " + name + " item: " + e.getMessage(), e);
                }
            });
            logger.info(() -> String.format(
                    "Thread %s: finished %s load for %s. Read: %d, successfully added: %d items",
                    threadName, formatName, name, total, successCount[0]));
        } catch (DataSerializationException e) {
            logger.log(Level.SEVERE,
                    "Thread " + threadName + ": failed to deserialize " + name + " from " + filePath + ": " + e.getMessage(), e);
        }
    }
}


