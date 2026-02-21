package com.alpin.railwayddd.core;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ResultTest {
    private record DomainError(String code, String message) {
    }

    @Test
    void okCreatesSuccessResult() {
        Result<String, String> result = Result.ok("value");

        assertTrue(result.isOk());
        assertFalse(result.isFail());
        assertEquals("value", result.getValue());
    }

    @Test
    void failCreatesFailureResult() {
        Result<String, String> result = Result.fail("error");

        assertTrue(result.isFail());
        assertFalse(result.isOk());
        assertEquals("error", result.getError());
    }

    @Test
    void mapTransformsSuccessValue() {
        Result<Integer, String> result = Result.<Integer, String>ok(2).map(v -> v * 5);

        assertTrue(result.isOk());
        assertEquals(10, result.getValue());
    }

    @Test
    void mapPropagatesFailureWithoutRunningMapper() {
        AtomicBoolean mapperCalled = new AtomicBoolean(false);

        Result<Integer, String> result = Result.<Integer, String>fail("boom").map(v -> {
            mapperCalled.set(true);
            return v * 2;
        });

        assertFalse(mapperCalled.get());
        assertTrue(result.isFail());
        assertEquals("boom", result.getError());
    }

    @Test
    void flatMapChainsSuccessResults() {
        Result<Integer, String> result = Result.<Integer, String>ok(3).flatMap(v -> Result.ok(v + 7));

        assertTrue(result.isOk());
        assertEquals(10, result.getValue());
    }

    @Test
    void flatMapShortCircuitsOnFailure() {
        AtomicBoolean mapperCalled = new AtomicBoolean(false);

        Result<Integer, String> result = Result.<Integer, String>fail("halt").flatMap(v -> {
            mapperCalled.set(true);
            return Result.ok(v + 1);
        });

        assertFalse(mapperCalled.get());
        assertTrue(result.isFail());
        assertEquals("halt", result.getError());
    }

    @Test
    void onFailureRunsOnlyForFailure() {
        AtomicReference<String> captured = new AtomicReference<>();

        Result.<String, String>ok("ok").onFailure(captured::set);
        assertEquals(null, captured.get());

        Result.<String, String>fail("oops").onFailure(captured::set);
        assertEquals("oops", captured.get());
    }

    @Test
    void onSuccessRunsOnlyForSuccess() {
        AtomicReference<String> captured = new AtomicReference<>();

        Result.<String, String>fail("nope").onSuccess(captured::set);
        assertEquals(null, captured.get());

        Result.<String, String>ok("yes").onSuccess(captured::set);
        assertEquals("yes", captured.get());
    }

    @Test
    void okRejectsNull() {
        assertThrows(NullPointerException.class, () -> Result.<String, String>ok(null));
    }

    @Test
    void failRejectsNull() {
        assertThrows(NullPointerException.class, () -> Result.<String, String>fail(null));
    }

    @Test
    void attemptReturnsSuccessWhenNoExceptionThrown() {
        Result<Integer, String> result = Result.attempt(() -> 42);

        assertTrue(result.isOk());
        assertEquals(42, result.getValue());
    }

    @Test
    void attemptReturnsFailureWhenExceptionThrown() {
        Result<Integer, String> result = Result.attempt(() -> {
            throw new IllegalArgumentException("bad input");
        });

        assertTrue(result.isFail());
        assertEquals("bad input", result.getError());
    }

    @Test
    void attemptRejectsNullCallable() {
        assertThrows(NullPointerException.class, () -> Result.attempt(null));
    }

    @Test
    void thenActsAsFlatMapAlias() {
        Result<Integer, String> result = Result.<Integer, String>ok(5).then(v -> Result.ok(v * 3));

        assertTrue(result.isOk());
        assertEquals(15, result.getValue());
    }

    @Test
    void ifFailedActsAsOnFailureAlias() {
        AtomicReference<String> captured = new AtomicReference<>();

        Result.<String, String>ok("ok").ifFailed(captured::set);
        assertEquals(null, captured.get());

        Result.<String, String>fail("x").ifFailed(captured::set);
        assertEquals("x", captured.get());
    }

    @Test
    void failSupportsTypedErrorObject() {
        DomainError error = new DomainError("NEGATIVE_BALANCE", "balance cannot be negative");
        Result<Integer, DomainError> result = Result.fail(error);

        assertTrue(result.isFail());
        assertEquals(error, result.getError());
    }

    @Test
    void attemptSupportsCustomTypedErrorMapper() {
        Result<Integer, DomainError> result = Result.attempt(
                () -> Integer.parseInt("x"),
                ex -> new DomainError("PARSE_ERROR", ex.getMessage())
        );

        assertTrue(result.isFail());
        assertEquals("PARSE_ERROR", result.getError().code());
    }
}
