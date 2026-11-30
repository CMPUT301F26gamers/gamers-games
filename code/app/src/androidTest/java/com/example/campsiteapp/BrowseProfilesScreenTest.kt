package com.example.campsiteapp

import android.graphics.Bitmap
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.navigation.compose.rememberNavController
import com.google.firebase.firestore.Blob
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class BrowseProfilesScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val testingProfiles = mutableStateListOf(
        Profile(uid = "1", name = "Alex P.", email = "AlexEmail"),
        Profile(uid = "2", name = "Jane D.", email = "JaneEmail"),
        Profile(uid = "3", name = "Sam K.", email = "SamEmail"),
        Profile(uid = "4", name = "Mark T.", email = "MarkEmail")
    )
    private var deletedProfile: Profile? = null
    private var madeAdmin: Profile? = null

    @Before
    fun setUp() {
        composeTestRule.setContent {
            BrowseProfilesScreen(
                navController = rememberNavController(),
                profiles = testingProfiles,
                onDeleteProfile = { profile ->
                    deletedProfile = profile
                    testingProfiles.remove(profile)
                },
                onMakeAdmin = { profile, done ->
                    madeAdmin = profile
                    done(true)
                }
            )
        }
    }

    @Test
    fun testProfilesDisplayed() {
        composeTestRule.onNodeWithTag("profilesList").performScrollToNode(hasText("Alex P."))
        composeTestRule.onNodeWithText("Alex P.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profilesList").performScrollToNode(hasText("Jane D."))
        composeTestRule.onNodeWithText("Jane D.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profilesList").performScrollToNode(hasText("Sam K."))
        composeTestRule.onNodeWithText("Sam K.").assertIsDisplayed()
        composeTestRule.onNodeWithTag("profilesList").performScrollToNode(hasText("Mark T."))
        composeTestRule.onNodeWithText("Mark T.").assertIsDisplayed()
    }

    // This photo implementation was provided via Codex (2026-11-05):
    // "Provide implementation for profile viewing and saving a profile picture using BitMap, LocalContext, and the Gallery"
    @Test
    fun testSavedProfilePictureIsDisplayed() {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val bytes = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, bytes)
        bitmap.recycle()
        val picture = Blob.fromBytes(bytes.toByteArray())

        composeTestRule.onNodeWithContentDescription("Profile picture").assertDoesNotExist()
        composeTestRule.runOnIdle {
            testingProfiles[0] = Profile(uid = "1", name = "Alex P.", profilePicture = picture)
        }

        composeTestRule.waitUntil(timeoutMillis = 5_000) {
            composeTestRule.onAllNodesWithContentDescription("Profile picture")
                .fetchSemanticsNodes().size == 1
        }
        composeTestRule.onNodeWithContentDescription("Profile picture").assertIsDisplayed()
    }

    @Test
    fun tappingProfileShowsSelectedDetailsAndCloseDismissesThem() {
        composeTestRule.onNodeWithTag("profilesList").performScrollToNode(hasText("Jane D."))
        composeTestRule.onNodeWithTag("profileRow_2")
            .performSemanticsAction(SemanticsActions.OnClick) { it() }

        composeTestRule.onNodeWithText("Email: JaneEmail").assertIsDisplayed()
        composeTestRule.onNodeWithText("Email: AlexEmail").assertDoesNotExist()
        composeTestRule.onNodeWithText("Close").performClick()
        composeTestRule.onNodeWithText("Email: JaneEmail").assertDoesNotExist()
    }

    @Test
    fun testSearch() {
        composeTestRule.onNodeWithTag("searchField").performTextInput("aLeX")
        composeTestRule.onNodeWithText("Alex P.").assertExists()
        composeTestRule.onNodeWithText("Jane D.").assertDoesNotExist()
        composeTestRule.onNodeWithText("Sam K.").assertDoesNotExist()
        composeTestRule.onNodeWithText("Mark T.").assertDoesNotExist()
    }

    @Test
    fun testMakeAdmin() {
        composeTestRule.onNodeWithTag("makeAdmin_2").performClick()
        composeTestRule.runOnIdle { assertNull(madeAdmin) }
        composeTestRule.onNodeWithTag("confirmMakeAdmin_1").performClick()
        composeTestRule.onNodeWithTag("confirmMakeAdmin_2").performClick()
        composeTestRule.onNodeWithTag("confirmMakeAdmin_3").performClick()
        composeTestRule.runOnIdle { assertEquals("2", madeAdmin?.uid) }
        composeTestRule.onNodeWithTag("confirmMakeAdmin_3").assertDoesNotExist()
    }

    @Test
    fun testRemoveProfile() {
        composeTestRule.onNodeWithTag("removeProfileButton_2").performClick()
        composeTestRule.onNodeWithText("Are you sure you want to remove Jane D.?").assertExists()
        composeTestRule.runOnIdle { assertNull(deletedProfile) }
        composeTestRule.onNodeWithTag("confirmRemove").performClick()
        composeTestRule.runOnIdle {
            assertEquals("2", deletedProfile?.uid)
        }
        composeTestRule.onNodeWithText("Jane D.").assertDoesNotExist()
        composeTestRule.onNodeWithText("Alex P.").assertExists()
        composeTestRule.onNodeWithTag("confirmRemove").assertDoesNotExist()
    }

    @Test
    fun testCancelRemove() {
        composeTestRule.onNodeWithTag("removeProfileButton_1").performClick()
        composeTestRule.onNodeWithTag("cancelRemove").performClick()
        composeTestRule.runOnIdle { assertNull(deletedProfile) }
        composeTestRule.onNodeWithText("Alex P.").assertExists()
        composeTestRule.onNodeWithTag("confirmRemove").assertDoesNotExist()
    }
}