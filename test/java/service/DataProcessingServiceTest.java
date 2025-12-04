package service;

import model.Exercise;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import repositories.ExerciseRepository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

public class DataProcessingServiceTest {

    private DataProcessingService processingService =
            new DataProcessingService(Runtime.getRuntime().availableProcessors());

    @AfterEach
    void tearDown() {
        processingService.shutdown();
    }

    @Test
    void filterMethodsProduceSameResults() throws Exception {
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        processingService.populateExercises(exerciseRepository, 5_000);

        List<Exercise> source = exerciseRepository.getAll();
        assertFalse(source.isEmpty(), "Source data should not be empty");

        List<Exercise> parallelStreamResult = processingService.filterWithParallelStream(source);
        List<Exercise> executorResult = processingService.filterWithExecutorService(source);
        List<Exercise> cfResult = processingService.filterWithCompletableFuture(source).get();

        assertEquals(parallelStreamResult.size(), executorResult.size(),
                "ExecutorService result size should match parallelStream");
        assertEquals(parallelStreamResult.size(), cfResult.size(),
                "CompletableFuture result size should match parallelStream");

        Set<String> psNames = parallelStreamResult.stream().map(Exercise::name).collect(Collectors.toSet());
        Set<String> executorNames = executorResult.stream().map(Exercise::name).collect(Collectors.toSet());
        Set<String> cfNames = cfResult.stream().map(Exercise::name).collect(Collectors.toSet());

        assertEquals(psNames, executorNames, "ExecutorService result set should match parallelStream");
        assertEquals(psNames, cfNames, "CompletableFuture result set should match parallelStream");
    }

    @Test
    void filterMethodsWorkWithEmptySource() throws Exception {
        List<Exercise> empty = List.of();

        List<Exercise> psResult = processingService.filterWithParallelStream(empty);
        List<Exercise> execResult = processingService.filterWithExecutorService(empty);
        List<Exercise> cfResult = processingService.filterWithCompletableFuture(empty).get();

        assertEquals(0, psResult.size(), "parallelStream on empty should return empty list");
        assertEquals(0, execResult.size(), "ExecutorService on empty should return empty list");
        assertEquals(0, cfResult.size(), "CompletableFuture on empty should return empty list");
    }

    @Test
    void populateExercisesProducesRequestedCount() {
        ExerciseRepository exerciseRepository = new ExerciseRepository();
        processingService.populateExercises(exerciseRepository, 100);

        List<Exercise> all = exerciseRepository.getAll();
        assertFalse(all.isEmpty(), "Repository should not be empty after populate");
        assertEquals(100, all.size(), "Repository should contain exactly requested number of exercises");
    }
}


