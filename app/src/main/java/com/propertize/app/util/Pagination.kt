package com.propertize.app.util

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class PaginationState(
    val currentPage: Int = 0,
    val isLoading: Boolean = false,
    val hasMoreItems: Boolean = true,
    val error: String? = null
) {
    val isFirstPage: Boolean get() = currentPage == 0
    val isEmpty: Boolean get() = currentPage == 0 && !hasMoreItems && !isLoading
}

@Composable
fun rememberPaginationState(): PaginationState {
    return remember { PaginationState() }
}

@Composable
fun LazyListState.shouldLoadMore(
    buffer: Int = 1,
    currentPage: Int,
    isLoading: Boolean,
    hasMore: Boolean
): Boolean {
    return remember(this, currentPage, isLoading, hasMore, buffer) {
        derivedStateOf {
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem >= (totalItems - buffer) && !isLoading && hasMore
        }
    }.value
}

@Composable
fun LazyGridState.shouldLoadMore(
    buffer: Int = 1,
    currentPage: Int,
    isLoading: Boolean,
    hasMore: Boolean
): Boolean {
    return remember(this, currentPage, isLoading, hasMore, buffer) {
        derivedStateOf {
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val totalItems = layoutInfo.totalItemsCount
            lastVisibleItem >= (totalItems - buffer) && !isLoading && hasMore
        }
    }.value
}

@Composable
fun LazyListState.isScrolledToStart(): Boolean {
    return remember(this) {
        derivedStateOf {
            val firstVisibleItem = layoutInfo.visibleItemsInfo.firstOrNull()?.index ?: 0
            firstVisibleItem <= 2
        }
    }.value
}

fun LazyListState.isScrolledToEnd(buffer: Int = 3): Boolean {
    val lastIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    return lastIndex >= layoutInfo.totalItemsCount - buffer
}

fun LazyGridState.isScrolledToEnd(buffer: Int = 3): Boolean {
    val lastIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return false
    return lastIndex >= layoutInfo.totalItemsCount - buffer
}

class Paginator<T>(
    private val scope: kotlinx.coroutines.CoroutineScope,
    private val loadMore: suspend (DocumentSnapshot?) -> Pair<List<T>, DocumentSnapshot?>,
    private val onItemsLoaded: (List<T>) -> Unit,
    private val onError: (String?) -> Unit = {}
) {
    private var lastDocument: DocumentSnapshot? = null
    private var isLoading = false
    private var hasMoreItems = true
    private var loadJob: Job? = null

    fun loadNextPage() {
        if (isLoading || !hasMoreItems) return

        loadJob?.cancel()
        loadJob = scope.launch {
            isLoading = true
            try {
                delay(300)
                val (items, nextCursor) = loadMore(lastDocument)
                if (items.isEmpty()) {
                    hasMoreItems = false
                } else {
                    lastDocument = nextCursor
                    onItemsLoaded(items)
                }
            } catch (e: Exception) {
                onError(e.message)
            } finally {
                isLoading = false
            }
        }
    }

    fun reset() {
        lastDocument = null
        isLoading = false
        hasMoreItems = true
        loadJob?.cancel()
    }

    fun refresh() {
        reset()
        loadNextPage()
    }

    val state: PaginationState
        get() = PaginationState(
            currentPage = 0,
            isLoading = isLoading,
            hasMoreItems = hasMoreItems
        )
}

@Composable
fun <T> rememberPaginator(
    loadMore: suspend (DocumentSnapshot?) -> Pair<List<T>, DocumentSnapshot?>,
    onItemsLoaded: (List<T>) -> Unit,
    onError: (String?) -> Unit = {}
): Paginator<T> {
    val scope = rememberCoroutineScope()
    return remember {
        Paginator(scope, loadMore, onItemsLoaded, onError)
    }
}

sealed class PagingResult<out T> {
    data class Success<T>(val data: T) : PagingResult<T>()
    data class Error(val message: String) : PagingResult<Nothing>()
    data object Loading : PagingResult<Nothing>()
}

suspend fun <T> safeApiCall(
    apiCall: suspend () -> T,
    onError: (Exception) -> Unit = {}
): PagingResult<T> {
    return try {
        PagingResult.Success(apiCall())
    } catch (e: Exception) {
        onError(e)
        PagingResult.Error(e.message ?: "Unknown error")
    }
}
