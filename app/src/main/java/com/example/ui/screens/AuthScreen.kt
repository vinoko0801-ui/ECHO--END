package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.AppViewMode
import com.example.model.PersonaRole
import com.example.ui.components.EchoGlassBackdrop
import com.example.ui.components.GlassSurface
import com.example.ui.components.GlowChoicePill
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.components.echoGlow
import com.example.ui.components.onHardwareEnterSubmit
import com.example.ui.theme.EchoSignInAvatarPink
import com.example.ui.theme.EchoSignInBg
import com.example.ui.theme.EchoSignInBorder
import com.example.ui.theme.EchoSignInCoral
import com.example.ui.theme.EchoSignInDivider
import com.example.ui.theme.EchoSignInIllustrationCream
import com.example.ui.theme.EchoSignInIllustrationSky
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMint
import com.example.ui.theme.EchoSignInMuted
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInShieldLavender
import com.example.ui.theme.EchoSignInSky
import com.example.ui.theme.EchoSignInSlateStroke
import com.example.ui.theme.EchoSignInTrack
import com.example.ui.theme.EchoSignInYellow

import kotlinx.coroutines.launch

@Composable
fun AuthScreen(
    selectedRole: PersonaRole,
    workmail: String,
    passkey: String,
    rememberMe: Boolean,
    onRoleSelected: (PersonaRole) -> Unit,
    onWorkmailChange: (String) -> Unit,
    onPasskeyChange: (String) -> Unit,
    onRememberMeChange: (Boolean) -> Unit,
    onAuthenticate: suspend (PersonaRole, String, String, Boolean) -> Result<Unit>,
    viewMode: AppViewMode = AppViewMode.AUTO,
    onViewModeChange: (AppViewMode) -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    var passkeyVisible by rememberSaveable { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }
    var showForgotPasskeyDialog by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    fun submitLogin() {
        focusManager.clearFocus()
        val trimmedMail = workmail.trim()
        if (trimmedMail.isEmpty() || !trimmedMail.contains("@") || !trimmedMail.contains(".")) {
            authError = "Enter a valid Workmail address."
            return
        }
        if (selectedRole == PersonaRole.ADMIN) {
            if (!trimmedMail.equals("demo@gmail.com", ignoreCase = true) || passkey != "Admin") {
                authError = "Invalid Admin credentials. Use demo@gmail.com and passkey Admin."
                return
            }
        } else if (passkey.length < 4) {
            authError = "Enter your Admin-approved Passkey (at least 4 characters)."
            return
        }

        authError = null
        isLoading = true
        scope.launch {
            val result = onAuthenticate(selectedRole, trimmedMail, passkey, rememberMe)
            isLoading = false
            result.onFailure { err ->
                authError = err.localizedMessage ?: "Sign in failed."
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(EchoSignInBg)
    ) {
        val isDesktopLayout = when (viewMode) {
            AppViewMode.DESKTOP_FULLSCREEN -> true
            AppViewMode.MOBILE -> false
            AppViewMode.AUTO -> maxWidth >= 600.dp || (maxWidth > maxHeight && maxWidth >= 480.dp)
        }
        val isShortHorizontal = maxHeight < 520.dp

        EchoGlassBackdrop(modifier = Modifier.fillMaxSize())

        if (isDesktopLayout) {
            // Web Application Landing Layout (Horizontal / Laptop / Desktop Mode)
            Box(modifier = Modifier.fillMaxSize()) {
                // Full-bleed purple & mint geometric web backdrop ribbons
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val purplePath = Path().apply {
                        moveTo(0f, h * 0.56f)
                        lineTo(w * 0.78f, h)
                        lineTo(0f, h)
                        close()
                    }
                    drawPath(path = purplePath, color = EchoSignInPurple.copy(alpha = 0.86f))

                    val mintPath = Path().apply {
                        moveTo(w, h * 0.52f)
                        lineTo(w, h)
                        lineTo(w * 0.22f, h)
                        close()
                    }
                    drawPath(path = mintPath, color = EchoSignInMint.copy(alpha = 0.86f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .imePadding()
                        .padding(
                            horizontal = if (isShortHorizontal) 16.dp else 28.dp,
                            vertical = if (isShortHorizontal) 10.dp else 20.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Web Header Strip: Brand Logo + Mobile View Switcher
                    Box(modifier = Modifier.fillMaxWidth()) {
                        if (!isShortHorizontal) {
                            Box(modifier = Modifier.align(Alignment.Center)) {
                                BrandLogoHeader()
                            }
                        } else {
                            Row(
                                modifier = Modifier.align(Alignment.CenterStart),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BrandLogoDotsOnly()
                                Text(
                                    text = stringResource(R.string.app_name).uppercase(),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        letterSpacing = 2.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = EchoSignInInk
                                )
                            }
                        }
                        ViewModeSwitchChip(
                            isDesktop = true,
                            onClick = { onViewModeChange(AppViewMode.MOBILE) },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        )
                    }

                    Spacer(modifier = Modifier.height(if (isShortHorizontal) 8.dp else 18.dp))

                    // Centered Floating Frosted Glass Web App Card
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassSurface(
                            cornerRadius = 26.dp,
                            topAlpha = 0.97f,
                            bottomAlpha = 0.94f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 980.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = if (isShortHorizontal) 16.dp else 28.dp,
                                        vertical = if (isShortHorizontal) 14.dp else 28.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Left Web Card Column: Security Illustration + Role Switcher
                                Column(
                                    modifier = Modifier
                                        .weight(0.46f)
                                        .verticalScroll(rememberScrollState()),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(if (isShortHorizontal) 10.dp else 18.dp)
                                ) {
                                    MonitorShieldIllustration(
                                        modifier = Modifier.size(
                                            width = if (isShortHorizontal) 168.dp else 240.dp,
                                            height = if (isShortHorizontal) 128.dp else 190.dp
                                        )
                                    )
                                    RoleSwitcherPill(
                                        selectedRole = selectedRole,
                                        onRoleSelected = onRoleSelected,
                                        modifier = Modifier.widthIn(max = 260.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = if (isShortHorizontal) 12.dp else 24.dp)
                                        .width(1.dp)
                                        .height(if (isShortHorizontal) 240.dp else 360.dp)
                                        .background(EchoSignInDivider)
                                )

                                // Right Web Card Column: Login Form
                                Column(
                                    modifier = Modifier
                                        .weight(0.54f)
                                        .verticalScroll(rememberScrollState())
                                        .padding(end = if (isShortHorizontal) 4.dp else 12.dp)
                                ) {
                                    LoginFormContent(
                                        selectedRole = selectedRole,
                                        workmail = workmail,
                                        onWorkmailChange = {
                                            authError = null
                                            onWorkmailChange(it)
                                        },
                                        passkey = passkey,
                                        onPasskeyChange = {
                                            authError = null
                                            onPasskeyChange(it)
                                        },
                                        passkeyVisible = passkeyVisible,
                                        onTogglePasskeyVisibility = { passkeyVisible = !passkeyVisible },
                                        rememberMe = rememberMe,
                                        onRememberMeChange = onRememberMeChange,
                                        authError = authError,
                                        isLoading = isLoading,
                                        onFillDemoAdmin = {
                                            authError = null
                                            onRoleSelected(PersonaRole.ADMIN)
                                            onWorkmailChange("demo@gmail.com")
                                            onPasskeyChange("Admin")
                                        },
                                        onLoginClick = ::submitLogin,
                                        onForgotPasskeyClick = { showForgotPasskeyDialog = true },
                                        onTermsClick = { showTermsDialog = true }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Mobile Stacked Glass Layout
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                val purplePath = Path().apply {
                    moveTo(0f, h * 0.64f)
                    lineTo(w * 0.72f, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(path = purplePath, color = EchoSignInPurple.copy(alpha = 0.84f))

                val mintPath = Path().apply {
                    moveTo(w, h * 0.48f)
                    lineTo(w, h)
                    lineTo(w * 0.08f, h)
                    close()
                }
                drawPath(path = mintPath, color = EchoSignInMint.copy(alpha = 0.82f))
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    ViewModeSwitchChip(
                        isDesktop = false,
                        onClick = { onViewModeChange(AppViewMode.DESKTOP_FULLSCREEN) }
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                BrandLogoHeader()
                Spacer(modifier = Modifier.height(16.dp))

                GlassSurface(
                    cornerRadius = 26.dp,
                    topAlpha = 0.97f,
                    bottomAlpha = 0.94f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 520.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        MonitorShieldIllustration(
                            modifier = Modifier.size(width = 210.dp, height = 165.dp)
                        )
                        RoleSwitcherPill(
                            selectedRole = selectedRole,
                            onRoleSelected = onRoleSelected,
                            modifier = Modifier.widthIn(max = 280.dp)
                        )
                        HorizontalDivider(color = EchoSignInDivider.copy(alpha = 0.7f))
                        LoginFormContent(
                            selectedRole = selectedRole,
                            workmail = workmail,
                            onWorkmailChange = {
                                authError = null
                                onWorkmailChange(it)
                            },
                            passkey = passkey,
                            onPasskeyChange = {
                                authError = null
                                onPasskeyChange(it)
                            },
                            passkeyVisible = passkeyVisible,
                            onTogglePasskeyVisibility = { passkeyVisible = !passkeyVisible },
                            rememberMe = rememberMe,
                            onRememberMeChange = onRememberMeChange,
                            authError = authError,
                            isLoading = isLoading,
                            onFillDemoAdmin = {
                                authError = null
                                onRoleSelected(PersonaRole.ADMIN)
                                onWorkmailChange("demo@gmail.com")
                                onPasskeyChange("Admin")
                            },
                            onLoginClick = ::submitLogin,
                            onForgotPasskeyClick = { showForgotPasskeyDialog = true },
                            onTermsClick = { showTermsDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showForgotPasskeyDialog) {
        AlertDialog(
            onDismissRequest = { showForgotPasskeyDialog = false },
            containerColor = Color.White,
            titleContentColor = EchoSignInInk,
            textContentColor = EchoSignInMuted,
            title = {
                Text(
                    text = "Reset or Request Passkey",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = "Demo Admin Access: demo@gmail.com with Passkey 'Admin'.\n\nEmployee Portal Access: Employees must be approved by an Admin first (via Active Credentials or uploaded PDF/CSV/TXT sheet) and log in with their approved Workmail and Passkey."
                )
            },
            confirmButton = {
                TextButton(onClick = { showForgotPasskeyDialog = false }) {
                    Text("Got it", color = EchoSignInPurple)
                }
            }
        )
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            containerColor = Color.White,
            titleContentColor = EchoSignInInk,
            textContentColor = EchoSignInMuted,
            title = {
                Text(
                    text = "Terms of Use & Privacy Policy",
                    fontWeight = FontWeight.SemiBold
                )
            },
            text = {
                Text(
                    text = "Project Echo stores organizational memory documents, search history, and Admin-approved employee credentials locally on your device and uses Gemini AI for analysis. Access is gated strictly by Workmail and Admin-issued passkeys."
                )
            },
            confirmButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("Close", color = EchoSignInPurple)
                }
            }
        )
    }
}

@Composable
private fun ViewModeSwitchChip(
    isDesktop: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlowOutlinedGlassButton(
        onClick = onClick,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 7.dp),
        modifier = modifier.testTag("auth_view_mode_toggle")
    ) {
        Icon(
            imageVector = if (isDesktop) Icons.Default.Smartphone else Icons.Default.DesktopWindows,
            contentDescription = if (isDesktop) "Mobile View" else "Desktop Full Screen",
            tint = EchoSignInPurple,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = if (isDesktop) "Mobile View" else "Desktop Full Screen",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = EchoSignInInk
        )
    }
}

@Composable
private fun BrandLogoDotsOnly() {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(EchoSignInCoral)
        )
        Box(
            modifier = Modifier
                .offset(x = (-5).dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(EchoSignInMint)
        )
        Box(
            modifier = Modifier
                .offset(x = (-10).dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(EchoSignInSky)
        )
        Box(
            modifier = Modifier
                .offset(x = (-15).dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(EchoSignInYellow)
        )
    }
}

@Composable
private fun BrandLogoHeader() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(EchoSignInCoral)
            )
            Box(
                modifier = Modifier
                    .offset(x = (-6).dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(EchoSignInMint)
            )
            Box(
                modifier = Modifier
                    .offset(x = (-12).dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(EchoSignInSky)
            )
            Box(
                modifier = Modifier
                    .offset(x = (-18).dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(EchoSignInYellow)
            )
        }
        Text(
            text = stringResource(R.string.app_name).uppercase(),
            style = MaterialTheme.typography.labelLarge.copy(
                letterSpacing = 2.4.sp,
                fontWeight = FontWeight.SemiBold
            ),
            color = EchoSignInInk
        )
    }
}

@Composable
private fun RoleSwitcherPill(
    selectedRole: PersonaRole,
    onRoleSelected: (PersonaRole) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.90f))
            .border(1.dp, EchoSignInBorder, RoundedCornerShape(50))
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlowChoicePill(
            label = PersonaRole.ADMIN.label,
            selected = selectedRole == PersonaRole.ADMIN,
            onClick = { onRoleSelected(PersonaRole.ADMIN) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("admin_tab_button")
        )
        GlowChoicePill(
            label = PersonaRole.EMPLOYEE.label,
            selected = selectedRole == PersonaRole.EMPLOYEE,
            onClick = { onRoleSelected(PersonaRole.EMPLOYEE) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .testTag("employee_tab_button")
        )
    }
}

@Composable
private fun LoginFormContent(
    selectedRole: PersonaRole,
    workmail: String,
    onWorkmailChange: (String) -> Unit,
    passkey: String,
    onPasskeyChange: (String) -> Unit,
    passkeyVisible: Boolean,
    onTogglePasskeyVisibility: () -> Unit,
    rememberMe: Boolean,
    onRememberMeChange: (Boolean) -> Unit,
    authError: String?,
    isLoading: Boolean,
    onFillDemoAdmin: () -> Unit,
    onLoginClick: () -> Unit,
    onForgotPasskeyClick: () -> Unit,
    onTermsClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        // Short purple accent bar
        Box(
            modifier = Modifier
                .size(width = 24.dp, height = 3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(EchoSignInPurple)
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (selectedRole == PersonaRole.ADMIN) {
                "Login as an Admin User"
            } else {
                "Login as a Employee User"
            },
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp
            ),
            color = EchoSignInInk
        )

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = workmail,
            onValueChange = onWorkmailChange,
            placeholder = {
                Text(
                    text = "Workmail",
                    color = EchoSignInMuted.copy(alpha = 0.7f)
                )
            },
            trailingIcon = {
                Icon(
                    imageVector = Icons.Outlined.Person,
                    contentDescription = "Workmail icon",
                    tint = EchoSignInMuted
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EchoSignInPurple,
                unfocusedBorderColor = EchoSignInBorder,
                focusedTextColor = EchoSignInInk,
                unfocusedTextColor = EchoSignInInk,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                cursorColor = EchoSignInPurple
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("workmail_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = passkey,
            onValueChange = onPasskeyChange,
            placeholder = {
                Text(
                    text = "Passkey",
                    color = EchoSignInMuted.copy(alpha = 0.7f)
                )
            },
            trailingIcon = {
                IconButton(
                    onClick = onTogglePasskeyVisibility,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = if (passkeyVisible) {
                            Icons.Outlined.LockOpen
                        } else {
                            Icons.Outlined.Lock
                        },
                        contentDescription = if (passkeyVisible) "Hide passkey" else "Show passkey",
                        tint = EchoSignInMuted
                    )
                }
            },
            singleLine = true,
            visualTransformation = if (passkeyVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            shape = RoundedCornerShape(50),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { onLoginClick() }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = EchoSignInPurple,
                unfocusedBorderColor = EchoSignInBorder,
                focusedTextColor = EchoSignInInk,
                unfocusedTextColor = EchoSignInInk,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                cursorColor = EchoSignInPurple
            ),
            modifier = Modifier
                .fillMaxWidth()
                .onHardwareEnterSubmit(enabled = !isLoading, onSubmit = onLoginClick)
                .testTag("passkey_input")
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onRememberMeChange(!rememberMe) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = onRememberMeChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = EchoSignInPurple,
                    uncheckedColor = EchoSignInBorder,
                    checkmarkColor = Color.White
                ),
                modifier = Modifier.testTag("remember_me_checkbox")
            )
            Text(
                text = "Remember me",
                style = MaterialTheme.typography.bodySmall,
                color = EchoSignInMuted
            )
        }

        if (!authError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                color = EchoSignInCoral.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = authError,
                    color = EchoSignInCoral,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        GlowGlassButton(
            onClick = onLoginClick,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("login_button")
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Color.White,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "LOGIN",
                    style = MaterialTheme.typography.labelLarge.copy(
                        letterSpacing = 1.6.sp,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (selectedRole == PersonaRole.ADMIN) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                val demoInteraction = remember { MutableInteractionSource() }
                val demoPressed by demoInteraction.collectIsPressedAsState()
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.92f),
                    modifier = Modifier
                        .echoGlow(
                            glowColor = EchoSignInPurple,
                            isActive = false,
                            isPressed = demoPressed,
                            cornerRadius = 20.dp
                        )
                        .border(
                            1.dp,
                            EchoSignInPurple.copy(alpha = if (demoPressed) 0.9f else 0.35f),
                            RoundedCornerShape(50)
                        )
                        .clip(RoundedCornerShape(50))
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(
                            interactionSource = demoInteraction,
                            indication = null,
                            onClick = onFillDemoAdmin
                        )
                        .testTag("fill_demo_admin_pill")
                ) {
                    Text(
                        text = "Use Demo Admin: demo@gmail.com / Admin",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = EchoSignInPurple,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(onClick = onForgotPasskeyClick) {
                Text(
                    text = "Forgot your passkey?",
                    style = MaterialTheme.typography.bodySmall,
                    color = EchoSignInMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            TextButton(onClick = onTermsClick) {
                Text(
                    text = "Terms of use. Privacy policy",
                    style = MaterialTheme.typography.bodySmall,
                    color = EchoSignInMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun MonitorShieldIllustration(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeWidth = 2.4.dp.toPx()

        // Soft backdrop circles
        drawCircle(
            color = EchoSignInIllustrationSky,
            radius = w * 0.34f,
            center = Offset(w * 0.56f, h * 0.48f)
        )
        drawCircle(
            color = EchoSignInIllustrationCream,
            radius = w * 0.23f,
            center = Offset(w * 0.28f, h * 0.65f)
        )

        // Small decorative dots & rings
        drawCircle(
            color = EchoSignInPurple,
            radius = 4.dp.toPx(),
            center = Offset(w * 0.54f, h * 0.12f)
        )
        drawCircle(
            color = EchoSignInSky,
            radius = 3.5.dp.toPx(),
            center = Offset(w * 0.68f, h * 0.87f)
        )
        drawCircle(
            color = EchoSignInCoral,
            radius = 3.5.dp.toPx(),
            center = Offset(w * 0.08f, h * 0.57f),
            style = Stroke(width = 1.6.dp.toPx())
        )
        drawCircle(
            color = EchoSignInMuted.copy(alpha = 0.45f),
            radius = 2.5.dp.toPx(),
            center = Offset(w * 0.90f, h * 0.63f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Dashed arc behind monitor into shield
        val dashPath = Path().apply {
            moveTo(w * 0.21f, h * 0.52f)
            cubicTo(w * 0.04f, h * 0.24f, w * 0.44f, h * 0.12f, w * 0.66f, h * 0.37f)
        }
        drawPath(
            path = dashPath,
            color = EchoSignInSlateStroke,
            style = Stroke(
                width = 1.6.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
            )
        )

        // Monitor stand
        drawRect(
            color = EchoSignInSlateStroke,
            topLeft = Offset(w * 0.455f, h * 0.72f),
            size = Size(w * 0.09f, h * 0.10f)
        )
        drawRoundRect(
            color = EchoSignInSlateStroke,
            topLeft = Offset(w * 0.40f, h * 0.81f),
            size = Size(w * 0.20f, h * 0.032f),
            cornerRadius = CornerRadius(6f, 6f)
        )

        // Monitor outer body
        val monLeft = w * 0.22f
        val monTop = h * 0.30f
        val monW = w * 0.56f
        val monH = h * 0.43f
        val bezelH = h * 0.095f

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(monLeft, monTop),
            size = Size(monW, monH),
            cornerRadius = CornerRadius(14f, 14f)
        )

        // Mint bottom bezel inside monitor
        drawRoundRect(
            color = EchoSignInMint,
            topLeft = Offset(monLeft, monTop + monH - bezelH),
            size = Size(monW, bezelH),
            cornerRadius = CornerRadius(12f, 12f)
        )
        drawRect(
            color = EchoSignInMint,
            topLeft = Offset(monLeft, monTop + monH - bezelH),
            size = Size(monW, bezelH * 0.45f)
        )

        // Monitor outline stroke
        drawRoundRect(
            color = EchoSignInSlateStroke,
            topLeft = Offset(monLeft, monTop),
            size = Size(monW, monH),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = EchoSignInSlateStroke,
            start = Offset(monLeft, monTop + monH - bezelH),
            end = Offset(monLeft + monW, monTop + monH - bezelH),
            strokeWidth = 1.6.dp.toPx()
        )

        // Mint bezel indicator dashes
        drawLine(
            color = Color.White,
            start = Offset(w * 0.47f, monTop + monH - bezelH * 0.48f),
            end = Offset(w * 0.52f, monTop + monH - bezelH * 0.48f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.54f, monTop + monH - bezelH * 0.48f),
            end = Offset(w * 0.555f, monTop + monH - bezelH * 0.48f),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Screen subtle sidebar skeleton bars
        val barColor = EchoSignInTrack
        drawRoundRect(
            color = barColor,
            topLeft = Offset(monLeft + monW * 0.08f, monTop + monH * 0.22f),
            size = Size(monW * 0.14f, 5.dp.toPx()),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = barColor,
            topLeft = Offset(monLeft + monW * 0.08f, monTop + monH * 0.36f),
            size = Size(monW * 0.22f, 5.dp.toPx()),
            cornerRadius = CornerRadius(4f, 4f)
        )
        drawRoundRect(
            color = barColor,
            topLeft = Offset(monLeft + monW * 0.08f, monTop + monH * 0.50f),
            size = Size(monW * 0.18f, 5.dp.toPx()),
            cornerRadius = CornerRadius(4f, 4f)
        )

        // Pink user avatar inside monitor
        val avatarCx = w * 0.51f
        val headCy = monTop + monH * 0.31f
        val headR = monH * 0.14f
        val shoulderPath = Path().apply {
            moveTo(avatarCx - headR * 1.65f, monTop + monH - bezelH)
            cubicTo(
                avatarCx - headR * 1.45f,
                headCy + headR * 1.05f,
                avatarCx + headR * 1.45f,
                headCy + headR * 1.05f,
                avatarCx + headR * 1.65f,
                monTop + monH - bezelH
            )
            close()
        }
        drawPath(path = shoulderPath, color = EchoSignInAvatarPink)
        drawPath(
            path = shoulderPath,
            color = EchoSignInSlateStroke,
            style = Stroke(width = 1.6.dp.toPx(), join = StrokeJoin.Round)
        )
        drawCircle(
            color = EchoSignInAvatarPink,
            radius = headR,
            center = Offset(avatarCx, headCy)
        )
        drawCircle(
            color = EchoSignInSlateStroke,
            radius = headR,
            center = Offset(avatarCx, headCy),
            style = Stroke(width = 1.6.dp.toPx())
        )

        // Small yellow lock badge on avatar shoulder
        val lockCenter = Offset(avatarCx + headR * 1.35f, headCy + headR * 1.65f)
        val badgeR = headR * 0.92f
        drawCircle(
            color = EchoSignInIllustrationCream,
            radius = badgeR,
            center = lockCenter
        )
        drawCircle(
            color = EchoSignInSlateStroke,
            radius = badgeR,
            center = lockCenter,
            style = Stroke(width = 1.6.dp.toPx())
        )
        // Tiny padlock icon inside badge
        val padW = badgeR * 0.85f
        val padH = badgeR * 0.68f
        drawRoundRect(
            color = EchoSignInYellow,
            topLeft = Offset(lockCenter.x - padW / 2f, lockCenter.y - padH * 0.15f),
            size = Size(padW, padH),
            cornerRadius = CornerRadius(3f, 3f)
        )
        drawRoundRect(
            color = EchoSignInSlateStroke,
            topLeft = Offset(lockCenter.x - padW / 2f, lockCenter.y - padH * 0.15f),
            size = Size(padW, padH),
            cornerRadius = CornerRadius(3f, 3f),
            style = Stroke(width = 1.2.dp.toPx())
        )
        drawArc(
            color = EchoSignInSlateStroke,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(lockCenter.x - padW * 0.30f, lockCenter.y - padH * 0.62f),
            size = Size(padW * 0.60f, padH * 0.70f),
            style = Stroke(width = 1.2.dp.toPx())
        )

        // Top-right Security Shield with Checkmark
        val shX = w * 0.77f
        val shTop = h * 0.18f
        val shW = w * 0.19f
        val shH = h * 0.29f
        val shieldPath = Path().apply {
            moveTo(shX, shTop)
            lineTo(shX + shW * 0.5f, shTop + shH * 0.16f)
            cubicTo(
                shX + shW * 0.5f, shTop + shH * 0.62f,
                shX + shW * 0.25f, shTop + shH * 0.86f,
                shX, shTop + shH
            )
            cubicTo(
                shX - shW * 0.25f, shTop + shH * 0.86f,
                shX - shW * 0.5f, shTop + shH * 0.62f,
                shX - shW * 0.5f, shTop + shH * 0.16f
            )
            close()
        }
        drawPath(path = shieldPath, color = EchoSignInShieldLavender)
        drawPath(
            path = shieldPath,
            color = EchoSignInSlateStroke,
            style = Stroke(width = 1.8.dp.toPx(), join = StrokeJoin.Round)
        )

        val checkCircleCenter = Offset(shX, shTop + shH * 0.48f)
        val checkCircleR = shW * 0.25f
        drawCircle(
            color = Color.White,
            radius = checkCircleR,
            center = checkCircleCenter
        )
        drawCircle(
            color = EchoSignInSlateStroke,
            radius = checkCircleR,
            center = checkCircleCenter,
            style = Stroke(width = 1.4.dp.toPx())
        )
        val checkPath = Path().apply {
            moveTo(checkCircleCenter.x - checkCircleR * 0.42f, checkCircleCenter.y)
            lineTo(checkCircleCenter.x - checkCircleR * 0.10f, checkCircleCenter.y + checkCircleR * 0.34f)
            lineTo(checkCircleCenter.x + checkCircleR * 0.45f, checkCircleCenter.y - checkCircleR * 0.32f)
        }
        drawPath(
            path = checkPath,
            color = EchoSignInSlateStroke,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
