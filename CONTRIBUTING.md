# Contributing

For a change to the validation rules, discuss it first in the [Python reference repository](https://github.com/ohtf/nhs-number-py/issues). The shared fixture belongs upstream. Java-specific bugs and API suggestions belong here.

Use JDK 17 or newer and Maven 3.9. Run `s/test` and `s/build`, then open a focused pull request against `main`. Sign off commits with `git commit -s` to certify the [Developer Certificate of Origin](https://developercertificate.org/). Never include a real patient identifier in an issue, example or test; report security issues through [SECURITY.md](SECURITY.md).

The [OHTF contribution policy](https://github.com/ohtf/.github/blob/main/CONTRIBUTING.md) and [code of conduct](https://github.com/ohtf/.github/blob/main/CODE_OF_CONDUCT.md) apply.

## Maven Central releases

1. Review the version in `pom.xml` and the changelog in a release PR. Merge after the required Java 17 and 21 checks pass.
2. Run [Stage Maven Central release](https://github.com/ohtf/nhs-number-java/actions/workflows/maven-central.yml) from `main` with the version in `pom.xml`. Approve the `maven-central` environment job. It builds, signs and uploads the bundle for validation, with automatic publishing disabled. Check the Portal for an existing deployment for that version before retrying a failed run.
3. After validation, check the deployment in the [Central Portal](https://central.sonatype.com/publishing/deployments). It should contain the expected POM, binary, sources and Javadoc under `org.openhealthtechnology`. Approve publication there, then verify that the release resolves from Maven Central in a separate application. Publishing is irreversible.

To check CI signing after setting or rotating the signing secrets, run the workflow with `dry_run` enabled and the current version in `pom.xml`. This works for a version already in Central. The protected job builds and signs the bundle on the runner without using a Portal token or uploading anything.

### Recover publishing access

- Keep a passphrase-protected GPG secret-key export and its revocation certificate in restricted off-machine storage, such as the OHTF Bitwarden vault or an encrypted offline backup. Keep the passphrase separately. Confirm the export can be imported into a fresh GPG keyring and used to sign a test file. Check that another authorised maintainer can recover the namespace if the primary Portal account is lost.
- GitHub Actions secrets cannot be read back. The `maven-central` environment needs `MAVEN_GPG_PRIVATE_KEY`, `MAVEN_GPG_PASSPHRASE`, `CENTRAL_USERNAME` and `CENTRAL_PASSWORD` as secrets, and `MAVEN_GPG_FINGERPRINT` as a variable. Restore the signing secrets from the backup and issue a new [Central Portal token](https://central.sonatype.org/publish/generate-portal-token/) if the old one is unavailable. Replace the CI secrets before revoking the old token. Only the public signing key goes to [Central's keyserver](https://central.sonatype.org/publish/requirements/gpg/).
- For local recovery, import the release key into GPG and configure a `central` server in your [Maven settings](https://central.sonatype.org/publish/publish-portal-maven/). On the approved release commit, run `mvn -Pcentral-release -DskipUpload=true -Dgpg.keyname=PUBLIC_FINGERPRINT clean deploy` to build `target/central-publishing/central-bundle.zip` without uploading it.
