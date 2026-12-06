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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.EchoCitation
import com.example.model.MemoryCategory
import com.example.model.MemoryDocument
import com.example.model.PersonaRole
import com.example.model.UiState
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowChoicePill
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowIconButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.theme.EchoAmberAlert
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoPortalInsightBg
import com.example.ui.theme.EchoPortalMintGauge
import com.example.ui.theme.EchoRedConflict
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInDivider
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInSky
import kotlinx.coroutines.launch

private enum class LibraryFolderFilter(val label: String) {
    ALL("All"),
    PROJECTS("Projects"),
    DISCUSSION("Discussion"),
    SOLVED("Solved Problems"),
    BUGS("Bugs"),
    POLICIES("Policies")
}

@Composable
fun LibraryScreen(
    role: PersonaRole,
    documentsState: UiState<List<MemoryDocument>>,
    isBusy: Boolean,
    onOpenDocument: (EchoCitation) -> Unit,
    onUploadWithAi: (Uri) -> Unit,
    onExtractFileText: suspend (Uri) -> Pair<String, String>,
    onManualUpload: (title: String, category: MemoryCategory, team: String, fileName: String, content: String) -> Unit,
    onDeleteDocument: (String) -> Unit,
    isFullScreenDesktop: Boolean = false
) {
    var selectedFilter by remember { mutableStateOf(LibraryFolderFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedDesktopDocId by remember { mutableStateOf<String?>(null) }
    var showManualDialog by remember { mutableStateOf(false) }

    val aiFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onUploadWithAi(uri)
        }
    }

    val containerShape = if (isFullScreenDesktop) RectangleShape else RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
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
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isDesktopListDetail = isFullScreenDesktop || maxWidth >= 600.dp

            Column(modifier = Modifier.fillMaxSize()) {
                // Header & Upload Controls
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Memory Library",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = EchoSignInInk
                            )
                            Text(
                                text = if (role == PersonaRole.ADMIN) {
                                    "Admin mode · AI auto-organize, manual upload & delete enabled"
                                } else {
                                    "Employee mode · Upload & inspect (delete restricted to Admin)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = EchoSignInMuted
                            )
                        }
                    }

                    // Glowing Glass AI Auto-Upload + Manual Upload Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlowGlassButton(
                            onClick = {
                                aiFilePicker.launch(
                                    arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822")
                                )
                            },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("library_ai_upload_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("AI Auto-Upload", maxLines = 1)
                            }
                        }

                        GlowOutlinedGlassButton(
                            onClick = { showManualDialog = true },
                            enabled = !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("library_manual_upload_button")
                        ) {
                            Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Manual Upload", color = EchoSignInInk, maxLines = 1)
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Projects, Discussion, Solved Problems, Bugs...", color = EchoSignInMuted) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = EchoSignInMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = EchoSignInPurple,
                            unfocusedBorderColor = EchoSignInBorder,
                            focusedTextColor = EchoSignInInk,
                            unfocusedTextColor = EchoSignInInk,
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White.copy(alpha = 0.92f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("library_search_input")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LibraryFolderFilter.entries.forEach { folder ->
                            GlowChoicePill(
                                label = folder.label,
                                selected = selectedFilter == folder,
                                onClick = { selectedFilter = folder },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(color = EchoSignInDivider)

                when (documentsState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = EchoSignInPurple)
                        }
                    }

                    is UiState.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = documentsState.message,
                                color = EchoRedConflict,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }

                    is UiState.Success -> {
                        val filtered = documentsState.data.filter { doc ->
                            val matchesFolder = when (selectedFilter) {
                                LibraryFolderFilter.ALL -> true
                                LibraryFolderFilter.PROJECTS -> doc.resolvedCategory == MemoryCategory.PROJECT
                                LibraryFolderFilter.DISCUSSION -> doc.resolvedCategory == MemoryCategory.DISCUSSION || doc.resolvedCategory == MemoryCategory.GMAIL_DETAIL
                                LibraryFolderFilter.SOLVED -> doc.resolvedCategory == MemoryCategory.SOLVED_PROBLEM
                                LibraryFolderFilter.BUGS -> doc.resolvedCategory == MemoryCategory.BUG || doc.resolvedCategory == MemoryCategory.RECENT_PROBLEM
                                LibraryFolderFilter.POLICIES -> doc.resolvedCategory == MemoryCategory.POLICY
                            }
                            val q = searchQuery.trim()
                            val matchesSearch = q.isEmpty() ||
                                doc.title.contains(q, ignoreCase = true) ||
                                doc.sourceFileName.contains(q, ignoreCase = true) ||
                                doc.summary.contains(q, ignoreCase = true) ||
                                doc.teamName.contains(q, ignoreCase = true)
                            matchesFolder && matchesSearch
                        }

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FolderCopy,
                                        contentDescription = null,
                                        tint = EchoSignInPurple,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Text(
                                        text = "No files in this folder yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = EchoSignInInk
                                    )
                                    Text(
                                        text = "Tap AI Auto-Upload or Manual Upload above to add files.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = EchoSignInMuted
                                    )
                                }
                            }
                        } else if (isDesktopListDetail) {
                            val activeDoc = filtered.firstOrNull { it.id == selectedDesktopDocId } ?: filtered.first()
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                LazyColumn(
                                    contentPadding = PaddingValues(bottom = 16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .weight(0.46f)
                                        .fillMaxHeight()
                                ) {
                                    items(filtered, key = { it.id }) { doc ->
                                        MemoryDocumentCard(
                                            doc = doc,
                                            isSelected = doc.id == activeDoc.id,
                                            isAdmin = role == PersonaRole.ADMIN,
                                            onClick = { selectedDesktopDocId = doc.id },
                                            onDelete = { onDeleteDocument(doc.id) }
                                        )
                                    }
                                }

                                GlassSurface(
                                    cornerRadius = 20.dp,
                                    topAlpha = 0.96f,
                                    bottomAlpha = 0.90f,
                                    modifier = Modifier
                                        .weight(0.54f)
                                        .fillMaxHeight()
                                ) {
                                    DesktopLibraryDetailPane(doc = activeDoc)
                                }
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(filtered, key = { it.id }) { doc ->
                                    MemoryDocumentCard(
                                        doc = doc,
                                        isSelected = false,
                                        isAdmin = role == PersonaRole.ADMIN,
                                        onClick = {
                                            onOpenDocument(
                                                EchoCitation(
                                                    docId = doc.id,
                                                    sourceFileName = doc.sourceFileName,
                                                    pageRef = doc.pageRef,
                                                    title = doc.title,
                                                    summary = doc.summary,
                                                    content = doc.content,
                                                    teamName = doc.teamName,
                                                    category = doc.resolvedCategory
                                                )
                                            )
                                        },
                                        onDelete = { onDeleteDocument(doc.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManualDialog) {
        ManualLibraryUploadDialog(
            onDismiss = { showManualDialog = false },
            onPickFile = onExtractFileText,
            onConfirm = { title, cat, team, fileName, content ->
                onManualUpload(title, cat, team, fileName, content)
                showManualDialog = false
            }
        )
    }
}

@Composable
private fun ManualLibraryUploadDialog(
    onDismiss: () -> Unit,
    onPickFile: suspend (Uri) -> Pair<String, String>,
    onConfirm: (title: String, category: MemoryCategory, team: String, fileName: String, content: String) -> Unit
) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var fileName by remember { mutableStateOf("Manual_Note.txt") }
    var team by remember { mutableStateOf("Platform Engineering") }
    var content by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(MemoryCategory.PROJECT) }

    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val (pickedName, extracted) = onPickFile(uri)
                fileName = pickedName
                if (title.isBlank()) title = pickedName.substringBeforeLast(".")
                content = extracted
            }
        }
    }

    val manualCategories = listOf(
        MemoryCategory.PROJECT,
        MemoryCategory.DISCUSSION,
        MemoryCategory.SOLVED_PROBLEM,
        MemoryCategory.BUG,
        MemoryCategory.POLICY
    )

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
        title = { Text("Manual File Upload", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        filePicker.launch(arrayOf("application/pdf", "text/csv", "text/plain", "message/rfc822"))
                    },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EchoSignInPurple),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Attach File ($fileName)")
                }

                Text("Select Folder:", style = MaterialTheme.typography.labelMedium, color = EchoSignInInk)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    manualCategories.forEach { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = EchoPortalInsightBg,
                                labelColor = EchoSignInInk,
                                selectedContainerColor = EchoSignInPurple,
                                selectedLabelColor = Color.White
                            ),
                            label = { Text(cat.label) }
                        )
                    }
                }

                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Document Title") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = team, onValueChange = { team = it }, label = { Text("Team Name") }, singleLine = true, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Document Content / Summary") }, minLines = 3, maxLines = 6, colors = lightDialogFieldColors, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(title, selectedCategory, team, fileName, content) },
                enabled = title.isNotBlank() || content.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EchoSignInPurple,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("manual_upload_accept_button")
            ) {
                Text("Accept & Upload")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = EchoSignInMuted) }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesktopLibraryDetailPane(doc: MemoryDocument) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Description,
                contentDescription = null,
                tint = EchoSignInPurple
            )
            Column {
                Text(
                    text = doc.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = EchoSignInInk
                )
                Text(
                    text = "${doc.sourceFileName} · ${doc.pageRef} · ${doc.teamName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = EchoSignInPurple
                )
            }
        }

        HorizontalDivider(color = EchoSignInDivider)

        Text(
            text = "Summary",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EchoSignInPurple
        )
        Text(
            text = doc.summary,
            style = MaterialTheme.typography.bodyMedium,
            color = EchoSignInInk
        )

        if (doc.pastMistakes.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, EchoAmberAlert.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Documented Past Mistakes",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = EchoAmberAlert
                    )
                    doc.pastMistakes.forEach { mistake ->
                        Text(
                            text = "• $mistake",
                            style = MaterialTheme.typography.bodySmall,
                            color = EchoSignInInk
                        )
                    }
                }
            }
        }

        Text(
            text = "Full Content Excerpt",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = EchoSignInMuted
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, EchoSignInBorder, RoundedCornerShape(14.dp))
        ) {
            Text(
                text = doc.content,
                style = MaterialTheme.typography.bodySmall,
                color = EchoSignInInk,
                modifier = Modifier.padding(14.dp)
            )
        }

        if (doc.linkedDocTitles.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                doc.linkedDocTitles.forEach { linkedTitle ->
                    AssistChip(
                        onClick = {},
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = EchoPortalInsightBg,
                            labelColor = EchoSignInInk,
                            leadingIconContentColor = EchoSignInPurple
                        ),
                        leadingIcon = {
                            Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                        },
                        label = { Text(linkedTitle, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MemoryDocumentCard(
    doc: MemoryDocument,
    isSelected: Boolean,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val (catColor, catIcon) = when (doc.resolvedCategory) {
        MemoryCategory.PROJECT -> EchoSignInPurple to Icons.Default.FolderCopy
        MemoryCategory.SOLVED_PROBLEM -> EchoPortalMintGauge to Icons.Default.TaskAlt
        MemoryCategory.DISCUSSION, MemoryCategory.GMAIL_DETAIL -> EchoSignInSky to Icons.Default.Forum
        MemoryCategory.BUG, MemoryCategory.RECENT_PROBLEM -> EchoAmberAlert to Icons.Default.BugReport
        MemoryCategory.POLICY -> EchoRedConflict to Icons.Default.Gavel
    }

    GlassSurface(
        shape = RoundedCornerShape(18.dp),
        cornerRadius = 18.dp,
        topAlpha = if (isSelected) 0.98f else 0.94f,
        bottomAlpha = if (isSelected) 0.92f else 0.88f,
        isSelected = isSelected,
        glowColor = EchoGlowViolet,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = catIcon,
                        contentDescription = doc.resolvedCategory.label,
                        tint = catColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = doc.resolvedCategory.label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = catColor
                    )
                    Text(
                        text = "· ${doc.teamName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EchoSignInMuted
                    )
                }
                if (isAdmin) {
                    GlowIconButton(
                        onClick = onDelete,
                        glowColor = EchoRedConflict,
                        modifier = Modifier
                            .size(44.dp)
                            .testTag("delete_doc_${doc.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete Document (Admin)",
                            tint = EchoRedConflict
                        )
                    }
                }
            }

            Text(
                text = doc.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = EchoSignInInk
            )

            Text(
                text = "${doc.sourceFileName} · ${doc.pageRef}",
                style = MaterialTheme.typography.labelMedium,
                color = EchoSignInPurple
            )

            Text(
                text = doc.summary,
                style = MaterialTheme.typography.bodySmall,
                color = EchoSignInMuted
            )

            if (doc.linkedDocTitles.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    doc.linkedDocTitles.forEach { linkedTitle ->
                        AssistChip(
                            onClick = onClick,
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = EchoPortalInsightBg,
                                labelColor = EchoSignInInk,
                                leadingIconContentColor = EchoSignInPurple
                            ),
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Link,
                                    contentDescription = "Linked Document",
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = linkedTitle,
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
