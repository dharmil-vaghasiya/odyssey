package com.example.odyssey;

/**
 * Tiny entry point so {@code mvn package} can produce a runnable JAR.
 *
 * <p>Odyssey is a <em>test</em> framework — the real action lives under
 * {@code src/test}. This banner just points newcomers at the commands that matter.
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) {
        System.out.println("""
                ┌──────────────────────────────────────────────────────────────┐
                │  Odyssey — reference API test-automation framework             │
                │  Journey → Steps → Client, on REST Assured + TestNG + Allure   │
                ├──────────────────────────────────────────────────────────────┤
                │  Run the sample suites:                                        │
                │    make journey         run every end-to-end journey           │
                │    make smoke           run the smoke suite                    │
                │    make regression      run the regression suite               │
                │    make j01             run a single journey by id             │
                │    make report          open the Allure HTML report           │
                │                                                                │
                │  Or with Maven directly:                                       │
                │    mvn test -Denv=staging                                      │
                └──────────────────────────────────────────────────────────────┘
                """);
    }
}
