package ai.opencode.feature.media

import ai.opencode.core.testing.TestIsolationRule
import ai.opencode.core.ui.PredictiveBackSynthesizer
import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pinch
import androidx.compose.ui.test.swipe
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [31], qualifiers = "w411dp-h891dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ZoomableImagePageTests {
    @get:Rule val compose = createComposeRule()
    @get:Rule val isolation = TestIsolationRule()

    private val image = Bitmap.createBitmap(800, 600, Bitmap.Config.ARGB_8888)

    private fun setPage(): androidx.compose.runtime.MutableState<Boolean> {
        val zoomed = mutableStateOf(false)
        compose.setContent {
            PredictiveBackSynthesizer(
                enabled = true,
                onStarted = {},
                onProgressed = { _, _ -> },
                onCancelled = {},
                onInvoked = {},
            ) {
                ZoomableImagePage(
                    image = image,
                    label = "Image",
                    isSelected = true,
                    onZoomChange = { zoomed.value = it },
                )
            }
        }
        return zoomed
    }

    @Test
    fun pinchingZoomsTheImageWithPredictiveBackOnAndroid12() {
        val zoomed = setPage()
        compose.onNodeWithTag("media-zoom-page").performTouchInput {
            val centre = center
            pinch(
                start0 = centre - Offset(20f, 0f),
                end0 = centre - Offset(140f, 0f),
                start1 = centre + Offset(20f, 0f),
                end1 = centre + Offset(140f, 0f),
            )
        }
        compose.waitForIdle()
        assertTrue(zoomed.value)
    }

    @Test
    fun doubleTappingZoomsTheImageWithPredictiveBackOnAndroid12() {
        val zoomed = setPage()
        compose.onNodeWithTag("media-zoom-page").performTouchInput { doubleClick(center) }
        compose.waitForIdle()
        assertTrue(zoomed.value)
    }

    @Test
    fun pinchingFromTheEdgeZoomsWithoutInvokingBackOnAndroid12() {
        var started = false
        var invoked = false
        val zoomed = mutableStateOf(false)
        compose.setContent {
            PredictiveBackSynthesizer(
                enabled = true,
                onStarted = { started = true },
                onProgressed = { _, _ -> },
                onCancelled = {},
                onInvoked = { invoked = true },
            ) {
                ZoomableImagePage(
                    image = image,
                    label = "Image",
                    isSelected = true,
                    onZoomChange = { zoomed.value = it },
                )
            }
        }
        compose.onNodeWithTag("media-zoom-page").performTouchInput {
            val y = center.y
            pinch(
                start0 = Offset(4f, y),
                end0 = Offset(160f, y),
                start1 = Offset(120f, y),
                end1 = Offset(300f, y),
            )
        }
        compose.waitForIdle()
        assertTrue(zoomed.value)
        assertFalse(started)
        assertFalse(invoked)
    }

    @Test
    fun edgeSwipeStillInvokesBackOnAndroid12() {
        var invoked = false
        compose.setContent {
            PredictiveBackSynthesizer(
                enabled = true,
                onStarted = {},
                onProgressed = { _, _ -> },
                onCancelled = {},
                onInvoked = { invoked = true },
            ) {
                ZoomableImagePage(image = image, label = "Image", isSelected = true)
            }
        }
        compose.onNodeWithTag("media-zoom-page").performTouchInput {
            swipe(start = Offset(2f, center.y), end = Offset(width * 0.7f, center.y), durationMillis = 200)
        }
        compose.waitForIdle()
        assertTrue(invoked)
    }
}
