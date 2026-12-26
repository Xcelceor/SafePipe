<p align="center"><img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" width="120" alt="SafePipe icon"></p>
<h1 align="center">SafePipe</h1>
<p align="center">A fork of <a href="https://github.com/TeamNewPipe/NewPipe">NewPipe</a> for Android with parental safety in mind.</p>

SafePipe is a YouTube app for Android that needs no Google account. It lets a parent put search and settings behind a code, and leaves out the trending menu entries and other services that NewPipe offers.

## What SafePipe changes

- **Search lock.** Search can require a parental code. Entering the code unlocks search for 30 minutes.
- **Settings lock.** Once a parental code is set, opening Settings requires it.
- **Code protection.** The code is 4 to 12 digits and is stored as a salted hash. After 5 wrong tries, code entry pauses for 60 seconds.
- **YouTube only.** SoundCloud, PeerTube, Bandcamp and media.ccc.de are not available, and their links are not opened.
- **No trending entries in the side menu.** Trending, Live, trending music, gaming, movies and podcasts are removed.
- **No trending tab on the main screen by default.** The app opens on What's New, Subscriptions and Bookmarked Playlists. A parent can add a trending tab back under Settings > Content > Content of main page.
- **Adjustable side menu.** Choose which entries appear under Settings > Content > Contents of side menu.
- **Its own name, icon and colours.** SafePipe installs next to NewPipe instead of replacing it.

The rest comes from NewPipe, including subscriptions, background play, pop-up player, downloads and local playlists. See the [NewPipe README](doc/README.md) for the full list.

## Screenshots

| Side menu without trending entries | Parental controls | Search asks for the code |
| :---: | :---: | :---: |
| <img src="doc/screenshots/side-menu.png" width="240" alt="Side menu without trending entries"> | <img src="doc/screenshots/parental-controls.png" width="240" alt="Parental controls"> | <img src="doc/screenshots/search-lock.png" width="240" alt="Search asks for the code"> |
| **Settings asks for the code** | **Choose the side menu entries** | **Watching a video** |
| <img src="doc/screenshots/settings-lock.png" width="240" alt="Settings asks for the code"> | <img src="doc/screenshots/side-menu-contents.png" width="240" alt="Choose the side menu entries"> | <img src="doc/screenshots/video.png" width="240" alt="Watching a video"> |

The video shown is [Big Buck Bunny](https://peach.blender.org/) by the Blender Foundation, licensed under CC BY 3.0.

## Install

1. On your Android phone (Android 6 or newer), download the APK from the [latest release](https://github.com/Xcelceor/SafePipe/releases/latest).
2. Open it. If Android asks, allow your browser to install apps.

SafePipe does not update itself. To update, install a newer APK from the same page over the old one. This keeps your data.

## Set up parental controls

1. Open **Settings > Parental controls**.
2. Turn on **Require parental code for search** and choose a code.

## Limits to know about

SafePipe locks search and settings. It does not filter videos.

- Related videos, comments, channels and shared YouTube links still open without the code.
- Anyone who can clear the app's data in Android settings, or reinstall the app, can remove the code.
- There is no way to recover a forgotten code. Clearing the app's data resets it, and also deletes subscriptions, history and playlists.

## Build it

1. Clone this repository and open it in [Android Studio](https://developer.android.com/studio).
2. Let Gradle finish syncing.
3. Connect a phone with USB debugging turned on, and press **Run**.

To build from a terminal with JDK 21 and the Android SDK installed:

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

An APK you build yourself is signed with a different key, so it cannot update one from the releases page.

## Credits and license

SafePipe is built on [NewPipe](https://github.com/TeamNewPipe/NewPipe) by Team NewPipe and its contributors. It is an independent fork and is not affiliated with or endorsed by NewPipe e.V. or YouTube. Please do not report SafePipe problems to the NewPipe team.

Like NewPipe, SafePipe is free software under the [GNU General Public License v3.0 or later](LICENSE).
