---
name: todo
description: What is left to do on takt, split into before the prototype, after the prototype, and production. Use when asked what is left or what to do next, when adding a task for later, or when preparing a tablet for real use.
---

# Todo

Three lists, worked through in this order. Delete a task once its check passes on the tablet.

## Before the prototype

### Replace the pairing dialog

Settings shows Android's own pairing dialog. takt should answer the pairing request itself and stop the ordered broadcast, so that Settings never sees it.

**Check:** A new laptop pairs with no Android dialog.

### Remove Settings

Do this after the pairing dialog is replaced. Hide `/product/priv-app/MtkSettings` in the debloat module.

**Check:** A cold boot goes from the logo straight to takt, and pairing still works.

### Hide the low battery warnings

Android shows a notification or dialog at 15% and 5%.

**Check:** Fake the level with `adb shell dumpsys battery set level 4`, with `unplug` before it. Nothing shows. Undo with `dumpsys battery reset`.

### Hide the "Shutting down" spinner

**Check:** `adb shell reboot -p` goes from takt to black with no Android dialog.

### Hide the PDF page badge

The PDF viewer shows a page number badge while the notes scroll.

**Check:** Hold a volume button to scroll the notes. No badge shows.

### Remove the boot menus

Power and volume up opens a boot menu or recovery. Find which key opens the "Select Boot Mode" text menu and patch the text out of `lk`, as was done for the Orange State warning.

**Check:** No button combination at power on shows text.

### Try holding volume down during boot

For Lara. `safe_boot_disallowed=1` should block Android's safe mode. The same hold also makes Magisk turn all modules off, so turn them on again afterwards.

**Check:** The screen never says "Safe mode".

### Test crashes and freezes

1. Freeze takt: `adb shell kill -STOP` on its process, then press a button.
2. Crash the system process: `adb shell su -c 'killall system_server'`
3. Crash the kernel: `adb shell su -c 'echo c > /proc/sysrq-trigger'`

**Check:** Only the logo and takt ever show.

### Test what a laptop sees over USB

With USB debugging off, plug the tablet into a laptop.

**Check:** The laptop shows nothing or a charger, never "Alfa7LM" or a storage device. If it does, blank the USB name strings.

## After the prototype

### Confirm pairing with a button

1. While no laptop is paired, takt is discoverable.
2. When a laptop asks to pair, takt shows a confirmation screen.
3. A button press on takt accepts it.

**Check:** A laptop cannot pair without the button press. Once one is paired, others do not see takt.

### Replace the placeholder boot logos

The current ones are placeholders. Sources and stock images are in `~/Projects/takt-firmware-backup`.

1. Draw the final logo at 600x1024.
2. **Logo partition:** Replace `logo/placeholder.png`, build the image with `logo/build.py` and flash it to `logo`.
3. **Boot animation:** Replace the frames in `boot-animation/animation`, then rebuild and install the Magisk module.

**Check:** On a cold boot, the final logo shows from power on until takt opens, with no jump between the two.

### Show the battery

Show the level and a low battery warning in takt's own design.

### Shut down cleanly at low battery

At 0%, Android opens its own shutdown screen. takt should shut the tablet down itself at about 3%, so that this screen never shows.

**Check:** Drain the battery to the end. The tablet shuts down by itself with no Android screen.

### Track storage

Android shows a notification when storage is full. takt should keep one PDF, delete the old one before saving a new one, and watch the free space.

### Tune the system

Measure each change alone and drop it if it does not help.

1. **CPU:** Try `schedutil` or `interactive` instead of `ondemand`.
2. **Storage:** Try `noop` or `deadline` instead of `cfq`, and tune read-ahead for boot.
3. **Memory:** Lower swappiness from 150. Make zram smaller or turn it off.
4. **Boot:** Compile the framework fully, trim the preloaded classes, and remove unused fonts and sounds.
5. **Log buffers:** Stop writing logs to storage.
6. **Battery:** Measure hours at full brightness, in standby with the laptop connected, and in standby without it. Then pick brightness steps.
7. **Clock:** It resets when the battery dies. Make sure takt never depends on the date.

