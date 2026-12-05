# nhs-number-java

Standardise, validate and classify NHS numbers and Scottish CHI numbers in Java. Requires Java 17 or later and has no runtime dependencies. Part of OHTF's [NHS Number project](https://openhealthtechnology.org/projects/nhs-number/), alongside the [Python](https://github.com/ohtf/nhs-number-py) and [JavaScript](https://github.com/ohtf/nhs-number-js) libraries.

## Quick start

This is a prototype, not yet on Maven Central. With JDK 17 or newer and Maven 3.9, install it into your local Maven repository:

```sh
git clone https://github.com/ohtf/nhs-number-java.git
cd nhs-number-java
mvn install
```

Add this to your project's `<dependencies>`:

```xml
<dependency>
  <groupId>org.openhealthtechnology</groupId>
  <artifactId>nhs-number-java</artifactId>
  <version>0.1.0-SNAPSHOT</version>
</dependency>
```

```java
import org.openhealthtechnology.nhsnumber.NhsNumber;
import org.openhealthtechnology.nhsnumber.Region;
import org.openhealthtechnology.nhsnumber.ValidationOptions;

class Example {
    public static void main(String[] args) {
        String input = "987-654-3210"; // synthetic example
        var options = new ValidationOptions(Region.SYNTHETIC, true);

        System.out.println(NhsNumber.isValid(input, options));               // true
        System.out.println(NhsNumber.standardiseFormat(input).orElseThrow()); // 9876543210
        System.out.println(NhsNumber.regionOf(input).orElseThrow());          // SYNTHETIC
    }
}
```

If you don't use Maven in your application, `mvn package` builds a standalone library JAR at `target/nhs-number-java-0.1.0-SNAPSHOT.jar`. Add it to the classpath. Its automatic module name is `org.openhealthtechnology.nhsnumber`.

## Java API

| Method | What it returns |
| --- | --- |
| `NhsNumber.isValid(input)` | `boolean`. Checks format and Modulus 11. For Scottish CHI, it also checks the encoded calendar date and accepts Modulus 10 as an alternative. |
| `NhsNumber.isValid(input, options)` | `boolean`. Pass `new ValidationOptions(region, checkMod10)` to require a region or disable the alternative CHI checksum. `ValidationOptions.DEFAULT` uses no region constraint and enables Modulus 10 for CHI. |
| `NhsNumber.standardiseFormat(input)` | `Optional<String>`. Ten ASCII digits without separators, or empty if the input is malformed. It does not check validity. |
| `NhsNumber.regionOf(input)` | `Optional<Region>`. Classifies by numeric range without checking the checksum or CHI date. Empty means the input is malformed or outside the known ranges. |
| `NhsNumber.calculateChecksum(identifier)` / `calculateChecksumMod10(identifier)` | `OptionalInt`. Takes the first **nine** ASCII digits. Malformed input returns empty. A Modulus 11 result of `10` means no check digit fits. |
| `NumberRange` | Named inclusive ranges with `start()`, `end()`, `contains(long)` and `region()`. `NumberRange.FULL` has no associated region. |

The first four methods accept `String` or `long`. Prefer strings to preserve leading zeroes and the original spelling; integers are left-padded to ten digits for normalisation and validation. Strings may use compact digits or `3-3-4` groups with consistent single spaces or hyphens. Null strings are unparseable; passing null instead of `ValidationOptions` returns `false`. Use `new ValidationOptions(null, false)` for Modulus 11 only, without a region constraint.

**A pass does not prove issuance or patient identity.** The library does not look up patients or generate numbers. See [SAFETY.md](SAFETY.md) before considering live use.

See the [validation contract](spec/standard.md) and the [shared Python fixture](src/test/resources/conformance/README.md) for the rules and their tests.

## Contributing and licence

Run `s/test` before submitting a change. See [CONTRIBUTING.md](CONTRIBUTING.md). Code and the shared fixture are [MIT](LICENSE). Project documentation is [CC BY-SA 4.0](LICENSES/CC-BY-SA-4.0.txt). JUnit and Jackson are test dependencies only; Jackson reads the unmodified Python JSON fixture.
