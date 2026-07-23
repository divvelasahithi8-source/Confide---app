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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CoachEntity
import com.example.data.model.UserEntity
import com.example.ui.CafeViewModel
import com.example.ui.WalletDialogState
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
fun CafeFeedScreen(
    user: UserEntity?,
    cafeViewModel: CafeViewModel,
    onOpenCallScreen: (sessionId: String) -> Unit,
    onOpenChatScreen: (roomId: String) -> Unit,
    onSwitchRole: (String) -> Unit
) {
    val selectedCategory by cafeViewModel.selectedCategory.collectAsState()
    val coaches by cafeViewModel.coaches.collectAsState()
    val walletDialogState by cafeViewModel.walletDialogState.collectAsState()
    val activeCallSessionId by cafeViewModel.activeCallSessionId.collectAsState()
    val activeChatRoom by cafeViewModel.activeChatRoom.collectAsState()

    var showRechargeModal by remember { mutableStateOf(false) }

    // Navigate to call if created
    activeCallSessionId?.let { id ->
        onOpenCallScreen(id)
        cafeViewModel.clearActiveCall()
    }

    // Navigate to chat if created
    activeChatRoom?.let { (roomId, _) ->
        onOpenChatScreen(roomId)
        cafeViewModel.clearActiveChat()
    }

    Scaffold(
        containerColor = EditorialBackground,
        topBar = {
            CafeTopAppBar(
                user = user,
                onRechargeClick = { showRechargeModal = true },
                onSwitchRole = onSwitchRole
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Category Filter Tabs
            CategoryFilterBar(
                selectedCategory = selectedCategory,
                onCategorySelect = { cafeViewModel.selectCategory(it) }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Feed List
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                items(coaches, key = { it.id }) { coach ->
                    CoachSpotlightCard(
                        coach = coach,
                        onAudioClick = { cafeViewModel.attemptStartSession(user, coach, "audio") },
                        onVideoClick = { cafeViewModel.attemptStartSession(user, coach, "video") },
                        onChatClick = { cafeViewModel.attemptStartSession(user, coach, "chat") }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }

    // Wallet Recharge Modal
    if (showRechargeModal && user != null) {
        RechargeWalletDialog(
            currentBalance = user.walletBalance,
            onDismiss = { showRechargeModal = false },
            onAddCredit = { amount ->
                cafeViewModel.addDemoWalletCredit(user.id, amount)
            }
        )
    }

    // No Balance / Low Balance Dialogs
    when (val state = walletDialogState) {
        is WalletDialogState.NoBalance -> {
            AlertDialog(
                onDismissRequest = { cafeViewModel.dismissWalletDialog() },
                containerColor = EditorialSurface,
                title = {
                    Text(
                        text = "Insufficient Wallet Credit",
                        fontFamily = FontFamily.Serif,
                        color = EditorialInk
                    )
                },
                text = {
                    Text(
                        text = "A minimum balance of ₹${state.requiredMinAmount.toInt()} is required to start a ${state.mode} session with ${state.coachName}. Please top up your wallet balance.",
                        color = EditorialInkSoft
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            cafeViewModel.dismissWalletDialog()
                            showRechargeModal = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EditorialBrand)
                    ) {
                        Text("Add Credit")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { cafeViewModel.dismissWalletDialog() }) {
                        Text("Cancel", color = EditorialInkSoft)
                    }
                }
            )
        }
        is WalletDialogState.LowBalance -> {
            AlertDialog(
                onDismissRequest = { cafeViewModel.dismissWalletDialog() },
                containerColor = EditorialSurface,
                title = {
                    Text(
                        text = "Low Wallet Balance Warning",
                        fontFamily = FontFamily.Serif,
                        color = EditorialInk
                    )
                },
                text = {
                    Text(
                        text = "Your current balance is ₹${state.currentBalance.toInt()}. This covers less than 2 minutes of this session. Would you like to add credit now or continue?",
                        color = EditorialInkSoft
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            cafeViewModel.dismissWalletDialog()
                            showRechargeModal = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EditorialBrand)
                    ) {
                        Text("Add Credit")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            user?.let { u ->
                                cafeViewModel.startSessionConfirmed(u.id, state.coach, state.mode)
                            }
                        }
                    ) {
                        Text("Continue Anyway", color = EditorialInk)
                    }
                }
            )
        }
        WalletDialogState.None -> {}
    }
}

@Composable
fun CafeTopAppBar(
    user: UserEntity?,
    onRechargeClick: () -> Unit,
    onSwitchRole: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Confide Café",
                style = MaterialTheme.typography.headlineMedium,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = EditorialInk
            )
            Text(
                text = "Coaches • Astrologers • Listeners",
                style = MaterialTheme.typography.labelMedium,
                color = EditorialInkSoft
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Role switcher pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable {
                        val targetRole = if (user?.role == "coach") "user" else "coach"
                        onSwitchRole(targetRole)
                    },
                color = EditorialInk.copy(alpha = 0.08f)
            ) {
                Text(
                    text = if (user?.role == "coach") "Mode: Coach" else "Mode: User",
                    style = MaterialTheme.typography.labelSmall,
                    color = EditorialInk,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Wallet Balance Chip
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onRechargeClick() },
                color = EditorialGold,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "₹${user?.walletBalance?.toInt() ?: 0}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryFilterBar(
    selectedCategory: String,
    onCategorySelect: (String) -> Unit
) {
    val categories = listOf("All", "Coach", "Astrologer", "Listener")

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories) { category ->
            val isSelected = selectedCategory == category
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCategorySelect(category) },
                color = if (isSelected) EditorialBrand else EditorialSurface,
                border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, EditorialBorder)
            ) {
                Text(
                    text = category,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) Color.White else EditorialInk,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
fun CoachSpotlightCard(
    coach: CoachEntity,
    onAudioClick: () -> Unit,
    onVideoClick: () -> Unit,
    onChatClick: () -> Unit
) {
    val context = LocalContext.current
    val imageResId = remember(coach.photoUrl) {
        val id = context.resources.getIdentifier(coach.photoUrl, "drawable", context.packageName)
        if (id != 0) id else com.example.R.drawable.ic_launcher_foreground
    }

    val isBusy = coach.callStatus == "busy" || coach.callStatus == "away"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, EditorialBorder, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = EditorialSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            // Hero Photo Section (~60% height)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                Image(
                    painter = painterResource(id = imageResId),
                    contentDescription = coach.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark Gradient Scrim overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                ),
                                startY = 100f
                            )
                        )
                )

                // Top badges (Verified & Category tag)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (coach.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = EditorialGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                            }
                            Text(
                                text = coach.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.4f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.StarOutline,
                            contentDescription = "Save",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // Bottom Info overlaid on photo
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = coach.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontFamily = FontFamily.Serif,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Rating",
                            tint = EditorialGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${coach.rating} (${coach.reviewCount})",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "• Response ${coach.responseTime}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            // Pull-quote Section
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "\"${coach.quote}\"",
                    style = MaterialTheme.typography.bodyMedium,
                    fontFamily = FontFamily.Serif,
                    fontStyle = FontStyle.Italic,
                    color = EditorialInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Three Action Pill Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Audio Action Pill
                    ActionButtonPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Call,
                        label = "Audio",
                        priceText = if (isBusy) "Free in ${coach.estimatedFreeInMinutes}m" else "₹${coach.audioRate}/m",
                        accentColor = if (isBusy) EditorialBusy else EditorialAudio,
                        isDisabled = isBusy,
                        onClick = onAudioClick
                    )

                    // Video Action Pill
                    ActionButtonPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.Videocam,
                        label = "Video",
                        priceText = if (isBusy) "Free in ${coach.estimatedFreeInMinutes}m" else "₹${coach.videoRate}/m",
                        accentColor = if (isBusy) EditorialBusy else EditorialVideo,
                        isDisabled = isBusy,
                        onClick = onVideoClick
                    )

                    // Chat Action Pill (Chat remains accessible)
                    ActionButtonPill(
                        modifier = Modifier.weight(1f),
                        icon = Icons.Default.ChatBubble,
                        label = "Chat",
                        priceText = "₹${coach.chatRate}/m",
                        accentColor = EditorialBrand,
                        isDisabled = false,
                        onClick = onChatClick
                    )
                }
            }
        }
    }
}

@Composable
fun ActionButtonPill(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    priceText: String,
    accentColor: Color,
    isDisabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Price tag above pill
        Text(
            text = priceText,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (isDisabled) EditorialInkSoft else accentColor,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .clickable(enabled = !isDisabled) { onClick() },
            color = if (isDisabled) EditorialBusy.copy(alpha = 0.2f) else accentColor.copy(alpha = 0.12f),
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = if (isDisabled) EditorialBusy else accentColor
            )
        ) {
            Row(
                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isDisabled) EditorialBusy else accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDisabled) EditorialBusy else accentColor
                )
            }
        }
    }
}
