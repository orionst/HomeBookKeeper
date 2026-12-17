package com.orionst.homebookkeeper.feature.photos.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.orionst.homebookkeeper.feature.photos.domain.ResolvePhotoUriUseCase
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class PhotoViewModel(private val resolvePhotoUri: ResolvePhotoUriUseCase) : ViewModel() {
    private class Request(val job: Job, var viewers: Int = 1)

    private val requests = mutableMapOf<String, Request>()
    private val resolved = MutableStateFlow<Map<String, String>>(emptyMap())
    val photoUris = resolved.asStateFlow()

    fun onPhotoShown(reference: String) {
        // The catalog and the editor can show the same photo simultaneously.
        val request = requests[reference]
        if (request != null) {
            request.viewers++
        } else {
            val job = viewModelScope.launch {
                resolvePhotoUri(reference)?.let { uri ->
                    ensureActive()
                    resolved.update {
                        it + (reference to uri)
                    }
                }
            }
            requests[reference] = Request(job)
        }
    }

    fun onPhotoHidden(reference: String) {
        val request = requests[reference]
        if (request != null) {
            request.viewers--
            if (request.viewers <= 0) {
                requests.remove(reference)
                request.job.cancel()
                resolved.update {
                    it - reference
                }
            }
        }
    }
}
