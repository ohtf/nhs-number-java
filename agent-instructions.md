# Agent instructions

This is the OHTF Java NHS-family identifier validator. It is not a patient-record or matching system.

## Read first

[README](README.md), [validation contract](spec/standard.md), [fixture](src/test/resources/conformance/README.md), [safety notes](SAFETY.md) and [house style](https://github.com/pacharanero/house-style/blob/main/AGENTS.md).

## Invariants

- Keep validation deterministic, free of I/O and free of runtime dependencies. Keep the Python fixture unchanged and test Java-specific behaviour separately.
- Never include real patient identifiers in code, fixtures, docs or reports. A validation result does not establish issuance or identity.

## Workflow

- Run `s/test`, `s/build`, `reuse lint`, `zizmor --strict-collection .` and `git diff --check` before committing. GitHub CI also exercises JDK 17 and 21. Use conventional commits with DCO sign-off.
- The [OHTF GitHub repository](https://github.com/ohtf/nhs-number-java) starts with the Solo protection baseline on `main`: required CI, no force pushes or deletion, and automatic cleanup of merged PR branches. Reassess the protection tier before accepting regular contributors, publishing packages or recommending live use. Do not push, publish or post without approval.

## Publicity

- Owner: Open Health Technology Foundation contributors.
- Channel: [OHTF NHS Number project page](https://openhealthtechnology.org/projects/nhs-number/), maintained in [ohtf/openhealthtechnology.org-website](https://github.com/ohtf/openhealthtechnology.org-website).
