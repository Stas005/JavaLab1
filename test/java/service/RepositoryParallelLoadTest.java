package service;

import org.junit.jupiter.api.Test;
import repositories.ClientRepository;
import repositories.CoachRepository;
import repositories.ExerciseRepository;
import repositories.PlanRepository;
import repositories.ProgressRepository;
import repositories.UserRepository;
import repositories.WorkoutRepository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class RepositoryParallelLoadTest {

    @Test
    void loadAllFromJsonWithParallelStream_fillsRepositories() {
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();

        RepositoryDataLoader loader = new RepositoryDataLoader();
        loader.loadAllFromJsonWithParallelStream(
                userRepository,
                coachRepository,
                clientRepository,
                exerciseRepository,
                workoutRepository,
                planRepository,
                progressRepository
        );

        assertFalse(userRepository.getAll().isEmpty(), "Users should be loaded");
        assertFalse(coachRepository.getAll().isEmpty(), "Coaches should be loaded");
        assertFalse(clientRepository.getAll().isEmpty(), "Clients should be loaded");
        assertFalse(exerciseRepository.getAll().isEmpty(), "Exercises should be loaded");
        assertFalse(workoutRepository.getAll().isEmpty(), "Workouts should be loaded");
        assertFalse(planRepository.getAll().isEmpty(), "Plans should be loaded");
        assertFalse(progressRepository.getAll().isEmpty(), "Progress entries should be loaded");
    }

    @Test
    void loadAllFromJsonWithCompletableFuture_fillsRepositories_andMatchesCounts() {
        UserRepository streamUserRepo = new UserRepository();
        CoachRepository streamCoachRepo = new CoachRepository();
        ClientRepository streamClientRepo = new ClientRepository();
        ExerciseRepository streamExerciseRepo = new ExerciseRepository();
        WorkoutRepository streamWorkoutRepo = new WorkoutRepository();
        PlanRepository streamPlanRepo = new PlanRepository();
        ProgressRepository streamProgressRepo = new ProgressRepository();

        UserRepository cfUserRepo = new UserRepository();
        CoachRepository cfCoachRepo = new CoachRepository();
        ClientRepository cfClientRepo = new ClientRepository();
        ExerciseRepository cfExerciseRepo = new ExerciseRepository();
        WorkoutRepository cfWorkoutRepo = new WorkoutRepository();
        PlanRepository cfPlanRepo = new PlanRepository();
        ProgressRepository cfProgressRepo = new ProgressRepository();

        RepositoryDataLoader loader = new RepositoryDataLoader();

        loader.loadAllFromJsonWithParallelStream(
                streamUserRepo,
                streamCoachRepo,
                streamClientRepo,
                streamExerciseRepo,
                streamWorkoutRepo,
                streamPlanRepo,
                streamProgressRepo
        );

        loader.loadAllFromJsonWithCompletableFuture(
                cfUserRepo,
                cfCoachRepo,
                cfClientRepo,
                cfExerciseRepo,
                cfWorkoutRepo,
                cfPlanRepo,
                cfProgressRepo
        );

        assertEquals(streamUserRepo.getAll().size(), cfUserRepo.getAll().size(), "User counts should match");
        assertEquals(streamCoachRepo.getAll().size(), cfCoachRepo.getAll().size(), "Coach counts should match");
        assertEquals(streamClientRepo.getAll().size(), cfClientRepo.getAll().size(), "Client counts should match");
        assertEquals(streamExerciseRepo.getAll().size(), cfExerciseRepo.getAll().size(), "Exercise counts should match");
        assertEquals(streamWorkoutRepo.getAll().size(), cfWorkoutRepo.getAll().size(), "Workout counts should match");
        assertEquals(streamPlanRepo.getAll().size(), cfPlanRepo.getAll().size(), "Plan counts should match");
        assertEquals(streamProgressRepo.getAll().size(), cfProgressRepo.getAll().size(), "Progress counts should match");
    }

    @Test
    void loadAllFromYamlWithParallelStream_fillsRepositories() {
        UserRepository userRepository = new UserRepository();
        CoachRepository coachRepository = new CoachRepository();
        ClientRepository clientRepository = new ClientRepository();
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        WorkoutRepository workoutRepository = new WorkoutRepository();
        PlanRepository planRepository = new PlanRepository();
        ProgressRepository progressRepository = new ProgressRepository();

        RepositoryDataLoader loader = new RepositoryDataLoader();
        loader.loadAllFromYamlWithParallelStream(
                userRepository,
                coachRepository,
                clientRepository,
                exerciseRepository,
                workoutRepository,
                planRepository,
                progressRepository
        );

        assertFalse(userRepository.getAll().isEmpty(), "Users should be loaded from YAML");
        assertFalse(coachRepository.getAll().isEmpty(), "Coaches should be loaded from YAML");
        assertFalse(clientRepository.getAll().isEmpty(), "Clients should be loaded from YAML");
        assertFalse(exerciseRepository.getAll().isEmpty(), "Exercises should be loaded from YAML");
        assertFalse(workoutRepository.getAll().isEmpty(), "Workouts should be loaded from YAML");
        assertFalse(planRepository.getAll().isEmpty(), "Plans should be loaded from YAML");
        assertFalse(progressRepository.getAll().isEmpty(), "Progress entries should be loaded from YAML");
    }
}


