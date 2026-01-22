package com.neko.camera_gps_map.common.ext

import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import kotlin.also
import kotlin.to

inline fun <T> Flow<T>.bind(
    liveData: MutableLiveData<T>,
    scope: CoroutineScope = CoroutineScope(Dispatchers.Main),
    crossinline onCollect: (T) -> Unit = {}
) = scope.launch {
    this@bind.collect {
        liveData.postValue(it)
        onCollect(it)
    }
}

fun <T> LiveData<T>.debounce(
    timeMillis: Long = 1000L,
    coroutineScope: CoroutineScope = CoroutineScope(Dispatchers.Main)
) =
    MediatorLiveData<T>().also { mld ->

        val source = this
        var job: Job? = null

        mld.addSource(source) {
            job?.cancel()
            job = coroutineScope.launch {
                delay(timeMillis)
                mld.value = source.value
            }
        }
    }

infix fun <A, B> LiveData<A>.zip(stream: LiveData<B>): LiveData<Pair<A?, B?>> {
    val result = MediatorLiveData<Pair<A?, B?>>()
    result.addSource(this) { a ->
        result.value = a to stream.value
    }
    result.addSource(stream) { b ->
        result.value = this.value to b
    }
    return result
}

class SingleLiveEvent<T> : MutableLiveData<T> {
    constructor() : super()
    constructor(value: T) : super(value)

    override fun observe(owner: LifecycleOwner, observer: Observer<in T>) {
        var observeNew = true
        super.observe(owner) {
            if (observeNew) observeNew = false
            else observer.onChanged(it)
        }
    }
}