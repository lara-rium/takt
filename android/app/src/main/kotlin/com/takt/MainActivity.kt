package com.takt

import android.R.color
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.pdf.ExperimentalPdfApi
import androidx.pdf.PdfDocument
import androidx.pdf.SandboxedPdfLoader
import androidx.pdf.compose.FastScrollConfiguration
import androidx.pdf.compose.PdfViewer
import androidx.pdf.compose.PdfViewerState
import androidx.pdf.compose.rememberPdfViewerState
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  private var scrollSpeed by mutableFloatStateOf(0f)
  private val slideKeyboard by lazy { SlideKeyboard(this) }

  @OptIn(ExperimentalPdfApi::class)
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val _ = lifecycleScope.launch { runSlideKeyboard() }

    setContent {
      val document by loadNotes()

      val viewerState = rememberPdfViewerState()
      LaunchedEffect(scrollSpeed) { scrollWhileHeld(viewerState) }

      PdfViewer(
        document,
        viewerState,
        fastScrollConfig =
          FastScrollConfiguration.withDrawableIdsAndDp(
            fastScrollVerticalThumbDrawableRes = color.transparent))
    }
  }

  private suspend fun runSlideKeyboard() {
    lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
      while (!slideKeyboard.isBluetoothOn) delay(POLL_INTERVAL)

      slideKeyboard.start()
      try {
        awaitCancellation()
      } finally {
        slideKeyboard.stop()
      }
    }
  }

  @Composable
  private fun loadNotes() =
    produceState<PdfDocument?>(null) {
      while (Environment.getExternalStorageState() != Environment.MEDIA_MOUNTED) {
        delay(POLL_INTERVAL)
      }

      val notes = Uri.withAppendedPath(Uri.fromFile(getExternalFilesDir(null)), "notes.pdf")

      SandboxedPdfLoader(this@MainActivity).openDocument(notes).use { loaded ->
        value = loaded
        awaitCancellation()
      }
    }

  @OptIn(ExperimentalPdfApi::class)
  private suspend fun scrollWhileHeld(viewerState: PdfViewerState) {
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

    val POLL_INTERVAL = 1.seconds
    val SLIDE_KEYS =
      mapOf(
        KeyEvent.KEYCODE_VOLUME_DOWN to SlideKeyboard.RIGHT_ARROW,
        KeyEvent.KEYCODE_VOLUME_UP to SlideKeyboard.LEFT_ARROW)
  }
}
