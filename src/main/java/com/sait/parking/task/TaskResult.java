package com.sait.parking.task;

public class TaskResult<R> {

    private final R value;

    private final Throwable error;

    private TaskResult(R value, Throwable error) {
        this.value = value;
        this.error = error;
    }

    public static <R> TaskResult<R> success(R value) {
        return new TaskResult<>(value, null);
    }

    public static <R> TaskResult<R> failure(Throwable error) {
        return new TaskResult<>(null, error);
    }

    public R getValue() {
        return value;
    }

    public Throwable getError() {
        return error;
    }

    public boolean isSuccess() {
        return error == null;
    }

    @Override
    public String toString() {
        if (error == null) {
            return "Success: " + this.value;
        } else {
            return "Failure: " + this.error.toString();
        }
    }
}
