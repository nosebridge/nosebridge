package dev.nosebridge.mockdevice

import android.content.Context
import android.view.View
import android.view.ViewGroup
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.views.ExpoView

/**
 * Shows what simulated Meta Ray-Ban Display glasses are displaying (600×600, transparent).
 * Taps in the preview reach the content's handlers like taps on real glasses.
 */
class MockDisplayPreviewView(context: Context, appContext: AppContext) : ExpoView(context, appContext) {
  private var preview: View? = null

  /** The SDK destroyed [preview] when it left the window; make a new one when this view returns. */
  private var previewDestroyed = false

  var glasses: NBMockGlasses? = null
    set(value) {
      if (value === field) return
      field = value
      attach()
    }

  private fun attach() {
    preview?.let { removeView(it) }
    preview = null
    previewDestroyed = false
    val glasses = glasses ?: return
    // The SDK's preview can't be reattached once removed, so make a new one for each pair.
    val view = glasses.glasses.services.display.createPreviewView(context)
    addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    preview = view
    // React Native won't lay out a child added after this view's own layout, so size it now.
    layoutPreview()
  }

  override fun onDetachedFromWindow() {
    super.onDetachedFromWindow()
    // The SDK's preview destroys its WebView when it leaves the window, which happens whenever the
    // screen holding this view is hidden (an inactive tab, a screen below another one).
    if (preview != null) previewDestroyed = true
  }

  override fun onAttachedToWindow() {
    super.onAttachedToWindow()
    // Posted: adding a child while the window is still attaching this view would attach it twice.
    if (previewDestroyed) post { if (isAttachedToWindow && previewDestroyed) attach() }
  }

  override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) = layoutPreview()

  /** React Native lays out children itself; size the SDK view to this view's bounds. */
  private fun layoutPreview() {
    preview?.measure(
      MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY),
      MeasureSpec.makeMeasureSpec(height, MeasureSpec.EXACTLY),
    )
    preview?.layout(0, 0, width, height)
  }
}
