package org.sequeless.expression.api;

import java.util.Objects;

/**
 * One problem {@link ExpressionPort#validate(String)} found in an expression, with where it is.
 *
 * <p>{@code line} and {@code column} are 1-based. The value {@code 0} means the position is unknown.
 * {@code length} is the length of the offending text, and {@code 0} when unknown. A client that
 * needs a JSON {@code null} for an unknown position maps {@code 0} to {@code null}.
 *
 * @param severity {@link Severity#ERROR} for a problem that makes the expression unusable; must not
 *     be {@code null}
 * @param message a human-readable description; must not be {@code null} or blank
 * @param line the 1-based line of the problem, or {@code 0} if unknown; must not be negative
 * @param column the 1-based column of the problem, or {@code 0} if unknown; must not be negative
 * @param length the length of the offending text, or {@code 0} if unknown; must not be negative
 */
public record ExpressionDiagnostic(Severity severity, String message, int line, int column, int length) {

    /** How serious a diagnostic is. */
    public enum Severity {
        ERROR,
        WARNING
    }

    /**
     * Checks every component.
     *
     * @throws NullPointerException if {@code severity} or {@code message} is {@code null}
     * @throws IllegalArgumentException if {@code message} is blank, or a position or {@code length}
     *     is negative
     */
    public ExpressionDiagnostic {
        Objects.requireNonNull(severity, "severity must not be null");
        Objects.requireNonNull(message, "message must not be null");
        if (message.isBlank()) {
            throw new IllegalArgumentException("message must not be blank");
        }
        if (line < 0 || column < 0 || length < 0) {
            throw new IllegalArgumentException("line, column and length must not be negative");
        }
    }
}
