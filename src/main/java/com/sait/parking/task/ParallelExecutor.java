package com.sait.parking.task;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelExecutor implements AutoCloseable {

    private final ExecutorService threadPool;

    public ParallelExecutor(int nThreads) {
        int defaultNThreads = 4;
        threadPool = Executors.newFixedThreadPool(nThreads > 0 ? nThreads : defaultNThreads);
    }

    public <R> List<TaskResult<R>> runAll(List<Callable<R>> tasks) {
        List<Future<R>> futures;
        List<TaskResult<R>> taskResults = new ArrayList<>();
        try {
            futures = threadPool.invokeAll(tasks);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            for (int i = 0; i < tasks.size(); i++) {
                taskResults.add(TaskResult.failure(e));
            }
            return taskResults;
        }
        for (Future<R> future : futures) {
            try {
                taskResults.add(TaskResult.success(future.get()));
            } catch (ExecutionException e) {
                taskResults.add(TaskResult.failure(e.getCause()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                taskResults.add(TaskResult.failure(e));
            }
        }
        return taskResults;
    }

    public <R> Future<TaskResult<R>> submit(Callable<R> task) {
        Callable<TaskResult<R>> wrapped = () -> {
            try {
                return TaskResult.success(task.call());
            } catch (Exception e) {
                return TaskResult.failure(e);
            }
        };
        return threadPool.submit(wrapped);
    }

    @Override
    public void close() {
        this.threadPool.shutdown();
        try {
            if (!this.threadPool.awaitTermination(30, TimeUnit.SECONDS)) {
                this.threadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            this.threadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
