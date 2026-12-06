package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Role

@Composable
fun ComponentGalleryScreen(
    role: Role = Role.PASSENGER
) {
    ExitTheme(role = role) {
        val snackbarHostState = remember { SnackbarHostState() }
        var textValue by remember { mutableStateOf("") }
        var passwordValue by remember { mutableStateOf("") }
        var selectedNavRoute by remember { mutableStateOf("home") }

        ExitScreenScaffold(
            statusBarTone = StatusBarTone.Dark,
            bottomBar = {
                ExitBottomBar(
                    currentRoute = selectedNavRoute,
                    onTabSelected = { selectedNavRoute = it }
                )
            },
            snackbarHost = { ExitSnackbarHost(hostState = snackbarHostState) }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(ExitColors.Night)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                AuthHeader(
                    title = "Component Gallery",
                    subtitle = "All Tier A UI Components (${role.name} Role)",
                    kicker = "DESIGN SYSTEM V1"
                )

                Kicker(text = "BUTTONS & FAB", variant = KickerVariant.Role)

                ExitButton(text = "Primary Role Button", onClick = {})
                ExitButton(text = "Dark Button", onClick = {}, variant = ButtonVariant.Dark)
                ExitButton(text = "Acid Button", onClick = {}, variant = ButtonVariant.Acid)
                ExitButton(text = "Danger Button", onClick = {}, variant = ButtonVariant.Danger)
                ExitOutlineButton(
                    text = "Outline Button",
                    onClick = {},
                    borderColor = ExitColors.PineBorder,
                    contentColor = ExitColors.White
                )

                ButtonRow {
                    BackButton(onClick = {}, dark = true)
                    CallCircle(onClick = {})
                    RideFab(onClick = {})
                    IconAction(icon = ExitIcons.Compass, onClick = {}, bg = ExitColors.Pine, tint = ExitColors.Acid)
                    HeroCircle(icon = ExitIcons.Auto, bg = ExitColors.Pine, tint = ExitColors.Acid)
                }

                Kicker(text = "INPUTS & OTP", variant = KickerVariant.Role)

                ExitTextField(
                    value = textValue,
                    onValueChange = { textValue = it },
                    label = "PHONE NUMBER",
                    placeholder = "9876543210",
                    dark = true
                )

                PasswordField(
                    value = passwordValue,
                    onValueChange = { passwordValue = it },
                    dark = true
                )

                OtpInput(
                    otpValue = "4821",
                    onOtpChange = {},
                    dark = true
                )

                Kicker(text = "ROUTE PREVIEW & FARE", variant = KickerVariant.Role)

                RoutePreview(
                    pickup = LatLng(11.8745, 75.3704),
                    destination = LatLng(11.8900, 75.3900),
                    standLocation = LatLng(11.8700, 75.3650)
                )

                FareStrip(
                    fare = "85.00",
                    distanceKm = 6.4,
                    dark = true
                )

                Kicker(text = "CARDS & TICKETS", variant = KickerVariant.Role)

                StandBox(
                    standName = "Kannur Old Bus Stand",
                    queuePosition = 2,
                    distanceMeters = 400,
                    driverCount = 8,
                    dark = true
                )

                PersonCard(
                    name = "Rajesh Kumar",
                    roleTitle = "DRIVER",
                    vehicleInfo = "KL-13-AB-4821 · Bajaj RE",
                    rating = 4.8,
                    phone = "9876543210",
                    dark = true
                )

                CodeTicket(otp = "4821")

                WaitPanel(statusText = "Finding you a driver...")

                Kicker(text = "PILLS & STATUS", variant = KickerVariant.Role)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LiveDot()
                    StatusPill(text = "ACCEPTED", bgColor = ExitColors.Pine, textColor = ExitColors.Acid)
                    NewBadge()
                }

                OfflineBanner(visible = true)

                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Preview(name = "Passenger Role Gallery", showBackground = true)
@Composable
fun PassengerComponentGalleryPreview() {
    ComponentGalleryScreen(role = Role.PASSENGER)
}

@Preview(name = "Driver Role Gallery", showBackground = true)
@Composable
fun DriverComponentGalleryPreview() {
    ComponentGalleryScreen(role = Role.DRIVER)
}
