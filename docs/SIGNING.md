# Signing and release checklist

This document describes how to sign the desktop and Android release files. Never
commit certificates, private keys, tokens, passwords or signed release artifacts
to the repository. The local release APK folder and common signing formats are
listed in `.gitignore`.

## Android

Android uses a self-signed app-signing key. The release APK for 1.0.0 was built
and signed with the SOJO.se release key (APK Signature Scheme v2):

```powershell
apksigner verify --verbose --print-certs composeApp\release\composeApp-release.apk
```

Keep the keystore and its passwords outside the repository. If the release is
built locally, sign the APK before attaching it to a GitHub release and update
`SHA256SUMS.txt`.

## Windows (Authenticode)

Windows trusts code signed by a certificate issued by a trusted certificate
authority (CA). A self-signed certificate can be used for local testing, but
users will still see an unknown publisher warning.

1. Obtain a Windows code-signing certificate (OV or EV) from a trusted CA, or
   use a cloud signing service such as Azure Trusted Signing. The private key
   must stay on a hardware token/HSM or in the signing service.
2. Install the Windows SDK and locate `signtool.exe`.
3. Sign the installer, the application executable and the executable inside the
   portable zip with a trusted timestamp:

```powershell
$thumbprint = "<CERTIFICATE_THUMBPRINT>"
$timestamp = "http://timestamp.digicert.com"

signtool sign /fd SHA256 /td SHA256 /tr $timestamp /sha1 $thumbprint `
  composeApp\build\compose\binaries\main\msi\Kubikora-1.0.0.msi

signtool sign /fd SHA256 /td SHA256 /tr $timestamp /sha1 $thumbprint `
  composeApp\build\compose\binaries\main\app\Kubikora\Kubikora.exe

signtool sign /fd SHA256 /td SHA256 /tr $timestamp /sha1 $thumbprint `
  composeApp\build\compose\binaries\main\exe\Kubikora-1.0.0.exe
```

If the portable zip is produced manually, sign `Kubikora.exe` before zipping
`Kubikora`. When producing an MSI, make sure the `Kubikora.exe` embedded in the
application image is signed as well, not only the MSI wrapper. The `.exe`
installer target is optional; only sign it if that package is built.

4. Verify the signatures and check the publisher:

```powershell
signtool verify /pa /v composeApp\build\compose\binaries\main\msi\Kubikora-1.0.0.msi
Get-AuthenticodeSignature composeApp\build\compose\binaries\main\app\Kubikora\Kubikora.exe
```

An EV certificate generally gives immediate SmartScreen reputation; an OV
certificate builds reputation over time. Sign every new release with the same
identity and a timestamp.

## macOS (Developer ID and notarization)

Publishing outside the Mac App Store requires an Apple Developer Program
membership, a **Developer ID Application** certificate, signing with hardened
runtime, and Apple notarization. Run these steps on macOS with Xcode command
line tools and JDK 17 or newer.

The Gradle build reads signing and notarization settings from environment
variables; no credentials or Team ID are stored in the repository:

| Variable | Value |
| --- | --- |
| `KUBIKORA_MACOS_SIGNING_IDENTITY` | Signing identity, for example `Developer ID Application: Your Name (TEAMID)` |
| `KUBIKORA_NOTARIZATION_APPLE_ID` | Apple ID used for notarization |
| `KUBIKORA_NOTARIZATION_PASSWORD` | App-specific password for the Apple ID |
| `KUBIKORA_NOTARIZATION_TEAM_ID` | Apple Developer Team ID |

Create the app-specific password in your Apple ID account settings. Do not use
your normal Apple ID password.

Signing is enabled when `KUBIKORA_MACOS_SIGNING_IDENTITY` is set. Notarization
settings are used by the `notarizeDmg` task when all three notarization
variables are set.

```bash
export KUBIKORA_MACOS_SIGNING_IDENTITY="Developer ID Application: Your Name (TEAMID)"
export KUBIKORA_NOTARIZATION_APPLE_ID="you@example.com"
export KUBIKORA_NOTARIZATION_PASSWORD="xxxx-xxxx-xxxx-xxxx"
export KUBIKORA_NOTARIZATION_TEAM_ID="TEAMID"

./gradlew :composeApp:notarizeDmg
```

`notarizeDmg` builds the DMG, signs the app bundle with hardened runtime, submits
the DMG to Apple's notary service, waits for the result and staples the ticket.
To build only a signed DMG without notarization, run
`./gradlew :composeApp:packageDmg` with the signing identity set.

Verify the result on macOS:

```bash
spctl -a -vv --type open Kubikora.app
xcrun stapler validate Kubikora-1.0.0.dmg
codesign --verify --deep --strict --verbose=2 Kubikora.app
```

The certificate and private key must be in the login Keychain (or the keychain
selected by Xcode). If multiple certificates match the identity, specify the
keychain in Xcode or use a unique identity. The Mac build must be created on
macOS; signing and notarization cannot be done from Windows or Linux.

## For iOS builds

The Xcode project does not store a development team. Set your Team in Xcode
under **Signing & Capabilities** as described in the README, or override it on
the command line:

```bash
xcodebuild -project iosApp/iosApp.xcodeproj -scheme Kubikora \
  DEVELOPMENT_TEAM=TEAMID build
```

Do not commit changes to `DEVELOPMENT_TEAM` in `project.pbxproj`.

## Publishing a release

1. Build the packages for the current OS (Windows on Windows, macOS on macOS,
   Linux on Linux).
2. Sign the packages as described above.
3. Verify the signatures and run the shared tests:
   ```bash
   ./gradlew :composeApp:jvmTest
   ```
4. Upload the files to the GitHub release and refresh `SHA256SUMS.txt`.
5. Update the release notes to mention whether packages are signed and
   notarized.
