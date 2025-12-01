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

    private val _isInitialLoading = MutableLiveData(false)
    val isInitialLoading = _isInitialLoading


    private val _isLoadingMore = MutableLiveData(false)
    val isLoadingMore = _isLoadingMore

    private val _isRefreshing = MutableLiveData(false)
    val isRefreshing = _isRefreshing

    private val _errorEvent = MutableLiveData<Unit>()
    val errorEvent = _errorEvent


    init {
        loadInitial()
    }

    fun loadInitial() {
        _isInitialLoading.value = true
        viewModelScope.launch {
            try {
                _feedList.value = repository.getFeedList(PAGE_SIZE)
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
            } finally {
                _isInitialLoading.value = false
            }
        }
    }

    fun loadMore() {
        if (_isLoadingMore.value == true) return
        _isLoadingMore.value = true

        viewModelScope.launch {
            try {
                val newItems = repository.getFeedList(PAGE_SIZE)
                _feedList.value = (_feedList.value ?: emptyList()) + newItems
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    fun deleteItem(item: FeedItem) {
        _feedList.value = _feedList.value?.filter { it.id != item.id }
    }

    fun refresh() {
        viewModelScope.launch {
            try {
                _feedList.value = repository.getFeedList(PAGE_SIZE)
            } catch (e: Exception) {
                e.printStackTrace()
                _errorEvent.value = Unit
            } finally {
                _isRefreshing.value = false
            }
        }
    }
}