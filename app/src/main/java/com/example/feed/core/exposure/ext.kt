package com.example.feed.core.exposure

import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.data.model.FeedItem

/**
 * init exposure manager
 */
fun RecyclerView.initExposureManager(itemFetcher: (Int) -> FeedItem) {
    val manager = ExposureManager(this, itemFetcher)
    manager.attach()
    setTag(R.id.id_exposure_manager, manager)
}

/**
 * add listener for exposure events
 */
fun RecyclerView.addOnExposeListener(listener: OnExposeListener) {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.addOnExposeListener(listener)
}

/**
 * remove listener for exposure events
 */
fun RecyclerView.removeOnExposeListener(listener: OnExposeListener) {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.removeOnExposeListener(listener)
}

/**
 * clear all listener for exposure events
 */
fun RecyclerView.clearOnExposeListener() {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.clearOnExposeListener()
}

/**
 * exclude adapter when using multiple adapters
 */
fun RecyclerView.excludeWhenDetectExposure(adapterClass: Class<out RecyclerView.Adapter<*>>) {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.excludeAdapter(adapterClass)
}

/**
 * reset exposure state
 */
fun RecyclerView.resetExposureState() {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.resetState()
}