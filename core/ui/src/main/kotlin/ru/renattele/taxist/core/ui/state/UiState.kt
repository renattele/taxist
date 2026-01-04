package ru.renattele.taxist.core.ui.state

sealed class LoadingState {
  data object Idle : LoadingState()

  data object Loading : LoadingState()

  data class Error(val message: String) : LoadingState()
}

val LoadingState.isLoading: Boolean
  get() = this is LoadingState.Loading

val LoadingState.errorMessage: String?
  get() = (this as? LoadingState.Error)?.message
