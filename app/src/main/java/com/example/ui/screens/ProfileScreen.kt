package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.AuthorizedEmployee
import com.example.model.PersonaRole
import com.example.model.SearchHistoryEntry
import com.example.model.UiState
import com.example.model.UserWorkspaceProfile
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowChoicePill
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowIconButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.theme.EchoEmeraldSuccess
import com.example.ui.theme.EchoGlowCyan
import com.example.ui.theme.EchoGlowMint
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoIndigoPrimary
import com.example.ui.theme.EchoRedConflict
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple

@Composable
fun ProfileScreen(
    profileState: UiState<UserWorkspaceProfile?>,
    employeesState: UiState<List<AuthorizedEmployee>>,
    historyState: UiState<List<SearchHistoryEntry>>,
    isBusy: Boolean,
    onSwitchRole: (PersonaRole) -> Unit,
    onActivateLicense: (String) -> Unit,
    onImportWhitelistCsv: (Uri) -> Unit,
    onAddEmployee: (String, String, String, String) -> Unit,
    onRemoveEmployee: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val profile = (profileState as? UiState.Success)?.data
    val employees = (employeesState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()
    val role = profile?.resolvedRole ?: PersonaRole.EMPLOYEE

    var licenseKeyInput by remember(profile?.licenseKey) {
        mutableStateOf(profile?.licenseKey ?: "NEXA-2026-ECHO")
    }
    var newEmpEmail by remember { mutableStateOf("") }
    var newEmpName by remember { mutableStateOf("") }

    val csvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onImportWhitelistCsv(uri)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        val isDesktopColumns = maxWidth >= 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isDesktopColumns) {
                // Desktop 2-Column Layout
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ProfileIdentityCard(
                            profile = profile,
                            role = role,
                            onSwitchRole = onSwitchRole
                        )
                        SignOutButton(onSignOut = onSignOut)
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (role == PersonaRole.ADMIN) {
                            AdminConsoleCard(
                                profile = profile,
                                employees = employees,
                                licenseKeyInput = licenseKeyInput,
                                onLicenseKeyChange = { licenseKeyInput = it },
                                newEmpEmail = newEmpEmail,
                                onNewEmpEmailChange = { newEmpEmail = it },
                                newEmpName = newEmpName,
                                onNewEmpNameChange = { newEmpName = it },
                                isBusy = isBusy,
                                onActivateLicense = onActivateLicense,
                                onPickCsv = {
                                    csvLauncher.launch(
                                        arrayOf("text/csv", "text/comma-separated-values", "text/plain")
                                    )
                                },
                                onAddEmployee = {
                                    onAddEmployee(newEmpEmail, newEmpName, "Platform Engineering", "Engineer")
                                    newEmpEmail = ""
                                    newEmpName = ""
                                },
                                onRemoveEmployee = onRemoveEmployee
                            )
                        }
                        SearchHistoryCard(history = history)
                    }
                }
            } else {
                // Mobile Single-Column Layout
                ProfileIdentityCard(
                    profile = profile,
                    role = role,
                    onSwitchRole = onSwitchRole
                )
                if (role == PersonaRole.ADMIN) {
                    AdminConsoleCard(
                        profile = profile,
                        employees = employees,
                        licenseKeyInput = licenseKeyInput,
                        onLicenseKeyChange = { licenseKeyInput = it },
                        newEmpEmail = newEmpEmail,
                        onNewEmpEmailChange = { newEmpEmail = it },
                        newEmpName = newEmpName,
                        onNewEmpNameChange = { newEmpName = it },
                        isBusy = isBusy,
                        onActivateLicense = onActivateLicense,
                        onPickCsv = {
                            csvLauncher.launch(
                                arrayOf("text/csv", "text/comma-separated-values", "text/plain")
                            )
                        },
                        onAddEmployee = {
                            onAddEmployee(newEmpEmail, newEmpName, "Platform Engineering", "Engineer")
                            newEmpEmail = ""
                            newEmpName = ""
                        },
                        onRemoveEmployee = onRemoveEmployee
                    )
                }
                SearchHistoryCard(history = history)
                SignOutButton(onSignOut = onSignOut)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ProfileIdentityCard(
    profile: UserWorkspaceProfile?,
    role: PersonaRole,
    onSwitchRole: (PersonaRole) -> Unit
) {
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.90f,
        borderTint = EchoGlowViolet,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val initials = (profile?.displayName ?: "NE")
                    .split(" ")
                    .take(2)
                    .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                    .joinToString("")
                    .ifBlank { "NE" }
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(EchoIndigoPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profile?.displayName ?: "Enterprise User",
                        style = MaterialTheme.typography.titleLarge,
                        color = EchoSignInInk
                    )
                    Text(
                        text = profile?.workmail?.takeIf { it.isNotBlank() } ?: profile?.email ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = EchoSignInMuted
                    )
                    Text(
                        text = "${profile?.organizationName ?: "Enterprise"} · ${profile?.teamName ?: "Platform Engineering"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = EchoSignInPurple
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Active Persona:",
                    style = MaterialTheme.typography.labelLarge,
                    color = EchoSignInMuted
                )
                GlowChoicePill(
                    label = "Admin",
                    selected = role == PersonaRole.ADMIN,
                    onClick = { onSwitchRole(PersonaRole.ADMIN) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                )
                GlowChoicePill(
                    label = "Employee",
                    selected = role == PersonaRole.EMPLOYEE,
                    onClick = { onSwitchRole(PersonaRole.EMPLOYEE) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminConsoleCard(
    profile: UserWorkspaceProfile?,
    employees: List<AuthorizedEmployee>,
    licenseKeyInput: String,
    onLicenseKeyChange: (String) -> Unit,
    newEmpEmail: String,
    onNewEmpEmailChange: (String) -> Unit,
    newEmpName: String,
    onNewEmpNameChange: (String) -> Unit,
    isBusy: Boolean,
    onActivateLicense: (String) -> Unit,
    onPickCsv: () -> Unit,
    onAddEmployee: () -> Unit,
    onRemoveEmployee: (String) -> Unit
) {
    val frostedFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
        focusedBorderColor = EchoSignInPurple,
        unfocusedBorderColor = EchoSignInBorder,
        focusedTextColor = EchoSignInInk,
        unfocusedTextColor = EchoSignInInk,
        focusedLabelColor = EchoSignInPurple,
        unfocusedLabelColor = EchoSignInMuted
    )

    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.89f,
        borderTint = EchoGlowCyan,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = null,
                    tint = EchoSignInPurple
                )
                Text(
                    text = "Admin Console: License & Whitelist",
                    style = MaterialTheme.typography.titleMedium,
                    color = EchoSignInInk,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = licenseKeyInput,
                    onValueChange = onLicenseKeyChange,
                    label = { Text("License Key") },
                    leadingIcon = { Icon(Icons.Default.Key, contentDescription = null, tint = EchoSignInPurple) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = frostedFieldColors,
                    modifier = Modifier.weight(1f)
                )
                GlowGlassButton(
                    onClick = { onActivateLicense(licenseKeyInput) },
                    enabled = licenseKeyInput.length >= 4 && !isBusy,
                    glowColor = EchoGlowViolet,
                    modifier = Modifier.height(50.dp)
                ) {
                    Text(if (profile?.licenseActivated == true) "Active" else "Activate")
                }
            }

            GlowOutlinedGlassButton(
                onClick = onPickCsv,
                glowColor = EchoGlowCyan,
                contentColor = EchoSignInInk,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("upload_whitelist_csv_button")
            ) {
                Icon(Icons.Default.UploadFile, contentDescription = null, tint = EchoSignInPurple)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload CSV / Sheet Employee Whitelist")
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newEmpEmail,
                    onValueChange = onNewEmpEmailChange,
                    placeholder = { Text("employee@nexatech.io", color = EchoSignInMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = frostedFieldColors,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = newEmpName,
                    onValueChange = onNewEmpNameChange,
                    placeholder = { Text("Name", color = EchoSignInMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = frostedFieldColors,
                    modifier = Modifier.weight(0.8f)
                )
                GlowGlassButton(
                    onClick = onAddEmployee,
                    enabled = newEmpEmail.contains("@"),
                    glowColor = EchoGlowMint,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("profile_manual_add_ok_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonAdd,
                        contentDescription = "OK & Add Employee",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("OK", maxLines = 1)
                }
            }

            Text(
                text = "Authorized Employees (${employees.size})",
                style = MaterialTheme.typography.labelMedium,
                color = EchoEmeraldSuccess,
                fontWeight = FontWeight.SemiBold
            )
            employees.take(8).forEach { emp ->
                GlassSurface(
                    shape = RoundedCornerShape(14.dp),
                    cornerRadius = 14.dp,
                    topAlpha = 0.95f,
                    bottomAlpha = 0.88f,
                    borderTint = EchoGlowViolet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = emp.fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = EchoSignInInk,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${emp.email} · ${emp.teamName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = EchoSignInMuted
                            )
                        }
                        GlowIconButton(
                            onClick = { onRemoveEmployee(emp.id) },
                            glowColor = EchoRedConflict,
                            containerColor = EchoRedConflict.copy(alpha = 0.12f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove Employee",
                                tint = EchoRedConflict,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchHistoryCard(history: List<SearchHistoryEntry>) {
    GlassSurface(
        shape = RoundedCornerShape(22.dp),
        cornerRadius = 22.dp,
        topAlpha = 0.95f,
        bottomAlpha = 0.89f,
        borderTint = EchoGlowViolet,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = EchoSignInPurple
                )
                Text(
                    text = "Search & Analysis History (${history.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = EchoSignInInk,
                    fontWeight = FontWeight.Bold
                )
            }

            if (history.isEmpty()) {
                Text(
                    text = "No queries recorded yet. Ask Echo or analyze a project in Workspace.",
                    style = MaterialTheme.typography.bodySmall,
                    color = EchoSignInMuted
                )
            } else {
                history.take(10).forEach { entry ->
                    GlassSurface(
                        shape = RoundedCornerShape(14.dp),
                        cornerRadius = 14.dp,
                        topAlpha = 0.95f,
                        bottomAlpha = 0.88f,
                        borderTint = EchoGlowCyan,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = entry.resolvedMode.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EchoSignInPurple,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${entry.similarityScore}% match",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EchoEmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Text(
                                text = entry.queryText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = EchoSignInInk,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = entry.summaryPreview,
                                style = MaterialTheme.typography.bodySmall,
                                color = EchoSignInMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SignOutButton(onSignOut: () -> Unit) {
    GlowOutlinedGlassButton(
        onClick = onSignOut,
        glowColor = EchoRedConflict,
        contentColor = EchoRedConflict,
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("sign_out_button")
    ) {
        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = EchoRedConflict)
        Spacer(modifier = Modifier.width(8.dp))
        Text("Sign Out", color = EchoRedConflict, fontWeight = FontWeight.SemiBold)
    }
}
