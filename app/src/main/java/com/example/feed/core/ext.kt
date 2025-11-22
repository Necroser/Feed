package com.example.feed.core

import androidx.recyclerview.widget.RecyclerView
import com.example.feed.R
import com.example.feed.core.exposure.ExposureManager
import com.example.feed.core.exposure.OnExposeListener

fun RecyclerView.addOnExposeListener(listener: OnExposeListener) {
    if (getTag(R.id.id_exposure_manager) == null) {
        val manager = ExposureManager()
        addOnScrollListener(manager)
        setTag(R.id.id_exposure_manager, manager)
    }
    val exposureManager = getTag(R.id.id_exposure_manager) as ExposureManager
    exposureManager.addOnExposeListener(listener)
}

fun RecyclerView.removeOnExposeListener(listener: OnExposeListener) {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.removeOnExposeListener(listener)
}

fun RecyclerView.clearOnExposeListener() {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.clearOnExposeListener()
}

fun RecyclerView.excludeWhenDetectExposure(adapterClass: Class<out RecyclerView.Adapter<*>>) {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.excludeAdapter(adapterClass)
}

fun RecyclerView.resetExposureState() {
    (getTag(R.id.id_exposure_manager) as? ExposureManager)?.resetState()
}