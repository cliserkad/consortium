# Version info

`Version` exposes build and git details (commit id, message, build time) as compile-time constants. git-commit-id-maven-plugin sets `git.*` project properties at `initialize`; templating-maven-plugin fills `${git.*}` into [the Version template](../src/main/java-templates/xyz/cliserkad/consortium/Version.java) at `generate-sources`, each inside a Java string literal.

<entrypoint> ::= [pom.xml](../pom.xml) `git-commit-id-maven-plugin` configuration

```mermaid
flowchart LR
    G["git-commit-id: revision"] -->|"git.* properties"| R["replacementProperties: escape messages"]
    R --> T["templating: filter-sources"]
    T -->|"target/generated-sources/java-templates"| C["javac"]
```

## Behaviour

- `Version.COMMIT_MESSAGE_FULL` and `Version.COMMIT_MESSAGE_SHORT` hold the commit message unchanged, including line breaks, `"` and `\`
- Every other `git.*` property is filled in as git reports it

## Escaping

`pom.xml` holds eight `replacementProperty` entries: the same four for `git.commit.message.full` and `git.commit.message.short`, applied in list order.

| # | token | value | regex | turns |
|---|---|---|---|---|
| 1 | `\` | `\\` | false | `\` into `\\` |
| 2 | `"` | `\"` | false | `"` into `\"` |
| 3 | `\r` | `\\r` | true | a CR character into the two characters `\r` |
| 4 | `\n` | `\\n` | true | an LF character into the two characters `\n` |

- Without escaping, a message with a body puts line breaks inside a string literal, and compiling `Version` fails with `unclosed string literal`
- The backslash entry runs first; run later, it would double the backslashes the other entries add. It also stops a `\u` in a message from being read as a Unicode escape
- No entry sets `propertyOutputSuffix`: an entry with a suffix reads the original property, so the escapes would not build on each other
- Entries 1 and 2 use `regex=false`, so the plugin calls `String.replace` and takes `\` and `"` literally
- Entries 3 and 4 use `regex=true`, because Maven trims XML element text and a line break cannot be a literal token; in a regex value, `\\` is one backslash
- `target/classes/git.properties` holds the escaped message too; nothing reads it

## Check

```sh
mvn verify
```

On a commit whose message has a body, the build succeeds and the generated `Version.java` holds each message on one line, with line breaks written as `\n`.

## Related issues

- [Version fields other than the message are unescaped](issues/version-fields-unescaped.md)
