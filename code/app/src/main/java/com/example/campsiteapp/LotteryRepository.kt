package com.example.campsiteapp

import androidx.compose.runtime.mutableStateListOf
import com.google.firebase.Firebase
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.firestore
import java.util.Date
import java.util.UUID

/**
 * A campsite can be in several lotteries
 * idk if this is the correct assumption tho
 *
 * Owners create a lottery with [createLottery]. Entrants join and leave a
 * campsite's waitlist (the active lottery's entrants) with [enter] and [leave].
 *
 * @property lotteries every lottery currently listed
 */
class LotteryRepository (
    private val ref: CollectionReference = Firebase.firestore.collection("lotteries"),
    private val notificationService: NotificationService? = null,
    private val campsiteRepository: CampsiteRepository? = null
) {
    val lotteries = mutableStateListOf<Lottery>()


    init {
        ref.addSnapshotListener { snapshot, error ->
            if (error != null) return@addSnapshotListener
            lotteries.clear()
            snapshot?.documents
                ?.mapNotNull { it.toObject(Lottery::class.java) }
                ?.let { lotteries.addAll(it) }
            drawDueLotteries(Date())
        }
    }

    // "Add minimal KDocs and Comments for the missing files listed"
    // Documentation added by Codex (2026-11-30)
    /**
     * Draws and saves lotteries whose registration period has ended.
     * Requests result notifications for winners and other entrants, or the owner if nobody joined.
     *
     * @param now The time used to check whether draws are due
     * @param onDone Receives the save result for each lottery processed
     */
    fun drawDueLotteries(now: Date, onDone: (Boolean) -> Unit = {}) {
        for (lottery in lotteries) {
            if (lottery.isDrawDue(now)) {
                val winners = lottery.drawAutomatically(now)
                save(lottery, onDone)

                val losers = lottery.waitlist.filter {
                    it !in winners
                }

                val campsiteText = lottery.campsiteIds
                    .mapNotNull {
                        campsiteRepository?.get(it)?.name
                    }
                    .joinToString(", ")

                if (lottery.waitlist.isEmpty()) {
                    notificationService?.sendNotification(
                        senderId = "System",
                        recipientId = lottery.ownerId,
                        title = "Lottery Result",
                        message = "Nobody joined the lottery for $campsiteText, so no winners were drawn.",
                        type = NotificationType.MESSAGE,
                        senderName = "System",
                        method = NotificationMethod.IN_APP
                    )
                }

                for (winnerId in winners) {
                    notificationService?.sendNotification(
                        senderId = lottery.ownerId,
                        recipientId = winnerId,
                        title = "Lottery Result",
                        message = "Congratulations! You won the lottery for $campsiteText.",
                        type = NotificationType.MESSAGE,
                        senderName = "System",
                        method = NotificationMethod.IN_APP
                    )
                }

                for (loserId in losers) {
                    notificationService?.sendNotification(
                        senderId = lottery.ownerId,
                        recipientId = loserId,
                        title = "Lottery Result",
                        message = "Unfortunately you lost the lottery for $campsiteText",
                        type = NotificationType.MESSAGE,
                        senderName = "System",
                        method = NotificationMethod.IN_APP
                    )
                }
            }
        }
    }

    /**
     * Builds display entries for a lottery's waitlist using profile names and draw status.
     *
     * @param lottery The lottery whose waitlist to display
     * @param names User IDs mapped to display names
     * @return Waitlist entries, using the user ID when no name is available
     */
    fun waitlistEntries(lottery: Lottery, names: Map<String, String>): List<WaitlistEntry> {
        return lottery.waitlist.map { userId ->
            WaitlistEntry(
                name = names[userId] ?: userId,
                status = lottery.entrantStatus(userId)
            )
        }
    }

    /**
     * Sends an invite to another campsite owner to join this lottery.
     *
     * @param lotteryId The ID of the lottery being shared.
     * @param invitedOwnerId The ID of the owner being invited.
     * @param onDone Called with true if the invite was saved successfully.
     */
    fun sendInvite(lotteryId: String, invitedOwnerId: String, onDone: (Boolean) -> Unit = {}) {
        ref.document(lotteryId)
            .update("pendingInvites", FieldValue.arrayUnion(invitedOwnerId))
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    /**
     * Accepts a pending lottery invite, moving the owner from pending to co-owners.
     *
     * @param lotteryId The ID of the lottery.
     * @param ownerId The ID of the owner accepting the invite.
     * @param onDone Called with true if successful.
     */
    fun acceptInvite(lotteryId: String, ownerId: String, onDone: (Boolean) -> Unit = {}) {
        ref.document(lotteryId)
            .update(
                "pendingInvites", FieldValue.arrayRemove(ownerId),
                "coOwnerIds", FieldValue.arrayUnion(ownerId)
            )
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    /**
     * Declines a pending lottery invite.
     *
     * @param lotteryId The ID of the lottery.
     * @param ownerId The ID of the owner declining the invite.
     * @param onDone Called with true if successful.
     */
    fun declineInvite(lotteryId: String, ownerId: String, onDone: (Boolean) -> Unit = {}) {
        val lottery = findLottery(lotteryId)
        if (lottery == null) {
            onDone(false)
            return
        }

        // 1. Find all campsites in this lottery that belong to the declining owner
        val campsitesToRemove = campsiteRepository?.campsites
            ?.filter { it.ownerId == ownerId && it.id in lottery.campsiteIds }
            ?.map { it.id } ?: emptyList()

        // 2. Remove them from the local lottery object
        lottery.campsiteIds.removeAll(campsitesToRemove.toSet())
        lottery.pendingInvites.remove(ownerId)

        // 3. Save the updated lottery to Firebase
        save(lottery, onDone)
    }


    /**
     * Creates a new lottery for one or more campsites and saves it
     *
     * The periods must follow this order: registration -> booking -> stay
     * @param ownerId IDs of the lottery creator
     * @param campsiteIds IDs of the campsites to list in the lottery
     * @param regStart registration start date
     * @param regEnd end registration date, the draw happens after this
     * @param bookStart start booking date
     * @param bookEnd when the booking offer expires
     * @param start start of camping date (the date range that user can choose)
     * @param end end of camping date
     * @param numWinners number of winners
     * @param waitlistCapacity max size of the waitlist
     * @param onDone true if the lottery was saved, false if saving failed
     */
    fun createLottery(
        ownerId: String,                       // new
        campsiteIds: List<String>,
        ownersToInvite: List<String>,
        regStart: Date, regEnd: Date,
        bookStart: Date, bookEnd: Date,
        start: Date, end: Date,
        numWinners: Int = 1,
        waitlistCapacity: Int? = null,
        onDone: (Boolean) -> Unit
    ) {
        if (ownerId.isBlank()) {
            throw IllegalArgumentException("Lottery needs an owner")
        }
        if (campsiteIds.isEmpty()) {
            throw IllegalArgumentException("Select at least one campsite")
        }
        if (campsiteIds.toSet().size != campsiteIds.size) {
            throw IllegalArgumentException("Duplicate campsites selected")
        }
        val lottery = Lottery(
            id = UUID.randomUUID().toString(),
            ownerId = ownerId,                 // new
            campsiteIds = campsiteIds.toMutableList()
        )
        lottery.setPeriods(regStart, regEnd, bookStart, bookEnd, start, end)
        lottery.updateNumWinners(numWinners)
        lottery.updateWaitlistCapacity(waitlistCapacity)

        save(lottery) { success ->
            if (success) {
                for (invitedOwnerId in ownersToInvite) {
                    sendInvite(lottery.id, invitedOwnerId)
                }
            }
            onDone(success)
        }
    }

    /** @return every lottery this owner created */
    fun getLotteriesByOwner(ownerId: String): List<Lottery> {
        return lotteries.filter { it.isOwner(ownerId) }
    }

    /**
     * Save the lottery's state onto firebase
     */
    private fun save(lottery: Lottery, onDone: (Boolean) -> Unit = {}) {
        ref.document(lottery.id).set(lottery)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    /** @return every lottery this campsite is in */
    fun getLotteries(campsiteId: String): List<Lottery> {
        return lotteries.filter { it.hasCampsite(campsiteId) }
    }

    /** return a campsite's lottery that is open for registration at [now] */
    fun getActiveLottery(campsiteId: String, now: Date): Lottery? {
        for (lottery in lotteries) {
            if (lottery.hasCampsite(campsiteId) && lottery.isActive(now)) {
                return lottery
            }
        }
        return null
    }

    /**
     * Takes a campsite out of one lottery. If that leaves the lottery empty,
     * the lottery is removed too
     */
    fun removeCampsite(lotteryId: String, campsiteId: String, onDone: (Boolean) -> Unit = {}) {
        val lottery = findLottery(lotteryId)
        if (lottery == null || !lottery.campsiteIds.remove(campsiteId)) {
            onDone(false)
            return
        }
        if (lottery.campsiteIds.isEmpty()) {
            removeLottery(lotteryId, onDone)
        } else {
            save(lottery, onDone)
        }
    }

    /**
     * Removes a whole lottery
     */
    fun removeLottery(lotteryId: String, onDone: (Boolean) -> Unit = {}) {
        if (findLottery(lotteryId) == null) {
            onDone(false)
            return
        }
        ref.document(lotteryId).delete()
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    /**
     * Applies the edit form to an existing lottery and saves it.
     * Throws IllegalArgumentException (the model's own messages) if the input is invalid.
     */
    fun updateLottery(
        lotteryId: String,
        campsiteIds: List<String>,
        regStart: Date, regEnd: Date,
        bookStart: Date, bookEnd: Date,
        start: Date, end: Date,
        numWinners: Int,
        waitlistCapacity: Int?,
        onDone: (Boolean) -> Unit
    ) {
        val lottery = findLottery(lotteryId)
        if (lottery == null) {
            onDone(false)
            return
        }
        if (campsiteIds.isEmpty()) {
            throw IllegalArgumentException("Select at least one campsite")
        }
        if (campsiteIds.toSet().size != campsiteIds.size) {
            throw IllegalArgumentException("Duplicate campsites selected")
        }

        lottery.setPeriods(regStart, regEnd, bookStart, bookEnd, start, end)

        // The two setters check each other, so the order depends on which way capacity moves
        if (waitlistCapacity == null || waitlistCapacity >= lottery.numWinners) {
            lottery.updateWaitlistCapacity(waitlistCapacity)
            lottery.updateNumWinners(numWinners)
        } else {
            lottery.updateNumWinners(numWinners)
            lottery.updateWaitlistCapacity(waitlistCapacity)
        }

        lottery.campsiteIds.clear()
        lottery.campsiteIds.addAll(campsiteIds)

        save(lottery, onDone)
    }

    /**
     *  every lottery whose registration is open right now
     */
    fun allActiveLotteries(now: Date): List<Lottery> {
        return lotteries.filter { it.isActive(now) }
    }

    /** @return the lottery with this ID, or null */
    fun findLottery(lotteryId: String): Lottery? {
        return lotteries.firstOrNull { it.id == lotteryId }
    }


    /**
     * add user to the lottery if conditions met
     */
    fun enter(lottery: Lottery, userId: String, now: Date, onDone: (Boolean) -> Unit = {}) {
        if (!lottery.isActive(now) || !lottery.canJoin(userId)) {
            onDone(false)
            return
        }
        ref.document(lottery.id)
            .update("waitlist", FieldValue.arrayUnion(userId))
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }


    /**
     * returns appropriate states used for entrant's join button
     */
    fun joinState(lottery: Lottery, userId: String, now: Date): JoinState = when {
        lottery.hasEntrant(userId) -> JoinState.ON_WAITLIST
        !lottery.isActive(now)     -> JoinState.NOT_OPEN
        lottery.isFull()           -> JoinState.WAITLIST_FULL
        else                       -> JoinState.CAN_JOIN
    }

    /**
     * remove user from lottery if conditions met
     */
    fun leave(lottery: Lottery, userId: String, onDone: (Boolean) -> Unit = {}) {
        if (!lottery.canLeave(userId)) {
            onDone(false)
            return
        }
        ref.document(lottery.id)
            .update("waitlist", FieldValue.arrayRemove(userId))
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }

    /** Lotteries the user was drawn in and hasn't booked or declined, while booking hasn't ended */
    fun pendingLotteries(userId: String, now: Date = Date()): List<Lottery> =
        lotteries.filter { userId in it.winners && !now.after(it.bookingEnd) }

    /**
     * Records a pending winner's declined offer while booking is open.
     * Draws a replacement when registration has ended and requests a notification for that winner.
     *
     * @param lotteryId The lottery ID
     * @param userId The user declining the offer
     * @param now The time used to check the booking and registration periods
     * @param onDone Receives true if the update is saved, or false if declining fails
     */
    fun decline(lotteryId: String, userId: String, now: Date, onDone: (Boolean) -> Unit = {}) {
        val lottery = findLottery(lotteryId)
        if (lottery == null || !lottery.decline(userId, now)) { onDone(false); return }
        if (now.after(lottery.registrationEnd)) {
            val replacements = lottery.drawWinners(1, System.nanoTime(), now)   // empty if nobody is left
            val campsiteText = lottery.campsiteIds
                .mapNotNull { campsiteRepository?.get(it)?.name }
                .joinToString(", ")
            for (winnerId in replacements) {
                notificationService?.sendNotification(
                    senderId = lottery.ownerId,
                    recipientId = winnerId,
                    title = "Lottery Result",
                    message = "Congratulations! You won the lottery for $campsiteText.",
                    type = NotificationType.MESSAGE,
                    senderName = "System",
                    method = NotificationMethod.IN_APP
                )
            }
        }
        ref.document(lotteryId).update("winners", lottery.winners, "declined", lottery.declined)
            .addOnSuccessListener { onDone(true) }
            .addOnFailureListener { onDone(false) }
    }
}

/**
 * The outcome of an entrant pressing the join button on a campsite's details
 */
enum class JoinState {
    CAN_JOIN,
    ON_WAITLIST,
    WAITLIST_FULL,
    NOT_OPEN
}