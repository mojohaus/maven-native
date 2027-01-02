# Maven Native

Keep each file’s existing license header. The project uses MIT, but some files carry other notices. The root sets `mavenVersion`. Only `native-maven-plugin` requires Maven 3.9.0. Its mojo fields are configuration API. Packaging and lifecycles live in `src/main/resources/META-INF/plexus/components.xml`. Providers under `maven-native-components` implement `maven-native-api`. The manager selects by name.

## Build and verification

Run `mvn spotless:apply` before committing (Java and Markdown). Sortpom orders POMs. Keep `-am` for the `maven-native-test` test-jar.

```shell
mvn -B verify -pl native-maven-plugin -am
mvn -B -P run-its verify -pl native-maven-plugin -am
mvn -B -P run-its verify -pl native-maven-plugin -am -DskipTests -Dinvoker.test=jni-linux
```

Follow [TESTS.md](TESTS.md) whenever you add, change or review a test. JUnit 5 `@MojoTest` and `@InjectMojo` fixtures use noop tools. For real toolchains use the plugin’s Invoker profile above. Report OS, JDK, provider and executed or skipped ITs. Check shared CI matrix exclusions on pushes.

- Under `native-maven-plugin/src/it`, check OS selection in `invoker.properties` and assertions in `verify.groovy`. Include relative module and parent paths for Maven 4. Set `-Dnative.plugin.version` for manual builds.
- Linux needs gcc, ar and ranlib. Check static and dynamic executable output in linkages, headers, exported symbols and native calls in JNI. Check macOS dylib fixtures and Windows MSVC selection (`selector.groovy`, VSnnnCOMNTOOLS).
- Generate JNI headers with `javac -h`. From JDK 9 set `jdkIncludePath` from `jdk.include.path` because `${java.home}/../include` points outside the JDK. JDK 10 removed javah. ITs exclude `native:javah`.

## Changes

Keep Maven core below 3.10, Checkstyle below 10 and plexus-xml below 4. Preserve Dependabot fixture exclusions.

Update affected plugin site Markdown alongside code. Match goal Javadoc to index.md, providers and bindings to providers.md, usage.md and lifecycle.md, and EnvFactory classes to envfactory.md. Use Markdown tables and fences. Only the first usage declaration includes `<version><!-- latest release --></version>`. Preserve URLs and update site.xml, README requirements and this guide’s gates as applicable.

Run `mvn package site -pl native-maven-plugin -am` (generic-c needs the test-jar). Inspect `native-maven-plugin/target/site/index.html`. Release Drafter uses PR titles and labels. Squash or rebase.
