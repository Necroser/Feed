package com.example.feed.ui.feed

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.example.feed.core.base.BaseViewModel
import com.example.feed.data.model.FeedItem
import com.example.feed.data.repository.FeedRepository
import kotlinx.coroutines.launch

class FeedViewModel : BaseViewModel() {
    private val repository = FeedRepository()
    private val _feedList = MutableLiveData<List<FeedItem>>()
    val feedList: LiveData<List<FeedItem>> = _feedList

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            _feedList.value = repository.getRandomFromRemote(10)
        }
    }
}