# 101Movies

Lightweight movie and TV browser with an HLS player built in Vanilla TypeScript and CSS, no UI frameworks. Works on phones, desktops, and older Smart TV browsers. A sideload Android TV shell for Xiaomi TV lives in `android-tv/`.

![101Movies Preview](docs/preview.png)

## What it does

* Browse trending titles, yearly rankings, and search via TMDB
* Play HLS streams with keyboard and TV remote navigation (Samsung Tizen 4.0 / Chromium 56 compatible)
* Sync watch history and saved lists across devices with a temporary 4 digit code, no account needed
* Optional fullscreen AI upscaling on desktop (WebGPU / WebGL2)
* No ads, no analytics, no tracking

![101Movies Social Preview](public/og-image.png)

## Run locally

Requires Node.js 20+ and a free [TMDB API key](https://www.themoviedb.org/settings/api).

```bash
npm install
```

Add a `.env` file with your own TMDB key and VOD source JSON:

```env
TMDB_API_KEY=your_tmdb_api_key
VOD_SITES_JSON='[{"id":"example","name":"Server 1","api":"https://example.com/api.php/provide/vod","enabled":true,"tier":3}]'
```

```bash
npm run dev
```

## Xiaomi TV

`android-tv/` is an Android TV app (小米电视 uses Android) that opens this site full screen and maps the remote to the page's existing D-pad controls. It does not bundle the TMDB key or playback sources. The TV loads a server address, defaulting to `https://101movies.pages.dev/`.

The signed sideload package is `android-tv/101Movies-xiaomi-tv.apk`. The keystore in `android-tv/keystore/` is only for installing this app on your own TV. It is not a store signing key.

On the TV:

1. Settings → Account & security (账号与安全), and allow installs from unknown sources (允许安装未知应用 / 外部来源).
2. Copy the apk to a USB drive, open the TV's file manager (文件管理), and install it. It shows up under Apps (我的应用), not necessarily on the PatchWall home row.
3. Or enable network debugging and run `adb connect <TV_IP>:5555` then `adb install -r android-tv/101Movies-xiaomi-tv.apk`.
4. Long-press OK to change the server address. A computer on the same LAN is typically `http://192.168.x.x:3000`. During playback, Menu shows the back button, title, source list, and episode list.

Rebuild after changing the shell:

```bash
cd android-tv
./gradlew :app:assembleRelease
```

`ANDROID_SDK_ROOT` must point at an Android SDK with platform 34. The release apk is written to `app/build/outputs/apk/release/`.

## Disclaimer

This repository contains only the frontend interface and metadata or playback utilities. It does not host, store, or bundle any video files or third party streaming sources. You must provide your own API keys and endpoints to self host.

## License

[MIT](LICENSE)
