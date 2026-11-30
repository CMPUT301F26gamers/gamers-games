package com.example.campsiteapp

import android.graphics.Bitmap
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.firestore.Blob
import java.io.ByteArrayOutputStream
import org.junit.Rule
import org.junit.Test

class CampsitePhotoTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createPicture(): Blob {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val bytes = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, bytes)
        bitmap.recycle()
        return Blob.fromBytes(bytes.toByteArray())
    }

    @Test
    fun testSavedPhotoIsDisplayed() {
        val picture = createPicture()
        composeTestRule.setContent {
            CampsitePhoto(picture = picture, modifier = Modifier.size(100.dp))
        }
        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithContentDescription("Campsite photo")
                .fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithContentDescription("Campsite photo").assertIsDisplayed()
    }

    @Test
    fun testNoPhotoShowsPlaceholder() {
        composeTestRule.setContent {
            CampsitePhoto(picture = null, modifier = Modifier.size(100.dp))
        }
        composeTestRule.onNodeWithText("No photo yet").assertExists()
        composeTestRule.onNodeWithContentDescription("Campsite photo").assertDoesNotExist()
    }
}
