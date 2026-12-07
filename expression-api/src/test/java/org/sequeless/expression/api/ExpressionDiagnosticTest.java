package org.sequeless.expression.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalArgumentException;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import org.junit.jupiter.api.Test;
import org.sequeless.expression.api.ExpressionDiagnostic.Severity;

class ExpressionDiagnosticTest {

    @Test
    void rejectsNullSeverity() {
        assertThatNullPointerException().isThrownBy(() -> new ExpressionDiagnostic(null, "unexpected end", 1, 1, 0));
    }

    @Test
    void rejectsBlankMessage() {
        assertThatNullPointerException().isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, null, 1, 1, 0));
        assertThatIllegalArgumentException().isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, "", 1, 1, 0));
        assertThatIllegalArgumentException().isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, "   ", 1, 1, 0));
    }

    @Test
    void rejectsNegativePositions() {
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, "bad", -1, 1, 0));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, "bad", 1, -1, 0));
        assertThatIllegalArgumentException()
                .isThrownBy(() -> new ExpressionDiagnostic(Severity.ERROR, "bad", 1, 1, -1));
    }

    @Test
    void keepsAllFields() {
        ExpressionDiagnostic diagnostic = new ExpressionDiagnostic(Severity.WARNING, "unexpected end", 2, 3, 4);

        assertThat(diagnostic.severity()).isEqualTo(Severity.WARNING);
        assertThat(diagnostic.message()).isEqualTo("unexpected end");
        assertThat(diagnostic.line()).isEqualTo(2);
        assertThat(diagnostic.column()).isEqualTo(3);
        assertThat(diagnostic.length()).isEqualTo(4);
    }
}
