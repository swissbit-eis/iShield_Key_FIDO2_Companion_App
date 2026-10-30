# iShield Key FIDO2 Companion

This is a fork of the Authnkey app which supports the iShield Key and has been branded by Swissbit.
The app is a credential provider for Android that supports FIDO2/CTAP2 security keys over NFC and USB and can be used to manage FIDO functionality.
The app still works with all security keys already supported by Authnkey.

## Background

Many NFC security keys, like the iShield Key, don't work properly on Android.
Native CTAP2 over NFC only works with keys that support applet selection using extended encoding, and plenty of keys and smartcards don't.
Those keys are stuck with basic U2F-style tap-to-authenticate, which means no PIN verification and no discoverable credentials (passkeys).

Additionally, Android's FIDO2 support depends on Google Play Services.
iShield Key FIDO2 Companion implements the CTAP2 protocol directly, so full passkey functionality works even on devices without GApps.

## Features

- Passkey creation and authentication over NFC and USB
- PIN verification (CTAP2 clientPin)
- Discoverable credentials
- Multiple account selection
- No Google Play Services required

## Requirements

- Android 14+ (API 34)
- A FIDO2-compatible security key

## Usage

1. Install the app
2. Enable iShield Key FIDO2 Companion in Settings → Passwords & accounts → Passwords, passkeys, and data services
3. When a site or app requests a passkey, select "Security Key" from the credential provider options

In Chrome, the companion app may not appear during passkey registration if no screen lock is configured.

## Security model

Any app can request a passkey for any website. By default, the origin is derived from the requesting app's signing certificate, so websites that properly validate the origin will reject requests from unauthorized apps.

Apps declaring the `CREDENTIAL_MANAGER_SET_ORIGIN` permission, such as web browsers, can specify the origin themselves. Any app can request this permission without explicit user approval.

Android's sign-in sheet shows the requesting app and the website. Check both and only proceed with apps you trust.

## Building

```
./gradlew assembleDebug
```

## License

MIT
