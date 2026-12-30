# smp leaks JUnit

`xyz.cliserkad:smp` 0.0.22 (commit `fbe21fd` of github.com/cliserkad/smp) declares `org.junit.jupiter:junit-jupiter-api` 5.11.0 without `<scope>test</scope>`. Its main sources contain no `org.junit` reference.

`mvn dependency:tree` before the exclusion:

```
+- xyz.cliserkad:smp:jar:0.0.22:compile
|  \- org.junit.jupiter:junit-jupiter-api:jar:5.11.0:compile
|     +- org.opentest4j:opentest4j:jar:1.3.0:compile
|     +- org.junit.platform:junit-platform-commons:jar:1.11.0:compile
\- org.junit.jupiter:junit-jupiter:jar:6.1.3:test
```

## Effect

- consortium's test suite fails discovery (`NoClassDefFoundError: org/junit/jupiter/api/MethodOrderer$Default`): the 5.11.0 API wins over the 6.1.3 engine
- `target/consortium.jar` (jar-with-dependencies) shipped 260 `org/junit/**` entries

## Workaround

[pom.xml](../../pom.xml) excludes `junit-jupiter-api` from the `smp` dependency.

## To Close

1. In the smp repo, set `<scope>test</scope>` on `junit-jupiter-api` and publish a new smp version
2. In consortium, move to that version and remove the `<exclusions>` block from the `smp` dependency
3. Run `mvn test`; every case in `MortgageTest` still runs
