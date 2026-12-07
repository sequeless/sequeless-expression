package org.sequeless.expression.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNullPointerException;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.sequeless.kernel.values.Value;

class ExpressionPortValidateDefaultTest {

    /** A port that does not override validate, so the interface default is what runs. */
    private static ExpressionPort portWithoutValidate() {
        return new ExpressionPort() {
            @Override
            public Value evaluate(String expression, ExpressionContext context) {
                throw new UnsupportedOperationException();
            }

            @Override
            public String renderTemplate(String template, ExpressionContext context) {
                throw new UnsupportedOperationException();
            }
        };
    }

    @Test
    void defaultReturnsAnEmptyList() {
        // The default does not parse, so even malformed text yields "not checked", i.e. an empty list.
        List<ExpressionDiagnostic> result = portWithoutValidate().validate("self.amount >");

        assertThat(result).isEmpty();
    }

    @Test
    void defaultRejectsNullExpression() {
        ExpressionPort port = portWithoutValidate();

        assertThatNullPointerException().isThrownBy(() -> port.validate(null));
    }
}
