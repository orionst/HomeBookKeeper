package com.orionst.homebookkeeper.feature.photos.presentation

import com.orionst.homebookkeeper.feature.photos.domain.CapturePhotoUseCase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CaptureViewModelTest {
    @Before fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun ignoresRepeatedTapWhileSavingAndPublishesShot() = runTest {
        val result = CompletableDeferred<String>()
        val calls = mutableListOf<Boolean>()
        val model = CaptureViewModel(
            CapturePhotoUseCase { flash ->
                calls += flash
                result.await()
            }
        )
        model.capture(true)
        model.capture(false)
        assertEquals(CaptureState.Capturing, model.state.value)
        assertEquals(listOf(true), calls)
        result.complete("file:///photo.jpg")
        assertEquals(CaptureState.Saved("file:///photo.jpg"), model.state.value)
    }

    @Test
    fun cameraCanRetryAfterFailure() = runTest {
        var failed = true
        val model = CaptureViewModel(
            CapturePhotoUseCase {
                if (failed) error("Camera unavailable")
                "file:///photo.jpg"
            }
        )
        model.capture(false)
        assertTrue(model.state.value is CaptureState.Failed)
        failed = false
        model.capture(false)
        assertEquals(CaptureState.Saved("file:///photo.jpg"), model.state.value)
    }
}
