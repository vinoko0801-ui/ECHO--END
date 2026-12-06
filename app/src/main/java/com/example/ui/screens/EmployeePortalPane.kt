package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ChatMessage
import com.example.model.DifferentiationRow
import com.example.model.DifferentiationTable
import com.example.model.EchoCitation
import com.example.model.EmployeeSimilarityInsight
import com.example.model.MemoryDocument
import com.example.model.ProactiveAlert
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowIconButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.components.onHardwareEnterSubmit
import com.example.ui.theme.EchoGlowCyan
import com.example.ui.theme.EchoGlowMint
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoPortalAmberBanner
import com.example.ui.theme.EchoPortalAmberBorder
import com.example.ui.theme.EchoPortalAmberInk
import com.example.ui.theme.EchoPortalInsightBg
import com.example.ui.theme.EchoPortalMintCard
import com.example.ui.theme.EchoPortalMintGauge
import com.example.ui.theme.EchoPortalNavy
import com.example.ui.theme.EchoPortalRedSoft
import com.example.ui.theme.EchoRedConflict
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInDivider
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInPurpleDark

@Composable
fun EmployeePortalPane(
    docs: List<MemoryDocument>,
    userName: String,
    teamName: String,
    chatMessages: List<ChatMessage>,
    isChatGenerating: Boolean,
    proactiveAlert: ProactiveAlert?,
    onAskMemory: (String) -> Unit,
    onAttachFileUri: (Uri) -> Unit,
    onOpenCitation: (EchoCitation) -> Unit,
    onInspectDocById: (String?) -> Unit,
    onDismissProactiveAlert: () -> Unit,
    modifier: Modifier = Modifier,
    isFullScreenDesktop: Boolean = false
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachFileUri(uri)
        }
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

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
        val latestInsight = chatMessages.lastOrNull { !it.isUser && it.similarityInsight != null }?.similarityInsight
        val cleanName = userName.trim().ifBlank { "there" }
        val cleanTeam = teamName.trim().ifBlank { "Engineering" }
        val hourOfDay = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val timeGreeting = when {
            hourOfDay < 12 -> "Good morning"
            hourOfDay < 17 -> "Good afternoon"
            else -> "Good evening"
        }

        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            val isWebSplitDashboard = isFullScreenDesktop && maxWidth >= 700.dp

            Row(modifier = Modifier.fillMaxSize()) {
                // Main Chat Column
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
                        // Show Proactive Alert Banner only when an actual alert exists
                        if (proactiveAlert != null) {
                            EmployeeProactiveBanner(
                                alert = proactiveAlert,
                                onInspectDoc = { onInspectDocById(proactiveAlert.linkedDocId) },
                                onDismiss = onDismissProactiveAlert,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
                            )
                        }

                        if (chatMessages.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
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
                                        .widthIn(max = 620.dp)
                                        .testTag("employee_greeting_card")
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
                                                    text = "Project Echo · $cleanTeam",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = EchoSignInPurpleDark
                                                )
                                            }
                                        }

                                        Text(
                                            text = "$timeGreeting, $cleanName!",
                                            style = MaterialTheme.typography.headlineSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = EchoSignInInk
                                        )

                                        Text(
                                            text = "How can I help you today? Ask any question below to get the best solution, or attach a file to compare similarity % against ${if (docs.isEmpty()) "company knowledge" else "${docs.size} library file(s)"}.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = EchoSignInMuted,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                        )

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Prominent dedicated Upload File Box (Always visible in center chat bot)
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = Color.White.copy(alpha = 0.88f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                width = 1.5.dp,
                                                brush = Brush.linearGradient(
                                                    listOf(
                                                        Color.White.copy(alpha = 0.98f),
                                                        EchoGlowMint,
                                                        EchoSignInPurple
                                                    )
                                                )
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(18.dp))
                                                .clickable {
                                                    filePickerLauncher.launch(
                                                        arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                                    )
                                                }
                                                .testTag("employee_upload_file_box")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(46.dp)
                                                        .clip(CircleShape)
                                                        .background(EchoSignInPurple.copy(alpha = 0.12f))
                                                        .border(1.2.dp, EchoSignInPurple.copy(alpha = 0.45f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.UploadFile,
                                                        contentDescription = "Upload file",
                                                        tint = EchoSignInPurple,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "Upload File to Compare Similarity %",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = EchoSignInInk
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = "PDF, CSV, TXT, EML · Compares against Library memory",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = EchoSignInMuted
                                                    )
                                                }
                                                GlowGlassButton(
                                                    onClick = {
                                                        filePickerLauncher.launch(
                                                            arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                                        )
                                                    },
                                                    glowColor = EchoGlowMint,
                                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                                    modifier = Modifier
                                                        .height(38.dp)
                                                        .testTag("employee_compare_file_button")
                                                ) {
                                                    Text("Browse", style = MaterialTheme.typography.labelMedium)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(chatMessages, key = { it.id }) { msg ->
                                    EmployeeChatBubble(msg = msg, onOpenCitation = onOpenCitation)
                                }
                            }
                        }

                        if (chatMessages.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                GlowOutlinedGlassButton(
                                    onClick = {
                                        filePickerLauncher.launch(
                                            arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                        )
                                    },
                                    glowColor = EchoGlowMint,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .height(34.dp)
                                        .testTag("employee_active_chat_upload_button")
                                ) {
                                    Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Upload File to Compare %", color = EchoSignInInk, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }

                        // Bottom Frosted Glass Pill Input Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 12.dp)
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
                                            filePickerLauncher.launch(
                                                arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                            )
                                        },
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("employee_attach_icon")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AttachFile,
                                            contentDescription = "Attach file to compare",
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
                                                text = "Ask anything or upload a file...",
                                                color = EchoSignInMuted
                                            )
                                        },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                        keyboardActions = KeyboardActions(
                                            onSend = {
                                                if (inputText.isNotBlank() && !isChatGenerating) {
                                                    val q = inputText
                                                    inputText = ""
                                                    onAskMemory(q)
                                                }
                                            }
                                        ),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = Color.Transparent,
                                            unfocusedBorderColor = Color.Transparent,
                                            focusedTextColor = EchoSignInInk,
                                            unfocusedTextColor = EchoSignInInk,
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .onHardwareEnterSubmit(enabled = inputText.isNotBlank() && !isChatGenerating) {
                                                val q = inputText
                                                inputText = ""
                                                onAskMemory(q)
                                            }
                                            .testTag("ask_memory_input")
                                    )

                                    GlowGlassButton(
                                        onClick = {
                                            val q = inputText
                                            inputText = ""
                                            onAskMemory(q)
                                        },
                                        enabled = inputText.isNotBlank() && !isChatGenerating,
                                        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .height(42.dp)
                                            .testTag("ask_memory_send_button")
                                    ) {
                                        if (isChatGenerating) {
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

                // Right Web Inspector Rail (Visible on Horizontal/Laptop Web screens >= 700dp)
                if (isWebSplitDashboard) {
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .fillMaxHeight()
                            .background(Color.White.copy(alpha = 0.75f))
                    )
                    Column(
                        modifier = Modifier
                            .width(320.dp)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Live Memory Inspector",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = EchoSignInInk
                        )
                        if (latestInsight != null) {
                            SimilarityGaugeTile(
                                percent = latestInsight.similarityPercent,
                                hasRelevantMatch = latestInsight.hasRelevantMatch,
                                modifier = Modifier.fillMaxWidth()
                            )
                            InsightsNotesTile(
                                insight = latestInsight,
                                modifier = Modifier.fillMaxWidth()
                            )
                            if (latestInsight.differentiationTable?.rows?.isNotEmpty() == true) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = EchoSignInPurple.copy(alpha = 0.10f),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp,
                                        EchoSignInPurple.copy(alpha = 0.28f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CompareArrows,
                                            contentDescription = null,
                                            tint = EchoSignInPurple,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Differentiation Table active in chat",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = EchoSignInInk
                                        )
                                    }
                                }
                            }
                        } else {
                            GlassSurface(
                                shape = RoundedCornerShape(16.dp),
                                cornerRadius = 16.dp,
                                topAlpha = 0.95f,
                                bottomAlpha = 0.89f,
                                borderTint = EchoSignInBorder,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Ready to Analyze",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = EchoSignInInk
                                    )
                                    Text(
                                        text = "Send a message or attach a file to inspect live similarity %, matching team files, and differentiation tables.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EchoSignInMuted
                                    )
                                }
                            }
                        }
                        GlowOutlinedGlassButton(
                            onClick = {
                                filePickerLauncher.launch(
                                    arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                )
                            },
                            glowColor = EchoGlowMint,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("employee_compare_file_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Upload File to Compare %", color = EchoSignInInk)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmployeeProactiveBanner(
    alert: ProactiveAlert?,
    onInspectDoc: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isConflict = alert?.isPolicyConflict == true
    val bg = if (isConflict) EchoPortalRedSoft else EchoPortalAmberBanner
    val border = if (isConflict) EchoRedConflict else EchoPortalAmberBorder
    val ink = if (isConflict) EchoRedConflict else EchoPortalAmberInk

    GlassSurface(
        shape = RoundedCornerShape(14.dp),
        cornerRadius = 14.dp,
        topAlpha = 0.96f,
        bottomAlpha = 0.90f,
        tintColor = bg,
        borderTint = border,
        glowColor = border,
        isSelected = alert != null,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert?.title ?: "Proactive alert banner · Cross-team memory & similarity active",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = ink
                )
                if (alert != null && alert.subtitle.isNotBlank()) {
                    Text(
                        text = alert.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ink.copy(alpha = 0.9f)
                    )
                }
            }
            if (alert != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (!alert.linkedDocId.isNullOrBlank()) {
                        TextButton(onClick = onInspectDoc) {
                            Text("Inspect", color = ink, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss Alert", tint = ink, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SimilarityInsightsSplitCard(
    insight: EmployeeSimilarityInsight,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        shape = RoundedCornerShape(20.dp),
        cornerRadius = 20.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.89f,
        borderTint = EchoGlowMint,
        modifier = modifier
    ) {
        BoxWithConstraints(modifier = Modifier.padding(14.dp)) {
            val isWide = maxWidth >= 460.dp
            if (isWide) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SimilarityGaugeTile(
                        percent = insight.similarityPercent,
                        hasRelevantMatch = insight.hasRelevantMatch,
                        modifier = Modifier
                            .weight(0.38f)
                            .fillMaxHeight()
                    )
                    InsightsNotesTile(
                        insight = insight,
                        modifier = Modifier
                            .weight(0.62f)
                            .fillMaxHeight()
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SimilarityGaugeTile(
                        percent = insight.similarityPercent,
                        hasRelevantMatch = insight.hasRelevantMatch,
                        modifier = Modifier.fillMaxWidth()
                    )
                    InsightsNotesTile(
                        insight = insight,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun SimilarityGaugeTile(
    percent: Int,
    hasRelevantMatch: Boolean = true,
    modifier: Modifier = Modifier
) {
    val clamped = if (hasRelevantMatch) percent.coerceIn(0, 100) else 0
    val tileBg = if (hasRelevantMatch) {
        Brush.verticalGradient(
            colors = listOf(
                EchoPortalMintCard.copy(alpha = 0.94f),
                EchoPortalMintCard.copy(alpha = 0.84f)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                EchoPortalInsightBg,
                Color.White.copy(alpha = 0.92f)
            )
        )
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(tileBg)
            .border(1.dp, Color.White.copy(alpha = 0.78f), RoundedCornerShape(14.dp))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Similarity Score",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = EchoSignInInk
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(width = 136.dp, height = 84.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val stroke = 12.dp.toPx()
                val arcSize = androidx.compose.ui.geometry.Size(
                    width = size.width - stroke,
                    height = (size.width - stroke)
                )
                val topLeft = androidx.compose.ui.geometry.Offset(stroke / 2f, stroke / 2f)
                // Track arc (200 degrees)
                drawArc(
                    color = if (hasRelevantMatch) Color.White.copy(alpha = 0.7f) else EchoSignInBorder,
                    startAngle = 170f,
                    sweepAngle = 200f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
                // Filled Mint arc
                drawArc(
                    color = if (hasRelevantMatch) EchoPortalMintGauge else EchoSignInMuted,
                    startAngle = 170f,
                    sweepAngle = 200f * (clamped / 100f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }
            Text(
                text = "$clamped%",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                ),
                color = EchoSignInInk,
                modifier = Modifier.padding(top = 18.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasRelevantMatch) "$clamped% Match" else "No Direct Match",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = if (hasRelevantMatch) EchoSignInInk else EchoSignInMuted
        )
    }
}

@Composable
private fun InsightsNotesTile(
    insight: EmployeeSimilarityInsight,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(EchoPortalInsightBg)
            .border(1.dp, EchoSignInBorder, RoundedCornerShape(14.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Insights & Past Notes",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = EchoSignInInk
        )

        if (insight.hasRelevantMatch && insight.solvedByAnotherTeam) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EchoPortalMintCard.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = null,
                        tint = EchoPortalMintGauge,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Solved by ${insight.matchedTeamName} (${insight.matchedFileName} · ${insight.matchedPageRef})",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EchoSignInInk
                    )
                }
            }
        } else if (!insight.hasRelevantMatch) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = EchoSignInBorder.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Hub,
                        contentDescription = null,
                        tint = EchoSignInMuted,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "No matching file in Library (unrelated docs excluded)",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = EchoSignInMuted
                    )
                }
            }
        }

        if (insight.crossTeamSummary.isNotBlank()) {
            Text(
                text = "• ${insight.crossTeamSummary}",
                style = MaterialTheme.typography.bodySmall,
                color = EchoSignInInk
            )
        }

        insight.insightsAndPastNotes.forEach { note ->
            Text(
                text = "• $note",
                style = MaterialTheme.typography.bodySmall,
                color = EchoSignInMuted
            )
        }
    }
}

@Composable
fun DifferentiationTableCard(
    table: DifferentiationTable,
    modifier: Modifier = Modifier
) {
    GlassSurface(
        shape = RoundedCornerShape(18.dp),
        cornerRadius = 18.dp,
        topAlpha = 0.97f,
        bottomAlpha = 0.92f,
        borderTint = EchoSignInPurple.copy(alpha = 0.35f),
        glowColor = EchoGlowViolet,
        modifier = modifier.testTag("differentiation_table_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.CompareArrows,
                        contentDescription = null,
                        tint = EchoSignInPurple,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = table.title.ifBlank { "Differentiation Table" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = EchoSignInInk
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = EchoSignInPurple.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Differentiation Table",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EchoSignInPurpleDark,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val useHorizontalScroll = maxWidth < 520.dp
                val tableModifier = if (useHorizontalScroll) {
                    Modifier.width(580.dp)
                } else {
                    Modifier.fillMaxWidth()
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (useHorizontalScroll) {
                        Text(
                            text = "Swipe horizontally to compare all columns →",
                            style = MaterialTheme.typography.labelSmall,
                            color = EchoSignInMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (useHorizontalScroll) Modifier.horizontalScroll(rememberScrollState())
                                else Modifier
                            )
                    ) {
                        Column(
                            modifier = tableModifier
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, EchoSignInBorder, RoundedCornerShape(12.dp))
                        ) {
                            // Header Row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(EchoPortalNavy)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Criterion",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.weight(0.20f)
                                )
                                Text(
                                    text = table.leftColumnHeader.ifBlank { "Current / Uploaded" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .weight(0.32f)
                                        .padding(horizontal = 6.dp)
                                )
                                Text(
                                    text = table.rightColumnHeader.ifBlank { "Reference Memory" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier
                                        .weight(0.32f)
                                        .padding(horizontal = 6.dp)
                                )
                                Text(
                                    text = "Verdict",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.weight(0.16f)
                                )
                            }

                            table.rows.forEachIndexed { index, row ->
                                HorizontalDivider(thickness = 1.dp, color = EchoSignInBorder)
                                DifferentiationTableDataRow(
                                    row = row,
                                    isAlternate = index % 2 == 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DifferentiationTableDataRow(
    row: DifferentiationRow,
    isAlternate: Boolean
) {
    val rowBg = if (isAlternate) EchoPortalInsightBg else Color.White
    val verdictLower = row.verdict.trim().lowercase()
    val (badgeBg, badgeFg) = when {
        verdictLower.contains("conflict") || verdictLower.contains("risk") ||
            verdictLower.contains("violation") || verdictLower.contains("block") ->
            EchoPortalRedSoft to EchoRedConflict
        verdictLower.contains("match") || verdictLower.contains("same") ||
            verdictLower.contains("aligned") ->
            EchoPortalMintCard.copy(alpha = 0.55f) to EchoSignInInk
        verdictLower.contains("gap") || verdictLower.contains("missing") ->
            EchoPortalAmberBanner to EchoPortalAmberInk
        verdictLower.contains("better") || verdictLower.contains("recommend") ->
            EchoGlowCyan.copy(alpha = 0.22f) to EchoSignInInk
        else ->
            EchoSignInPurple.copy(alpha = 0.14f) to EchoSignInPurpleDark
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(rowBg)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = row.aspect,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = EchoSignInInk,
            modifier = Modifier.weight(0.20f)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(EchoSignInBorder.copy(alpha = 0.7f))
        )
        Text(
            text = row.currentOrUploadedValue,
            style = MaterialTheme.typography.bodySmall,
            color = EchoSignInInk,
            modifier = Modifier
                .weight(0.32f)
                .padding(horizontal = 8.dp)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(EchoSignInBorder.copy(alpha = 0.7f))
        )
        Text(
            text = row.referenceMemoryValue,
            style = MaterialTheme.typography.bodySmall,
            color = EchoSignInInk,
            modifier = Modifier
                .weight(0.32f)
                .padding(horizontal = 8.dp)
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .fillMaxHeight()
                .background(EchoSignInBorder.copy(alpha = 0.7f))
        )
        Box(
            modifier = Modifier
                .weight(0.16f)
                .padding(start = 6.dp)
        ) {
            if (row.verdict.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = row.verdict,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = badgeFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmployeeChatBubble(
    msg: ChatMessage,
    onOpenCitation: (EchoCitation) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (msg.isUser) Alignment.End else Alignment.Start
    ) {
        val insight = msg.similarityInsight
        if (!msg.isUser && insight != null) {
            SimilarityInsightsSplitCard(
                insight = insight,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            val table = insight.differentiationTable
            if (table != null && table.rows.isNotEmpty()) {
                DifferentiationTableCard(
                    table = table,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        val bubbleShape = RoundedCornerShape(18.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth(if (msg.isUser) 0.82f else 1.0f)
                .clip(bubbleShape)
                .background(
                    brush = if (msg.isUser) {
                        Brush.linearGradient(
                            listOf(
                                EchoSignInPurple.copy(alpha = 0.95f),
                                EchoSignInPurpleDark.copy(alpha = 0.98f)
                            )
                        )
                    } else {
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.98f),
                                Color.White.copy(alpha = 0.93f)
                            )
                        )
                    }
                )
                .border(
                    1.5.dp,
                    if (msg.isUser) Color.White.copy(alpha = 0.55f) else EchoSignInBorder,
                    bubbleShape
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            text = "Comparing against company memory & past team solutions...",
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
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                },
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
