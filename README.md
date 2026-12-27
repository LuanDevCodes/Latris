<h1 align="center">
  <img src="assets/latris.png" width="40" valign="middle" alt="Latris icon">
  Latris - Turn on the flashlight the easy way
</h1>

<p align="center">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-GPLv3-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNMyAxaDEzdjlsLTcgN3Y2SDN6TTYgNXYyaDdWNXpNNiA5djJoNVY5eiIvPjxwYXRoIGZpbGw9IiNmZmYiIGQ9Ik0xMSAxOGw4LTggNCA0LTggOC01IDF6Ii8%2BPC9zdmc%2B" alt="License: GPLv3"></a>
  <img src="https://img.shields.io/badge/Version-v2.0-brightgreen?logo=git&logoColor=white" alt="Version: v2.0">
  <img src="https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white" alt="Android 8 or newer">
  <img src="https://img.shields.io/badge/Java-no%20Gradle-E76F00?logo=openjdk&logoColor=white" alt="Java without Gradle">
  <img src="https://img.shields.io/badge/Root-not%20needed-blue?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0ibm9uZSIgc3Ryb2tlPSIjZmZmIiBzdHJva2Utd2lkdGg9IjMiIGQ9Ik03IDExVjdhNSA1IDAgMCAxIDEwIDB2NCIvPjxwYXRoIGZpbGw9IiNmZmYiIGZpbGwtcnVsZT0iZXZlbm9kZCIgZD0iTTMgMTBoMTh2MTNIM3pNMTAuNSAxNHY1aDN2LTV6Ii8%2BPC9zdmc%2B" alt="Root is not needed">
  <img src="https://img.shields.io/badge/Tested%20on-Galaxy%20M62-8A63D2?logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZpZXdCb3g9IjAgMCAyNCAyNCI%2BPHBhdGggZmlsbD0iI2ZmZiIgZmlsbC1ydWxlPSJldmVub2RkIiBkPSJNNyAwaDEwYTIgMiAwIDAgMSAyIDJ2MjBhMiAyIDAgMCAxLTIgMkg3YTIgMiAwIDAgMS0yLTJWMmEyIDIgMCAwIDEgMi0yek03LjUgNHYxNGg5VjR6TTEwLjUgMjB2Mmgzdi0yeiIvPjwvc3ZnPg%3D%3D" alt="Tested on the Galaxy M62">
</p>

<p align="center">
  <sub>English &nbsp;|&nbsp; <a href="README_Translates/README_portuguese.md">Português (Brasil)</a></sub>
</p>

<p align="center">
  <img src="assets/haja_luz.png" width="240" alt="A wizard on horseback raising a staff that glows in the dark">
  &nbsp;
  <img src="assets/latris_en.gif" width="240" alt="Latris being turned on and adjusted. Then, with the screen off, two shakes turn the flashlight on and two more turn it off">
  <br>
  <sub><i>Let there be light</i></sub>
</p>

## = Project Description
Motorola phones turn on the flashlight when you shake them twice. Latris brings a similar feature to other Android phones, without root. It was made and calibrated on a Samsung Galaxy M62.

A service stays in the background, notices the gesture and turns the flashlight on or off, even with the screen off. A single, simple screen lets you turn Latris on and off and adjust it. The project was born from a personal wish and is also a way of studying Java and Android.

## § Features
- **Double shake**: shake the phone sideways twice, firmly. Repeat to turn it off.
- **Works with the screen off**: the movement itself wakes the app.
- **You are in control**: tap the lamp on the screen to turn Latris on or off. Your choice is kept even after the phone restarts.
- **Vibration in three levels**: light, medium or strong, even in silent mode (but not if Do Not Disturb blocks alarms). You can also turn it off.
- **Starts again by itself**: if Latris is on, it comes back after the phone restarts, once you unlock it for the first time. Once a day, around 09:00, it also silently checks whether Android has stopped it.
- **Not intrusive**: it sends no alerts and does not ask for access to the internet, the camera, your files, your location or notifications.
- **English and Portuguese**: it follows the language of the phone.

## ❏ The Screen
| What it says | What it means |
|---|---|
| **Off** | Latris is off. Tap the lamp to turn it on |
| **Running** | Everything is fine. The beam of light is blue |
| **May stop** | Android may stop Latris to save battery. The light turns yellow until you allow unrestricted use |
| **Screen on only** | The phone has no sensor that can wake it, so the gesture only works while the screen is on, even if locked |
| **Not supported** | The phone has no flash or no motion sensor |

