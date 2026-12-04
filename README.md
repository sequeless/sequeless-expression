# sequeless-expression

sequeless-expression is a Java library that evaluates JEXL expressions in a sandbox and returns each result as a `Value`. An expression is short text, for example `self.owner == principal`. Sequeless services use the library to make decisions and to calculate values from data.

## Use it

Sequeless services inject `ExpressionPort` to evaluate guards, `sq:value` and `sq:expression`, and template placeholders.

- `sequeless-store` evaluates the guards on state machine transitions. A guard decides whether a transition can occur.
- `sequeless-automation` evaluates `sq:value` and `sq:expression` on the SetProperty and CreateObject steps.
- `sequeless-automation` renders the `${expr}` templates on the Webhook and Log steps.

Consumers need the Java runtime named in Status. They also need the GitHub Packages repository and a read token, as described in Build and test.

1. Declare the GitHub Packages repository in your POM:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/sequeless/*</url>
  </repository>
</repositories>
```

2. Add the autoconfiguration module to your POM. Set `<version>` to a release listed in Status:

```xml
<dependency>
  <groupId>org.sequeless</groupId>
  <artifactId>expression-spring-boot-autoconfig</artifactId>
  <version><!-- see Status --></version>
</dependency>
```

3. Select the JEXL adapter with `sequeless.expression.adapter=jexl`.

4. Inject the port and evaluate a fixed expression against bindings your application builds:

```java
import java.util.Map;
import java.util.Optional;
import org.sequeless.expression.api.ExpressionContext;
import org.sequeless.expression.api.ExpressionPort;
import org.sequeless.kernel.values.Value;
import org.springframework.stereotype.Component;

@Component
public class OwnerCheck {

    private final ExpressionPort expressions;

    public OwnerCheck(ExpressionPort expressions) {
        this.expressions = expressions;
    }

    public Value isOwner(String ownerId, String userId) {
        ExpressionContext context = new ExpressionContext(
                Map.of("owner", Value.text(ownerId)), Optional.empty(), userId);
        return expressions.evaluate("self.owner == principal", context);
    }
}
```

For the details, see [enable the JEXL adapter](docs/how-to/enable-the-jexl-adapter.md).

## Modules

| Module | Purpose |
|---|---|
| [`expression-api`](expression-api/) | The `ExpressionPort` SPI and its context and exception types. |
| [`expression-testkit`](expression-testkit/) | `ExpressionContract`, the contract that every port must pass. |
| [`expression-jexl-adapter`](expression-jexl-adapter/) | `JexlExpressionPort`, the default sandboxed adapter. |
| [`expression-spring-boot-autoconfig`](expression-spring-boot-autoconfig/) | Wires the JEXL port when `sequeless.expression.adapter=jexl`. |

## Contracts and design

- The Maven coordinates are `org.sequeless:expression-api`.
- The `ExpressionPort` interface provides `evaluate` and `renderTemplate`.
- `ExpressionContext` is a record with `selfProperties`, `selfState` and `principalId`.
- `ExpressionException` is unchecked. It extends `RuntimeException`.
- `ExpressionContract` in `expression-testkit` is the adapter contract.
- The property `sequeless.expression.adapter=jexl` selects the JEXL adapter.

Callers use the `ExpressionPort` interface. An adapter supplies the implementation. The default adapter is `JexlExpressionPort`. You can write a different adapter. Each adapter must pass the testkit contract. A passing contract is necessary but not sufficient. The contract does not test every clause of the port Javadoc.

### Sequence

This diagram shows one call to `evaluate`.

```mermaid
sequenceDiagram
    participant Consumer
    participant ExpressionPort
    participant JexlExpressionPort
    participant JexlEngine
    Consumer->>ExpressionPort: evaluate(String, ExpressionContext)
    ExpressionPort->>JexlExpressionPort: evaluate(String, ExpressionContext)
    JexlExpressionPort->>JexlExpressionPort: bindings: self, principal
    JexlExpressionPort->>JexlEngine: createExpression(expression).evaluate(bindings)
    alt evaluation throws JexlException
        JexlEngine-->>JexlExpressionPort: JexlException
        JexlExpressionPort-->>Consumer: throws ExpressionException
    else result is null
        JexlEngine-->>JexlExpressionPort: null
        JexlExpressionPort-->>Consumer: throws ExpressionException
    else result is not null
        JexlEngine-->>JexlExpressionPort: result
        JexlExpressionPort->>JexlExpressionPort: toValue
        JexlExpressionPort-->>Consumer: Value
    end
```

### Components

This diagram shows the modules and their public types. Each arrow points from a module to the module it uses.

```mermaid
flowchart LR
    subgraph api [expression-api]
        ExpressionPort
        ExpressionContext
        ExpressionException
    end
    subgraph testkit [expression-testkit]
        ExpressionContract
    end
    subgraph jexl [expression-jexl-adapter]
        JexlExpressionPort
    end
    subgraph autoconfig [expression-spring-boot-autoconfig]
        JexlExpressionAutoConfiguration
    end
    testkit --> api
    jexl --> api
    autoconfig --> jexl
    autoconfig --> api
```

### Dependencies

This diagram shows the modules and their external compile dependencies. Dotted arrows show parent inheritance and test scope. Labeled arrows from the root POM show aggregation.

```mermaid
flowchart TD
    root[Root POM]
    parent[sequeless-build-parent]
    api[expression-api]
    testkit[expression-testkit]
    jexl[expression-jexl-adapter]
    autoconfig[expression-spring-boot-autoconfig]
    kv[kernel-values]
    junit[JUnit Jupiter API]
    assertj[AssertJ]
    jexl3[Commons JEXL]
    bootauto[Spring Boot autoconfigure]
    springctx[Spring Context]
    root -->|aggregates| api
    root -->|aggregates| testkit
    root -->|aggregates| jexl
    root -->|aggregates| autoconfig
    parent -.-> api
    parent -.-> testkit
    parent -.-> jexl
    parent -.-> autoconfig
    api --> kv
    testkit --> api
    testkit --> kv
    testkit --> junit
    testkit --> assertj
    jexl --> api
    jexl --> kv
    jexl --> jexl3
    jexl -.->|test| testkit
    autoconfig --> jexl
    autoconfig --> api
    autoconfig --> bootauto
    autoconfig --> springctx
```

### Safety

The JEXL adapter permits `java.lang`, `java.math`, `java.text`, `java.util` and `java.time`. It blocks the classes `Runtime`, `System`, `ProcessBuilder`, `Process`, `RuntimePermission`, `SecurityManager`, `Thread`, `ThreadGroup`, `Class` and `ClassLoader`. It blocks the packages `java.lang.reflect`, `java.lang.invoke`, `java.lang.instrument`, `java.lang.management`, `java.lang.ref`, `java.lang.annotation`, `java.net` and `java.rmi`. Strict mode makes an undefined variable an error. An expression sees two bindings: `self` and `principal`.

## Status

The modules are pre-1.0. Each module releases on its own. The versions below come from `.release-please-manifest.json`:

- `expression-api` 0.1.2
- `expression-testkit` 0.1.2
- `expression-jexl-adapter` 0.1.3
- `expression-spring-boot-autoconfig` 0.1.4

The root POM aggregates the modules and has no release. release-please creates the releases. The release workflow publishes the artifacts to GitHub Packages.

The modules inherit `sequeless-build-parent` 0.1.3 and use `kernel-values` 0.1.1. The build needs JDK 25. Library modules compile to release 21, so consumers need Java 21 at runtime. The JEXL adapter uses Commons JEXL 3.6.2. The autoconfiguration module compiles against Spring Boot 4.1.1. The project tests no other Spring Boot version.

No open issue asks for new operations or sandbox changes. Issue #1 tracks dependency updates through Renovate. Recent merged pull requests cover the port import (#2), consumer documentation (#18) and an ASD-STE100 README rewrite (#20).

## Build and test

Prerequisites:

- The JDK named in Status. The repo commits the Maven wrapper (`./mvnw`), so you need no local Maven install.
- A GitHub token with `read:packages`. Maven reads the GitHub Packages registry with it. Export it before you run a `make` target: `export GITHUB_PACKAGES_TOKEN=<PAT with read:packages>`.
- A `github` server entry in `~/.m2/settings.xml` that uses the same token:

```xml
<server>
  <id>github</id>
  <username>YOUR_GITHUB_USERNAME</username>
  <password>${env.GITHUB_PACKAGES_TOKEN}</password>
</server>
```

```bash
make verify    # full build, tests and quality gates
make test      # fast unit tests only
make fmt       # apply Spotless formatting
```

Run `make fmt` before `make verify` if Spotless reports a layout difference. Contributor setup and the release process are in [CONTRIBUTING.md](CONTRIBUTING.md).

## Documentation

- How-to guides: [implement an expression port](docs/how-to/implement-an-expression-port.md) and [enable the JEXL adapter](docs/how-to/enable-the-jexl-adapter.md).
- Module READMEs: [expression-api](expression-api/README.md), [expression-testkit](expression-testkit/README.md) and [expression-spring-boot-autoconfig](expression-spring-boot-autoconfig/README.md).
- [Architecture decisions](docs/adr/) and [domain terms](GLOSSARY.md).
- [Contributing](CONTRIBUTING.md): setup, workflow and the release process.

## Related repositories

- `sequeless-build`: supplies the parent POM `sequeless-build-parent` and the reusable release workflow.
- `sequeless-kernel`: supplies `kernel-values` through GitHub Packages. It defines the `Value` type.
- `sequeless-store`: consumes the port to evaluate state machine guards.
- `sequeless-automation`: consumes the port to evaluate action values and render action templates.
- `sequeless-prototype`: the prototype application, which injects the port and enables the JEXL adapter.

## License

Apache License 2.0. See [LICENSE](LICENSE).