### Replace micro USB with USB-C

Check if it's doable.

## Production

Only at the very end, since several of these steps make development harder. Do them in this order.

### Install a signed release build

The debug build is slow and open to debugging.

1. Set up a release build signed with takt's own key. Keep the key out of the repo and back it up, since updates need the same key.
2. Turn on R8 and resource shrinking, and package only `armeabi-v7a`.
3. Uninstall the debug build and install the release build. Uninstalling deletes the notes PDF.
4. Compile it: `adb shell cmd package compile -m speed -f com.takt`

**Check:** `adb shell dumpsys package com.takt` shows no `DEBUGGABLE` flag and `status=speed`. Notes load and the buttons change slides.

### Compile everything else

```bash
adb shell cmd package compile -m speed -a
```

**Check:** A reboot shows no "Android is starting" or app optimization text.

### Check that the rescue feature is off

After repeated crashes, Android's rescue feature resets settings and then asks for a factory reset in recovery.

```bash
adb shell su -c 'setprop persist.sys.disable_rescue true'
```

**Check:** After a reboot, `adb shell getprop persist.sys.disable_rescue` prints `true`.

### Remove Wi-Fi

In the debloat module:

1. Undeclare the Wi-Fi, Wi-Fi Direct and Passpoint features.
2. Hide `wificond`, `wpa_supplicant`, `wlan_assistant`, `netdagent` and the Wi-Fi HAL. Keep `wmt_launcher` and `wmt_drv`, since Bluetooth shares the chip.
3. Set `wifi_on` and `wifi_wakeup_enabled` to 0 in the global settings.

**Check:** `adb shell cmd wifi` finds no service, and Bluetooth still works.

### Undeclare the touchscreen

Remove the touchscreen features in the debloat module.

**Check:** `adb shell pm list features` shows no touchscreen, and takt still works.

### Remove System UI

Hide `/product/priv-app/MtkSystemUI` in the debloat module, set `config_enableWallpaperService` to false in its framework overlay, and set `config.disable_slices=true` in its `system.prop`. The two settings must not go in earlier, because System UI crashes without the wallpaper and slice services. Do it alone, since boot may depend on it. If the tablet does not boot reliably, keep it.

**Check:** Three cold boots in a row reach takt. No popup shows when USB or headphones are plugged in.

### Replace recovery and fastboot

1. With the tablet off, try the button combinations and write down which one opens recovery and which one opens fastboot. If none does, skip the rest.
2. Hide the `flash_recovery` service first. It runs at every boot and can write the stock recovery back.
3. Flash a copy of the boot image to `recovery`. mtkclient stays the way back in.

**Check:** The same combinations now start takt.

### Disable Magisk safe mode

Holding volume down for 3 seconds during boot, or booting after two failed boots in a row, makes Magisk turn off all modules. They stay off on later boots, so Android becomes visible again. Magisk has no setting for this.

1. Finish all other testing first. Safe mode is what recovers the tablet from a broken module.
2. Build Magisk from the source of the installed version, with these removed from the safe mode check in `native/src/core/bootstages.rs`:
   - `boot_cnt >= 2`
   - `check_key_combo()`
3. Patch the stock boot image with that build and flash it.

**Check:** Hold volume down through a whole boot. takt starts, and all modules are still on.

If Magisk is no longer on the tablet, skip this step.

### Remove root access from ADB

Run `adb shell`, then:

```bash
su -c 'magisk --sqlite "UPDATE policies SET policy=1 WHERE uid=2000"'
```

**Check:** After a reboot, `adb shell su -c id` is denied.

### Remove the Shell app and the USB features

In the debloat module, hide `/system/priv-app/Shell`, undeclare the USB host and accessory features, and remove the ADB key. Do it together with the next step.

### Turn off USB debugging

Finish everything else first. Without touch, there is no easy way to turn it back on.

```bash
adb shell settings put global adb_enabled 0
```

**Check:** After a reboot, `adb devices` does not list the tablet.
