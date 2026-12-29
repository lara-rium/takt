# takt

Presentation remote control with an integrated screen for viewing speaker notes.

## Hardware

- **Base device:** Alfa 7LM+ Android tablet (gutted).
- **Enclosure:** Stock shell removed and replaced with a custom 3D-printed case.
- **Removed components:** Cameras, speaker, touch glass (digitizer).
- **Laser pointer:** Standalone slim laser pointer mounted inside the case. Its button is purely physical and has no software or electrical integration with the tablet.

### Device Facts

- **Android version:** 10 (API 29), low-RAM build.
- **Bootloader:** Unlocked. The `lk` and `lk2` partitions are patched to skip the "Orange State" boot warning and to ignore the buttons that open the boot menu, recovery and factory mode.

- **USB:** Shows up as "takt" with the vendor id `F055` as a serial device or an empty HID device. mtkclient needs a local patch to know the new id.
- **CPU:** MediaTek MT8167, 32-bit only (`armeabi-v7a`).
- **RAM:** 2 GB.
- **Screen:** 600x1024 at 160 dpi, natively portrait. The case holds it in portrait.

### Software-Visible Inputs

Only 3 hardware buttons exist, physically actuating the tablet's stock button pads:

| Stock Pad    | Press            | Hold              |
| ------------ | ---------------- | ----------------- |
| Power / Lock | Screen on or off | Nothing           |
| Volume Up    | Previous slide   | Scroll notes up   |
| Volume Down  | Next slide       | Scroll notes down |

- A press fires on release, so that a hold never changes the slide.
- Holding Power / Lock while the screen is off still turns it on, since Android reacts to the press.
- A very long hold of Power / Lock forces a reboot in hardware.

## Software & UX Constraints

- **Appliance illusion:** Runs stripped-down Android with almost everything disabled or removed. The user must never be able to tell the device is an Android tablet. Hide or replace:
  - Boot logo and animation
  - Charging screen
  - Crash dialogs
  - Lock screen
  - Pairing prompts
  - Status and navigation bars
  - System notifications and popups
- **No touch input:** Touch glass is removed. Every interaction, navigation path, and recovery/UI state must work exclusively via the 3 physical buttons.
- **ADB:** For development only. No user flow may depend on it. Hidden after every restart. Plug the tablet in and run `~/Projects/takt-firmware-backup/usb-unlock/unlock.sh`.
- **No audio output / camera:** Speaker and cameras are physically absent; do not rely on sound cues or camera APIs.
- **Root:** Done with Magisk 31.1. Magisk never asks for root access; grant it per app in its Superuser tab.
- **Debloat module:** A Magisk module removes most of Android and holds takt as a system app.
- **Installing takt:** An installed build with the same `versionCode` as the module's copy is lost at the next reboot. This is acceptable until production.
- **Tablet changes:** Changing the tablet itself is fine, even when the change is not visible from the repo.

## Core Features

- **Connection:** Bluetooth only. Paired once per laptop in the laptop's Bluetooth settings. On the tablet, takt shows its own pairing screen and needs no tap. One pairing covers both slides and PDF transfer.
- **Slides:** The tablet acts as a Bluetooth keyboard (`BluetoothHidDevice`, Android 9+). It never knows the current slide. Verified on the device with a Mac.
- **Notes:** A PDF the user picks on their laptop, stored on the tablet. Never synced to slides; the user scrolls manually.
- **PDF transfer:** A website sends the PDF to the tablet app over Bluetooth serial (Web Serial, Chrome and Edge). Safari has no Bluetooth access, so the site asks the user to switch browser. A small Mac app using the same connection may come later. Verified on the device with Chrome on a Mac, including while connected as a keyboard. Must be ready for very low speeds, like 15 KB/s.

## Open Questions

- **Failure states:** What the screen shows when the connection drops, the app crashes or the battery is low.

## Todo

What is left to do is in `TODO.md`. Read it only when the user mentions it, asks what is left or what to do next, adds a task for later, or prepares a tablet for real use. Otherwise, do not read it.
