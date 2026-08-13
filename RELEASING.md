# Releasing maxclicks-java to Maven Central

The build is configured to produce a Central-acceptable artifact: the POM carries `name`,
`description`, `url`, `licenses`, `developers`, and `scm`; `withJavadocJar()` and
`withSourcesJar()` produce the required companion jars; the `signing` plugin attaches
detached `.asc` signatures; and a `central` repository gives the project a real publish
target.

Nothing secret is committed. Every credential below is read at build time from a Gradle
property or an environment variable, and the build fails loudly if one is missing.

## What the owner must supply

### 1. Namespace verification for `ai.maxclicks`

Central will not accept a coordinate whose namespace you have not proven you control.
In the Central Portal (<https://central.sonatype.com>), register the `ai.maxclicks`
namespace and complete the DNS TXT verification against `maxclicks.ai`. This is a one-off
and is not something this repository can do.

### 2. A GPG signing key

Central rejects unsigned artifacts. Generate a key **outside this repository**, publish
its public half to a keyserver (`keys.openpgp.org`), and keep the private half in a
secret store. Do not commit it, and do not put it in `gradle.properties` inside the repo.

The build reads the key from either:

| Gradle property   | Environment variable      | Value                                          |
| ----------------- | ------------------------- | ---------------------------------------------- |
| `signingKey`      | `MAVEN_GPG_PRIVATE_KEY`   | ASCII-armored private key (the whole block)    |
| `signingPassword` | `MAVEN_GPG_PASSPHRASE`    | Passphrase for that key, if it has one         |

If neither is set, the standard Gradle `signing.keyId` / `signing.password` /
`signing.secretKeyRingFile` properties in `~/.gradle/gradle.properties` also work.

### 3. A Central Portal publishing token

Generate a user token in the Central Portal ("View Account" -> "Generate User Token").
The token username and password are read from:

| Gradle property   | Environment variable       |
| ----------------- | -------------------------- |
| `centralUsername` | `MAVEN_CENTRAL_USERNAME`   |
| `centralPassword` | `MAVEN_CENTRAL_PASSWORD`   |

Put these in `~/.gradle/gradle.properties` (outside the repo) or export them in CI.

## Release steps

1. Decide the version and set it in `build.gradle` (`version = '...'`) and in the README's
   installation snippets. Version choice is a release decision and is deliberately not
   automated here.
2. Verify the build is green:
   ```bash
   gradle build
   ```
3. Inspect the POM that will be uploaded:
   ```bash
   gradle generatePomFileForMavenPublication
   cat build/publications/maven/pom-default.xml
   ```
4. Optionally smoke-test the artifact against a local consumer (this path does not require
   a signing key):
   ```bash
   gradle publishToMavenLocal
   ```
5. Commit and tag.
6. Upload to the Central staging repository:
   ```bash
   gradle publishMavenPublicationToCentralRepository
   ```
   A release version goes to the OSSRH Staging API; a `-SNAPSHOT` version goes to the
   Central snapshots repository instead. The upload will refuse to run without a
   configured signatory.
7. Log into the Central Portal, review the staged deployment, and publish it. Availability
   on `repo1.maven.org` follows within a few hours.

## Notes

- `gradle build` never requires a signing key: signing is only mandatory for the Central
  upload (`required` is scoped to `*ToCentralRepository` tasks).
- Central rejects a re-upload of a version that already exists. A bad release needs a new
  version, not a replacement.
