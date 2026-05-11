package com.collection_app.ui.common

/**
 * Helper de renderizado para UiState.
 *
 * Reduce el boilerplate del bloque `when` en cada Fragment que observa estado.
 *
 * Uso típico en Fragment.observeViewModel():
 * ```kotlin
 * viewModel.state.collect { state ->
 *     state.render(
 *         onLoading = { mostrarLoading() },
 *         onSuccess = { data -> adapter.submitList(data) },
 *         onError = { msg -> showToast(msg) }
 *     )
 * }
 * ```
 */
fun <T> UiState<T>.render(
    onLoading: () -> Unit = {},
    onSuccess: (T) -> Unit,
    onError: (String) -> Unit = {}
) {
    when (this) {
        is UiState.Loading -> onLoading()
        is UiState.Success -> onSuccess(data)
        is UiState.Error -> onError(message)
    }
}
