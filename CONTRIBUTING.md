# Contributing

For a change to the validation rules, discuss it first in the [Python reference repository](https://github.com/ohtf/nhs-number-py/issues). The shared fixture belongs upstream. Java-specific bugs and API suggestions belong here.

Use JDK 17 or newer and Maven 3.9. Run `s/test` and `s/build`, then open a focused pull request against `main`. Sign off commits with `git commit -s` to certify the [Developer Certificate of Origin](https://developercertificate.org/). Never include a real patient identifier in an issue, example or test; report security issues through [SECURITY.md](SECURITY.md).

The [OHTF contribution policy](https://github.com/ohtf/.github/blob/main/CONTRIBUTING.md) and [code of conduct](https://github.com/ohtf/.github/blob/main/CODE_OF_CONDUCT.md) apply.

## Maven Central releases

1. Review the version in `pom.xml` and the changelog in a release PR. Build from the approved release commit with the OHTF release signing key available to GPG. Ensure its public key is available to [Maven Central's verifier](https://central.sonatype.org/publish/requirements/gpg/).
2. Build the signed bundle locally with `mvn -Pcentral-release -DskipUpload=true clean deploy`. Upload `target/central-publishing/central-bundle.zip` to the [Central Portal](https://central.sonatype.com/publishing/deployments) under `org.openhealthtechnology`. Alternatively, configure a `central` [server in your local Maven settings](https://central.sonatype.org/publish/publish-portal-maven/) using a Portal user token, and omit `-DskipUpload=true` to stage the bundle via Maven.
3. After the deployment is validated, check that it contains the intended coordinates, POM, binary, sources and Javadoc. Approve publication in the Portal, then verify the release resolves from Maven Central in a separate application. Publishing is irreversible; do not approve a test bundle.
