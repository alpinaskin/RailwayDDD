# RailwayDDD (RailwayKit)

A minimal Java 17 library for FP + Railway Oriented Programming.

## Features

- Typed railway result model with `Result<T, E>`
- Fluent flow helpers: `then`, `onSuccess`, `onFailure`, `ifFailed`
- Safe execution helpers with `attempt(...)`
- Functional validation combinators: `acceptIf`, `rejectIf`, `validateAll`

## Installation

Build locally:

```bash
mvn install
```

Maven coordinates:

```xml
<dependency>
  <groupId>com.alpin</groupId>
  <artifactId>railwayddd</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

## Core API

Package: `com.alpin.railwayddd.core`

- `Result.ok(value)` / `Result.fail(error)`
- `map(...)`, `flatMap(...)`, `then(...)`
- `onSuccess(...)`, `onFailure(...)`, `ifFailed(...)`
- `attempt(Callable<? extends T>)` (returns `Result<T, String>`)
- `attempt(Callable<? extends T>, Function<Exception, E>)` (returns `Result<T, E>`)
- `Validation.acceptIf(...)`, `Validation.rejectIf(...)`, `Validation.validateAll(...)`

## Result Example

```java
import com.alpin.railwayddd.core.Result;

record DomainError(String code, String message) {}

Result<Integer, DomainError> result = Result.<Integer, DomainError>ok(100)
        .flatMap(v -> Result.ok(v - 20))
        .then(v -> Result.ok(v * 2))
        .ifFailed(err -> System.out.println(err.code() + ": " + err.message()));

result.onSuccess(v -> System.out.println("Final: " + v));
```

## attempt Example

```java
import com.alpin.railwayddd.core.Result;

record DomainError(String code, String message) {}

Result<Integer, String> parsed1 = Result.attempt(() -> Integer.parseInt("123"));

Result<Integer, DomainError> parsed2 = Result.attempt(
        () -> Integer.parseInt("abc"),
        ex -> new DomainError("PARSE_ERROR", ex.getMessage())
);
```

## Validation Example

```java
import com.alpin.railwayddd.core.Result;
import com.alpin.railwayddd.core.Validation;

record DomainError(String code, String message) {}

Result<Integer, DomainError> validation = Validation.validateAll(
        10,
        java.util.List.of(
                Validation.acceptIf(v -> v > 0, new DomainError("POSITIVE", "must be positive")),
                Validation.rejectIf(v -> v % 2 != 0, new DomainError("EVEN", "must be even"))
        )
);
```
