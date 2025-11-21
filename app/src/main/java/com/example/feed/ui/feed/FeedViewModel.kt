package com.example.feed.ui.feed

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.feed.core.base.BaseViewModel
import com.example.feed.data.model.FeedItem
import com.example.feed.data.repository.FeedRepository
import kotlinx.coroutines.launch

class FeedViewModel : BaseViewModel() {

    companion object {
        const val PAGE_SIZE = 10
    }

    private val repository = FeedRepository()
    private val _feedList = MutableLiveData<List<FeedItem>>()
    val feedList = _feedList

    private val _isLoadingMore = MutableLiveData(false)
    val isLoadingMore = _isLoadingMore

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing = _isRefreshing

    init {
        loadInitial()
    }

    fun loadInitial() {
        viewModelScope.launch {
            _feedList.value = repository.getRandomFromRemote(PAGE_SIZE)
        }
    }

    fun loadMore() {
        if (_isLoadingMore.value == true) return
        _isLoadingMore.value = true

        viewModelScope.launch {
            val newItems = repository.getRandomFromRemote(PAGE_SIZE)
            _feedList.value = (_feedList.value ?: emptyList()) + newItems
            _isLoadingMore.value = false
        }
    }

    fun deleteItem(item: FeedItem) {
        _feedList.value = _feedList.value?.filter { it.id != item.id }
    }

    fun refresh() {
        viewModelScope.launch {
            _feedList.value = repository.getRandomFromRemote(PAGE_SIZE)
            _isRefreshing.value = false
        }
    }
}