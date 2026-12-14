> **Archived.** The Android notes app folded into [sticky-notes](https://github.com/ChaosCodify/sticky-notes).
> Archived on 14 December 2026; the code stays readable.

# Sticky Notes for Android

[![Ko-fi](https://img.shields.io/badge/Ko--fi-Support%20Me-ff5e5b?logo=ko-fi&logoColor=white)](https://ko-fi.com/chaoscodify)

The phone side of my sticky notes. Kotlin and Jetpack Compose, one database on
the phone, no account, no sync, no adverts.

## Download

Grab the APK from [Releases](https://github.com/ChaosCodify/note-taking-apk/releases)
and open it on the phone. Android will ask you to allow installs from your
browser the first time. That warning is normal for an app that is not on the
Play Store.

The current release, `v1.0.0`, is a **debug build**. It runs, but it is slower
and bigger than a release build.

## What it does

- Notes with a colour each.
- Tags, and a search that covers the text and the tags.
- A due date per note, and a reminder that shows as a notification.
- A calendar screen: the notes that fall on the day you tap, plus a button to
  start a new note on that day.
- Draw on a note with your finger, and clear the drawing when you want.
- Text size, font family, light or dark, or let the phone pick the colours.
- Nothing leaves the phone.

## Build

Open the folder in Android Studio, or use Gradle:

```sh
./gradlew assembleDebug     # app/build/outputs/apk/debug/
./gradlew assembleRelease   # signed build, needs the keystore below
```

A signed build needs two files that are **not** in this repository:
`keystore.properties` and the `.jks` keystore it points at. Keep them out of
git. Without them, `assembleDebug` still works and the app installs fine.

## Status

Version 1.1.0 is built and waiting for a test run on a real phone. It is not
released yet. When it passes, the APK goes on a new release tag.

## Licence

This repository has no licence file yet. Ask before you reuse the code.
