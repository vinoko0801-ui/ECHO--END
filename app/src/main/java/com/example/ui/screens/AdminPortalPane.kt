package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.model.AdminWorkspaceTab
import com.example.model.AuthorizedEmployee
import com.example.model.ChatMessage
import com.example.model.EchoCitation
import com.example.model.EmployeeStatus
import com.example.model.ProvisionedEmployeeResult
import com.example.model.RadarSeverity
import com.example.model.TeamRadarEntry
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowChoicePill
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowIconButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.components.onHardwareEnterSubmit
import com.example.ui.theme.EchoAmberAlert
import com.example.ui.theme.EchoEmeraldSuccess
import com.example.ui.theme.EchoGlowMint
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoPortalAmberBanner
import com.example.ui.theme.EchoPortalInsightBg
import com.example.ui.theme.EchoPortalMintCard
import com.example.ui.theme.EchoPortalMintGauge
import com.example.ui.theme.EchoPortalMintTrack
import com.example.ui.theme.EchoPortalRedSoft
import com.example.ui.theme.EchoRedConflict
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInDivider
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInPurpleDark
import com.example.ui.theme.EchoSignInTrack

@Composable
fun AdminPortalPane(
    selectedTab: AdminWorkspaceTab,
    onTabSelected: (AdminWorkspaceTab) -> Unit,
    adminName: String,
    adminMessages: List<ChatMessage>,
    isAdminChatBusy: Boolean,
    employees: List<AuthorizedEmployee>,
    radars: List<TeamRadarEntry>,
    isRefreshingRadar: Boolean,
    isBusy: Boolean,
    onSendAdminPrompt: (String) -> Unit,
    onUploadSheetUri: (Uri) -> Unit,
    onOpenCitation: (EchoCitation) -> Unit,
    onRefreshRadar: () -> Unit,
    onAddEmployee: (email: String, name: String, team: String, role: String, passkey: String) -> Unit,
    onChangePasskey: (empId: String, newPasskey: String) -> Unit,
    onToggleSuspend: (AuthorizedEmployee) -> Unit,
    onDeleteEmployee: (String) -> Unit,
    modifier: Modifier = Modifier,
    isFullScreenDesktop: Boolean = false
) {
    val containerShape = if (isFullScreenDesktop) RectangleShape else RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(containerShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        Color.White.copy(alpha = 0.80f)
                    )
                )
            )
            .then(
                if (isFullScreenDesktop) Modifier
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.92f), containerShape)
            )
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top Adaptive Frosted Glass Tab Bar with glowing chosen tab
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                val isCompactTabs = maxWidth < 540.dp
                if (isCompactTabs) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.86f))
                            .border(1.dp, Color.White.copy(alpha = 0.94f), RoundedCornerShape(18.dp))
                            .horizontalScroll(rememberScrollState())
                            .padding(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminWorkspaceTab.entries.forEach { tab ->
                            val active = selectedTab == tab
                            val shortLabel = when (tab) {
                                AdminWorkspaceTab.AI_PROVISIONING_CHAT -> "AI Chat"
                                AdminWorkspaceTab.TEAMS_RADAR -> "Teams"
                                AdminWorkspaceTab.ACTIVE_CREDENTIALS -> "Credentials"
                            }
                            GlowChoicePill(
                                label = shortLabel,
                                selected = active,
                                onClick = { onTabSelected(tab) },
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                                modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.86f))
                            .border(1.dp, Color.White.copy(alpha = 0.94f), RoundedCornerShape(18.dp))
                            .padding(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AdminWorkspaceTab.entries.forEach { tab ->
                            val active = selectedTab == tab
                            GlowChoicePill(
                                label = tab.label,
                                selected = active,
                                onClick = { onTabSelected(tab) },
                                cornerRadius = 14.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("admin_tab_${tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = EchoSignInDivider.copy(alpha = 0.7f))

            when (selectedTab) {
                AdminWorkspaceTab.AI_PROVISIONING_CHAT -> AdminProvisioningChatTab(
                    adminName = adminName,
                    messages = adminMessages,
                    isBusy = isAdminChatBusy,
                    employees = employees,
                    isWebSplitEnabled = isFullScreenDesktop,
                    onSendPrompt = onSendAdminPrompt,
                    onUploadSheetUri = onUploadSheetUri,
                    onOpenCitation = onOpenCitation,
                    modifier = Modifier.weight(1f)
                )

                AdminWorkspaceTab.TEAMS_RADAR -> TeamsOverviewTab(
                    employees = employees,
                    radars = radars,
                    isRefreshing = isRefreshingRadar,
                    onRefreshRadar = onRefreshRadar,
                    modifier = Modifier.weight(1f)
                )

                AdminWorkspaceTab.ACTIVE_CREDENTIALS -> ActiveCredentialsTab(
                    employees = employees,
                    isBusy = isBusy,
                    onUploadSheetUri = onUploadSheetUri,
                    onAddEmployee = onAddEmployee,
                    onChangePasskey = onChangePasskey,
                    onToggleSuspend = onToggleSuspend,
                    onDeleteEmployee = onDeleteEmployee,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AdminProvisioningChatTab(
    adminName: String,
    messages: List<ChatMessage>,
    isBusy: Boolean,
    employees: List<AuthorizedEmployee>,
    isWebSplitEnabled: Boolean,
    onSendPrompt: (String) -> Unit,
    onUploadSheetUri: (Uri) -> Unit,
    onOpenCitation: (EchoCitation) -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val sheetPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadSheetUri(uri)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val provisionedSummaryItems = employees.take(8).map {
        ProvisionedEmployeeResult(
            fullName = it.fullName,
            email = it.email,
            passkey = it.passkey,
            teamName = it.teamName,
            roleTitle = it.roleTitle
        )
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWebSplitDashboard = isWebSplitEnabled && maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            // Left: Admin AI Provisioning Chat Column
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 920.dp)
                ) {
                    if (messages.isEmpty()) {
                        val cleanAdmin = adminName.trim().ifBlank { "Admin" }
                        val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                        val timeGreeting = when {
                            hourOfDay < 12 -> "Good morning"
                            hourOfDay < 17 -> "Good afternoon"
                            else -> "Good evening"
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            GlassSurface(
                                shape = RoundedCornerShape(24.dp),
                                cornerRadius = 24.dp,
                                topAlpha = 0.96f,
                                bottomAlpha = 0.90f,
                                borderTint = EchoGlowViolet.copy(alpha = 0.35f),
                                glowColor = EchoGlowViolet,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 600.dp)
                                    .testTag("admin_greeting_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = EchoSignInPurple.copy(alpha = 0.12f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                tint = EchoSignInPurple,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "Admin AI Assistant",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = EchoSignInPurpleDark
                                            )
                                        }
                                    }
                                    Text(
                                        text = "$timeGreeting, $cleanAdmin!",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = EchoSignInInk
                                    )
                                    Text(
                                        text = "How can I assist you today? Ask any question below, or upload an employee PDF, CSV, or TXT file to split emails and passkeys into Active Credentials.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = EchoSignInMuted,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    GlowGlassButton(
                                        onClick = {
                                            sheetPicker.launch(
                                                arrayOf("application/pdf", "text/csv", "text/comma-separated-values", "text/plain")
                                            )
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("admin_upload_sheet_button")
                                    ) {
                                        Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Upload PDF / CSV / TXT Roster")
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(messages, key = { it.id }) { msg ->
                                AdminChatBubble(msg = msg, onOpenCitation = onOpenCitation)
                            }
                        }
                    }

                    // Bottom Frosted Glass Pill Composer
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                    ) {
                        GlassSurface(
                            shape = RoundedCornerShape(50),
                            cornerRadius = 28.dp,
                            topAlpha = 0.97f,
                            bottomAlpha = 0.92f,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                GlowIconButton(
                                    onClick = {
                                        sheetPicker.launch(
                                            arrayOf("application/pdf", "text/csv", "text/comma-separated-values", "text/plain")
                                        )
                                    },
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("admin_attach_sheet_icon")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AttachFile,
                                        contentDescription = "Attach employee PDF, CSV, or TXT",
                                        tint = EchoSignInPurple
                                    )
                                }

                                Spacer(modifier = Modifier.width(6.dp))

                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(24.dp)
                                        .background(EchoSignInDivider.copy(alpha = 0.8f))
                                )

                                OutlinedTextField(
                                    value = inputText,
                                    onValueChange = { inputText = it },
                                    placeholder = {
                                        Text(
                                            text = "Upload employee sheet or ask Admin AI...",
                                            color = EchoSignInMuted
                                        )
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                    keyboardActions = KeyboardActions(
                                        onSend = {
                                            if (inputText.isNotBlank() && !isBusy) {
                                                val q = inputText
                                                inputText = ""
                                                onSendPrompt(q)
                                            }
                                        }
                                    ),
                                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedTextColor = EchoSignInInk,
                                        unfocusedTextColor = EchoSignInInk,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .onHardwareEnterSubmit(enabled = inputText.isNotBlank() && !isBusy) {
                                            val q = inputText
                                            inputText = ""
                                            onSendPrompt(q)
                                        }
                                        .testTag("admin_chat_input")
                                )

                                GlowGlassButton(
                                    onClick = {
                                        val q = inputText
                                        inputText = ""
                                        onSendPrompt(q)
                                    },
                                    enabled = inputText.isNotBlank() && !isBusy,
                                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .height(42.dp)
                                        .testTag("admin_chat_send_button")
                                ) {
                                    if (isBusy) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = Color.White,
                                            strokeWidth = 2.dp
                                        )
                                    } else {
                                        Text("Send", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Right: Live Provisioned Roster Panel (Visible in Web Application split mode)
            if (isWebSplitDashboard) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.75f))
                )
                Column(
                    modifier = Modifier
                        .width(330.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ProvisionedEmployeesSummaryCard(
                        title = "Live Provisioned Roster (${employees.size})",
                        items = provisionedSummaryItems,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ProvisionedEmployeesSummaryCard(
    title: String,
    items: List<ProvisionedEmployeeResult>,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.88f,
        borderTint = EchoGlowMint,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = EchoSignInInk
            )
            if (items.isEmpty()) {
                Text(
                    text = "Attach any employee PDF, CSV, or TXT file below. AI will split each Name, Email, Team, and Passkey and unlock Employee Portal access.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EchoSignInMuted
                )
            } else {
                items.forEach { emp ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Provisioned",
                            tint = EchoPortalMintGauge,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${emp.fullName} · ${emp.teamName}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = EchoSignInInk
                            )
                            Text(
                                text = "${emp.email}  |  Passkey: ${emp.passkey}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EchoSignInMuted,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminChatBubble(
    msg: ChatMessage,
    onOpenCitation: (EchoCitation) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
    ) {
        if (msg.provisionedEmployees.isNotEmpty()) {
            ProvisionedEmployeesSummaryCard(
                title = "Provisioned Employees & Teams Summary",
                items = msg.provisionedEmployees,
                modifier = Modifier.fillMaxWidth(0.95f)
            )
            Spacer(modifier = Modifier.height(6.dp))
        }

        val bubbleShape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth(if (msg.isUser) 0.78f else 0.94f)
                .clip(bubbleShape)
                .background(
                    brush = if (msg.isUser) {
                        Brush.linearGradient(
                            listOf(
                                EchoSignInPurple.copy(alpha = 0.92f),
                                EchoSignInPurpleDark.copy(alpha = 0.95f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.96f),
                                Color.White.copy(alpha = 0.90f)
                            )
                        )
                    }
                )
                .border(
                    1.dp,
                    if (msg.isUser) Color.White.copy(alpha = 0.45f) else EchoSignInBorder,
                    bubbleShape
                )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (msg.isStreaming && msg.text.isBlank()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = EchoSignInPurple
                        )
                        Text(
                            text = "Processing...",
                            style = MaterialTheme.typography.bodySmall,
                            color = EchoSignInMuted
                        )
                    }
                } else {
                    Text(
                        text = msg.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (msg.isUser) Color.White else EchoSignInInk
                    )
                }

                if (msg.citations.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        msg.citations.forEach { citation ->
                            AssistChip(
                                onClick = { onOpenCitation(citation) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = EchoPortalInsightBg,
                                    labelColor = EchoSignInInk,
                                    leadingIconContentColor = EchoSignInPurple
                                ),
                                label = {
                                    Text(
                                        text = "${citation.sourceFileName} · ${citation.pageRef}",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TeamsOverviewTab(
    employees: List<AuthorizedEmployee>,
    radars: List<TeamRadarEntry>,
    isRefreshing: Boolean,
    onRefreshRadar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val groupedEmployees = remember(employees) {
        employees.groupBy { it.teamName.ifBlank { "General Engineering" } }
    }
    val allTeamNames = remember(groupedEmployees, radars) {
        (groupedEmployees.keys + radars.map { it.teamName }).distinct().sorted()
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isTwoColumnGrid = maxWidth >= 780.dp
        val rows = remember(allTeamNames, isTwoColumnGrid) {
            if (isTwoColumnGrid) allTeamNames.chunked(2) else allTeamNames.map { listOf(it) }
        }

        LazyColumn(
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1140.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Team Overview & Chat Summaries",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = EchoSignInInk
                        )
                        Text(
                            text = "${allTeamNames.size} active teams · ${employees.size} employees grouped by team",
                            style = MaterialTheme.typography.bodySmall,
                            color = EchoSignInMuted
                        )
                    }
                    GlowGlassButton(
                        onClick = onRefreshRadar,
                        enabled = !isRefreshing,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.height(42.dp)
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AI Scan")
                        }
                    }
                }
            }

            items(rows, key = { it.joinToString("|") }) { rowTeams ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    rowTeams.forEach { teamName ->
                        val members = groupedEmployees[teamName].orEmpty()
                        val radar = radars.firstOrNull { it.teamName.equals(teamName, ignoreCase = true) }
                        val progress = (radar?.progressPercent?.toInt() ?: if (members.isNotEmpty()) 75 else 60).coerceIn(0, 100)
                        val sevColor = when (radar?.resolvedSeverity) {
                            RadarSeverity.HIGH -> EchoRedConflict
                            RadarSeverity.MEDIUM -> EchoAmberAlert
                            else -> EchoPortalMintGauge
                        }

                        GlassSurface(
                            cornerRadius = 18.dp,
                            topAlpha = 0.95f,
                            bottomAlpha = 0.88f,
                            borderTint = sevColor,
                            modifier = Modifier.weight(1f)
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
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = teamName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EchoSignInInk
                                        )
                                        Text(
                                            text = "${members.size} team member(s)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = EchoSignInMuted
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = sevColor.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "$progress% Progress",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = sevColor,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                        )
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress / 100f },
                                    color = EchoPortalMintGauge,
                                    trackColor = EchoPortalMintTrack,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )

                                if (members.isNotEmpty()) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        members.forEach { m ->
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color.White,
                                                modifier = Modifier.border(1.dp, EchoSignInBorder, RoundedCornerShape(50))
                                            ) {
                                                Text(
                                                    text = "${m.fullName} (${m.resolvedStatus.label})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = EchoSignInInk,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (radar != null) {
                                    Text(
                                        text = "Team Chat Summary: ${radar.conversationSummary}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EchoSignInInk
                                    )
                                    Text(
                                        text = "Shared Blocker: ${radar.sharedProblemTitle}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = sevColor
                                    )
                                    Text(
                                        text = "Recommended Fix: ${radar.recommendedFix}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EchoSignInMuted
                                    )
                                } else {
                                    Text(
                                        text = "Team Chat Summary: Active member discussions synced. Tap AI Scan to synthesize cross-team blockers.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EchoSignInMuted
                                    )
                                }
                            }
                        }
                    }
                    if (isTwoColumnGrid && rowTeams.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveCredentialsTab(
    employees: List<AuthorizedEmployee>,
    isBusy: Boolean,
    onUploadSheetUri: (Uri) -> Unit,
    onAddEmployee: (email: String, name: String, team: String, role: String, passkey: String) -> Unit,
    onChangePasskey: (empId: String, newPasskey: String) -> Unit,
    onToggleSuspend: (AuthorizedEmployee) -> Unit,
    onDeleteEmployee: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var passkeyTarget by remember { mutableStateOf<AuthorizedEmployee?>(null) }

    val sheetPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadSheetUri(uri)
        }
    }

    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWideTable = maxWidth >= 540.dp
        val isStackedHeader = maxWidth < 500.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1140.dp)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (isStackedHeader) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Text(
                            text = "Active Credentials (${employees.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = EchoSignInInk
                        )
                        Text(
                            text = "Manage employee access, passkeys, suspend/activate, or remove accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EchoSignInMuted
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlowOutlinedGlassButton(
                            onClick = {
                                sheetPicker.launch(
                                    arrayOf("application/pdf", "text/csv", "text/comma-separated-values", "text/plain")
                                )
                            },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import Sheet", color = EchoSignInInk)
                        }
                        GlowGlassButton(
                            onClick = { showAddDialog = true },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Credentials (${employees.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = EchoSignInInk
                        )
                        Text(
                            text = "Manage employee access, passkeys, suspend/activate, or remove accounts.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EchoSignInMuted
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlowOutlinedGlassButton(
                            onClick = {
                                sheetPicker.launch(
                                    arrayOf("application/pdf", "text/csv", "text/comma-separated-values", "text/plain")
                                )
                            },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Import Sheet", color = EchoSignInInk)
                        }
                        GlowGlassButton(
                            onClick = { showAddDialog = true },
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.height(42.dp)
                        ) {
                            Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add")
                        }
                    }
                }
            }

            if (isWideTable) {
                // Desktop Frosted Glass Table Header
                GlassSurface(
                    cornerRadius = 14.dp,
                    topAlpha = 0.94f,
                    bottomAlpha = 0.88f,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("NAME", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EchoSignInMuted, modifier = Modifier.weight(1.2f))
                        Text("EMAIL", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EchoSignInMuted, modifier = Modifier.weight(1.5f))
                        Text("PASSKEY", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EchoSignInMuted, modifier = Modifier.weight(1.0f))
                        Text("STATUS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EchoSignInMuted, modifier = Modifier.weight(0.8f))
                        Text("ACTIONS", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = EchoSignInMuted, modifier = Modifier.weight(1.3f))
                    }
                }
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(employees, key = { it.id }) { emp ->
                    CredentialRowItem(
                        emp = emp,
                        isWideTable = isWideTable,
                        onChangePasskeyClick = { passkeyTarget = emp },
                        onToggleSuspend = { onToggleSuspend(emp) },
                        onDelete = { onDeleteEmployee(emp.id) }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddEmployeeCredentialDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { email, name, team, role, passkey ->
                onAddEmployee(email, name, team, role, passkey)
                showAddDialog = false
            }
        )
    }

    passkeyTarget?.let { target ->
        ChangePasskeyDialog(
            employee = target,
            onDismiss = { passkeyTarget = null },
            onConfirm = { newKey ->
                onChangePasskey(target.id, newKey)
                passkeyTarget = null
            }
        )
    }
}

@Composable
private fun CredentialRowItem(
    emp: AuthorizedEmployee,
    isWideTable: Boolean,
    onChangePasskeyClick: () -> Unit,
    onToggleSuspend: () -> Unit,
    onDelete: () -> Unit
) {
    var revealPasskey by remember { mutableStateOf(false) }
    val isSuspended = emp.resolvedStatus == EmployeeStatus.SUSPENDED
    val statusBg = if (isSuspended) EchoPortalRedSoft else EchoPortalMintTrack
    val statusFg = if (isSuspended) EchoRedConflict else EchoPortalMintGauge
    val passkeyText = emp.passkey.ifBlank { "ECHO-0000" }
    val maskedPasskey = if (revealPasskey) passkeyText else "••••${passkeyText.takeLast(4)}"

    GlassSurface(
        shape = RoundedCornerShape(16.dp),
        cornerRadius = 16.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.89f,
        borderTint = if (isSuspended) EchoRedConflict else EchoGlowViolet,
        modifier = Modifier.fillMaxWidth()
    ) {
        if (isWideTable) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1.2f)) {
                    Text(emp.fullName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, color = EchoSignInInk)
                    Text(emp.teamName, style = MaterialTheme.typography.labelSmall, color = EchoSignInMuted)
                }
                Text(emp.email, style = MaterialTheme.typography.bodySmall, color = EchoSignInInk, modifier = Modifier.weight(1.5f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1.0f)
                ) {
                    Text(
                        text = maskedPasskey,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = EchoSignInInk
                    )
                    IconButton(onClick = { revealPasskey = !revealPasskey }, modifier = Modifier.size(36.dp)) {
                        Icon(
                            imageVector = if (revealPasskey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = "Toggle Passkey Visibility",
                            tint = EchoSignInMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Box(modifier = Modifier.weight(0.8f)) {
                    Surface(shape = RoundedCornerShape(50), color = statusBg) {
                        Text(
                            text = emp.resolvedStatus.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Row(
                    modifier = Modifier.weight(1.3f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val needsAccept = emp.resolvedStatus != EmployeeStatus.ACTIVE
                    GlowIconButton(onClick = onChangePasskeyClick, glowColor = EchoSignInPurple, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Key, contentDescription = "Change Passkey", tint = EchoSignInPurple, modifier = Modifier.size(17.dp))
                    }
                    GlowIconButton(
                        onClick = onToggleSuspend,
                        glowColor = if (needsAccept) EchoEmeraldSuccess else EchoAmberAlert,
                        modifier = Modifier
                            .size(38.dp)
                            .testTag("accept_or_suspend_${emp.id}")
                    ) {
                        Icon(
                            imageVector = if (needsAccept) Icons.Default.CheckCircle else Icons.Default.Block,
                            contentDescription = if (needsAccept) "Accept Employee" else "Suspend Employee",
                            tint = if (needsAccept) EchoEmeraldSuccess else EchoAmberAlert,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    GlowIconButton(onClick = onDelete, glowColor = EchoRedConflict, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Delete Credential", tint = EchoRedConflict, modifier = Modifier.size(17.dp))
                    }
                }
            }
        } else {
            // Mobile Glass Card Representation
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(emp.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = EchoSignInInk)
                        Text(emp.email, style = MaterialTheme.typography.bodySmall, color = EchoSignInMuted)
                        Text("${emp.teamName} · ${emp.roleTitle}", style = MaterialTheme.typography.labelSmall, color = EchoSignInPurple)
                    }
                    Surface(shape = RoundedCornerShape(50), color = statusBg) {
                        Text(
                            text = emp.resolvedStatus.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusFg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Passkey: $maskedPasskey",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = EchoSignInInk
                        )
                        IconButton(onClick = { revealPasskey = !revealPasskey }, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (revealPasskey) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle Passkey",
                                tint = EchoSignInMuted,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val needsAccept = emp.resolvedStatus != EmployeeStatus.ACTIVE
                    GlowOutlinedGlassButton(
                        onClick = onChangePasskeyClick,
                        glowColor = EchoSignInPurple,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Default.Key, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Change Passkey", style = MaterialTheme.typography.labelSmall, color = EchoSignInInk)
                    }
                    GlowOutlinedGlassButton(
                        onClick = onToggleSuspend,
                        glowColor = if (needsAccept) EchoEmeraldSuccess else EchoAmberAlert,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("accept_or_suspend_mobile_${emp.id}")
                    ) {
                        Icon(
                            imageVector = if (needsAccept) Icons.Default.CheckCircle else Icons.Default.Block,
                            contentDescription = null,
                            tint = if (needsAccept) EchoEmeraldSuccess else EchoAmberAlert,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (needsAccept) "Accept" else "Suspend", style = MaterialTheme.typography.labelSmall, color = EchoSignInInk)
                    }
                    GlowOutlinedGlassButton(
                        onClick = onDelete,
                        glowColor = EchoRedConflict,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.height(40.dp)
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = EchoRedConflict, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", color = EchoRedConflict, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun ChangePasskeyDialog(
    employee: AuthorizedEmployee,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var passkeyInput by remember { mutableStateOf(employee.passkey) }
    val lightDialogFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EchoSignInPurple,
        unfocusedBorderColor = EchoSignInBorder,
        focusedTextColor = EchoSignInInk,
        unfocusedTextColor = EchoSignInInk,
        focusedLabelColor = EchoSignInPurple,
        unfocusedLabelColor = EchoSignInMuted,
        focusedContainerColor = EchoPortalInsightBg,
        unfocusedContainerColor = EchoPortalInsightBg
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = EchoSignInInk,
        textContentColor = EchoSignInMuted,
        title = { Text("Change Passkey for ${employee.fullName}", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Email: ${employee.email}", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = passkeyInput,
                    onValueChange = { passkeyInput = it },
                    label = { Text("New Passkey (4+ chars)") },
                    singleLine = true,
                    colors = lightDialogFieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(passkeyInput) },
                enabled = passkeyInput.trim().length >= 4,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EchoSignInPurple,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("change_passkey_accept_button")
            ) {
                Text("Accept")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = EchoSignInMuted) }
        }
    )
}

@Composable
private fun AddEmployeeCredentialDialog(
    onDismiss: () -> Unit,
    onConfirm: (email: String, name: String, team: String, role: String, passkey: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var team by remember { mutableStateOf("Platform Engineering") }
    var role by remember { mutableStateOf("Engineer") }
    var passkey by remember { mutableStateOf("") }

    val lightDialogFieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = EchoSignInPurple,
        unfocusedBorderColor = EchoSignInBorder,
        focusedTextColor = EchoSignInInk,
        unfocusedTextColor = EchoSignInInk,
        focusedLabelColor = EchoSignInPurple,
        unfocusedLabelColor = EchoSignInMuted,
        focusedContainerColor = EchoPortalInsightBg,
        unfocusedContainerColor = EchoPortalInsightBg
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = EchoSignInInk,
        textContentColor = EchoSignInMuted,
        title = { Text("Add Employee Credential", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 240.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Workmail Email *") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = team, onValueChange = { team = it }, label = { Text("Team") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = role, onValueChange = { role = it }, label = { Text("Role Title") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = passkey, onValueChange = { passkey = it }, label = { Text("Passkey (optional auto-gen)") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(email, name, team, role, passkey) },
                enabled = email.trim().contains("@"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EchoSignInPurple,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("add_employee_ok_button")
            ) {
                Text("OK", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = EchoSignInMuted) }
        }
    )
}
