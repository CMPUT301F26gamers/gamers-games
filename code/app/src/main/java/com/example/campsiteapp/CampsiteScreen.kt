package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen for searching campsites and filtering by location, date, and guest count.
 * Displays matching campsites, opens their details, and supports campsite removal for admins.
 */

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.campsiteapp.ui.theme.CampBackground
import com.example.campsiteapp.ui.theme.CampGreen
import com.example.campsiteapp.ui.theme.CampsiteAppTheme
import java.util.Date
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.rememberDatePickerState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun CampsiteScreen(
    repository: CampsiteRepo,
    onRemoveCampsite: (Campsite) -> Unit,
    onBack: () -> Unit,
    isAdmin: Boolean,
    navController: NavController?,
    modifier: Modifier = Modifier
) {
    var showRemoveCampsiteFields by remember { mutableStateOf(false) }
    var searchBarText by remember { mutableStateOf("") }
    var showFilters by remember { mutableStateOf(false) }
    var filterGuests by remember { mutableStateOf("") }
    var filterLocation by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(Date(0L)) }
    var showDatePicker by remember { mutableStateOf(false) }

    val syncFilters = {
        repository.searchQuery = searchBarText
        repository.selectedLocation = filterLocation
        repository.minGuests = filterGuests.toIntOrNull()?.coerceAtLeast(0) ?: 0
        repository.selectedDate = selectedDate
    }

    syncFilters()

    val campsites = repository.campsites

    val dateFormatter = remember {
        SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

//    repository.searchQuery = searchBarText
//    repository.selectedLocation = filterLocation
//    repository.minGuests = filterGuests.toIntOrNull()?.coerceAtLeast(0) ?: 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CampBackground)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CampGreen)
                .statusBarsPadding()
                .height(56.dp)
        ) {
            TextButton(
                onClick = { onBack() },
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .testTag("backButton")
            ) {
                Text(text = "←", color = Color.White, fontSize = 22.sp)
            }

            Text(
                text = "Campsites",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            TextField(
                value = searchBarText,
                onValueChange = {
                    searchBarText = it
                    repository.searchQuery = searchBarText
                },
                label = { Text("Search") },
                colors = fieldColors(),
                shape = RoundedCornerShape(8.dp),
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("searchBar")
                    .padding(horizontal = 8.dp)
            )
            FloatingActionButton(
                modifier = Modifier
                    .padding(horizontal = 8.dp)
                    .testTag("addFilterButton"),
                onClick = {
                    showFilters = !showFilters
                },
                containerColor = CampGreen,
                contentColor = Color.White
            ) {
                Text("Filters")
            }
        }

        if (showFilters) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.Start
            ) {
                TextField(
                    value = filterLocation,
                    onValueChange = {
                        filterLocation = it
                        repository.selectedLocation = filterLocation
                    },
                    label = { Text("Location") },
                    colors = fieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("locationFilter")
                        .padding(horizontal = 8.dp)
                )
                TextField(
                    value = filterGuests,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    onValueChange = {
                        filterGuests = it
                        repository.minGuests = filterGuests.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    },
                    label = { Text("Min Guests") },
                    colors = fieldColors(),
                    shape = RoundedCornerShape(8.dp),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("guestsFilter")
                        .padding(horizontal = 8.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("dateFilterButton")
                ) {
                    val label = if (selectedDate == Date(0L)) {
                        "Select Date"
                    } else {
                        "Date: ${dateFormatter.format(selectedDate)}"
                    }
                    Text(text = label)
                }

                if (selectedDate != Date(0L)) {
                    TextButton(
                        onClick = {
                            selectedDate = Date(0L)
                            syncFilters()
                        },
                        modifier = Modifier.testTag("clearDateFilterButton")
                    ) {
                        Text("Clear")
                    }
                }
            }
        }

        if (showDatePicker) {
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = if (selectedDate != Date(0L)) selectedDate.time else null
            )
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let { pickedMillis ->
                                selectedDate = Date(pickedMillis)
                                syncFilters()
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        if (isAdmin) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                FloatingActionButton(
                    modifier = Modifier
                        .padding(16.dp)
                        .testTag("removeFieldButton"),
                    onClick = {
                        showRemoveCampsiteFields = !showRemoveCampsiteFields
                    },
                    containerColor = Color.Red,
                    contentColor = Color.White
                ) {
                    Text("-")
                }
            }
        }
        if (showRemoveCampsiteFields) {
            Text(
                text = "Tap on a campsite to remove it (warning: this can not be undone)",
                color = Color.Red
            )
        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            itemsIndexed(campsites) { index, campsite ->
                CampsiteRow(
                    campsite = campsite,
                    onClick = {
                        if (showRemoveCampsiteFields) {
                            onRemoveCampsite(campsite)
                            showRemoveCampsiteFields = false
                        } else if (navController != null) {
                            navController.navigate("campsiteDetails/${campsite.id}")
                        }
                    }
                )
            }
        }
    }
    repository.searchQuery = searchBarText
    repository.selectedLocation = filterLocation
    repository.minGuests = filterGuests.toIntOrNull()?.coerceAtLeast(0) ?: 0
}

@Preview(showBackground = true)
@Composable
fun CampsiteScreenPreview() {
    val repo = CampsiteRepositoryStud()
    repo.addCampsite(Campsite(name = "Camp Melody", id = "1"))
    repo.addCampsite(Campsite(name = "Bingus", id = "2"))
    repo.addCampsite(Campsite(name = "Balls", id = "3"))
    CampsiteAppTheme {
        CampsiteScreen(
            repository = repo,
            onRemoveCampsite = { _ -> },
            onBack = {},
            isAdmin = true,
            navController = null
        )
    }
}

/**
 * In-memory campsite repository used by the screen preview.
 * Stores campsites locally without Firestore access; its list does not apply search filters.
 */
class CampsiteRepositoryStud : CampsiteRepo {
    private val _campsites = mutableStateListOf<Campsite>()

    override var searchQuery: String by mutableStateOf("")
    override var minGuests: Int by mutableIntStateOf(0)
    override var selectedLocation: String by mutableStateOf("")
    override var selectedDate: Date by mutableStateOf(Date(0L))

    override val campsites: List<Campsite>
        get() = _campsites

    /**
     * Adds a campsite to the local preview list.
     *
     * @param campsite The campsite to add
     */
    override fun addCampsite(campsite: Campsite) {
        _campsites.add(campsite)
    }

    /**
     * Removes a campsite from the local preview list.
     *
     * @param campsite The campsite to remove
     */
    override fun removeCampsite(campsite: Campsite) {
        _campsites.remove(campsite)
    }

    /**
     * Gets the preview campsites owned by a user.
     *
     * @param ownerId The owner's user ID
     * @return The matching campsites
     */
    override fun getCampsitesByOwner(ownerId: String): List<Campsite> {
        return _campsites.filter { it.ownerId == ownerId }
    }
}