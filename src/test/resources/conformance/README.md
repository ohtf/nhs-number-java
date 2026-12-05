# Shared conformance fixture

`nhs_number_cases.json` is a byte-for-byte copy from [OHTF's Python reference at `36e6a40`](https://github.com/ohtf/nhs-number-py/blob/36e6a40e4b4359454f67b7df0ad16594e6fbf41e/tests/vectors/nhs_number_cases.json). SHA-256: `ba95652701fc79f87f51086bd2088a56294d1dce0b2004a69e84e940560462ad`. The fixture is MIT-licensed; see the upstream notice in [LICENSE](../../../../LICENSE).

`s/test` checks each of the 70 cases against the Java public API. The adapter maps the reference's empty string or `null` to empty Java optionals, without changing the inputs or expected values. The fixture is a test resource only, not part of the shipped JAR. Java-specific checks live in `NhsNumberTest`.

To update, copy the complete file from a reviewed Python commit, update the permalink and hash, review the expected-result diff, and run the suite. Change expectations upstream first.
