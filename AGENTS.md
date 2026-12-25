# takt

Presentation remote control with an integrated screen for viewing speaker notes.

## Hardware

- **Base device:** Alfa 7LM+ Android tablet (gutted).
- **Enclosure:** Stock shell removed and replaced with a custom 3D-printed case.
- **Removed components:** Cameras, speaker, touch glass (digitizer).
- **Laser pointer:** Standalone slim laser pointer mounted inside the case. Its button is purely physical and has no software or electrical integration with the tablet.

### Software-Visible Inputs

Only 3 hardware buttons exist, physically actuating the tablet's stock button pads:

| Stock Pad | Press | Hold |
| --- | --- | --- |
| Power / Lock | Undecided | Undecided |
| Volume Up | Previous slide | Scroll notes up |
| Volume Down | Next slide | Scroll notes down |

- A press fires on release, so that a hold never changes the slide.
- Remapping Power / Lock probably needs root. A long hold may force a reboot in hardware, which software cannot prevent. Not yet tested.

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
- **ADB:** For development only. No user flow may depend on it.
- **No audio output / camera:** Speaker and cameras are physically absent; do not rely on sound cues or camera APIs.
- **Root:** Planned, not done yet. Do not assume root access.

## Core Features

- **Connection:** Bluetooth only. Paired once per laptop in the system Bluetooth settings.
- **Slides:** The tablet acts as a Bluetooth keyboard (`BluetoothHidDevice`, Android 9+). It never knows the current slide. Not yet verified on the device.
- **Notes:** A PDF the user picks on their laptop, stored on the tablet. Never synced to slides; the user scrolls manually.
- **PDF transfer:** A website sends the PDF to the tablet app over Bluetooth serial (Web Serial, Chrome and Edge). Safari has no Bluetooth access, so the site asks the user to switch browser. A small Mac app using the same connection may come later. Not yet verified on the device, including while connected as a keyboard.

## Open Questions

Do not assume answers to these; ask.

- **Device facts:** Android version, bootloader lock state, RAM, screen orientation, screen resolution.
- **Failure states:** What the screen shows when the connection drops, the app crashes or the battery is low.
- **Power / Lock button:** Its press and hold actions.
