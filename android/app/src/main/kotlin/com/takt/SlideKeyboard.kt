package com.takt

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothHidDevice
import android.bluetooth.BluetoothHidDeviceAppSdpSettings
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.Context
import android.util.Log

@SuppressLint("MissingPermission")
class SlideKeyboard(private val context: Context) :
  BluetoothHidDevice.Callback(), BluetoothProfile.ServiceListener {
  private val adapter = context.getSystemService(BluetoothManager::class.java).adapter
  private var hidDevice: BluetoothHidDevice? = null

  val isBluetoothOn
    get() = adapter.isEnabled

  fun start() {
    logIfFailed(
      adapter.getProfileProxy(context, this, BluetoothProfile.HID_DEVICE),
      "Could not open the Bluetooth keyboard service")
  }

  fun stop() {
    hidDevice?.let { keyboard -> adapter.closeProfileProxy(BluetoothProfile.HID_DEVICE, keyboard) }
    hidDevice = null
  }

  fun press(key: Byte) {
    val keyboard = hidDevice ?: return
    val laptop = keyboard.connectedDevices.singleOrNull() ?: return

    logIfFailed(keyboard.sendReport(laptop, 0, byteArrayOf(key)), "Could not press the key")
    logIfFailed(keyboard.sendReport(laptop, 0, byteArrayOf(0)), "Could not release the key")
  }

  @Suppress("IgnoredReturnValue")
  private fun logIfFailed(isSuccess: Boolean, message: String) {
    if (!isSuccess) Log.w("takt", message)
  }

  override fun onServiceConnected(profile: Int, proxy: BluetoothProfile) {
    val settings =
      BluetoothHidDeviceAppSdpSettings(
        "takt",
        "Presentation remote",
        "takt",
        BluetoothHidDevice.SUBCLASS1_KEYBOARD,
        REPORT_DESCRIPTOR.hexToByteArray())

    hidDevice = proxy as BluetoothHidDevice

    check(proxy.registerApp(settings, null, null, context.mainExecutor, this)) {
      "Could not register the Bluetooth keyboard"
    }
  }

  override fun onServiceDisconnected(profile: Int) = Unit

  override fun onAppStatusChanged(pluggedDevice: BluetoothDevice?, registered: Boolean) {
    if (!registered) return

    val laptop = adapter.bondedDevices.firstOrNull() ?: return
    hidDevice?.let { keyboard ->
      logIfFailed(keyboard.connect(laptop), "Could not connect to the laptop")
    }
  }

  companion object {
    const val LEFT_ARROW: Byte = 0x50
    const val RIGHT_ARROW: Byte = 0x4F

    private const val REPORT_DESCRIPTOR =
      "0501" +
        "0906" +
        "A101" +
        "0507" +
        "1900" +
        "2965" +
        "1500" +
        "2565" +
        "7508" +
        "9501" +
        "8100" +
        "C0"
  }
}
