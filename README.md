# nhs-number-java

Standardise, validate and classify NHS numbers and Scottish CHI numbers in Java. An OHTF sibling of the [Python](https://github.com/ohtf/nhs-number-py) and [JavaScript](https://github.com/ohtf/nhs-number-js) libraries. Requires Java 17 or later, with no runtime dependencies.

```java
import org.openhealthtechnology.nhsnumber.NhsNumber;
import org.openhealthtechnology.nhsnumber.Region;
import org.openhealthtechnology.nhsnumber.ValidationOptions;

NhsNumber.standardiseFormat("987-654-3210"); // Optional[9876543210]
NhsNumber.regionOf("987 654 3210");          // Optional[SYNTHETIC]
NhsNumber.isValid("987 654 3210", new ValidationOptions(Region.SYNTHETIC, true)); // true
```

Checks Modulus 11, and for Scottish CHI also checks the encoded calendar date and accepts Modulus 10 by default. Region lookup is independent of checksum validity. See the [validation contract](spec/standard.md) for accepted input and the [shared fixture](src/test/resources/conformance/README.md) for conformance evidence.

## Build and use locally

The package is a prototype and is not published to Maven Central. With JDK 17 or newer and Maven 3.9:

```sh
s/test
s/build
```

The JAR is written to `target/nhs-number-java-0.1.0-SNAPSHOT.jar`. To use it as a Maven dependency from another local project, run `mvn install` here, then declare `org.openhealthtechnology:nhs-number-java:0.1.0-SNAPSHOT` in that project.

**A pass does not prove issuance or patient identity.** The library does not look up patients or generate numbers. See [SAFETY.md](SAFETY.md) before considering live use.

## Contributing and licence

Run `s/test` before submitting a change. Code and the shared fixture are [MIT](LICENSE). Project documentation is [CC BY-SA 4.0](LICENSES/CC-BY-SA-4.0.txt). JUnit and Jackson are test dependencies only; Jackson reads the unmodified Python JSON fixture.
