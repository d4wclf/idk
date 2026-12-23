package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OndemandVideo
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.model.AppRole
import com.example.model.MainTab
import com.example.service.GeminiAiService
import com.example.service.MentorPinManager
import com.example.service.StudyProgressRepository
import com.example.service.configureAppCheck
import com.example.service.signOutGoogle
import com.example.ui.components.EditorialCard
import com.example.ui.components.MentorPinDialog
import com.example.ui.screens.AiTutorScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ExamRoomScreen
import com.example.ui.screens.ProvincialAnalyticsScreen
import com.example.ui.screens.RoadmapScreen
import com.example.ui.screens.VideoLibraryScreen
import com.example.ui.theme.BackgroundLight
import com.example.ui.theme.BorderHairline
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpGold
import com.example.ui.theme.ExpGoldBg
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SkyContainer
import com.example.ui.theme.SkyTertiary
import com.example.ui.theme.StatusGapRed
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.Toan6MasterTheme
import com.example.viewmodel.ExamPhase
import com.example.viewmodel.Toan6ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // CRITICAL: Configure Firebase App Check BEFORE any Firebase, ViewModel, or Compose calls
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        setContent {
            Toan6MasterTheme {
                Toan6AppRoot()
            }
        }
    }
}

@Composable
private fun Toan6AppRoot() {
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        key(user.uid) {
            AuthenticatedAppShell(user = user)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedAppShell(user: FirebaseUser) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: Toan6ViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                Toan6ViewModel(
                    userId = user.uid,
                    displayName = user.displayName ?: "Học sinh lớp 6",
                    userEmail = user.email.orEmpty(),
                    repository = StudyProgressRepository(appContext),
                    aiService = GeminiAiService(),
                    pinManager = MentorPinManager(appContext)
                )
            }
        }
    )

    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val profile by viewModel.profile.collectAsStateWithLifecycle()
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val isMentorAuthorized by viewModel.isMentorAuthorized.collectAsStateWithLifecycle()
    val pinModalState by viewModel.pinModalState.collectAsStateWithLifecycle()
    val examSession by viewModel.examSession.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val syncError by viewModel.syncError.collectAsStateWithLifecycle()

    val role = if (isMentorAuthorized) activeRole else AppRole.STUDENT
    val inStrictExamMode = selectedTab == MainTab.EXAM_ROOM &&
        (examSession.phase == ExamPhase.IN_PROGRESS || examSession.phase == ExamPhase.GRADING)

    val snackbarHostState = remember { SnackbarHostState() }
    var showSignOutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        if (!toastMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMessage!!)
            viewModel.clearToast()
        }
    }

    LaunchedEffect(syncError) {
        if (!syncError.isNullOrBlank()) {
            snackbarHostState.showSnackbar(syncError!!)
            viewModel.clearSyncError()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        val useNavRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useNavRail && !inStrictExamMode) {
                NavigationRail(
                    containerColor = SurfaceWhite,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Spacer(Modifier.height(12.dp))
                    MainTab.entries.forEach { tab ->
                        NavigationRailItem(
                            selected = selectedTab == tab,
                            onClick = { viewModel.selectTab(tab) },
                            icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = EmeraldPrimary,
                                selectedTextColor = EmeraldPrimary,
                                indicatorColor = EmeraldContainer,
                                unselectedIconColor = InkSecondary,
                                unselectedTextColor = InkSecondary
                            ),
                            modifier = Modifier.testTag("nav_rail_${tab.route}")
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = BackgroundLight,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    if (!inStrictExamMode) {
                        TopAppBar(
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = SurfaceWhite,
                                titleContentColor = InkPrimary
                            ),
                            title = {
                                Column {
                                    Text(
                                        text = "Toán 6 Master",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = InkPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = ExpGoldBg,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Bolt,
                                                    contentDescription = null,
                                                    tint = ExpGold,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "${profile.totalExp} EXP",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontFamily = JetBrainsMonoFontFamily,
                                                    color = ExpGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Text(
                                            text = "SGK Kết nối tri thức",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = InkSecondary
                                        )
                                    }
                                }
                            },
                            actions = {
                                // One-Way PIN-Gated Role Toggle (Student -> PIN Modal; Mentor -> Instant Lock)
                                val isMentor = isMentorAuthorized
                                Surface(
                                    onClick = { viewModel.onRoleButtonClicked() },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .padding(vertical = 6.dp)
                                        .testTag("role_toggle_button"),
                                    shape = RoundedCornerShape(50),
                                    color = if (isMentor) SkyContainer else EmeraldContainer,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isMentor) SkyTertiary.copy(alpha = 0.45f) else EmeraldPrimary.copy(alpha = 0.45f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isMentor) Icons.Rounded.SupervisorAccount else Icons.Rounded.Lock,
                                            contentDescription = if (isMentor) {
                                                "Đang ở chế độ Người kèm — Bấm để khóa nhanh về Học sinh"
                                            } else {
                                                "Đang ở chế độ Học sinh — Bấm để nhập PIN mở khóa Người kèm"
                                            },
                                            tint = if (isMentor) SkyTertiary else EmeraldPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = role.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isMentor) SkyTertiary else EmeraldPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                // HARD GUARD: Mentor PIN settings button only mounts when Mentor PIN is verified
                                if (isMentorAuthorized) {
                                    IconButton(
                                        onClick = { viewModel.openChangePinModal() },
                                        modifier = Modifier.testTag("change_pin_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Key,
                                            contentDescription = "Đổi mã PIN Người kèm",
                                            tint = SkyTertiary
                                        )
                                    }
                                }

                                IconButton(
                                    onClick = { showSignOutDialog = true },
                                    modifier = Modifier.testTag("sign_out_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                                        contentDescription = "Đăng xuất tài khoản Google",
                                        tint = InkSecondary
                                    )
                                }
                            }
                        )
                    }
                },
                bottomBar = {
                    if (!useNavRail && !inStrictExamMode) {
                        NavigationBar(
                            containerColor = SurfaceWhite,
                            tonalElevation = 0.dp
                        ) {
                            MainTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = { Icon(tabIcon(tab), contentDescription = tab.label) },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = EmeraldPrimary,
                                        selectedTextColor = EmeraldPrimary,
                                        indicatorColor = EmeraldContainer,
                                        unselectedIconColor = InkSecondary,
                                        unselectedTextColor = InkSecondary
                                    ),
                                    modifier = Modifier.testTag("nav_bar_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 900.dp)
                            .fillMaxSize()
                    ) {
                        when (selectedTab) {
                            MainTab.ROADMAP -> RoadmapScreen(viewModel = viewModel, role = role)
                            MainTab.VIDEOS -> VideoLibraryScreen(viewModel = viewModel)
                            MainTab.ANALYTICS -> {
                                // HARD GUARD: Do NOT mount ProvincialAnalyticsScreen in Student mode
                                if (isMentorAuthorized) {
                                    ProvincialAnalyticsScreen(viewModel = viewModel)
                                } else {
                                    MentorLockedTabGate(
                                        title = "Phân tích Đề thi Các tỉnh (Dành cho Người kèm)",
                                        description = "Phân hệ mổ xẻ ma trận đề thi các tỉnh, bẫy mất điểm và công cụ AI phân tích đề cũ được khóa bằng mã PIN 4 chữ số.",
                                        onUnlockClick = { viewModel.requestMentorUnlockModal() }
                                    )
                                }
                            }
                            MainTab.EXAM_ROOM -> ExamRoomScreen(
                                viewModel = viewModel,
                                role = role,
                                isMentorAuthorized = isMentorAuthorized
                            )
                            MainTab.AI_TUTOR -> AiTutorScreen(
                                viewModel = viewModel,
                                role = role,
                                isMentorAuthorized = isMentorAuthorized
                            )
                        }
                    }
                }
            }
        }
    }

    MentorPinDialog(
        state = pinModalState,
        userEmail = viewModel.userEmail,
        onDismiss = { viewModel.closePinModal() },
        onSubmitUnlockPin = { pin -> viewModel.submitPinForUnlock(pin) },
        onSubmitNewPin = { newPin, fromChange -> viewModel.submitNewPin(newPin, fromChange) },
        onVerifyOldPin = { oldPin -> viewModel.verifyCurrentPinForChange(oldPin) },
        onOpenForgotPin = { viewModel.openForgotPinModal() },
        onVerifyEmailReset = { email -> viewModel.verifyEmailForPinReset(email) },
        onGoogleReauthSuccess = { viewModel.onOwnerVerifiedForPinReset() },
        onClearError = { viewModel.clearPinError() }
    )

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            containerColor = SurfaceWhite,
            title = {
                Text(
                    text = "Đăng xuất tài khoản Google?",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Tiến độ 9 chương, điểm EXP và lịch sử làm đề của bạn đã được lưu an toàn trên đám mây Google (${user.email ?: user.displayName ?: "tài khoản hiện tại"}).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutDialog = false
                        signOutGoogle(credentialManager = credentialManager, scope = scope)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StatusGapRed,
                        contentColor = Color.White
                    )
                ) {
                    Text("Đăng xuất")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutDialog = false }) {
                    Text("Ở lại", color = EmeraldPrimary)
                }
            }
        )
    }
}

@Composable
private fun MentorLockedTabGate(
    title: String,
    description: String,
    onUnlockClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        EditorialCard(
            modifier = Modifier.widthIn(max = 460.dp),
            borderColor = EmeraldPrimary.copy(alpha = 0.35f)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(EmeraldContainer, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Nội dung khóa bằng mã PIN Người kèm",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(14.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onUnlockClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("unlock_mentor_from_locked_tab"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Nhập mã PIN mở khóa Người kèm", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

private fun tabIcon(tab: MainTab): ImageVector = when (tab) {
    MainTab.ROADMAP -> Icons.Rounded.MenuBook
    MainTab.VIDEOS -> Icons.Rounded.OndemandVideo
    MainTab.ANALYTICS -> Icons.Rounded.Analytics
    MainTab.EXAM_ROOM -> Icons.Rounded.Assignment
    MainTab.AI_TUTOR -> Icons.Rounded.Psychology
}
