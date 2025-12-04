package service;

import model.Exercise;
import repositories.ExerciseRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DataProcessingService {

    private static final Logger logger = Logger.getLogger(DataProcessingService.class.getName());

    private final ExecutorService executorService;

    public DataProcessingService(int threadCount) {
        this.executorService = Executors.newFixedThreadPool(threadCount);
    }

    public void shutdown() {
        executorService.shutdown();
    }

    public List<Exercise> filterWithParallelStream(List<Exercise> source) {
        logger.info("Starting filterWithParallelStream on thread " + Thread.currentThread().getName());
        long start = System.nanoTime();
        List<Exercise> result = source.parallelStream()
                .filter(e -> e.reps() >= 20 && e.reps() <= 30)
                .filter(e -> e.sets() >= 3 && e.sets() <= 5)
                .toList();
        long duration = System.nanoTime() - start;
        logger.info("Completed filterWithParallelStream in " + (duration / 1_000_000.0) +
                " ms. Processed: " + source.size() + ", result size: " + result.size());
        return result;
    }

    public List<Exercise> filterWithExecutorService(List<Exercise> source) throws InterruptedException {
        logger.info("Starting filterWithExecutorService using " +
                ((ThreadPoolExecutor) executorService).getCorePoolSize() + " threads");

        int size = source.size();
        if (size == 0) {
            return Collections.emptyList();
        }

        int taskCount = ((ThreadPoolExecutor) executorService).getCorePoolSize();
        int chunkSize = Math.max(1, size / taskCount);

        List<Callable<List<Exercise>>> tasks = new ArrayList<>();
        for (int i = 0; i < size; i += chunkSize) {
            int from = i;
            int to = Math.min(size, i + chunkSize);

            Callable<List<Exercise>> task = () -> {
                String threadName = Thread.currentThread().getName();
                logger.info("Task running in thread " + threadName + " for range [" + from + "," + to + ")");
                List<Exercise> local = new ArrayList<>();
                try {
                    for (int j = from; j < to; j++) {
                        Exercise e = source.get(j);
                        if (e.reps() >= 20 && e.reps() <= 30 &&
                                e.sets() >= 3 && e.sets() <= 5) {
                            local.add(e);
                        }
                    }
                    logger.info("Thread " + threadName + " processed " + (to - from) +
                            " items, matched: " + local.size());
                } catch (Exception ex) {
                    logger.log(Level.SEVERE, "Error in task on thread " + threadName, ex);
                }
                return local;
            };
            tasks.add(task);
        }

        long start = System.nanoTime();
        List<Future<List<Exercise>>> futures = executorService.invokeAll(tasks);
        List<Exercise> result = new ArrayList<>();
        for (Future<List<Exercise>> future : futures) {
            try {
                result.addAll(future.get());
            } catch (ExecutionException e) {
                logger.log(Level.SEVERE, "Error getting task result", e);
            }
        }
        long duration = System.nanoTime() - start;
        logger.info("Completed filterWithExecutorService in " + (duration / 1_000_000.0) +
                " ms. Processed: " + source.size() + ", result size: " + result.size());
        return result;
    }


    public CompletableFuture<List<Exercise>> filterWithCompletableFuture(List<Exercise> source) {
        int size = source.size();
        if (size == 0) {
            return CompletableFuture.completedFuture(Collections.emptyList());
        }

        int taskCount = ((ThreadPoolExecutor) executorService).getCorePoolSize();
        int chunkSize = Math.max(1, size / taskCount);

        List<CompletableFuture<List<Exercise>>> futures = new ArrayList<>();

        for (int i = 0; i < size; i += chunkSize) {
            int from = i;
            int to = Math.min(size, i + chunkSize);

            CompletableFuture<List<Exercise>> future = CompletableFuture.supplyAsync(() -> {
                String threadName = Thread.currentThread().getName();
                logger.info("CompletableFuture task in thread " + threadName +
                        " for range [" + from + "," + to + ")");
                List<Exercise> local = new ArrayList<>();
                try {
                    for (int j = from; j < to; j++) {
                        Exercise e = source.get(j);
                        if (e.reps() >= 20 && e.reps() <= 30 &&
                                e.sets() >= 3 && e.sets() <= 5) {
                            local.add(e);
                        }
                    }
                    logger.info("Thread " + threadName + " processed " + (to - from) +
                            " items, matched: " + local.size());
                } catch (Exception ex) {
                    logger.log(Level.SEVERE, "Error in CompletableFuture task on thread " + threadName, ex);
                }
                return local;
            }, executorService).handle((list, ex) -> {
                if (ex != null) {
                    logger.log(Level.SEVERE, "Exception in CompletableFuture task", ex);
                    return Collections.emptyList();
                }
                return list;
            });

            futures.add(future);
        }

        long start = System.nanoTime();
        CompletableFuture<Void> allOf = CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));

        return allOf.thenApply(v -> {
            List<Exercise> result = new ArrayList<>();
            for (CompletableFuture<List<Exercise>> f : futures) {
                result.addAll(f.join());
            }
            long duration = System.nanoTime() - start;
            logger.info("Completed filterWithCompletableFuture in " + (duration / 1_000_000.0) +
                    " ms. Processed: " + source.size() + ", result size: " + result.size());
            return result;
        });
    }

    public void populateExercises(ExerciseRepository exerciseRepository, int count) {
        logger.info("Populating ExerciseRepository with " + count + " exercises");
        for (int i = 1; i <= count; i++) {
            try {
                Exercise exercise = new Exercise("Exercise_" + i,
                        (i % 50) + 1,
                        (i % 10) + 1);
                exerciseRepository.add(exercise);
            } catch (RuntimeException e) {
                logger.log(Level.WARNING, "Failed to add exercise " + i, e);
            } catch (exception.InvalidDataException e) {
                logger.log(Level.WARNING, "Validation failed for exercise " + i + ": " + e.getMessage(), e);
            }
        }
        logger.info("Finished populating ExerciseRepository. Total: " + exerciseRepository.getAll().size());
    }
}


