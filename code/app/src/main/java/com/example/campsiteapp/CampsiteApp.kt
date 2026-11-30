package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Root navigation for the app.
 * Creates the shared repositories and connects screens to their data and navigation callbacks.
 */

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.ui.Modifier
import java.util.Date
import java.util.UUID

@Composable
fun CampSiteApp(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val profilesRepository = remember { ProfileRepository() }
    val campsiteRepo = remember { CampsiteRepository() }
    val notificationRepo = remember { NotificationRepository() }
    val lotteryRepo = remember {
        LotteryRepository(
            notificationService = NotificationService(notificationRepo),
            campsiteRepository = campsiteRepo
        )
    }
    val reservationRepo = remember { ReservationRepository() }

    NavHost(navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("dashboard") { DashboardScreen(navController) }
        composable("browseProfiles") {
            BrowseProfilesScreen(
                modifier = modifier,
                navController = navController,
                profiles = profilesRepository.profiles,
                onDeleteProfile = { profile ->
                    profilesRepository.cascadeDeleteProfile(profile, campsiteRepo, lotteryRepo)
                },
                onMakeAdmin = { profile, done ->
                    if (AppUser.profile?.hasRole(Roles.ADMIN) == true) {
                        profilesRepository.makeAdmin(profile, done)
                    } else done(false)
                }
            )
        }
        composable("pendingReservations") {
            val profile = AppUser.profile
            if (profile != null) {
                PendingReservationsScreen(
                    userId = profile.uid,
                    lotteryRepo = lotteryRepo,
                    campsiteRepo = campsiteRepo,
                    onPick = { lotteryId, campsiteId -> navController.navigate("reserve/$lotteryId/$campsiteId") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("browseImages") {
            BrowseImagesScreen(
                modifier = modifier,
                navController = navController,
                profiles = profilesRepository.profiles,
                onDeleteImage = { profile, _ ->
                    profilesRepository.removeProfilePicture(profile) { }
                }
            )
        }
        composable("reserve/{lotteryId}/{campsiteId}") { entry ->
            val profile = AppUser.profile
            val lottery = lotteryRepo.findLottery(entry.arguments?.getString("lotteryId") ?: "")
            val campsite = campsiteRepo.get(entry.arguments?.getString("campsiteId"))
            if (profile != null && lottery != null && campsite != null) {
                ReservationScreen(
                    lottery = lottery,
                    campsite = campsite,
                    userId = profile.uid,
                    reservationRepo = reservationRepo,
                    lotteryRepo = lotteryRepo,
                    onReserved = { reservation ->
                        navController.navigate("confirmation/${reservation.id}") {
                            popUpTo("reserve/{lotteryId}/{campsiteId}") { inclusive = true }
                        }
                    },
                    onFinished = { navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("confirmation/{reservationId}") { entry ->
            val id = entry.arguments?.getString("reservationId")
            val reservation = reservationRepo.reservations.firstOrNull { it.id == id }
            if (reservation != null) {
                ReservationConfirmationScreen(
                    reservation = reservation,
                    campsite = campsiteRepo.get(reservation.campsiteId),
                    onDone = { navController.popBackStack("dashboard", inclusive = false) },
                    notificationRepo = notificationRepo,
                    profilesRepository = profilesRepository
                )
            }
        }
        composable("profile") {
            val profile = AppUser.profile
            if (profile != null) {
                ProfileScreen(
                    name = profile.name,
                    email = profile.email,
                    phone = profile.phoneNumber,
                    enableNotifications = profile.enableNotifications,
                    onToggleNotifications = { isChecked ->
                        profilesRepository.saveNotificationPreference(profile, isChecked)
                    },
                    // This photo implementation was provided via Codex (2026-11-05):
                    // "Provide implementation for profile viewing and saving a profile picture using BitMap, LocalContext, and the Gallery"
                    profilePicture = profile.profilePicture,
                    onSavePicture = { picture, onComplete ->
                        profilesRepository.saveProfilePicture(profile, picture, onComplete)
                    },
                    onSave = { name, email, phone ->
                        profile.updateProfileInformation(
                            name = name,
                            email = email,
                            phoneNumber = phone
                        )
                        // This photo implementation was provided via Codex (2026-11-05):
                        // "Provide implementation for profile viewing and saving a profile picture using BitMap, LocalContext, and the Gallery"
                        profilesRepository.saveContactInformation(profile)
                    },
                    onBack = { navController.popBackStack() },
                    onDelete = {
                        profilesRepository.deleteProfile(profile)
                        navController.navigate("welcome") {
                            popUpTo(navController.graph.id) {
                                inclusive = true
                            }
                        }
                    },
                    onViewPolicy = { navController.navigate("policy") }
                )
            }
        }
        composable("createLottery") {
            val profile = AppUser.profile
            if (profile != null) {
                LaunchedEffect(Unit) {
                    campsiteRepo.addCampsite(
                        Campsite(id = "1", name = "Camp A", ownerId = profile.uid)
                    )
                    campsiteRepo.addCampsite(
                        Campsite(id = "2", name = "Camp B", ownerId = profile.uid)
                    )
                    campsiteRepo.addCampsite(
                        Campsite(id = "3", name = "Camp C", ownerId = profile.uid)
                    )
                }
                val vm = remember { CreateLotteryViewModel(lotteryRepo) }
                CreateLotteryScreen(
                    onBack = { navController.popBackStack() },
                    onCreated = { navController.popBackStack() },
                    ownerId = profile.uid,
                    campsites = campsiteRepo.campsites,
                    vm = vm
                )
            }
        }
        composable("ownerLotteries") {
            val profile = AppUser.profile
            if (profile != null) {
                LotteryListScreen(
                    profile = profile,
                    lotteryRepo = lotteryRepo,
                    campsiteRepo = campsiteRepo,
                    onEdit = { id -> navController.navigate("editLottery/$id") },
                    onBack = { navController.popBackStack() },
                )
            }
        }
        composable("editLottery/{lotteryId}") { entry ->
            val id = entry.arguments?.getString("lotteryId") ?: ""
            val profile = AppUser.profile
            if (profile != null) {
                val vm = remember(id) { EditLotteryViewModel(lotteryRepo, id) }
                EditLotteryScreen(
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    campsites = campsiteRepo.getCampsitesByOwner(profile.uid),
                    vm = vm
                )
            }
        }
        composable("campsites") {
            val profile = AppUser.profile
            if (profile != null) {
                CampsiteScreen(
                    repository = campsiteRepo,
//                    onAddCampsite = { campsiteRepo.addCampsite(it) },
                    onRemoveCampsite = { campsiteRepo.removeCampsite(it) },
                    onBack = { navController.popBackStack() },
                    isAdmin = profile.hasRole(Roles.ADMIN),
                    navController = navController
                )
            }
        }

        composable("policy") {
            Policy_GuidelinesScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable("ownerCampsites") {
            val profile = AppUser.profile
            if (profile != null) {
                OwnerCampsitesScreen(
                    campsites = campsiteRepo.getCampsitesByOwner(profile.uid),
                    onBack = { navController.popBackStack() },
                    onCampsiteClick = { campsite ->
                        // Navigate to details (you will need to make a route for this)
                        // For now, just print or pop back:
                        navController.navigate("ownerCampsiteDetails/${campsite.id}")
                    }
                )
            }
        }
        composable("registerCampsite") {
            val profile = AppUser.profile
            if (profile != null) {
                RegisterCampsiteScreen(
                    onRegister = { name, location, maxGuests, description, tags, price ->
                        campsiteRepo.addCampsite(
                            Campsite(
                                id = UUID.randomUUID().toString(),
                                name = name, location = location,
                                numGuests = maxGuests, occupancy = maxGuests,
                                ownerId = profile.uid, description = description,
                                tags = tags, pricePerDay = price
                            )
                        )
                        navController.popBackStack()
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("selectLotteryForWaitlist") {
            val profile = AppUser.profile
            if (profile != null) {
                SelectLotteryScreen(
                    profile = profile,
                    lotteryRepo = lotteryRepo,
                    campsiteRepo = campsiteRepo,
                    onSelectLottery = { id -> navController.navigate("viewWaitlist/$id") },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("viewWaitlist/{lotteryId}") { backStackEntry ->
            val profile = AppUser.profile
            val lotteryId = backStackEntry.arguments?.getString("lotteryId")
            if (profile != null && lotteryId != null) {
                val lottery = lotteryRepo.findLottery(lotteryId)
                val names = profilesRepository.profiles.associate { it.uid to it.name }

                if (lottery != null) {
                    OwnerLotteryListScreen(
                        entrants = lotteryRepo.waitlistEntries(lottery, names),
                        capacity = lottery.waitlistCapacity,
                        isDrawComplete = lottery.drawn,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        composable("scanner") {
            ScannerScreen(
                navController = navController,
                campsiteRepo = campsiteRepo)
        }
        composable("ownerCampsiteDetails/{campsiteID}") { backStackEntry ->
            val campsite = campsiteRepo.get(backStackEntry.arguments?.getString("campsiteID"))
            val profile = AppUser.profile
            if (profile != null && campsite != null) {
                OwnerCampsiteDetailsScreen(
                    campsite = campsite,
                    profile = profile,
                    onBack = { navController.popBackStack() },
                    onUpdateDetails = { old, new -> campsiteRepo.updateCampsite(old, new) },
                    onViewBookedDates = { navController.navigate("bookedDates/${campsite.id}") },
                    onSavePromoImage = { image, done -> campsiteRepo.savePromoImage(campsite, image, done) }
                )
            }
        }
        composable("bookedDates/{campsiteID}") { backStackEntry ->
            val campsite = campsiteRepo.get(backStackEntry.arguments?.getString("campsiteID"))
            if (campsite != null) {
                BookedDatesScreen(
                    campsite = campsite,
                    reservations = reservationRepo.reservations.filter {
                        it.campsiteId == campsite.id && it.status == ReservationStatus.ACTIVE
                    },
                    names = profilesRepository.profiles.associate { it.uid to it.name },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("pendingInvites") {
            val profile = AppUser.profile
            if (profile != null) {
                PendingInvitesScreen(
                    profile = profile,
                    lotteryRepo = lotteryRepo,
                    campsiteRepo = campsiteRepo,
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("chat/{reservationId}") { entry ->
            val id = entry.arguments?.getString("reservationId")
            val reservation = reservationRepo.reservations.firstOrNull { it.id == id }
            val campsite = reservation?.let { campsiteRepo.get(it.campsiteId) }
            val profile = AppUser.profile

            if (reservation != null && campsite != null && profile != null) {
                val participants = listOf(reservation.userId, campsite.ownerId)
                if (profile.uid in participants || profile.hasRole(Roles.ADMIN)) {
                    ChatScreen(
                        chat = Chat(reservation.id, participants),
                        currentUid = profile.uid,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
        composable("allReservations") {
            val profile = AppUser.profile
            if (profile != null && profile.hasRole(Roles.ADMIN)) {
                MyReservationsScreen(
                    profile = profile,
                    reservationRepo = reservationRepo,
                    campsiteRepo = campsiteRepo,
                    profilesRepository = profilesRepository,
                    isAdminView = true,
                    onOpenChat = { reservation ->
                        navController.navigate("chat/${reservation.id}")
                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        // Entrant view
        composable("myReservations") {
            val profile = AppUser.profile
            if (profile != null) {
                MyReservationsScreen(
                    profile = profile,
                    reservationRepo = reservationRepo,
                    campsiteRepo = campsiteRepo,
                    profilesRepository = profilesRepository,
                    isOwnerView = false,
                    onOpenChat = { reservation ->
                        navController.navigate("chat/${reservation.id}")                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        // Owner view
        composable("ownerReservations") {
            val profile = AppUser.profile
            if (profile != null) {
                MyReservationsScreen(
                    profile = profile,
                    reservationRepo = reservationRepo,
                    campsiteRepo = campsiteRepo,
                    profilesRepository = profilesRepository,
                    notificationRepo = notificationRepo,
                    isOwnerView = true,
                    onOpenChat = { reservation ->
                        navController.navigate("chat/${reservation.id}")                    },
                    onBack = { navController.popBackStack() }
                )
            }
        }
        composable("campsiteDetails/{campsiteID}") { backStackEntry ->
            val campsiteID = backStackEntry.arguments?.getString("campsiteID")
            println(campsiteID)
            var campsite = campsiteRepo.get(campsiteID)
            val profile = AppUser.profile
            if (profile != null && campsite != null) {
                CampsiteDetailsScreen(
                    campsite = campsite,
                    profile = profile,
                    lotteries = lotteryRepo.getLotteries(campsite.id).filter { lottery ->
                        val campsiteOwner = campsite.ownerId
                        campsiteOwner == lottery.ownerId || campsiteOwner in lottery.coOwnerIds
                    },
                    joinStateOf = { lotteryRepo.joinState(it, profile.uid, Date()) },
                    onJoin = { lottery, done -> lotteryRepo.enter(lottery, profile.uid, Date(), done) },
                    onLeave = { lottery, done -> lotteryRepo.leave(lottery, profile.uid, done) },
                    onCampsiteUpdated = { updatedCampsite ->
                        campsiteRepo.updateCampsite(campsite, updatedCampsite)
                    },
                    onBack = { navController.popBackStack() },
                    navController = navController
                )
            }
        }

        composable("adminNotifications") {
            val notifications = notificationRepo.notifications

            AdminNotificationsScreen(
                navController = navController,
                notifications = notifications
            )
        }

        composable("sentNotifications") {
            val profile = AppUser.profile
            if (profile != null) {
                SentNotificationsScreen(
                    navController = navController,
                    notifications = notificationRepo.notifications.filter { it.senderId == profile.uid },
                    names = profilesRepository.profiles.associate { it.uid to it.name }
                )
            }
        }

        composable("userNotifications") {
            val profile = AppUser.profile
            val id = profile?.uid
            val notifications = notificationRepo.getNotificationsForUser(id.toString())

            NotificationsScreen(
                navController = navController,
                notifications = notifications
            )
        }

        composable("ratingsScreen/{campsiteID}") { backStackEntry ->
            val campsiteID = backStackEntry.arguments?.getString("campsiteID")
            var campsite = campsiteRepo.get(campsiteID)
            val profile = AppUser.profile
            if (profile != null && campsite != null) {
                RatingsScreen(
                    campsite = campsite,
                    profile = profile,
                    onBack = { navController.popBackStack() },
                    onCampsiteUpdated = { updatedCampsite ->
                        campsiteRepo.updateCampsite(campsite, updatedCampsite)
                    }
                )
            }
        }
    }
}