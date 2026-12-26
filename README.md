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
- **Adjustable side menu.** Choose which entries appear under Settings > Content > Contents of side menu.
- **Its own name, icon and colours.** SafePipe installs next to NewPipe instead of replacing it.

The rest comes from NewPipe, including subscriptions, background play, pop-up player, downloads and local playlists. See the [NewPipe README](doc/README.md) for the full list.

## Set up parental controls

1. Open **Settings > Parental controls**.
2. Turn on **Require parental code for search** and choose a code.
3. To remove the Trending tab from the main screen, go to **Settings > Content > Content of main page**.

## Limits to know about

SafePipe locks search and settings. It does not filter videos.

- Related videos, comments, channels and shared YouTube links still open without the code.
- Anyone who can clear the app's data in Android settings, or reinstall the app, can remove the code.
- There is no way to recover a forgotten code. Clearing the app's data resets it, and also deletes subscriptions, history and playlists.

## Build it

SafePipe needs Android 6 or newer.

1. Clone this repository and open it in [Android Studio](https://developer.android.com/studio).
2. Let Gradle finish syncing.
3. Connect a phone with USB debugging turned on, and press **Run**.

To build from a terminal with JDK 21 and the Android SDK installed:

```
./gradlew assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/`.

SafePipe does not update itself. Install a newer build over the old one, signed with the same key, to keep your data.

## Credits and license

SafePipe is built on [NewPipe](https://github.com/TeamNewPipe/NewPipe) by Team NewPipe and its contributors. It is an independent fork and is not affiliated with or endorsed by NewPipe e.V. or YouTube. Please do not report SafePipe problems to the NewPipe team.

Like NewPipe, SafePipe is free software under the [GNU General Public License v3.0 or later](LICENSE).
