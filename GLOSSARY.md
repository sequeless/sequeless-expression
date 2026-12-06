# Glossary

Domain terms for this repo. Add terms when the domain changes (see docs/agents/domain.md in sequeless-home).

- **Expression**: JEXL-family text evaluated by an `ExpressionPort`.
- **Port**: the `ExpressionPort` interface that callers evaluate expressions through.
- **Adapter**: an implementation of a port, for example `JexlExpressionPort`.
- **Self**: the map of `ExpressionContext.selfProperties`, keyed by short property name and reached
  as `self.<name>`.
- **Principal**: the `principalId` of an `ExpressionContext`, bound as `principal`.
- **State**: the `selfState` value of an `ExpressionContext`, reached as `self.state`.
- **Template**: text with `${expr}` placeholders, rendered by `renderTemplate`.
- **Contract**: the `ExpressionContract` tests that each adapter must pass.
- **Sandbox**: the JEXL permission set that limits the Java packages and classes an expression can use.
