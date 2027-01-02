package com.gokul.personalvault.ui.screens

import android.app.Activity
import android.content.ContextWrapper
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import com.gokul.personalvault.data.firebase.RecoveryBackupRepositoryV2
import com.gokul.personalvault.data.local.VaultKeyLocalStoreV2
import com.gokul.personalvault.data.local.VaultKeySessionV2
import com.google.firebase.auth.FirebaseAuth
import com.gokul.personalvault.ui.components.VaultDashboardHeader
import com.gokul.personalvault.ui.components.VaultCompactHeader
import com.gokul.personalvault.ui.components.VaultSnackbarController
import com.gokul.personalvault.ui.components.VaultSnackbarHost
import com.gokul.personalvault.ui.components.VaultSnackbarType
import com.gokul.personalvault.ui.components.triggerVaultErrorVibration

enum class VaultV2Destination { HOME, PASSWORDS, DOCUMENTS, PERSONAL_INFO, HOUSEHOLD, SETTINGS, FINANCE_MANAGER }

@Composable
fun VaultDashboardNavigationV2(
    email: String,
    vaultId: String,
    memberUid: String,
    isVaultUnlocked: Boolean,
    onRequestVaultUnlock: (VaultV2Destination, () -> Unit) -> Unit,
    onSignOut: () -> Unit
) {
    var selected by rememberSaveable { mutableStateOf(VaultV2Destination.HOME) }
    var selectedFinanceModule by rememberSaveable { mutableStateOf<FinanceManagerModule?>(null) }
    val protected = selected == VaultV2Destination.PASSWORDS ||
            selected == VaultV2Destination.DOCUMENTS ||
            selected == VaultV2Destination.PERSONAL_INFO
    var vaultUnlocked by remember { mutableStateOf(isVaultUnlocked) }
    LaunchedEffect(isVaultUnlocked) { vaultUnlocked = isVaultUnlocked }
    LaunchedEffect(selected, vaultUnlocked) {
        if ((selected == VaultV2Destination.PASSWORDS ||
                selected == VaultV2Destination.DOCUMENTS ||
                selected == VaultV2Destination.PERSONAL_INFO) && !vaultUnlocked) {
            onRequestVaultUnlock(selected) { selected = VaultV2Destination.HOME }
        }
    }
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val activeNotice = VaultSnackbarController.notice

    LaunchedEffect(activeNotice?.id) {
        val notice = activeNotice ?: return@LaunchedEffect
        if (notice.type == VaultSnackbarType.ERROR) {
            triggerVaultErrorVibration(context)
        }
        snackbarHostState.showSnackbar(notice.message)
        VaultSnackbarController.clear(notice.id)
    }

    val documentsSurface = Color(0xFF17121D)
    val dashboardBackground = if (selected == VaultV2Destination.DOCUMENTS) {
        documentsSurface
    } else {
        MaterialTheme.colorScheme.background
    }
    val rootView = LocalView.current

    // Keep the Android gesture-navigation area in sync with the selected screen.
    // The root background below also covers this area on Android 15+, where
    // navigationBarColor is no longer used for edge-to-edge windows.
    SideEffect {
        val activity = generateSequence(rootView.context) { context ->
            (context as? ContextWrapper)?.baseContext
        }.filterIsInstance<Activity>().firstOrNull()
        activity?.window?.let { window ->
            window.navigationBarColor = if (selected == VaultV2Destination.DOCUMENTS) {
                AndroidColor.rgb(23, 18, 29)
            } else {
                AndroidColor.TRANSPARENT
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
            }
        }
    }

    Box(Modifier.fillMaxSize().background(dashboardBackground)) {
    Scaffold(
        snackbarHost = {
            VaultSnackbarHost(
                hostState = snackbarHostState,
                type = activeNotice?.type ?: VaultSnackbarType.INFO
            )
        },
        containerColor = dashboardBackground,
        bottomBar = {
            NavigationBar(
                modifier = Modifier.height(80.dp),
                // Keep the Documents screen and its bottom navigation on one continuous surface.
                containerColor = dashboardBackground,
                contentColor = MaterialTheme.colorScheme.onBackground,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected == VaultV2Destination.HOME,
                    { selected = VaultV2Destination.HOME; selectedFinanceModule = null },
                    icon = { Icon(Icons.Outlined.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected == VaultV2Destination.PASSWORDS,
                    { selected = VaultV2Destination.PASSWORDS },
                    icon = { Icon(Icons.Outlined.Key, contentDescription = "Passwords") },
                    label = { Text("Passwords") }
                )
                NavigationBarItem(
                    selected == VaultV2Destination.DOCUMENTS,
                    { selected = VaultV2Destination.DOCUMENTS },
                    icon = { Icon(Icons.Outlined.Description, contentDescription = "Documents") },
                    label = { Text("Documents") }
                )
                NavigationBarItem(
                    selected == VaultV2Destination.FINANCE_MANAGER,
                    {
                        selected = VaultV2Destination.FINANCE_MANAGER
                        selectedFinanceModule = null
                    },
                    icon = { Icon(Icons.Outlined.AccountBalance, contentDescription = "Finance Manager") },
                    label = { Text("Finance") }
                )
                NavigationBarItem(
                    selected == VaultV2Destination.SETTINGS,
                    { selected = VaultV2Destination.SETTINGS },
                    icon = { Icon(Icons.Outlined.Settings, contentDescription = "Settings") },
                    label = { Text("Settings") }
                )
            }
        }
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .background(dashboardBackground)
        ) {
            when {
                selected == VaultV2Destination.HOME -> DashboardOverviewV2(
                    email = email,
                    onOpen = { selected = it },
                    onSignOut = onSignOut
                )
                selected == VaultV2Destination.FINANCE_MANAGER -> {
                    val financeModule = selectedFinanceModule
                    if (financeModule == null) {
                        FinanceManagerDashboardV1Screen(
                            onBack = {
                                selectedFinanceModule = null
                                selected = VaultV2Destination.HOME
                            },
                            onOpenModule = { selectedFinanceModule = it }
                        )
                    } else if (financeModule == FinanceManagerModule.BANK_ACCOUNTS) {
                        BankAccountsCashManagementScreen(
                            onBack = { selectedFinanceModule = null },
                            vaultId = vaultId,
                            memberUid = memberUid
                        )
                    } else if (financeModule == FinanceManagerModule.CREDIT_CARDS) {
                        CreditCardManagementScreen(
                            onBack = { selectedFinanceModule = null },
                            vaultId = vaultId,
                            memberUid = memberUid
                        )
                    } else if (financeModule == FinanceManagerModule.INCOME_EXPENSE) {
                        IncomeExpenseV1Screen(
                            onBack = { selectedFinanceModule = null }
                        )
                    } else {
                        Column(Modifier.fillMaxSize()) {
                            VaultCompactHeader(
                                title = financeModule.title,
                                subtitle = "Finance Manager",
                                onBack = { selectedFinanceModule = null }
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(MaterialTheme.colorScheme.background)
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = financeModule.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(52.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                Text(
                                    text = financeModule.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "This module will be implemented in its approved development phase.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                selected == VaultV2Destination.HOUSEHOLD -> Column(Modifier.fillMaxSize()) {
                    VaultCompactHeader(
                        title = "Household",
                        onBack = { selected = VaultV2Destination.HOME }
                    )
                    Box(Modifier.weight(1f)) {
                        HouseholdInvitationV2Screen(
                            onBack = { selected = VaultV2Destination.HOME },
                            vaultId = vaultId,
                            memberUid = memberUid
                        )
                    }
                }
                selected == VaultV2Destination.SETTINGS -> Column(Modifier.fillMaxSize()) {
                    VaultCompactHeader(
                        title = "Settings",
                        onBack = { selected = VaultV2Destination.HOME }
                    )
                    Box(Modifier.weight(1f)) {
                        RecoveryPasswordV2Screen(
                            hasUnlockedVault = vaultUnlocked,
                    onCreateBackup = { recoveryPassword, complete ->
                        val key = VaultKeySessionV2.copyKey(vaultId, memberUid)
                        if (key == null) {
                            recoveryPassword.fill('\u0000')
                            complete(Result.failure(IllegalStateException("Unlock your vault before creating a recovery backup.")))
                        } else {
                            RecoveryBackupRepositoryV2.createAndActivateBackup(
                                vaultId = vaultId,
                                vaultKey = key,
                                recoveryPassword = recoveryPassword
                            ) { result ->
                                key.fill(0)
                                complete(result.map { it.backupId })
                            }
                        }
                    },
                    onRestoreBackup = { recoveryPassword, newMasterPassword, complete ->
                        RecoveryBackupRepositoryV2.restoreActiveBackup(
                            vaultId = vaultId,
                            recoveryPassword = recoveryPassword
                        ) { result ->
                            result.fold(
                                onSuccess = { recoveredKey ->
                                    val imported = VaultKeyLocalStoreV2.importExistingKey(
                                        context = context,
                                        uid = memberUid,
                                        vaultId = vaultId,
                                        existingVaultKey = recoveredKey,
                                        newMasterPassword = newMasterPassword
                                    )
                                    imported.fold(
                                        onSuccess = {
                                            VaultKeySessionV2.install(vaultId, memberUid, recoveredKey)
                                            recoveredKey.fill(0)
                                            vaultUnlocked = true
                                            complete(Result.success(Unit))
                                        },
                                        onFailure = { error ->
                                            recoveredKey.fill(0)
                                            complete(Result.failure(error))
                                        }
                                    )
                                },
                                onFailure = { error ->
                                    newMasterPassword.fill('\u0000')
                                    complete(Result.failure(error))
                                }
                            )
                        }
                    },
                            onBack = { selected = VaultV2Destination.HOME }
                        )
                    }
                }
                protected && !vaultUnlocked -> Box(Modifier.fillMaxSize())
                selected == VaultV2Destination.PASSWORDS -> PasswordManagerV2Screen(
                    vaultId = vaultId,
                    memberUid = memberUid
                )
                selected == VaultV2Destination.DOCUMENTS -> DocumentsManagerV2ScreenNew(
                    vaultId = vaultId,
                    memberUid = memberUid
                )
                else -> Column(Modifier.fillMaxSize()) {
                    VaultCompactHeader(
                        title = "Personal Information",
                        onBack = { selected = VaultV2Destination.HOME }
                    )
                    Box(Modifier.weight(1f)) {
                        V2ModulePlaceholder(
                            title = "Personal Information",
                            description = "This V2 section will be connected in a later implementation stage.",
                            icon = Icons.Outlined.Person
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun DashboardOverviewV2(
    email: String,
    onOpen: (VaultV2Destination) -> Unit,
    onSignOut: () -> Unit
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        VaultDashboardHeader(onSignOut = onSignOut)
        Column(Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Text("Welcome back!", color = MaterialTheme.colorScheme.onBackground,
                style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(email, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(22.dp))
        Card(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(Modifier.padding(20.dp)) {
                Text("YOUR PRIVATE SPACE", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Everything important, securely organised.", color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("Choose a section below to get started.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("YOUR VAULT", color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { V2DashboardTile("Finance Manager", "Household finances", Icons.Outlined.AccountBalance) { onOpen(VaultV2Destination.FINANCE_MANAGER) } }
            item { V2DashboardTile("Passwords", "Personal and shared", Icons.Outlined.Key) { onOpen(VaultV2Destination.PASSWORDS) } }
            item { V2DashboardTile("Documents", "Your secure files", Icons.Outlined.Description) { onOpen(VaultV2Destination.DOCUMENTS) } }
            item { V2DashboardTile("Personal Info", "Important details", Icons.Outlined.Person) { onOpen(VaultV2Destination.PERSONAL_INFO) } }
            item { V2DashboardTile("Household", "Invite and manage access", Icons.Outlined.People) { onOpen(VaultV2Destination.HOUSEHOLD) } }
            item { V2DashboardTile("Settings", "Security and recovery", Icons.Outlined.Settings) { onOpen(VaultV2Destination.SETTINGS) } }
        }
        }
    }
}

@Composable
private fun V2DashboardTile(title: String, subtitle: String, icon: ImageVector, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth().height(142.dp).clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(27.dp))
            Column {
                Text(title, color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun V2ModulePlaceholder(
    title: String,
    description: String,
    icon: ImageVector
) {
    Column(
        Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold, color = Color(0xFF14213D))
        Spacer(Modifier.height(8.dp))
        Text(description, color = Color(0xFF64748B), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))
    }
}
