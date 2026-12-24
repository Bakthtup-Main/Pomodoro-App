# Pomodoro App

A simple, ad-free focus app with a focus timer and a break timer.

**Open the app:** https://bakthtup-main.github.io/Pomodoro-App/

## What it does

You choose how long to work and how long to rest. The app counts down your focus time, switches to your break, then starts focus again. It keeps going until you press **Stop**.

This is based on the [Pomodoro Technique](https://en.wikipedia.org/wiki/Pomodoro_Technique): work in focused blocks with short breaks between them.

## Features

- Separate **Focus** and **Break** timers, each set with scroll wheels for hours, minutes and seconds
- Starts at 25 minutes of focus and 5 minutes of break
- Automatic switching between focus and break, with a round counter
- **Pause**, **Resume** and **Stop**
- A sound and vibration when the timer switches (vibration needs a device that supports it)
- **Dark mode** switch at the bottom of the screen
- Remembers your timer lengths and theme
- Works offline after you have opened it once
- Can be installed to your home screen like an app

## How to use it

1. Scroll the **Focus** wheels to set your work time.
2. Scroll the **Break** wheels to set your rest time.
3. Press **Start**.
4. Press **Pause** to take a moment, or **Stop** to go back and change the times.

Both timers need to be longer than 0 seconds before you can start.

## Install it on Android

1. Open the [app](https://bakthtup-main.github.io/Pomodoro-App/) in Chrome.
2. Tap the menu (**⋮**).
3. Tap **Install app** or **Add to Home screen**.

If it says "installing" but never appears, check that Chrome is allowed to add home screen shortcuts in your device settings, and that Chrome and Google Play services are up to date.

To get a new version, open the app while online, close it fully, then open it again.

## Good to know

- If your device pauses the app while the screen is off, the alert may only play when you come back to it. The app then catches up to the correct focus or break phase.
- The app asks to keep your screen on while a timer is running. Not every browser supports this.

## Privacy

No ads, no accounts and no tracking. Your settings are saved only on your own device.

## For developers

The app is plain HTML, CSS and JavaScript, with no libraries and no build step.

| File | What it is |
| --- | --- |
| `index.html` | The whole app: layout, styles and timer logic |
| `manifest.webmanifest` | Name, colours and icons used when installing |
| `sw.js` | Service worker for offline use and updates |
| `icon-bw-*.png` | App icons |

To run it on your computer:

```sh
python3 -m http.server 8000
```

Then open http://localhost:8000.
