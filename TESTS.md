# Writing tests

Read this before you add, change or review a test.

Every test checks behaviour, an invariant or an explicit contract. A few tests that catch real
regressions are worth more than many that restate the code.

## Before writing a test

1. Which realistic bug makes this test fail?
2. Would an intentional change that keeps the behaviour correct also make it fail?
3. Does another test already cover it?
4. Does the test reach the code it claims to check?

Without a good answer to the first question, do not write the test.

## What a test does

- It runs the real code and asserts an observable result: a return value, the arguments of a command
  line, a file, a resolved artifact, or an exception with its type.
- It computes the expected value independently, from controlled input. It does not repeat the
  algorithm.
- It covers limits, invalid input and failure paths as well as the normal case.
- It mocks only what is outside the code under test, never the code itself.
- It creates only the state it needs, in `@TempDir`, and does not depend on the network, the
  clock, the locale, the time zone or the order of the tests.

A bug fix comes with a test that fails without the fix.

## What not to test

- Getters, setters and constructors on their own, or that an object is not null after `new`.
- Behaviour of the JDK, Maven or another dependency.
- Default values, messages and generated markup, unless they are a contract. Names and defaults of
  mojo parameters, file formats, and documented output are contracts.
- Internal structure: private methods, call order, the class that does the work.
- What a mock was told to return.

## Tests that cannot fail

- A `try` block without `fail`, or a `catch` that accepts any outcome. Use `assertThrows` with the
  specific type.
- An exception that the test's own setup throws before the code under test runs.
- Assertions in a loop or branch that may not run, or in another thread whose failure is lost. Use
  `@EnabledOnOs` or `@EnabledIfEnvironmentVariable` for a test that needs Windows or Visual Studio, so
  that it reports as skipped.
- Only `assertNotNull`, or only the absence of an exception, when there is a result to check.
- An integration test without a verify script whose goal could do nothing and still pass.

Break the production line that the test guards and see the test fail before you rely on it.

## Changing existing tests

- Never delete or weaken a test because it fails. Find the cause first.
- Delete a test only when it cannot catch a regression, or when you can name the test that covers
  the same behaviour. Identical fixtures are not proof: compare the inputs that drive the behaviour.
- Prefer repairing a weak test to deleting it when nothing else covers the behaviour.
- Keep unit and integration tests that fail for different reasons.
- After removing tests, run a mutation test such as PIT before and after. No mutant that was killed
  before may survive.

