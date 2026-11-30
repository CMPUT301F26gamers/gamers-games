package com.example.campsiteapp

// "Add minimal KDocs and Comments for the missing files listed"
// Documentation added by Codex (2026-11-30)
/*
 * Screen where an owner views and edits their campsite's details and price.
 * Also provides access to the campsite's QR code and booked dates.
 */

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.google.firebase.firestore.Blob
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campsiteapp.ui.theme.CampBackground
import com.example.campsiteapp.ui.theme.CampFieldGrey
import com.example.campsiteapp.ui.theme.CampGreen
import com.example.campsiteapp.ui.theme.CampGreenLight
import com.example.campsiteapp.ui.theme.CampsiteAppTheme
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType

@Composable
fun OwnerCampsiteDetailsScreen(
    campsite: Campsite,
    profile: Profile,
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    onUpdateDetails: (Campsite, Campsite) -> Unit,
    onViewBookedDates: () -> Unit = {},
    onSavePromoImage: (Blob, (Boolean) -> Unit) -> Unit = { _, _ -> }
) {
    val contentResolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    var promoImage by remember(campsite) { mutableStateOf(campsite.promoImage) }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            scope.launch {
                val image = withContext(Dispatchers.IO) {
                    decodeProfilePreview(contentResolver, uri)?.let { bitmap ->
                        val output = ByteArrayOutputStream()
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, output)
                        Blob.fromBytes(output.toByteArray())
                    }
                }
                if (image != null) {
                    onSavePromoImage(image) { ok -> if (ok) promoImage = image }
                }
            }
        }
    }
    var newCampsiteName by remember { mutableStateOf("") }
    var newCampsiteLocation by remember { mutableStateOf("") }
    var newOccupancy by remember { mutableStateOf("") }
    var newDescription by remember { mutableStateOf("") }
    var showEditFields by remember { mutableStateOf(false) }
    var newPrice by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(CampBackground)
            .verticalScroll(rememberScrollState())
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
                text = "Details",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        CampsitePhoto(
            picture = promoImage,
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .padding(horizontal = 16.dp)
        )

        Button(
            onClick = { photoPicker.launch("image/*") },
            colors = ButtonDefaults.buttonColors(
                containerColor = CampGreenLight,
                contentColor = Color.Black
            ),
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("uploadPhotoButton")
        ) {
            Text(if (promoImage == null) "Upload Photo" else "Change Photo")
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = CampFieldGrey,
                    shape = RoundedCornerShape(16.dp)
                )
                .statusBarsPadding()
                .height(350.dp)
                .padding(horizontal = 16.dp)
        ) {
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                Text(
                    text = "Campsite ID: " + campsite.id,
                    fontSize = 30.sp,
                    modifier = Modifier
                )
                Text(
                    text = "Name: " + campsite.name,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .testTag("campsiteName")
                )
                Text(
                    text = "Location: " + campsite.location,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .testTag("campsiteLocation")
                )
                Text(
                    text = "Maximum Occupancy: " + campsite.occupancy,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .testTag("campsiteOccupancy")
                )
                Text(
                    text = "Price: " + campsite.pricePerDayLabel(),
                    fontSize = 30.sp,
                    modifier = Modifier.testTag("campsitePrice")
                )
                Text(
                    text = "Rating: " + campsite.averageRating + "/5",
                    fontSize = 30.sp,
                    modifier = Modifier
                )
                Text(
                    text = campsite.description,
                    fontSize = 30.sp,
                    modifier = Modifier
                        .testTag("campsiteDescription")
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val qrBitmap = remember(campsite.id) { generateQRCode(campsite.id) }

        if (qrBitmap != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Campsite QR Code",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 18.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Image(
                    bitmap = qrBitmap.asImageBitmap(),
                    contentDescription = "Campsite QR Code",
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.White, RoundedCornerShape(8.dp))
                        .padding(8.dp)
                        .testTag("campsiteQrCodeImage"),
                    contentScale = ContentScale.Fit
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                onClick = onViewBookedDates,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampGreenLight,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .padding(vertical = 24.dp)
                    .testTag("bookedDatesButton")
            ) {
                Text(
                    text = "Booked Dates"
                )
            }
            Button(
                onClick = { showEditFields = !showEditFields},
                colors = ButtonDefaults.buttonColors(
                    containerColor = CampGreenLight,
                    contentColor = Color.Black
                ),
                modifier = Modifier
                    .padding(24.dp)
                    .testTag("editButton")
            ) {
                Text(
                    text = "Edit Details"
                )
            }
        }

        if (showEditFields) {
            Column(
                modifier = modifier.fillMaxSize()
            ) {
                TextField(
                    value = newCampsiteName,
                    onValueChange = { newCampsiteName = it },
                    label = { Text("Name") },
                    colors = fieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("newName")
                )
                TextField(
                    value = newCampsiteLocation,
                    onValueChange = { newCampsiteLocation = it },
                    label = { Text("Location") },
                    colors = fieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("newLocation")
                )
                TextField(
                    value = newOccupancy,
                    onValueChange = { newOccupancy = it },
                    label = { Text("Occupancy") },
                    colors = fieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("newOccupancy")
                )
                TextField(
                    value = newPrice,
                    onValueChange = { newPrice = it },
                    label = { Text("Price per day") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors(),
                    modifier = Modifier.weight(1f).testTag("newPrice")
                )
                TextField(
                    value = newDescription,
                    onValueChange = { newDescription = it },
                    label = { Text("Description") },
                    colors = fieldColors(),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("newDescription")
                )
                Button(
                    onClick = {
                        val price = if (newPrice.isBlank()) campsite.pricePerDay else newPrice.toDoubleOrNull()
                        if (newCampsiteName.isNotBlank() && newCampsiteLocation.isNotBlank() &&
                            newOccupancy.toIntOrNull() != null && newDescription.isNotBlank() &&
                            price != null && price >= 0.0
                        ) {
                            val updated = campsite.copy(
                                name = newCampsiteName,
                                location = newCampsiteLocation,
                                occupancy = newOccupancy.toInt(),
                                description = newDescription,
                                pricePerDay = price
                            )
                            onUpdateDetails(campsite, updated)
                            campsite.name = updated.name
                            campsite.location = updated.location
                            campsite.occupancy = updated.occupancy
                            campsite.description = updated.description
                            campsite.pricePerDay = updated.pricePerDay
                            showEditFields = !showEditFields
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CampGreenLight,
                        contentColor = Color.Black
                    ),
                    modifier = Modifier
                        .padding(24.dp)
                        .testTag("confirmButton")
                ) {
                    Text(
                        text = "Confirm"
                    )
                }
            }
        }
        Spacer(modifier = Modifier.weight(1f))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CampGreen)
                .statusBarsPadding()
                .height(56.dp)
        ) {

        }
    }
}

@Preview
@Composable
fun OwnerCampsiteDetailsScreenPreview() {
    CampsiteAppTheme {
        OwnerCampsiteDetailsScreen(
            campsite = Campsite(
                "1",
                "Balls",
                "Edmonton",
                occupancy = 4,
                description = "A beautiful campsite in the heart of Edmonton.",
                averageRating = 4.0
            ),
            profile = Profile(
                uid = "1"
            ),
            onBack = { },
            onUpdateDetails = { _, _ ->}
        )
    }
}