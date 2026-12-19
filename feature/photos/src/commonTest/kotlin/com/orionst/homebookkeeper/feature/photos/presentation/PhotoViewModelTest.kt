package com.orionst.homebookkeeper.feature.photos.presentation

import com.orionst.homebookkeeper.feature.photos.domain.ResolvePhotoUriUseCase
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class PhotoViewModelTest {
    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun listAndEditorShareOneRequestUntilBothAreHidden() = runTest {
        val response = CompletableDeferred<String>()
        var requests = 0
        val model = PhotoViewModel(
            ResolvePhotoUriUseCase {
                requests++
                response.await()
            }
        )
        model.onPhotoShown("cover")
        model.onPhotoShown("cover")
        model.onPhotoHidden("cover")
        response.complete("file:///cover.jpg")
        assertEquals(1, requests)
        assertEquals("file:///cover.jpg", model.photoUris.value["cover"])
        model.onPhotoHidden("cover")
        assertTrue(model.photoUris.value.isEmpty())
    }

    @Test
    fun visiblePhotoRetriesAfterOfflineFailure() = runTest {
        var attempts = 0
        val model = PhotoViewModel(
            ResolvePhotoUriUseCase {
                if (++attempts == 1) error("Offline")
                "file:///download.jpg"
            }
        )
        model.onPhotoShown("cover")
        advanceTimeBy(29_999)
        assertEquals(1, attempts)
        advanceTimeBy(1)
        runCurrent()
        assertEquals("file:///download.jpg", model.photoUris.value["cover"])
        model.onPhotoHidden("cover")
    }

    @Test
    fun leavingTheScreenStopsRetriesAndAllowsFreshRequests() = runTest {
        var attempts = 0
        val model = PhotoViewModel(
            ResolvePhotoUriUseCase {
                if (++attempts == 1) error("Offline")
                it
            }
        )
        model.onPhotoShown("photo")
        model.onPhotoHidden("photo")
        advanceTimeBy(60_000)
        assertEquals(1, attempts)
        assertTrue(model.photoUris.value.isEmpty())
        model.onPhotoShown("photo")
        assertEquals("photo", model.photoUris.value["photo"])
        model.onPhotoHidden("photo")
    }
}
