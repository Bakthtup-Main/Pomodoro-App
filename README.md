# Pomodoro App

A simple, ad-free focus app with a focus timer and a break timer.

**Download for Android:** [Pomodoro-App.apk](https://github.com/Bakthtup-Main/Pomodoro-App/raw/main/Pomodoro-App.apk) (Android 7 or newer)

**Or open it in a browser:** https://bakthtup-main.github.io/Pomodoro-App/

## What it does

You choose how long to work and how long to rest. The app counts down your focus time, switches to your break, then starts focus again. It keeps going until you press **Stop**.

This is based on the [Pomodoro Technique](https://en.wikipedia.org/wiki/Pomodoro_Technique): work in focused blocks with short breaks between them.

## Features

- Separate **Focus** and **Break** timers, each set with scroll wheels for hours, minutes and seconds
- Starts at 25 minutes of focus and 5 minutes of break
- Automatic switching between focus and break, with a round counter
- **Pause**, **Resume** and **Stop**
- A sound and vibration when the timer switches (vibration needs a device that supports it)
- **30 color themes** in a popup menu at the bottom, grouped into sections:
  - **Classic:** Purple, Blue, Cyan, Teal, Green, Yellow, Orange, Red, Black & white
  - **Popular:** Dracula, Nord, Catppuccin, Tokyo Night, Cosmic
  - **Nature:** Ocean, Sunset, Sunrise, Forest, Olive
  - **Soft & warm:** Pink, Fuchsia, Cherry red, Coffee, Sepia, Beige
  - **Wood:** Cherry wood, Spruce wood, Hickory wood
  - **Seasonal:** Christmas, Snowy
- **Dark mode** switch below it, with a dark version of every theme
- Remembers your timer lengths, theme and dark mode
- The Android app is fully offline from the first launch and has no internet permission
- The browser version works offline after you have opened it once

## How to use it

1. Scroll the **Focus** wheels to set your work time.
2. Scroll the **Break** wheels to set your rest time.
3. Press **Start**.
4. Press **Pause** to take a moment, or **Stop** to go back and change the times.

Both timers need to be longer than 0 seconds before you can start.

## Install the Android app

1. Download [Pomodoro-App.apk](https://github.com/Bakthtup-Main/Pomodoro-App/raw/main/Pomodoro-App.apk).
2. Open the downloaded file. If Android asks, allow your browser or file manager to **install unknown apps**.
3. Tap **Install**. You may see a warning because the app does not come from the Play Store.

The app then shows up in your app drawer with all your other apps. To update it, download the newer file and install it over the old one. Your times are kept.

## Alerts in the background

The Android app sends a notification when a focus or break phase ends, even if the screen is off or you are in another app. Allow notifications when it asks, the first time you press **Start**. **Pause** or **Stop** turns the alerts off.

Some Android versions, including Xiaomi's, can stop apps in the background. If alerts do not arrive:

- In the app's settings, allow **Autostart** (also called background autostart).
- Set the battery saver for Pomodoro to **No restrictions**.
- Check that notifications are allowed for Pomodoro.

Restarting the device clears pending alerts until you open the app again.

## Good to know

- The browser version has no background notifications. Its alert may only play when you come back to it.
- The app keeps your screen on while a timer is running and the app is open. In the browser version, not every browser supports this.

## Privacy

No ads, no accounts and no tracking. Your settings are saved only on your own device.

## For developers

The timer is plain HTML, CSS and JavaScript, with no libraries. The Android app is a small Java wrapper that shows the same page from inside the APK.

| File | What it is |
| --- | --- |
| `index.html` | The whole app: layout, styles and timer logic |
| `manifest.webmanifest` | Name, colours and icons used when installing |
| `sw.js` | Service worker for offline use and updates |
| `icon-bw-*.png` | Web app icons |
| `android/` | The Android wrapper and its build script (`android/build.sh`) |
| `Pomodoro-App.apk` | The built Android app |

To build the APK, see the comments at the top of `android/build.sh`. It needs a signing key, which is not kept in this repository. After changing `index.html`, rebuild with a higher `VERSION_CODE`.

To run the web version on your computer:

```sh
python3 -m http.server 8000
```

Then open http://localhost:8000.
