# expression-spring-boot-autoconfig

Spring Boot autoconfiguration that registers a `JexlExpressionPort` as the `ExpressionPort` bean when
`sequeless.expression.adapter=jexl`.

- Coordinates: `org.sequeless:expression-spring-boot-autoconfig`, latest release.
- Depends on `expression-api`, `expression-jexl-adapter`, Spring Boot autoconfigure and Spring Context.
- Built against Spring Boot 4.1.1. The project tests no other Spring Boot version.
- Setup, and what happens when an application defines its own port:
  [enable the JEXL adapter](../docs/how-to/enable-the-jexl-adapter.md).
