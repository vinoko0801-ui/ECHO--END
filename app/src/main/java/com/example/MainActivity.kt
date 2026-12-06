package com.example

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.FolderCopy
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.EchoAiRepository
import com.example.core.configureAppCheck
import com.example.data.EchoRepository
import com.example.model.ActiveSession
import com.example.model.AdminWorkspaceTab
import com.example.model.AppViewMode
import com.example.model.EchoCitation
import com.example.model.PersonaRole
import com.example.model.UiState
import com.example.ui.components.EchoGlassBackdrop
import com.example.ui.components.EvidenceViewerSheet
import com.example.ui.components.GlowChoicePill
import com.example.ui.components.GlowGlassButton
import com.example.ui.components.GlowIconButton
import com.example.ui.components.GlowOutlinedGlassButton
import com.example.ui.components.PortalSidebar
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.EchoGlowViolet
import com.example.ui.theme.EchoPortalNavy
import com.example.ui.theme.EchoSignInCoral
import com.example.ui.theme.EchoSignInInk
import com.example.ui.theme.EchoSignInMint
import com.example.ui.theme.EchoSignInPurple
import com.example.ui.theme.EchoSignInSky
import com.example.ui.theme.EchoSignInYellow
import com.example.ui.theme.ProjectEchoTheme
import com.example.viewmodel.EchoViewModel
import kotlinx.coroutines.launch

const val ROUTE_WORKSPACE = "workspace"
const val ROUTE_LIBRARY = "library"
const val ROUTE_PROFILE = "profile"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            ProjectEchoTheme {
                ProjectEchoRoot()
            }
        }
    }
}

@Composable
fun ProjectEchoRoot() {
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val repository = remember(context) { EchoRepository(context.applicationContext) }
    val activeSession by repository.activeSession.collectAsStateWithLifecycle(initialValue = null)
    val rememberedWorkmail by repository.rememberedWorkmail.collectAsStateWithLifecycle(initialValue = "")

    var selectedAuthRole by rememberSaveable { mutableStateOf(PersonaRole.ADMIN) }
    var workmailInput by rememberSaveable { mutableStateOf("") }
    var passkeyInput by rememberSaveable { mutableStateOf("") }
    var rememberMeInput by rememberSaveable { mutableStateOf(true) }
    var viewMode by rememberSaveable { mutableStateOf(AppViewMode.AUTO) }

    LaunchedEffect(rememberedWorkmail) {
        if (workmailInput.isBlank() && rememberedWorkmail.isNotBlank()) {
            workmailInput = rememberedWorkmail
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLargeDisplay = maxWidth >= 600.dp && maxHeight >= 600.dp
        val isDesktopLayout = when (viewMode) {
            AppViewMode.DESKTOP_FULLSCREEN -> true
            AppViewMode.MOBILE -> false
            AppViewMode.AUTO -> maxWidth >= 600.dp || (maxWidth > maxHeight && maxWidth >= 480.dp)
        }

        LaunchedEffect(viewMode, isLargeDisplay) {
            val activity = context as? Activity
            val window = activity?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                if (viewMode == AppViewMode.DESKTOP_FULLSCREEN) {
                    controller.hide(WindowInsetsCompat.Type.systemBars())
                } else {
                    controller.show(WindowInsetsCompat.Type.systemBars())
                }
            }
            if (activity != null) {
                activity.requestedOrientation = when (viewMode) {
                    AppViewMode.DESKTOP_FULLSCREEN -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    AppViewMode.MOBILE -> if (!isLargeDisplay) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    AppViewMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }
            }
        }

        val session = activeSession
        if (session == null) {
            AuthScreen(
                selectedRole = selectedAuthRole,
                workmail = workmailInput,
                passkey = passkeyInput,
                rememberMe = rememberMeInput,
                onRoleSelected = { selectedAuthRole = it },
                onWorkmailChange = { workmailInput = it },
                onPasskeyChange = { passkeyInput = it },
                onRememberMeChange = { rememberMeInput = it },
                onAuthenticate = { role, mail, key, rememberFlag ->
                    repository.authenticateWithWorkmailAndPasskey(
                        role = role,
                        workmail = mail,
                        passkey = key,
                        rememberMe = rememberFlag
                    ).map { Unit }
                },
                viewMode = viewMode,
                onViewModeChange = { viewMode = it }
            )
        } else {
            key(session.sessionId) {
                EchoAuthenticatedShell(
                    repository = repository,
                    activeSession = session,
                    isDesktopLayout = isDesktopLayout,
                    onSignOutRequested = {
                        scope.launch {
                            repository.signOut()
                            passkeyInput = ""
                        }
                    },
                    onViewModeChange = { viewMode = it }
                )
            }
        }
    }
}

