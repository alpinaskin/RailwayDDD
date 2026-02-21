package com.alpin.railwayddd.core;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Validation {
    private Validation() {
    }

    public static <T, E> Function<T, Result<T, E>> acceptIf(Predicate<T> predicate, E error) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        Objects.requireNonNull(error, "Error cannot be null");
        return target -> predicate.test(target) ? Result.<T, E>ok(target) : Result.<T, E>fail(error);
    }

    public static <T, E> Function<T, Result<T, E>> rejectIf(Predicate<T> predicate, E error) {
        Objects.requireNonNull(predicate, "Predicate cannot be null");
        Objects.requireNonNull(error, "Error cannot be null");
        return target -> predicate.test(target) ? Result.<T, E>fail(error) : Result.<T, E>ok(target);
    }

    public static <T, E> Result<T, E> validateAll(T target, List<Function<T, Result<T, E>>> rules) {
        Objects.requireNonNull(target, "Target cannot be null");
        Objects.requireNonNull(rules, "Rules cannot be null");

        for (Function<T, Result<T, E>> rule : rules) {
            Function<T, Result<T, E>> nonNullRule = Objects.requireNonNull(rule, "Rule cannot be null");
            Result<T, E> result = Objects.requireNonNull(nonNullRule.apply(target), "Rule result cannot be null");
            if (result.isFail()) {
                return result;
            }
        }

        return Result.ok(target);
    }
}
