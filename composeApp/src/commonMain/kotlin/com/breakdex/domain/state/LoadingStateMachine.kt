package com.breakdex.domain.state

sealed class LoadingEvent {
    data object StartLoading : LoadingEvent()
    data class StartDownloading(
        val totalBytes: Long = 0
    ) : LoadingEvent()
    data class ProgressUpdate(
        val progress: Float = 0f,
        val bytesDownloaded: Long = 0,
        val totalBytes: Long = 0
    ) : LoadingEvent()
    data object Complete : LoadingEvent()
    data object Timeout : LoadingEvent()
    data class Error(val message: String) : LoadingEvent()
    data class Retry(val maxAttempts: Int = 3) : LoadingEvent()
    data object Cancel : LoadingEvent()
}

class LoadingStateMachine : Machine<LoadingState, LoadingEvent>(LoadingState.Idle) {

    private var retryAttempt = 0
    private var maxRetryAttempts = 3

    override fun transition(state: LoadingState, event: LoadingEvent): LoadingState = when (state) {
        is LoadingState.Idle -> when (event) {
            is LoadingEvent.StartLoading -> LoadingState.Loading(progress = 0f)
            is LoadingEvent.StartDownloading -> LoadingState.Downloading(
                progress = 0f,
                bytesDownloaded = 0,
                totalBytes = event.totalBytes
            )
            else -> state
        }
        is LoadingState.Loading -> when (event) {
            is LoadingEvent.ProgressUpdate -> LoadingState.Loading(
                progress = event.progress
            )
            is LoadingEvent.Complete -> LoadingState.Ready
            is LoadingEvent.Timeout -> LoadingState.Timeout
            is LoadingEvent.Error -> LoadingState.Error(message = event.message)
            is LoadingEvent.Cancel -> LoadingState.Idle
            is LoadingEvent.StartDownloading -> LoadingState.Downloading(
                progress = 0f,
                bytesDownloaded = 0,
                totalBytes = event.totalBytes
            )
            else -> state
        }
        is LoadingState.Downloading -> when (event) {
            is LoadingEvent.ProgressUpdate -> LoadingState.Downloading(
                progress = event.progress,
                bytesDownloaded = event.bytesDownloaded,
                totalBytes = event.totalBytes.coerceAtLeast(state.totalBytes)
            )
            is LoadingEvent.Complete -> LoadingState.Ready
            is LoadingEvent.Timeout -> LoadingState.Timeout
            is LoadingEvent.Error -> LoadingState.Error(message = event.message)
            is LoadingEvent.Cancel -> LoadingState.Idle
            else -> state
        }
        is LoadingState.Timeout -> when (event) {
            is LoadingEvent.Retry -> {
                retryAttempt++
                maxRetryAttempts = event.maxAttempts
                LoadingState.Retrying(attempt = retryAttempt, maxAttempts = maxRetryAttempts)
            }
            is LoadingEvent.Cancel -> {
                retryAttempt = 0
                LoadingState.Idle
            }
            else -> state
        }
        is LoadingState.Error -> when (event) {
            is LoadingEvent.Retry -> {
                retryAttempt++
                maxRetryAttempts = event.maxAttempts
                LoadingState.Retrying(attempt = retryAttempt, maxAttempts = maxRetryAttempts)
            }
            is LoadingEvent.Cancel -> {
                retryAttempt = 0
                LoadingState.Idle
            }
            else -> state
        }
        is LoadingState.Retrying -> when (event) {
            is LoadingEvent.StartLoading -> {
                LoadingState.Loading(progress = 0f)
            }
            is LoadingEvent.StartDownloading -> LoadingState.Downloading(
                progress = 0f,
                bytesDownloaded = 0,
                totalBytes = event.totalBytes
            )
            is LoadingEvent.Error -> {
                if (retryAttempt >= maxRetryAttempts) {
                    retryAttempt = 0
                    LoadingState.Error(message = event.message)
                } else {
                    state.copy(attempt = retryAttempt)
                }
            }
            is LoadingEvent.Cancel -> {
                retryAttempt = 0
                LoadingState.Idle
            }
            else -> state
        }
        is LoadingState.Ready -> when (event) {
            is LoadingEvent.Cancel -> {
                retryAttempt = 0
                LoadingState.Idle
            }
            else -> state
        }
    }
}
