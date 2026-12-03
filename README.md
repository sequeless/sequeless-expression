# sequeless-expression

This library evaluates expressions in a safe sandbox. Sequeless services use it to make decisions and to calculate values from data.

## What it does

An expression is a short text in the JEXL language, for example `self.owner == principal`. The library returns the result as a `Value`.

## Who uses it

Sequeless services inject `ExpressionPort` to evaluate guards, `sq:value` and `sq:expression`, and template placeholders.

- It evaluates the guards on state machine transitions. A guard decides if a transition can occur.
- It evaluates `sq:value` and `sq:expression` on the SetProperty and CreateObject steps.
- It renders the `${expr}` templates on the Webhook and Log steps.

## Status

Each module releases on its own. These are the current versions:

- `expression-api` 0.1.2
- `expression-testkit` 0.1.2
- `expression-jexl-adapter` 0.1.3
- `expression-spring-boot-autoconfig` 0.1.4

The root POM aggregates the modules and has no release. release-please creates the releases.

## How it fits the org

The modules inherit `sequeless-build-parent` 0.1.3. The modules use the `Value` type from `kernel-values` 0.1.0. The release workflow publishes the artifacts to GitHub Packages.

## Public contracts

- The Maven coordinates are `org.sequeless:expression-api`.
- The `ExpressionPort` interface provides `evaluate` and `renderTemplate`.
- `ExpressionContext` is a record with `selfProperties`, `selfState` and `principalId`.
- `ExpressionException` is unchecked. It extends `RuntimeException`.
- `ExpressionContract` in `expression-testkit` is the adapter contract.
- The property `sequeless.expression.adapter=jexl` selects the JEXL adapter.

## Design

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
    jexl3[Commons JEXL 3]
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

## Safety

The JEXL adapter permits `java.lang`, `java.math`, `java.text`, `java.util` and `java.time`. It blocks the classes `Runtime`, `System`, `ProcessBuilder`, `Process`, `RuntimePermission`, `SecurityManager`, `Thread`, `ThreadGroup`, `Class` and `ClassLoader`. It blocks the packages `java.lang.reflect`, `java.lang.invoke`, `java.lang.instrument`, `java.lang.management`, `java.lang.ref`, `java.lang.annotation`, `java.net` and `java.rmi`. Strict mode makes an undefined variable an error. An expression sees two bindings: `self` and `principal`.

## Modules

| Module | Contents | Dependencies |
|---|---|---|
| [`expression-api`](expression-api/README.md) | `ExpressionPort`, `ExpressionContext`, `ExpressionException` | `kernel-values` |
| [`expression-testkit`](expression-testkit/README.md) | `ExpressionContract`, the contract that every port must pass | `expression-api`, `kernel-values`, JUnit Jupiter API, AssertJ |
| `expression-jexl-adapter` | `JexlExpressionPort`, the default sandboxed adapter | `expression-api`, `kernel-values`, Commons JEXL 3 |
| [`expression-spring-boot-autoconfig`](expression-spring-boot-autoconfig/README.md) | Wires the JEXL port when `sequeless.expression.adapter=jexl` | `expression-api`, `expression-jexl-adapter`, Spring Boot autoconfigure, Spring Context |

## Build

Maven reads the GitHub Packages registry, so you need a token with `read:packages` and a `github` server entry in `~/.m2/settings.xml`:

```xml
<server>
  <id>github</id>
  <username>YOUR_GITHUB_USERNAME</username>
  <password>${env.PACKAGES_READ_TOKEN}</password>
</server>
```

```bash
export PACKAGES_READ_TOKEN=<PAT with read:packages>
make verify    # ./mvnw -B verify
```

The build needs JDK 25. See [CONTRIBUTING.md](CONTRIBUTING.md). Run `make fmt` before `make verify` if Spotless reports a layout difference.

## Quick start

Consumers need Java 21 at runtime, and the GitHub Packages repository and token above. The autoconfiguration module compiles against Spring Boot 4.1.1. The project tests no other Spring Boot version. Maven also downloads `kernel-values` from GitHub Packages.

1. Declare the GitHub Packages repository in your POM:

```xml
<repositories>
  <repository>
    <id>github</id>
    <url>https://maven.pkg.github.com/sequeless/*</url>
  </repository>
</repositories>
```

2. Add the autoconfiguration module to your POM. Use the latest release for `<version>`:

```xml
<dependency>
  <groupId>org.sequeless</groupId>
  <artifactId>expression-spring-boot-autoconfig</artifactId>
  <version><!-- latest release --></version>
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

## Direction

No open issue asks for new operations or sandbox changes. Issue #1 tracks dependency updates through Renovate. Recent work covers the import of the port, adapter and contract (#2), consumer documentation (#18) and an ASD-STE100 README rewrite (#20).

## Documentation

- [Implement an expression port](docs/how-to/implement-an-expression-port.md)
- [Enable the JEXL adapter](docs/how-to/enable-the-jexl-adapter.md)
- Module READMEs: [expression-api](expression-api/README.md),
  [expression-testkit](expression-testkit/README.md),
  [expression-spring-boot-autoconfig](expression-spring-boot-autoconfig/README.md)

Architecture decisions are in [docs/adr/](docs/adr/). Domain terms are in [GLOSSARY.md](GLOSSARY.md).

## License

Apache License 2.0. See [LICENSE](LICENSE).
