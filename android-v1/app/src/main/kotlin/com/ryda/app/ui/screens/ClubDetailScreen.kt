package com.ryda.app.ui.screens

import android.app.Activity
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ryda.app.R
import com.ryda.app.core.models.Club
import com.ryda.app.core.models.ClubRideSession
import com.ryda.app.core.models.CommunityPost
import com.ryda.app.core.models.PostCreateRequest
import com.ryda.app.core.models.Ride
import com.ryda.app.data.repository.RydaRepository
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClubDetailScreen(
    club: Club,
    repository: RydaRepository,
    onBackClick: () -> Unit,
    onOpenGroupInfo: (Club) -> Unit = {},
    onOpenClubRide: (Club, ClubRideSession) -> Unit = { _, _ -> },
    onCreateClubRide: (Club) -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val currentProfile by repository.riderProfile.collectAsState()
    val completedRides by repository.completedRides.collectAsState()
    var currentClub by remember { mutableStateOf(club) }
    var clubPosts by remember { mutableStateOf<List<CommunityPost>>(emptyList()) }
    var isLoadingFeed by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0 = Feed (Default), 1 = Events, 2 = Club Rides
    var clubEvents by remember { mutableStateOf<List<com.ryda.app.core.models.RidingEvent>>(emptyList()) }
    var isLoadingClubEvents by remember { mutableStateOf(false) }
    var clubEventsError by remember { mutableStateOf<String?>(null) }
    var upcomingClubRides by remember { mutableStateOf<List<ClubRideSession>>(emptyList()) }
    var previousClubRides by remember { mutableStateOf<List<ClubRideSession>>(emptyList()) }
    var isLoadingClubRides by remember { mutableStateOf(false) }
    var clubRidesError by remember { mutableStateOf<String?>(null) }
    var isGeneratingInvite by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showLeaveClubDialog by remember { mutableStateOf(false) }

    var showCreatePostSheet by remember { mutableStateOf(false) }
    var completedRidesForPost by remember { mutableStateOf<List<Ride>>(emptyList()) }

    LaunchedEffect(club.id) {
        repository.getClubDetail(club.id).getOrNull()?.let { refreshed ->
            currentClub = refreshed
        }
        isLoadingFeed = true
        try {
            val feed = repository.getCommunityFeed("discover", clubId = club.id)
            clubPosts = feed.filter { post ->
                post.clubId == club.id
            }
        } catch (_: Exception) {
            clubPosts = emptyList()
        } finally {
            isLoadingFeed = false
        }
        isLoadingClubEvents = true
        clubEventsError = null
        repository.getClubEvents(club.id)
            .onSuccess { events ->
                clubEvents = events
            }
            .onFailure { err ->
                clubEventsError = err.message
            }
        isLoadingClubEvents = false
        isLoadingClubRides = true
        clubRidesError = null
        repository.getClubRides(club.id, section = "upcoming")
            .onSuccess { sessions ->
                upcomingClubRides = sessions
            }
            .onFailure { err ->
                clubRidesError = err.message
            }
        repository.getClubRides(club.id, section = "previous")
            .onSuccess { sessions ->
                previousClubRides = sessions
            }
            .onFailure { err ->
                if (clubRidesError == null) clubRidesError = err.message
            }
        isLoadingClubRides = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
    ) {
        // Banner Header Block
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
        ) {
            // Club Banner Cover or Default Fallback
            if (currentClub.bannerUrl.isNotBlank()) {
                AsyncImage(
                    model = currentClub.bannerUrl,
                    contentDescription = "Club Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_default_club_cover),
                    contentDescription = "Default Club Cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Dark Gradient Scrim Overlay for controls contrast
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Transparent,
                                AsphaltBlack.copy(alpha = 0.9f)
                            )
                        )
                    )
            )

            // Back Button & 3-Dot Overflow Menu
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { onBackClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }

                // Three-Dot Overflow Menu
                Box {
                    IconButton(
                        onClick = { showOverflowMenu = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "More Options",
                            tint = Color.White
                        )
                    }

                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        modifier = Modifier.background(CarbonDark)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Group Info", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                            leadingIcon = {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MotoOrange)
                            },
                            onClick = {
                                showOverflowMenu = false
                                onOpenGroupInfo(currentClub)
                            }
                        )

                        if (currentClub.myRole == "LEADER" || currentClub.myRole == "CO_LEADER") {
                            DropdownMenuItem(
                                text = { Text("Edit Club Details", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = MotoOrange)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    onOpenGroupInfo(currentClub)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Invite Member", color = TextPrimary, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    if (isGeneratingInvite) {
                                        CircularProgressIndicator(color = MotoOrange, modifier = Modifier.size(16.dp))
                                    } else {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = MotoOrange)
                                    }
                                },
                                enabled = !isGeneratingInvite,
                                onClick = {
                                    showOverflowMenu = false
                                    coroutineScope.launch {
                                        isGeneratingInvite = true
                                        val inviteUrl = repository.createClubInvite(currentClub.id)
                                        isGeneratingInvite = false
                                        if (!inviteUrl.isNullOrBlank()) {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "Join ${currentClub.name} on RYDA")
                                                putExtra(Intent.EXTRA_TEXT, "You've been invited to join ${currentClub.name} on RYDA! Open this link in RYDA:\n$inviteUrl")
                                            }
                                            val chooser = Intent.createChooser(shareIntent, "Invite Riders to ${currentClub.name}")
                                            if (context !is Activity) {
                                                chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                            }
                                            try {
                                                context.startActivity(chooser)
                                            } catch (e: Exception) {
                                                Toast.makeText(context, "Could not open share sheet: ${e.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        } else {
                                            Toast.makeText(context, "Failed to create invitation link. Only club leaders can generate links.", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                }
                            )
                        }

                        if (currentClub.isMember) {
                            DropdownMenuItem(
                                text = { Text("Leave Club", color = CrimsonRed, fontWeight = FontWeight.SemiBold) },
                                leadingIcon = {
                                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null, tint = CrimsonRed)
                                },
                                onClick = {
                                    showOverflowMenu = false
                                    showLeaveClubDialog = true
                                }
                            )
                        }
                    }
                }
            }

            // Club Avatar Logo & Role Badge / Join Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CarbonDark)
                        .border(2.dp, BorderSubtle, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (currentClub.logoUrl.isNotBlank()) {
                        AsyncImage(
                            model = currentClub.logoUrl,
                            contentDescription = "Club Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(imageVector = Icons.Default.Groups, contentDescription = null, tint = MotoOrange, modifier = Modifier.size(36.dp))
                    }
                }

                if (currentClub.isMember) {
                    val roleLabel = when (currentClub.myRole) {
                        "LEADER" -> "Leader"
                        "CO_LEADER" -> "Co-Leader"
                        else -> "Joined"
                    }
                    val isLeaderRole = currentClub.myRole == "LEADER" || currentClub.myRole == "CO_LEADER"
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(SurfaceCard)
                            .border(
                                1.dp,
                                if (isLeaderRole) MotoOrange.copy(alpha = 0.5f) else BorderSubtle,
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = roleLabel,
                            color = if (isLeaderRole) MotoOrange else TextSecondary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            coroutineScope.launch {
                                repository.toggleClubMembership(currentClub.id).fold(
                                    onSuccess = { res ->
                                        currentClub = currentClub.copy(
                                            isMember = res.isMember,
                                            membersCount = res.membersCount
                                        )
                                    },
                                    onFailure = { err ->
                                        android.widget.Toast.makeText(
                                            context,
                                            err.message ?: "Failed to update membership",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MotoOrange
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (currentClub.policy == "REQUEST") "Request to Join" else "Join Club",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Club Meta Header (Clean Title, Description, Location)
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
            Text(text = currentClub.name, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (currentClub.description.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = currentClub.description, color = TextSecondary, fontSize = 12.sp, lineHeight = 16.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(imageVector = Icons.Default.Place, contentDescription = null, tint = MotoOrange, modifier = Modifier.size(14.dp))
                Text(text = currentClub.city.ifBlank { "Mumbai" }, color = TextSecondary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Club Navigation Underline Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Club Feed (${clubPosts.size})",
                color = if (selectedTab == 0) MotoOrange else TextSecondary,
                style = Typography.labelMedium,
                fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { selectedTab = 0 }
                    .padding(bottom = 8.dp)
            )
            Text(
                text = "Club Events (${clubEvents.size})",
                color = if (selectedTab == 1) MotoOrange else TextSecondary,
                style = Typography.labelMedium,
                fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { selectedTab = 1 }
                    .padding(bottom = 8.dp)
            )
            Text(
                text = "Club Rides (${upcomingClubRides.size + previousClubRides.size})",
                color = if (selectedTab == 2) MotoOrange else TextSecondary,
                style = Typography.labelMedium,
                fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal,
                modifier = Modifier
                    .clickable { selectedTab = 2 }
                    .padding(bottom = 8.dp)
            )
        }

        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))

        // ── TAB CONTENT ────────────────────────────────────────────────────────
        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            if (selectedTab == 0) {
                // CLUB ACTIVITY FEED (DEFAULT)
                Column(modifier = Modifier.fillMaxSize()) {
                    if (currentClub.isMember) {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    completedRidesForPost = completedRides.ifEmpty { repository.getAllCompletedRides() }
                                    showCreatePostSheet = true
                                }
                            },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MotoOrange, contentColor = AsphaltBlack)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Post to Club Feed", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    if (isLoadingFeed) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MotoOrange)
                        }
                    } else if (clubPosts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(imageVector = Icons.Default.RssFeed, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("No club posts or ride stories yet", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text("Share a ride or announcement to start the community feed", color = TextSecondary, fontSize = 12.sp)
                            }
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 20.dp)
                        ) {
                            items(clubPosts, key = { it.id }) { post ->
                                val isOwnPost = currentProfile.username.isNotBlank() &&
                                    post.authorUsername.equals(currentProfile.username, ignoreCase = true)
                                CommunityPostCard(
                                    post = post,
                                    isOwnPost = isOwnPost,
                                    onLikeClick = {
                                        coroutineScope.launch {
                                            val res = repository.togglePostLike(post.id)
                                            if (res != null) {
                                                clubPosts = clubPosts.map {
                                                    if (it.id == post.id) it.copy(isLiked = res.isLiked, likesCount = res.likesCount) else it
                                                }
                                            }
                                        }
                                    },
                                    onFollowClick = {
                                        coroutineScope.launch {
                                            val res = repository.toggleRiderFollow(post.authorId)
                                            if (res != null) {
                                                clubPosts = clubPosts.map {
                                                    if (it.authorId == post.authorId) it.copy(isFollowingAuthor = res.isFollowing) else it
                                                }
                                            }
                                        }
                                    },
                                    onCommentsClick = {},
                                    onShareClick = {
                                        coroutineScope.launch {
                                            repository.logPostShare(post.id)
                                        }
                                        val shareIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "Check out ${post.authorDisplayName}'s ride on RYDA: ${post.caption}")
                                        }
                                        context.startActivity(Intent.createChooser(shareIntent, "Share Ride"))
                                    },
                                    onHideClick = {
                                        coroutineScope.launch {
                                            repository.hideCommunityPost(post.id).onSuccess {
                                                clubPosts = clubPosts.filterNot { it.id == post.id }
                                                Toast.makeText(context, "Post hidden", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onDeleteClick = {
                                        coroutineScope.launch {
                                            repository.deleteCommunityPost(post.id).onSuccess {
                                                clubPosts = clubPosts.filterNot { it.id == post.id }
                                                Toast.makeText(context, "Post deleted", Toast.LENGTH_SHORT).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Failed to delete post", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onReportClick = { reason ->
                                        coroutineScope.launch {
                                            repository.reportCommunityPost(post.id, reason).onSuccess {
                                                clubPosts = clubPosts.filterNot { it.id == post.id }
                                                Toast.makeText(context, "Post reported and hidden for admin review", Toast.LENGTH_SHORT).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Failed to report post", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    },
                                    onBlockClick = {
                                        coroutineScope.launch {
                                            repository.blockRider(post.authorId).onSuccess {
                                                clubPosts = clubPosts.filterNot { it.authorId == post.authorId }
                                                Toast.makeText(context, "Rider blocked", Toast.LENGTH_SHORT).show()
                                            }.onFailure { err ->
                                                Toast.makeText(context, err.message ?: "Failed to block rider", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            } else if (selectedTab == 1) {
                // CLUB EVENTS
                if (isLoadingClubEvents) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MotoOrange)
                    }
                } else if (clubEventsError != null) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(clubEventsError ?: "Failed to load events", style = Typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                        }
                    }
                } else if (clubEvents.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Event, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("No upcoming events scheduled", style = Typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text("Club events will be announced by club leaders.", style = Typography.bodySmall, color = TextSecondary)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(clubEvents, key = { it.id }) { event ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (event.isOfficial) MotoOrange.copy(alpha = 0.5f) else BorderSubtle)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (event.isOfficial) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(MotoOrange.copy(alpha = 0.2f))
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            ) {
                                                Text("NEXT OFFICIAL RALLY", style = Typography.labelSmall, color = MotoOrange, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text("CLUB MEET", style = Typography.labelSmall, color = TextSecondary)
                                        }
                                        Text(event.startTime.take(16), style = Typography.labelSmall.copy(fontFamily = StatFontFamily), color = TextPrimary)
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(event.title, style = Typography.titleMedium, color = TextPrimary)
                                    if (event.description.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(event.description, style = Typography.bodySmall, color = TextSecondary)
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = BorderSubtle.copy(alpha = 0.6f))
                                    Spacer(modifier = Modifier.height(10.dp))

                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (event.meetingPoint.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Place, contentDescription = null, tint = MotoOrange, modifier = Modifier.size(14.dp))
                                                Text("Meeting: ${event.meetingPoint}", style = Typography.bodySmall, color = TextSecondary)
                                            }
                                        }
                                        if (event.destination.isNotBlank()) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(Icons.Default.Flag, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(14.dp))
                                                Text("Destination: ${event.destination}", style = Typography.bodySmall, color = TextSecondary)
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Default.Group, contentDescription = null, tint = ForestGreen, modifier = Modifier.size(14.dp))
                                            Text("${event.confirmedCount} Riders Confirmed (Limit: ${event.riderLimit})", style = Typography.bodySmall, color = ForestGreen)
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(12.dp))

                                    // RSVP Controls
                                    var rsvpStatus by remember { mutableStateOf(event.myRsvp) }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                rsvpStatus = "GOING"
                                                coroutineScope.launch { repository.setEventRsvp(event.id, "GOING") }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = if (rsvpStatus == "GOING") MotoOrange else SurfaceCard)
                                        ) {
                                            Text(
                                                text = if (rsvpStatus == "GOING") "✓ Going (RSVP'd)" else "Going",
                                                style = Typography.labelSmall,
                                                color = if (rsvpStatus == "GOING") AsphaltBlack else TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }

                                        Button(
                                            onClick = {
                                                rsvpStatus = "INTERESTED"
                                                coroutineScope.launch { repository.setEventRsvp(event.id, "INTERESTED") }
                                            },
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = if (rsvpStatus == "INTERESTED") ElectricCyan else SurfaceCard)
                                        ) {
                                            Text(
                                                text = if (rsvpStatus == "INTERESTED") "★ Interested" else "Interested",
                                                style = Typography.labelSmall,
                                                color = if (rsvpStatus == "INTERESTED") AsphaltBlack else TextPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // CLUB RIDES (Scheduled & Active Sessions)
                Column(modifier = Modifier.fillMaxSize()) {
                    if (currentClub.myRole == "LEADER" || currentClub.myRole == "CO_LEADER") {
                        Button(
                            onClick = { onCreateClubRide(currentClub) },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MotoOrange, contentColor = AsphaltBlack)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule Club Ride", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                    when {
                        isLoadingClubRides -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = MotoOrange)
                            }
                        }
                        clubRidesError != null -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(clubRidesError!!, color = CrimsonRed, style = Typography.bodySmall)
                            }
                        }
                        upcomingClubRides.isEmpty() && previousClubRides.isEmpty() -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.TwoWheeler, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(48.dp))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("No club rides yet", style = Typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.SemiBold)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text("Club leaders can schedule group rides here.", style = Typography.bodySmall, color = TextSecondary)
                                }
                            }
                        }
                        else -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 16.dp)
                            ) {
                                item(key = "header_upcoming") {
                                    Text(
                                        "UPCOMING RIDES",
                                        style = Typography.labelSmall,
                                        color = ElectricCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (upcomingClubRides.isEmpty()) {
                                    item(key = "empty_upcoming") {
                                        Text(
                                            "No upcoming club rides scheduled.",
                                            style = Typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                } else {
                                    items(upcomingClubRides, key = { "upcoming_${it.id}" }) { session ->
                                        ClubRideSummaryCard(
                                            session = session,
                                            isHistorical = false,
                                            onClick = { onOpenClubRide(currentClub, session) }
                                        )
                                    }
                                }

                                item(key = "divider_history") {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        thickness = 1.dp,
                                        color = BorderSubtle
                                    )
                                }

                                item(key = "header_previous") {
                                    Text(
                                        "PREVIOUS RIDES",
                                        style = Typography.labelSmall,
                                        color = TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (previousClubRides.isEmpty()) {
                                    item(key = "empty_previous") {
                                        Text(
                                            "No completed or expired club rides yet.",
                                            style = Typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                } else {
                                    items(previousClubRides, key = { "previous_${it.id}" }) { session ->
                                        ClubRideSummaryCard(
                                            session = session,
                                            isHistorical = true,
                                            onClick = { onOpenClubRide(currentClub, session) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLeaveClubDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveClubDialog = false },
            containerColor = CarbonDark,
            title = { Text("Leave ${currentClub.name}?", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "You will lose access to this club's feed and group ride sessions unless you rejoin.",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showLeaveClubDialog = false
                    coroutineScope.launch {
                        repository.toggleClubMembership(currentClub.id).fold(
                            onSuccess = { res ->
                                currentClub = currentClub.copy(
                                    isMember = res.isMember,
                                    membersCount = res.membersCount
                                )
                                if (!res.isMember) {
                                    Toast.makeText(context, "Left ${currentClub.name}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            onFailure = { err ->
                                Toast.makeText(context, err.message ?: "Failed to leave club", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
                }) {
                    Text("Leave Club", color = CrimsonRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLeaveClubDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    if (showCreatePostSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCreatePostSheet = false },
            containerColor = CarbonDark
        ) {
            CreatePostSheetContent(
                completedRides = completedRidesForPost,
                clubId = currentClub.id,
                clubName = currentClub.name,
                onPublish = { req ->
                    coroutineScope.launch {
                        showCreatePostSheet = false
                        try {
                            val reqWithClub = req.copy(clubId = currentClub.id)
                            val created = repository.createCommunityPost(reqWithClub)
                            if (created != null) {
                                isLoadingFeed = true
                                val feed = repository.getCommunityFeed("discover", clubId = currentClub.id)
                                clubPosts = feed.filter { it.clubId == currentClub.id || it.authorId == created.authorId }
                                isLoadingFeed = false
                                Toast.makeText(context, "Posted to Club Feed!", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, e.message ?: "Failed to post to Club Feed", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onCancel = { showCreatePostSheet = false }
            )
        }
    }
}

@Composable
private fun ClubRideSummaryCard(
    session: ClubRideSession,
    isHistorical: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = CarbonDark.copy(alpha = if (isHistorical) 0.78f else 1f)),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(session.status, sessionStatusColor(session.status))
                if (!isHistorical && session.myStatus != null) {
                    StatusPill(session.myStatus, participantStatusColor(session.myStatus))
                }
            }
            Text(session.title, style = Typography.titleMedium, color = TextPrimary)
            if (!isHistorical) {
                Text("Start: ${session.meetingPoint}", style = Typography.bodySmall, color = TextSecondary)
                Text("Dest: ${session.destination}", style = Typography.bodySmall, color = TextSecondary)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    formatClubRideTime(session.scheduledStart),
                    style = Typography.labelSmall.copy(fontFamily = StatFontFamily),
                    color = if (isHistorical) TextSecondary else ElectricCyan
                )
                if (!isHistorical) {
                    Text(
                        "${session.participantCount}/${session.maxParticipants} riders",
                        style = Typography.labelSmall,
                        color = ForestGreen
                    )
                }
            }
        }
    }
}
