package com.takt

import android.net.Uri
import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.PdfDocument
import androidx.pdf.SandboxedPdfLoader
import androidx.pdf.compose.PdfViewer
import androidx.pdf.compose.rememberPdfViewerState
import kotlinx.coroutines.awaitCancellation

class MainActivity : ComponentActivity() {
  private var scrollSpeed by mutableFloatStateOf(0f)
  private val slideKeyboard by lazy { SlideKeyboard(this) }

  @OptIn(ExperimentalPdfApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    WindowCompat.getInsetsController(window, window.decorView)
      .hide(WindowInsetsCompat.Type.systemBars())

    val notes = Uri.withAppendedPath(Uri.fromFile(getExternalFilesDir(null)), "notes.pdf")

    setContent {
      val document by
        produceState<PdfDocument?>(null) {
          SandboxedPdfLoader(this@MainActivity).openDocument(notes).use { loaded ->
            value = loaded
            awaitCancellation()
          }
        }

      val viewerState = rememberPdfViewerState()
      LaunchedEffect(scrollSpeed) {
        var previousFrame = withFrameNanos { it }

        while (scrollSpeed != 0f) {
          val frame = withFrameNanos { it }
          val distance = scrollSpeed * (frame - previousFrame) / NANOSECONDS_PER_SECOND

          viewerState.zoomScroll {
            val _ = scrollBy(Offset(x = 0f, y = distance))
          }
          previousFrame = frame
        }
      }

      PdfViewer(document, viewerState)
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

  override fun onKeyLongPress(keyCode: Int, event: KeyEvent): Boolean {
    scrollSpeed =
      if (keyCode == KeyEvent.KEYCODE_VOLUME_UP) -HOLD_SCROLL_SPEED else HOLD_SCROLL_SPEED

    return true
  }

  override fun onKeyUp(keyCode: Int, event: KeyEvent): Boolean {
    val slideKey = SLIDE_KEYS[keyCode] ?: return super.onKeyUp(keyCode, event)

    scrollSpeed = 0f
    if (!event.isCanceled) slideKeyboard.press(slideKey)

    return true
  }

  private companion object {
    const val HOLD_SCROLL_SPEED = 512f
    const val NANOSECONDS_PER_SECOND = 1_000_000_000f

    val SLIDE_KEYS =
      mapOf(
        KeyEvent.KEYCODE_VOLUME_DOWN to SlideKeyboard.RIGHT_ARROW,
        KeyEvent.KEYCODE_VOLUME_UP to SlideKeyboard.LEFT_ARROW)
  }
}
