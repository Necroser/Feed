package com.example.feed.ui.feed

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.feed.data.model.FeedItem
import com.example.feed.data.repository.FeedRepository
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import kotlinx.coroutines.launch

class FeedViewModel : ViewModel() {

    companion object {
        const val PAGE_SIZE = 10
    }

    private val repository = FeedRepository()
    private val _feedList = MutableLiveData<List<FeedItem>>()
    val feedList = _feedList

    private val _isInitialLoading = MutableLiveData(false)
    val isInitialLoading = _isInitialLoading

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing = _isRefreshing

    private val _errorEvent = MutableLiveData<Unit>()
    val errorEvent = _errorEvent


    init {
        loadInitial()
    }

    /**
     * Fetch the first
     */
    fun loadInitial() {
        _isInitialLoading.value = true
        viewModelScope.launch {
            try {
                _feedList.value = repository.getRandomFromRemote(PAGE_SIZE)
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
            } finally {
                _isInitialLoading.value = false
            }
        }
    }

    /**
     * Append another PAGE_SIZE chunk
     */
    fun loadMore(refreshLayout: SmartRefreshLayout) {
        Log.d("loadmore", "loadmore")
        viewModelScope.launch {
            try {
                val newItems = repository.getRandomFromRemote(PAGE_SIZE)
                _feedList.value = (_feedList.value ?: emptyList()) + newItems
                refreshLayout.finishLoadMore()
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
                refreshLayout.finishLoadMore(false)
            }
        }
    }

    /**
     * Remove a card
     */
    fun deleteItem(item: FeedItem) {
        _feedList.value = _feedList.value?.filter { it.id != item.id }
    }

    /**
     * Pull-to-refresh
     */
    fun refresh() {
        viewModelScope.launch {
            try {
                _feedList.value = repository.getRandomFromRemote(PAGE_SIZE)
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}