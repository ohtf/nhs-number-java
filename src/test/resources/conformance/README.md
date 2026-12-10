# Shared conformance fixture

`nhs_number_cases.json` is a byte-for-byte copy from [OHTF's Python reference at `97d6500`](https://github.com/ohtf/nhs-number-py/blob/97d650089c3ba8de09c0f89a9869dc2799e748e0/tests/vectors/nhs_number_cases.json). SHA-256: `b84900b004699d10b23afbd009fd6b88555081a132e608020b452a9b426bcf64`. The fixture is MIT-licensed; see the upstream notice in [LICENSE](../../../../LICENSE).

`s/test` checks all 73 cases against the Java public API, including rejection of full-width and Arabic-Indic digits. The adapter maps the reference's empty string or `null` to empty Java optionals, without changing the inputs or expected values. The fixture is a test resource only, not part of the shipped JAR. Java-specific checks live in `NhsNumberTest`.

To update, copy the complete file from a reviewed Python commit, update the permalink and hash, review the expected-result diff, and run the suite. Change expectations upstream first.
