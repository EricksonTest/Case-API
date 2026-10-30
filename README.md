# Case API

Case API is an **API test automation learning project**, written in **Java 21**, for a fictional REST API. It demonstrates positive and negative API tests and polling for data that becomes available after a short delay.

| Area | Technology |
| --- | --- |
| Language | Java 21 |
| Test framework and HTML reports | Serenity BDD |
| HTTP requests and response assertions | REST Assured |
| Test execution | JUnit Jupiter |
| Build and dependency management | Maven, included through the Maven Wrapper |
| Local API fixture | Java HTTP server, in-memory records and Jackson for JSON |

The fictional API creates a case immediately, then makes it available for retrieval shortly afterwards.

The tests check case creation, bounded waiting for retrieval and rejection of an invalid reference. The polling helper includes detailed comments explaining Java terms such as `static`, `Response` and `long`, along with each calculation and decision.

## Run the tests

Install **JDK 21** and check that `java -version` and `JAVA_HOME` point to it. Maven is included through the wrapper; the first run downloads its public dependencies.

```sh
./mvnw verify
```

On Windows, use `mvnw.cmd verify` in Command Prompt or `.\mvnw.cmd verify` in PowerShell.

Each test starts and stops its own API on a free local port. No separate server, database, Docker or real credentials are required.

Open `target/site/serenity/index.html` for the Serenity report. Generated reports and build output stay local.

To exercise the maximum supported visibility delay:

```sh
./mvnw -Ddemo.visibility.delay.ms=3000 verify
```

## Where to look

- [CreateCaseIT.java](src/test/java/io/raditc/interview/CreateCaseIT.java): creation, retrieval and invalid-reference tests.
- [CasePolling.java](src/test/java/io/raditc/interview/helpers/CasePolling.java): polling with explanations of the Java syntax and timing calculations.
- [create-case.feature](src/test/resources/features/create-case.feature): a design scenario, without a Cucumber runner.
- [IMPLEMENTATION-NOTES.md](IMPLEMENTATION-NOTES.md): testing decisions, timing limits and further coverage ideas.
- [BRIEF.md](BRIEF.md): the original exercise requirements, with run commands adapted to this standalone project.

Adapted from the automation track of [Rich-RADITC/engineering-interview-exercises](https://github.com/Rich-RADITC/engineering-interview-exercises). All API data and authentication are fictional teaching fixtures.
