package ru.renattele.taxist.feature.assist

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.OnBackPressedDispatcherOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

class AssistantLifecycleOwner : LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner,
  OnBackPressedDispatcherOwner {

  private val lifecycleRegistry: LifecycleRegistry = LifecycleRegistry(this)
  override val lifecycle: Lifecycle = lifecycleRegistry

  private val store = ViewModelStore()
  override val viewModelStore: ViewModelStore = store

  private val savedStateRegistryController = SavedStateRegistryController.create(this)
  override val savedStateRegistry: SavedStateRegistry =
    savedStateRegistryController.savedStateRegistry

  private val backPressedDispatcher = OnBackPressedDispatcher()
  override val onBackPressedDispatcher: OnBackPressedDispatcher = backPressedDispatcher

  fun onCreate() {
    savedStateRegistryController.performRestore(null)
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
  }

  fun onStart() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
  }

  fun onResume() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
  }

  fun onPause() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
  }

  fun onStop() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
  }

  fun onDestroy() {
    lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
    store.clear()
  }
}
