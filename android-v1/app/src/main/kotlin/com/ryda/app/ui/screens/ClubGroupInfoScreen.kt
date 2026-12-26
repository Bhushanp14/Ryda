package com.ryda.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ryda.app.R
import com.ryda.app.core.models.Club
import com.ryda.app.core.models.ClubMemberItem
import com.ryda.app.data.repository.RydaRepository
import com.ryda.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun ClubGroupInfoScreen(
    club: Club,
    repository: RydaRepository,
    onBackClick: () -> Unit,
    onLeaveClub: () -> Unit = {}
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var currentClub by remember { mutableStateOf(club) }
    var memberList by remember { mutableStateOf<List<ClubMemberItem>>(emptyList()) }
    var isLoadingMembers by remember { mutableStateOf(false) }
    var membersError by remember { mutableStateOf<String?>(null) }
    var isExpandedMembers by remember { mutableStateOf(false) }

    // Dialog States
    var showEditCoverDialog by remember { mutableStateOf(false) }
    var coverUrlInput by remember { mutableStateOf(currentClub.bannerUrl) }
    var isUpdatingCover by remember { mutableStateOf(false) }

    var showEditDetailsDialog by remember { mutableStateOf(false) }
    var editName by remember(currentClub.id) { mutableStateOf(currentClub.name) }
    var editDescription by remember(currentClub.id) { mutableStateOf(currentClub.description) }
    var editCity by remember(currentClub.id) { mutableStateOf(currentClub.city) }
    var editPolicy by remember(currentClub.id) { mutableStateOf(currentClub.policy) }
    var isSavingDetails by remember { mutableStateOf(false) }

    var memberSelectedForAction by remember { mutableStateOf<ClubMemberItem?>(null) }
    var showRemoveMemberDialog by remember { mutableStateOf(false) }
    var showTransferLeadershipDialog by remember { mutableStateOf(false) }
    var showLeaveClubDialog by remember { mutableStateOf(false) }
    var showDeleteClubDialog by remember { mutableStateOf(false) }

    val isLeaderOrCoLeader = currentClub.myRole == "LEADER" || currentClub.myRole == "CO_LEADER"
    val isLeader = currentClub.myRole == "LEADER"

    fun refreshMembers() {
        coroutineScope.launch {
            isLoadingMembers = true
            membersError = null
            repository.getClubMembers(currentClub.id)
                .onSuccess { list ->
                    memberList = list
                }
                .onFailure { err ->
                    membersError = err.message
                }
            isLoadingMembers = false
        }
    }

    LaunchedEffect(currentClub.id) {
        repository.getClubDetail(currentClub.id).getOrNull()?.let { refreshed ->
            currentClub = refreshed
        }
        refreshMembers()
    }

    val visibleMembers = if (isExpandedMembers) memberList else memberList.take(6)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AsphaltBlack)
            .verticalScroll(rememberScrollState())
    ) {
        // ── A. HEADER ──────────────────────────────────────────────────────────
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
        ) {
            // Prominent Cover Image with Default Fallback
            if (currentClub.bannerUrl.isNotBlank()) {
                AsyncImage(
                    model = currentClub.bannerUrl,
                    contentDescription = "Club Cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.ic_default_club_cover),
                    contentDescription = "Default Cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.65f),
                                Color.Transparent,
                                AsphaltBlack.copy(alpha = 0.95f)
                            )
                        )
                    )
            )

            // Back Button
            Box(
                modifier = Modifier
                    .padding(16.dp)
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { onBackClick() }
                    .align(Alignment.TopStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            // Edit Cover Affordance (Leader & Co-Leader only)
            if (isLeaderOrCoLeader) {
                Box(
                    modifier = Modifier
                        .padding(16.dp)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { showEditCoverDialog = true }
                        .align(Alignment.TopEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Edit Cover",
                        tint = MotoOrange,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Avatar & Title Overlay
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(68.dp)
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
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = MotoOrange,
                            modifier = Modifier.size(38.dp)
                        )
                    }
                }

                Column {
                    Text(
                        text = currentClub.name,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${currentClub.membersCount} Active Members",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // ── B. GROUP INFORMATION ───────────────────────────────────────────────
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "CLUB DETAILS",
                            color = MotoOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        if (isLeaderOrCoLeader) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SurfaceCard)
                                    .clickable {
                                        editName = currentClub.name
                                        editDescription = currentClub.description
                                        editCity = currentClub.city
                                        editPolicy = currentClub.policy
                                        showEditDetailsDialog = true
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Club Details",
                                    tint = MotoOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text("Edit", color = MotoOrange, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (currentClub.description.isNotBlank()) {
                        Text(
                            text = currentClub.description,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 18.sp
                        )
                    } else {
                        Text(
                            text = "No club description provided.",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                    }

                    HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Place,
                                contentDescription = null,
                                tint = MotoOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Location:", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = currentClub.city.ifBlank { "Mumbai" },
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (currentClub.policy == "INVITE_ONLY") Icons.Default.Lock else Icons.Default.Public,
                                contentDescription = null,
                                tint = if (currentClub.policy == "INVITE_ONLY") SafetyAmber else ForestGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("Joining Policy:", color = TextSecondary, fontSize = 12.sp)
                        }
                        Text(
                            text = if (currentClub.policy == "INVITE_ONLY") "Invite Only (Private)" else "Open Club",
                            color = if (currentClub.policy == "INVITE_ONLY") SafetyAmber else ForestGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── C. MEMBERS AND LEADERSHIP ────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "ROSTER (${memberList.size})",
                        color = MotoOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    if (isLoadingMembers) {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = MotoOrange, modifier = Modifier.size(24.dp))
                        }
                    } else if (membersError != null) {
                        Text(membersError!!, color = CrimsonRed, fontSize = 12.sp)
                    } else if (memberList.isEmpty()) {
                        Text("No members listed yet.", color = TextSecondary, fontSize = 12.sp)
                    } else {
                        visibleMembers.forEach { member ->
                            var showMemberMenu by remember { mutableStateOf(false) }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (member.avatarUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = member.avatarUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceCard),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = if (member.role == "LEADER") MotoOrange else (if (member.role == "CO_LEADER") ElectricCyan else TextSecondary),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column {
                                        Text(
                                            text = member.displayName.ifBlank { member.username },
                                            color = TextPrimary,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = "@${member.username}",
                                            color = TextSecondary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    // Role Badge
                                    val badgeBg = when (member.role) {
                                        "LEADER" -> MotoOrange.copy(alpha = 0.2f)
                                        "CO_LEADER" -> ElectricCyan.copy(alpha = 0.2f)
                                        else -> SurfaceCard
                                    }
                                    val badgeColor = when (member.role) {
                                        "LEADER" -> MotoOrange
                                        "CO_LEADER" -> ElectricCyan
                                        else -> TextSecondary
                                    }
                                    val badgeText = when (member.role) {
                                        "LEADER" -> "👑 LEADER"
                                        "CO_LEADER" -> "⭐ CO-LEADER"
                                        else -> "MEMBER"
                                    }

                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(badgeBg)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = badgeText,
                                            color = badgeColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    // Role Management Actions Dropdown
                                    val currentUsername by com.ryda.app.core.auth.TokenDataStore.getInstance(context).usernameFlow.collectAsState(initial = "")
                                    val isSelf = member.username.equals(currentUsername, ignoreCase = true)
                                    if (isLeaderOrCoLeader && member.role != "LEADER" && !isSelf) {
                                        Box {
                                            IconButton(
                                                onClick = { showMemberMenu = true },
                                                modifier = Modifier.size(28.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.MoreVert,
                                                    contentDescription = "Manage Member",
                                                    tint = TextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }

                                            DropdownMenu(
                                                expanded = showMemberMenu,
                                                onDismissRequest = { showMemberMenu = false },
                                                modifier = Modifier.background(CarbonDark)
                                            ) {
                                                if (member.role == "MEMBER") {
                                                    DropdownMenuItem(
                                                        text = { Text("Promote to Co-Leader", color = TextPrimary, fontSize = 12.sp) },
                                                        onClick = {
                                                            showMemberMenu = false
                                                            coroutineScope.launch {
                                                                val res = repository.updateClubMemberRole(currentClub.id, member.userId, "CO_LEADER")
                                                                if (res.isSuccess) {
                                                                    Toast.makeText(context, "${member.displayName} is now Co-Leader", Toast.LENGTH_SHORT).show()
                                                                    refreshMembers()
                                                                } else {
                                                                    Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to promote member", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }
                                                    )
                                                }

                                                if (member.role == "CO_LEADER" && isLeader) {
                                                    DropdownMenuItem(
                                                        text = { Text("Demote to Member", color = TextPrimary, fontSize = 12.sp) },
                                                        onClick = {
                                                            showMemberMenu = false
                                                            coroutineScope.launch {
                                                                val res = repository.updateClubMemberRole(currentClub.id, member.userId, "MEMBER")
                                                                if (res.isSuccess) {
                                                                    Toast.makeText(context, "${member.displayName} demoted to Member", Toast.LENGTH_SHORT).show()
                                                                    refreshMembers()
                                                                } else {
                                                                    Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to demote co-leader", Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        }
                                                    )
                                                }

                                                if (isLeader) {
                                                    DropdownMenuItem(
                                                        text = { Text("Transfer Leadership 👑", color = SafetyAmber, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                                        onClick = {
                                                            showMemberMenu = false
                                                            memberSelectedForAction = member
                                                            showTransferLeadershipDialog = true
                                                        }
                                                    )
                                                }

                                                DropdownMenuItem(
                                                    text = { Text("Remove from Club", color = CrimsonRed, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                                    onClick = {
                                                        showMemberMenu = false
                                                        memberSelectedForAction = member
                                                        showRemoveMemberDialog = true
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (memberList.size > 6) {
                            HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))
                            TextButton(
                                onClick = { isExpandedMembers = !isExpandedMembers },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (isExpandedMembers) "Show Fewer Members ▲" else "See All Members (${memberList.size}) ▼",
                                    color = ElectricCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── D. CLUB MANAGEMENT & GOVERNANCE ──────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CarbonDark),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "CLUB GOVERNANCE",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )

                    if (isLeaderOrCoLeader) {
                        Text(
                            text = "As a Club Leader, you can manage invitations, events, and live group ride sessions.",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }

                    if (currentClub.isMember) {
                        Button(
                            onClick = { showLeaveClubDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceCard,
                                contentColor = CrimsonRed
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Leave Club", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }

                    if (isLeader) {
                        HorizontalDivider(color = BorderSubtle.copy(alpha = 0.5f))

                        Text(
                            text = "• Club deletion is permitted only when you are the sole remaining member (1 member).\n• Leaders must transfer leadership before leaving a club with active members.",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        val canDelete = currentClub.membersCount <= 1
                        Button(
                            onClick = {
                                if (canDelete) {
                                    showDeleteClubDialog = true
                                } else {
                                    Toast.makeText(
                                        context,
                                        "Cannot delete club while other members exist. Transfer leadership or remove members first.",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = canDelete,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CrimsonRed.copy(alpha = 0.2f),
                                contentColor = CrimsonRed,
                                disabledContainerColor = SurfaceCard.copy(alpha = 0.5f),
                                disabledContentColor = TextSecondary.copy(alpha = 0.5f)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Delete Club", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // ── DIALOGS ──────────────────────────────────────────────────────────────

    // Edit Club Details Dialog (Leader & Co-Leader)
    if (showEditDetailsDialog) {
        AlertDialog(
            onDismissRequest = { if (!isSavingDetails) showEditDetailsDialog = false },
            containerColor = CarbonDark,
            title = {
                Text("Edit Club Details", color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Club Name", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = MotoOrange,
                            unfocusedBorderColor = BorderSubtle
                        )
                    )
                    OutlinedTextField(
                        value = editCity,
                        onValueChange = { editCity = it },
                        label = { Text("City / Chapter", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = MotoOrange,
                            unfocusedBorderColor = BorderSubtle
                        )
                    )
                    OutlinedTextField(
                        value = editDescription,
                        onValueChange = { editDescription = it },
                        label = { Text("Description", fontSize = 12.sp) },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            focusedBorderColor = MotoOrange,
                            unfocusedBorderColor = BorderSubtle
                        )
                    )
                    Text("Joining Policy", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("OPEN" to "Open", "INVITE_ONLY" to "Invite only").forEach { (key, label) ->
                            val selected = editPolicy == key
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (selected) MotoOrange.copy(alpha = 0.2f) else SurfaceCard)
                                    .border(
                                        1.dp,
                                        if (selected) MotoOrange else BorderSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { editPolicy = key }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) MotoOrange else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSavingDetails && editName.isNotBlank() && editCity.isNotBlank(),
                    onClick = {
                        isSavingDetails = true
                        coroutineScope.launch {
                            repository.updateClubDetails(
                                clubId = currentClub.id,
                                name = editName,
                                description = editDescription,
                                city = editCity,
                                policy = editPolicy
                            ).onSuccess { updated ->
                                currentClub = updated
                                isSavingDetails = false
                                showEditDetailsDialog = false
                                Toast.makeText(context, "Club details updated", Toast.LENGTH_SHORT).show()
                            }.onFailure { err ->
                                isSavingDetails = false
                                Toast.makeText(context, err.message ?: "Failed to update club details", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MotoOrange, contentColor = AsphaltBlack)
                ) {
                    if (isSavingDetails) {
                        CircularProgressIndicator(color = AsphaltBlack, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Save", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSavingDetails,
                    onClick = { showEditDetailsDialog = false }
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }

    // Edit Cover URL Dialog
    if (showEditCoverDialog) {
        AlertDialog(
            onDismissRequest = { if (!isUpdatingCover) showEditCoverDialog = false },
            title = { Text("Update Club Cover Image", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Enter image URL for club banner cover:", color = TextSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = coverUrlInput,
                        onValueChange = { coverUrlInput = it },
                        label = { Text("Cover Image URL") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            isUpdatingCover = true
                            val res = repository.updateClubCover(currentClub.id, coverUrlInput.trim())
                            isUpdatingCover = false
                            if (res.isSuccess) {
                                currentClub = res.getOrNull() ?: currentClub
                                showEditCoverDialog = false
                                Toast.makeText(context, "Cover image updated successfully!", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to update cover", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    enabled = !isUpdatingCover,
                    colors = ButtonDefaults.buttonColors(containerColor = MotoOrange)
                ) {
                    if (isUpdatingCover) {
                        CircularProgressIndicator(color = AsphaltBlack, modifier = Modifier.size(16.dp))
                    } else {
                        Text("Save Cover", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showEditCoverDialog = false },
                    enabled = !isUpdatingCover
                ) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CarbonDark
        )
    }

    // Confirm Remove Member Dialog
    if (showRemoveMemberDialog && memberSelectedForAction != null) {
        val target = memberSelectedForAction!!
        AlertDialog(
            onDismissRequest = { showRemoveMemberDialog = false },
            title = { Text("Remove Member from Club?", color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to remove ${target.displayName} (@${target.username}) from ${currentClub.name}?", color = TextPrimary, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showRemoveMemberDialog = false
                        coroutineScope.launch {
                            val res = repository.removeClubMember(currentClub.id, target.userId)
                            if (res.isSuccess) {
                                Toast.makeText(context, "Member removed successfully", Toast.LENGTH_SHORT).show()
                                refreshMembers()
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to remove member", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("Remove Member", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRemoveMemberDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CarbonDark
        )
    }

    // Confirm Transfer Leadership Dialog
    if (showTransferLeadershipDialog && memberSelectedForAction != null) {
        val target = memberSelectedForAction!!
        AlertDialog(
            onDismissRequest = { showTransferLeadershipDialog = false },
            title = { Text("Transfer Leadership?", color = SafetyAmber, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to transfer Leader ownership of ${currentClub.name} to ${target.displayName}? You will become a Co-Leader.", color = TextPrimary, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showTransferLeadershipDialog = false
                        coroutineScope.launch {
                            val res = repository.transferClubLeadership(currentClub.id, target.userId)
                            if (res.isSuccess) {
                                Toast.makeText(context, "Leadership transferred successfully!", Toast.LENGTH_SHORT).show()
                                repository.getClubDetail(currentClub.id).getOrNull()?.let { currentClub = it }
                                refreshMembers()
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to transfer leadership", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MotoOrange)
                ) {
                    Text("Transfer Leadership", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showTransferLeadershipDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CarbonDark
        )
    }

    // Confirm Leave Club Dialog
    if (showLeaveClubDialog) {
        AlertDialog(
            onDismissRequest = { showLeaveClubDialog = false },
            title = { Text("Leave Club?", color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                if (isLeader && currentClub.membersCount > 1) {
                    Text("As the Leader, you must transfer leadership to another member before leaving this club.", color = CrimsonRed, fontSize = 13.sp)
                } else {
                    Text("Are you sure you want to leave ${currentClub.name}?", color = TextPrimary, fontSize = 13.sp)
                }
            },
            confirmButton = {
                if (!(isLeader && currentClub.membersCount > 1)) {
                    Button(
                        onClick = {
                            showLeaveClubDialog = false
                            coroutineScope.launch {
                                repository.toggleClubMembership(currentClub.id).fold(
                                    onSuccess = { onLeaveClub() },
                                    onFailure = { err ->
                                        Toast.makeText(context, err.message ?: "Failed to leave club", Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                    ) {
                        Text("Leave Club", fontWeight = FontWeight.Bold)
                    }
                } else {
                    TextButton(onClick = { showLeaveClubDialog = false }) {
                        Text("Understand", color = TextPrimary)
                    }
                }
            },
            dismissButton = {
                if (!(isLeader && currentClub.membersCount > 1)) {
                    TextButton(onClick = { showLeaveClubDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                }
            },
            containerColor = CarbonDark
        )
    }

    // Confirm Delete Club Dialog
    if (showDeleteClubDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteClubDialog = false },
            title = { Text("Delete Club?", color = CrimsonRed, fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = { Text("Are you sure you want to permanently delete ${currentClub.name}? This action cannot be undone.", color = TextPrimary, fontSize = 13.sp) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteClubDialog = false
                        coroutineScope.launch {
                            val res = repository.deleteClub(currentClub.id)
                            if (res.isSuccess) {
                                Toast.makeText(context, "Club deleted successfully.", Toast.LENGTH_SHORT).show()
                                onLeaveClub()
                            } else {
                                Toast.makeText(context, res.exceptionOrNull()?.message ?: "Failed to delete club", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonRed)
                ) {
                    Text("Delete Club", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteClubDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            },
            containerColor = CarbonDark
        )
    }
}
