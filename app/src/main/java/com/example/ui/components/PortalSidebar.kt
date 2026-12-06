package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AdminWorkspaceTab
import com.example.model.PersonaRole
import com.example.model.SearchHistoryEntry
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoPortalNavy
import com.example.ui.theme.EchoPortalNavyPill
import com.example.ui.theme.EchoPortalSidebarBg
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple

@Composable
fun PortalSidebar(
    role: PersonaRole,
    userName: String,
    departmentBadge: String,
    isLibraryActive: Boolean,
    searchHistory: List<SearchHistoryEntry>,
    onOpenLibrary: () -> Unit,
    onOpenWorkspace: () -> Unit,
    onOpenProfile: () -> Unit,
    onSelectAdminTab: (AdminWorkspaceTab) -> Unit,
    onQuickEmployeePrompt: (String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    isFullScreenDesktop: Boolean = false,
    onSwitchToMobileView: (() -> Unit)? = null
) {
    var sidebarSearch by remember { mutableStateOf("") }
    var selectedShortcut by remember { mutableStateOf<String?>(null) }

    val shape = if (isFullScreenDesktop) RectangleShape else RoundedCornerShape(24.dp)

    val topBgAlpha = if (isFullScreenDesktop) 0.92f else 0.98f
    val bottomBgAlpha = if (isFullScreenDesktop) 0.86f else 0.96f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxHeight()
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = topBgAlpha),
                        EchoPortalSidebarBg.copy(alpha = bottomBgAlpha)
                    )
                )
            )
            .then(
                if (isFullScreenDesktop) Modifier
                else Modifier.border(1.dp, Color.White.copy(alpha = 0.92f), shape)
            )
    ) {
        val isShortWebViewport = isFullScreenDesktop && maxHeight < 520.dp
        Row(modifier = Modifier.fillMaxHeight()) {
            Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                // Top Frosted Dark Navy Header
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    EchoPortalNavy.copy(alpha = 0.98f),
                                    EchoPortalNavyPill.copy(alpha = 0.95f)
                                )
                            )
                        )
                        .padding(
                            horizontal = if (isShortWebViewport) 12.dp else 16.dp,
                            vertical = if (isShortWebViewport) 10.dp else 14.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(if (isShortWebViewport) 8.dp else 10.dp)
                ) {
                    if (isFullScreenDesktop && onSwitchToMobileView != null && !isShortWebViewport) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            GlassSurface(
                                cornerRadius = 50.dp,
                                topAlpha = 0.20f,
                                bottomAlpha = 0.12f,
                                tintColor = Color.White,
                                borderTint = Color.White,
                                glowColor = EchoGlowViolet,
                                onClick = onSwitchToMobileView,
                                modifier = Modifier.testTag("switch_to_mobile_view_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Smartphone,
                                        contentDescription = "Switch to Mobile View",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Mobile View",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .padding(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.88f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "User Profile",
                                tint = EchoPortalNavyPill,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (role == PersonaRole.ADMIN) "Admin User" else userName.ifBlank { "Employee User" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.80f)
                            ) {
                                Text(
                                    text = if (role == PersonaRole.ADMIN) "Admin Portal" else departmentBadge.ifBlank { "Department" },
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                    color = EchoPortalNavy,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Glowing Translucent Library / Chat Box Button
                    GlowGlassButton(
                        onClick = {
                            selectedShortcut = null
                            if (isLibraryActive) onOpenWorkspace() else onOpenLibrary()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("sidebar_library_button")
                    ) {
                        Text(
                            text = if (isLibraryActive) "Back to Chat Box" else "Library",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Bottom Frosted Navigation & History Panel
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = sidebarSearch,
                        onValueChange = { sidebarSearch = it },
                        placeholder = { Text("Search", color = EchoSignInMuted) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = EchoSignInMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(50),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                            focusedBorderColor = EchoSignInPurple,
                            unfocusedBorderColor = EchoSignInBorder,
                            focusedTextColor = EchoSignInInk,
                            unfocusedTextColor = EchoSignInInk
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Chat History",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = EchoSignInInk,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        if (role == PersonaRole.ADMIN) {
                            val adminShortcuts = listOf(
                                "Employee Access Sheet" to { onSelectAdminTab(AdminWorkspaceTab.AI_PROVISIONING_CHAT) },
                                "Team Summaries" to { onSelectAdminTab(AdminWorkspaceTab.TEAMS_RADAR) },
                                "Shared Issues" to { onSelectAdminTab(AdminWorkspaceTab.TEAMS_RADAR) },
                                "Active Credentials" to { onSelectAdminTab(AdminWorkspaceTab.ACTIVE_CREDENTIALS) }
                            ).filter {
                                sidebarSearch.isBlank() || it.first.contains(sidebarSearch, ignoreCase = true)
                            }

                            adminShortcuts.forEach { (label, action) ->
                                SidebarHistoryRow(
                                    label = label,
                                    isSelected = selectedShortcut == label && !isLibraryActive,
                                    onClick = {
                                        selectedShortcut = label
                                        action()
                                    }
                                )
                            }
                        } else {
                            if (sidebarSearch.isBlank() || "Memory Library".contains(sidebarSearch, ignoreCase = true)) {
                                SidebarHistoryRow(
                                    label = "Memory Library",
                                    isSelected = isLibraryActive,
                                    onClick = {
                                        selectedShortcut = "Memory Library"
                                        onOpenLibrary()
                                    }
                                )
                            }
                            if (searchHistory.isEmpty()) {
                                Text(
                                    text = "Your recent searches will appear here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EchoSignInMuted,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val recentFiltered = searchHistory.filter {
                            sidebarSearch.isBlank() || it.queryText.contains(sidebarSearch, ignoreCase = true)
                        }.take(5)
                        if (recentFiltered.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = EchoSignInMuted,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            recentFiltered.forEach { entry ->
                                val rowLabel = entry.queryText.take(32)
                                SidebarHistoryRow(
                                    label = rowLabel,
                                    isSelected = selectedShortcut == entry.id,
                                    onClick = {
                                        selectedShortcut = entry.id
                                        onOpenWorkspace()
                                        if (role == PersonaRole.EMPLOYEE) {
                                            onQuickEmployeePrompt(entry.queryText)
                                        }
                                    }
                                )
                            }
                        }
                    }

                    // Bottom Frosted Sign Out Pill with Click Glow
                    GlowOutlinedGlassButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .testTag("sign_out_button")
                    ) {
                        Text(
                            text = "Sign Out",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium,
                            color = EchoSignInInk
                        )
                    }
                }
            }
            if (isFullScreenDesktop) {
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
private fun SidebarHistoryRow(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    GlassSurface(
        shape = RoundedCornerShape(12.dp),
        cornerRadius = 12.dp,
        topAlpha = if (isSelected) 0.98f else 0.90f,
        bottomAlpha = if (isSelected) 0.92f else 0.82f,
        isSelected = isSelected,
        glowColor = EchoGlowViolet,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) EchoSignInPurple else EchoSignInInk,
                maxLines = 1
            )
        }
    }
}
