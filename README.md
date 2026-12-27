# SabkaVote (Android)

Har page pe vote. **Har voter ka apna page automatically!**

A native Android social voting app built with **Kotlin**, **Jetpack Compose (Material 3)**, **Firebase Auth (Credential Manager Google Sign-In)**, and **OkHttp**, connected to the live SabkaVote cloud backend.

## Installable APK
- **Direct Download**: [Download SabkaVote-1.0.0.apk](https://github.com/biswaranjanpati/sabkavote-android/raw/main/releases/SabkaVote-1.0.0.apk)
- File: `releases/SabkaVote-1.0.0.apk` (Signed Release APK, APK Signature Scheme v2)
- Package: `com.sabkavote.app`
- Min SDK: `26` (Android 8.0 Oreo)
- Target SDK: `35` (Android 15)

## Features
- **Har page pe Pasand / Na Pasand vote**: Vote on any topic, creator, idea, meme, food, city, or voter page with live tug-of-war sentiment bar and net score.
- **Automatic Voter Page Creation**: Cast your first vote on any page and **your own public votable page (`@handle`) is created automatically** — with a celebratory popup and origin link! Other users can immediately discover and vote on your page too.
- **Built to grow to crores**: Deterministic document IDs (`p_<handle>` for creator pages, `u_<uid>` for auto-voter pages, `<pageId>_<uid>` for atomic votes), Indian compact number formatting (`K` / `L` / `Cr`), and transactional server-side updates.
- **Discovery & Sharing**: Filter tabs (`Sab Pages`, `Creator`, `Auto-Voter`, `Mere Pages`), search by title/`@handle`, sort (`Top Score`, `Most Voted`, `Takkar`, `Naye Pages`), category chips, Page Detail dialog showing auto-voter pages spawned from each page, and Android Share Sheet integration (`ACTION_SEND`).
- **Owner Controls**: Create new pages, edit your own pages (including customizing your auto-created voter page bio/color), and delete pages you own.
- **Material 3 Light & Dark Theme**: Clean saffron, emerald, rose, and indigo palette adapting automatically to system theme.

## Installing on Your Samsung / Android Phone
1. Download `SabkaVote-1.0.0.apk` to your phone.
2. Open **My Files** → **Downloads** and tap `SabkaVote-1.0.0.apk`.
3. If prompted, enable **Install unknown apps** for **My Files** (or your browser).
4. If Samsung **Auto Blocker** is turned on (`Settings → Security and privacy → Auto Blocker`), temporarily turn it off to install the sideloaded APK (you can turn it back on right after installation).
5. Open **SabkaVote**! You can browse, search, and explore pages right away, and tap **Sign in** (or any vote button) to sign in with Google and get your auto-created voter page.

## Live Web Companion
Every shared page link opens cleanly in a browser too:
- https://sabkavote-48703994684.asia-southeast1.run.app

## Rebuilding from Source
Open this folder in **Android Studio**, or build from CLI:
```bash
SABKAVOTE_STORE_PASSWORD="<your-store-pass>" \
SABKAVOTE_KEY_ALIAS="sabkavote" \
SABKAVOTE_KEY_PASSWORD="<your-key-pass>" \
gradle assembleRelease --no-daemon
```
Output APK: `app/build/outputs/apk/release/app-release.apk`
