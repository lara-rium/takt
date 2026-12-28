package com.takt

import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.PdfDocument
import androidx.pdf.SandboxedPdfLoader
import androidx.pdf.compose.PdfViewer
import androidx.pdf.compose.rememberPdfViewerState
import kotlinx.coroutines.awaitCancellation

class MainActivity : ComponentActivity() {
  private val slideKeyboard by lazy { SlideKeyboard(this) }

  @OptIn(ExperimentalPdfApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val notes = Uri.withAppendedPath(Uri.fromFile(getExternalFilesDir(null)), "notes.pdf")

    setContent {
      val document by
        produceState<PdfDocument?>(null) {
          SandboxedPdfLoader(this@MainActivity).openDocument(notes).use { loaded ->
            value = loaded
            awaitCancellation()
          }
        }

      PdfViewer(document, rememberPdfViewerState())
    }
  }

  override fun onStart() {
    super.onStart()
    slideKeyboard.start()
  }

  override fun onStop() {
    slideKeyboard.stop()
    super.onStop()
  }

  override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
    if (keyCode !in SLIDE_KEYS) return super.onKeyDown(keyCode, event)

    event.startTracking()

    return true
  }

  override fun onKeyLongPress(keyCode: Int, event: KeyEvent): Boolean = true

  override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
    val slideKey = SLIDE_KEYS[keyCode] ?: return super.onKeyUp(keyCode, event)

    if (!event.isCanceled) slideKeyboard.press(slideKey)

    return true
  }

  private companion object {
    val SLIDE_KEYS =
      mapOf(
        KeyEvent.KEYCODE_VOLUME_DOWN to SlideKeyboard.RIGHT_ARROW,
        KeyEvent.KEYCODE_VOLUME_UP to SlideKeyboard.LEFT_ARROW)
  }
}
