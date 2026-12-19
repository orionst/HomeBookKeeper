package com.orionst.homebookkeeper.feature.photos.presentation

import com.orionst.homebookkeeper.feature.photos.domain.DesktopPhotoSource
import com.orionst.homebookkeeper.feature.photos.domain.DesktopPhotoUseCases
import com.orionst.homebookkeeper.feature.photos.resources.Res
import com.orionst.homebookkeeper.feature.photos.resources.invalid_image
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class DesktopCameraViewModelTest {
    private val source = object : DesktopPhotoSource {
        override suspend fun streamCamera(device: Int, onFrame: (ByteArray) -> Unit) {
            onFrame(byteArrayOf(device.toByte()))
        }

        override suspend fun saveFrame(bytes: ByteArray) = "frame-" + bytes.single()

        override suspend fun readableImage(uri: String) = uri == "image.jpg"
    }

    @BeforeTest fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest fun tearDown() = Dispatchers.resetMain()

    @Test
    fun capturesFromSelectedCamera() = runTest {
        val model = DesktopCameraViewModel(DesktopPhotoUseCases(source))
        model.switchCamera()
        model.switchCamera()
        model.capture()
        assertEquals("frame-1", model.state.value.selectedUri)
    }

    @Test
    fun onlyReadableFilesReachTheEditor() = runTest {
        val model = DesktopCameraViewModel(DesktopPhotoUseCases(source))
        model.openImage("invalid")
        assertNull(model.state.value.selectedUri)
        assertEquals(Res.string.invalid_image, model.state.value.error)
        model.openImage("image.jpg")
        assertEquals("image.jpg", model.state.value.selectedUri)
    }
}
