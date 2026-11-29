package com.example.campsiteapp

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.android.gms.tasks.Tasks
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.MemoryCacheSettings
import junit.framework.TestCase
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertFalse
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Date
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.Calendar

@RunWith(AndroidJUnit4::class)
class NotificationRepositoryTest {
    private lateinit var firestore: FirebaseFirestore
    private lateinit var repository: NotificationRepository

    companion object {
        private var isEmulatorConfigured = false
    }

    @Before
    fun setUp() = runBlocking {
        firestore = FirebaseFirestore.getInstance()

        try {
            firestore.useEmulator("10.0.2.2", 8080)
            val settings = FirebaseFirestoreSettings.Builder()
                .setLocalCacheSettings(MemoryCacheSettings.newBuilder().build())
                .build()
            firestore.firestoreSettings = settings
        } catch (e: IllegalStateException) {
        }

        val snapshot = firestore.collection("notifications").get().await()
        for (doc in snapshot.documents) {
            doc.reference.delete().await()
        }

        repository = NotificationRepository()
    }

    @After
    fun tearDown() {
        val latch = CountDownLatch(1)
        firestore.collection("notifications").get().addOnSuccessListener { snapshot ->
            val batch = firestore.batch()
            for (doc in snapshot.documents) {
                batch.delete(doc.reference)
            }
            batch.commit().addOnCompleteListener { latch.countDown() }
        }
        latch.await(5, TimeUnit.SECONDS)
    }

    @Test
    fun addNotification_updatesNotificationList() {
        val testNotification = NotificationLog("1", "1", "2", "Joe", "Bob", title = "Hello", message = "Nice to meet you")
        val latch = CountDownLatch(1)

        repository.addNotification(testNotification)

        firestore.collection("notifications").document("1")
            .addSnapshotListener { _, _ ->
                if (repository.notifications.any { it.id == "1" }) {
                    latch.countDown()
                }
            }

        val reachedZero = latch.await(3, TimeUnit.SECONDS)

        TestCase.assertTrue("SnapshotListener did not update the list in time", reachedZero)
        TestCase.assertEquals(1, repository.notifications.size)
        TestCase.assertEquals("Joe", repository.notifications.first().senderName)
        TestCase.assertEquals("Bob", repository.notifications.first().recipientName)
    }
}