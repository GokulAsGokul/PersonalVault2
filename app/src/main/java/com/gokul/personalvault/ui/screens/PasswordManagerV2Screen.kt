
package com.gokul.personalvault.ui.screens

import com.gokul.personalvault.ui.components.VaultCompactHeader
import com.gokul.personalvault.ui.components.VaultDialogCloseButton

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.material3.ripple
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import android.os.Build
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Handler
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gokul.personalvault.data.firebase.PasswordRepositoryFirestoreV2
import com.gokul.personalvault.ui.components.VaultSnackbarHost
import com.gokul.personalvault.ui.components.classifyVaultSnackbar
import com.gokul.personalvault.ui.components.VaultSnackbarController
import com.gokul.personalvault.data.model.PasswordRecordV2
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val PvNavy = Color(0xFF27358F)
private val PvBlue = Color(0xFF4267D5)
private val PvTeal = Color(0xFF0F9D9A)
private val PvBackground = Color(0xFFF5F6FC)
private val PvText = Color(0xFF182033)
private val PvMuted = Color(0xFF687187)

private fun maxLengthInputTransformation(maxLength: Int) = InputTransformation {
    if (length > maxLength) {
        replace(maxLength, length, "")
    }
}

private val WebsiteInputLimit = maxLengthInputTransformation(30)
private val UsernameInputLimit = maxLengthInputTransformation(35)
private val NotesInputLimit = maxLengthInputTransformation(50)
private val PasswordInputLimit = InputTransformation {
    val filtered = asCharSequence().filterNot { it.isWhitespace() }.take(25).toString()
    if (filtered != asCharSequence().toString()) {
        replace(0, length, filtered)
    }
}

private fun fixedPasswordMask(): OutputTransformation = OutputTransformation {
    if (length > 0) replace(0, length, "**********")
}

