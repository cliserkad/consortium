# Version fields other than the message are unescaped

[The Version template](../../src/main/java-templates/xyz/cliserkad/consortium/Version.java) puts every `${git.*}` value inside a Java string literal. [pom.xml](../../pom.xml) escapes `\`, `"`, CR and LF only in `git.commit.message.full` and `git.commit.message.short` (see [version info](../version-info.md)).

Values that can still hold `"` or `\`:

| Property | Source |
|---|---|
| `git.commit.user.name`, `git.build.user.name` | `user.name` in git config |
| `git.commit.user.email`, `git.build.user.email` | `user.email` in git config |
| `git.branch` | branch name (git allows `"`) |
| `git.tags`, `git.closest.tag.name` | tag names (git allows `"`) |

## Effect

A build on a branch, tag or author name containing `"` or `\` fails to compile `Version`.

## To Close

1. In `pom.xml`, replace the eight escaping `replacementProperty` entries with four that leave out `<property>`, so they apply to every generated property
2. Check once: in a scratch copy, build on a branch named `a"b` with author `x\y`; `mvn verify` succeeds and `Version.BRANCH` equals `a"b`