@Composable
private fun EchoAuthenticatedShell(
    repository: EchoRepository,
    activeSession: ActiveSession,
    isDesktopLayout: Boolean,
    onSignOutRequested: () -> Unit,
    onViewModeChange: (AppViewMode) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val viewModel: EchoViewModel = viewModel(
        key = activeSession.sessionId,
        factory = viewModelFactory {
            initializer {
                checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                EchoViewModel(
                    repository = repository,
                    aiRepository = EchoAiRepository(),
                    activeSession = activeSession
                )
            }
        }
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val documentsState by viewModel.documentsState.collectAsStateWithLifecycle()
    val employeesState by viewModel.employeesState.collectAsStateWithLifecycle()
    val historyState by viewModel.historyState.collectAsStateWithLifecycle()
    val radarsState by viewModel.radarsState.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val adminMessages by viewModel.adminMessages.collectAsStateWithLifecycle()
    val isChatGenerating by viewModel.isChatGenerating.collectAsStateWithLifecycle()
    val isAdminChatBusy by viewModel.isAdminChatBusy.collectAsStateWithLifecycle()
    val proactiveAlert by viewModel.proactiveAlert.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isVerifyingAccess by viewModel.isVerifyingAccess.collectAsStateWithLifecycle()
    val accessBlockedMessage by viewModel.accessBlockedMessage.collectAsStateWithLifecycle()
    val verifiedEmployeeName by viewModel.verifiedEmployeeName.collectAsStateWithLifecycle()
    val verifiedEmployeeTeam by viewModel.verifiedEmployeeTeam.collectAsStateWithLifecycle()
    val isRefreshingRadar by viewModel.isRefreshingRadar.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val activeRole = profile?.resolvedRole ?: activeSession.role
    val radars = (radarsState as? UiState.Success)?.data.orEmpty()
    val history = (historyState as? UiState.Success)?.data.orEmpty()
    val isAccessGateActive = isVerifyingAccess || !accessBlockedMessage.isNullOrBlank()

    var selectedAdminTab by rememberSaveable { mutableStateOf(AdminWorkspaceTab.AI_PROVISIONING_CHAT) }
    var activeCitation by remember { mutableStateOf<EchoCitation?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(statusBanner) {
        val msg = statusBanner
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissBanner()
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_WORKSPACE
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
        scope.launch { drawerState.close() }
    }

    val performSignOut: () -> Unit = onSignOutRequested

    val sidebarComposable: @Composable (Modifier, Boolean) -> Unit = { sidebarMod, fullDesktop ->
        PortalSidebar(
            role = activeRole,
            userName = verifiedEmployeeName ?: profile?.displayName ?: "Employee User",
            departmentBadge = verifiedEmployeeTeam ?: profile?.teamName ?: "Engineering",
            isLibraryActive = currentRoute == ROUTE_LIBRARY,
            searchHistory = history,
            onOpenLibrary = { navigateTo(ROUTE_LIBRARY) },
            onOpenWorkspace = { navigateTo(ROUTE_WORKSPACE) },
            onOpenProfile = {},
            onSelectAdminTab = { tab ->
                selectedAdminTab = tab
                navigateTo(ROUTE_WORKSPACE)
            },
            onQuickEmployeePrompt = { prompt ->
                navigateTo(ROUTE_WORKSPACE)
                viewModel.askMemory(prompt)
            },
            onSignOut = performSignOut,
            modifier = sidebarMod,
            isFullScreenDesktop = fullDesktop,
            onSwitchToMobileView = if (fullDesktop) {
                { onViewModeChange(AppViewMode.MOBILE) }
            } else null
        )
    }

    val mainNavHost: @Composable (Modifier) -> Unit = { navModifier ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_WORKSPACE,
            modifier = navModifier
        ) {
            composable(ROUTE_WORKSPACE) {
                val resolvedName = verifiedEmployeeName ?: profile?.displayName ?: activeSession.displayName
                val resolvedTeam = verifiedEmployeeTeam ?: profile?.teamName ?: activeSession.teamName
                WorkspaceScreen(
                    role = activeRole,
                    userName = resolvedName,
                    teamName = resolvedTeam,
                    selectedAdminTab = selectedAdminTab,
                    onAdminTabSelected = { selectedAdminTab = it },
                    isVerifyingAccess = isVerifyingAccess,
                    accessBlockedMessage = accessBlockedMessage,
                    documentsState = documentsState,
                    employeesState = employeesState,
                    chatMessages = chatMessages,
                    adminMessages = adminMessages,
                    isChatGenerating = isChatGenerating,
                    isAdminChatBusy = isAdminChatBusy,
                    isBusy = isBusy,
                    proactiveAlert = proactiveAlert,
                    radars = radars,
                    isRefreshingRadar = isRefreshingRadar,
                    onAskMemory = viewModel::askMemory,
                    onEmployeeAttachFileUri = { uri ->
                        viewModel.analyzeEmployeeChatFileUri(context, uri)
                    },
                    onSendAdminPrompt = viewModel::sendAdminChatPrompt,
                    onAdminUploadSheetUri = { uri ->
                        viewModel.provisionEmployeesFromFileUri(context, uri)
                    },
                    onOpenCitation = { activeCitation = it },
                    onInspectDocById = { docId ->
                        activeCitation = viewModel.findCitationForDoc(docId)
                    },
                    onDismissProactiveAlert = viewModel::dismissProactiveAlert,
                    onRefreshTeamsRadar = viewModel::refreshTeamsRadarWithAi,
                    onAddEmployee = viewModel::addEmployeeManually,
                    onChangePasskey = viewModel::changeEmployeePasskey,
                    onToggleSuspend = viewModel::toggleSuspendEmployee,
                    onDeleteEmployee = viewModel::removeEmployee,
                    onSignOut = performSignOut,
                    isFullScreenDesktop = isDesktopLayout
                )
            }

            composable(ROUTE_LIBRARY) {
                LibraryScreen(
                    role = activeRole,
                    documentsState = documentsState,
                    isBusy = isBusy,
                    onOpenDocument = { activeCitation = it },
                    onUploadWithAi = { uri -> viewModel.uploadLibraryFileWithAi(context, uri) },
                    onExtractFileText = { uri -> viewModel.extractFileTextForManualUpload(context, uri) },
                    onManualUpload = { title, cat, team, fileName, content ->
                        viewModel.uploadLibraryFileManually(title, cat, team, fileName, content)
                    },
                    onDeleteDocument = viewModel::deleteMemoryDocument,
                    isFullScreenDesktop = isDesktopLayout
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        EchoGlassBackdrop(modifier = Modifier.fillMaxSize())

        if (isDesktopLayout) {
            Scaffold(
                containerColor = Color.Transparent,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0)
            ) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .displayCutoutPadding()
                        .imePadding()
                        .padding(innerPadding)
                ) {
                    val sidebarWidth = if (maxWidth < 860.dp) 216.dp else 252.dp
                    Column(modifier = Modifier.fillMaxSize()) {
                        WebAppTopNavbar(
                            activeRole = activeRole,
                            currentRoute = currentRoute,
                            teamLabel = verifiedEmployeeTeam ?: profile?.teamName ?: "Engineering",
                            isAccessGateActive = isAccessGateActive,
                            onNavigate = ::navigateTo,
                            onSwitchToMobileView = { onViewModeChange(AppViewMode.MOBILE) }
                        )
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            if (!isAccessGateActive) {
                                sidebarComposable(Modifier.width(sidebarWidth), true)
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            ) {
                                mainNavHost(Modifier.fillMaxSize())
                            }
                        }
                    }
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = !isAccessGateActive,
                scrimColor = EchoPortalNavy.copy(alpha = 0.48f),
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = Color.Transparent,
                        drawerTonalElevation = 0.dp,
                        modifier = Modifier.width(284.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(12.dp)
                        ) {
                            sidebarComposable(Modifier.fillMaxSize(), false)
                        }
                    }
                }
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 520.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                        // Frosted Dark-Navy Glass Mobile Portal Header
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = EchoPortalNavy.copy(alpha = 0.97f),
                            shadowElevation = 6.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (!isAccessGateActive) {
                                        GlowIconButton(
                                            onClick = { scope.launch { drawerState.open() } },
                                            containerColor = Color.White.copy(alpha = 0.14f),
                                            modifier = Modifier
                                                .size(44.dp)
                                                .testTag("mobile_drawer_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Menu,
                                                contentDescription = "Open Menu",
                                                tint = Color.White
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.padding(start = 10.dp)) {
                                        Text(
                                            text = when (currentRoute) {
                                                ROUTE_LIBRARY -> "Memory Library"
                                                ROUTE_PROFILE -> "Profile & Settings"
                                                else -> if (activeRole == PersonaRole.ADMIN) "Admin Portal" else "Employee Portal"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (activeRole == PersonaRole.ADMIN) "Admin User" else (verifiedEmployeeTeam ?: profile?.teamName ?: "Employee"),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.72f),
                                            maxLines = 1
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    GlowIconButton(
                                        onClick = { onViewModeChange(AppViewMode.DESKTOP_FULLSCREEN) },
                                        containerColor = Color.White.copy(alpha = 0.14f),
                                        modifier = Modifier
                                            .size(44.dp)
                                            .testTag("switch_to_desktop_fullscreen_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DesktopWindows,
                                            contentDescription = "Desktop Full Screen",
                                            tint = Color.White
                                        )
                                    }
                                    if (!isAccessGateActive) {
                                        GlowGlassButton(
                                            onClick = {
                                                if (currentRoute == ROUTE_LIBRARY) {
                                                    navigateTo(ROUTE_WORKSPACE)
                                                } else {
                                                    navigateTo(ROUTE_LIBRARY)
                                                }
                                            },
                                            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                                                horizontal = 14.dp,
                                                vertical = 8.dp
                                            )
                                        ) {
                                            Text(
                                                text = if (currentRoute == ROUTE_LIBRARY) "Chat Box" else "Library",
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            mainNavHost(Modifier.fillMaxSize())
                        }
                    }
                    }
                }
            }
        }

        activeCitation?.let { citation ->
            EvidenceViewerSheet(
                citation = citation,
                onDismiss = { activeCitation = null }
            )
        }
    }
}

@Composable
private fun WebAppTopNavbar(
    activeRole: PersonaRole,
    currentRoute: String,
    teamLabel: String,
    isAccessGateActive: Boolean,
    onNavigate: (String) -> Unit,
    onSwitchToMobileView: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        EchoPortalNavy.copy(alpha = 0.98f),
                        Color(0xFF1F2A56).copy(alpha = 0.96f),
                        EchoPortalNavy.copy(alpha = 0.98f)
                    )
                )
            )
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.16f))
            .padding(horizontal = 16.dp)
    ) {
        val showSubtitleBadge = maxWidth >= 760.dp
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left: Brand Logo + Portal Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(EchoSignInCoral))
                    Box(modifier = Modifier.offset(x = (-4).dp).size(14.dp).clip(CircleShape).background(EchoSignInMint))
                    Box(modifier = Modifier.offset(x = (-8).dp).size(14.dp).clip(CircleShape).background(EchoSignInSky))
                    Box(modifier = Modifier.offset(x = (-12).dp).size(14.dp).clip(CircleShape).background(EchoSignInYellow))
                }
                Text(
                    text = "Project Echo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1
                )
                if (showSubtitleBadge) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (activeRole == PersonaRole.ADMIN) "Admin Web Portal" else "$teamLabel · Web",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            maxLines = 1
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Center-Right: Web Top Navigation Links + Mobile View Switcher
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isAccessGateActive) {
                    GlowChoicePill(
                        label = "Workspace",
                        selected = currentRoute == ROUTE_WORKSPACE,
                        onClick = { onNavigate(ROUTE_WORKSPACE) },
                        glowColor = EchoGlowViolet,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.ChatBubbleOutline,
                                contentDescription = null,
                                tint = if (currentRoute == ROUTE_WORKSPACE) Color.White else EchoSignInPurple,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    )
                    GlowChoicePill(
                        label = "Library",
                        selected = currentRoute == ROUTE_LIBRARY,
                        onClick = { onNavigate(ROUTE_LIBRARY) },
                        glowColor = EchoGlowViolet,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.FolderCopy,
                                contentDescription = null,
                                tint = if (currentRoute == ROUTE_LIBRARY) Color.White else EchoSignInPurple,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    )
                }

                GlowOutlinedGlassButton(
                    onClick = onSwitchToMobileView,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("top_web_mobile_view_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = "Mobile View",
                        tint = EchoSignInPurple,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Mobile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = EchoSignInInk
                    )
                }
            }
        }
    }
}