@Composable
fun PasswordManagerV2Screen(
    vaultId: String,
    memberUid: String
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    fun copyCredential(label: String, value: String) {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        manager.setPrimaryClip(ClipData.newPlainText(label, value))
    }

    var records by remember {
        mutableStateOf<List<PasswordRecordV2>>(emptyList())
    }
    var favoritePasswordIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    var selectedScope by rememberSaveable {
        mutableStateOf(PasswordRecordV2.SCOPE_PERSONAL)
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
    }
    var dashboardFilter by rememberSaveable { mutableStateOf("All") }
    var showAllPasswords by rememberSaveable { mutableStateOf(false) }
    var showFavouritesOnly by rememberSaveable { mutableStateOf(false) }

    var search by rememberSaveable { mutableStateOf("") }
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var sortOrder by rememberSaveable { mutableStateOf("A–Z") }

    var expandedRecordId by rememberSaveable { mutableStateOf<String?>(null) }

    var showAddDialog by remember {
        mutableStateOf(false)
    }
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }
    var recordToEdit by remember { mutableStateOf<PasswordRecordV2?>(null) }
    var recordToDelete by remember { mutableStateOf<PasswordRecordV2?>(null) }

    var loading by remember {
        mutableStateOf(true)
    }

    var saving by remember {
        mutableStateOf(false)
    }

    var message by remember {
        mutableStateOf("")
    }
    LaunchedEffect(message) {
        if (message.isNotBlank()) {
            VaultSnackbarController.show(message, classifyVaultSnackbar(message))
            message = ""
        }
    }

    suspend fun reloadPasswords() {
        loading = true

        try {
            records = withContext(Dispatchers.IO) {
                PasswordRepositoryFirestoreV2.load(vaultId = vaultId, memberUid = memberUid)
            }
            favoritePasswordIds = withContext(Dispatchers.IO) {
                PasswordRepositoryFirestoreV2.loadFavoriteIds(vaultId, memberUid)
            }
            message = ""
        } catch (error: Exception) {
            message = error.localizedMessage
                ?: "Unable to load passwords from Firestore."
        } finally {
            loading = false
        }
    }

    LaunchedEffect(vaultId, memberUid) {
        reloadPasswords()
    }

    val isDarkUi = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val dashboardPalette = passwordDashboardPalette(isDarkUi)
    val onlyMeRecords = records.filter { it.scope == PasswordRecordV2.SCOPE_PERSONAL }
    val sharedRecords = records.filter {
        it.scope == PasswordRecordV2.SCOPE_SHARED && it.ownerUid == memberUid
    }
    val spouseRecords = records.filter {
        it.scope == PasswordRecordV2.SCOPE_SHARED && it.ownerUid != memberUid
    }
    val dashboardScopedRecords = records.filter { record ->
        when (dashboardFilter) {
            "Only Me" -> record.scope == PasswordRecordV2.SCOPE_PERSONAL
            "Shared" -> record.scope == PasswordRecordV2.SCOPE_SHARED && record.ownerUid == memberUid
            "Spouse" -> record.scope == PasswordRecordV2.SCOPE_SHARED && record.ownerUid != memberUid
            else -> true
        }
    }
    val categoryDefinitions = listOf(
        "Web" to listOf("Web", "Email"),
        "Banking & Finance" to listOf("Banking", "Banking & Finance"),
        "Work" to listOf("Work"),
        "Shopping" to listOf("Shopping"),
        "Social Media" to listOf("Social", "Social Media"),
        "Utilities" to listOf("Utilities"),
        "Travel & Visa" to listOf("Travel & Visa"),
        "Others" to listOf("Other", "Others")
    ) + (PasswordRecordV2.CATEGORIES + records.map { it.category })
        .distinct()
        .filter { raw ->
            val aliases = listOf("Email", "Banking", "Social", "Other")
            raw !in aliases && raw !in listOf("Web", "Banking & Finance", "Social Media", "Others")
        }
        .map { it to listOf(it) }
    val categoryRows = categoryDefinitions.distinctBy { it.first }.map { (label, aliases) ->
        PasswordDashboardCategory(
            label = label,
            storedCategory = records.firstOrNull { it.category in aliases }?.category ?: aliases.first(),
            count = dashboardScopedRecords.count { it.category in aliases },
            icon = passwordCategoryIcon(label)
        )
    }
    val selectedCategoryAliases = categoryDefinitions.firstOrNull { it.first == selectedCategory }?.second
    val visibleRecords = dashboardScopedRecords
        .filter {
            selectedCategory == "All" ||
                if (selectedCategoryAliases != null) it.category in selectedCategoryAliases
                else it.category == selectedCategory
        }
        .filter {
            search.isBlank() ||
                it.websiteApp.contains(search, ignoreCase = true) ||
                it.username.contains(search, ignoreCase = true) ||
                it.category.contains(search, ignoreCase = true)
        }
        .filter { !showFavouritesOnly || it.id in favoritePasswordIds }
        .let { filtered ->
            when (sortOrder) {
                "Z–A" -> filtered.sortedByDescending { it.websiteApp.lowercase() }
                "Newest first" -> filtered.sortedByDescending { it.createdAt }
                "Oldest first" -> filtered.sortedBy { it.createdAt }
                else -> filtered.sortedBy { it.websiteApp.lowercase() }
            }
        }
    val recentRecords = if (showAllPasswords) {
        visibleRecords
    } else {
        visibleRecords.sortedByDescending { it.createdAt }.take(5)
    }

    Scaffold(
        containerColor = dashboardPalette.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            VaultCompactHeader(
                title = if (showAllPasswords) "All Passwords" else "Passwords",
                subtitle = if (showAllPasswords) "${visibleRecords.size} saved passwords" else "",
                onBack = if (showAllPasswords) ({
                    showAllPasswords = false
                    selectedCategory = "All"
                    searchExpanded = false
                    search = ""
                }) else null,
                titleIcon = if (showAllPasswords) null else Icons.Outlined.Key,
                actions = {
                    if (showAllPasswords) {
                        IconButton(onClick = { searchExpanded = !searchExpanded; if (!searchExpanded) search = "" }) {
                            Icon(Icons.Outlined.Search, contentDescription = "Search passwords",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (showAllPasswords) {
                        Box {
                            IconButton(onClick = { showSortMenu = true }) {
                                Icon(Icons.Outlined.Sort, contentDescription = "Sort passwords",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                listOf("A–Z", "Z–A", "Newest first", "Oldest first").forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                option,
                                                fontWeight = if (sortOrder == option) FontWeight.Bold else FontWeight.Normal,
                                                color = if (sortOrder == option) dashboardPalette.accent else dashboardPalette.text
                                            )
                                        },
                                        onClick = {
                                            sortOrder = option
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                expanded = fabExpanded,
                icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                text = { Text("Add") },
                containerColor = dashboardPalette.accent,
                contentColor = dashboardPalette.onAccent,
                shape = RoundedCornerShape(18.dp)
            )
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize()
                .padding(padding)
                .background(dashboardPalette.background)
                .padding(horizontal = if (showAllPasswords) 10.dp else 16.dp),
            contentPadding = PaddingValues(top = 14.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (searchExpanded) {
                item {
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                        singleLine = true,
                        placeholder = { Text("Search passwords…") },
                        leadingIcon = { Icon(Icons.Outlined.Search, null, tint = dashboardPalette.muted) },
                        trailingIcon = {
                            if (search.isNotEmpty()) IconButton(onClick = { search = "" }) {
                                Icon(Icons.Outlined.Close, "Clear search")
                            }
                        },
                        shape = RoundedCornerShape(15.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = dashboardPalette.surface,
                            focusedContainerColor = dashboardPalette.surface
                        )
                    )
                }
            }
            if (!showAllPasswords) item {
                PasswordDashboardSummaryPanel(
                    selectedFilter = dashboardFilter,
                    onFilterSelected = {
                        dashboardFilter = it
                        selectedCategory = "All"
                        showAllPasswords = false
                    },
                    // Summary counts always represent the full vault and do not change with the active filter.
                    totalCount = records.size,
                    onlyMeCount = onlyMeRecords.size,
                    sharedCount = sharedRecords.size,
                    spouseCount = spouseRecords.size,
                    palette = dashboardPalette
                )
                Spacer(Modifier.height(24.dp))
            }
            if (!showAllPasswords) item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Categories", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = dashboardPalette.text)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Outlined.Add, null, tint = dashboardPalette.accent)
                        Spacer(Modifier.width(4.dp))
                        Text("New Category", color = dashboardPalette.accent)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    categoryRows.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { category ->
                                PasswordDashboardCategoryCard(
                                    category = category,
                                    selected = selectedCategory == category.label,
                                    palette = dashboardPalette,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        selectedCategory = category.label
                                        dashboardFilter = "All"
                                        showAllPasswords = true
                                    }
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            if (showAllPasswords) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val allCategories = listOf(PasswordDashboardCategory(
                            label = "All",
                            storedCategory = "All",
                            count = dashboardScopedRecords.size,
                            icon = Icons.Outlined.SelectAll
                        )) + categoryRows
                        allCategories.forEach { category ->
                            val selected = selectedCategory == category.label
                            val chipShape = RoundedCornerShape(10.dp)
                            val isDarkPalette = dashboardPalette.background.luminance() < 0.5f
                            val chipOutline = if (isDarkPalette) Color(0xFF493653) else Color(0xFFB99AD2)
                            val chipAccent = if (isDarkPalette) Color(0xFF76528F) else Color(0xFF7136B8)
                            val chipSelectedText = Color.White
                            Box(
                                modifier = Modifier
                                    .clip(chipShape)
                                    .background(
                                        if (selected) chipAccent else Color.Transparent,
                                        chipShape
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = if (selected) chipAccent else chipOutline,
                                        shape = chipShape
                                    )
                                    .clickable(
                                        indication = ripple(bounded = true, color = chipAccent),
                                        interactionSource = remember { MutableInteractionSource() }
                                    ) { selectedCategory = category.label }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        category.icon,
                                        contentDescription = null,
                                        tint = if (selected) chipSelectedText else chipAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        if (category.label == "All") "All (${category.count})" else "${category.label} (${category.count})",
                                        color = if (selected) chipSelectedText else dashboardPalette.text,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (showAllPasswords) {
                item(key = "password_favourites_filter") {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.End
                    ) {
                        FilterChip(
                            selected = showFavouritesOnly,
                            onClick = { showFavouritesOnly = !showFavouritesOnly },
                            label = { Text("Favourites (" + dashboardScopedRecords.count { it.id in favoritePasswordIds } + ")") },
                            leadingIcon = {
                                Icon(Icons.Outlined.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        )
                    }
                }
            } else item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Recent Passwords", style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold, color = dashboardPalette.text)
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = {
                        showAllPasswords = true
                        selectedCategory = "All"
                    }) {
                        Text("See all", color = dashboardPalette.accent)
                    }
                }
                if (loading) {
                    Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = dashboardPalette.accent)
                    }
                } else if (visibleRecords.isEmpty()) {
                    PasswordDashboardEmptyState(
                        filter = dashboardFilter,
                        palette = dashboardPalette,
                        onAdd = { showAddDialog = true }
                    )
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        recentRecords.forEach { record ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 1.dp,
                                        color = dashboardPalette.line,
                                        shape = RoundedCornerShape(20.dp)
                                    ),
                                shape = RoundedCornerShape(20.dp),
                                color = dashboardPalette.surface
                            ) {
                                PasswordDashboardRecentRow(
                                    record = record,
                                    memberUid = memberUid,
                                    palette = dashboardPalette,
                                    expanded = expandedRecordId == record.id,
                                    onClick = { expandedRecordId = if (expandedRecordId == record.id) null else record.id },
                                    onEdit = { recordToEdit = record },
                                    onDelete = { recordToDelete = record },
                                    isFavorite = record.id in favoritePasswordIds,
                                    onToggleFavorite = {
                                        val wasFavorite = record.id in favoritePasswordIds
                                        favoritePasswordIds = if (wasFavorite) favoritePasswordIds - record.id else favoritePasswordIds + record.id
                                        scope.launch {
                                            try {
                                                PasswordRepositoryFirestoreV2.setFavorite(vaultId, memberUid, record.id, !wasFavorite)
                                            } catch (error: Exception) {
                                                favoritePasswordIds = if (wasFavorite) favoritePasswordIds + record.id else favoritePasswordIds - record.id
                                                message = error.localizedMessage ?: "Unable to update favourite."
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PasswordAddDialog(
            saving = saving,
            categoryOptions = (PasswordRecordV2.CATEGORIES + records.map { it.category }).distinct(),
            onDismiss = { showAddDialog = false },
            onSave = { website, username, password, category, notes, recordScope ->

                scope.launch {
                    saving = true
                    message = ""

                    try {
                        val createdRecord = withContext(Dispatchers.IO) {
                            PasswordRepositoryFirestoreV2.create(
                                vaultId = vaultId,
                                memberUid = memberUid,
                                scope = recordScope,
                                websiteApp = website,
                                username = username,
                                password = password,
                                category = category,
                                notes = notes
                            )
                        }

                        showAddDialog = false
                        selectedScope = recordScope
                        selectedCategory = "All"

                        reloadPasswords()
                        message = "Password saved securely to your vault."

                    } catch (error: Exception) {
                        showAddDialog = false
                        message = error.localizedMessage
                            ?: "Unable to save password."
                    } finally {
                        saving = false
                    }
                }
            }
        )
    }

    recordToEdit?.let { record ->
        PasswordAddDialog(
            saving = saving,
            initialRecord = record,
            categoryOptions = (PasswordRecordV2.CATEGORIES + records.map { it.category }).distinct(),
            onDismiss = { if (!saving) recordToEdit = null },
            onSave = { website, username, password, category, notes, _ ->
                scope.launch {
                    saving = true
                    message = ""
                    try {
                        val updatedRecord = withContext(Dispatchers.IO) {
                            PasswordRepositoryFirestoreV2.update(
                                vaultId, memberUid, record, website,
                                username, password, category, notes
                            )
                        }
                        recordToEdit = null
                        reloadPasswords()
                        message = "Password updated securely."
                    } catch (error: Exception) {
                        recordToEdit = null
                        message = error.localizedMessage ?: "Unable to update password."
                    } finally { saving = false }
                }
            }
        )
    }

    recordToDelete?.let { record ->
        val deleteDialogDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val dialogSurface = if (deleteDialogDark) Color(0xFF21182B) else Color(0xFFF8F3FF)
        val dialogText = if (deleteDialogDark) Color(0xFFD3A0FF) else Color(0xFF7136B8)
        val dialogMuted = if (deleteDialogDark) Color(0xFFBFB3CC) else Color(0xFF625B75)
        Dialog(
            onDismissRequest = { if (!saving) recordToDelete = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(dialogSurface)
                    .drawBehind {
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - 15.dp.toPx())
                            cubicTo(size.width * 0.20f, size.height - 20.dp.toPx(), size.width * 0.39f, size.height - 11.dp.toPx(), size.width * 0.57f, size.height - 13.dp.toPx())
                            cubicTo(size.width * 0.76f, size.height - 18.dp.toPx(), size.width * 0.90f, size.height - 19.dp.toPx(), size.width, size.height - 14.dp.toPx())
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - 7.dp.toPx())
                            cubicTo(size.width * 0.20f, size.height - 12.dp.toPx(), size.width * 0.39f, size.height - 5.dp.toPx(), size.width * 0.57f, size.height - 6.dp.toPx())
                            cubicTo(size.width * 0.76f, size.height - 10.dp.toPx(), size.width * 0.90f, size.height - 11.dp.toPx(), size.width, size.height - 6.dp.toPx())
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(backWave, if (deleteDialogDark) Color(0xFF633184) else Color(0xFFD9B9F0))
                        drawPath(frontWave, if (deleteDialogDark) Color(0xFF9A49C5) else Color(0xFFE9D2FA))
                    }
                    .border(1.dp, if (deleteDialogDark) Color(0xFFD3A0FF) else Color(0xFF7136B8), RoundedCornerShape(28.dp))
                    .padding(start = 20.dp, end = 20.dp, top = 22.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = if (deleteDialogDark) Color(0xFF542A73) else Color(0xFFE8D1F8)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Outlined.Delete,
                                contentDescription = null,
                                tint = if (deleteDialogDark) Color(0xFFD3A0FF) else Color(0xFF7136B8),
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Text(
                        "Delete Password?",
                        modifier = Modifier.weight(1f),
                        color = dialogText,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    "Remove this password from your vault? This action cannot be undone.",
                    color = dialogMuted,
                    style = MaterialTheme.typography.bodyLarge
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { recordToDelete = null },
                        enabled = !saving,
                        modifier = Modifier.width(100.dp).height(46.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (deleteDialogDark) Color(0xFFDDB8F2) else Color(0xFFEAD8FA),
                            contentColor = Color(0xFF30203F),
                            disabledContainerColor = Color(0xFF4B3A53),
                            disabledContentColor = Color(0xFFBDAFC4)
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Spacer(Modifier.width(14.dp))
                    Button(
                        onClick = {
                            scope.launch {
                                saving = true
                                try {
                                    withContext(Dispatchers.IO) {
                                        PasswordRepositoryFirestoreV2.delete(vaultId, memberUid, record)
                                    }
                                    recordToDelete = null
                                    reloadPasswords()
                                    message = "Password deleted."
                                } catch (error: Exception) {
                                    recordToDelete = null
                                    message = error.localizedMessage ?: "Unable to delete password."
                                } finally { saving = false }
                            }
                        },
                        enabled = !saving,
                        modifier = Modifier.width(86.dp).height(46.dp),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (deleteDialogDark) Color(0xFFB3261E) else Color(0xFFBA1A1A),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF6B3038),
                            disabledContentColor = Color(0xFFE0C7CA)
                        )
                    ) {
                        if (saving) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                        } else {
                            Text("Delete", fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}


private data class PasswordDashboardPalette(
    val background: Color,
    val surface: Color,
    val panel: Color,
    val text: Color,
    val muted: Color,
    val line: Color,
    val accent: Color,
    val onAccent: Color
)

private data class PasswordDashboardCategory(
    val label: String,
    val storedCategory: String,
    val count: Int,
    val icon: ImageVector
)

private data class PasswordDashboardTile(
    val background: Color,
    val foreground: Color
)

private fun passwordDashboardPalette(dark: Boolean) = if (dark) {
    PasswordDashboardPalette(
        background = Color(0xFF17121D),
        surface = Color(0xFF211E29),
        panel = Color(0xFF17121D),
        text = Color(0xFFF4EFFA),
        muted = Color(0xFFB0A8C2),
        line = Color(0xFF342B40),
        accent = Color(0xFFCBA6FF),
        onAccent = Color(0xFF1B0B33)
    )
} else {
    PasswordDashboardPalette(
        background = Color(0xFFF8F6FB),
        surface = Color.White,
        panel = Color(0xFFFCFAFF),
        text = Color(0xFF21182D),
        muted = Color(0xFF625B75),
        line = Color(0xFFE8E2F3),
        accent = Color(0xFF6F35D5),
        onAccent = Color.White
    )
}

private fun passwordDashboardTile(index: Int, dark: Boolean): PasswordDashboardTile {
    val colors = if (dark) listOf(
        PasswordDashboardTile(Color(0xFF302344), Color(0xFFCBA6FF)),
        PasswordDashboardTile(Color(0xFF1D3A2C), Color(0xFF83D7A1)),
        PasswordDashboardTile(Color(0xFF3D2A1F), Color(0xFFF2A36B)),
        PasswordDashboardTile(Color(0xFF402033), Color(0xFFF19BC4)),
        PasswordDashboardTile(Color(0xFF1D304B), Color(0xFF8EBEFF))
    ) else listOf(
        PasswordDashboardTile(Color(0xFFF0E5FF), Color(0xFF7136B8)),
        PasswordDashboardTile(Color(0xFFE7F7E9), Color(0xFF269B52)),
        PasswordDashboardTile(Color(0xFFFFEEE5), Color(0xFFEF7B35)),
        PasswordDashboardTile(Color(0xFFFCE8F5), Color(0xFFD63384)),
        PasswordDashboardTile(Color(0xFFE3F0FF), Color(0xFF2875D0))
    )
    return colors[index.coerceIn(0, colors.lastIndex)]
}

@Composable
private fun PasswordDashboardSummaryPanel(
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    totalCount: Int,
    onlyMeCount: Int,
    sharedCount: Int,
    spouseCount: Int,
    palette: PasswordDashboardPalette
) {
    val dark = palette.background.luminance() < 0.5f
    val filters = listOf(
        Triple("All", Icons.Outlined.SelectAll, totalCount),
        Triple("Only Me", Icons.Outlined.Person, onlyMeCount),
        Triple("Shared", Icons.Outlined.People, sharedCount),
        Triple("Spouse", Icons.Outlined.FavoriteBorder, spouseCount)
    )
    val outerShape = RoundedCornerShape(28.dp)
    Surface(
        modifier = Modifier.fillMaxWidth().border(
            width = 1.5.dp,
            color = if (dark) Color(0xFF674B82) else Color(0xFFD8C5EA),
            shape = outerShape
        ),
        shape = outerShape,
        color = if (dark) Color(0xFF17121D) else palette.panel
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEachIndexed { index, (label, icon, count) ->
                val tile = passwordDashboardTile(index, dark)
                val selected = selectedFilter == label
                val tileShape = RoundedCornerShape(23.dp)
                Surface(
                    modifier = Modifier.weight(1f).height(92.dp)
                        .clip(tileShape)
                        .clickable(
                            indication = ripple(bounded = true, color = tile.foreground),
                            interactionSource = remember { MutableInteractionSource() }
                        ) { onFilterSelected(label) },
                    shape = tileShape,
                    color = tile.background,
                    border = androidx.compose.foundation.BorderStroke(
                        if (selected) 2.dp else 1.dp,
                        if (selected) tile.foreground else tile.foreground.copy(alpha = 0.24f)
                    ),
                    shadowElevation = if (selected) 3.dp else 0.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                    ) {
                        Icon(icon, contentDescription = null, tint = tile.foreground, modifier = Modifier.size(25.dp))
                        Text(label, color = if (dark) Color(0xFFF4EFFA) else Color(0xFF211536),
                            style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Medium,
                            maxLines = 1, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Text(count.toString() + if (index == 0) " Total" else " Items",
                            color = if (dark) Color(0xFFF4EFFA).copy(alpha = 0.82f) else Color(0xFF211536).copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
    }
}
private fun passwordCategoryIcon(label: String): ImageVector = when (label) {
    "Web" -> Icons.Outlined.Public
    "Banking & Finance" -> Icons.Outlined.AccountBalance
    "Work" -> Icons.Outlined.Work
    "Shopping" -> Icons.Outlined.ShoppingCart
    "Social Media" -> Icons.Outlined.Groups
    "Utilities" -> Icons.Outlined.Apps
    "Travel & Visa" -> Icons.Outlined.Flight
    else -> Icons.Outlined.Key
}

@Composable
private fun PasswordDashboardCategoryCard(
    category: PasswordDashboardCategory,
    selected: Boolean,
    palette: PasswordDashboardPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val dark = palette.background.luminance() < 0.5f
    val index = when (category.label) {
        "Web" -> 0
        "Banking & Finance" -> 1
        "Work" -> 4
        "Shopping" -> 3
        "Social Media" -> 2
        "Utilities" -> 4
        "Travel & Visa" -> 1
        else -> 0
    }
    val tile = passwordDashboardTile(index, dark)
    Surface(
        modifier = modifier
            .heightIn(min = 64.dp)
            .border(1.dp, palette.line, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = palette.surface
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(Modifier.size(36.dp), shape = RoundedCornerShape(11.dp), color = tile.background) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(category.icon, contentDescription = null, tint = tile.foreground,
                        modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(category.label, color = palette.text, fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium, maxLines = 2)
                Text(
                    "${category.count} ${if (category.count == 1) "Password" else "Passwords"}",
                    color = palette.muted, style = MaterialTheme.typography.labelSmall, maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun PasswordDashboardRecentRow(
    record: PasswordRecordV2,
    memberUid: String,
    palette: PasswordDashboardPalette,
    expanded: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit
) {
    var showPassword by rememberSaveable(record.id) { mutableStateOf(false) }
    LaunchedEffect(showPassword) {
        if (showPassword) {
            kotlinx.coroutines.delay(15_000L)
            showPassword = false
        }
    }
    val context = LocalContext.current
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val dark = palette.background.luminance() < 0.5f
    val accessText = when {
        !record.isShared -> "Personal"
        record.ownerUid == memberUid -> "Shared"
        else -> "Spouse"
    }
    val sharedTile = passwordDashboardTile(2, dark)
    val accessColor = when (accessText) {
        "Personal" -> if (dark) Color(0xFF8FE0A7) else Color(0xFF21834A)
        "Shared" -> sharedTile.foreground
        else -> if (dark) Color(0xFFF19BC4) else Color(0xFFD63384)
    }
    val accessContainer = when (accessText) {
        "Personal" -> if (dark) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
        "Shared" -> sharedTile.background
        else -> if (dark) Color(0xFF402033) else Color(0xFFFCE8F5)
    }
    val categoryColor = if (dark) Color(0xFFD2A8FF) else Color(0xFF7136B8)
    val categoryContainer = if (dark) Color(0xFF352347) else Color(0xFFF0E5FF)
    val favoriteColor = categoryColor
    val strength = remember(record.password) { evaluatePasswordStrength(record.password) }
    val strengthColors = when (strength) {
        PasswordStrengthLevel.VERY_WEAK -> if (dark) Color(0xFF4A2028) to Color(0xFFFF8A9A) else Color(0xFFFCE8EB) to Color(0xFFC52F45)
        PasswordStrengthLevel.WEAK -> if (dark) Color(0xFF4A3020) to Color(0xFFFFB36B) else Color(0xFFFFF0E1) to Color(0xFFB96516)
        PasswordStrengthLevel.FAIR -> if (dark) Color(0xFF493D1C) to Color(0xFFFFD76A) else Color(0xFFFFF6D9) to Color(0xFF94700A)
        PasswordStrengthLevel.STRONG -> if (dark) Color(0xFF1D3A2C) to Color(0xFF83D7A1) else Color(0xFFE3F5E8) to Color(0xFF27844C)
        PasswordStrengthLevel.VERY_STRONG -> if (dark) Color(0xFF1D304B) to Color(0xFF8EBEFF) else Color(0xFFE7F0FF) to Color(0xFF3269B2)
    }
    val valueStartWidth = 32.dp

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.width(valueStartWidth).height(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        passwordCategoryIcon(record.category),
                        contentDescription = "Website or app",
                        tint = categoryColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Text(
                    record.websiteApp,
                    color = palette.text,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(iterations = Int.MAX_VALUE)
                )
                if (record.ownerUid == memberUid) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(30.dp)) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = "Delete password",
                            tint = if (dark) Color(0xFFFF8299) else Color(0xFFD63355),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = onEdit, modifier = Modifier.size(30.dp)) {
                        Icon(
                            Icons.Outlined.Edit,
                            contentDescription = "Edit password",
                            tint = categoryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        if (isFavorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = if (isFavorite) "Remove favourite" else "Add favourite",
                        tint = favoriteColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.width(valueStartWidth).height(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = "Username",
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    record.username.ifBlank { "No Username" },
                    color = palette.text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                // Reserve the same two action slots as the password row so the
                // username copy icon aligns exactly with the password copy icon.
                Row(
                    modifier = Modifier.width(60.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (record.username.isNotBlank()) {
                        IconButton(
                            onClick = {
                                clipboard.setPrimaryClip(ClipData.newPlainText("Username", record.username))
                            },
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                Icons.Outlined.ContentCopy,
                                contentDescription = "Copy username",
                                tint = categoryColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    } else {
                        Spacer(Modifier.size(30.dp))
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.width(valueStartWidth).height(24.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Icon(
                        Icons.Outlined.Lock,
                        contentDescription = "Password",
                        tint = categoryColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Text(
                    if (showPassword) record.password else "**********",
                    color = palette.text,
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = { showPassword = !showPassword },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (showPassword) "Hide password" else "Show password",
                        tint = categoryColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = {
                        clipboard.setPrimaryClip(ClipData.newPlainText("Password", record.password))
                    },
                    modifier = Modifier.size(30.dp)
                ) {
                    Icon(
                        Icons.Outlined.ContentCopy,
                        contentDescription = "Copy password",
                        tint = categoryColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            if (expanded && record.notes.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier.width(valueStartWidth).height(24.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Icon(
                            Icons.Outlined.Description,
                            contentDescription = "Notes",
                            tint = categoryColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        record.notes,
                        color = palette.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Surface(shape = RoundedCornerShape(10.dp), color = accessContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            when (accessText) { "Personal" -> Icons.Outlined.Person; "Shared" -> Icons.Outlined.People; else -> Icons.Outlined.FavoriteBorder },
                            contentDescription = null,
                            tint = accessColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            accessText,
                            color = accessColor,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(10.dp), color = categoryContainer) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.LocalOffer,
                            contentDescription = null,
                            tint = categoryColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            record.category,
                            color = categoryColor,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = strengthColors.first
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(Modifier.size(7.dp).background(strengthColors.second, CircleShape))
                        Text(
                            strength.label.split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } },
                            color = strengthColors.second,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }
    }
}

@Composable
private fun PasswordDashboardEmptyState(
    filter: String,
    palette: PasswordDashboardPalette,
    onAdd: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = palette.surface
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(Modifier.size(58.dp), shape = CircleShape, color = palette.panel) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Key, contentDescription = null, tint = palette.accent,
                        modifier = Modifier.size(27.dp))
                }
            }
            Text(
                if (filter == "All") "No passwords yet" else "No $filter passwords yet",
                color = palette.text, fontWeight = FontWeight.SemiBold
            )
            Text("Add a password to securely store your login details.",
                color = palette.muted, style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.accent, contentColor = palette.onAccent
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Add Password")
            }
        }
    }
}

@Composable
private fun ScopeTabV2(
    label: String,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        ),
        color = if (selected) Color.White else Color.Transparent,
        shape = RoundedCornerShape(11.dp),
        shadowElevation = 0.dp
    ) {
        Box(
            Modifier.padding(vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                label,
                color = if (selected) PvNavy else PvMuted,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun PasswordRowV2(record: PasswordRecordV2, memberUid: String, onClick: () -> Unit) {
    var showCardPassword by rememberSaveable(record.id) { mutableStateOf(false) }
    LaunchedEffect(showCardPassword) {
        if (showCardPassword) {
            kotlinx.coroutines.delay(15_000L)
            showCardPassword = false
        }
    }
    val isMine = record.ownerUid == memberUid
    val accent = if (record.isShared) Color(0xFF8B63E8) else PvTeal
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color = Color.White,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 1.dp,
        tonalElevation = 1.dp
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(accent))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 13.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(15.dp),
                        color = if (record.isShared) Color(0xFFF1EBFF) else Color(0xFFE7F6F3),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Key, null, tint = if (record.isShared) Color(0xFF7046C4) else PvTeal, modifier = Modifier.size(22.dp))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(record.websiteApp, color = PvText, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(record.username.ifBlank { "Username not added" }, color = PvMuted, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                    }
                    Surface(shape = RoundedCornerShape(50), color = if (isMine) Color(0xFFDDF3ED) else Color(0xFFEFE8FF)) {
                        Text(if (isMine) "MINE" else "SPOUSE", Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = if (isMine) Color(0xFF08785C) else Color(0xFF6841B8), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Lock, null, tint = PvMuted, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(7.dp))
                    Text(if (showCardPassword) record.password else "**********", color = if (showCardPassword) PvText else PvMuted, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1)
                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFF1F3F9)) {
                        Text(record.category, Modifier.padding(horizontal = 9.dp, vertical = 5.dp), color = PvNavy, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(onClick = { showCardPassword = !showCardPassword }, modifier = Modifier.size(32.dp)) {
                        Icon(if (showCardPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, contentDescription = if (showCardPassword) "Hide password" else "Show password", tint = PvNavy, modifier = Modifier.size(19.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyPasswordsV2(scope: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 54.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            Icons.Outlined.Lock,
            null,
            tint = PvBlue,
            modifier = Modifier.size(42.dp)
        )

        Spacer(Modifier.height(14.dp))

        Text(
            if (scope == PasswordRecordV2.SCOPE_PERSONAL)
                "No personal passwords yet"
            else
                "No shared passwords yet",
            color = PvText,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(5.dp))

        Text(
            "Tap + to securely add your first credential.",
            color = PvMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PasswordAddDialog(
    saving: Boolean,
    initialRecord: PasswordRecordV2? = null,
    categoryOptions: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        String, String, String, String, String, String
    ) -> Unit
) {
    var website by remember(initialRecord?.id) { mutableStateOf(initialRecord?.websiteApp.orEmpty()) }
    var username by remember(initialRecord?.id) { mutableStateOf(initialRecord?.username.orEmpty()) }
    var password by remember(initialRecord?.id) { mutableStateOf(initialRecord?.password.orEmpty()) }
    var category by remember(initialRecord?.id) { mutableStateOf(initialRecord?.category ?: "Other") }
    var notes by remember(initialRecord?.id) { mutableStateOf(initialRecord?.notes.orEmpty()) }
    val websiteFieldState = rememberTextFieldState(initialRecord?.websiteApp.orEmpty())
    val usernameFieldState = rememberTextFieldState(initialRecord?.username.orEmpty())
    val passwordFieldState = rememberTextFieldState(initialRecord?.password.orEmpty())
    val notesFieldState = rememberTextFieldState(initialRecord?.notes.orEmpty())
    val websiteScrollState = rememberScrollState()
    val usernameScrollState = rememberScrollState()
    val passwordScrollState = rememberScrollState()
    val notesScrollState = rememberScrollState()
    var recordScope by remember(initialRecord?.id) {
        mutableStateOf(initialRecord?.scope ?: PasswordRecordV2.SCOPE_SHARED)
    }
    var showPassword by remember { mutableStateOf(false) }
    var categoryExpanded by remember { mutableStateOf(false) }
    var addingCustomCategory by remember { mutableStateOf(false) }
    var customCategory by remember { mutableStateOf("") }
    var customCategoryError by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var validationAttempt by remember { mutableIntStateOf(0) }
    var websiteError by remember { mutableStateOf("") }
    var passwordError by remember { mutableStateOf("") }
    var passwordFieldFocused by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val shake = remember { Animatable(0f) }
    val websiteFocusRequester = remember { FocusRequester() }
    val usernameFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val notesFocusRequester = remember { FocusRequester() }
    LaunchedEffect(websiteFieldState) {
        snapshotFlow { websiteFieldState.text.toString() }.collect { website = it; websiteError = "" }
    }
    LaunchedEffect(usernameFieldState) {
        snapshotFlow { usernameFieldState.text.toString() }.collect { username = it }
    }
    LaunchedEffect(passwordFieldState) {
        snapshotFlow { passwordFieldState.text.toString() }.collect { password = it; passwordError = "" }
    }
    LaunchedEffect(notesFieldState) {
        snapshotFlow { notesFieldState.text.toString() }.collect { notes = it }
    }
    val hasPasswordChanges = initialRecord == null ||
        website != initialRecord.websiteApp ||
        username != initialRecord.username ||
        password != initialRecord.password ||
        category != initialRecord.category ||
        notes != initialRecord.notes

    fun submitPasswordForm() {
        if (initialRecord != null && !hasPasswordChanges) {
            error = "No changes detected. Update at least one field before saving."
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            return
        }
        websiteError = if (website.isBlank()) "Enter a website or app name." else ""
        passwordError = if (password.isBlank()) "Enter the password." else ""
        if (websiteError.isNotBlank() || passwordError.isNotBlank()) {
            error = "Please complete the required fields."
            validationAttempt++
        } else {
            onSave(website, username, password, category, notes, recordScope)
        }
    }

    LaunchedEffect(validationAttempt) {
        if (validationAttempt > 0) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            @Suppress("DEPRECATION")
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                context.getSystemService(VibratorManager::class.java)?.defaultVibrator
            } else {
                context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? Vibrator
            }
            // Vibration is optional feedback. Never let a missing/restricted permission crash the app.
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator?.vibrate(VibrationEffect.createOneShot(45, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator?.vibrate(45)
                }
            } catch (_: SecurityException) {
                // The validation message and shake animation still work without vibration.
            }
            shake.snapTo(0f)
            listOf(-9f, 9f, -7f, 7f, -4f, 4f, 0f).forEach { shake.animateTo(it, tween(35)) }
        }
    }

    val dialogDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Dialog(
        onDismissRequest = { if (!saving) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 440.dp)
                .heightIn(min = 300.dp, max = 760.dp)
                .clip(RoundedCornerShape(28.dp))
                .drawBehind {
                    drawRect(if (dialogDark) Color(0xFF241B30) else Color(0xFFF8F3FF))
                    val backWave = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height - 15.dp.toPx())
                        cubicTo(size.width * 0.20f, size.height - 20.dp.toPx(), size.width * 0.39f, size.height - 11.dp.toPx(), size.width * 0.57f, size.height - 13.dp.toPx())
                        cubicTo(size.width * 0.76f, size.height - 18.dp.toPx(), size.width * 0.90f, size.height - 19.dp.toPx(), size.width, size.height - 14.dp.toPx())
                        lineTo(size.width, size.height); lineTo(0f, size.height); close()
                    }
                    val frontWave = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, size.height - 7.dp.toPx())
                        cubicTo(size.width * 0.20f, size.height - 12.dp.toPx(), size.width * 0.39f, size.height - 5.dp.toPx(), size.width * 0.57f, size.height - 6.dp.toPx())
                        cubicTo(size.width * 0.76f, size.height - 10.dp.toPx(), size.width * 0.90f, size.height - 11.dp.toPx(), size.width, size.height - 6.dp.toPx())
                        lineTo(size.width, size.height); lineTo(0f, size.height); close()
                    }
                    drawPath(backWave, if (dialogDark) Color(0xFF633184) else Color(0xFFD9B9F0))
                    drawPath(frontWave, if (dialogDark) Color(0xFF9A49C5) else Color(0xFFE9D2FA))
                },
            color = Color.Transparent,
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(
                Modifier.fillMaxWidth().imePadding()
                    .padding(start = 16.dp, end = 16.dp, top = 20.dp, bottom = 32.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            if (initialRecord == null) "Add Password" else "Edit Password",
                            color = if (dialogDark) Color(0xFFF7F0FF) else Color(0xFF281638),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            "Securely store your login details",
                            color = if (dialogDark) Color(0xFFC6B5D8) else Color(0xFF756780),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (initialRecord != null) {
                        ScopeTagV2(recordScope)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Column(
                    Modifier.fillMaxWidth().offset(x = shake.value.dp)
                        .heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                if (initialRecord == null) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            PasswordRecordV2.SCOPE_PERSONAL to "Personal",
                            PasswordRecordV2.SCOPE_SHARED to "Shared"
                        ).forEach { (value, label) ->
                            val selected = recordScope == value
                            val selectorShape = RoundedCornerShape(16.dp)
                            Row(
                                Modifier.weight(1f).height(56.dp)
                                    .clip(selectorShape)
                                    .background(
                                        if (selected) {
                                            if (dialogDark) Color(0xFF302344) else Color(0xFFF0E5FA)
                                        } else {
                                            if (dialogDark) Color(0xFF241B30) else Color(0xFFFBF8FE)
                                        }
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) {
                                            if (dialogDark) Color(0xFFCBA6FF) else Color(0xFF9137D7)
                                        } else {
                                            if (dialogDark) Color(0xFF51445F) else Color(0xFFD8C9E5)
                                        },
                                        selectorShape
                                    )
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = Color(0xFFD9B5FF))
                                    ) { recordScope = value }
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    if (value == PasswordRecordV2.SCOPE_PERSONAL) Icons.Outlined.Person else Icons.Outlined.People,
                                    contentDescription = null,
                                    tint = if (dialogDark) Color(0xFFCBA6FF) else Color(0xFF9137D7),
                                    modifier = Modifier.size(19.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    label,
                                    color = if (dialogDark) Color(0xFFF7F1FF) else Color(0xFF281638),
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                        }
                    }
                }

                OutlinedTextField(
                    state = websiteFieldState,
                    inputTransformation = WebsiteInputLimit,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    onKeyboardAction = { usernameFocusRequester.requestFocus() },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    scrollState = websiteScrollState,
                    label = { Text("Website / App *") },
                    supportingText = { Text("${website.length}/30") },
                    trailingIcon = {
                        if (website.isNotEmpty()) {
                            IconButton(onClick = { websiteFieldState.edit { replace(0, length, ""); selection = TextRange.Zero } }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear website")
                            }
                        }
                    },
                    isError = websiteError.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).focusRequester(websiteFocusRequester)
                )

                OutlinedTextField(
                    state = usernameFieldState,
                    inputTransformation = UsernameInputLimit,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    onKeyboardAction = { passwordFocusRequester.requestFocus() },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    scrollState = usernameScrollState,
                    label = { Text("Username / Email") },
                    supportingText = { Text("${username.length}/35") },
                    trailingIcon = {
                        if (username.isNotEmpty()) {
                            IconButton(onClick = { usernameFieldState.edit { replace(0, length, ""); selection = TextRange.Zero } }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear username")
                            }
                        }
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).focusRequester(usernameFocusRequester)
                )

                OutlinedTextField(
                    state = passwordFieldState,
                    inputTransformation = PasswordInputLimit,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    onKeyboardAction = { notesFocusRequester.requestFocus() },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    scrollState = passwordScrollState,
                    label = { Text("Password *") },
                    shape = RoundedCornerShape(16.dp),
                    supportingText = { Text("${password.length}/25") },
                    isError = passwordError.isNotBlank(),
                    outputTransformation = if (showPassword) null else fixedPasswordMask(),
                    trailingIcon = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (password.isNotEmpty()) {
                                IconButton(onClick = { passwordFieldState.edit { replace(0, length, ""); selection = TextRange.Zero } }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear password")
                                }
                            }
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = if (showPassword) "Hide password" else "Show password"
                                )
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .focusRequester(passwordFocusRequester)
                        .onFocusChanged { focusState ->
                            passwordFieldFocused = focusState.isFocused
                            showPassword = focusState.isFocused
                        }
                )

                if (password.isNotBlank()) PasswordStrengthIndicator(password)

                ExposedDropdownMenuBox(
                    expanded = categoryExpanded,
                    onExpandedChange = {
                        categoryExpanded = it
                    }
                ) {
                    OutlinedTextField(
                        value = category,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                    shape = RoundedCornerShape(16.dp),
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(
                                categoryExpanded
                            )
                        },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                    )

                    ExposedDropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {
                        categoryOptions.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryExpanded = false
                                    addingCustomCategory = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("+ Add custom category") },
                            onClick = {
                                categoryExpanded = false
                                customCategory = ""
                                customCategoryError = ""
                                addingCustomCategory = true
                            }
                        )
                    }
                }

                if (addingCustomCategory) {
                    Row(
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = customCategory,
                            onValueChange = {
                                customCategory = it.take(24)
                                customCategoryError = ""
                            },
                            label = { Text("New category") },
                    shape = RoundedCornerShape(16.dp),
                            singleLine = true,
                            isError = customCategoryError.isNotBlank(),
                            supportingText = {
                                Text(customCategoryError.ifBlank { customCategory.length.toString() + "/24" })
                            },
                            modifier = Modifier.weight(1f).heightIn(min = 56.dp)
                        )
                        TextButton(onClick = {
                            val clean = customCategory.trim()
                            when {
                                clean.isBlank() -> customCategoryError = "Enter a category."
                                categoryOptions.any { it.equals(clean, ignoreCase = true) } ->
                                    customCategoryError = "Category already exists."
                                else -> {
                                    category = clean
                                    addingCustomCategory = false
                                    customCategory = ""
                                }
                            }
                        }) { Text("Add") }
                    }
                }

                OutlinedTextField(
                    state = notesFieldState,
                    inputTransformation = NotesInputLimit,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    onKeyboardAction = { submitPasswordForm() },
                    label = { Text("Notes") },
                    shape = RoundedCornerShape(16.dp),
                    supportingText = { Text("${notes.length}/50") },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    scrollState = notesScrollState,
                    trailingIcon = {
                        if (notes.isNotEmpty()) {
                            IconButton(onClick = { notesFieldState.edit { replace(0, length, ""); selection = TextRange.Zero } }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear notes")
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).focusRequester(notesFocusRequester)
                )

                if (error.isNotBlank()) {
                    Text(
                        error,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 0.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = !saving,
                        modifier = Modifier.width(100.dp).height(46.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDCC0F5),
                            contentColor = Color(0xFF30203F),
                            disabledContainerColor = Color(0xFF4B3A53),
                            disabledContentColor = Color(0xFFBDAFC4)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.width(14.dp))
                    Button(
                        enabled = !saving && website.isNotBlank() && password.isNotBlank() && hasPasswordChanges,
                        onClick = { submitPasswordForm() },
                        modifier = Modifier.width(86.dp).height(46.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9137D7),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF4C285D),
                            disabledContentColor = Color(0xFFC7B3D1)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color.White
                            )
                        } else {
                            Text("Save", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

private enum class PasswordStrengthLevel(val label: String, val color: Color, val segments: Int) {
    VERY_WEAK("Very Weak", Color(0xFFD14343), 1),
    WEAK("Weak", Color(0xFFE58A32), 2),
    FAIR("Fair", Color(0xFFD2A52A), 2),
    STRONG("Strong", Color(0xFF159B70), 3),
    VERY_STRONG("Very strong", Color(0xFF087F59), 4)
}

private fun evaluatePasswordStrength(password: String): PasswordStrengthLevel {
    if (password.isEmpty()) return PasswordStrengthLevel.VERY_WEAK
    val lower = password.lowercase()
    val hasLower = password.any { it.isLowerCase() }
    val hasUpper = password.any { it.isUpperCase() }
    val hasDigit = password.any { it.isDigit() }
    val hasSymbol = password.any { !it.isLetterOrDigit() }
    val variety = listOf(hasLower, hasUpper, hasDigit, hasSymbol).count { it }
    val repeated = password.length >= 3 && password.all { it == password.first() }
    val sequential = listOf("123456", "abcdef", "qwerty", "password", "letmein", "admin")
        .any { lower.contains(it) }
    val score = (if (password.length >= 8) 1 else 0) +
        (if (password.length >= 12) 1 else 0) +
        (if (password.length >= 16) 1 else 0) +
        variety +
        (if (repeated) -3 else 0) +
        (if (sequential) -2 else 0)
    return when {
        repeated || password.length < 6 || score <= 2 -> PasswordStrengthLevel.VERY_WEAK
        score <= 4 -> PasswordStrengthLevel.WEAK
        score <= 5 -> PasswordStrengthLevel.FAIR
        score <= 7 -> PasswordStrengthLevel.STRONG
        else -> PasswordStrengthLevel.VERY_STRONG
    }
}

@Composable
private fun PasswordStrengthIndicator(password: String) {
    val strength = remember(password) { evaluatePasswordStrength(password) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Password strength", style = MaterialTheme.typography.labelMedium, color = PvMuted)
            Spacer(Modifier.weight(1f))
            Text(
                strength.label.split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } },
                style = MaterialTheme.typography.labelMedium,
                color = strength.color,
                fontWeight = FontWeight.SemiBold
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            repeat(4) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .background(
                            color = if (index < strength.segments) strength.color else Color(0xFFE5E7EB),
                            shape = RoundedCornerShape(50)
                        )
                )
            }
        }
        if (password.isNotEmpty()) {
            Text(
                when (strength) {
                    PasswordStrengthLevel.VERY_WEAK -> "Use a longer password with a mix of character types."
                    PasswordStrengthLevel.WEAK -> "Add length and more character variety."
                    PasswordStrengthLevel.FAIR -> "Consider a longer, less predictable password."
                    PasswordStrengthLevel.STRONG -> "Good password. Avoid reusing it on other sites."
                    PasswordStrengthLevel.VERY_STRONG -> "Excellent strength. Keep it unique to this account."
                },
                style = MaterialTheme.typography.bodySmall,
                color = PvMuted
            )
        }
    }
}

@Composable
private fun ScopeTagV2(scope: String) {
    val shared = scope == PasswordRecordV2.SCOPE_SHARED
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val background = if (shared) {
        if (dark) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
    } else {
        if (dark) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
    }
    val foreground = if (shared) {
        if (dark) Color(0xFFF2A36B) else Color(0xFFEF7B35)
    } else {
        if (dark) Color(0xFF8FE0A7) else Color(0xFF21834A)
    }
    Surface(shape = RoundedCornerShape(10.dp), color = background) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                if (shared) Icons.Outlined.People else Icons.Outlined.Person,
                contentDescription = null,
                tint = foreground,
                modifier = Modifier.size(14.dp)
            )
            Text(
                if (shared) "Shared" else "Personal",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = foreground,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PasswordDetailsDialogV2(
    record: PasswordRecordV2,
    currentMemberUid: String,
    canManage: Boolean,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onCopyUsername: () -> Unit,
    onCopyPassword: () -> Unit
) {
    var showPassword by remember(record.id) { mutableStateOf(false) }
    LaunchedEffect(showPassword) {
        if (showPassword) {
            kotlinx.coroutines.delay(15_000L)
            showPassword = false
        }
    }

    val isShared = record.scope == PasswordRecordV2.SCOPE_SHARED
    val isSpouse = isShared && record.ownerUid != currentMemberUid
    val accessLabel = when {
        isSpouse -> "Spouse"
        isShared -> "Shared"
        else -> "Personal"
    }
    val isDarkDetails = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Match Documents Manager ScopeLabelV2New colors and pill treatment.
    val accessColor = when {
        isSpouse -> if (isDarkDetails) Color(0xFFF19BC4) else Color(0xFFD63384)
        isShared -> if (isDarkDetails) Color(0xFFF2A36B) else Color(0xFFEF7B35)
        else -> if (isDarkDetails) Color(0xFF8FE0A7) else Color(0xFF21834A)
    }
    val accessBackground = when {
        isSpouse -> if (isDarkDetails) Color(0xFF402033) else Color(0xFFFCE8F5)
        isShared -> if (isDarkDetails) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
        else -> if (isDarkDetails) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
    }
    val accessIcon = when {
        isSpouse -> Icons.Outlined.FavoriteBorder
        isShared -> Icons.Outlined.People
        else -> Icons.Outlined.Person
    }
    val strength = remember(record.password) { evaluatePasswordStrength(record.password) }
    val strengthColor = when (strength) {
        PasswordStrengthLevel.VERY_WEAK -> if (isDarkDetails) Color(0xFFFF8A9B) else Color(0xFFB4233A)
        PasswordStrengthLevel.WEAK -> if (isDarkDetails) Color(0xFFFFB36B) else Color(0xFFB85A12)
        PasswordStrengthLevel.FAIR -> if (isDarkDetails) Color(0xFFFFD66B) else Color(0xFF947000)
        PasswordStrengthLevel.STRONG -> if (isDarkDetails) Color(0xFF8FE0A7) else Color(0xFF21834A)
        PasswordStrengthLevel.VERY_STRONG -> if (isDarkDetails) Color(0xFF8BCBFF) else Color(0xFF1769AA)
    }
    val strengthBackground = when (strength) {
        PasswordStrengthLevel.VERY_WEAK -> if (isDarkDetails) Color(0xFF402033) else Color(0xFFFCE8ED)
        PasswordStrengthLevel.WEAK -> if (isDarkDetails) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
        PasswordStrengthLevel.FAIR -> if (isDarkDetails) Color(0xFF40371D) else Color(0xFFFFF5D8)
        PasswordStrengthLevel.STRONG -> if (isDarkDetails) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
        PasswordStrengthLevel.VERY_STRONG -> if (isDarkDetails) Color(0xFF1D3045) else Color(0xFFE3F0FF)
    }

    // Match the Documents Manager File Information dialog palette.
    // Palette sampled from the approved Edit Document screen.
    // Exact palette and card surfaces from Documents Manager File Information.
    val panel = if (isDarkDetails) Color(0xFF21182B) else Color(0xFFF8F3FF)
    val cardBackground = if (isDarkDetails) Color(0xFF30243D) else Color(0xFFEFE6F8)
    val summaryIconBackground = if (isDarkDetails) Color(0xFF1D304B) else Color(0xFFE3F0FF)
    val infoBackground = if (isDarkDetails) Color(0xFF30243D) else Color(0xFFEFE6F8)
    val accent = if (isDarkDetails) Color(0xFFD3A0FF) else Color(0xFF7136B8)
    val outline = if (isDarkDetails) Color(0xFFD3A0FF) else Color(0xFF7136B8)
    val primaryText = if (isDarkDetails) Color(0xFFF4EDF8) else Color(0xFF21182D)
    val mutedText = if (isDarkDetails) Color(0xFFBFB3CC) else Color(0xFF625B75)
    val danger = if (isDarkDetails) Color(0xFFFF6B91) else Color(0xFFD93670)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .heightIn(max = 780.dp)
                .clip(RoundedCornerShape(30.dp))
                .background(panel)
                .drawBehind {
                    val width = size.width
                    val height = size.height
                    val backWave = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, height - 19.dp.toPx())
                        cubicTo(width * 0.18f, height - 26.dp.toPx(),
                            width * 0.34f, height - 1.dp.toPx(), width * 0.55f, height - 11.dp.toPx())
                        cubicTo(width * 0.76f, height - 19.dp.toPx(),
                            width * 0.88f, height - 27.dp.toPx(), width, height - 19.dp.toPx())
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(backWave, if (isDarkDetails) Color(0xFF542A73) else Color(0xFFD7B8EF))
                    val frontWave = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, height - 10.dp.toPx())
                        cubicTo(width * 0.20f, height - 17.dp.toPx(),
                            width * 0.38f, height - 1.dp.toPx(), width * 0.56f, height - 7.dp.toPx())
                        cubicTo(width * 0.78f, height - 13.dp.toPx(),
                            width * 0.90f, height - 16.dp.toPx(), width, height - 10.dp.toPx())
                        lineTo(width, height)
                        lineTo(0f, height)
                        close()
                    }
                    drawPath(frontWave, if (isDarkDetails) Color(0xFF8846AC) else Color(0xFFE8D1F8))
                }
                .padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "Password Details",
                                            modifier = Modifier.weight(1f),
                                            color = primaryText,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        VaultDialogCloseButton(onClick = onDismiss)
                                    }
                Column(
                    modifier = Modifier.fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Compact summary card: website title with access and strength pills.
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(24.dp),
                                            color = cardBackground,
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                                            ) {
                                                Surface(
                                                    modifier = Modifier.size(76.dp),
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = summaryIconBackground
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Outlined.Key, null, tint = Color(0xFF8EBEFF), modifier = Modifier.size(38.dp))
                                                    }
                                                }
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        record.websiteApp.ifBlank { "Password entry" },
                                                        color = primaryText,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 2,
                                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                                    )
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        PasswordDetailPillV2(
                                                            text = accessLabel,
                                                            icon = accessIcon,
                                                            color = accessColor,
                                                            background = accessBackground
                                                        )
                                                        PasswordDetailPillV2(
                                                            text = strength.label.split(" ").joinToString(" ") { word -> word.replaceFirstChar { it.uppercase() } },
                                                            icon = null,
                                                            color = strengthColor,
                                                            background = strengthBackground,
                                                            showDot = true
                                                        )
                                                    }
                                                }
                                            }
                                        }
                    
                                        // One unified information card, deliberately without divider lines.
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(24.dp),
                                            color = infoBackground,
                                            border = androidx.compose.foundation.BorderStroke(1.dp, accent.copy(alpha = 0.65f))
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.dp),
                                                verticalArrangement = Arrangement.spacedBy(0.dp)
                                            ) {
                                                if (record.username.isNotBlank()) {
                                                    PasswordDetailInfoRowV2(
                                                        label = "Username / Email",
                                                        value = record.username,
                                                        icon = Icons.Outlined.Person,
                                                        accent = accent,
                                                        labelColor = accent,
                                                        textColor = MaterialTheme.colorScheme.onSurface,
                                                        multiline = true,
                                                        action = {
                                                            IconButton(onClick = onCopyUsername, modifier = Modifier.size(42.dp)) {
                                                                Icon(Icons.Outlined.ContentCopy, "Copy username", tint = accent,
                                                                    modifier = Modifier.size(24.dp))
                                                            }
                                                        }
                                                    )
                                                    HorizontalDivider(Modifier.padding(start = 42.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                                }

                                                PasswordDetailInfoRowV2(
                                                    label = "Password",
                                                    value = if (showPassword) record.password else "**********",
                                                    icon = Icons.Outlined.Lock,
                                                    accent = accent,
                                                    labelColor = accent,
                                                    textColor = MaterialTheme.colorScheme.onSurface,
                                                    action = {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            IconButton(
                                                                onClick = { showPassword = !showPassword },
                                                                modifier = Modifier.size(42.dp)
                                                            ) {
                                                                Icon(
                                                                    if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                                                    "Toggle password visibility",
                                                                    tint = accent,
                                                                    modifier = Modifier.size(24.dp)
                                                                )
                                                            }
                                                            IconButton(onClick = onCopyPassword, modifier = Modifier.size(42.dp)) {
                                                                Icon(Icons.Outlined.ContentCopy, "Copy password", tint = accent,
                                                                    modifier = Modifier.size(24.dp))
                                                            }
                                                        }
                                                    }
                                                )
                    
                                                HorizontalDivider(Modifier.padding(start = 42.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                                PasswordDetailInfoRowV2(
                                                    label = "Category",
                                                    value = record.category,
                                                    icon = Icons.Outlined.LocalOffer,
                                                    accent = accent,
                                                    labelColor = accent,
                                                    textColor = MaterialTheme.colorScheme.onSurface,
                                                    multiline = true
                                                )
                    
                                                if (record.notes.isNotBlank()) {
                                                    HorizontalDivider(Modifier.padding(start = 42.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                                    PasswordDetailInfoRowV2(
                                                        label = "Notes",
                                                        value = record.notes,
                                                        icon = Icons.Outlined.Edit,
                                                        accent = accent,
                                                        labelColor = accent,
                                                        textColor = MaterialTheme.colorScheme.onSurface,
                                                        multiline = true,
                                                        centerIconVertically = true
                                                    )
                                                }
                                            }
                                        }
                }
                if (canManage) {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 0.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onEdit,
                            modifier = Modifier.width(86.dp).height(46.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkDetails) Color(0xFF8846AC) else Color(0xFF7136B8),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Outlined.Edit, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                        Spacer(Modifier.width(14.dp))
                        Button(
                            onClick = onDelete,
                            modifier = Modifier.width(100.dp).height(46.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkDetails) Color(0xFFB3261E) else Color(0xFFBA1A1A),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Outlined.Delete, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, maxLines = 1, softWrap = false)
                        }
                    }
                }

                }

            }
        }
    }

@Composable
private fun PasswordDetailPillV2(
    text: String,
    icon: ImageVector?,
    color: Color,
    background: Color,
    showDot: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = background
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showDot) {
                Box(Modifier.size(7.dp).background(color, CircleShape))
            } else if (icon != null) {
                Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
            }
            Text(text, color = color, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun PasswordDetailInfoRowV2(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    labelColor: Color,
    textColor: Color,
    multiline: Boolean = false,
    centerIconVertically: Boolean = false,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(
            modifier = Modifier.weight(1f).padding(top = 1.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                label,
                color = labelColor,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
            Text(
                value,
                color = textColor,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                fontWeight = FontWeight.Medium,
                maxLines = if (multiline) 2 else 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        if (action != null) {
            Spacer(Modifier.width(6.dp))
            action()
        }
    }
}

private tailrec fun android.content.Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is android.content.ContextWrapper -> baseContext.findActivity()
    else -> null
}