If the motion sensor has no memory of its own, **Running** also warns that, with the screen off, you may have to repeat the gesture.

## ° How It Works
1. **Rest**: the processor sleeps, and the accelerometer stores the readings in its own memory.
2. **Wake-up**: the "pick up" and "tilt" sensors wake the app when there is movement.
3. **Reading**: for 3 seconds, the app reads what was stored, including what happened before it woke up.
4. **Decision**: the detector looks only at the X axis (the short side of the screen) and searches for the back-and-forth movement.

The gesture is accepted when the force hits **4 alternating sides**, with at least **28 m/s²** on each side and no more than **0.65 s** from the first to the last. These values were calibrated with gestures recorded on the phone, and they are at the top of `Detector.java`.

## ▪ Project Structure
| Path | Responsibility |
|---|---|
| `app/AndroidManifest.xml` | The app's ID card, with its name, permissions and services |
| `app/src/.../Detector.java` | Decides whether the movement is the gesture. Does not depend on Android |
| `app/src/.../Watcher.java` | The service: sensors, flashlight, vibration and log |
| `app/src/.../WakeReceiver.java` | If Latris is on, restarts the service when the phone starts and at 09:00 |
| `app/src/.../SettingsProvider.java` | Keeps your choices and finds out what the phone has |
| `app/src/.../MainActivity.java` | Shows the screen and connects it to Android |
| `app/screen/` | The screen itself, in HTML, CSS and JavaScript |
| `app/res/` | Icons, colors, and the notification text in English and Portuguese |
| `assets/` | Images used in this README |
| `scripts/` | Build, sign and install the app, and view the log |
| `tools/common.sh` | Functions used by the scripts |
| `config.sh` | Names and paths used by the scripts |

## + How to Build and Install

Follow the steps in order. After downloading the project, run everything from inside its folder.

### Where it works
| System | Status |
|---|---|
| **CachyOS** (Arch-based), Java 21 | [✓] Tested |
| Arch, Ubuntu 22.04+, Linux Mint 21+, Debian 13, Fedora 44, openSUSE | Should work, but has not been tested (I use the distribution above) |
| Alpine Linux and PCs with ARM processors | [✗] Does not work, because Google's tools do not run on them |
| Windows and macOS | [✗] The scripts were made only for Linux |

### Install the programs
You need Java (JDK), ADB, `git`, `curl` and `unzip`. Run only the command for your distribution:

**Arch, CachyOS, Manjaro**
```bash
sudo pacman -S --needed jdk21-openjdk android-tools git curl unzip
```

**Ubuntu, Linux Mint, Debian**
```bash
sudo apt install openjdk-21-jdk adb git curl unzip
```

**Fedora**
```bash
sudo dnf install java-25-openjdk-devel android-tools git curl unzip
```

**openSUSE**
```bash
sudo zypper install java-21-openjdk-devel android-tools git curl unzip
```

### Download the project
```bash
git clone https://github.com/LuanDevCodes/Latris.git
cd Latris
```

### Download the Android tools
These are two parts of Google's official SDK, about 130 MB in total. Read the [SDK license](https://developer.android.com/studio/terms) first: by using these tools, you accept it.

```bash
mkdir -p tools/android-sdk/platforms tools/android-sdk/build-tools
curl -fO https://dl.google.com/android/repository/platform-33-ext3_r03.zip
curl -fO https://dl.google.com/android/repository/build-tools_r36_linux.zip
unzip -q platform-33-ext3_r03.zip -d tools/android-sdk/platforms
unzip -q build-tools_r36_linux.zip -d tools/android-sdk/build-tools
```

### Build
```bash
scripts/build.sh
```
If it works, the output ends with `Done. Now run sign.sh`.

### Sign
```bash
scripts/sign.sh
```
The first time, it creates a key and asks you to choose a password, which is not shown while you type. The key stays outside the project, in `../latris-key/`. Keep both the key and the password safe, because future updates of the app need them.

### Prepare the phone
1. In **Settings > About phone > Software information**, tap **Build number** 7 times.
2. Go back to **Settings** and, in **Developer options**, turn on **USB debugging**.
3. Connect the cable and accept the prompt that appears on the screen.
4. Check the connection:

```bash
adb devices
```
The phone's serial number should appear with `device` next to it. If it shows `unauthorized`, you still need to accept the prompt on the screen.

