package com.alpin.railwayddd.core;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidationTest {
    private record DomainError(String code, String message) {
    }

    @Test
    void acceptIfReturnsOkWhenPredicatePasses() {
        Result<Integer, String> result = Validation.<Integer, String>acceptIf(v -> v > 0, "must be positive").apply(5);

        assertTrue(result.isOk());
        assertEquals(5, result.getValue());
    }

    @Test
    void acceptIfReturnsFailWhenPredicateFails() {
        Result<Integer, String> result = Validation.<Integer, String>acceptIf(v -> v > 0, "must be positive").apply(0);

        assertTrue(result.isFail());
        assertEquals("must be positive", result.getError());
    }

    @Test
    void rejectIfReturnsFailWhenPredicatePasses() {
        Result<Integer, String> result = Validation.<Integer, String>rejectIf(v -> v < 0, "must not be negative").apply(-1);

        assertTrue(result.isFail());
        assertEquals("must not be negative", result.getError());
    }

    @Test
    void rejectIfReturnsOkWhenPredicateFails() {
        Result<Integer, String> result = Validation.<Integer, String>rejectIf(v -> v < 0, "must not be negative").apply(1);

        assertTrue(result.isOk());
        assertEquals(1, result.getValue());
    }

    @Test
    void validateAllReturnsOkWhenAllRulesPass() {
        Integer target = 10;
        List<Function<Integer, Result<Integer, String>>> rules = List.of(
                Validation.<Integer, String>acceptIf(v -> v > 0, "must be positive"),
                Validation.<Integer, String>rejectIf(v -> v % 2 != 0, "must be even")
        );

        Result<Integer, String> result = Validation.validateAll(target, rules);

        assertTrue(result.isOk());
        assertEquals(10, result.getValue());
    }

    @Test
    void validateAllStopsAtFirstFailure() {
        AtomicBoolean secondRuleCalled = new AtomicBoolean(false);
        List<Function<Integer, Result<Integer, String>>> rules = List.of(
                Validation.<Integer, String>acceptIf(v -> v > 10, "must be > 10"),
                value -> {
                    secondRuleCalled.set(true);
                    return Result.<Integer, String>ok(value);
                }
        );

        Result<Integer, String> result = Validation.validateAll(5, rules);

        assertTrue(result.isFail());
        assertEquals("must be > 10", result.getError());
        assertFalse(secondRuleCalled.get());
    }

    @Test
    void validationSupportsTypedErrorObject() {
        DomainError error = new DomainError("NOT_POSITIVE", "must be positive");
        Result<Integer, DomainError> result = Validation.<Integer, DomainError>acceptIf(v -> v > 0, error).apply(0);

        assertTrue(result.isFail());
        assertEquals(error, result.getError());
    }
}
