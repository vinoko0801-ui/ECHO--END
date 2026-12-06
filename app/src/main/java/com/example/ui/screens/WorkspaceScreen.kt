package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.AdminWorkspaceTab
import com.example.model.AuthorizedEmployee
import com.example.model.ChatMessage
import com.example.model.EchoCitation
import com.example.model.MemoryDocument
import com.example.model.PersonaRole
import com.example.model.ProactiveAlert
import com.example.model.TeamRadarEntry
import com.example.model.UiState
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowGlassButton
import com.example.ui.theme.EchoRedConflict
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple

@Composable
fun WorkspaceScreen(
    role: PersonaRole,
    userName: String,
    teamName: String,
    selectedAdminTab: AdminWorkspaceTab,
    onAdminTabSelected: (AdminWorkspaceTab) -> Unit,
    isVerifyingAccess: Boolean,
    accessBlockedMessage: String?,
    documentsState: UiState<List<MemoryDocument>>,
    employeesState: UiState<List<AuthorizedEmployee>>,
    chatMessages: List<ChatMessage>,
    adminMessages: List<ChatMessage>,
    isChatGenerating: Boolean,
    isAdminChatBusy: Boolean,
    isBusy: Boolean,
    proactiveAlert: ProactiveAlert?,
    radars: List<TeamRadarEntry>,
    isRefreshingRadar: Boolean,
    onAskMemory: (String) -> Unit,
    onEmployeeAttachFileUri: (Uri) -> Unit,
    onSendAdminPrompt: (String) -> Unit,
    onAdminUploadSheetUri: (Uri) -> Unit,
    onOpenCitation: (EchoCitation) -> Unit,
    onInspectDocById: (String?) -> Unit,
    onDismissProactiveAlert: () -> Unit,
    onRefreshTeamsRadar: () -> Unit,
    onAddEmployee: (email: String, name: String, team: String, role: String, passkey: String) -> Unit,
    onChangePasskey: (empId: String, newPasskey: String) -> Unit,
    onToggleSuspend: (AuthorizedEmployee) -> Unit,
    onDeleteEmployee: (String) -> Unit,
    onSignOut: () -> Unit,
    isFullScreenDesktop: Boolean = false
) {
    if (isVerifyingAccess) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(color = EchoSignInPurple)
                Text(
                    text = "Verifying Admin approval...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = EchoSignInMuted
                )
            }
        }
        return
    }

    if (!accessBlockedMessage.isNullOrBlank()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            GlassSurface(
                cornerRadius = 26.dp,
                topAlpha = 0.96f,
                bottomAlpha = 0.90f,
                glowColor = EchoRedConflict,
                isSelected = true,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .padding(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Block,
                        contentDescription = "Access Restricted",
                        tint = EchoRedConflict,
                        modifier = Modifier.size(48.dp)
                    )
                    Text(
                        text = "Employee Portal Access Restricted",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = EchoSignInInk,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = accessBlockedMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = EchoSignInMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    GlowGlassButton(
                        onClick = onSignOut,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        Text("Sign Out & Try Again")
                    }
                }
            }
        }
        return
    }

    val docs = (documentsState as? UiState.Success)?.data.orEmpty()
    val employees = (employeesState as? UiState.Success)?.data.orEmpty()

    if (role == PersonaRole.ADMIN) {
        AdminPortalPane(
            selectedTab = selectedAdminTab,
            onTabSelected = onAdminTabSelected,
            adminName = userName,
            adminMessages = adminMessages,
            isAdminChatBusy = isAdminChatBusy,
            employees = employees,
            radars = radars,
            isRefreshingRadar = isRefreshingRadar,
            isBusy = isBusy,
            onSendAdminPrompt = onSendAdminPrompt,
            onUploadSheetUri = onAdminUploadSheetUri,
            onOpenCitation = onOpenCitation,
            onRefreshRadar = onRefreshTeamsRadar,
            onAddEmployee = onAddEmployee,
            onChangePasskey = onChangePasskey,
            onToggleSuspend = onToggleSuspend,
            onDeleteEmployee = onDeleteEmployee,
            isFullScreenDesktop = isFullScreenDesktop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        EmployeePortalPane(
            docs = docs,
            userName = userName,
            teamName = teamName,
            chatMessages = chatMessages,
            isChatGenerating = isChatGenerating,
            proactiveAlert = proactiveAlert,
            onAskMemory = onAskMemory,
            onAttachFileUri = onEmployeeAttachFileUri,
            onOpenCitation = onOpenCitation,
            onInspectDocById = onInspectDocById,
            onDismissProactiveAlert = onDismissProactiveAlert,
            isFullScreenDesktop = isFullScreenDesktop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