### Install
```bash
scripts/install.sh
```
The app opens on the phone. Tap the lamp to turn Latris on, allow unrestricted use, unplug the cable, shake the phone twice and let there be light!

On Android 8 to 12, a permanent "Latris is running" notification appears while it is on, because Android requires it. From Android 13 on, it stays hidden, but Latris still appears in the list of active apps, at the bottom of the notification panel. Tapping **Stop** there closes it until you open the app, until about 09:00 or until the phone restarts.

### Script summary
| Script | What it does |
|---|---|
| `build.sh` | Turns the code and the screen into an unsigned APK |
| `sign.sh` | Signs the APK. The first time, it creates the key and asks for a password |
| `install.sh` | Installs the app and opens it |
| `view-log.sh` | Shows the app status and the latest gestures, while Latris is on |

### Custom paths (optional)
Most people can skip this. If your ADB or your signing key is somewhere else, create a file named `config.local.sh` next to `config.sh`, with only the lines you need:

```sh
ADB="/path/to/adb"
KEY="/path/to/key.p12"
```
These values replace the defaults in `config.sh`. Git ignores this file, so it stays only on your PC.

### Uninstall
```bash
adb uninstall io.github.luandevcodes.latris
```

## • Log
The app keeps a log of what happens, stored in its private folder on the phone. To see it:

```bash
scripts/view-log.sh
```

| Word | Meaning |
|---|---|
| `GESTURE` | The gesture was accepted, and the app tried to toggle the flashlight |
| `ALMOST` | The movement was close to the gesture, but not close enough |
| `STALE` | The app noticed the gesture too late and ignored it |

`scripts/view-log.sh readings` shows the accelerometer readings for each case, which are useful for calibration.

## ! Limitations
- **Tested on one phone so far**: the app can be installed on any phone with Android 8 or newer, but I could only test it on the Galaxy M62 (SM-M625F) with Android 13. If something is missing on your phone, the app tells you on the screen.
- **Other brands**: some of them close background apps on their own, even with unrestricted use allowed. On Xiaomi, Redmi and POCO, also allow "Autostart", or Latris may not come back after a restart. See the steps for each brand at [dontkillmyapp.com](https://dontkillmyapp.com). The sensitivity may also feel different.
- **Phones that notice little movement**: some have only the "tilt" sensor, which wakes the app when the phone turns, and not when it is just shaken. With the screen off, tilt the phone first or repeat the gesture.
- **Motorola phones**: turn off Motorola's own gesture ("Fast flashlight") before turning Latris on. With both on, one turns the flashlight on and the other turns it off.
- **Fast circles** (from about 2.3 turns per second, depending on their size) triggered the flashlight in simulations.
- **Slow gestures** may not be recognized.
- **Battery**: everyday battery use has not been fully measured yet. I will look into it more carefully over time.
- **Camera in use**: the flashlight may not turn on while another app is using the camera.

## ◉ Credits
- **[Chop Torch](https://github.com/santanu19911013-svg/chop-torch)**, by santanu19911013-svg (GPLv3): its source code was studied while making Latris. The approach of detecting the gesture along the X axis, the 0.35 s pause and the 0.75 s cooldown come from it. The detector was rewritten and calibrated for the Galaxy M62.
- **Artificial intelligence (AI)**: much of the code, tests and documentation was written with the help of AI, especially Claude by Anthropic, and directed, reviewed and tested on the phone by me.
- **Latris icon**: made by me, under the same license as the project.

This project is independent and is not affiliated with, sponsored by or endorsed by Motorola, Samsung or Google. Android is a trademark of Google LLC. Other trademarks belong to their respective owners and are mentioned only to describe the gesture and compatibility.

---

## ◈ License

**Latris** is licensed under the **[GNU General Public License v3.0 (GPLv3)](LICENSE)**, version 3 only. Anyone may use, study, modify and share it, as long as the versions they distribute stay under the same license, with the source code available.

This software is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the [LICENSE](LICENSE) file for more details.

---

***Note:*** as I mentioned at the beginning of the project description, this project stemmed from a personal need to solve a specific problem that I have. Throughout the development process, I was able to learn more and gain some understanding of Java and the Android OS itself. However, while building this was a significant experience for me, it does not make me an expert in the language or the operating system, a point worth noting, given that my day-to-day work primarily involves other languages ​​(like JS, Python, and C#). Therefore, please feel free to offer suggestions or corrections, I am always open to discussion, as it helps the project continue to improve more and more :D

---

**Developed by LuanDevCodes** <br>
*Ad Infinitum*
