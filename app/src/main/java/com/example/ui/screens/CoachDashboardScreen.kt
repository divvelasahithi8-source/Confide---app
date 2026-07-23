package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.CoachDashboardViewModel
import com.example.ui.theme.EditorialAudio
import com.example.ui.theme.EditorialBackground
import com.example.ui.theme.EditorialBorder
import com.example.ui.theme.EditorialBrand
import com.example.ui.theme.EditorialBusy
import com.example.ui.theme.EditorialGold
import com.example.ui.theme.EditorialInk
import com.example.ui.theme.EditorialInkSoft
import com.example.ui.theme.EditorialSurface
import com.example.ui.theme.EditorialVideo

@Composable
fun CoachDashboardScreen(
    coachViewModel: CoachDashboardViewModel,
    onSwitchRole: (String) -> Unit
) {
    val coachProfile by coachViewModel.coachProfile.collectAsState()
    val activeSession by coachViewModel.activeSession.collectAsState()
    val recentSessions by coachViewModel.recentSessions.collectAsState()
    val stats by coachViewModel.stats.collectAsState()

    val context = LocalContext.current
    val imageResId = remember(coachProfile?.photoUrl) {
        val photoName = coachProfile?.photoUrl ?: ""
        val id = context.resources.getIdentifier(photoName, "drawable", context.packageName)
        if (id != 0) id else com.example.R.drawable.ic_launcher_foreground
    }

    Scaffold(
        containerColor = EditorialBackground
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))

                // Header & Role Switcher
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Coach Console",
                            style = MaterialTheme.typography.headlineMedium,
                            fontFamily = FontFamily.Serif,
                            color = EditorialInk
                        )
                        Text(
                            text = "Manage live calls & earnings",
                            style = MaterialTheme.typography.bodySmall,
                            color = EditorialInkSoft
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSwitchRole("user") },
                        color = EditorialBrand
                    ) {
                        Text(
                            text = "Switch to User",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Coach Profile Card & Availability Toggle
            item {
                coachProfile?.let { coach ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = EditorialSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                            ) {
                                Image(
                                    painter = painterResource(id = imageResId),
                                    contentDescription = coach.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = coach.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = FontFamily.Serif,
                                        color = EditorialInk
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Verified",
                                        tint = EditorialGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "${coach.category} • Rating ${coach.rating}★",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EditorialInkSoft
                                )
                            }

                            // Availability Toggle (Disabled mid-call)
                            Column(horizontalAlignment = Alignment.End) {
                                val isAvailable = coach.callStatus == "available"
                                Text(
                                    text = if (isAvailable) "Available" else "Away",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAvailable) EditorialAudio else EditorialBusy
                                )
                                Switch(
                                    checked = isAvailable,
                                    onCheckedChange = { coachViewModel.toggleAvailability(coach) },
                                    enabled = activeSession == null,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EditorialAudio,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = EditorialBusy
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Active Session Card (If mid-call or chat)
            item {
                activeSession?.let { session ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = EditorialBrand),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(Color.White)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "LIVE SESSION ACTIVE",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Text(
                                    text = "₹${session.ratePerMinute}/min",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Caller: Aarav Sharma",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = FontFamily.Serif,
                                color = Color.White
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "Mode: ${session.mode.uppercase()} • Billed Minutes: ${session.minutesBilled}m",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )

                            Spacer(modifier = Modifier.height(14.dp))

                            Button(
                                onClick = { coachViewModel.endActiveSession(session.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(imageVector = Icons.Default.CallEnd, contentDescription = null, tint = EditorialBrand)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("End Session", color = EditorialBrand, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Stats Grid
            item {
                Text(
                    text = "Earnings Overview",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    color = EditorialInk
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "This Week",
                        value = "₹${stats.weekEarnings.toInt()}",
                        icon = Icons.Default.MonetizationOn,
                        color = EditorialGold
                    )
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "Minutes Served",
                        value = "${stats.minutesServed} min",
                        icon = Icons.Default.Schedule,
                        color = EditorialAudio
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "Sessions",
                        value = "${stats.sessionCount}",
                        icon = Icons.Default.Call,
                        color = EditorialVideo
                    )
                    StatBox(
                        modifier = Modifier.weight(1f),
                        title = "All-Time",
                        value = "₹${stats.allTimeEarnings.toInt()}",
                        icon = Icons.Default.MonetizationOn,
                        color = EditorialBrand
                    )
                }
            }

            // Recent Sessions List
            item {
                Text(
                    text = "Recent Sessions (Last 10)",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = FontFamily.Serif,
                    color = EditorialInk
                )
            }

            if (recentSessions.isEmpty()) {
                item {
                    Text(
                        text = "No recent sessions logged yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = EditorialInkSoft,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(recentSessions) { s ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = EditorialSurface),
                        border = androidx.compose.foundation.BorderStroke(1.dp, EditorialBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val modeIcon = when (s.mode) {
                                    "video" -> Icons.Default.Videocam
                                    "chat" -> Icons.Default.ChatBubble
                                    else -> Icons.Default.Call
                                }
                                val modeColor = when (s.mode) {
                                    "video" -> EditorialVideo
                                    "chat" -> EditorialBrand
                                    else -> EditorialAudio
                                }

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(modeColor.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = modeIcon, contentDescription = null, tint = modeColor)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "Session • ${s.mode.uppercase()}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EditorialInk
                                    )
                                    Text(
                                        text = "${s.minutesBilled} min • ₹${s.ratePerMinute}/min",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EditorialInkSoft
                                    )
                                }
                            }

                            Text(
                                text = "+₹${s.amountCharged.toInt()}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EditorialAudio
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun StatBox(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = EditorialSurface),
        border = androidx.compose.foundation.BorderStroke(1.dp, EditorialBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = EditorialInk
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = EditorialInkSoft
            )
        }
    }
}
