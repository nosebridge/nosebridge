package dev.nosebridge.core

import com.meta.wearable.dat.core.session.DeviceSession
import expo.modules.kotlin.AppContext
import expo.modules.kotlin.sharedobjects.SharedObject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * JS `DeviceSession`. Public so capability modules (camera, display, ...) can take it as an
 * argument and attach to [session]. [scope] lives as long as the JS object.
 */
class NBDeviceSession(
  appContext: AppContext,
  val session: DeviceSession,
  val deviceId: String?,
) : SharedObject(appContext) {
  val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  init {
    // Subscribe right away so JS never misses the first transitions after `start()`.
    // `state` is a StateFlow: skip its current value, JS reads that from the `state` property.
    // UNDISPATCHED subscribes before this returns to JS. A dispatched launch subscribes later, and
    // drop(1) would then swallow any change made in between (JS would keep the old state).
    scope.launch(start = CoroutineStart.UNDISPATCHED) {
      session.state.drop(1).collect { state ->
        emit("onStateChange", mapOf("state" to NBMap.sessionState(state)))
      }
    }
    scope.launch {
      session.errors.collect { error -> emit("onError", NBErrors.event(error)) }
    }
  }

  override fun sharedObjectDidRelease() {
    // A released session can't be reached from JS anymore, so don't leave it running.
    session.stop()
    scope.cancel()
    super.sharedObjectDidRelease()
  }
}
