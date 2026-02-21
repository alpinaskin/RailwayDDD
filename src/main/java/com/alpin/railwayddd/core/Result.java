package com.alpin.railwayddd.core;

import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import java.util.function.Function;

public final class Result<T, E> {
    private final T value;
    private final E error;

    private Result(T value, E error) {
        this.value = value;
        this.error = error;
    }

    public static <T, E> Result<T, E> ok(T value) {
        return new Result<>(Objects.requireNonNull(value, "Value cannot be null"), null);
    }

    public static <T, E> Result<T, E> fail(E error) {
        return new Result<>(null, Objects.requireNonNull(error, "Error cannot be null"));
    }

    public static <T> Result<T, String> attempt(Callable<? extends T> attempt) {
        Objects.requireNonNull(attempt, "Attempt cannot be null");
        try {
            T value = Objects.requireNonNull(attempt.call(), "Attempted value cannot be null");
            return Result.ok(value);
        } catch (Exception ex) {
            String message = ex.getMessage();
            if (message == null || message.isBlank()) {
                message = ex.getClass().getSimpleName();
            }
            return Result.fail(message);
        }
    }

    public static <T, E> Result<T, E> attempt(
            Callable<? extends T> attempt,
            Function<? super Exception, ? extends E> errorMapper
    ) {
        Objects.requireNonNull(attempt, "Attempt cannot be null");
        Objects.requireNonNull(errorMapper, "Error mapper cannot be null");
        try {
            T value = Objects.requireNonNull(attempt.call(), "Attempted value cannot be null");
            return Result.ok(value);
        } catch (Exception ex) {
            E mappedError = Objects.requireNonNull(errorMapper.apply(ex), "Mapped error cannot be null");
            return Result.fail(mappedError);
        }
    }

    public boolean isOk() {
        return error == null;
    }

    public boolean isFail() {
        return !isOk();
    }

    public T getValue() {
        if (isFail()) {
            throw new IllegalStateException("Cannot get value from a failure result");
        }
        return value;
    }

    public E getError() {
        if (isOk()) {
            throw new IllegalStateException("Cannot get error from a successful result");
        }
        return error;
    }

    public <U> Result<U, E> map(Function<? super T, ? extends U> mapper) {
        Objects.requireNonNull(mapper, "Mapper cannot be null");
        if (isFail()) {
            return Result.fail(error);
        }
        U mapped = Objects.requireNonNull(mapper.apply(value), "Mapped value cannot be null");
        return Result.ok(mapped);
    }

    public <U> Result<U, E> flatMap(Function<? super T, Result<U, E>> mapper) {
        Objects.requireNonNull(mapper, "Mapper cannot be null");
        if (isFail()) {
            return Result.fail(error);
        }
        return Objects.requireNonNull(mapper.apply(value), "Flat mapped result cannot be null");
    }

    public <U> Result<U, E> then(Function<? super T, Result<U, E>> next) {
        return flatMap(next);
    }

    public Result<T, E> onFailure(Consumer<? super E> action) {
        Objects.requireNonNull(action, "Failure action cannot be null");
        if (isFail()) {
            action.accept(error);
        }
        return this;
    }

    public Result<T, E> ifFailed(Consumer<? super E> action) {
        return onFailure(action);
    }

    public Result<T, E> onSuccess(Consumer<? super T> action) {
        Objects.requireNonNull(action, "Success action cannot be null");
        if (isOk()) {
            action.accept(value);
        }
        return this;
    }

    @Override
    public String toString() {
        if (isOk()) {
            return "Result{ok=" + value + "}";
        }
        return "Result{fail='" + error + "'}";
    }
}
