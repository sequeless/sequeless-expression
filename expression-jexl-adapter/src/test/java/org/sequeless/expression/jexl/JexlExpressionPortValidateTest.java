package org.sequeless.expression.jexl;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sequeless.expression.api.ExpressionDiagnostic;
import org.sequeless.expression.api.ExpressionDiagnostic.Severity;

class JexlExpressionPortValidateTest {

    private final JexlExpressionPort port = new JexlExpressionPort();

    @Test
    void acceptsAGuardOverSelfAndPrincipal() {
        assertThat(port.validate("self.state == 'Active' && principal == self.owner"))
                .isEmpty();
    }

    @Test
    void reportsAnErrorWithLineAndColumnForAnUnfinishedExpression() {
        List<ExpressionDiagnostic> diagnostics = port.validate("self.amount >");

        assertThat(diagnostics).hasSize(1);
        ExpressionDiagnostic diagnostic = diagnostics.get(0);
        assertThat(diagnostic.severity()).isEqualTo(Severity.ERROR);
        assertThat(diagnostic.line()).isGreaterThanOrEqualTo(1);
        assertThat(diagnostic.column()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void reportsLineTwoForAnErrorOnTheSecondLine() {
        List<ExpressionDiagnostic> diagnostics = port.validate("self.amount > 1\n&&");

        assertThat(diagnostics).hasSize(1);
        assertThat(diagnostics.get(0).line()).isGreaterThanOrEqualTo(2);
    }

    @Test
    void blankExpressionIsOneErrorWithUnknownPosition() {
        List<ExpressionDiagnostic> diagnostics = port.validate("   ");

        assertThat(diagnostics)
                .containsExactly(new ExpressionDiagnostic(Severity.ERROR, "expression must not be blank", 0, 0, 0));
    }

    @Test
    void doesNotEvaluate() {
        // Evaluation would fail on the null dereference, but a syntax check never evaluates.
        assertThat(port.validate("self.missing.deep > 1")).isEmpty();
    }

    @Test
    void doesNotApplyTheSandbox() {
        // Evaluation rejects both calls at run time, but they parse, and validate only parses.
        assertThat(port.validate("self.getClass().getName()")).isEmpty();
        assertThat(port.validate("System.exit(1)")).isEmpty();
    }
}
