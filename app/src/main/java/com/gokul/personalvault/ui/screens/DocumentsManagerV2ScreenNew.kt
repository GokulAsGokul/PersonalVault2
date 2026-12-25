package com.gokul.personalvault.ui.screens

import com.gokul.personalvault.ui.components.VaultCompactHeader
import com.gokul.personalvault.ui.components.VaultDialogCloseButton

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.RenderEffect as PlatformRenderEffect
import android.graphics.Shader
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import android.content.Context
import android.content.ContentValues
import android.content.Intent
import android.content.ClipData
import android.webkit.MimeTypeMap
import androidx.core.content.FileProvider
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.IntentSenderRequest
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.ripple
import androidx.compose.foundation.border
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlin.math.sin
import kotlin.math.cos
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.List
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.DriveFileMove
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.HealthAndSafety
import androidx.compose.material.icons.outlined.Work
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.SelectAll
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.Deselect
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.gokul.personalvault.VaultExternalActivityState
import com.gokul.personalvault.DocumentUploadForegroundService
import com.gokul.personalvault.DocumentUploadUiState
import com.gokul.personalvault.data.firebase.DocumentRepositoryV2
import com.gokul.personalvault.ui.components.VaultSnackbarHost
import com.gokul.personalvault.ui.components.classifyVaultSnackbar
import com.gokul.personalvault.ui.components.VaultSnackbarController
import com.gokul.personalvault.ui.components.VaultSnackbarType
import com.gokul.personalvault.ui.components.triggerVaultErrorVibration
import com.gokul.personalvault.data.model.BuiltInDocumentCategoriesV2
import com.gokul.personalvault.data.model.DocumentRecordV2
import com.gokul.personalvault.data.model.DocumentFolderV2
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.DocumentSnapshot
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import com.google.firebase.functions.FirebaseFunctionsException
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Locale
import java.io.File
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult

@Composable
private fun CategorySnackbarForeground() {
    androidx.compose.runtime.DisposableEffect(Unit) {
        VaultSnackbarController.updateForegroundDialogActive(true)
        onDispose { VaultSnackbarController.updateForegroundDialogActive(false) }
    }
    val notice = VaultSnackbarController.notice
    androidx.compose.runtime.LaunchedEffect(notice?.id) {
        val activeNotice = notice
        if (activeNotice != null) {
            kotlinx.coroutines.delay(3_000L)
            VaultSnackbarController.clear(activeNotice.id)
        }
    }
    if (notice != null) {
        val background = when (notice.type) {
            VaultSnackbarType.SUCCESS -> Color(0xFF218838)
            VaultSnackbarType.ERROR -> Color(0xFFC62828)
            VaultSnackbarType.INFO -> Color(0xFF37474F)
        }
        androidx.compose.material3.Snackbar(
            modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
            containerColor = background,
            contentColor = Color.White
        ) {
            Text(notice.message, color = Color.White)
        }
    }
}

private enum class DocumentSortV2New { NAME_ASC, NAME_DESC, NEWEST, OLDEST, LARGEST, SMALLEST }

private data class PendingDocumentUploadV2New(
    val uri: Uri,
    val fileName: String,
    val sizeBytes: Long,
    val title: String,
    val notes: String = "",
    val categoryId: String = "other",
    val scope: String = "PERSONAL",
    val folderId: String? = null,
    val errorMessage: String? = null,
    val retryBlocked: Boolean = false
)

private data class PendingDocumentReplacementV2New(
    val uri: Uri,
    val fileName: String,
    val sizeBytes: Long
)

private fun titleCaseCategoryInput(value: String): String =
    value.split(" ").joinToString(" ") { word ->
        word.lowercase(Locale.getDefault()).replaceFirstChar { character ->
            if (character.isLowerCase()) character.titlecase(Locale.getDefault()) else character.toString()
        }
    }

private const val MAX_DOCUMENT_BATCH_COUNT_NEW = 10
private const val MAX_DOCUMENT_BATCH_BYTES_NEW = 200L * 1024L * 1024L
private const val MAX_DOCUMENT_FILE_BYTES_NEW = 50L * 1024L * 1024L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentsManagerV2ScreenNew(vaultId: String, memberUid: String) {
    val context = LocalContext.current
    val isDarkUi = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = documentPaletteV2New(isDarkUi)
    val documentAccent = palette.accent
    val documentSurface = if (isDarkUi) Color(0xFF17151D) else MaterialTheme.colorScheme.surface
    val documentCardSurface = if (isDarkUi) Color(0xFF211E29) else MaterialTheme.colorScheme.surface
    val repository = remember { DocumentRepositoryV2() }
    val scope = rememberCoroutineScope()
    var documents by remember { mutableStateOf<List<DocumentRecordV2>>(emptyList()) }
    var sharedDocumentsLoaded by remember { mutableStateOf(false) }
    var personalDocumentsLoaded by remember { mutableStateOf(false) }
    var sharedPageDocuments by remember { mutableStateOf<Map<String, DocumentRecordV2>>(emptyMap()) }
    var personalPageDocuments by remember { mutableStateOf<Map<String, DocumentRecordV2>>(emptyMap()) }
    var sharedLastDocument by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var personalLastDocument by remember { mutableStateOf<DocumentSnapshot?>(null) }
    var sharedHasMore by remember { mutableStateOf(false) }
    var personalHasMore by remember { mutableStateOf(false) }
    var sharedHasLoadedMore by remember { mutableStateOf(false) }
    var personalHasLoadedMore by remember { mutableStateOf(false) }
    var loadingMoreDocuments by remember { mutableStateOf(false) }
    val documentsLoaded = sharedDocumentsLoaded && personalDocumentsLoaded
    var folders by remember { mutableStateOf<List<DocumentFolderV2>>(emptyList()) }
    var currentFolderId by remember { mutableStateOf<String?>(null) }
    var showCreateFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var createFolderError by remember { mutableStateOf<String?>(null) }
    var newFolderCategory by remember { mutableStateOf("other") }
    var folderCategoryMenuExpanded by remember { mutableStateOf(false) }
    var newFolderScope by remember { mutableStateOf("PERSONAL") }
    var selectedFolder by remember { mutableStateOf<DocumentFolderV2?>(null) }
    var showFolderActions by remember { mutableStateOf(false) }
    var showRenameFolder by remember { mutableStateOf(false) }
    var renameFolderName by remember { mutableStateOf("") }
    var showMoveFolder by remember { mutableStateOf(false) }
    var moveParentFolderId by remember { mutableStateOf<String?>(null) }
    var moveTargetChosen by remember { mutableStateOf(false) }
    var showMoveDocument by remember { mutableStateOf(false) }
    var documentToMove by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var moveDocumentTargetId by remember { mutableStateOf<String?>(null) }
    var moveDocumentTargetChosen by remember { mutableStateOf(false) }
    var showDeleteFolderConfirm by remember { mutableStateOf(false) }
    var deleteFolderError by remember { mutableStateOf<String?>(null) }
    var permanentDeleteTarget by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var showBulkPermanentDeleteConfirm by remember { mutableStateOf(false) }
    var showEmptyRecycleBinConfirm by remember { mutableStateOf(false) }
    var showRecycleBinSearch by remember { mutableStateOf(false) }
    var showDocumentSearch by remember { mutableStateOf(false) }
    var search by remember { mutableStateOf("") }
    var advancedSearchExpanded by remember { mutableStateOf(false) }
    var searchFileNameOnly by remember { mutableStateOf(false) }
    var showFavouritesOnly by remember { mutableStateOf(false) }
    var selectionMode by remember { mutableStateOf(false) }
    val selectedDocumentIds = remember { mutableStateListOf<String>() }
    var category by remember { mutableStateOf("all") }
    var visibility by remember { mutableStateOf("ALL") }
    var dashboardFilter by remember { mutableStateOf("ALL") }
    var sort by remember { mutableStateOf(DocumentSortV2New.NEWEST) }
    var sortMenu by remember { mutableStateOf(false) }
    var grid by remember { mutableStateOf(false) }
    var recycleBin by remember { mutableStateOf(false) }
    var showAllDocuments by remember { mutableStateOf(false) }
    var uploading by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var currentFileProgress by remember { mutableFloatStateOf(0f) }
    var currentUploadIndex by remember { mutableIntStateOf(-1) }
    var uploadTotalFiles by remember { mutableIntStateOf(0) }
    var uploadCompletedFiles by remember { mutableIntStateOf(0) }
    var uploadFailedFiles by remember { mutableIntStateOf(0) }
    var uploadCurrentFileName by remember { mutableStateOf("") }
    var showUploadDetailsDialog by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var categoryDialog by remember { mutableStateOf(false) }
    var returnToManageCategoriesAfterCreate by remember { mutableStateOf(false) }
    var newCategory by remember { mutableStateOf("") }
    var categoryCreateError by remember { mutableStateOf<String?>(null) }
    var categoryCreateSaving by remember { mutableStateOf(false) }
    var categoryCreateValidationAttempt by remember { mutableIntStateOf(0) }
    val categoryCreateShake = remember { Animatable(0f) }
    var manageCategories by remember { mutableStateOf(false) }
    val manageCategoriesScrollState = rememberScrollState()
    var categoryToEdit by remember { mutableStateOf<Pair<String, String>?>(null) }
    var categoryEditName by remember { mutableStateOf("") }
    var categoryRenameError by remember { mutableStateOf<String?>(null) }
    var categoryRenameSaving by remember { mutableStateOf(false) }
    var categoryRenameValidationAttempt by remember { mutableIntStateOf(0) }
    val categoryRenameShake = remember { Animatable(0f) }
    var categoryDeletingId by remember { mutableStateOf<String?>(null) }
    var customCategories by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var selectedDocument by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var accessDocument by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var accessScope by remember { mutableStateOf("PERSONAL") }
    var editingDocument by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editDescription by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("other") }
    var editScope by remember { mutableStateOf("PERSONAL") }
    var busyDocument by remember { mutableStateOf(false) }
    var isDownloadingFile by remember { mutableStateOf(false) }
    var isPreparingShare by remember { mutableStateOf(false) }
    var isMovingToRecycleBin by remember { mutableStateOf(false) }
    var isRestoringFromRecycleBin by remember { mutableStateOf(false) }
    var isEmptyingRecycleBin by remember { mutableStateOf(false) }
    var isMovingFolder by remember { mutableStateOf(false) }
    var isRenamingFolder by remember { mutableStateOf(false) }
    var recycleBinMoveFileName by remember { mutableStateOf("") }
    var recycleBinProgressTitle by remember { mutableStateOf("Moving to Recycle Bin") }
    var downloadingFileName by remember { mutableStateOf("") }
    var downloadingOperation by remember { mutableStateOf("DOWNLOAD") }
    var downloadingFileType by remember { mutableStateOf("DOCUMENT") }
    var downloadTransferredBytes by remember { mutableLongStateOf(0L) }
    var downloadTotalBytes by remember { mutableLongStateOf(0L) }
    var downloadSpeedBytesPerSecond by remember { mutableLongStateOf(0L) }
    var downloadLastSampleBytes by remember { mutableLongStateOf(0L) }
    var downloadLastSampleTimeMs by remember { mutableLongStateOf(0L) }
    var isSavingDownloadedFile by remember { mutableStateOf(false) }
    var activeDocumentTransferJob by remember { mutableStateOf<Job?>(null) }
    var showDocumentPreview by remember { mutableStateOf(false) }
    var previewBitmap by remember { mutableStateOf<androidx.compose.ui.graphics.ImageBitmap?>(null) }
    var previewFile by remember { mutableStateOf<File?>(null) }
    var previewFileDocumentId by remember { mutableStateOf<String?>(null) }
    var previewTitle by remember { mutableStateOf("") }
    var previewPageIndex by remember { mutableIntStateOf(0) }
    var previewPageCount by remember { mutableIntStateOf(1) }
    var previewRotation by remember { mutableFloatStateOf(0f) }
    var previewExpanded by remember { mutableStateOf(true) }
    val pendingUploads = remember { mutableStateListOf<PendingDocumentUploadV2New>() }
    val uploadFormScrollState = rememberScrollState()
    var showAddDocuments by remember { mutableStateOf(false) }
    var showAddOptions by remember { mutableStateOf(false) }
    var showDocumentDetails by remember { mutableStateOf(false) }
    var replacementTarget by remember { mutableStateOf<DocumentRecordV2?>(null) }
    var pendingReplacement by remember { mutableStateOf<PendingDocumentReplacementV2New?>(null) }
    var replacingDocument by remember { mutableStateOf(false) }
    var replacementProgress by remember { mutableFloatStateOf(0f) }
    var capturedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingScanFile by remember { mutableStateOf<File?>(null) }
    var pendingPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var showPhotoPreview by remember { mutableStateOf(false) }

    // The foreground service owns the actual Firebase upload. This collector only
    // mirrors its progress into the screen when the Documents screen is visible.
    LaunchedEffect(vaultId, memberUid) {
        DocumentUploadForegroundService.uploadState.collect { uploadState ->
            when (uploadState) {
                is DocumentUploadUiState.Idle -> Unit
                is DocumentUploadUiState.Running -> {
                    uploading = true
                    progress = uploadState.overallProgress
                    currentFileProgress = uploadState.fileProgress
                    currentUploadIndex = uploadState.fileIndex - 1
                    uploadTotalFiles = uploadState.totalFiles
                    uploadCompletedFiles = (uploadState.fileIndex - 1).coerceAtLeast(0)
                    uploadFailedFiles = 0
                    uploadCurrentFileName = uploadState.fileName
                    message = "Uploading ${uploadState.fileIndex} of ${uploadState.totalFiles}: ${uploadState.fileName}"
                }
                is DocumentUploadUiState.Completed -> {
                    uploading = false
                    progress = 1f
                    uploadCompletedFiles = uploadState.uploadedCount
                    uploadFailedFiles = uploadState.failures.size
                    uploadTotalFiles = uploadState.uploadedCount + uploadState.failures.size
                    uploadCurrentFileName = if (uploadState.failures.isEmpty()) "All uploads completed" else "Upload finished with failures"
                    val previouslyBlocked = pendingUploads.filter { it.retryBlocked }
                    val failedItems = uploadState.failures.map { failure ->
                        PendingDocumentUploadV2New(
                            uri = Uri.parse(failure.uri),
                            fileName = failure.fileName,
                            sizeBytes = failure.sizeBytes,
                            title = failure.title,
                            notes = failure.notes,
                            categoryId = failure.categoryId,
                            scope = failure.scope,
                            folderId = failure.folderId,
                            errorMessage = failure.errorMessage,
                            retryBlocked = failure.retryBlocked
                        )
                    }
                    pendingUploads.clear()
                    pendingUploads.addAll(previouslyBlocked + failedItems)
                    if (pendingUploads.isEmpty()) {
                        message = "${uploadState.uploadedCount} file(s) uploaded successfully."
                        showAddDocuments = false
                        pendingPhotoFile?.delete()
                        pendingPhotoFile = null
                        pendingPhotoUri = null
                        capturedPhotoUri = null
                        pendingScanFile?.delete()
                        pendingScanFile = null
                    } else {
                        val blockedCount = pendingUploads.count { it.retryBlocked }
                        val retryCount = pendingUploads.size - blockedCount
                        message = buildString {
                            append("${uploadState.uploadedCount} file(s) uploaded. ")
                            if (retryCount > 0) append("$retryCount file(s) can be retried. ")
                            if (blockedCount > 0) append("$blockedCount file(s) need cleanup before retry; do not upload them again yet.")
                        }
                    }
                    DocumentUploadForegroundService.acknowledgeResult()
                }
                is DocumentUploadUiState.Failed -> {
                    uploading = false
                    uploadFailedFiles = (uploadTotalFiles - uploadCompletedFiles).coerceAtLeast(1)
                    uploadCurrentFileName = "Upload failed"
                    message = "Upload failed: ${uploadState.message}"
                    DocumentUploadForegroundService.acknowledgeResult()
                }
                is DocumentUploadUiState.Cancelled -> {
                    uploading = false
                    uploadCurrentFileName = "Upload cancelled"
                    message = "Upload cancelled because the app was closed."
                    DocumentUploadForegroundService.acknowledgeResult()
                }
            }
        }
    }

    LaunchedEffect(vaultId) {
        withContext(Dispatchers.IO) {
            repository.cleanupDocumentCache(context.cacheDir)
        }
    }

    LaunchedEffect(showAddDocuments) {
        if (showAddDocuments) uploadFormScrollState.scrollTo(0)
    }

    LaunchedEffect(categoryCreateValidationAttempt) {
        if (categoryCreateValidationAttempt > 0) {
            triggerVaultErrorVibration(context)
            categoryCreateShake.snapTo(0f)
            listOf(-9f, 9f, -7f, 7f, -4f, 4f, 0f).forEach {
                categoryCreateShake.animateTo(it, tween(35))
            }
        }
    }

    LaunchedEffect(categoryRenameValidationAttempt) {
        if (categoryRenameValidationAttempt > 0) {
            triggerVaultErrorVibration(context)
            categoryRenameShake.snapTo(0f)
            listOf(-9f, 9f, -7f, 7f, -4f, 4f, 0f).forEach {
                categoryRenameShake.animateTo(it, tween(35))
            }
        }
    }

    // Status messages are shown as snackbars. While an upload is running the
    // progress banner at the top of the list shows the live message instead.
    LaunchedEffect(message, uploading) {
        if (message.isNotBlank() && !uploading) {
            VaultSnackbarController.show(message, classifyVaultSnackbar(message))
            message = ""
        }
    }

    DisposableEffect(vaultId, memberUid) {
        documents = emptyList()
        sharedDocumentsLoaded = false
        personalDocumentsLoaded = false
        loadingMoreDocuments = false
        var sharedFirstPageIds = mutableSetOf<String>()
        var personalFirstPageIds = mutableSetOf<String>()
        sharedPageDocuments = emptyMap()
        personalPageDocuments = emptyMap()
        sharedLastDocument = null
        personalLastDocument = null
        sharedHasMore = false
        personalHasMore = false
        sharedHasLoadedMore = false
        personalHasLoadedMore = false
        fun publishDocuments() {
            documents = (sharedPageDocuments.values + personalPageDocuments.values).distinctBy { it.id }
        }
        val sharedListener: ListenerRegistration = repository.sharedDocumentsPageQuery(vaultId)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val updated = sharedPageDocuments.toMutableMap()
                    sharedFirstPageIds.forEach(updated::remove)
                    sharedFirstPageIds.clear()
                    snapshot.documents.forEach { doc ->
                        doc.data?.let {
                            updated[doc.id] = DocumentRecordV2.fromSnapshot(doc.id, it)
                            sharedFirstPageIds.add(doc.id)
                        }
                    }
                    sharedPageDocuments = updated
                    if (!sharedHasLoadedMore) {
                        sharedLastDocument = snapshot.documents.lastOrNull()
                        sharedHasMore = snapshot.documents.size.toLong() == DocumentRepositoryV2.DOCUMENT_PAGE_SIZE
                    }
                    publishDocuments()
                    sharedDocumentsLoaded = true
                } else if (error != null) {
                    sharedDocumentsLoaded = true
                    message = "Shared documents: ${error.localizedMessage ?: "Unable to load documents."}"
                }
            }
        val personalListener: ListenerRegistration = repository.personalDocumentsPageQuery(vaultId, memberUid)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    val updated = personalPageDocuments.toMutableMap()
                    personalFirstPageIds.forEach(updated::remove)
                    personalFirstPageIds.clear()
                    snapshot.documents.forEach { doc ->
                        doc.data?.let {
                            updated[doc.id] = DocumentRecordV2.fromSnapshot(doc.id, it)
                            personalFirstPageIds.add(doc.id)
                        }
                    }
                    personalPageDocuments = updated
                    if (!personalHasLoadedMore) {
                        personalLastDocument = snapshot.documents.lastOrNull()
                        personalHasMore = snapshot.documents.size.toLong() == DocumentRepositoryV2.DOCUMENT_PAGE_SIZE
                    }
                    publishDocuments()
                    personalDocumentsLoaded = true
                } else if (error != null) {
                    personalDocumentsLoaded = true
                    message = "Personal documents: ${error.localizedMessage ?: "Unable to load documents."}"
                }
            }
        val categoriesListener = repository.customCategoryCollection(vaultId)
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null) {
                    customCategories = snapshot.documents.mapNotNull { doc ->
                        doc.getString("name")?.let { doc.id to it }
                    }
                }
            }
        onDispose { sharedListener.remove(); personalListener.remove(); categoriesListener.remove() }
    }

    DisposableEffect(vaultId, category, documentToMove?.categoryId) {
        val folderCategory = if (category == "all") documentToMove?.categoryId else category
        if (folderCategory == null) {
            val sharedFolders = mutableMapOf<String, DocumentFolderV2>()
            val personalFolders = mutableMapOf<String, DocumentFolderV2>()
            fun publishFolders() {
                folders = (sharedFolders.values + personalFolders.values).distinctBy { it.id }
            }
            val sharedFolderListener = repository.folderCollection(vaultId)
                .whereEqualTo("scope", "SHARED")
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        sharedFolders.clear()
                        snapshot.documents.forEach { doc ->
                            doc.data?.let { sharedFolders[doc.id] = DocumentFolderV2.fromSnapshot(doc.id, it) }
                        }
                        publishFolders()
                    } else if (error != null) message = "Shared folders: ${error.localizedMessage ?: "Unable to load folders."}"
                }
            val personalFolderListener = repository.folderCollection(vaultId)
                .whereEqualTo("scope", "PERSONAL")
                .whereEqualTo("ownerUid", memberUid)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        personalFolders.clear()
                        snapshot.documents.forEach { doc ->
                            doc.data?.let { personalFolders[doc.id] = DocumentFolderV2.fromSnapshot(doc.id, it) }
                        }
                        publishFolders()
                    } else if (error != null) message = "Personal folders: ${error.localizedMessage ?: "Unable to load folders."}"
                }
            onDispose {
                sharedFolderListener.remove()
                personalFolderListener.remove()
            }
        } else {
            val sharedFolders = mutableMapOf<String, DocumentFolderV2>()
            val personalFolders = mutableMapOf<String, DocumentFolderV2>()
            fun publishFolders() {
                folders = (sharedFolders.values + personalFolders.values).distinctBy { it.id }
            }
            val sharedFolderListener = repository.sharedFoldersQuery(vaultId, folderCategory)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        sharedFolders.clear()
                        snapshot.documents.forEach { doc ->
                            doc.data?.let { sharedFolders[doc.id] = DocumentFolderV2.fromSnapshot(doc.id, it) }
                        }
                        publishFolders()
                    } else if (error != null) message = "Shared folders: ${error.localizedMessage ?: "Unable to load folders."}"
                }
            val personalFolderListener = repository.personalFoldersQuery(vaultId, folderCategory, memberUid)
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        personalFolders.clear()
                        snapshot.documents.forEach { doc ->
                            doc.data?.let { personalFolders[doc.id] = DocumentFolderV2.fromSnapshot(doc.id, it) }
                        }
                        publishFolders()
                    } else if (error != null) message = "Personal folders: ${error.localizedMessage ?: "Unable to load folders."}"
                }
            onDispose {
                sharedFolderListener.remove()
                personalFolderListener.remove()
            }
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        VaultExternalActivityState.documentPickerActive = false
        if (uris.isNotEmpty()) {
            if (uris.size > MAX_DOCUMENT_BATCH_COUNT_NEW) {
                message = "Select up to $MAX_DOCUMENT_BATCH_COUNT_NEW files per batch. You selected ${uris.size}."
                return@rememberLauncherForActivityResult
            }
            val parentFolder = folders.firstOrNull { it.id == currentFolderId }
            val defaultCategory = parentFolder?.categoryId ?: if (category == "all") "other" else category
            val defaultScope = parentFolder?.scope ?: if (visibility == "SHARED") "SHARED" else "PERSONAL"
            val selectedFiles = uris.map { uri ->
                // OpenMultipleDocuments uses ACTION_OPEN_DOCUMENT; retain read access so a
                // queued upload can still read the selected URI after activity recreation.
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
                val fileName = runCatching {
                    repository.readDisplayName(context.contentResolver, uri)
                }.getOrDefault("document")
                val sizeBytes = repository.readSizeBytes(context.contentResolver, uri)
                PendingDocumentUploadV2New(
                    uri = uri,
                    fileName = fileName,
                    sizeBytes = sizeBytes,
                    title = fileName.substringBeforeLast('.', fileName).take(50),
                    categoryId = defaultCategory,
                    scope = defaultScope,
                    folderId = parentFolder?.id
                )
            }
            val unsupported = selectedFiles.filterNot { repository.isSupportedFileName(it.fileName) }
            if (unsupported.isNotEmpty()) {
                message = "Unsupported file type: " + unsupported.joinToString { it.fileName } +
                    ". Supported formats: PDF, JPG, PNG, DOC, DOCX, XLS, XLSX, PPT, PPTX and TXT."
                return@rememberLauncherForActivityResult
            }
            val oversized = selectedFiles.filter { it.sizeBytes > MAX_DOCUMENT_FILE_BYTES_NEW }
            if (oversized.isNotEmpty()) {
                message = "Each file must be 50 MB or smaller. Too large: " +
                    oversized.joinToString { it.fileName }
                return@rememberLauncherForActivityResult
            }
            val unknownSize = selectedFiles.filter { it.sizeBytes < 0L }
            if (unknownSize.isNotEmpty()) {
                message = "Could not determine file size for: " +
                    unknownSize.joinToString { it.fileName } + ". Choose files from a provider that reports file size."
                return@rememberLauncherForActivityResult
            }
            val totalBytes = selectedFiles.sumOf { it.sizeBytes }
            if (totalBytes > MAX_DOCUMENT_BATCH_BYTES_NEW) {
                message = "The selected files total ${formatDocumentBytesNew(totalBytes)}. The batch limit is 200 MB."
                return@rememberLauncherForActivityResult
            }
            pendingUploads.clear()
            pendingUploads.addAll(selectedFiles)
            pendingPhotoFile?.delete()
            pendingPhotoFile = null
            pendingPhotoUri = null
            capturedPhotoUri = null
            pendingScanFile?.delete()
            pendingScanFile = null
            showAddDocuments = true
        }
    }

    val scannerOptions = remember {
        GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(false)
            .setPageLimit(MAX_DOCUMENT_BATCH_COUNT_NEW)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF,
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG
            )
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()
    }
    val scannerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        VaultExternalActivityState.documentPickerActive = false
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val pdfUri = scanResult?.pdf?.uri
            if (pdfUri != null) {
                val pageCount = scanResult.pdf?.pageCount ?: 1
                scope.launch(Dispatchers.IO) {
                    val timestamp = System.currentTimeMillis()
                    val fileName = "Scanned_Document_${timestamp}.pdf"
                    val directory = File(context.cacheDir, "documents").apply { mkdirs() }
                    val scannedFile = File(directory, fileName)
                    try {
                        val input = context.contentResolver.openInputStream(pdfUri)
                            ?: throw IllegalStateException("Unable to read the scanned PDF.")
                        input.use { source ->
                            scannedFile.outputStream().use { output -> source.copyTo(output) }
                        }
                        val sizeBytes = scannedFile.length()
                        withContext(Dispatchers.Main) {
                            if (sizeBytes in 1..MAX_DOCUMENT_FILE_BYTES_NEW) {
                                val cachedUri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    scannedFile
                                )
                                pendingScanFile?.delete()
                                pendingScanFile = scannedFile
                                pendingUploads.clear()
                                pendingUploads.add(
                                    PendingDocumentUploadV2New(
                                        uri = cachedUri,
                                        fileName = fileName,
                                        sizeBytes = sizeBytes,
                                        title = "Scanned Document ${timestamp}".take(50),
                                        notes = if (pageCount > 1) "${pageCount} pages scanned" else "",
                                        categoryId = folders.firstOrNull { it.id == currentFolderId }?.categoryId
                                            ?: if (category == "all") "other" else category,
                                        scope = folders.firstOrNull { it.id == currentFolderId }?.scope
                                            ?: if (visibility == "SHARED") "SHARED" else "PERSONAL",
                                        folderId = currentFolderId
                                    )
                                )
                                showAddDocuments = true
                            } else {
                                scannedFile.delete()
                                message = "The scanned PDF must be between 1 byte and 50 MB."
                            }
                        }
                    } catch (error: Exception) {
                        scannedFile.delete()
                        withContext(Dispatchers.Main) {
                            message = error.localizedMessage ?: "Unable to prepare the scanned PDF."
                        }
                    }
                }
            } else {
                message = "The scanner did not return a PDF. Please scan again."
            }
        } else if (result.resultCode != android.app.Activity.RESULT_CANCELED) {
            message = "Document scanning was not completed."
        }
    }

    val photoCaptureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        VaultExternalActivityState.documentPickerActive = false
        val photoFile = pendingPhotoFile
        val photoUri = pendingPhotoUri
        if (success && photoFile != null && photoUri != null && photoFile.exists() && photoFile.length() > 0L) {
            capturedPhotoUri = photoUri
            showPhotoPreview = true
        } else {
            photoFile?.delete()
            pendingPhotoFile = null
            pendingPhotoUri = null
            capturedPhotoUri = null
            showPhotoPreview = false
            // Returning from the camera without taking a photo is a normal cancellation.
            if (success) message = "The camera did not save a photo. Please try again."
        }
    }

    val replacementPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        VaultExternalActivityState.documentPickerActive = false
        if (uri != null) {
            // OpenDocument grants persistable read access for a replacement queued in the editor.
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val fileName = runCatching {
                repository.readDisplayName(context.contentResolver, uri)
            }.getOrDefault("document")
            val sizeBytes = repository.readSizeBytes(context.contentResolver, uri)
            when {
                sizeBytes !in 1..MAX_DOCUMENT_FILE_BYTES_NEW ->
                    message = "The replacement file must be between 1 byte and 50 MB."
                fileName.substringAfterLast('.', "").isBlank() ->
                    message = "Choose a file with a valid extension."
                else -> {
                    pendingReplacement = PendingDocumentReplacementV2New(uri, fileName, sizeBytes)
                    val derivedTitle = fileName.substringBeforeLast('.').trim().take(50)
                    if (derivedTitle.isNotBlank()) editTitle = derivedTitle
                }
            }
        } else {
            pendingReplacement = null
            replacementTarget = null
            editTitle = editingDocument?.title ?: editTitle
        }
    }

    fun launchPhotoCapture() {
        try {
            pendingPhotoFile?.delete()
            pendingPhotoFile = null
            pendingPhotoUri = null
            capturedPhotoUri = null
            showPhotoPreview = false
            val directory = File(context.cacheDir, "documents").apply { mkdirs() }
            val photoFile = File(directory, "Photo_${System.currentTimeMillis()}.jpg")
            val photoUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            pendingPhotoFile = photoFile
            pendingPhotoUri = photoUri
            VaultExternalActivityState.documentPickerActive = true
            photoCaptureLauncher.launch(photoUri)
        } catch (error: Exception) {
            VaultExternalActivityState.documentPickerActive = false
            message = error.localizedMessage ?: "Unable to open the camera."
        }
    }

    fun acceptCapturedPhoto() {
        val photoFile = pendingPhotoFile
        val photoUri = capturedPhotoUri
        if (photoFile == null || photoUri == null || !photoFile.exists()) {
            message = "The captured photo is no longer available. Please take it again."
            showPhotoPreview = false
            return
        }
        val sizeBytes = photoFile.length()
        if (sizeBytes !in 1..MAX_DOCUMENT_FILE_BYTES_NEW) {
            message = "The photo must be between 1 byte and 50 MB."
            return
        }
        val fileName = photoFile.name
        pendingUploads.clear()
        pendingUploads.add(
            PendingDocumentUploadV2New(
                uri = photoUri,
                fileName = fileName,
                sizeBytes = sizeBytes,
                title = fileName.substringBeforeLast('.').take(50),
                categoryId = folders.firstOrNull { it.id == currentFolderId }?.categoryId
                    ?: if (category == "all") "other" else category,
                scope = folders.firstOrNull { it.id == currentFolderId }?.scope
                    ?: if (visibility == "SHARED") "SHARED" else "PERSONAL",
                folderId = currentFolderId
            )
        )
        showPhotoPreview = false
        showAddDocuments = true
    }

    val active = documents.filter { !it.isDeleted }
    val dashboardScoped: (DocumentRecordV2) -> Boolean = { doc ->
        when (dashboardFilter) {
            "ONLY_ME" -> doc.scope != "SHARED" && doc.ownerUid == memberUid
            "SHARED" -> doc.scope == "SHARED" && doc.ownerUid == memberUid
            "SPOUSE" -> doc.scope == "SHARED" && doc.ownerUid != memberUid
            else -> true
        }
    }
    val deleted = documents.filter { it.isDeleted }
    val source = if (recycleBin) deleted else active
    val documentsBeforeFavouriteFilter = source
        .filter { recycleBin || dashboardScoped(it) }
        .filter { category == "all" || it.categoryId == category }
        .filter { it.folderId == currentFolderId }
        .filter {
            val q = search.trim().lowercase(Locale.ROOT)
            q.isEmpty() || if (searchFileNameOnly) {
                it.originalFileName.lowercase(Locale.ROOT).contains(q)
            } else {
                it.title.lowercase(Locale.ROOT).contains(q) ||
                    it.originalFileName.lowercase(Locale.ROOT).contains(q) ||
                    it.description.lowercase(Locale.ROOT).contains(q) ||
                    it.categoryId.replace('_', ' ').lowercase(Locale.ROOT).contains(q)
            }
        }
    val favouriteDocumentCount = documentsBeforeFavouriteFilter.count {
        !it.isDeleted && it.favouriteUids[memberUid] == true
    }
    val visible = documentsBeforeFavouriteFilter
        .filter { recycleBin || !showFavouritesOnly || it.favouriteUids[memberUid] == true }
.let { list ->
            when (sort) {
                DocumentSortV2New.NAME_ASC -> list.sortedBy { it.title.lowercase(Locale.ROOT) }
                DocumentSortV2New.NAME_DESC -> list.sortedByDescending { it.title.lowercase(Locale.ROOT) }
                DocumentSortV2New.NEWEST -> list.sortedByDescending { it.uploadedAt?.toDate()?.time ?: 0L }
                DocumentSortV2New.OLDEST -> list.sortedBy { it.uploadedAt?.toDate()?.time ?: 0L }
                DocumentSortV2New.LARGEST -> list.sortedByDescending { it.sizeBytes }
                DocumentSortV2New.SMALLEST -> list.sortedBy { it.sizeBytes }
            }
        }

    val allCategories = BuiltInDocumentCategoriesV2.all.map { it.id to it.name } + customCategories

    fun resetDownloadSpeedTracking() {
        downloadSpeedBytesPerSecond = 0L
        downloadLastSampleBytes = 0L
        downloadLastSampleTimeMs = System.currentTimeMillis()
    }

    fun updateDownloadProgress(transferred: Long, total: Long) {
        val safeTransferred = transferred.coerceAtLeast(0L)
        val now = System.currentTimeMillis()
        val elapsed = now - downloadLastSampleTimeMs
        if (downloadLastSampleTimeMs > 0L && elapsed >= 500L) {
            val bytesDelta = (safeTransferred - downloadLastSampleBytes).coerceAtLeast(0L)
            downloadSpeedBytesPerSecond = (bytesDelta * 1000L) / elapsed.coerceAtLeast(1L)
            downloadLastSampleBytes = safeTransferred
            downloadLastSampleTimeMs = now
        }
        downloadTransferredBytes = safeTransferred
        if (total > 0L) downloadTotalBytes = total
    }

    fun downloadDocument(doc: DocumentRecordV2) {
        activeDocumentTransferJob = scope.launch {
            busyDocument = true
            isDownloadingFile = true
            downloadingOperation = "DOWNLOAD"
            downloadingFileName = doc.originalFileName.ifBlank { doc.title }
            downloadingFileType = doc.originalFileName.substringAfterLast('.', "").takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)
                ?: when {
                    doc.contentType.contains("pdf", true) -> "PDF"
                    doc.contentType.startsWith("image/jpeg", true) -> "JPG"
                    doc.contentType.startsWith("image/png", true) -> "PNG"
                    doc.contentType.startsWith("image/", true) -> "IMAGE"
                    doc.contentType.contains("spreadsheet", true) || doc.contentType.contains("excel", true) -> "XLSX"
                    doc.contentType.contains("word", true) -> "DOCX"
                    else -> "DOCUMENT"
                }
            downloadTransferredBytes = 0L
            downloadTotalBytes = doc.sizeBytes.coerceAtLeast(0L)
            resetDownloadSpeedTracking()
            try {
                val file = repository.downloadToCache(context.cacheDir, vaultId, doc) { transferred, total ->
                    updateDownloadProgress(transferred, total)
                }
                isSavingDownloadedFile = true
                withContext<Unit>(Dispatchers.IO) {
                    saveDocumentToDownloadsNew(
                        context = context,
                        source = file,
                        displayName = doc.originalFileName.ifBlank { doc.title },
                        mimeType = doc.contentType
                    )
                }
                message = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    "Downloaded to Downloads/Personal Vault."
                } else {
                    "Downloaded to the app's Downloads folder."
                }
                selectedDocument = null
            } catch (error: CancellationException) {
                message = "Download cancelled."
            } catch (error: Exception) {
                message = error.localizedMessage ?: error.message ?: "Download failed."
            } finally {
                busyDocument = false
                isSavingDownloadedFile = false
                isDownloadingFile = false
                activeDocumentTransferJob = null
            }
        }
    }

    fun loadMoreDocuments() {
        if (loadingMoreDocuments) return
        scope.launch {
            loadingMoreDocuments = true
            try {
                if (sharedHasMore) {
                    val page = repository.sharedDocumentsPageQuery(vaultId, sharedLastDocument).get().await()
                    val updated = sharedPageDocuments.toMutableMap()
                    page.documents.forEach { doc ->
                        doc.data?.let { updated[doc.id] = DocumentRecordV2.fromSnapshot(doc.id, it) }
                    }
                    sharedPageDocuments = updated
                    documents = (updated.values + personalPageDocuments.values).distinctBy { it.id }
                    sharedLastDocument = page.documents.lastOrNull() ?: sharedLastDocument
                    sharedHasLoadedMore = true
                    sharedHasMore = page.documents.size.toLong() == DocumentRepositoryV2.DOCUMENT_PAGE_SIZE
                }
                if (personalHasMore) {
                    val page = repository.personalDocumentsPageQuery(vaultId, memberUid, personalLastDocument).get().await()
                    val updated = personalPageDocuments.toMutableMap()
                    page.documents.forEach { doc ->
                        doc.data?.let { updated[doc.id] = DocumentRecordV2.fromSnapshot(doc.id, it) }
                    }
                    personalPageDocuments = updated
                    documents = (sharedPageDocuments.values + updated.values).distinctBy { it.id }
                    personalLastDocument = page.documents.lastOrNull() ?: personalLastDocument
                    personalHasLoadedMore = true
                    personalHasMore = page.documents.size.toLong() == DocumentRepositoryV2.DOCUMENT_PAGE_SIZE
                }
                documents = (sharedPageDocuments.values + personalPageDocuments.values)
                    .distinctBy { it.id }
            } catch (error: Exception) {
                message = error.localizedMessage ?: error.message ?: "Unable to load more documents."
            } finally {
                loadingMoreDocuments = false
            }
        }
    }

    fun openDocument(doc: DocumentRecordV2) {
        if (doc.isDeleted) {
            selectedDocument = doc
            return
        }
        activeDocumentTransferJob = scope.launch {
            busyDocument = true
            isDownloadingFile = true
            downloadingOperation = "OPEN"
            downloadingFileName = doc.originalFileName.ifBlank { doc.title }
            downloadingFileType = doc.originalFileName.substringAfterLast('.', "").takeIf { it.isNotBlank() }?.uppercase(Locale.ROOT)
                ?: when {
                    doc.contentType.contains("pdf", true) -> "PDF"
                    doc.contentType.startsWith("image/jpeg", true) -> "JPG"
                    doc.contentType.startsWith("image/png", true) -> "PNG"
                    doc.contentType.startsWith("image/", true) -> "IMAGE"
                    doc.contentType.contains("spreadsheet", true) || doc.contentType.contains("excel", true) -> "XLSX"
                    doc.contentType.contains("word", true) -> "DOCX"
                    else -> "DOCUMENT"
                }
            downloadTransferredBytes = 0L
            downloadTotalBytes = doc.sizeBytes.coerceAtLeast(0L)
            resetDownloadSpeedTracking()
            try {
                val file = repository.downloadToCache(context.cacheDir, vaultId, doc) { transferred, total ->
                    updateDownloadProgress(transferred, total)
                }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val mimeType = doc.contentType.takeIf {
                    it.isNotBlank() && it != "application/octet-stream"
                } ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                    doc.originalFileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
                ) ?: "*/*"
                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mimeType)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    clipData = ClipData.newUri(context.contentResolver, doc.originalFileName, uri)
                }
                VaultExternalActivityState.documentViewerActive = true
                context.startActivity(Intent.createChooser(viewIntent, "Open document"))
            } catch (error: CancellationException) {
                message = "Download cancelled."
                VaultExternalActivityState.documentViewerActive = false
            } catch (error: Exception) {
                VaultExternalActivityState.documentViewerActive = false
                message = error.localizedMessage ?: error.message ?: "Unable to open document."
            } finally {
                busyDocument = false
                isDownloadingFile = false
                activeDocumentTransferJob = null
            }
        }
    }

    suspend fun renderPreviewPage(file: File, doc: DocumentRecordV2, pageIndex: Int): Pair<androidx.compose.ui.graphics.ImageBitmap, Int> =
        withContext(Dispatchers.IO) {
            if (doc.contentType.startsWith("image/")) {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeFile(file.absolutePath, bounds)
                val sampleSize = maxOf(                    1,
                    (bounds.outWidth / 1600).coerceAtLeast(1),
                    (bounds.outHeight / 2000).coerceAtLeast(1)
                )
                val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = BitmapFactory.decodeFile(file.absolutePath, options)
                    ?: throw IllegalStateException("This image cannot be previewed.")
                bitmap.asImageBitmap() to 1
            } else if (doc.contentType.contains("pdf", ignoreCase = true) ||
                doc.originalFileName.endsWith(".pdf", ignoreCase = true)
            ) {
                val descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
                PdfRenderer(descriptor).use { renderer ->
                    require(renderer.pageCount > 0) { "This PDF has no pages." }
                    val index = pageIndex.coerceIn(0, renderer.pageCount - 1)
                    renderer.openPage(index).use { page ->
                        val scale = (1400f / page.width).coerceAtMost(2f)
                        val bitmap = Bitmap.createBitmap(
                            (page.width * scale).toInt().coerceAtLeast(1),
                            (page.height * scale).toInt().coerceAtLeast(1),
                            Bitmap.Config.ARGB_8888
                        )
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmap.asImageBitmap() to renderer.pageCount
                    }
                }
            } else {
                throw IllegalArgumentException("Preview is available for PDF and image files. Use Open for this file type.")
            }
        }

    fun previewDocument(doc: DocumentRecordV2, pageIndex: Int = 0) {
        activeDocumentTransferJob = scope.launch {
            busyDocument = true
            val cachedPreview = previewFile?.takeIf { previewFileDocumentId == doc.id }
            isDownloadingFile = cachedPreview == null
            downloadingOperation = "PREVIEW"
            downloadingFileName = doc.originalFileName.ifBlank { doc.title }
            downloadTransferredBytes = 0L
            downloadTotalBytes = doc.sizeBytes.coerceAtLeast(0L)
            resetDownloadSpeedTracking()
            try {
                val file = cachedPreview
                    ?: repository.downloadToCache(context.cacheDir, vaultId, doc) { transferred, total ->
                    updateDownloadProgress(transferred, total)
                }
                val (bitmap, count) = renderPreviewPage(file, doc, pageIndex)
                previewFile = file
                previewFileDocumentId = doc.id
                previewBitmap = bitmap
                previewPageCount = count
                previewPageIndex = pageIndex.coerceIn(0, count - 1)
                previewTitle = doc.title.ifBlank { doc.originalFileName }
                showDocumentPreview = true
            } catch (error: CancellationException) {
                message = "Download cancelled."
            } catch (error: Exception) {
                message = error.localizedMessage ?: error.message ?: "Unable to preview this document."
            } finally {
                isDownloadingFile = false
                busyDocument = false
                activeDocumentTransferJob = null
            }
        }
    }

    fun shareDocument(doc: DocumentRecordV2) {
        activeDocumentTransferJob?.cancel()
        activeDocumentTransferJob = scope.launch {
            busyDocument = true
            isPreparingShare = true
            isDownloadingFile = true
            downloadingOperation = "SHARE"
            downloadingFileName = doc.title.ifBlank { doc.originalFileName }
            downloadingFileType = doc.contentType.substringAfterLast('/').uppercase(Locale.ROOT)
                .takeIf { it.isNotBlank() } ?: "DOCUMENT"
            downloadTransferredBytes = 0L
            downloadTotalBytes = doc.sizeBytes.coerceAtLeast(0L)
            resetDownloadSpeedTracking()
            try {
                val file = repository.downloadToCache(context.cacheDir, vaultId, doc) { transferred, total ->
                    updateDownloadProgress(transferred, total)
                }
                currentCoroutineContext().ensureActive()
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val mimeType = doc.contentType.takeIf {
                    it.isNotBlank() && it != "application/octet-stream"
                } ?: MimeTypeMap.getSingleton().getMimeTypeFromExtension(
                    doc.originalFileName.substringAfterLast('.', "").lowercase(Locale.ROOT)
                ) ?: "*/*"
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = mimeType
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newUri(context.contentResolver, doc.originalFileName, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                isDownloadingFile = false
                isPreparingShare = false
                context.startActivity(Intent.createChooser(sendIntent, "Share document"))
                selectedDocument = null
            } catch (error: CancellationException) {
                message = "Preparing document to share cancelled."
            } catch (error: Exception) {
                message = error.localizedMessage ?: error.message ?: "Unable to share document."
            } finally {
                busyDocument = false
                isDownloadingFile = false
                isPreparingShare = false
                activeDocumentTransferJob = null
            }
        }
    }

    fun toggleFavourite(doc: DocumentRecordV2) {
        scope.launch {
            try {
                val wasFavourite = doc.favouriteUids[memberUid] == true
                repository.setFavourite(vaultId, doc.id, memberUid, !wasFavourite)
                message = if (wasFavourite) "Removed from Favourites." else "Added to Favourites."
            } catch (error: Exception) {
                message = error.localizedMessage ?: "Unable to update Favourite."
            }
        }
    }

    fun toggleSelection(doc: DocumentRecordV2) {
        if (doc.id in selectedDocumentIds) selectedDocumentIds.remove(doc.id)
        else selectedDocumentIds.add(doc.id)
        if (selectedDocumentIds.isEmpty()) selectionMode = false
    }

    fun runBulkFavourite() {
        val targets = visible.filter { it.id in selectedDocumentIds }
        scope.launch {
            busyDocument = true
            var succeeded = 0
            try {
                targets.forEach { doc ->
                    repository.setFavourite(vaultId, doc.id, memberUid, doc.favouriteUids[memberUid] != true)
                    succeeded++
                }
                message = "$succeeded document(s) updated in Favourites."
            } catch (error: Exception) {
                message = "$succeeded updated. ${error.localizedMessage ?: "Some favourites could not be updated."}"
            } finally {
                selectedDocumentIds.clear()
                selectionMode = false
                busyDocument = false
            }
        }
    }

    fun runBulkPermanentDelete() {
        val targets = visible.filter {
            it.id in selectedDocumentIds && it.ownerUid == memberUid && it.scope != "SHARED"
        }
        val skipped = selectedDocumentIds.size - targets.size
        scope.launch {
            busyDocument = true
            isEmptyingRecycleBin = true
            recycleBinProgressTitle = "Deleting Documents"
            recycleBinMoveFileName = if (targets.size == 1) "Deleting document..." else "Deleting ${targets.size} selected documents..."
            var succeeded = 0
            try {
                targets.forEach { doc ->
                    repository.permanentlyDelete(vaultId, doc.id)
                    succeeded++
                }
                message = "$succeeded document(s) permanently deleted." +
                    if (skipped > 0) " $skipped skipped: only personal documents owned by you can be permanently deleted." else ""
            } catch (error: Exception) {
                message = "$succeeded deleted. ${error.localizedMessage ?: "Some documents could not be permanently deleted."}"
            } finally {
                selectedDocumentIds.clear()
                selectionMode = false
                isEmptyingRecycleBin = false
                recycleBinMoveFileName = ""
                busyDocument = false
            }
        }
    }

    fun runBulkRestore() {
        val targets = visible.filter {
            it.id in selectedDocumentIds && it.ownerUid == memberUid && it.scope != "SHARED"
        }
        val skipped = selectedDocumentIds.size - targets.size
        scope.launch {
            busyDocument = true
            isRestoringFromRecycleBin = true
            recycleBinProgressTitle = "Restoring documents"
            recycleBinMoveFileName = "Preparing to restore ${targets.size} documents"
            var succeeded = 0
            try {
                targets.forEach { doc ->
                    recycleBinMoveFileName = if (targets.size > 1) "Restoring ${succeeded + 1} of ${targets.size} documents" else doc.originalFileName.ifBlank { doc.title }
                    repository.restore(vaultId, doc.id)
                    succeeded++
                }
                message = "$succeeded document(s) restored." +
                    if (skipped > 0) " $skipped skipped: only the owner can restore a document." else ""
            } catch (error: Exception) {
                message = "$succeeded restored. ${error.localizedMessage ?: "Some documents could not be restored."}"
            } finally {
                selectedDocumentIds.clear()
                selectionMode = false
                isRestoringFromRecycleBin = false
                recycleBinMoveFileName = ""
                busyDocument = false
            }
        }
    }

    fun runBulkDelete() {
        val targets = visible.filter { it.id in selectedDocumentIds && it.ownerUid == memberUid }
        val skipped = selectedDocumentIds.size - targets.size
        scope.launch {
            busyDocument = true
            var succeeded = 0
            try {
                targets.forEach { doc ->
                    isMovingToRecycleBin = true
                    recycleBinMoveFileName = if (targets.size > 1) "Moving ${succeeded + 1} of ${targets.size} documents" else doc.originalFileName.ifBlank { doc.title }
                    repository.moveToRecycleBin(vaultId, doc)
                    succeeded++
                }
                message = "$succeeded document(s) moved to Recycle Bin." +
                    if (skipped > 0) " $skipped skipped: only the owner can delete a document." else ""
            } catch (error: Exception) {
                message = "$succeeded moved. ${error.localizedMessage ?: "Some documents could not be deleted."}"
            } finally {
                selectedDocumentIds.clear()
                selectionMode = false
                isMovingToRecycleBin = false
                recycleBinMoveFileName = ""
                busyDocument = false
            }
        }
    }

    // ───────── Redesign: navigation state helpers ─────────
    val isHome = !recycleBin && category == "all" && currentFolderId == null && !showAllDocuments
    val inCategory = !recycleBin && category != "all"
    val canGoBack = !isHome

    // Return to the default, unselected state whenever the Documents dashboard is shown.
    LaunchedEffect(isHome) {
        if (isHome) {
            selectedDocumentIds.clear()
            selectionMode = false
        }
    }

    fun goBack() {
        when {
            recycleBin -> {
                recycleBin = false
                category = "all"
                currentFolderId = null
                showAllDocuments = false
            }
            currentFolderId != null ->
                currentFolderId = folders.firstOrNull { it.id == currentFolderId }?.parentFolderId
            category != "all" -> {
                category = "all"
                dashboardFilter = "ALL"
            }
            showAllDocuments -> {
                showAllDocuments = false
                dashboardFilter = "ALL"
            }
        }
    }
    BackHandler(enabled = canGoBack) { goBack() }

    fun startCreateFolder() {
        newFolderName = ""
        createFolderError = null
        newFolderCategory = if (category == "all") "other" else category
        newFolderScope = currentFolderId?.let { id ->
            folders.firstOrNull { it.id == id }?.scope
        } ?: if (visibility == "SHARED") "SHARED" else "PERSONAL"
        showCreateFolder = true
    }

    val categoryTitle = allCategories.firstOrNull { it.first == category }?.second ?: "Documents"
    val childFolders = folders.filter {
        !recycleBin && it.parentFolderId == currentFolderId &&
            (visibility == "ALL" || it.scope == visibility)
    }.sortedBy { it.name.lowercase(Locale.ROOT) }
    val headerTitle = when {
        recycleBin -> "Recycle Bin"
        category != "all" -> categoryTitle
        showAllDocuments -> "All files"
        else -> "Documents"
    }
    val headerSubtitle = null
    val listState = rememberLazyListState()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    val menuBlurRadius by animateFloatAsState(
        targetValue = if (showAddOptions) 8f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "addMenuBackgroundBlur"
    )
    val menuScrimAlpha by animateFloatAsState(
        targetValue = if (showAddOptions) 0.22f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "addMenuBackgroundScrim"
    )
    LaunchedEffect(category, currentFolderId, showAllDocuments, recycleBin) { listState.scrollToItem(0) }
    val mutedColor = palette.muted

    Scaffold(
        // The parent dashboard Scaffold already applies system-bar insets.
        // Do not reserve the navigation-bar inset a second time here: that
        // creates the empty horizontal strip above the dashboard bottom bar.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = if (isDarkUi) Color(0xFF17121D) else MaterialTheme.colorScheme.background,
        topBar = {
            var menuExpanded by remember { mutableStateOf(false) }
            VaultCompactHeader(
                title = headerTitle,
                subtitle = headerSubtitle,
                onBack = if (canGoBack) ({ goBack() }) else null,
                titleIcon = if (headerTitle == "Documents") Icons.Outlined.Description else null,
                actions = {
                    if (recycleBin) {
                        IconButton(onClick = {
                            showRecycleBinSearch = !showRecycleBinSearch
                            if (!showRecycleBinSearch) search = ""
                        }) {
                            Icon(
                                if (showRecycleBinSearch) Icons.Outlined.Close else Icons.Outlined.Search,
                                contentDescription = if (showRecycleBinSearch) "Close Recycle Bin search" else "Search Recycle Bin"
                            )
                        }
                    } else {
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Outlined.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                modifier = Modifier.width(276.dp),
                                shape = RoundedCornerShape(22.dp),
                                containerColor = if (isDarkUi) Color(0xFF211B2B) else Color(0xFFFCF9FF),
                                tonalElevation = 8.dp,
                                shadowElevation = 12.dp
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = {
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text("Recycle Bin", fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isDarkUi) Color(0xFFF7F0FF) else Color(0xFF281638))
                                                Text("View and restore deleted documents", fontSize = 11.sp,
                                                    color = if (isDarkUi) Color(0xFFC6B5D8) else Color(0xFF756780),
                                                    maxLines = 1)
                                            }
                                        },
                                        leadingIcon = {
                                            Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                                .background(if (isDarkUi) Color(0xFF1D304B) else Color(0xFFE3F0FF)),
                                                contentAlignment = Alignment.Center) {
                                                Icon(Icons.Outlined.Delete, null,
                                                    tint = if (isDarkUi) Color(0xFF8EBEFF) else Color(0xFF2875D0),
                                                    modifier = Modifier.size(22.dp))
                                            }
                                        },
                                        trailingIcon = {
                                            Icon(Icons.Outlined.ChevronRight, null,
                                                tint = if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8))
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        onClick = {
                                            menuExpanded = false
                                            recycleBin = true
                                            category = "all"
                                            currentFolderId = null
                                            showAllDocuments = false
                                            visibility = "ALL"
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = {
                                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Text(
                                                    "Manage Categories",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = if (isDarkUi) Color(0xFFF7F0FF) else Color(0xFF281638)
                                                )
                                                Text(
                                                    "Rename or delete custom categories",
                                                    fontSize = 11.sp,
                                                    color = if (isDarkUi) Color(0xFFC6B5D8) else Color(0xFF756780),
                                                    maxLines = 1
                                                )
                                            }
                                        },
                                        leadingIcon = {
                                            Box(
                                                Modifier.size(40.dp).clip(RoundedCornerShape(12.dp))
                                                    .background(if (isDarkUi) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Outlined.GridView, null,
                                                    tint = if (isDarkUi) Color(0xFFF2A36B) else Color(0xFFEF7B35),
                                                    modifier = Modifier.size(22.dp))
                                            }
                                        },
                                        trailingIcon = {
                                            Icon(Icons.Outlined.ChevronRight, null,
                                                tint = if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8))
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                        onClick = {
                                            menuExpanded = false
                                            manageCategories = true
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
            if (!recycleBin) {
                                if (showAddOptions) {
                                            val uploadTint = Color(0xFF9B45D5)
                                            val folderTint = Color(0xFF3478D4)
                                            val scanTint = Color(0xFF269B62)
                                            val cameraTint = Color(0xFFD58A2B)
                                            val pillColor = if (isDarkUi) Color(0xFF30243D) else Color(0xFFEFE6F8)
                                            val pillBorder = if (isDarkUi) Color(0xFFD3A0FF) else Color(0xFF7136B8)
                                            val pillTextColor = if (isDarkUi) Color(0xFFF7F0FF) else Color(0xFF3B2452)
                
                                            // Fan geometry (dp), measured from the Close button centre.
                                            val fanRadius = 195f
                                            val closeSize = 60f
                                            val actionSize = 52f
                
                                            Box(
                                                modifier = Modifier
                                                    .width(380.dp)
                                                    .height(260.dp)
                                            ) {
                                                @Composable
                                                fun FanAction(
                                                    title: String,
                                                    tint: Color,
                                                    icon: ImageVector,
                                                    angleDeg: Float,
                                                    modifier: Modifier = Modifier,
                                                    onClick: () -> Unit
                                                ) {
                                                    val rad = Math.toRadians(angleDeg.toDouble())
                                                    val dx = (fanRadius * cos(rad)).toFloat()
                                                    val dy = (-fanRadius * sin(rad)).toFloat()
                                                    val offsetX = dx + (actionSize - closeSize) / 2f
                                                    val offsetY = dy + (actionSize - closeSize) / 2f
                
                                                    Row(
                                                        modifier = modifier
                                                            .offset(x = offsetX.dp, y = offsetY.dp)
                                                            .clip(RoundedCornerShape(26.dp))
                                                            .clickable(onClick = onClick),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Surface(
                                                            modifier = Modifier
                                                                .height(30.dp)
                                                                .border(
                                                                    width = 1.dp,
                                                                    color = pillBorder.copy(alpha = 0.85f),
                                                                    shape = RoundedCornerShape(16.dp)
                                                                ),
                                                            shape = RoundedCornerShape(16.dp),
                                                            color = pillColor
                                                        ) {
                                                            Box(
                                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                                contentAlignment = Alignment.Center
                                                            ) {
                                                                Text(
                                                                    title,
                                                                    color = pillTextColor,
                                                                    fontSize = 13.sp,
                                                                    fontWeight = FontWeight.Bold,
                                                                    maxLines = 1,
                                                                    softWrap = false
                                                                )
                                                            }
                                                        }
                                                        Surface(
                                                            modifier = Modifier.size(actionSize.dp),
                                                            shape = CircleShape,
                                                            color = tint,
                                                            contentColor = Color.White,
                                                            shadowElevation = 5.dp
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    icon,
                                                                    contentDescription = title,
                                                                    modifier = Modifier.size(27.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                
                                                FanAction(
                                                    "Upload Files", uploadTint, Icons.Outlined.Description, 112.5f,
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                ) {
                                                    showAddOptions = false
                                                    VaultExternalActivityState.documentPickerActive = true
                                                    picker.launch(arrayOf("*/*"))
                                                }
                                                FanAction(
                                                    "Create Folder", folderTint, Icons.Outlined.FolderOpen, 135f,
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                ) {
                                                    showAddOptions = false
                                                    startCreateFolder()
                                                }
                                                FanAction(
                                                    "Scan Document", scanTint, Icons.Outlined.DocumentScanner, 157.5f,
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                ) {
                                                    showAddOptions = false
                                                    val activity = context as? Activity
                                                    if (activity == null) {
                                                        message = "Unable to open the document scanner from this screen."
                                                    } else {
                                                        VaultExternalActivityState.documentPickerActive = true
                                                        GmsDocumentScanning.getClient(scannerOptions)
                                                            .getStartScanIntent(activity)
                                                            .addOnSuccessListener { intentSender ->
                                                                scannerLauncher.launch(
                                                                    IntentSenderRequest.Builder(intentSender).build()
                                                                )
                                                            }
                                                            .addOnFailureListener { error ->
                                                                VaultExternalActivityState.documentPickerActive = false
                                                                message = error.localizedMessage
                                                                    ?: "Unable to start document scanning. Check Google Play services and try again."
                                                            }
                                                    }
                                                }
                                                FanAction(
                                                    "Take Photo", cameraTint, Icons.Outlined.PhotoCamera, 180f,
                                                    modifier = Modifier.align(Alignment.BottomEnd)
                                                ) {
                                                    showAddOptions = false
                                                    launchPhotoCapture()
                                                }
                
                                                FloatingActionButton(
                                                    onClick = { showAddOptions = false },
                                                    modifier = Modifier.align(Alignment.BottomEnd).size(closeSize.dp),
                                                    containerColor = documentAccent,
                                                    contentColor = palette.onAccent,
                                                    shape = CircleShape
                                                ) {
                                                    Icon(Icons.Outlined.Close, contentDescription = "Close add actions")
                                                }
                                            }
                                } else {
                                    ExtendedFloatingActionButton(
                                        onClick = { showAddOptions = true },
                                        expanded = fabExpanded,
                                        icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                                        text = { Text("Add") },
                                        containerColor = documentAccent,
                                        contentColor = palette.onAccent,
                                        shape = RoundedCornerShape(18.dp)
                                    )
                                }
            }
        },
    ) { padding ->
        Box(
            Modifier
                .fillMaxSize()
                .background(if (isDarkUi) Color(0xFF17121D) else MaterialTheme.colorScheme.background)
        ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                // Paint an opaque surface into the same layer that receives the blur.
                // Without this, RenderEffect can expose transparent/black pixels at
                // the LazyColumn's lower edge while the add-action menu is expanded.
                .background(if (isDarkUi) Color(0xFF17121D) else MaterialTheme.colorScheme.background)
                .graphicsLayer {
                    renderEffect = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && menuBlurRadius > 0.1f) {
                        PlatformRenderEffect.createBlurEffect(
                            menuBlurRadius,
                            menuBlurRadius,
                            Shader.TileMode.CLAMP
                        ).asComposeRenderEffect()
                    } else {
                        null
                    }
                },
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Keep the foreground upload status visible in both the Documents dashboard
            // and Add Documents while the background upload service is running.
            if (uploading) {
                item(key = "uploading") {
                    Card(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showUploadDetailsDialog = true },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.container)
                    ) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(message, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            LinearProgressIndicator(progress = { progress }, Modifier.fillMaxWidth(), color = documentAccent)
                        }
                    }
                }
            }

            // Unified Documents Overview: scope filters and live statistics.
            if (isHome) {
                item(key = "documents_overview") {
                    val dashboardOverviewDocs = if (recycleBin) deleted else active.filter(dashboardScoped)

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDarkUi) Color(0xFF17121D) else palette.surface
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isDarkUi) Color(0xFF40334F) else documentAccent.copy(alpha = 0.28f)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Keep dashboard totals stable while the selected card filters the document list.
                            val activeDashboardDocs = active
                            val personalCount = activeDashboardDocs.count { it.scope != "SHARED" && it.ownerUid == memberUid }
                            val sharedCount = activeDashboardDocs.count { it.scope == "SHARED" && it.ownerUid == memberUid }
                            val spouseCount = activeDashboardDocs.count { it.scope == "SHARED" && it.ownerUid != memberUid }
                            val storageLabel = formatDashboardStorageV2New(activeDashboardDocs.sumOf { it.sizeBytes })
                            val filters = listOf(
                                Triple("ALL", "All", Icons.Outlined.SelectAll),
                                Triple("ONLY_ME", "Only Me", Icons.Outlined.Person),
                                Triple("SHARED", "Shared", Icons.Outlined.People),
                                Triple("SPOUSE", "Spouse", Icons.Outlined.FavoriteBorder)
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                filters.forEach { (value, label, icon) ->
                                    val selected = !recycleBin && dashboardFilter == value
                                    val tileBackground = when (value) {
                                        "ALL" -> if (isDarkUi) Color(0xFF302344) else Color(0xFFF0E5FF)
                                        "ONLY_ME" -> if (isDarkUi) Color(0xFF1D3A2C) else Color(0xFFE7F7E9)
                                        "SHARED" -> if (isDarkUi) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
                                        "SPOUSE" -> if (isDarkUi) Color(0xFF402033) else Color(0xFFFCE8F5)
                                        else -> if (isDarkUi) Color(0xFF1D304B) else Color(0xFFE3F0FF)
                                    }
                                    val tileAccent = when (value) {
                                        "ALL" -> if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8)
                                        "ONLY_ME" -> if (isDarkUi) Color(0xFF83D7A1) else Color(0xFF269B52)
                                        "SHARED" -> if (isDarkUi) Color(0xFFF2A36B) else Color(0xFFEF7B35)
                                        "SPOUSE" -> if (isDarkUi) Color(0xFFF19BC4) else Color(0xFFD63384)
                                        else -> if (isDarkUi) Color(0xFF8EBEFF) else Color(0xFF2875D0)
                                    }
                                    val count = when (value) {
                                        "ALL" -> activeDashboardDocs.size
                                        "ONLY_ME" -> personalCount
                                        "SHARED" -> sharedCount
                                        else -> spouseCount
                                    }
                                    Surface(
                                        modifier = Modifier.weight(1f)
                                            .height(92.dp)
                                            .clip(RoundedCornerShape(23.dp))
                                            .clickable(
                                                indication = ripple(bounded = true, color = tileAccent),
                                                interactionSource = remember { MutableInteractionSource() }
                                            ) {
                                                recycleBin = false
                                                dashboardFilter = value
                                                visibility = "ALL"
                                                category = "all"
                                                currentFolderId = null
                                                showAllDocuments = false
                                            },
                                        shape = RoundedCornerShape(23.dp),
                                        color = tileBackground,
                                        border = androidx.compose.foundation.BorderStroke(
                                            if (selected) 2.dp else 1.dp,
                                            if (selected) tileAccent else tileAccent.copy(alpha = 0.24f)
                                        ),
                                        shadowElevation = if (selected) 3.dp else 0.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterVertically)
                                        ) {
                                            Icon(icon, contentDescription = null, tint = tileAccent,
                                                modifier = Modifier.size(25.dp))
                                            Text(label,
                                                color = if (isDarkUi) Color(0xFFF4EFFA) else Color(0xFF211536),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1, softWrap = false)
                                            Text(
                                                "$count ${if (count == 1) "File" else "Files"}",
                                                color = if (isDarkUi) Color(0xFFF4EFFA).copy(alpha = 0.82f)
                                                    else Color(0xFF211536).copy(alpha = 0.78f),
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isDarkUi) Color(0xFF292033) else Color(0xFFF0E9FA))
                                    .border(
                                        1.dp,
                                        if (isDarkUi) Color(0xFF51415F) else Color(0xFFDCCEF0),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Outlined.Storage, contentDescription = null,
                                    tint = if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8),
                                    modifier = Modifier.size(21.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Storage Used",
                                    modifier = Modifier.weight(1f),
                                    color = if (isDarkUi) Color(0xFFF4EFFA) else Color(0xFF211536),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Medium)
                                Text(storageLabel,
                                    color = if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (!recycleBin) {

                item(key = "ownership_filters") {
                    val filters = listOf(
                        Triple("ALL", "All", Icons.Outlined.SelectAll),
                        Triple("ONLY_ME", "Only Me", Icons.Outlined.Person),
                        Triple("SHARED", "Shared", Icons.Outlined.People),
                        Triple("SPOUSE", "Spouse", Icons.Outlined.FavoriteBorder)
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        filters.forEach { (value, label, icon) ->
                            val selected = dashboardFilter == value
                            val tileBackground = when (value) {
                                "ALL" -> if (isDarkUi) Color(0xFF302344) else Color(0xFFF0E5FF)
                                "ONLY_ME" -> if (isDarkUi) Color(0xFF1D3A2C) else Color(0xFFE7F7E9)
                                "SHARED" -> if (isDarkUi) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
                                "SPOUSE" -> if (isDarkUi) Color(0xFF402033) else Color(0xFFFCE8F5)
                                else -> if (isDarkUi) Color(0xFF1D304B) else Color(0xFFE3F0FF)
                            }
                            val tileAccent = when (value) {
                                "ALL" -> if (isDarkUi) Color(0xFFCBA6FF) else Color(0xFF7136B8)
                                "ONLY_ME" -> if (isDarkUi) Color(0xFF83D7A1) else Color(0xFF269B52)
                                "SHARED" -> if (isDarkUi) Color(0xFFF2A36B) else Color(0xFFEF7B35)
                                "SPOUSE" -> if (isDarkUi) Color(0xFFF19BC4) else Color(0xFFD63384)
                                else -> if (isDarkUi) Color(0xFF8EBEFF) else Color(0xFF2875D0)
                            }
                            Surface(
                                modifier = Modifier.weight(1f).height(72.dp).clip(RoundedCornerShape(16.dp)).clickable(
                                    indication = ripple(bounded = true, color = tileAccent),
                                    interactionSource = remember { MutableInteractionSource() }
                                ) {
                                    recycleBin = false
                                    dashboardFilter = value
                                    visibility = "ALL"
                                    selectionMode = false; selectedDocumentIds.clear()
                                },
                                shape = RoundedCornerShape(16.dp), color = tileBackground,
                                border = androidx.compose.foundation.BorderStroke(if (selected) 2.dp else 1.dp, if (selected) tileAccent else tileAccent.copy(alpha = 0.18f)),
                                shadowElevation = if (selected) 3.dp else 0.dp
                            ) {
                                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(icon, null, tint = tileAccent, modifier = Modifier.size(23.dp))
                                    Text(label, color = if (isDarkUi) Color.White else Color(0xFF211536), style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
            if (showDocumentSearch && !recycleBin) item(key = "search_spacing") { Spacer(Modifier.height(12.dp)) }
            if (showDocumentSearch && !recycleBin) item(key = "search") {
                TextField(
                    value = search,
                    onValueChange = { search = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("Search documents") },
                    leadingIcon = { Icon(Icons.Outlined.Search, null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { advancedSearchExpanded = !advancedSearchExpanded }) { Icon(Icons.Outlined.Tune, "Advanced search") }
                            if (search.isNotEmpty()) IconButton(onClick = { search = "" }) { Icon(Icons.Outlined.Close, "Clear search") }
                        }
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = palette.surface, unfocusedContainerColor = palette.surface,
                        focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                        disabledIndicatorColor = Color.Transparent, errorIndicatorColor = Color.Transparent
                    )
                )
            }
            if (advancedSearchExpanded && showDocumentSearch && !recycleBin) {
                item(key = "advanced_search_options") {
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = palette.surface)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Advanced Search", fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = searchFileNameOnly, onCheckedChange = { searchFileNameOnly = it })
                                Text("Search filename only", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("Search matches title, filename, notes and category.", color = palette.muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
            if (!documentsLoaded) {
                item(key = "documents_initial_loading") {
                    Card(
                        Modifier.fillMaxWidth().padding(top = 36.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = palette.surface)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = documentAccent)
                            Text("Loading documents…", fontWeight = FontWeight.SemiBold)
                            Text("Your personal and shared files will appear here.",
                                color = palette.muted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else if (isHome) {
                // ── Home: summary, recent documents and categories ──
                val recent = active.filter(dashboardScoped)
                    .sortedByDescending { it.uploadedAt?.toDate()?.time ?: 0L }.take(5)
                item(key = "cat_header") {
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "Categories",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(
                            onClick = {
                                newCategory = ""
                                categoryCreateError = null
                                categoryDialog = true
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Category", color = documentAccent)
                        }
                    }
                }
                items(allCategories.chunked(2)) { categoryRow ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        categoryRow.forEach { (id, name) ->
                            val count = active.count {
                                it.categoryId == id && dashboardScoped(it)
                            }
                            val (tileBg, tileFg) = categoryStyleV2New(id, isDarkUi)
                            CategoryCardV2New(
                                name = name,
                                icon = categoryIconV2New(id),
                                count = count,
                                folderCount = folders.count { it.categoryId == id },
                                tileBg = tileBg,
                                tileFg = tileFg,
                                palette = palette,
                                modifier = Modifier.weight(1f),
                                onClick = {
                                    category = id
                                    currentFolderId = null
                                    showAllDocuments = false
                                }
                            )
                        }
                        if (categoryRow.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
                item(key = "recent_header") {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = { showAllDocuments = true }) { Text("See all", color = documentAccent) }
                    }
                }
                if (recent.isEmpty()) {
                    item(key = "recent_empty") {
                        EmptyStateV2New(
                            palette,
                            "No documents yet",
                            "Upload documents, scan a paper or capture a photo to get started.",
                            actionLabel = "Add Documents",
                            onAction = { showAddOptions = true }
                        )
                    }
                } else {
                    items(recent, key = { "recent-${it.id}" }) { doc ->
                        DocumentRowV2New(
                            doc, false, memberUid,
                            onClick = { openDocument(doc) },
                            onMore = { selectedDocument = doc },
                            categoryLabel = allCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "Other"
                        )
                    }
                }
            } else {
                // ── Category / folder / all / recycle bin ──
                if (recycleBin) {
                    item(key = "recycle_bin_overview") {
                        // Keep the overview statistics in sync with the exact list shown below.
                        val recycleBinItems = visible
                        val totalBytes = recycleBinItems.sumOf { it.sizeBytes }
                        val recycleStorageLabel = when {
                            totalBytes < 1024L -> "$totalBytes B"
                            totalBytes < 1024L * 1024L ->
                                String.format(Locale.US, "%.2f KB", totalBytes / 1024.0)
                            totalBytes < 1024L * 1024L * 1024L ->
                                String.format(Locale.US, "%.2f MB", totalBytes / (1024.0 * 1024.0))
                            else ->
                                String.format(Locale.US, "%.2f GB", totalBytes / (1024.0 * 1024.0 * 1024.0))
                        }
                        val overviewSurface = if (isDarkUi) Color(0xFF21152B) else Color(0xFFF8F2FF)
                        val statSurface = if (isDarkUi) Color(0xFF34213F) else Color(0xFFEFE3FA)
                        val overviewAccent = if (isDarkUi) Color(0xFFD59AFF) else Color(0xFF7835B5)
                        val backWaveColor = if (isDarkUi) Color(0xFF633184) else Color(0xFFD9B9F0)
                        val frontWaveColor = if (isDarkUi) Color(0xFF9A49C5) else Color(0xFFE9D2FA)

                        Column(
                            Modifier.fillMaxWidth().padding(top = 6.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(overviewSurface)
                                .border(1.dp, overviewAccent.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                                .drawBehind {
                                    val width = size.width
                                    val height = size.height
                                    val backWave = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height - 10.dp.toPx())
                                        cubicTo(width * 0.18f, height - 14.dp.toPx(),
                                            width * 0.34f, height - 1.dp.toPx(),
                                            width * 0.56f, height - 7.dp.toPx())
                                        cubicTo(width * 0.76f, height - 12.dp.toPx(),
                                            width * 0.88f, height - 14.dp.toPx(),
                                            width, height - 9.dp.toPx())
                                        lineTo(width, height)
                                        lineTo(0f, height)
                                        close()
                                    }
                                    drawPath(backWave, backWaveColor)
                                    val frontWave = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height - 5.dp.toPx())
                                        cubicTo(width * 0.20f, height - 9.dp.toPx(),
                                            width * 0.38f, height - 1.dp.toPx(),
                                            width * 0.57f, height - 5.dp.toPx())
                                        cubicTo(width * 0.78f, height - 8.dp.toPx(),
                                            width * 0.90f, height - 10.dp.toPx(),
                                            width, height - 5.dp.toPx())
                                        lineTo(width, height)
                                        lineTo(0f, height)
                                        close()
                                    }
                                    drawPath(frontWave, frontWaveColor)
                                }
                                .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 34.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                @Composable
                                fun RecycleStat(
                                    icon: ImageVector,
                                    value: String,
                                    label: String
                                ) {
                                    Row(
                                        Modifier.weight(1f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .background(statSurface)
                                            .border(1.dp, overviewAccent.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
                                            .padding(horizontal = 8.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                                    ) {
                                        Box(
                                            Modifier.size(38.dp).clip(CircleShape)
                                                .background(overviewAccent.copy(alpha = 0.16f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(icon, null, tint = overviewAccent, modifier = Modifier.size(22.dp))
                                        }
                                        Column(
                                            Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            val valueFontSize = when {
                                                value.length >= 10 -> 13.sp
                                                value.length >= 8 -> 14.sp
                                                value.length >= 6 -> 16.sp
                                                else -> 20.sp
                                            }
                                            Text(
                                                value,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    fontSize = valueFontSize,
                                                    lineHeight = (valueFontSize.value * 1.15f).sp
                                                ),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Clip
                                            )
                                            Text(
                                                label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.muted,
                                                maxLines = 2,
                                                softWrap = true,
                                                overflow = TextOverflow.Clip
                                            )
                                        }
                                    }
                                }
                                RecycleStat(Icons.Outlined.Description, recycleBinItems.size.toString(), "Deleted items")
                                RecycleStat(Icons.Outlined.Storage, recycleStorageLabel, "Storage used")
                            }

                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = overviewAccent,
                                    modifier = Modifier.size(30.dp)
                                )
                                Box(
                                    Modifier.width(2.dp).height(48.dp)
                                        .background(overviewAccent.copy(alpha = 0.65f))
                                )
                                Text(
                                    "Items are automatically and permanently deleted 30 days after they were moved here.",
                                    Modifier.weight(1f),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
                if (recycleBin) {
                    item(key = "empty_recycle_bin") {
                        OutlinedButton(
                            onClick = { showEmptyRecycleBinConfirm = true },
                            enabled = !busyDocument,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Empty Recycle Bin")
                        }
                    }
                    if (showRecycleBinSearch) item(key = "recycle_bin_search") {
                        TextField(
                            value = search,
                            onValueChange = { search = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("Search deleted files") },
                            leadingIcon = { Icon(Icons.Outlined.Search, null) },
                            trailingIcon = {
                                if (search.isNotEmpty()) {
                                    IconButton(onClick = { search = "" }) {
                                        Icon(Icons.Outlined.Close, "Clear search")
                                    }
                                }
                            },
                            shape = RoundedCornerShape(28.dp),
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = palette.surface,
                                unfocusedContainerColor = palette.surface,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                errorIndicatorColor = Color.Transparent
                            )
                        )
                    }
                }
                if (inCategory && !recycleBin) {
                    val folderPath = mutableListOf<DocumentFolderV2>()
                    var folderCursor = currentFolderId
                    val visitedFolderIds = mutableSetOf<String>()
                    while (folderCursor != null && visitedFolderIds.add(folderCursor)) {
                        val pathFolder = folders.firstOrNull { it.id == folderCursor } ?: break
                        folderPath.add(0, pathFolder)
                        folderCursor = pathFolder.parentFolderId
                    }
                    if (folderPath.isNotEmpty()) {
                        item(key = "breadcrumbs") {
                            Row(
                                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                TextButton(
                                    onClick = { currentFolderId = null },
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) { Text(categoryTitle, color = documentAccent) }
                                folderPath.forEach { crumb ->
                                    Text("›", color = mutedColor)
                                    TextButton(
                                        onClick = { currentFolderId = crumb.id },
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            crumb.name,
                                            color = if (crumb.id == currentFolderId) documentAccent
                                            else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (childFolders.isNotEmpty()) item(key = "folders_header") {
                        Text(
                            "Folders",
                            Modifier.padding(top = 4.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val folderSlots = childFolders
                    items(folderSlots.chunked(2)) { slotRow ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            slotRow.forEach { folder ->
                                FolderCardV2New(
                                        folder = folder,
                                        palette = palette,
                                        fileCount = active.count { it.folderId == folder.id },
                                        subfolderCount = folders.count { it.parentFolderId == folder.id },
                                        modifier = Modifier.weight(1f),
                                        onOpen = { currentFolderId = folder.id },
                                        onMore = { selectedFolder = folder; showFolderActions = true }
                                    )
                            }
                            repeat(2 - slotRow.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }

                item(key = "files_header") {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            if (!recycleBin) Text(
                                if (category == "all") "All files" else "Files",
                                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold
                            )
                            Text("${visible.size} ${if (recycleBin) "items" else "files"}",
                                color = mutedColor, style = MaterialTheme.typography.bodySmall)
                        }
                        Box {
                            TextButton(onClick = { sortMenu = true }) {
                                Text(sortLabelV2New(sort), color = documentAccent)
                                Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Show sorting options", tint = documentAccent)
                            }
                            DropdownMenu(expanded = sortMenu, onDismissRequest = { sortMenu = false }) {
                                DocumentSortV2New.values().forEach { value ->
                                    DropdownMenuItem(
                                        text = { Text(sortLabelV2New(value)) },
                                        onClick = { sort = value; sortMenu = false }
                                    )
                                }
                            }
                        }

                        IconButton(onClick = { grid = !grid }) {
                            Icon(if (grid) Icons.Outlined.List else Icons.Outlined.GridView, "Toggle view")
                        }
                    }
                }
                if (selectionMode) {
                    item(key = "bulk_actions") {
                        Card(
                            Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = palette.container)
                        ) {
                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("${selectedDocumentIds.size} selected", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    if (recycleBin) {
                                        TextButton(onClick = {
                                            selectionMode = false
                                            selectedDocumentIds.clear()
                                        }) { Text("Done") }
                                    }
                                    TextButton(onClick = {
                                        if (selectedDocumentIds.size == visible.size) selectedDocumentIds.clear()
                                        else {
                                            selectedDocumentIds.clear()
                                            selectedDocumentIds.addAll(visible.map { it.id })
                                        }
                                    }) { Text(if (selectedDocumentIds.size == visible.size) "Clear" else "Select all") }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!recycleBin) {
                                        OutlinedButton(
                                            onClick = { runBulkFavourite() },
                                            enabled = selectedDocumentIds.isNotEmpty() && !busyDocument,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Outlined.Favorite, null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Favourite")
                                        }
                                    }
                                    if (!recycleBin && visible.any { it.id in selectedDocumentIds && it.ownerUid == memberUid }) {
                                        Button(
                                            onClick = { runBulkDelete() },
                                            enabled = selectedDocumentIds.isNotEmpty() && !busyDocument,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                        ) {
                                            Icon(Icons.Outlined.Delete, null)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Delete")
                                        }
                                    }
                                }
                                if (recycleBin && visible.any {
                                    it.id in selectedDocumentIds && it.ownerUid == memberUid && it.scope != "SHARED"
                                }) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = { runBulkRestore() },
                                            enabled = selectedDocumentIds.isNotEmpty() && !busyDocument,
                                            modifier = Modifier.weight(1f).heightIn(min = 58.dp)
                                        ) {
                                            Icon(Icons.Outlined.Restore, null)
                                            Spacer(Modifier.width(7.dp))
                                            Text("Restore", fontWeight = FontWeight.Bold)
                                        }
                                        Button(
                                            onClick = { showBulkPermanentDeleteConfirm = true },
                                            enabled = selectedDocumentIds.isNotEmpty() && !busyDocument,
                                            modifier = Modifier.weight(1.35f).heightIn(min = 58.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (isDarkUi) Color(0xFF5B203B) else Color(0xFFFFE3EA),
                                                contentColor = if (isDarkUi) Color(0xFFFF9BB2) else Color(0xFFB42345)
                                            )
                                        ) {
                                            Icon(Icons.Outlined.DeleteForever, null)
                                            Spacer(Modifier.width(7.dp))
                                            Text("Delete Permanently", fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (!recycleBin) item(key = "favourites_filter") {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        FilterChip(
                            selected = showFavouritesOnly,
                            onClick = { showFavouritesOnly = !showFavouritesOnly },
                            label = { Text("Favourites ($favouriteDocumentCount)") },
                            leadingIcon = { Icon(Icons.Outlined.Favorite, null, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
                if (visible.isEmpty()) {
                    item(key = "empty") {
                        EmptyStateV2New(
                            palette,
                            if (recycleBin) {
                                if (currentFolderId == null) "No deleted files" else "No deleted files in this folder"
                            } else if (search.isNotBlank()) "No matching documents" else "No documents found",
                            if (recycleBin) "Deleted files will appear here."
                            else if (search.isNotBlank()) "Try another name or clear your search."
                            else "Upload a file to get started.",
                            actionLabel = when {
                                recycleBin -> null
                                search.isNotBlank() -> "Clear Search"
                                else -> "Add Documents"
                            },
                            onAction = {
                                if (search.isNotBlank()) search = "" else showAddOptions = true
                            }
                        )
                    }
                } else if (grid) {
                    items(visible.chunked(2)) { pair ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            pair.forEach { doc ->
                                Box(Modifier.weight(1f)) {
                                    DocumentSlideFadeIn(itemKey = doc.id) {
                                        DocumentGridCardV2New(
                                            doc, recycleBin, memberUid, Modifier.fillMaxWidth(),
                                            onClick = {
                                                if (selectionMode) toggleSelection(doc)
                                                else if (recycleBin) selectedDocument = doc else openDocument(doc)
                                            },
                                            onLongClick = {
                                                if (!selectionMode) selectionMode = true
                                                toggleSelection(doc)
                                            },
                                            onMore = { selectedDocument = doc },
                                            selectionMode = selectionMode,
                                            selected = doc.id in selectedDocumentIds
                                        )
                                    }
                                }
                            }
                            repeat(2 - pair.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else {
                    items(visible, key = { it.id }) { doc ->
                        DocumentSlideFadeIn(itemKey = doc.id) {
                            DocumentRowV2New(
                                doc, recycleBin, memberUid,
                                onClick = {
                                    if (selectionMode) toggleSelection(doc)
                                    else if (recycleBin) selectedDocument = doc else openDocument(doc)
                                },
                                onLongClick = {
                                    if (!selectionMode) selectionMode = true
                                    toggleSelection(doc)
                                },
                                onMore = { selectedDocument = doc },
                                selectionMode = selectionMode,
                                selected = doc.id in selectedDocumentIds,
                                categoryLabel = allCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "Other"
                            )
                        }
                    }
                }
                if (sharedHasMore || personalHasMore) {
                    item(key = "load_more_documents") {
                        OutlinedButton(
                            onClick = { loadMoreDocuments() },
                            enabled = !loadingMoreDocuments,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                        ) {
                            if (loadingMoreDocuments) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(8.dp))
                                Text("Loading…")
                            } else {
                                Text("Load More Documents")
                            }
                        }
                    }
                }

            }
        }
        if (menuScrimAlpha > 0f) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = menuScrimAlpha))
                    // Consume all pointer changes while the menu is expanded so
                    // blurred documents cannot be tapped, selected, or scrolled.
                    .pointerInput(showAddOptions) {
                        awaitPointerEventScope {
                            while (showAddOptions) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
            )
        }
        }
    }

    if (showPhotoPreview) {
        val photoUri = capturedPhotoUri
        val previewBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
            initialValue = null,
            key1 = photoUri
        ) {
            value = withContext(Dispatchers.IO) {
                photoUri?.let { uri ->
                    runCatching {
                        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, bounds)
                        }
                        var sampleSize = 1
                        while (bounds.outWidth / sampleSize > 1200 ||
                            bounds.outHeight / sampleSize > 1200
                        ) {
                            sampleSize *= 2
                        }
                        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                        context.contentResolver.openInputStream(uri)?.use { stream ->
                            BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                        }
                    }.getOrNull()
                }
            }
        }
        AlertDialog(
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            onDismissRequest = {
                if (!uploading) {
                    showPhotoPreview = false
                    pendingPhotoFile?.delete()
                    pendingPhotoFile = null
                    pendingPhotoUri = null
                    capturedPhotoUri = null
                    pendingScanFile?.delete()
                    pendingScanFile = null
                }
            },
            title = { Text("Photo Preview", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (previewBitmap != null) {
                        Image(
                            bitmap = previewBitmap!!,
                            contentDescription = "Captured document photo",
                            modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp),
                            contentScale = ContentScale.Fit
                        )
                    } else {
                        Box(
                            Modifier.fillMaxWidth().height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    Text(
                        pendingPhotoFile?.name ?: "Captured photo",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        "Review the photo before adding it to your Documents.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = {
                TextButton(
                    modifier = Modifier.padding(top = 12.dp),
                    enabled = previewBitmap != null,
                    onClick = { acceptCapturedPhoto() }
                ) { Text("Use Photo") }
            },
            dismissButton = {
                Row(
                    modifier = Modifier.padding(top = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TextButton(onClick = { launchPhotoCapture() }) { Text("Retake") }
                    TextButton(onClick = {
                        showPhotoPreview = false
                        pendingPhotoFile?.delete()
                        pendingPhotoFile = null
                        pendingPhotoUri = null
                        capturedPhotoUri = null
                        pendingScanFile?.delete()
                        pendingScanFile = null
                    }) { Text("Cancel") }
                }
            }
        )
    }

    if (showAddDocuments) {
        FullScreenDocumentForm(
            dark = isDarkUi,
            fullScreenPage = true,
            onDismissRequest = {
                if (!uploading) {
                    showAddDocuments = false
                    pendingUploads.clear()
                    pendingPhotoFile?.delete()
                    pendingPhotoFile = null
                    pendingPhotoUri = null
                    capturedPhotoUri = null
                    pendingScanFile?.delete()
                    pendingScanFile = null
                }
            },
            header = {
                VaultCompactHeader(
                    title = "Add Documents",
                    subtitle = null,
                    onBack = {
                        if (!uploading) {
                            showAddDocuments = false
                            pendingUploads.clear()
                            pendingPhotoFile?.delete()
                            pendingPhotoFile = null
                            pendingPhotoUri = null
                            capturedPhotoUri = null
                            pendingScanFile?.delete()
                            pendingScanFile = null
                        }
                    },
                    titleIcon = null,
                    actions = {}
                )
            },
            contentFillsSpace = pendingUploads.isNotEmpty() || uploading,
            content = {
                if (pendingUploads.isEmpty() && !uploading) {
                    val addPalette = documentPaletteV2New(isDarkUi)
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Card(
                                Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = addPalette.container)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(Icons.Outlined.Info, null, tint = addPalette.accent,
                                            modifier = Modifier.size(22.dp))
                                        Text(
                                            "0 of $MAX_DOCUMENT_BATCH_COUNT_NEW files selected",
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638)
                                        )
                                    }
                                    Text("Total · 0 B", color = addPalette.accent, fontWeight = FontWeight.Bold)
                                    Text(
                                        "Limits: 50 MB per file · 200 MB per batch",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = addPalette.muted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    VaultExternalActivityState.documentPickerActive = true
                                    picker.launch(arrayOf("*/*"))
                                },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = addPalette.accent),
                                border = androidx.compose.foundation.BorderStroke(1.dp, addPalette.line)
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text("Add New File")
                            }
                        }
                    }
                } else {
                Column(Modifier.fillMaxWidth().fillMaxHeight().verticalScroll(uploadFormScrollState),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val addPalette = documentPaletteV2New(isDarkUi)
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(if (uploading) 22.dp else 18.dp),
                        colors = CardDefaults.cardColors(containerColor = addPalette.container)) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = if (uploading) 16.dp else 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (uploading) {
                                Icon(
                                    Icons.Outlined.CloudUpload,
                                    contentDescription = null,
                                    tint = addPalette.accent,
                                    modifier = Modifier.size(42.dp)
                                )
                                Box(Modifier.width(1.dp).height(76.dp).background(addPalette.accent.copy(alpha = 0.35f)))
                            } else {
                                Icon(Icons.Outlined.Info, null, tint = addPalette.accent, modifier = Modifier.size(26.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${pendingUploads.size} of $MAX_DOCUMENT_BATCH_COUNT_NEW files selected", fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638))
                                if (uploading) {
                                    Text(
                                        if (currentUploadIndex >= 0) "Uploading ${(currentUploadIndex + 1).coerceAtMost(pendingUploads.size)} of ${pendingUploads.size} files"
                                        else "Preparing upload…",
                                        color = addPalette.accent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Text("Limits: 50 MB per file · 200 MB per batch", style = MaterialTheme.typography.labelSmall,
                                    color = addPalette.muted)
                            }
                            if (uploading) Box(Modifier.width(1.dp).height(76.dp).background(addPalette.accent.copy(alpha = 0.35f)))
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Total", style = MaterialTheme.typography.labelSmall, color = addPalette.muted)
                                Text(formatDocumentBytesNew(pendingUploads.sumOf { it.sizeBytes }),
                                    color = addPalette.accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    if (uploading) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = addPalette.container)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(Icons.Outlined.Info, contentDescription = null,
                                    tint = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638),
                                    modifier = Modifier.size(30.dp))
                                Box(Modifier.width(1.dp).height(54.dp).background(addPalette.accent.copy(alpha = 0.35f)))
                                Text(
                                    "Uploads continue while you use other apps or lock your screen. Closing the app cancels the upload.",
                                    modifier = Modifier.weight(1f),
                                    color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                    if (!uploading) {
                    if (pendingUploads.size < MAX_DOCUMENT_BATCH_COUNT_NEW) {
                        OutlinedButton(
                            onClick = {
                                VaultExternalActivityState.documentPickerActive = true
                                picker.launch(arrayOf("*/*"))
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = addPalette.accent),
                            border = androidx.compose.foundation.BorderStroke(1.dp, addPalette.line)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text(if (pendingUploads.isEmpty()) "Add Files" else "Add New File")
                        }
                    }
                    pendingUploads.forEachIndexed { index, pending ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, addPalette.line),
                            colors = CardDefaults.cardColors(containerColor = addPalette.surface2)
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                DocumentTypeIconNew(
                                    pending.fileName.substringAfterLast('.', "").let {
                                        if (it.equals("pdf", true)) "application/pdf" else "application/octet-stream"
                                    },
                                    Modifier.size(38.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(pending.fileName, fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodySmall, maxLines = 1,
                                        color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638))
                                    Text(formatDocumentBytesNew(pending.sizeBytes),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = addPalette.muted)
                                    pending.errorMessage?.let { uploadError ->
                                        Text(
                                            if (pending.retryBlocked) "Needs cleanup: $uploadError" else "Upload failed: $uploadError",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                                IconButton(
                                    enabled = !uploading,
                                    onClick = { pendingUploads.removeAt(index) }
                                ) { Icon(Icons.Outlined.Close, contentDescription = "Remove file") }
                            }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = pending.title,
                                onValueChange = { value ->
                                    pendingUploads[index] = pending.copy(title = value.take(50))
                                },
                                label = { Text("File Name") },
                                supportingText = { Text("${pending.title.length}/50") },
                                trailingIcon = {
                                    if (pending.title.isNotEmpty()) IconButton(enabled = !uploading, onClick = {
                                        pendingUploads[index] = pending.copy(title = "")
                                    }) { Icon(Icons.Outlined.Close, contentDescription = "Clear file name") }
                                },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                enabled = !uploading,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                            )
                            OutlinedTextField(
                                value = pending.notes,
                                onValueChange = { value ->
                                    pendingUploads[index] = pending.copy(notes = value.take(50))
                                },
                                label = { Text("Notes") },
                                supportingText = { Text("${pending.notes.length}/50") },
                                shape = RoundedCornerShape(16.dp),
                                singleLine = true,
                                enabled = !uploading,
                                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp)
                            )
                            Text("Access", style = MaterialTheme.typography.labelMedium)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                listOf("PERSONAL" to "Personal", "SHARED" to "Shared").forEach { (value, label) ->
                                    val selected = pending.scope == value
                                    val selectorShape = RoundedCornerShape(16.dp)
                                    Row(Modifier.weight(1f).height(56.dp).clip(selectorShape)
                                        .background(if (selected) addPalette.container else addPalette.surface2)
                                        .border(1.dp, if (selected) addPalette.accent else addPalette.line, selectorShape)
                                        .clickable(enabled = !uploading,
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple(color = Color(0xFFD9B5FF))) {
                                            pendingUploads[index] = pending.copy(scope = value, folderId = null)
                                        }.padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                        Icon(if (value == "PERSONAL") Icons.Outlined.Person else Icons.Outlined.People,
                                            null, tint = addPalette.accent, modifier = Modifier.size(19.dp))
                                        Spacer(Modifier.width(7.dp))
                                        Text(label, color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638),
                                            fontSize = 14.sp,
                                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                    }
                                }
                            }
                            var categoryMenuExpanded by remember(pending.uri) { mutableStateOf(false) }
                            Text("Category", style = MaterialTheme.typography.labelMedium)
                            Box {
                                OutlinedButton(
                                    onClick = { categoryMenuExpanded = true },
                                    enabled = !uploading,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = addPalette.muted)
                                ) {
                                    Text(allCategories.firstOrNull { it.first == pending.categoryId }?.second ?: "Other")
                                    Spacer(Modifier.weight(1f))
                                    Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Choose category")
                                }
                                DropdownMenu(
                                    expanded = categoryMenuExpanded,
                                    onDismissRequest = { categoryMenuExpanded = false }
                                ) {
                                    allCategories.forEach { (id, name) ->
                                        DropdownMenuItem(
                                            text = { Text(name) },
                                            onClick = {
                                                pendingUploads[index] = pending.copy(categoryId = id, folderId = null)
                                                categoryMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            val eligibleFolders = folders.filter {
                                it.categoryId == pending.categoryId && it.scope == pending.scope &&
                                    (pending.scope == "SHARED" || it.ownerUid == memberUid)
                            }.sortedBy { it.name.lowercase(Locale.ROOT) }
                            var folderMenuExpanded by remember(pending.uri) { mutableStateOf(false) }
                            Text("Destination Folder", style = MaterialTheme.typography.labelMedium)
                            Box {
                                OutlinedButton(
                                    onClick = { folderMenuExpanded = true },
                                    enabled = !uploading,
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = addPalette.muted)
                                ) {
                                    Text(
                                        pending.folderId?.let { id -> eligibleFolders.firstOrNull { it.id == id }?.name }
                                            ?: "Category Root",
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Choose folder")
                                }
                                DropdownMenu(
                                    expanded = folderMenuExpanded,
                                    onDismissRequest = { folderMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Category Root") },
                                        onClick = {
                                            pendingUploads[index] = pending.copy(folderId = null)
                                            folderMenuExpanded = false
                                        }
                                    )
                                    eligibleFolders.forEach { folder ->
                                        DropdownMenuItem(
                                            text = { Text(folder.name) },
                                            onClick = {
                                                pendingUploads[index] = pending.copy(folderId = folder.id)
                                                folderMenuExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (index != pendingUploads.lastIndex) Divider()
                    }
                    }
                    if (uploading) {
                        Text(
                            "Uploading files",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        pendingUploads.forEachIndexed { index, pending ->
                            val itemProgress = when {
                                index < currentUploadIndex -> 1f
                                index == currentUploadIndex -> currentFileProgress.coerceIn(0f, 1f)
                                else -> 0f
                            }
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, addPalette.line),
                                colors = CardDefaults.cardColors(containerColor = addPalette.surface)
                            ) {
                                Column(
                                    Modifier.fillMaxWidth().padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        DocumentTypeIconNew(
                                            if (pending.fileName.endsWith(".pdf", true)) "application/pdf" else "application/octet-stream",
                                            Modifier.size(42.dp)
                                        )
                                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Text(
                                                pending.fileName,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638)
                                            )
                                            Text(
                                                when {
                                                    index < currentUploadIndex -> "${formatDocumentBytesNew(pending.sizeBytes)} · Completed"
                                                    index == currentUploadIndex -> "${formatDocumentBytesNew((pending.sizeBytes * itemProgress).toLong())} · ${(itemProgress * 100).toInt()}%"
                                                    else -> "${formatDocumentBytesNew(pending.sizeBytes)} · Pending…"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = addPalette.muted
                                            )
                                        }
                                    }
                                    LinearProgressIndicator(
                                        progress = { itemProgress },
                                        modifier = Modifier.fillMaxWidth().height(6.dp),
                                        color = addPalette.accent,
                                        trackColor = addPalette.container
                                    )
                                }
                            }
                        }

                    }
                }
                }
            },
            primaryAction = {
                if (pendingUploads.isNotEmpty() || uploading) Button(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9137D7), contentColor = Color.White),
                    enabled = !uploading && pendingUploads.any { !it.retryBlocked } &&
                        pendingUploads.filter { !it.retryBlocked }.all { it.title.isNotBlank() },
                    onClick = {
                        val retryableItems = pendingUploads.filter { !it.retryBlocked }
                        val payload = JSONArray().apply {
                            retryableItems.forEach { pending ->
                                put(
                                    JSONObject()
                                        .put("uri", pending.uri.toString())
                                        .put("fileName", pending.fileName)
                                        .put("sizeBytes", pending.sizeBytes)
                                        .put("title", pending.title.trim())
                                        .put("notes", pending.notes.trim())
                                        .put("categoryId", pending.categoryId)
                                        .put("scope", pending.scope)
                                        .put("folderId", pending.folderId)
                                )
                            }
                        }
                        uploading = true
                        progress = 0f
                        currentFileProgress = 0f
                        currentUploadIndex = 0
                        DocumentUploadForegroundService.startUploads(
                            context = context,
                            vaultId = vaultId,
                            ownerUid = memberUid,
                            uploads = payload
                        )
                    }
                ) { Text("Upload", fontWeight = FontWeight.SemiBold) }
            },
            secondaryAction = {
                if (pendingUploads.isNotEmpty() || uploading) Button(
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDCC0F5), contentColor = Color(0xFF30203F)),
                    enabled = true,
                    onClick = {
                        if (uploading) {
                            DocumentUploadForegroundService.cancelAndStop(context)
                        }
                        showAddDocuments = false
                        pendingUploads.clear()
                        pendingPhotoFile?.delete()
                        pendingPhotoFile = null
                        pendingPhotoUri = null
                        capturedPhotoUri = null
                        pendingScanFile?.delete()
                        pendingScanFile = null
                    }
                ) { Text("Cancel", fontWeight = FontWeight.SemiBold) }
            }
        )
    }

    if (categoryDialog) {
        Dialog(
            onDismissRequest = {
                if (!categoryCreateSaving) {
                    categoryDialog = false
                    manageCategories = returnToManageCategoriesAfterCreate
                    returnToManageCategoriesAfterCreate = false
                }
            },
            properties = DialogProperties(usePlatformDefaultWidth = true, decorFitsSystemWindows = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .documentDialogWaveBackground(isDarkUi, doubleWaveFooter = true),
                color = Color.Transparent,
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 42.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Text(
                        "Add New Category",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638)
                    )
                    Spacer(Modifier.height(28.dp))
                    OutlinedTextField(
                        value = newCategory,
                        onValueChange = { newCategory = titleCaseCategoryInput(it).take(30); categoryCreateError = null },
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = categoryCreateShake.value.dp),
                        label = { Text("Category Name") },
                        placeholder = { Text("Enter category name") },
                        singleLine = true,
                        isError = categoryCreateError != null,
                        enabled = !categoryCreateSaving,
                        trailingIcon = {
                            if (newCategory.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        newCategory = ""
                                        categoryCreateError = null
                                    },
                                    enabled = !categoryCreateSaving
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Clear category name",
                                        tint = if (isDarkUi) Color(0xFFE2B7FA) else Color(0xFF8846AC)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDarkUi) Color(0xFFD99BFA) else Color(0xFF9A49C5),
                            unfocusedBorderColor = if (isDarkUi) Color(0xFF9D7EAF) else Color(0xFFBFA4D0),
                            focusedLabelColor = if (isDarkUi) Color(0xFFE5B8FF) else Color(0xFF8846AC),
                            unfocusedLabelColor = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C),
                            focusedTextColor = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638),
                            unfocusedTextColor = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638),
                            focusedPlaceholderColor = if (isDarkUi) Color(0xFFBFA0D2) else Color(0xFF9B83AA),
                            unfocusedPlaceholderColor = if (isDarkUi) Color(0xFFBFA0D2) else Color(0xFF9B83AA),
                            cursorColor = if (isDarkUi) Color(0xFFE5B8FF) else Color(0xFF8846AC)
                        ),
                        supportingText = {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    categoryCreateError.orEmpty(),
                                    color = if (categoryCreateError != null) MaterialTheme.colorScheme.error
                                    else Color.Transparent
                                )
                                Text(
                                    "${newCategory.length}/30",
                                    color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                                )
                            }
                        }
                    )
                    if (categoryCreateSaving) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            Modifier.fillMaxWidth(),
                            color = if (isDarkUi) Color(0xFFB65CE0) else Color(0xFF8846AC)
                        )
                        Text(
                            "Saving category…",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                        )
                    }
                    Spacer(Modifier.height(21.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            enabled = !categoryCreateSaving,
                            onClick = {
                                categoryDialog = false
                                manageCategories = returnToManageCategoriesAfterCreate
                                returnToManageCategoriesAfterCreate = false
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDCC0F5),
                                contentColor = Color(0xFF30203F),
                                disabledContainerColor = Color(0xFF4B3A53),
                                disabledContentColor = Color(0xFFBDAFC4)
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            enabled = newCategory.trim().isNotEmpty() && !categoryCreateSaving,
                            onClick = {
                                val clean = newCategory.trim()
                                val duplicate = customCategories.any { it.second.equals(clean, true) } ||
                                    BuiltInDocumentCategoriesV2.all.any { it.name.equals(clean, true) }
                                val validation = when {
                                    clean.isEmpty() -> "Category Name is mandatory"
                                    duplicate -> "Category Name is already available"
                                    else -> null
                                }
                                if (validation != null) {
                                    categoryCreateError = validation
                                    categoryCreateValidationAttempt++
                                } else {
                                    scope.launch {
                                        categoryCreateSaving = true
                                        try {
                                            repository.createCategory(vaultId, clean)
                                            newCategory = ""
                                            categoryCreateError = null
                                            categoryDialog = false
                                            manageCategories = returnToManageCategoriesAfterCreate
                                            returnToManageCategoriesAfterCreate = false
                                            message = "Category created successfully."
                                        } catch (error: Exception) {
                                            if (error is FirebaseFunctionsException &&
                                                error.code == FirebaseFunctionsException.Code.ALREADY_EXISTS
                                            ) {
                                                categoryCreateError = "Category Name is already available"
                                                categoryCreateValidationAttempt++
                                            } else {
                                                message = error.localizedMessage ?: error.message ?: "Unable to create category."
                                            }
                                        } finally {
                                            categoryCreateSaving = false
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9137D7),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF4C285D),
                                disabledContentColor = Color(0xFFC7B3D1)
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            if (categoryCreateSaving) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Create", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    CategorySnackbarForeground()
                }
            }
        }
    }

    if (manageCategories) {
        Dialog(
            onDismissRequest = {
                if (categoryDeletingId == null) {
                    manageCategories = false
                    categoryToEdit = null
                }
            },
            properties = DialogProperties(
                usePlatformDefaultWidth = true,
                decorFitsSystemWindows = false
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .heightIn(max = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.9f)
            ) {
                val screenHeight = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp
                val maxCategoryPanelHeight = minOf(maxOf(screenHeight * 0.42f, 250.dp), 340.dp)
                val categoryPanelHeight = if (customCategories.isEmpty()) {
                    minOf(maxOf(screenHeight * 0.40f, 250.dp), maxCategoryPanelHeight)
                } else {
                    minOf(maxOf(64.dp * minOf(customCategories.size, 3).toFloat() + 76.dp, 150.dp), maxCategoryPanelHeight)
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .documentDialogWaveBackground(isDarkUi, doubleWaveFooter = true),
                    color = Color.Transparent,
                    shape = RoundedCornerShape(28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .padding(start = 22.dp, top = 24.dp, end = 22.dp, bottom = 48.dp),
                        verticalArrangement = Arrangement.spacedBy(0.dp)
                    ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isDarkUi) Color(0xFF49345F) else Color(0xFFEAD9FA)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF8135C2),
                                    modifier = Modifier.size(27.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                "Manage Custom Categories",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 28.sp,
                                color = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638)
                            )
                            Text(
                                "Organise your documents your way",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                            )
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(categoryPanelHeight),
                        shape = RoundedCornerShape(22.dp),
                        color = if (isDarkUi) Color(0xFF30243D).copy(alpha = 0.54f)
                            else Color(0xFFF7F0FC),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isDarkUi) Color(0xFF6B4C80).copy(alpha = 0.55f)
                            else Color(0xFFD9B9EF)
                        )
                    ) {
                        if (customCategories.isEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    modifier = Modifier.size(72.dp),
                                    shape = RoundedCornerShape(23.dp),
                                    color = if (isDarkUi) Color(0xFF49345F) else Color(0xFFEAD9FA)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            Icons.Outlined.FolderOpen,
                                            contentDescription = null,
                                            tint = if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF8135C2),
                                            modifier = Modifier.size(36.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(18.dp))
                                Text(
                                    "No custom categories yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isDarkUi) Color(0xFFF4EAFB) else Color(0xFF342044),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "Create your first category to organise your documents.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isDarkUi) Color(0xFFD0C0DC) else Color(0xFF756581),
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(24.dp))
                                Button(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    enabled = categoryDeletingId == null,
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isDarkUi) Color(0xFFD19AFB) else Color(0xFFB77AE8),
                                        contentColor = Color(0xFF241333)
                                    ),
                                    onClick = {
                                        returnToManageCategoriesAfterCreate = true
                                        manageCategories = false
                                        newCategory = ""
                                        categoryCreateError = null
                                        categoryDialog = true
                                    }
                                ) {
                                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(22.dp))
                                    Spacer(Modifier.width(12.dp))
                                    Text("Create Category", fontWeight = FontWeight.SemiBold)
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "${customCategories.size} ${if (customCategories.size == 1) "Category" else "Categories"}",
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                                    )
                                    TextButton(
                                        enabled = categoryDeletingId == null,
                                        onClick = {
                                            returnToManageCategoriesAfterCreate = true
                                            manageCategories = false
                                            newCategory = ""
                                            categoryCreateError = null
                                            categoryDialog = true
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Add Category", color = if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF8135C2))
                                    }
                                }
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .verticalScroll(manageCategoriesScrollState),
                                        verticalArrangement = Arrangement.spacedBy(9.dp)
                                    ) {
                                        customCategories.forEachIndexed { index, (id, name) ->
                                        val categoryIconColors = listOf(
                                            Color(0xFFB88AF5), Color(0xFF83D7A1), Color(0xFFF2C76C),
                                            Color(0xFF82B8F5), Color(0xFFE59AD8)
                                        )
                                        val categoryTint = categoryIconColors[index % categoryIconColors.size]
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(15.dp),
                                            color = if (isDarkUi) Color(0xFF493B55) else Color(0xFFFFFFFF).copy(alpha = 0.72f),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (isDarkUi) Color(0xFF705B7D) else Color(0xFFE5D5EF)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Surface(
                                                    modifier = Modifier.size(34.dp),
                                                    shape = RoundedCornerShape(11.dp),
                                                    color = categoryTint.copy(alpha = 0.16f)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Outlined.FolderOpen, null, tint = categoryTint, modifier = Modifier.size(21.dp))
                                                    }
                                                }
                                                Text(
                                                    name,
                                                    modifier = Modifier.weight(1f),
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    maxLines = 3,
                                                    overflow = TextOverflow.Clip,
                                                    color = if (isDarkUi) Color(0xFFF4EAFB) else Color(0xFF342044)
                                                )
                                                IconButton(
                                                    modifier = Modifier.size(34.dp),
                                                    enabled = categoryDeletingId == null,
                                                    onClick = {
                                                        categoryToEdit = id to name
                                                        categoryEditName = name
                                                        categoryRenameError = null
                                                    }
                                                ) {
                                                    Icon(Icons.Outlined.Edit, contentDescription = "Rename $name",
                                                        tint = if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF8135C2))
                                                }
                                                IconButton(
                                                    modifier = Modifier.size(34.dp),
                                                    enabled = categoryDeletingId == null,
                                                    onClick = {
                                                        scope.launch {
                                                            categoryDeletingId = id
                                                            try {
                                                                repository.deleteCategory(vaultId, id)
                                                                if (category == id) category = "all"
                                                                categoryToEdit = null
                                                                message = "Category deleted successfully."
                                                            } catch (error: Exception) {
                                                                message = error.localizedMessage ?: error.message
                                                                    ?: "Reassign documents before deleting this category."
                                                            } finally {
                                                                categoryDeletingId = null
                                                            }
                                                        }
                                                    }
                                                ) {
                                                    if (categoryDeletingId == id) {
                                                        CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                                                    } else {
                                                        Icon(Icons.Outlined.Delete, contentDescription = "Delete $name",
                                                            tint = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            }
                                        }
                                        }
                                    }
                                    if (manageCategoriesScrollState.maxValue > 0) {
                                        var scrollbarTrackHeightPx by remember { mutableIntStateOf(0) }
                                        val viewportFraction = if (
                                            manageCategoriesScrollState.viewportSize > 0 &&
                                            manageCategoriesScrollState.maxValue > 0
                                        ) {
                                            manageCategoriesScrollState.viewportSize.toFloat() /
                                                (manageCategoriesScrollState.viewportSize + manageCategoriesScrollState.maxValue).toFloat()
                                        } else 1f
                                        BoxWithConstraints(
                                            modifier = Modifier
                                                .width(8.dp)
                                                .fillMaxHeight()
                                                .onSizeChanged { scrollbarTrackHeightPx = it.height }
                                                .pointerInput(
                                                    manageCategoriesScrollState.maxValue,
                                                    scrollbarTrackHeightPx
                                                ) {
                                                    detectDragGestures { change, dragAmount ->
                                                        change.consume()
                                                        val thumbHeightPx = scrollbarTrackHeightPx * viewportFraction
                                                        val availableTrackPx = (scrollbarTrackHeightPx - thumbHeightPx).coerceAtLeast(1f)
                                                        val scrollDelta = dragAmount.y *
                                                            manageCategoriesScrollState.maxValue.toFloat() / availableTrackPx
                                                        manageCategoriesScrollState.dispatchRawDelta(scrollDelta)
                                                    }
                                                },
                                            contentAlignment = Alignment.TopCenter
                                        ) {
                                            val thumbHeight = (maxHeight * viewportFraction).coerceAtLeast(28.dp)
                                            val thumbTravel = (maxHeight - thumbHeight).coerceAtLeast(0.dp)
                                            val thumbOffset = if (manageCategoriesScrollState.maxValue > 0) {
                                                thumbTravel * (
                                                    manageCategoriesScrollState.value.toFloat() /
                                                        manageCategoriesScrollState.maxValue.toFloat()
                                                    )
                                            } else 0.dp
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxHeight()
                                                    .width(3.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (isDarkUi) Color(0xFF6D587D).copy(alpha = 0.55f)
                                                        else Color(0xFFD8C5E6)
                                                    )
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopCenter)
                                                    .offset(y = thumbOffset)
                                                    .width(5.dp)
                                                    .height(thumbHeight)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(
                                                        if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF9137D7)
                                                    )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(26.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            modifier = Modifier
                                .widthIn(min = 112.dp)
                                .height(54.dp),
                            enabled = categoryDeletingId == null,
                            onClick = { manageCategories = false },
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF8D2BD0),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF4C285D),
                                disabledContentColor = Color(0xFFC7B3D1)
                            )
                        ) {
                            Text("Done", fontWeight = FontWeight.Bold)
                        }
                    }
                    if (categoryToEdit == null) CategorySnackbarForeground()
                    }
                }
            }
        }
    }

    categoryToEdit?.let { (id, oldName) ->
        Dialog(
            onDismissRequest = { if (!categoryRenameSaving) categoryToEdit = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = true,
                decorFitsSystemWindows = false
            )
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
                    .documentDialogWaveBackground(isDarkUi, doubleWaveFooter = true),
                color = Color.Transparent,
                shape = RoundedCornerShape(28.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 42.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = if (isDarkUi) Color(0xFF49345F) else Color(0xFFEAD9FA)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.FolderOpen,
                                    contentDescription = null,
                                    tint = if (isDarkUi) Color(0xFFD5A5FF) else Color(0xFF8135C2),
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Text(
                            "Rename Category",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638),
                            maxLines = 2
                        )
                    }

                    Spacer(Modifier.height(18.dp))

                    OutlinedTextField(
                        value = categoryEditName,
                        onValueChange = {
                            categoryEditName = titleCaseCategoryInput(it).take(30)
                            categoryRenameError = null
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .offset(x = categoryRenameShake.value.dp),
                        label = { Text("New Category Name") },
                        placeholder = { Text("Enter category name") },
                        singleLine = true,
                        isError = categoryRenameError != null,
                        enabled = !categoryRenameSaving,
                        trailingIcon = {
                            if (categoryEditName.isNotEmpty()) {
                                IconButton(
                                    onClick = {
                                        categoryEditName = ""
                                        categoryRenameError = null
                                    },
                                    enabled = !categoryRenameSaving
                                ) {
                                    Icon(
                                        Icons.Outlined.Close,
                                        contentDescription = "Clear category name",
                                        tint = if (isDarkUi) Color(0xFFE2B7FA) else Color(0xFF8846AC)
                                    )
                                }
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDarkUi) Color(0xFFD99BFA) else Color(0xFF9A49C5),
                            unfocusedBorderColor = if (isDarkUi) Color(0xFF9D7EAF) else Color(0xFFBFA4D0),
                            focusedLabelColor = if (isDarkUi) Color(0xFFE5B8FF) else Color(0xFF8846AC),
                            unfocusedLabelColor = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C),
                            focusedTextColor = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638),
                            unfocusedTextColor = if (isDarkUi) Color(0xFFF8F0FF) else Color(0xFF281638),
                            focusedPlaceholderColor = if (isDarkUi) Color(0xFFBFA0D2) else Color(0xFF9B83AA),
                            unfocusedPlaceholderColor = if (isDarkUi) Color(0xFFBFA0D2) else Color(0xFF9B83AA),
                            cursorColor = if (isDarkUi) Color(0xFFE5B8FF) else Color(0xFF8846AC)
                        ),
                        supportingText = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Text(
                                    "${categoryEditName.length}/30",
                                    color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                                )
                            }
                            if (categoryRenameError != null) {
                                Text(
                                    categoryRenameError.orEmpty(),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    )

                    if (categoryRenameSaving) {
                        Spacer(Modifier.height(8.dp))
                        LinearProgressIndicator(
                            modifier = Modifier.fillMaxWidth(),
                            color = if (isDarkUi) Color(0xFFB65CE0) else Color(0xFF8846AC)
                        )
                        Text(
                            "Saving category…",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isDarkUi) Color(0xFFD5C3E0) else Color(0xFF705A7C)
                        )
                    }

                    Spacer(Modifier.height(21.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            enabled = !categoryRenameSaving,
                            onClick = { categoryToEdit = null },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDCC0F5),
                                contentColor = Color(0xFF30203F),
                                disabledContainerColor = Color(0xFF4B3A53),
                                disabledContentColor = Color(0xFFBDAFC4)
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(Modifier.width(12.dp))
                        Button(
                            enabled = categoryEditName.trim().isNotEmpty() && !categoryRenameSaving,
                            onClick = {
                                val clean = categoryEditName.trim()
                                val validation = when {
                                    clean.isEmpty() -> "Category Name is mandatory"
                                    clean == oldName -> "Category Name is not modified"
                                    customCategories.any { it.first != id && it.second.equals(clean, true) } ||
                                        BuiltInDocumentCategoriesV2.all.any { it.name.equals(clean, true) } ->
                                        "Category Name is already available"
                                    else -> null
                                }
                                if (validation != null) {
                                    categoryRenameError = validation
                                    categoryRenameValidationAttempt++
                                } else {
                                    scope.launch {
                                        categoryRenameSaving = true
                                        try {
                                            repository.renameCategory(vaultId, id, clean)
                                            categoryToEdit = null
                                            categoryRenameError = null
                                            message = "Category renamed successfully."
                                        } catch (error: Exception) {
                                            if (error is FirebaseFunctionsException &&
                                                error.code == FirebaseFunctionsException.Code.ALREADY_EXISTS
                                            ) {
                                                categoryRenameError = "Category Name is already available"
                                                categoryRenameValidationAttempt++
                                            } else {
                                                message = error.localizedMessage ?: error.message ?: "Rename failed."
                                            }
                                        } finally {
                                            categoryRenameSaving = false
                                        }
                                    }
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF8D2BD0),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF4C285D),
                                disabledContentColor = Color(0xFFC7B3D1)
                            ),
                            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 10.dp)
                        ) {
                            if (categoryRenameSaving) {
                                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Save", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    CategorySnackbarForeground()
                }
            }
        }
    }

    if (showFolderActions) {
        val folder = selectedFolder
        if (folder != null) {
            ModalBottomSheet(
                onDismissRequest = { showFolderActions = false },
                shape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp),
                containerColor = if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF),
                dragHandle = null
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp))
                        .background(
                            if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF)
                        )
                        .padding(horizontal = 22.dp)
                        .padding(top = 10.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        Modifier.align(Alignment.CenterHorizontally)
                            .width(34.dp).height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(palette.accent.copy(alpha = 0.85f))
                    )

                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            Modifier.size(42.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(if (isDarkUi) Color(0xFF594078) else Color(0xFFE9DDFB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Outlined.FolderOpen,
                                contentDescription = null,
                                tint = if (isDarkUi) Color(0xFFD7B5FF) else Color(0xFF7136B8),
                                modifier = Modifier.size(25.dp)
                            )
                        }
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                folder.name,
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "Folder Options",
                                style = MaterialTheme.typography.titleSmall,
                                color = palette.accent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(palette.surface2)
                                .border(1.dp, palette.line, RoundedCornerShape(18.dp))
                                .clickable {
                                    renameFolderName = folder.name
                                    showFolderActions = false
                                    showRenameFolder = true
                                }
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(palette.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Edit, null, tint = palette.accent, modifier = Modifier.size(22.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("Rename Folder", style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                Text("Change this folder's name", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
                                .background(palette.surface2)
                                .border(1.dp, palette.line, RoundedCornerShape(22.dp))
                                .clickable {
                                    moveParentFolderId = folder.parentFolderId
                                    moveTargetChosen = false
                                    showFolderActions = false
                                    showMoveFolder = true
                                }
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp)).background(palette.container),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.DriveFileMove, null, tint = palette.accent, modifier = Modifier.size(25.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Move Folder", style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                Text("Move with all subfolders and files", style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.42f))
                                .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.20f), RoundedCornerShape(18.dp))
                                .clickable {
                                    showFolderActions = false
                                    deleteFolderError = null
                                    showDeleteFolderConfirm = true
                                }
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.size(42.dp).clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Delete, null, tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(25.dp))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Delete Empty Folder", style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                                Text("Available only when no files or subfolders remain",
                                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Outlined.ChevronRight, null, tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }

    if (showRenameFolder) {
        Dialog(
            onDismissRequest = { showRenameFolder = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = true
            )
        ) {
            val dialogDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val dialogSurface = if (dialogDark) Color(0xFF241B30) else Color(0xFFF8F3FF)
            val dialogAccent = if (dialogDark) Color(0xFFB979E8) else Color(0xFF7622C8)
            val dialogButtonText = if (dialogDark) Color(0xFF24152F) else Color.White

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 420.dp)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(dialogSurface)
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 15.dp.toPx())
                            cubicTo(
                                width * 0.18f, height - 22.dp.toPx(),
                                width * 0.34f, height - 1.dp.toPx(),
                                width * 0.55f, height - 9.dp.toPx()
                            )
                            cubicTo(
                                width * 0.76f, height - 15.dp.toPx(),
                                width * 0.88f, height - 23.dp.toPx(),
                                width, height - 15.dp.toPx()
                            )
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(backWave, if (dialogDark) Color(0xFF542A73) else Color(0xFFD7B8EF))

                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 7.dp.toPx())
                            cubicTo(
                                width * 0.20f, height - 14.dp.toPx(),
                                width * 0.38f, height - 1.dp.toPx(),
                                width * 0.56f, height - 5.dp.toPx()
                            )
                            cubicTo(
                                width * 0.78f, height - 10.dp.toPx(),
                                width * 0.90f, height - 13.dp.toPx(),
                                width, height - 7.dp.toPx()
                            )
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(frontWave, if (dialogDark) Color(0xFF8846AC) else Color(0xFFE8D1F8))
                    }
                    .padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (dialogDark) Color(0xFF583174) else Color(0xFFEAD8FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.FolderOpen,
                            contentDescription = null,
                            tint = if (dialogDark) Color(0xFFE8C8FF) else Color(0xFF7025A8),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        "Rename Folder",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = renameFolderName,
                        onValueChange = { renameFolderName = it.take(30) },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Folder name") },
                        trailingIcon = {
                            if (renameFolderName.isNotEmpty()) {
                                IconButton(
                                    onClick = { renameFolderName = "" },
                                    modifier = Modifier.clip(CircleShape)
                                ) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear folder name")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp)
                    )
                    Text(
                        "${renameFolderName.length}/30",
                        modifier = Modifier.padding(start = 16.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showRenameFolder = false },
                        modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50)),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (dialogDark) Color(0xFFDDB8F2) else Color(0xFFEAD8FA),
                            contentColor = Color(0xFF281936)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Medium)
                    }
                    Button(
                        enabled = renameFolderName.trim().isNotEmpty() && !busyDocument,
                        onClick = {
                            val folder = selectedFolder ?: return@Button
                            scope.launch {
                                busyDocument = true
                                isRenamingFolder = true
                                recycleBinProgressTitle = "Renaming Folder"
                                recycleBinMoveFileName = renameFolderName.trim()
                                try {
                                    repository.renameFolder(vaultId, folder, renameFolderName)
                                    showRenameFolder = false
                                    message = "Folder renamed."
                                } catch (error: Exception) {
                                    showRenameFolder = false
                                    message = error.localizedMessage ?: error.message ?: "Unable to rename folder."
                                } finally {
                                    isRenamingFolder = false
                                    recycleBinMoveFileName = ""
                                    busyDocument = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50)),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9700E8),
                            contentColor = Color.White,
                            disabledContainerColor = dialogAccent.copy(alpha = 0.35f),
                            disabledContentColor = Color.White.copy(alpha = 0.7f)
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("Save", fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }

    if (showMoveFolder) {
        val folder = selectedFolder
        if (folder != null) {
            val descendants = remember(folders, folder.id) {
                val result = mutableSetOf<String>()
                var changed = true
                while (changed) {
                    changed = false
                    folders.filter { it.parentFolderId == folder.id || (it.parentFolderId != null && it.parentFolderId in result) }
                        .forEach { if (result.add(it.id)) changed = true }
                }
                result
            }
            val destinations = folders.filter {
                it.id != folder.id && it.id !in descendants &&
                    it.categoryId == folder.categoryId && it.scope == folder.scope &&
                    (folder.scope == "SHARED" || it.ownerUid == folder.ownerUid) &&
                    it.id != folder.parentFolderId
            }
            Dialog(
                onDismissRequest = { if (!busyDocument) showMoveFolder = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                val moveDialogDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                val moveDialogSurface = if (moveDialogDark) Color(0xFF241B30) else Color(0xFFF8F3FF)
                val moveDialogBackWave = if (moveDialogDark) Color(0xFF542A73) else Color(0xFFD7B8EF)
                val moveDialogFrontWave = if (moveDialogDark) Color(0xFF8846AC) else Color(0xFFE8D1F8)
                val rootLabel = allCategories.firstOrNull { it.first == folder.categoryId }?.second ?: "Category"

                Column(
                    modifier = Modifier.fillMaxWidth(0.90f).widthIn(max = 420.dp)
                        .wrapContentHeight().clip(RoundedCornerShape(28.dp))
                        .background(moveDialogSurface)
                        .drawBehind {
                            val width = size.width
                            val height = size.height
                            val backWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, height - 15.dp.toPx())
                                cubicTo(width * 0.18f, height - 22.dp.toPx(), width * 0.34f, height - 1.dp.toPx(), width * 0.55f, height - 9.dp.toPx())
                                cubicTo(width * 0.76f, height - 15.dp.toPx(), width * 0.88f, height - 23.dp.toPx(), width, height - 15.dp.toPx())
                                lineTo(width, height); lineTo(0f, height); close()
                            }
                            drawPath(backWave, moveDialogBackWave)
                            val frontWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, height - 7.dp.toPx())
                                cubicTo(width * 0.20f, height - 14.dp.toPx(), width * 0.38f, height - 1.dp.toPx(), width * 0.56f, height - 5.dp.toPx())
                                cubicTo(width * 0.78f, height - 10.dp.toPx(), width * 0.90f, height - 13.dp.toPx(), width, height - 7.dp.toPx())
                                lineTo(width, height); lineTo(0f, height); close()
                            }
                            drawPath(frontWave, moveDialogFrontWave)
                        }
                        .padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (moveDialogDark) Color(0xFF583174) else Color(0xFFEAD8FA)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.DriveFileMove, null,
                                tint = if (moveDialogDark) Color(0xFFE8C8FF) else Color(0xFF7025A8),
                                modifier = Modifier.size(30.dp))
                        }
                        Text("Move Folder", modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("Choose a destination. All subfolders and documents will move with this folder.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Column(Modifier.fillMaxWidth().heightIn(max = 300.dp).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        @Composable
                        fun DestinationOption(label: String, selected: Boolean, onSelect: () -> Unit) {
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                    .background(if (selected) moveDialogBackWave.copy(alpha = 0.20f) else Color.Transparent)
                                    .border(if (selected) 1.dp else 0.dp,
                                        if (selected) moveDialogBackWave else Color.Transparent, RoundedCornerShape(16.dp))
                                    .clickable(onClick = onSelect).padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                RadioButton(selected = selected, onClick = onSelect)
                                Text(label, color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        DestinationOption(rootLabel + " (Root)", moveTargetChosen && moveParentFolderId == null) {
                            moveParentFolderId = null
                            moveTargetChosen = true
                        }
                        destinations.forEach { destination ->
                            DestinationOption(destination.name, moveTargetChosen && moveParentFolderId == destination.id) {
                                moveParentFolderId = destination.id
                                moveTargetChosen = true
                            }
                        }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = { showMoveFolder = false },
                            modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50.dp)),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (moveDialogDark) Color(0xFFDDB8F2) else Color(0xFFEAD8FA),
                                contentColor = Color(0xFF281936)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) { Text("Cancel", fontWeight = FontWeight.Medium) }
                        Button(
                            enabled = moveTargetChosen && !busyDocument,
                            onClick = {
                                scope.launch {
                                    busyDocument = true
                                    isMovingFolder = true
                                    recycleBinProgressTitle = "Moving Folder"
                                    recycleBinMoveFileName = folder.name
                                    try {
                                        repository.moveFolder(vaultId, folder, moveParentFolderId)
                                        showMoveFolder = false
                                        if (currentFolderId == folder.id) currentFolderId = folder.parentFolderId
                                        message = "Folder moved."
                                    } catch (error: Exception) {
                                        message = error.localizedMessage ?: error.message ?: "Unable to move folder."
                                    } finally {
                                        isMovingFolder = false
                                        recycleBinMoveFileName = ""
                                        busyDocument = false
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50.dp)),
                            shape = RoundedCornerShape(50.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF9700E8), contentColor = Color.White),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                        ) { Text("Move", fontWeight = FontWeight.Medium) }
                    }
                }
            }
        }
    }

    if (showDeleteFolderConfirm) {
        Dialog(
            onDismissRequest = { showDeleteFolderConfirm = false; deleteFolderError = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val deleteDialogDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val deleteDialogSurface = if (deleteDialogDark) Color(0xFF241B30) else Color(0xFFF8F3FF)
            val deleteDialogBackWave = if (deleteDialogDark) Color(0xFF542A73) else Color(0xFFD7B8EF)
            val deleteDialogFrontWave = if (deleteDialogDark) Color(0xFF8846AC) else Color(0xFFE8D1F8)

            Column(
                modifier = Modifier
                    .fillMaxWidth(0.90f)
                    .widthIn(max = 420.dp)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(deleteDialogSurface)
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 15.dp.toPx())
                            cubicTo(width * 0.18f, height - 22.dp.toPx(),
                                width * 0.34f, height - 1.dp.toPx(), width * 0.55f, height - 9.dp.toPx())
                            cubicTo(width * 0.76f, height - 15.dp.toPx(),
                                width * 0.88f, height - 23.dp.toPx(), width, height - 15.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(backWave, deleteDialogBackWave)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 7.dp.toPx())
                            cubicTo(width * 0.20f, height - 14.dp.toPx(),
                                width * 0.38f, height - 1.dp.toPx(), width * 0.56f, height - 5.dp.toPx())
                            cubicTo(width * 0.78f, height - 10.dp.toPx(),
                                width * 0.90f, height - 13.dp.toPx(), width, height - 7.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(frontWave, deleteDialogFrontWave)
                    }
                    .padding(start = 22.dp, top = 22.dp, end = 22.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (deleteDialogDark) Color(0xFF583174) else Color(0xFFEAD8FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = null,
                            tint = if (deleteDialogDark) Color(0xFFE8C8FF) else Color(0xFF7025A8),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        "Delete Empty Folder?",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    "Only an empty folder can be deleted. Documents and subfolders must be moved first.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                deleteFolderError?.let { errorText ->
                    Text(errorText, color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { showDeleteFolderConfirm = false; deleteFolderError = null },
                        modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50.dp)),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (deleteDialogDark) Color(0xFFDDB8F2) else Color(0xFFEAD8FA),
                            contentColor = Color(0xFF281936)
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text("Cancel", fontWeight = FontWeight.Medium) }

                    Button(
                        enabled = !busyDocument,
                        onClick = {
                            val folder = selectedFolder ?: return@Button
                            scope.launch {
                                busyDocument = true
                                isEmptyingRecycleBin = true
                                recycleBinProgressTitle = "Deleting Folder"
                                recycleBinMoveFileName = folder.name
                                try {
                                    repository.deleteEmptyFolder(vaultId, folder.id)
                                    showDeleteFolderConfirm = false
                                    if (currentFolderId == folder.id) currentFolderId = folder.parentFolderId
                                    message = "Folder deleted."
                                } catch (error: Exception) {
                                    val failure = error.localizedMessage ?: error.message ?: "Folder could not be deleted."
                                    showDeleteFolderConfirm = false
                                    deleteFolderError = null
                                    VaultSnackbarController.show(failure, VaultSnackbarType.ERROR)
                                } finally {
                                    isEmptyingRecycleBin = false
                                    recycleBinMoveFileName = ""
                                    busyDocument = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50.dp)),
                        shape = RoundedCornerShape(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF9700E8),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                    ) { Text("Delete", fontWeight = FontWeight.Medium) }
                }
            }
        }
    }

    if (showCreateFolder) {
        val parentScope = currentFolderId?.let { id -> folders.firstOrNull { it.id == id }?.scope }
        val folderSurface = if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF)
        val folderWaveBack = if (isDarkUi) Color(0xFF63347F) else Color(0xFFDCC0F5)
        val folderWaveFront = if (isDarkUi) Color(0xFF8D52B4) else Color(0xFFE9D5FA)
        val folderAccent = if (isDarkUi) Color(0xFFD7B5FF) else Color(0xFF7136B8)

        Dialog(
            onDismissRequest = { if (!busyDocument) showCreateFolder = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val dialogShape = RoundedCornerShape(30.dp)
            Box(
                Modifier.fillMaxWidth(0.92f).clip(dialogShape).background(folderSurface)
                    .drawBehind {
                        val waveHeight = 18.dp.toPx()
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.78f)
                            cubicTo(size.width * 0.24f, size.height - waveHeight * 1.35f,
                                size.width * 0.36f, size.height - waveHeight * 0.05f,
                                size.width * 0.58f, size.height - waveHeight * 0.45f)
                            cubicTo(size.width * 0.78f, size.height - waveHeight * 0.85f,
                                size.width * 0.86f, size.height - waveHeight * 1.18f,
                                size.width, size.height - waveHeight * 0.62f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(backWave, folderWaveBack)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.38f)
                            cubicTo(size.width * 0.22f, size.height - waveHeight * 0.85f,
                                size.width * 0.42f, size.height - waveHeight * 0.02f,
                                size.width * 0.62f, size.height - waveHeight * 0.28f)
                            cubicTo(size.width * 0.80f, size.height - waveHeight * 0.50f,
                                size.width * 0.88f, size.height - waveHeight * 0.68f,
                                size.width, size.height - waveHeight * 0.32f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(frontWave, folderWaveFront)
                    }
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                        .padding(top = 26.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(Modifier.size(66.dp).clip(RoundedCornerShape(20.dp))
                            .background(if (isDarkUi) Color(0xFF594078) else Color(0xFFE9DDFB)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.FolderOpen, null, tint = folderAccent, modifier = Modifier.size(38.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("Create Folder", style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                            Text("Add a new folder to organize your files",
                                style = MaterialTheme.typography.bodyMedium, color = folderAccent)
                        }
                    }

                    OutlinedTextField(
                        value = newFolderName,
                        onValueChange = { newFolderName = it.take(30); createFolderError = null },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Folder Name") },
                        placeholder = { Text("Enter folder name") },
                        trailingIcon = {
                            if (newFolderName.isNotEmpty()) {
                                IconButton(onClick = {
                                    newFolderName = ""
                                    createFolderError = null
                                }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Clear folder name")
                                }
                            }
                        },
                        supportingText = { Text("${newFolderName.length}/30") },
                        singleLine = true, shape = RoundedCornerShape(16.dp)
                    )

                    if (category == "all" && currentFolderId == null) {
                        Column {
                            Box {
                                OutlinedTextField(
                                    value = allCategories.firstOrNull { it.first == newFolderCategory }?.second ?: "Other",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    label = { Text("Category") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.GridView, null, tint = folderAccent)
                                    },
                                    trailingIcon = {
                                        Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Choose category")
                                    },
                                    shape = RoundedCornerShape(16.dp)
                                )
                                Box(
                                    Modifier.matchParentSize().clip(RoundedCornerShape(16.dp)).clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { folderCategoryMenuExpanded = true }
                                )
                                DropdownMenu(expanded = folderCategoryMenuExpanded,
                                    onDismissRequest = { folderCategoryMenuExpanded = false }) {
                                    allCategories.forEach { (id, label) ->
                                        DropdownMenuItem(text = { Text(label) }, onClick = {
                                            newFolderCategory = id; folderCategoryMenuExpanded = false
                                        })
                                    }
                                }
                            }
                        }
                    }

                    Column {
                        if (parentScope != null) {
                            Surface(shape = RoundedCornerShape(14.dp), color = palette.surface2) {
                                Text(if (parentScope == "SHARED") "Shared (inherited from parent folder)"
                                    else "Personal (inherited from parent folder)",
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodyMedium)
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                listOf("PERSONAL" to "Personal", "SHARED" to "Shared").forEach { (value, label) ->
                                    val selected = newFolderScope == value
                                    Surface(
                                        modifier = Modifier.weight(1f).height(52.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple()
                                            ) { newFolderScope = value },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (selected) folderAccent.copy(alpha = 0.28f) else palette.surface2,
                                        border = androidx.compose.foundation.BorderStroke(1.dp,
                                            if (selected) folderAccent else palette.line)) {
                                        Row(verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center) {
                                            Icon(if (value == "PERSONAL") Icons.Outlined.Person else Icons.Outlined.People,
                                                null, tint = folderAccent, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(label, color = MaterialTheme.colorScheme.onSurface,
                                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        if (currentFolderId == null) "Folder will be created inside " +
                            (allCategories.firstOrNull { it.first == (if (category == "all") newFolderCategory else category) }?.second ?: "this category") + "."
                        else "Folder will be created inside " +
                            (folders.firstOrNull { it.id == currentFolderId }?.name ?: "the selected folder") + ".",
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                            .background(palette.surface2).padding(14.dp),
                        color = folderAccent, style = MaterialTheme.typography.bodySmall
                    )

                    createFolderError?.let { errorText ->
                        Snackbar(modifier = Modifier.fillMaxWidth(), containerColor = Color(0xFFC62828),
                            contentColor = Color.White) { Text(errorText) }
                    }

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { showCreateFolder = false },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFFDCC0F5) else Color(0xFFE9D5FA),
                                contentColor = if (isDarkUi) Color(0xFF30203F) else Color(0xFF54217F)
                            )
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    busyDocument = true
                                    try {
                                        repository.createFolder(vaultId, memberUid, newFolderName,
                                            if (category == "all") newFolderCategory else category,
                                            currentFolderId, newFolderScope)
                                        showCreateFolder = false
                                        createFolderError = null
                                        message = "Folder created."
                                    } catch (error: Exception) {
                                        val failure = error.localizedMessage ?: error.message ?: "Unable to create folder."
                                        createFolderError = failure
                                        triggerVaultErrorVibration(context)
                                    } finally { busyDocument = false }
                                }
                            },
                            enabled = newFolderName.trim().isNotEmpty() && !busyDocument,
                            modifier = Modifier.weight(1f).height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFF8D43D7) else Color(0xFF8A35D1),
                                contentColor = Color.White)
                        ) {
                            if (busyDocument) CircularProgressIndicator(Modifier.size(20.dp),
                                color = Color.White, strokeWidth = 2.dp)
                            else Text("Create", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showMoveDocument) {
        val doc = documentToMove
        if (doc != null) {
            val eligibleFolders = folders.filter { folder ->
                folder.categoryId == doc.categoryId &&
                    folder.scope == doc.scope &&
                    (doc.scope == "SHARED" || folder.ownerUid == doc.ownerUid)
            }
            val orderedEligibleFolders = buildList {
                val visited = mutableSetOf<String>()
                fun appendChildren(parentId: String?) {
                    eligibleFolders.filter { it.parentFolderId == parentId }
                        .sortedBy { it.name.lowercase(Locale.ROOT) }
                        .forEach { folder ->
                            if (visited.add(folder.id)) {
                                add(folder)
                                appendChildren(folder.id)
                            }
                        }
                }
                appendChildren(null)
            }
            val moveSurface = if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF)
            val moveWaveBack = if (isDarkUi) Color(0xFF63347F) else Color(0xFFDCC0F5)
            val moveWaveFront = if (isDarkUi) Color(0xFF8D52B4) else Color(0xFFE9D5FA)
            val moveAccent = if (isDarkUi) Color(0xFFD7B5FF) else Color(0xFF7136B8)
            val moveDialogShape = RoundedCornerShape(30.dp)

            Dialog(
                onDismissRequest = { if (!busyDocument) { showMoveDocument = false; documentToMove = null } },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    Modifier.fillMaxWidth(0.92f)
                        .clip(moveDialogShape)
                        .background(moveSurface)
                        .drawBehind {
                            val waveHeight = 18.dp.toPx()
                            val backWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, size.height - waveHeight * 0.78f)
                                cubicTo(size.width * 0.24f, size.height - waveHeight * 1.35f,
                                    size.width * 0.36f, size.height - waveHeight * 0.05f,
                                    size.width * 0.58f, size.height - waveHeight * 0.45f)
                                cubicTo(size.width * 0.78f, size.height - waveHeight * 0.85f,
                                    size.width * 0.86f, size.height - waveHeight * 1.18f,
                                    size.width, size.height - waveHeight * 0.62f)
                                lineTo(size.width, size.height); lineTo(0f, size.height); close()
                            }
                            drawPath(backWave, moveWaveBack)
                            val frontWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, size.height - waveHeight * 0.38f)
                                cubicTo(size.width * 0.22f, size.height - waveHeight * 0.85f,
                                    size.width * 0.42f, size.height - waveHeight * 0.02f,
                                    size.width * 0.62f, size.height - waveHeight * 0.28f)
                                cubicTo(size.width * 0.80f, size.height - waveHeight * 0.50f,
                                    size.width * 0.88f, size.height - waveHeight * 0.68f,
                                    size.width, size.height - waveHeight * 0.32f)
                                lineTo(size.width, size.height); lineTo(0f, size.height); close()
                            }
                            drawPath(frontWave, moveWaveFront)
                        }
                ) {
                    Column(
                        Modifier.fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(top = 26.dp, bottom = 34.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                                    .background(if (isDarkUi) Color(0xFF594078) else Color(0xFFE9DDFB)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.DriveFileMove, null, tint = moveAccent,
                                    modifier = Modifier.size(32.dp))
                            }
                            Text(
                                "Move Document",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            "Choose a folder in ${allCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "this category"}. Personal and Shared access cannot be mixed inside a folder.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )

                        Column(
                            Modifier.fillMaxWidth().heightIn(max = 320.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val rootSelected = moveDocumentTargetChosen && moveDocumentTargetId == null
                            Surface(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple()
                                    ) {
                                        moveDocumentTargetId = null
                                        moveDocumentTargetChosen = true
                                    },
                                shape = RoundedCornerShape(16.dp),
                                color = if (rootSelected) moveAccent.copy(alpha = 0.16f)
                                    else if (isDarkUi) Color(0xFF30263B) else Color(0xFFF1EAF8),
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp, if (rootSelected) moveAccent else moveAccent.copy(alpha = 0.16f)
                                )
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = rootSelected,
                                        onClick = { moveDocumentTargetId = null; moveDocumentTargetChosen = true },
                                        colors = RadioButtonDefaults.colors(selectedColor = moveAccent)
                                    )
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("Category root", fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface)
                                        Text("Move out of the current folder",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }

                            orderedEligibleFolders.forEach { folder ->
                                val depth = generateSequence(folder.parentFolderId) { parentId ->
                                    eligibleFolders.firstOrNull { it.id == parentId }?.parentFolderId
                                }.take(8).count()
                                val selected = moveDocumentTargetChosen && moveDocumentTargetId == folder.id
                                Surface(
                                    modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = ripple()
                                        ) {
                                            moveDocumentTargetId = folder.id
                                            moveDocumentTargetChosen = true
                                        },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) moveAccent.copy(alpha = 0.16f)
                                        else if (isDarkUi) Color(0xFF30263B) else Color(0xFFF1EAF8),
                                    border = androidx.compose.foundation.BorderStroke(
                                        1.dp, if (selected) moveAccent else moveAccent.copy(alpha = 0.16f)
                                    )
                                ) {
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .padding(start = (12 + depth * 14).dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = selected,
                                            onClick = { moveDocumentTargetId = folder.id; moveDocumentTargetChosen = true },
                                            colors = RadioButtonDefaults.colors(selectedColor = moveAccent)
                                        )
                                        Icon(Icons.Outlined.FolderOpen, null, tint = moveAccent)
                                        Spacer(Modifier.width(10.dp))
                                        Text(folder.name, color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                            if (eligibleFolders.isEmpty()) {
                                Text(
                                    "No eligible folders. Create a folder in this category first.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { showMoveDocument = false; documentToMove = null },
                                enabled = !busyDocument,
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkUi) Color(0xFFDCC0F5) else Color(0xFFE9D5FA),
                                    contentColor = if (isDarkUi) Color(0xFF30203F) else Color(0xFF54217F)
                                )
                            ) {
                                Text("Cancel", fontWeight = FontWeight.SemiBold)
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        busyDocument = true
                                        try {
                                            repository.moveDocumentToFolder(vaultId, doc, moveDocumentTargetId)
                                            showMoveDocument = false
                                            documentToMove = null
                                            message = if (moveDocumentTargetId == null) "Document moved to category root."
                                                else "Document moved to folder."
                                        } catch (error: Exception) {
                                            message = error.localizedMessage ?: error.message ?: "Unable to move document."
                                        } finally { busyDocument = false }
                                    }
                                },
                                enabled = moveDocumentTargetChosen && !busyDocument,
                                modifier = Modifier.weight(1f).height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkUi) Color(0xFF9B28F4) else Color(0xFF8A35D1),
                                    contentColor = Color.White,
                                    disabledContainerColor = if (isDarkUi) Color(0xFF51445C) else Color(0xFFE5DCEB),
                                    disabledContentColor = if (isDarkUi) Color(0xFF9B8FA5) else Color(0xFF9A8FA3)
                                )
                            ) {
                                if (busyDocument) CircularProgressIndicator(Modifier.size(20.dp),
                                    color = Color.White, strokeWidth = 2.dp)
                                else Text("Move", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    selectedDocument?.takeIf { it.isDeleted }?.let { doc ->
        val categoryName = allCategories.firstOrNull { it.first == doc.categoryId }?.second
            ?: customCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "Other"
        val locationText = buildString {
            append("Documents / ")
            append(if (doc.scope == "SHARED") "Shared" else "Personal")
            val names = mutableListOf<String>()
            var cursor = doc.folderId
            val visited = mutableSetOf<String>()
            while (cursor != null && visited.add(cursor)) {
                val folder = folders.firstOrNull { it.id == cursor } ?: break
                names.add(0, folder.name)
                cursor = folder.parentFolderId
            }
            names.forEach { append(" / "); append(it) }
        }
        val deletedText = doc.deletedAt?.toDate()?.let {
            SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
        } ?: "—"
        val autoDeleteText = doc.purgeAt?.toDate()?.let {
            SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
        } ?: "—"
        val daysLeft = doc.purgeAt?.toDate()?.time?.let {
            kotlin.math.ceil((it - System.currentTimeMillis()).coerceAtLeast(0L) / 86400000.0).toInt()
        }
        val fileName = doc.originalFileName.ifBlank { documentDisplayNameV2New(doc) }
        val dialogSurface = if (isDarkUi) Color(0xFF21182B) else Color(0xFFF8F3FF)
        val dialogPanel = if (isDarkUi) Color(0xFF2B2036) else Color(0xFFEFE6F8)
        val dialogAccent = if (isDarkUi) Color(0xFFD3A0FF) else Color(0xFF7136B8)

        Dialog(
            onDismissRequest = { if (!busyDocument) selectedDocument = null },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = true
            )
        ) {
            Column(
                Modifier.fillMaxWidth(0.94f).widthIn(max = 560.dp)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(30.dp))
                    .background(dialogSurface)
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 15.dp.toPx())
                            cubicTo(width * 0.18f, height - 22.dp.toPx(), width * 0.34f, height - 1.dp.toPx(),
                                width * 0.55f, height - 9.dp.toPx())
                            cubicTo(width * 0.76f, height - 15.dp.toPx(), width * 0.88f, height - 23.dp.toPx(),
                                width, height - 15.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(backWave, if (isDarkUi) Color(0xFF542A73) else Color(0xFFD7B8EF))
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 7.dp.toPx())
                            cubicTo(width * 0.20f, height - 14.dp.toPx(), width * 0.38f, height - 1.dp.toPx(),
                                width * 0.56f, height - 5.dp.toPx())
                            cubicTo(width * 0.78f, height - 10.dp.toPx(), width * 0.90f, height - 13.dp.toPx(),
                                width, height - 7.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(frontWave, if (isDarkUi) Color(0xFF8846AC) else Color(0xFFE8D1F8))
                    }
                    .padding(start = 20.dp, top = 18.dp, end = 20.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "File Information",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    VaultDialogCloseButton(
                        onClick = { selectedDocument = null },
                        contentDescription = "Close file information"
                    )
                }

                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(dialogPanel).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    DocumentTypeIconNew(doc.contentType, Modifier.size(76.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val fileNameFontSize = when {
                            fileName.length > 60 -> 10.sp
                            fileName.length > 50 -> 11.sp
                            fileName.length > 40 -> 12.sp
                            fileName.length > 30 -> 14.sp
                            else -> MaterialTheme.typography.titleLarge.fontSize
                        }
                        Text(
                            fileName,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = fileNameFontSize,
                                lineHeight = (fileNameFontSize.value * 1.22f).sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            softWrap = true
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ScopePillV2New(doc, doc.ownerUid == memberUid, palette)
                            Surface(
                                shape = RoundedCornerShape(50.dp),
                                color = if (isDarkUi) Color(0xFF512331) else Color(0xFFFFE1E6)
                            ) {
                                val fileTypeLabel = documentTypeDisplayNameV2New(doc)
                                val fileTypeFontSize = when {
                                    fileTypeLabel.length > 16 -> 9.sp
                                    fileTypeLabel.length > 12 -> 10.sp
                                    fileTypeLabel.length > 9 -> 11.sp
                                    else -> 12.sp
                                }
                                Text(
                                    fileTypeLabel,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                    color = if (isDarkUi) Color(0xFFFFA0B4) else Color(0xFFB42345),
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontSize = fileTypeFontSize,
                                        lineHeight = (fileTypeFontSize.value * 1.15f).sp
                                    ),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }
                }

                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                        .background(dialogPanel)
                        .border(1.dp, dialogAccent.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                        .padding(horizontal = 14.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    @Composable
                    fun recycleInfoRow(label: String, value: String, icon: ImageVector, divider: Boolean = true) {
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = dialogAccent, modifier = Modifier.size(24.dp))
                            Text(
                                label,
                                modifier = Modifier.weight(1f),
                                color = dialogAccent,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                            if (label == "Location") {
                                Box(
                                    Modifier.weight(1.55f).horizontalScroll(rememberScrollState()),
                                    contentAlignment = Alignment.CenterEnd
                                ) {
                                    Text(
                                        value,
                                        modifier = Modifier.wrapContentWidth(),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                }
                            } else {
                                Text(
                                    value,
                                    modifier = Modifier.weight(1.55f),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.End,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (divider) HorizontalDivider(
                            Modifier.padding(start = 42.dp),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                        )
                    }
                    recycleInfoRow("Deleted On", deletedText, Icons.Outlined.CalendarToday)
                    recycleInfoRow("Auto Delete On", autoDeleteText, Icons.Outlined.History)
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Outlined.History, null, tint = dialogAccent, modifier = Modifier.size(24.dp))
                        Text("Days Left", Modifier.weight(1f), color = dialogAccent,
                            style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        val urgent = daysLeft != null && daysLeft < 5
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = when {
                                daysLeft == null -> MaterialTheme.colorScheme.surfaceVariant
                                urgent -> if (isDarkUi) Color(0xFF512331) else Color(0xFFFFE1E6)
                                else -> if (isDarkUi) Color(0xFF174D24) else Color(0xFFE1F5E7)
                            }
                        ) {
                            Text(
                                daysLeft?.let { if (it <= 0) "Due" else "$it days left" } ?: "—",
                                Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                color = when {
                                    daysLeft == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    urgent -> if (isDarkUi) Color(0xFFFFA0B4) else Color(0xFFB42345)
                                    else -> if (isDarkUi) Color(0xFF8BEA9B) else Color(0xFF21834A)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    HorizontalDivider(Modifier.padding(start = 42.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    recycleInfoRow("Location", locationText, Icons.Outlined.FolderOpen)
                    recycleInfoRow("Category", categoryName, Icons.Outlined.FolderOpen)
                    recycleInfoRow("Size", formatDocumentBytesNew(doc.sizeBytes),
                        Icons.Outlined.Description, divider = false)
                }
            }
        }
    }

    selectedDocument?.takeUnless { it.isDeleted }?.let { doc ->
        ModalBottomSheet(
            onDismissRequest = { if (!busyDocument) selectedDocument = null },
            containerColor = if (isDarkUi) Color(0xFF1D1725) else Color(0xFFF7F1FC),
            dragHandle = null
        ) {
            Column(
                Modifier.fillMaxWidth().then(
                    if (doc.isDeleted) Modifier.padding(horizontal = 20.dp).padding(bottom = 28.dp)
                    else Modifier
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (doc.isDeleted) {
                    val categoryName = allCategories.firstOrNull { it.first == doc.categoryId }?.second
                        ?: customCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "Other"
                    val originalLocation = buildString {
                        append("Documents / ")
                        append(if (doc.scope == "SHARED") "Shared" else "Personal")
                        val folderNames = mutableListOf<String>()
                        var folderCursor = doc.folderId
                        val visitedFolderIds = mutableSetOf<String>()
                        while (folderCursor != null && visitedFolderIds.add(folderCursor)) {
                            val folder = folders.firstOrNull { it.id == folderCursor } ?: break
                            folderNames.add(0, folder.name)
                            folderCursor = folder.parentFolderId
                        }
                        folderNames.forEach { append(" / "); append(it) }
                    }
                    val deletedAtText = doc.deletedAt?.toDate()?.let {
                        SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
                    } ?: "—"
                    val purgeAtText = doc.purgeAt?.toDate()?.let {
                        SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
                    } ?: "—"
                    val remainingDays = doc.purgeAt?.toDate()?.time?.let {
                        kotlin.math.ceil((it - System.currentTimeMillis()).coerceAtLeast(0L) / 86400000.0).toInt()
                    }
                    val typeLabel = documentTypeDisplayNameV2New(doc)
                    Column(
                        Modifier.fillMaxWidth().padding(horizontal = 4.dp).padding(bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Surface(
                                Modifier.width(42.dp).height(5.dp),
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                            ) {}
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DocumentTypeIconNew(doc.contentType, Modifier.size(64.dp))
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                val displayFileName = doc.originalFileName.ifBlank { documentDisplayNameV2New(doc) }
                                Text(
                                    displayFileName,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = when {
                                            displayFileName.length > 50 -> 15.sp
                                            displayFileName.length > 38 -> 17.sp
                                            else -> MaterialTheme.typography.titleLarge.fontSize
                                        }
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    softWrap = true
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ScopePillV2New(doc, doc.ownerUid == memberUid, documentPaletteV2New(isDarkUi))
                                    val typeBadgeColors = when {
                                        doc.contentType.contains("pdf", true) ->
                                            (if (isDarkUi) Color(0xFF4A2020) else Color(0xFFFFE3E3)) to
                                                (if (isDarkUi) Color(0xFFFF9A9A) else Color(0xFFC42020))
                                        doc.contentType.startsWith("image/") ->
                                            (if (isDarkUi) Color(0xFF1E3350) else Color(0xFFDDEBFF)) to
                                                (if (isDarkUi) Color(0xFF9CC4FF) else Color(0xFF1D63C2))
                                        doc.contentType.contains("spreadsheet", true) ||
                                            doc.contentType.contains("excel", true) || doc.contentType.contains("sheet", true) ->
                                            (if (isDarkUi) Color(0xFF1B3A2A) else Color(0xFFDDF4E5)) to
                                                (if (isDarkUi) Color(0xFF9BE3BA) else Color(0xFF13733F))
                                        else ->
                                            (if (isDarkUi) Color(0xFF302447) else Color(0xFFEBE2FF)) to
                                                (if (isDarkUi) Color(0xFFCDB5FF) else Color(0xFF5B2FB5))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = typeBadgeColors.first
                                    ) {
                                        Text(
                                            typeLabel,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = typeBadgeColors.second,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            VaultDialogCloseButton(
                                onClick = { selectedDocument = null },
                                contentDescription = "Close file information"
                            )
                        }
                        Column(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isDarkUi) Color(0xFF241C30) else palette.surface)
                                .border(
                                    1.dp,
                                    documentAccent.copy(alpha = if (isDarkUi) 0.42f else 0.22f),
                                    RoundedCornerShape(20.dp)
                                ),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            @Composable
                            fun detailRow(
                                label: String,
                                value: String,
                                icon: ImageVector,
                                showDivider: Boolean = true
                            ) {
                                Row(
                                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        tint = if (isDarkUi) Color(0xFFD2A8FF) else documentAccent,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        label,
                                        modifier = Modifier.weight(1f),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (isDarkUi) Color(0xFFD2A8FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        value,
                                        modifier = Modifier.weight(1.6f),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (showDivider) HorizontalDivider(
                                    Modifier.padding(start = 54.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                                )
                            }

                            detailRow("Deleted On", deletedAtText, Icons.Outlined.CalendarToday)
                            detailRow("Auto Delete On", purgeAtText, Icons.Outlined.History)

                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 15.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    Icons.Outlined.History,
                                    contentDescription = null,
                                    tint = if (isDarkUi) Color(0xFFD2A8FF) else documentAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    "Days Left",
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (isDarkUi) Color(0xFFD2A8FF) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                val isUrgentRetention = remainingDays != null && remainingDays < 5
                                val retentionBadgeBackground = when {
                                    remainingDays == null -> MaterialTheme.colorScheme.surfaceVariant
                                    isUrgentRetention -> if (isDarkUi) Color(0xFF512331) else Color(0xFFFFE1E6)
                                    else -> if (isDarkUi) Color(0xFF174D24) else Color(0xFFE1F5E7)
                                }
                                val retentionBadgeForeground = when {
                                    remainingDays == null -> MaterialTheme.colorScheme.onSurfaceVariant
                                    isUrgentRetention -> if (isDarkUi) Color(0xFFFFA0B4) else Color(0xFFB42345)
                                    else -> if (isDarkUi) Color(0xFF8BEA9B) else Color(0xFF21834A)
                                }
                                Surface(
                                    shape = RoundedCornerShape(50.dp),
                                    color = retentionBadgeBackground
                                ) {
                                    Text(
                                        remainingDays?.let {
                                            if (it <= 0) "Due" else "$it days left"
                                        } ?: "—",
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        color = retentionBadgeForeground,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            HorizontalDivider(
                                Modifier.padding(start = 54.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                            detailRow("Location", originalLocation, Icons.Outlined.FolderOpen)
                            detailRow("Category", categoryName, Icons.Outlined.FolderOpen)
                            detailRow(
                                "Size",
                                formatDocumentBytesNew(doc.sizeBytes),
                                Icons.Outlined.Description,
                                showDivider = false
                            )
                        }
                        if (doc.scope != "SHARED" && doc.ownerUid == memberUid) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                modifier = Modifier.weight(1f).height(58.dp),
                                enabled = !busyDocument && doc.ownerUid == memberUid,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkUi) Color(0xFFB86AE8) else documentAccent,
                                    contentColor = Color(0xFF180F20)
                                ),
                                onClick = {
                                    scope.launch {
                                        busyDocument = true
                                        isRestoringFromRecycleBin = true
                                        recycleBinProgressTitle = "Restoring document"
                                        recycleBinMoveFileName = doc.originalFileName.ifBlank { doc.title }
                                        try {
                                            repository.restore(vaultId, doc.id)
                                            selectedDocument = null
                                            message = "Document restored."
                                        } catch (error: Exception) {
                                            message = error.localizedMessage ?: error.message ?: "Restore failed."
                                        } finally {
                                            isRestoringFromRecycleBin = false
                                            recycleBinMoveFileName = ""
                                            busyDocument = false
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Outlined.Restore, null)
                                Spacer(Modifier.width(7.dp))
                                Text("Restore", fontWeight = FontWeight.Bold)
                            }
                            Button(
                                modifier = Modifier.weight(1.35f).height(58.dp),
                                enabled = !busyDocument && doc.ownerUid == memberUid,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDarkUi) Color(0xFF5B203B) else Color(0xFFFFE3EA),
                                    contentColor = if (isDarkUi) Color(0xFFFF9BB2) else Color(0xFFB42345)
                                ),
                                onClick = { permanentDeleteTarget = doc }
                            ) {
                                Icon(Icons.Outlined.DeleteForever, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    "Delete Permanently",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = MaterialTheme.typography.labelMedium.fontSize,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                        }
                    }
                } else {
                    val fileName = doc.originalFileName.ifBlank { doc.title }
                    val fileIcon = when {
                        doc.contentType.contains("pdf", true) -> Icons.Outlined.PictureAsPdf
                        doc.contentType.startsWith("image/") -> Icons.Outlined.Image
                        else -> Icons.Outlined.InsertDriveFile
                    }
                    val favourite = doc.favouriteUids[memberUid] == true
                    val sheetBackground = if (isDarkUi) Color(0xFF1D1725) else Color(0xFFF7F1FC)
                    val actionCardBackground = if (isDarkUi) Color(0xFF2B2135) else Color(0xFFFFFFFF)
                    val accent = if (isDarkUi) Color(0xFFD4A1FF) else documentAccent
                    val muted = if (isDarkUi) Color(0xFFD0C4D9) else MaterialTheme.colorScheme.onSurfaceVariant
                    val danger = if (isDarkUi) Color(0xFFFF9BB2) else MaterialTheme.colorScheme.error

                    @Composable
                    fun quickAction(modifier: Modifier, icon: ImageVector, label: String, enabled: Boolean = true, onClick: () -> Unit) {
                        Column(
                            modifier = modifier.clip(RoundedCornerShape(18.dp))
                                .background(if (isDarkUi) Color(0xFF34263F) else Color(0xFFECE1F8))
                                .clickable(enabled = enabled, onClick = onClick)
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = if (enabled) accent else muted.copy(alpha = 0.45f),
                                modifier = Modifier.size(25.dp))
                            Text(label, color = if (enabled) MaterialTheme.colorScheme.onSurface else muted,
                                style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                        }
                    }

                    @Composable
                    fun actionCard(icon: ImageVector, title: String, subtitle: String, tint: Color = accent,
                                   trailing: Boolean = false, onClick: () -> Unit) {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                .background(actionCardBackground)
                                .clickable(enabled = !busyDocument, onClick = onClick)
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(26.dp))
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(title, color = if (tint == danger) danger else MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(subtitle, color = muted, style = MaterialTheme.typography.bodySmall)                            }
                            if (trailing) Icon(Icons.Outlined.ChevronRight, null, tint = muted)
                        }
                    }

                    Box(
                        Modifier.fillMaxWidth()
                            .background(sheetBackground)
                    ) {
                        Column(
                            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                                .padding(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 42.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.align(Alignment.CenterHorizontally).width(42.dp).height(4.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (isDarkUi) Color(0xFFD7B9EB) else Color(0xFFB69ACB))
                            )
                            Row(
                                Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    Modifier.size(76.dp).clip(RoundedCornerShape(22.dp))
                                        .background(if (isDarkUi) Color(0xFF243C5C) else Color(0xFFDCEBFF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(fileIcon, null, tint = if (isDarkUi) Color(0xFF9CC4FF) else Color(0xFF2468C5),
                                        modifier = Modifier.size(38.dp))
                                }
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Text(
                                        fileName,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 3,
                                        softWrap = true,
                                        overflow = TextOverflow.Clip
                                    )
                                    Text(
                                        "${formatDocumentBytesNew(doc.sizeBytes)}  •  ${doc.originalFileName.substringAfterLast('.', "").uppercase(Locale.ROOT).ifBlank { documentTypeDisplayNameV2New(doc) }}",
                                        color = muted,
                                        style = MaterialTheme.typography.bodySmall,
                                        maxLines = 1
                                    )
                                }
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                quickAction(Modifier.weight(1f), Icons.Outlined.Visibility, "Preview",
                                    enabled = !busyDocument && !doc.isDeleted &&
                                        (doc.contentType.startsWith("image/") || doc.contentType.contains("pdf", true) ||
                                            doc.originalFileName.endsWith(".pdf", true))) { previewDocument(doc) }
                                quickAction(Modifier.weight(1f), Icons.Outlined.Download, "Download", !busyDocument && !doc.isDeleted) {
                                    downloadDocument(doc)
                                }
                                if (doc.ownerUid == memberUid && !doc.isDeleted) {
                                    quickAction(Modifier.weight(1f), Icons.Outlined.Edit, "Edit", !busyDocument) {
                                        editTitle = doc.title
                                        editDescription = doc.description
                                        editCategory = doc.categoryId
                                        editScope = doc.scope
                                        editingDocument = doc
                                        selectedDocument = null
                                    }
                                }
                                quickAction(Modifier.weight(1f), Icons.Outlined.Share, "Share", !busyDocument && !doc.isDeleted) {
                                    shareDocument(doc)
                                }
                                quickAction(Modifier.weight(1f), Icons.Outlined.Info, "Details", !busyDocument) { showDocumentDetails = true }
                            }

                            if (!doc.isDeleted) {
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp))
                                        .background(actionCardBackground)
                                        .clickable(enabled = !busyDocument) {
                                            toggleFavourite(doc)
                                            selectedDocument = null
                                        }
                                        .padding(horizontal = 16.dp, vertical = 17.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    Icon(Icons.Outlined.Favorite, null,
                                        tint = if (favourite) Color(0xFFFF83B5) else accent,
                                        modifier = Modifier.size(27.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(if (favourite) "Remove from Favourites" else "Add to Favourites",
                                            color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
                                        Text("Only your account's Favourite list is changed", color = muted,
                                            style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (favourite) {
                                        Icon(Icons.Filled.CheckCircle, null, tint = Color(0xFFFF83B5))
                                    } else {
                                        Icon(Icons.Outlined.ChevronRight, null, tint = muted)
                                    }
                                }
                                if (doc.ownerUid == memberUid) {
                                    actionCard(
                                        Icons.Outlined.People,
                                        "Change Access",
                                        if (doc.scope == "SHARED") "Shared with household members" else "Only you can access this document",
                                        trailing = true
                                    ) {
                                        accessDocument = doc
                                        accessScope = doc.scope
                                        selectedDocument = null
                                    }
                                    actionCard(
                                        Icons.Outlined.FolderOpen,
                                        "Move to Folder",
                                        "Organise this file inside a folder in the same category",
                                        trailing = true
                                    ) {
                                        documentToMove = doc
                                        moveDocumentTargetId = doc.folderId
                                        moveDocumentTargetChosen = false
                                        selectedDocument = null
                                        showMoveDocument = true
                                    }
                                    actionCard(
                                        Icons.Outlined.Delete,
                                        "Move to Recycle Bin",
                                        "Keep it recoverable for 30 days",
                                        tint = danger
                                    ) {
                                        scope.launch {
                                            busyDocument = true
                                            isMovingToRecycleBin = true
                                            recycleBinMoveFileName = doc.originalFileName.ifBlank { doc.title }
                                            try {
                                                repository.moveToRecycleBin(vaultId, doc)
                                                selectedDocument = null
                                                message = "Moved to Recycle Bin. Retained for 30 days."
                                            } catch (error: Exception) {
                                                message = error.localizedMessage ?: error.message ?: "Delete failed."
                                            } finally {
                                                isMovingToRecycleBin = false
                                                busyDocument = false
                                            }
                                        }
                                    }
                                }
                            } else if (doc.ownerUid == memberUid) {
                                actionCard(Icons.Outlined.Restore, "Restore Document", "Return this document to its original location") {
                                    scope.launch {
                                        busyDocument = true
                                        isRestoringFromRecycleBin = true
                                        recycleBinProgressTitle = "Restoring document"
                                        recycleBinMoveFileName = doc.originalFileName.ifBlank { doc.title }
                                        try {
                                            repository.restore(vaultId, doc.id)
                                            selectedDocument = null
                                            message = "Document restored."
                                        } catch (error: Exception) {
                                            message = error.localizedMessage ?: error.message ?: "Restore failed."
                                        } finally {
                                            isRestoringFromRecycleBin = false
                                            recycleBinMoveFileName = ""
                                            busyDocument = false
                                        }
                                    }
                                }
                                actionCard(Icons.Outlined.DeleteForever, "Delete Permanently", "This action cannot be undone", tint = danger) {
                                    permanentDeleteTarget = doc
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDocumentPreview && previewBitmap != null) {
        val previewDoc = selectedDocument
        val previewDark = isDarkUi
        val previewSurface = if (previewDark) Color(0xFF1B1024) else Color(0xFFFBF7FF)
        val previewCard = if (previewDark) Color(0xFF291A35) else Color(0xFFF2EAF9)
        val previewAccent = if (previewDark) Color(0xFFDDA7FF) else Color(0xFF7435B5)
        val previewMuted = if (previewDark) Color(0xFFBDB0C9) else Color(0xFF756780)
        val previewBackWave = if (previewDark) Color(0xFF713B96) else Color(0xFFD7B8EF)
        val previewFrontWave = if (previewDark) Color(0xFF9A49C5) else Color(0xFFE8D1F8)

        Dialog(
            onDismissRequest = { showDocumentPreview = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
            )
        ) {
            Column(
                Modifier
                    .then(
                        if (previewExpanded) Modifier.fillMaxSize()
                        else Modifier.fillMaxWidth(0.94f).fillMaxHeight(0.90f)
                    )
                    .clip(RoundedCornerShape(30.dp))
                    .background(previewSurface)
                    .border(1.dp, previewAccent.copy(alpha = 0.48f), RoundedCornerShape(30.dp))
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        // Option G – Mini Wave: compact, smooth, overlapping layers.
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 14.dp.toPx())
                            cubicTo(
                                width * 0.18f, height - 22.dp.toPx(),
                                width * 0.34f, height - 7.dp.toPx(),
                                width * 0.54f, height - 13.dp.toPx()
                            )
                            cubicTo(
                                width * 0.74f, height - 19.dp.toPx(),
                                width * 0.88f, height - 23.dp.toPx(),
                                width, height - 14.dp.toPx()
                            )
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(backWave, previewBackWave)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 8.dp.toPx())
                            cubicTo(
                                width * 0.20f, height - 14.dp.toPx(),
                                width * 0.38f, height - 5.dp.toPx(),
                                width * 0.56f, height - 8.dp.toPx()
                            )
                            cubicTo(
                                width * 0.76f, height - 12.dp.toPx(),
                                width * 0.90f, height - 15.dp.toPx(),
                                width, height - 8.dp.toPx()
                            )
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(frontWave, previewFrontWave)
                    }
                    .padding(start = 18.dp, top = 18.dp, end = 18.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                            .background(previewAccent.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.InsertDriveFile, null, tint = previewAccent, modifier = Modifier.size(30.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(
                            previewTitle.ifBlank { "Document preview" },
                            modifier = Modifier.fillMaxWidth().basicMarquee(iterations = Int.MAX_VALUE),
                            maxLines = 1,
                            overflow = TextOverflow.Clip,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            buildString {
                                append(if (previewPageCount > 1) "PDF" else "Image")
                                if (previewPageCount > 1) append("  •  $previewPageCount pages")
                                previewDoc?.let { append("  •  ${formatDocumentBytesNew(it.sizeBytes)}") }
                            },
                            color = previewMuted,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Surface(
                        modifier = Modifier.size(46.dp).clip(CircleShape).clickable {
                            previewExpanded = !previewExpanded
                        },
                        shape = CircleShape,
                        color = previewAccent.copy(alpha = 0.18f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, previewAccent.copy(alpha = 0.55f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(if (previewExpanded) "↙" else "↗", color = previewAccent, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }

                Box(
                    Modifier.weight(1f).fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(previewCard)
                        .border(1.dp, previewAccent.copy(alpha = 0.35f), RoundedCornerShape(22.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = previewBitmap!!,
                        contentDescription = "Document preview",
                        modifier = Modifier.fillMaxSize().graphicsLayer { rotationZ = previewRotation },
                        contentScale = ContentScale.Fit
                    )
                }

                if (previewPageCount > 1) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            modifier = Modifier.weight(1f).height(54.dp),
                            enabled = previewPageIndex > 0,
                            onClick = { selectedDocument?.let { previewDocument(it, previewPageIndex - 1) } },
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = previewAccent),
                            border = androidx.compose.foundation.BorderStroke(1.dp, previewAccent.copy(alpha = 0.35f))
                        ) {
                            Icon(Icons.Outlined.ChevronRight, null, modifier = Modifier.rotate(180f))
                            Spacer(Modifier.width(6.dp))
                            Text("Previous")
                        }
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = previewAccent.copy(alpha = 0.18f)
                        ) {
                            Text(
                                "Page ${previewPageIndex + 1} of $previewPageCount",
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 15.dp),
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                        Button(
                            modifier = Modifier.weight(1f).height(54.dp),
                            enabled = previewPageIndex < previewPageCount - 1,
                            onClick = { selectedDocument?.let { previewDocument(it, previewPageIndex + 1) } },
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = previewAccent.copy(alpha = 0.24f),
                                contentColor = previewAccent,
                                disabledContainerColor = previewCard,
                                disabledContentColor = previewMuted
                            )
                        ) {
                            Text("Next")
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Outlined.ChevronRight, null)
                        }
                    }
                }

                Row(
                    Modifier.fillMaxWidth().padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable {
                            previewRotation = (previewRotation + 90f) % 360f
                        }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.History, contentDescription = "Rotate", tint = previewAccent, modifier = Modifier.size(26.dp))
                        Text("Rotate", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                    }
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable {
                            previewDoc?.let {
                                showDocumentPreview = false
                                shareDocument(it)
                            }
                        }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share", tint = previewAccent, modifier = Modifier.size(26.dp))
                        Text("Share", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                    }
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).clickable {
                            previewDoc?.let {
                                showDocumentPreview = false
                                downloadDocument(it)
                            }
                        }.padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = "Download", tint = previewAccent, modifier = Modifier.size(26.dp))
                        Text("Download", color = MaterialTheme.colorScheme.onSurface, style = MaterialTheme.typography.labelLarge)
                    }
                    Button(
                        modifier = Modifier.weight(1.35f).height(54.dp),
                        onClick = { showDocumentPreview = false },
                        shape = RoundedCornerShape(28.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (previewDark) Color(0xFFDDB7F5) else Color(0xFF873BC1),
                            contentColor = if (previewDark) Color(0xFF24152E) else Color.White
                        )
                    ) {
                        Text("Close", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    if (isMovingToRecycleBin || isRestoringFromRecycleBin || isEmptyingRecycleBin || isMovingFolder || isRenamingFolder) {
        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            val darkMoveUi = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val moveAccent = if (darkMoveUi) Color(0xFFD6A5FF) else Color(0xFF7438B8)
            val moveTrack = if (darkMoveUi) Color(0xFF49385C) else Color(0xFFE5D7F5)
            val progressSurface = if (darkMoveUi) Color(0xFF241B30) else Color(0xFFF8F3FF)
            val progressWaveBack = if (darkMoveUi) Color(0xFF542A73) else Color(0xFFD7B8EF)
            val progressWaveFront = if (darkMoveUi) Color(0xFF8846AC) else Color(0xFFE8D1F8)
            Column(
                Modifier.fillMaxWidth(0.88f).widthIn(max = 420.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(progressSurface)
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 15.dp.toPx())
                            cubicTo(width * 0.18f, height - 22.dp.toPx(), width * 0.34f, height - 1.dp.toPx(), width * 0.55f, height - 9.dp.toPx())
                            cubicTo(width * 0.76f, height - 15.dp.toPx(), width * 0.88f, height - 23.dp.toPx(), width, height - 15.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(backWave, progressWaveBack)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 7.dp.toPx())
                            cubicTo(width * 0.20f, height - 14.dp.toPx(), width * 0.38f, height - 1.dp.toPx(), width * 0.56f, height - 5.dp.toPx())
                            cubicTo(width * 0.78f, height - 10.dp.toPx(), width * 0.90f, height - 13.dp.toPx(), width, height - 7.dp.toPx())
                            lineTo(width, height); lineTo(0f, height); close()
                        }
                        drawPath(frontWave, progressWaveFront)
                    }
                    .padding(start = 24.dp, top = 24.dp, end = 24.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    when {
                        isMovingFolder || isRenamingFolder || isRestoringFromRecycleBin || isEmptyingRecycleBin -> recycleBinProgressTitle
                        else -> "Moving to Recycle Bin"
                    },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface
                )
                Text(recycleBinMoveFileName, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2,
                    overflow = TextOverflow.Ellipsis)
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)),
                    color = moveAccent, trackColor = moveTrack
                )
                Text(
                    when {
                        isMovingFolder -> "Moving folder…"
                        isRenamingFolder -> "Renaming folder…"
                        isRestoringFromRecycleBin -> "Restoring…"
                        isEmptyingRecycleBin && recycleBinProgressTitle == "Deleting Folder" -> "Deleting folder…"
                        else -> "Please wait…"
                    },
                    style = MaterialTheme.typography.labelLarge, color = moveAccent
                )
            }
        }
    }

    if (isDownloadingFile) {
        val total = downloadTotalBytes
        val progressValue = if (total > 0L) {
            (downloadTransferredBytes.toFloat() / total.toFloat()).coerceIn(0f, 1f)
        } else 0f
        val darkDownloadUi = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val dialogBackground = if (darkDownloadUi) Color(0xFF211B2B) else Color(0xFFF8F3FF)
        val downloadAccent = if (darkDownloadUi) Color(0xFFD6A5FF) else Color(0xFF7438B8)
        val downloadTrack = if (darkDownloadUi) Color(0xFF49385C) else Color(0xFFE5D7F5)
        val waveColor = if (darkDownloadUi) Color(0xFF563273) else Color(0xFFE5D1F7)
        val fileTypeLabel = downloadingFileType
        val (fileIconBackground, fileIconTint, downloadFileIcon) = when {
            fileTypeLabel == "PDF" -> Triple(
                if (darkDownloadUi) Color(0xFF4A2020) else Color(0xFFFFE3E3),
                if (darkDownloadUi) Color(0xFFFF9A9A) else Color(0xFFC42020),
                Icons.Outlined.PictureAsPdf
            )
            fileTypeLabel in setOf("JPG", "JPEG", "PNG", "GIF", "WEBP", "IMAGE") -> Triple(
                if (darkDownloadUi) Color(0xFF1E3350) else Color(0xFFDDEBFF),
                if (darkDownloadUi) Color(0xFF9CC4FF) else Color(0xFF1D63C2),
                Icons.Outlined.Image
            )
            fileTypeLabel in setOf("XLS", "XLSX", "CSV") -> Triple(
                if (darkDownloadUi) Color(0xFF1B3A2A) else Color(0xFFDDF4E5),
                if (darkDownloadUi) Color(0xFF9BE3BA) else Color(0xFF13733F),
                Icons.Outlined.Description
            )
            fileTypeLabel in setOf("DOC", "DOCX", "RTF") -> Triple(
                if (darkDownloadUi) Color(0xFF1E3350) else Color(0xFFDDEBFF),
                if (darkDownloadUi) Color(0xFF9CC4FF) else Color(0xFF1D63C2),
                Icons.Outlined.Description
            )
            else -> Triple(
                if (darkDownloadUi) Color(0xFF302447) else Color(0xFFEBE2FF),
                if (darkDownloadUi) Color(0xFFCDB5FF) else Color(0xFF5B2FB5),
                Icons.Outlined.InsertDriveFile
            )
        }

        Dialog(
            onDismissRequest = { },
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .widthIn(max = 620.dp)
                    .clip(RoundedCornerShape(34.dp))
                    .background(dialogBackground)
                    .drawBehind {
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - 12.dp.toPx())
                            cubicTo(size.width * 0.20f, size.height - 15.dp.toPx(), size.width * 0.38f, size.height - 9.dp.toPx(), size.width * 0.56f, size.height - 10.dp.toPx())
                            cubicTo(size.width * 0.75f, size.height - 13.dp.toPx(), size.width * 0.88f, size.height - 14.dp.toPx(), size.width, size.height - 11.dp.toPx())
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - 6.dp.toPx())
                            cubicTo(size.width * 0.20f, size.height - 9.dp.toPx(), size.width * 0.39f, size.height - 4.dp.toPx(), size.width * 0.57f, size.height - 5.dp.toPx())
                            cubicTo(size.width * 0.76f, size.height - 8.dp.toPx(), size.width * 0.89f, size.height - 9.dp.toPx(), size.width, size.height - 6.dp.toPx())
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(
                            backWave,
                            if (darkDownloadUi) Color(0xFF633184) else Color(0xFFD9B9F0)
                        )
                        drawPath(
                            frontWave,
                            if (darkDownloadUi) Color(0xFF9A49C5) else Color(0xFFE9D2FA)
                        )
                    }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, top = 24.dp, end = 20.dp, bottom = 26.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = fileIconBackground
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    downloadFileIcon,
                                    contentDescription = "$fileTypeLabel document",
                                    tint = fileIconTint,
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                when (downloadingOperation) {
                                    "PREVIEW" -> "Preparing Document Preview"
                                    "OPEN" -> "Preparing to Open Document"
                                    "SHARE" -> "Preparing Document to Share"
                                    else -> "Downloading Document"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Visible
                            )
                            Text(
                                downloadingFileName,
                                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                "$fileTypeLabel  •  ${if (total > 0L) formatDocumentBytesNew(total) else "Calculating size…"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.weight(1f).height(12.dp)
                                    .background(downloadTrack, RoundedCornerShape(50))
                            ) {
                                if (progressValue > 0f) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(progressValue)
                                            .fillMaxHeight()
                                            .shadow(
                                                elevation = 12.dp,
                                                shape = RoundedCornerShape(50),
                                                ambientColor = if (darkDownloadUi) Color(0xFFB84CFF) else Color(0xFF9A49C5),
                                                spotColor = if (darkDownloadUi) Color(0xFFE5A2FF) else Color(0xFFB66AE8)
                                            )
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.horizontalGradient(
                                                    colors = if (darkDownloadUi) listOf(
                                                        Color(0xFF9A35D8), Color(0xFFD45BFF), Color(0xFFF0A6FF)
                                                    ) else listOf(
                                                        Color(0xFF8A35D1), Color(0xFFB65BE8), Color(0xFFD69BFF)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                            Text(
                                "${(progressValue * 100).toInt()}%",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = null,
                                    tint = downloadAccent, modifier = Modifier.size(22.dp))
                                Text(
                                    when {
                                        total <= 0L -> when (downloadingOperation) {
                                            "PREVIEW" -> "Preparing preview…"
                                            "OPEN" -> "Downloading to open…"
                                            "SHARE" -> "Preparing to share…"
                                            else -> "Downloading…"
                                        }
                                        downloadingOperation == "PREVIEW" -> "Downloading for preview"
                                        downloadingOperation == "OPEN" -> "Downloading to open"
                                        downloadingOperation == "SHARE" -> "Preparing to share"
                                        else -> "Downloading"
                                    },
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                "${formatDocumentBytesNew(downloadTransferredBytes)} of ${if (total > 0L) formatDocumentBytesNew(total) else "—"}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        HorizontalDivider(color = downloadTrack.copy(alpha = 0.75f), thickness = 1.dp)
                        val etaSeconds = if (downloadSpeedBytesPerSecond > 0L && total > downloadTransferredBytes) {
                            ((total - downloadTransferredBytes) / downloadSpeedBytesPerSecond).coerceAtLeast(0L)
                        } else null
                        val etaText = etaSeconds?.let {
                            String.format(Locale.ROOT, "%02d:%02d", it / 60L, it % 60L)
                        } ?: if (downloadTransferredBytes >= total && total > 0L) "00:00" else "Calculating…"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Row(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Outlined.Download, contentDescription = "Download speed",
                                    tint = downloadAccent, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    if (downloadSpeedBytesPerSecond > 0L) "${formatDocumentBytesNew(downloadSpeedBytesPerSecond)}/s"
                                    else "Calculating speed…",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Box(Modifier.width(1.dp).height(30.dp).background(downloadTrack))
                            Row(
                                modifier = Modifier.weight(1f).padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Outlined.Schedule, contentDescription = "Estimated time remaining",
                                    tint = downloadAccent, modifier = Modifier.size(22.dp))
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    "ETA: $etaText",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Button(
                        onClick = { if (!isSavingDownloadedFile) activeDocumentTransferJob?.cancel() },
                        enabled = !isSavingDownloadedFile && activeDocumentTransferJob?.isActive == true,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 88.dp).height(48.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD9B9F2),
                            contentColor = Color(0xFF21182B),
                            disabledContainerColor = Color(0xFFD9B9F2).copy(alpha = 0.65f),
                            disabledContentColor = Color(0xFF21182B).copy(alpha = 0.75f)
                        )
                    ) {
                        if (isSavingDownloadedFile) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF21182B)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Finishing download", fontWeight = FontWeight.Bold)
                        } else {
                            Text("Cancel", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }

    if (showEmptyRecycleBinConfirm) {
        val emptyBinDialogSurface = if (isDarkUi) Color(0xFF160B20) else Color(0xFFFBF7FF)
        val emptyBinTitleColor = if (isDarkUi) Color(0xFFFFF8FF) else Color(0xFF24152F)
        val emptyBinBodyColor = if (isDarkUi) Color(0xFFD8CBE4) else Color(0xFF665A70)
        val emptyBinAccent = if (isDarkUi) Color(0xFFD18AFF) else Color(0xFF873AC2)
        val emptyBinWaveBack = if (isDarkUi) Color(0xFF70249C) else Color(0xFFD7B8EF)
        val emptyBinWaveFront = if (isDarkUi) Color(0xFF9B31CF) else Color(0xFFE8D1F8)
        val emptyBinConfirmSurface = if (isDarkUi) Color(0xFFE7B8FF) else Color(0xFF873AC2)
        val emptyBinConfirmText = if (isDarkUi) Color(0xFF261431) else Color.White
        Dialog(
            onDismissRequest = { if (!busyDocument) showEmptyRecycleBinConfirm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier.fillMaxWidth(0.94f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(emptyBinDialogSurface)
                    .drawBehind {
                        // Option G – Mini Wave footer, matching the approved preview/dialog baseline.
                        val waveHeight = 22.dp.toPx()
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.78f)
                            cubicTo(size.width * 0.24f, size.height - waveHeight * 1.35f,
                                size.width * 0.36f, size.height - waveHeight * 0.05f,
                                size.width * 0.58f, size.height - waveHeight * 0.45f)
                            cubicTo(size.width * 0.78f, size.height - waveHeight * 0.85f,
                                size.width * 0.86f, size.height - waveHeight * 1.18f,
                                size.width, size.height - waveHeight * 0.62f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(backWave, emptyBinWaveBack)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.38f)
                            cubicTo(size.width * 0.22f, size.height - waveHeight * 0.85f,
                                size.width * 0.42f, size.height - waveHeight * 0.02f,
                                size.width * 0.62f, size.height - waveHeight * 0.28f)
                            cubicTo(size.width * 0.80f, size.height - waveHeight * 0.50f,
                                size.width * 0.88f, size.height - waveHeight * 0.68f,
                                size.width, size.height - waveHeight * 0.32f)
                            lineTo(size.width, size.height)
                            lineTo(0f, size.height)
                            close()
                        }
                        drawPath(frontWave, emptyBinWaveFront)
                    }
                    .border(1.5.dp, emptyBinAccent, RoundedCornerShape(30.dp))
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .padding(top = 30.dp, bottom = 38.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "Empty Recycle Bin?",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        fontWeight = FontWeight.Bold,
                        color = emptyBinTitleColor,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(24.dp))
                    Text(
                        "All deleted documents and files will be\npermanently removed. This cannot be undone.",
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = emptyBinBodyColor,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp,
                        fontSize = 13.sp,
                        softWrap = true,
                        maxLines = 2
                    )

                    Spacer(Modifier.height(36.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showEmptyRecycleBinConfirm = false },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(50),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, emptyBinAccent),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = emptyBinAccent,
                                disabledContentColor = emptyBinAccent.copy(alpha = 0.5f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    busyDocument = true
                                    isEmptyingRecycleBin = true
                                    recycleBinProgressTitle = "Emptying Recycle Bin"
                                    recycleBinMoveFileName = "Deleting all recycled documents"
                                    try {
                                        val count = repository.emptyRecycleBin(vaultId)
                                        showEmptyRecycleBinConfirm = false
                                        selectedDocument = null
                                        selectedDocumentIds.clear()
                                        selectionMode = false
                                        message = if (count == 0) "Recycle Bin is already empty." else "$count document(s) permanently deleted."
                                    } catch (error: FirebaseFunctionsException) {
                                        message = if (error.code == FirebaseFunctionsException.Code.NOT_FOUND) {
                                            "The Empty Recycle Bin Firebase function is not deployed to the active project. Run: firebase deploy --only functions --project personalvault2-development"
                                        } else {
                                            error.localizedMessage ?: "Unable to empty Recycle Bin."
                                        }
                                    } catch (error: Exception) {
                                        message = error.localizedMessage ?: error.message ?: "Unable to empty Recycle Bin."
                                    } finally {
                                        isEmptyingRecycleBin = false
                                        recycleBinMoveFileName = ""
                                        busyDocument = false
                                    }
                                }
                            },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(52.dp),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = emptyBinConfirmSurface,
                                contentColor = emptyBinConfirmText,
                                disabledContainerColor = emptyBinConfirmSurface.copy(alpha = 0.55f),
                                disabledContentColor = emptyBinConfirmText.copy(alpha = 0.65f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp)
                        ) {
                            Text("Empty Bin", fontWeight = FontWeight.SemiBold, fontSize = 20.sp)
                        }
                    }
                }
            }
        }
    }

    if (showBulkPermanentDeleteConfirm) {
        val deleteSurface = if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF)
        val deleteWaveBack = if (isDarkUi) Color(0xFF63347F) else Color(0xFFDCC0F5)
        val deleteWaveFront = if (isDarkUi) Color(0xFF8D52B4) else Color(0xFFE9D5FA)
        val deleteAccent = if (isDarkUi) Color(0xFFD7B5FF) else Color(0xFF7136B8)
        Dialog(
            onDismissRequest = { if (!busyDocument) showBulkPermanentDeleteConfirm = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier.fillMaxWidth(0.92f)
                    .clip(RoundedCornerShape(30.dp))
                    .background(deleteSurface)
                    .drawBehind {
                        val waveHeight = 22.dp.toPx()
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.78f)
                            cubicTo(size.width * 0.24f, size.height - waveHeight * 1.35f,
                                size.width * 0.36f, size.height - waveHeight * 0.05f,
                                size.width * 0.58f, size.height - waveHeight * 0.45f)
                            cubicTo(size.width * 0.78f, size.height - waveHeight * 0.85f,
                                size.width * 0.86f, size.height - waveHeight * 1.18f,
                                size.width, size.height - waveHeight * 0.62f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(backWave, deleteWaveBack)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.38f)
                            cubicTo(size.width * 0.22f, size.height - waveHeight * 0.85f,
                                size.width * 0.42f, size.height - waveHeight * 0.02f,
                                size.width * 0.62f, size.height - waveHeight * 0.28f)
                            cubicTo(size.width * 0.80f, size.height - waveHeight * 0.50f,
                                size.width * 0.88f, size.height - waveHeight * 0.68f,
                                size.width, size.height - waveHeight * 0.32f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(frontWave, deleteWaveFront)
                    }
            ) {
                Column(
                    Modifier.fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .padding(top = 26.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                                .background(if (isDarkUi) Color(0xFF594078) else Color(0xFFE9DDFB)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.DeleteForever, null, tint = deleteAccent,
                                modifier = Modifier.size(32.dp))
                        }
                        Text(
                            "Delete Permanently?",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Text(
                        "Selected documents will be permanently deleted.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = { showBulkPermanentDeleteConfirm = false },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(54.dp)
                                .clip(RoundedCornerShape(50)),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFFDCC0F5) else Color(0xFFE9D5FA),
                                contentColor = if (isDarkUi) Color(0xFF30203F) else Color(0xFF54217F)
                            )
                        ) {
                            Text("Cancel", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                showBulkPermanentDeleteConfirm = false
                                runBulkPermanentDelete()
                            },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(54.dp)
                                .clip(RoundedCornerShape(50)),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFF9B28F4) else Color(0xFF8A35D1),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Delete", fontWeight = FontWeight.Bold,
                                maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }

    permanentDeleteTarget?.let { doc ->
        val deleteSurface = if (isDarkUi) Color(0xFF241D30) else Color(0xFFF8F3FF)
        val deleteWaveBack = if (isDarkUi) Color(0xFF63347F) else Color(0xFFDCC0F5)
        val deleteWaveFront = if (isDarkUi) Color(0xFF8D52B4) else Color(0xFFE9D5FA)
        val deleteAccent = if (isDarkUi) Color(0xFFD7B5FF) else Color(0xFF7136B8)
        Dialog(
            onDismissRequest = { if (!busyDocument) permanentDeleteTarget = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                Modifier.fillMaxWidth(0.92f).clip(RoundedCornerShape(30.dp))
                    .background(deleteSurface)
                    .drawBehind {
                        val waveHeight = 18.dp.toPx()
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.78f)
                            cubicTo(size.width * 0.24f, size.height - waveHeight * 1.35f,
                                size.width * 0.36f, size.height - waveHeight * 0.05f,
                                size.width * 0.58f, size.height - waveHeight * 0.45f)
                            cubicTo(size.width * 0.78f, size.height - waveHeight * 0.85f,
                                size.width * 0.86f, size.height - waveHeight * 1.18f,
                                size.width, size.height - waveHeight * 0.62f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(backWave, deleteWaveBack)
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height - waveHeight * 0.38f)
                            cubicTo(size.width * 0.22f, size.height - waveHeight * 0.85f,
                                size.width * 0.42f, size.height - waveHeight * 0.02f,
                                size.width * 0.62f, size.height - waveHeight * 0.28f)
                            cubicTo(size.width * 0.80f, size.height - waveHeight * 0.50f,
                                size.width * 0.88f, size.height - waveHeight * 0.68f,
                                size.width, size.height - waveHeight * 0.32f)
                            lineTo(size.width, size.height); lineTo(0f, size.height); close()
                        }
                        drawPath(frontWave, deleteWaveFront)
                    }
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                        .padding(top = 26.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(Modifier.size(58.dp).clip(RoundedCornerShape(18.dp))
                            .background(if (isDarkUi) Color(0xFF594078) else Color(0xFFE9DDFB)),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.DeleteForever, null, tint = deleteAccent, modifier = Modifier.size(32.dp))
                        }
                        Text("Delete Permanently?", style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                    }
                    Text("Selected documents will be permanently deleted.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Button(
                            onClick = { permanentDeleteTarget = null },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1f).height(54.dp).clip(RoundedCornerShape(50)),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFFDCC0F5) else Color(0xFFE9D5FA),
                                contentColor = if (isDarkUi) Color(0xFF30203F) else Color(0xFF54217F))
                        ) { Text("Cancel", fontWeight = FontWeight.SemiBold) }
                        Button(
                            onClick = {
                                scope.launch {
                                    busyDocument = true
                                    isEmptyingRecycleBin = true
                                    recycleBinProgressTitle = "Deleting permanently"
                                    recycleBinMoveFileName = doc.originalFileName.ifBlank { doc.title }
                                    try {
                                        repository.permanentlyDelete(vaultId, doc.id)
                                        selectedDocument = null
                                        permanentDeleteTarget = null
                                        message = "Document permanently deleted."
                                    } catch (error: Exception) {
                                        message = error.localizedMessage ?: error.message ?: "Permanent deletion failed."
                                    } finally {
                                        isEmptyingRecycleBin = false
                                        recycleBinMoveFileName = ""
                                        busyDocument = false
                                    }
                                }
                            },
                            enabled = !busyDocument,
                            modifier = Modifier.weight(1.35f).height(54.dp).clip(RoundedCornerShape(50)),
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDarkUi) Color(0xFF9B28F4) else Color(0xFF8A35D1),
                                contentColor = Color.White)
                        ) { Text("Delete", fontWeight = FontWeight.Bold, maxLines = 1) }
                    }
                }
            }
        }
    }

    accessDocument?.let { doc ->
        val accessDialogBackground = if (isDarkUi) Color(0xFF21162C) else Color(0xFFF8F2FF)
        val accessOptionBackground = if (isDarkUi) Color(0xFF30213F) else Color(0xFFF0E6FA)
        val accessAccent = if (isDarkUi) Color(0xFFC77DFF) else Color(0xFF813CC0)
        val personalAccent = if (isDarkUi) Color(0xFF78E2B4) else Color(0xFF25865D)
        val sharedAccent = if (isDarkUi) Color(0xFF8FC5FF) else Color(0xFF397CC4)

        Dialog(
            onDismissRequest = {
                if (!busyDocument) accessDocument = null
            },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .wrapContentHeight()
                    .clip(RoundedCornerShape(30.dp))
                    .background(accessDialogBackground),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 24.dp, top = 22.dp, end = 24.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isDarkUi) Color(0xFF49305F) else Color(0xFFE9D8FA)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Outlined.People,
                            contentDescription = null,
                            tint = accessAccent,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            "Change Access",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            "Choose who can access this document.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                listOf(
                    Triple("PERSONAL", "Personal", "Only you can access this document."),
                    Triple("SHARED", "Shared", "Make this document available to household members.")
                ).forEach { (value, label, description) ->
                    val selected = accessScope == value
                    val accent = if (value == "PERSONAL") personalAccent else sharedAccent
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(accessOptionBackground)
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) accessAccent else accessAccent.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(22.dp)
                            )
                            .clickable(enabled = !busyDocument) { accessScope = value }
                            .padding(horizontal = 16.dp, vertical = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(accent.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (value == "PERSONAL") Icons.Outlined.Person else Icons.Outlined.People,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { accessScope = value },
                            enabled = !busyDocument,
                            colors = RadioButtonDefaults.colors(
                                selectedColor = accessAccent,
                                unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { accessDocument = null },
                        enabled = !busyDocument,
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDarkUi) Color(0xFFD8B5E9) else Color(0xFFE5D2F2),
                            contentColor = Color(0xFF2A1935),
                            disabledContainerColor = Color(0xFF4B3A53),
                            disabledContentColor = Color(0xFFBDAFC4)
                        )
                    ) {
                        Text("Cancel", fontWeight = FontWeight.Medium)
                    }
                    Button(
                        enabled = !busyDocument && accessScope != doc.scope,
                        onClick = {
                            scope.launch {
                                busyDocument = true
                                try {
                                    repository.updateMetadata(
                                        vaultId = vaultId,
                                        document = doc,
                                        title = doc.title,
                                        description = doc.description,
                                        categoryId = doc.categoryId,
                                        scope = accessScope
                                    )
                                    message = if (accessScope == "SHARED") {
                                        "Document access changed to Shared."
                                    } else {
                                        "Document access changed to Personal."
                                    }
                                    accessDocument = null
                                } catch (error: Exception) {
                                    message = error.localizedMessage ?: error.message
                                        ?: "Could not update document access."
                                } finally {
                                    busyDocument = false
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(54.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF8D2BD0),
                            contentColor = Color.White,
                            disabledContainerColor = Color(0xFF4C285D),
                            disabledContentColor = Color(0xFFC7B3D1)
                        )
                    ) {
                        if (busyDocument) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Save", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .drawBehind {
                            val width = size.width
                            val height = size.height

                            // Back wave: a shallow crest at both ends with a broad center dip.
                            val backWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, height * 0.685f)
                                cubicTo(
                                    width * 0.16f, height * 0.595f,
                                    width * 0.29f, height * 0.991f,
                                    width * 0.51f, height * 0.856f
                                )
                                cubicTo(
                                    width * 0.72f, height * 0.739f,
                                    width * 0.84f, height * 0.559f,
                                    width, height * 0.685f
                                )
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }
                            drawPath(
                                backWave,
                                if (isDarkUi) Color(0xFF542A73) else Color(0xFFD7B8EF)
                            )

                            // Front wave: a lighter, lower curve, matching the reference footer.
                            val frontWave = androidx.compose.ui.graphics.Path().apply {
                                moveTo(0f, height * 0.874f)
                                cubicTo(
                                    width * 0.18f, height * 0.766f,
                                    width * 0.34f, height * 0.991f,
                                    width * 0.54f, height * 0.937f
                                )
                                cubicTo(
                                    width * 0.75f, height * 0.874f,
                                    width * 0.88f, height * 0.766f,
                                    width, height * 0.865f
                                )
                                lineTo(width, height)
                                lineTo(0f, height)
                                close()
                            }
                            drawPath(
                                frontWave,
                                if (isDarkUi) Color(0xFF8846AC) else Color(0xFFE8D1F8)
                            )
                        }
                )
            }
        }
    }

    if (showUploadDetailsDialog) {
        val totalFiles = uploadTotalFiles.coerceAtLeast(uploadCompletedFiles + uploadFailedFiles)
        val completedFiles = uploadCompletedFiles.coerceAtMost(totalFiles)
        val failedFiles = uploadFailedFiles.coerceAtMost((totalFiles - completedFiles).coerceAtLeast(0))
        val remainingFiles = (totalFiles - completedFiles - failedFiles).coerceAtLeast(0)
        val percent = (progress.coerceIn(0f, 1f) * 100f).toInt()
        val uploadDialogSurface = if (isDarkUi) Color(0xFF21152B) else Color(0xFFF8F2FF)
        val uploadDialogCard = if (isDarkUi) Color(0xFF34213F) else Color(0xFFEFE3FA)
        val uploadDialogAccent = if (isDarkUi) Color(0xFFD59AFF) else Color(0xFF7835B5)

        Dialog(
            onDismissRequest = { showUploadDetailsDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Column(
                Modifier.fillMaxWidth(0.94f)
                    .heightIn(max = androidx.compose.ui.platform.LocalConfiguration.current.screenHeightDp.dp * 0.86f)
                    .verticalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(30.dp))
                    .background(uploadDialogSurface)
                    .border(1.dp, uploadDialogAccent.copy(alpha = 0.55f), RoundedCornerShape(30.dp))
                    .drawBehind {
                        val width = size.width
                        val height = size.height
                        val backWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 11.dp.toPx())
                            cubicTo(width * 0.18f, height - 16.dp.toPx(), width * 0.36f, height - 2.dp.toPx(),
                                width * 0.56f, height - 7.dp.toPx())
                            cubicTo(width * 0.76f, height - 12.dp.toPx(), width * 0.9f, height - 15.dp.toPx(),
                                width, height - 10.dp.toPx())
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(backWave, if (isDarkUi) Color(0xFF633184) else Color(0xFFD9B9F0))
                        val frontWave = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, height - 6.dp.toPx())
                            cubicTo(width * 0.2f, height - 10.dp.toPx(), width * 0.38f, height - 2.dp.toPx(),
                                width * 0.58f, height - 5.dp.toPx())
                            cubicTo(width * 0.78f, height - 9.dp.toPx(), width * 0.9f, height - 10.dp.toPx(),
                                width, height - 5.dp.toPx())
                            lineTo(width, height)
                            lineTo(0f, height)
                            close()
                        }
                        drawPath(frontWave, if (isDarkUi) Color(0xFF9A49C5) else Color(0xFFE9D2FA))
                    }
                    .padding(start = 20.dp, top = 22.dp, end = 20.dp, bottom = 34.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Uploading Documents",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(uploadDialogCard)
                        .border(1.dp, uploadDialogAccent.copy(alpha = 0.45f), RoundedCornerShape(24.dp))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            Modifier.size(54.dp).clip(RoundedCornerShape(16.dp))
                                .background(uploadDialogAccent.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Outlined.CloudUpload, null, tint = uploadDialogAccent, modifier = Modifier.size(32.dp))
                        }
                        Text(
                            "Upload Progress",
                            Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Surface(
                            shape = RoundedCornerShape(50.dp),
                            color = uploadDialogAccent.copy(alpha = 0.22f)
                        ) {
                            Text("$percent%", Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                color = uploadDialogAccent, fontWeight = FontWeight.Bold)
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50.dp)),
                        color = uploadDialogAccent,
                        trackColor = uploadDialogAccent.copy(alpha = 0.22f)
                    )
                    Text(
                        "$completedFiles of $totalFiles files uploaded",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(uploadDialogCard)
                        .border(1.dp, uploadDialogAccent, RoundedCornerShape(24.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        "Upload Details",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    @Composable
                    fun UploadDetailRow(
                        label: String,
                        value: String,
                        icon: ImageVector,
                        tint: Color,
                        divider: Boolean = true
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(icon, null, tint = tint, modifier = Modifier.size(27.dp))
                            Text(label, Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
                            Text(
                                value,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                textAlign = TextAlign.End,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (divider) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                    UploadDetailRow("Completed", "$completedFiles files", Icons.Filled.CheckCircle, Color(0xFF4DD782))
                    UploadDetailRow("Remaining", "$remainingFiles files", Icons.Outlined.Schedule, Color(0xFF55B9F2))
                    UploadDetailRow("Failed", "$failedFiles files", Icons.Outlined.ErrorOutline, Color(0xFFFF625F))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    Row(
                        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Outlined.Description,
                            contentDescription = null,
                            tint = uploadDialogAccent,
                            modifier = Modifier.size(27.dp)
                        )
                        Column(
                            Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                "Current file",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                uploadCurrentFileName.ifBlank { if (uploading) "Preparing upload…" else "—" },
                                modifier = Modifier.fillMaxWidth(),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                softWrap = true,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Button(
                    onClick = { showUploadDetailsDialog = false },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                        .fillMaxWidth(0.42f)
                        .height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFDCC0F5),
                        contentColor = Color(0xFF30203F)
                    )
                ) {
                    Text("Close", fontWeight = FontWeight.Medium)
                }
            }
        }
    }

    if (showDocumentDetails) {
        val doc = selectedDocument
        if (doc != null) {
            val categoryLabel = allCategories.firstOrNull { it.first == doc.categoryId }?.second
                ?: customCategories.firstOrNull { it.first == doc.categoryId }?.second ?: "Other"
            val locationPath = buildString {
                append("My Documents / ")
                append(categoryLabel)
                val folderNames = mutableListOf<String>()
                var folderCursor = doc.folderId
                val visitedFolderIds = mutableSetOf<String>()
                while (folderCursor != null && visitedFolderIds.add(folderCursor)) {
                    val folder = folders.firstOrNull { it.id == folderCursor } ?: break
                    folderNames.add(0, folder.name)
                    folderCursor = folder.parentFolderId
                }
                folderNames.forEach { append(" / "); append(it) }
            }
            val fullFileName = doc.originalFileName.ifBlank { documentDisplayNameV2New(doc) }
            val fileType = documentTypeDisplayNameV2New(doc)
            val detailsSurface = if (isDarkUi) Color(0xFF21182B) else Color(0xFFF8F3FF)
            val detailsCard = if (isDarkUi) Color(0xFF30243D) else Color(0xFFEFE6F8)
            val detailsAccent = if (isDarkUi) Color(0xFFD3A0FF) else Color(0xFF7136B8)

            Dialog(
                onDismissRequest = { showDocumentDetails = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Column(
                    Modifier.fillMaxWidth(0.94f)
                        .wrapContentHeight()
                        .clip(RoundedCornerShape(30.dp))
                        .background(detailsSurface)
                        .drawBehind {
                                    val width = size.width
                                    val height = size.height
    
                                    val backWave = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height - 15.dp.toPx())
                                        cubicTo(
                                            width * 0.18f, height - 22.dp.toPx(),
                                            width * 0.34f, height - 1.dp.toPx(),
                                            width * 0.55f, height - 9.dp.toPx()
                                        )
                                        cubicTo(
                                            width * 0.76f, height - 15.dp.toPx(),
                                            width * 0.88f, height - 23.dp.toPx(),
                                            width, height - 15.dp.toPx()
                                        )
                                        lineTo(width, height)
                                        lineTo(0f, height)
                                        close()
                                    }
                                    drawPath(
                                        backWave,
                                        if (isDarkUi) Color(0xFF542A73) else Color(0xFFD7B8EF)
                                    )
    
                                    val frontWave = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, height - 7.dp.toPx())
                                        cubicTo(
                                            width * 0.2f, height - 14.dp.toPx(),
                                            width * 0.38f, height - 1.dp.toPx(),
                                            width * 0.56f, height - 5.dp.toPx()
                                        )
                                        cubicTo(
                                            width * 0.78f, height - 10.dp.toPx(),
                                            width * 0.9f, height - 13.dp.toPx(),
                                            width, height - 7.dp.toPx()
                                        )
                                        lineTo(width, height)
                                        lineTo(0f, height)
                                        close()
                                    }
                                    drawPath(
                                        frontWave,
                                        if (isDarkUi) Color(0xFF8846AC) else Color(0xFFE8D1F8)
                                    )
                        }
                        .padding(start = 20.dp, top = 14.dp, end = 20.dp, bottom = 34.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "File Information",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        VaultDialogCloseButton(
                            onClick = { showDocumentDetails = false },
                            contentDescription = "Close file details"
                        )
                    }

                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(detailsCard)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            DocumentTypeIconNew(doc.contentType, Modifier.size(76.dp))
                            Column(
                                Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                val fileNameFontSize = when {
                                    fullFileName.length > 60 -> 10.sp
                                    fullFileName.length > 50 -> 11.sp
                                    fullFileName.length > 40 -> 12.sp
                                    fullFileName.length > 30 -> 14.sp
                                    else -> MaterialTheme.typography.titleMedium.fontSize
                                }
                                Text(
                                    fullFileName,
                                    modifier = Modifier.fillMaxWidth(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = fileNameFontSize,
                                        lineHeight = (fileNameFontSize.value * 1.22f).sp
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Start,
                                    maxLines = 2,
                                    softWrap = true,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ScopePillV2New(doc, doc.ownerUid == memberUid, palette)
                                    val categoryFontSize = when {
                                        categoryLabel.length > 22 -> 9.sp
                                        categoryLabel.length > 16 -> 10.sp
                                        else -> MaterialTheme.typography.labelSmall.fontSize
                                    }
                                    Surface(
                                        modifier = Modifier.wrapContentWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isDarkUi) Color(0xFF1D304B) else Color(0xFFE3F0FF)
                                    ) {
                                        Row(
                                            modifier = Modifier.wrapContentWidth()
                                                .padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                Icons.Outlined.FolderOpen,
                                                contentDescription = null,
                                                tint = if (isDarkUi) Color(0xFF8EBEFF) else Color(0xFF2875D0),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                categoryLabel,
                                                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                                                color = if (isDarkUi) Color(0xFF8EBEFF) else Color(0xFF2875D0),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = categoryFontSize
                                                ),
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Clip
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Column(
                        Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(detailsCard)
                            .border(1.dp, detailsAccent.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        @Composable
                        fun fileInformationRow(
                            label: String,
                            value: String,
                            icon: ImageVector,
                            showDivider: Boolean = true
                        ) {
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    icon,
                                    contentDescription = null,
                                    tint = detailsAccent,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    label,
                                    modifier = Modifier.weight(1f),
                                    color = detailsAccent,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                                if (label == "Location") {
                                    Text(
                                        value,
                                        modifier = Modifier.weight(1.6f)
                                            .basicMarquee(iterations = Int.MAX_VALUE),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Clip
                                    )
                                } else {
                                    Text(
                                        value,
                                        modifier = Modifier.weight(1.6f),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                        fontWeight = FontWeight.Medium,
                                        textAlign = TextAlign.End,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (showDivider) HorizontalDivider(
                                Modifier.padding(start = 42.dp),
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                            )
                        }

                        fileInformationRow("File Type", fileType, Icons.Outlined.Description)
                        fileInformationRow("File Size", formatDocumentBytesNew(doc.sizeBytes), Icons.Outlined.Storage)
                        fileInformationRow("Location", locationPath, Icons.Outlined.FolderOpen)
                        fileInformationRow(
                            "Date Added",
                            doc.uploadedAt?.toDate()?.let {
                                SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
                            } ?: "—",
                            Icons.Outlined.CalendarToday
                        )
                        fileInformationRow(
                            "Last Modified",
                            doc.updatedAt?.toDate()?.let {
                                SimpleDateFormat("d MMM yyyy, h:mm a", Locale.getDefault()).format(it)
                            } ?: "—",
                            Icons.Outlined.History,
                            showDivider = false
                        )
                    }

                }
            }
        }
    }

    editingDocument?.let { doc ->
        val isEditBusy = busyDocument || replacingDocument
        val editPalette = documentPaletteV2New(isDarkUi)
        var replacementUploadJob by remember(doc.id) { mutableStateOf<Job?>(null) }
        FullScreenDocumentForm(
            dark = isDarkUi,
            compactDialog = true,
            onDismissRequest = {
                if (!replacingDocument && !busyDocument) {
                    if (replacementTarget?.id == doc.id) {
                        pendingReplacement = null
                        replacementTarget = null
                        editTitle = doc.title
                    }
                    editingDocument = null
                }
            },
            header = {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp))
                        .background(if (isDarkUi) Color(0xFF4B2A68) else Color(0xFFE9D8FF)),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Outlined.Edit, null, tint = editPalette.accent, modifier = Modifier.size(26.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Edit Document", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                            color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638))
                        Text("Update file details and access settings", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            contentFillsSpace = false,
            doubleWaveFooter = true,
            content = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    val selectedReplacement = pendingReplacement?.takeIf { replacementTarget?.id == doc.id }
                    Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, editPalette.line),
                        colors = CardDefaults.cardColors(containerColor = editPalette.surface2)) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DocumentTypeIconNew(doc.contentType, Modifier.size(42.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                selectedReplacement?.fileName ?: doc.originalFileName,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 12.sp,
                                color = if (isDarkUi) Color(0xFFF5ECFF) else Color(0xFF281638),
                                softWrap = true
                            )
                            Text(
                                formatDocumentBytesNew(selectedReplacement?.sizeBytes ?: doc.sizeBytes),
                                style = MaterialTheme.typography.labelSmall,
                                color = editPalette.muted
                            )
                        }
                        IconButton(
                            enabled = !isEditBusy,
                            onClick = {
                                replacementTarget = doc
                                VaultExternalActivityState.documentPickerActive = true
                                replacementPicker.launch(arrayOf("*/*"))
                            }
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = "Change file",
                                tint = editPalette.accent)
                        }
                    }
                    if (selectedReplacement != null && replacingDocument) {
                        Text(
                            "${formatDocumentBytesNew((selectedReplacement.sizeBytes * replacementProgress).toLong())} / ${formatDocumentBytesNew(selectedReplacement.sizeBytes)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        LinearProgressIndicator(
                            progress = { replacementProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    }
                    }
                    OutlinedTextField(value = editTitle, onValueChange = { editTitle = it.take(50) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        label = { Text("File Name") }, singleLine = true,
                        enabled = !isEditBusy,
                        trailingIcon = {
                            if (editTitle.isNotEmpty()) IconButton(enabled = !isEditBusy, onClick = { editTitle = "" }) {
                                Icon(Icons.Outlined.Close, contentDescription = "Clear file name")
                            }
                        },
                        supportingText = { Text("${editTitle.length}/50") }, shape = RoundedCornerShape(16.dp))
                    OutlinedTextField(value = editDescription, onValueChange = { editDescription = it.take(50) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp), label = { Text("Notes") }, singleLine = true,
                        enabled = !isEditBusy,
                        supportingText = { Text("${editDescription.length}/50") }, shape = RoundedCornerShape(16.dp))
                    Text("Category", style = MaterialTheme.typography.labelLarge)
                    var editCategoryMenuExpanded by remember(doc.id) { mutableStateOf(false) }
                    Box {
                        OutlinedButton(
                            onClick = { editCategoryMenuExpanded = true },
                            enabled = !isEditBusy,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                allCategories.firstOrNull { it.first == editCategory }?.second ?: "Other",
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Outlined.ChevronRight, contentDescription = "Choose category")
                        }
                        DropdownMenu(
                            expanded = editCategoryMenuExpanded,
                            onDismissRequest = { editCategoryMenuExpanded = false }
                        ) {
                            allCategories.forEach { (id, name) ->
                                DropdownMenuItem(
                                    text = { Text(name) },
                                    onClick = { editCategory = id; editCategoryMenuExpanded = false },
                                    enabled = !isEditBusy
                                )
                            }
                        }
                    }
                    Text("Access", style = MaterialTheme.typography.labelMedium)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("PERSONAL" to "Personal", "SHARED" to "Shared").forEach { (value, label) ->
                            val selected = editScope == value
                            val selectorShape = RoundedCornerShape(16.dp)
                            Row(Modifier.weight(1f).height(56.dp).clip(selectorShape)
                                .background(if (selected) editPalette.container else editPalette.surface2)
                                .border(1.dp, if (selected) editPalette.accent else editPalette.line, selectorShape)
                                .clickable(enabled = !isEditBusy,
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color(0xFFD9B5FF))) { editScope = value }
                                .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                                Icon(if (value == "PERSONAL") Icons.Outlined.Person else Icons.Outlined.People,
                                    null, tint = editPalette.accent, modifier = Modifier.size(19.dp))
                                Spacer(Modifier.width(7.dp))
                                Text(label, color = if (isDarkUi) Color(0xFFF7F1FF) else Color(0xFF281638),
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                            }
                        }
                    }
                    if (doc.folderId != null &&
                        (editCategory != doc.categoryId || editScope != doc.scope)
                    ) {
                        Text(
                            "Changing the category or access will move this document to the category root because folders keep a fixed category and visibility.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            primaryAction = {
                Button(
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9137D7), contentColor = Color.White),
                    onClick = {
                    val selectedReplacement = pendingReplacement
                        ?.takeIf { replacementTarget?.id == doc.id }
                    if (selectedReplacement != null) {
                        DocumentUploadForegroundService.start(context, "Replacing document")
                    }
                    scope.launch {
                        val replacementJob = currentCoroutineContext()[Job]
                        replacementUploadJob = replacementJob
                        if (selectedReplacement != null) {
                            DocumentUploadForegroundService.setCancelAction { replacementUploadJob?.cancel() }
                        }
                        busyDocument = true
                        try {
                            if (selectedReplacement != null) {
                                replacingDocument = true
                                replacementProgress = 0f
                                repository.replaceFile(
                                    vaultId, doc, selectedReplacement.uri, context.contentResolver
                                ) { value ->
                                    replacementProgress = value
                                    DocumentUploadForegroundService.updateProgress((value * 100).toInt())
                                }
                            }
                            repository.updateMetadata(
                                vaultId, doc, editTitle, editDescription, editCategory, editScope
                            )
                            if (selectedReplacement != null) {
                                message = "Document replaced and saved successfully."
                                pendingReplacement = null
                                replacementTarget = null
                            } else {
                                message = "Document details updated."
                            }
                            editingDocument = null
                        } catch (error: CancellationException) {
                            message = "Document replacement cancelled."
                            pendingReplacement = null
                            replacementTarget = null
                            editingDocument = null
                            throw error
                        } catch (error: Exception) {
                            editingDocument = null
                            replacementTarget = null
                            message = error.localizedMessage ?: error.message ?: "Save failed."
                        } finally {
                            replacementUploadJob = null
                            replacingDocument = false
                            busyDocument = false
                            if (selectedReplacement != null) {
                                DocumentUploadForegroundService.setCancelAction(null)
                                DocumentUploadForegroundService.stop(context)
                            }
                        }
                    }
                }, enabled = !busyDocument && !replacingDocument) {
                    Text("Save", fontWeight = FontWeight.SemiBold)
                }
            },
            secondaryAction = {
                Button(enabled = replacingDocument || !busyDocument,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDCC0F5), contentColor = Color(0xFF30203F)),
                    onClick = {
                    if (replacingDocument) {
                        replacementUploadJob?.cancel()
                    } else if (!busyDocument) {
                        if (replacementTarget?.id == doc.id) {
                            pendingReplacement = null
                            replacementTarget = null
                            editTitle = doc.title
                        }
                        editingDocument = null
                    }
                }) { Text("Cancel", fontWeight = FontWeight.SemiBold) }
            }
        )
    }
}

// ───────────────────────── Redesign: palette & helpers ─────────────────────────

@Composable
private fun FullScreenDocumentForm(
    dark: Boolean,
    onDismissRequest: () -> Unit,
    header: @Composable () -> Unit,
    content: @Composable () -> Unit,
    contentFillsSpace: Boolean = true,
    compactDialog: Boolean = false,
    fullScreenPage: Boolean = false,
    doubleWaveFooter: Boolean = false,
    primaryAction: @Composable () -> Unit,
    secondaryAction: @Composable () -> Unit
) {
    if (fullScreenPage) {
        androidx.activity.compose.BackHandler(onBack = onDismissRequest)
        Surface(Modifier.fillMaxSize().imePadding(), color = MaterialTheme.colorScheme.background) {
            Column(Modifier.fillMaxSize().padding(bottom = 12.dp)) {
                header()
                Spacer(Modifier.height(4.dp))
                Box(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp)) { content() }
                if (contentFillsSpace) {
                    Spacer(Modifier.height(16.dp))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { secondaryAction() }
                        Box(Modifier.weight(1f)) { primaryAction() }
                    }
                }
            }
        }
    } else {
    Dialog(onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = !compactDialog, decorFitsSystemWindows = false)) {
        Surface(
            modifier = (if (compactDialog) Modifier.fillMaxWidth(0.92f).widthIn(max = 440.dp).heightIn(max = 760.dp) else Modifier.fillMaxSize())
                .documentDialogWaveBackground(dark, doubleWaveFooter),
            color = Color.Transparent,
            shape = if (compactDialog) RoundedCornerShape(28.dp) else androidx.compose.ui.graphics.RectangleShape
        ) {
            Column(
                (if (compactDialog) Modifier.fillMaxWidth() else Modifier.fillMaxSize())
                    .imePadding()
                    .then(
                        if (compactDialog) Modifier.padding(start = 20.dp, top = 20.dp, end = 20.dp, bottom = if (doubleWaveFooter) 32.dp else 42.dp)
                        else Modifier.padding(start = 24.dp, end = 24.dp, top = 28.dp, bottom = 30.dp)
                    )
            ) {
                header()
                Spacer(Modifier.height(18.dp))
                if (contentFillsSpace) {
                    Box(Modifier.weight(1f).fillMaxWidth()) { content() }
                } else {
                    Box(Modifier.fillMaxWidth().wrapContentHeight()) { content() }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically) {
                    secondaryAction()
                    Spacer(Modifier.width(12.dp))
                    primaryAction()
                }
            }
        }
    }
    }
}

private fun Modifier.documentDialogWaveBackground(
    dark: Boolean,
    doubleWaveFooter: Boolean = false
): Modifier = this
    .clip(RoundedCornerShape(28.dp))
    .drawBehind {
        drawRect(if (dark) Color(0xFF241B30) else Color(0xFFF8F3FF))
        if (doubleWaveFooter) {
            val backWave = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height - 15.dp.toPx())
                cubicTo(
                    size.width * 0.20f, size.height - 20.dp.toPx(),
                    size.width * 0.39f, size.height - 11.dp.toPx(),
                    size.width * 0.57f, size.height - 13.dp.toPx()
                )
                cubicTo(
                    size.width * 0.76f, size.height - 18.dp.toPx(),
                    size.width * 0.90f, size.height - 19.dp.toPx(),
                    size.width, size.height - 14.dp.toPx()
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            val frontWave = androidx.compose.ui.graphics.Path().apply {
                moveTo(0f, size.height - 7.dp.toPx())
                cubicTo(
                    size.width * 0.20f, size.height - 12.dp.toPx(),
                    size.width * 0.39f, size.height - 5.dp.toPx(),
                    size.width * 0.57f, size.height - 6.dp.toPx()
                )
                cubicTo(
                    size.width * 0.76f, size.height - 10.dp.toPx(),
                    size.width * 0.90f, size.height - 11.dp.toPx(),
                    size.width, size.height - 6.dp.toPx()
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                backWave,
                if (dark) Color(0xFF633184) else Color(0xFFD9B9F0)
            )
            drawPath(
                frontWave,
                if (dark) Color(0xFF9A49C5) else Color(0xFFE9D2FA)
            )
        }
    }

private fun categoryStyleV2New(id: String, dark: Boolean): Pair<Color, Color> = if (dark) when (id) {
    "banking_finance" -> Color(0xFF12372A) to Color(0xFF8FE3B9)
    "property" -> Color(0xFF45290F) to Color(0xFFFFC38A)
    "insurance" -> Color(0xFF16324F) to Color(0xFF9CCBFF)
    "employment" -> Color(0xFF32224F) to Color(0xFFD9C2FF)
    "vehicle" -> Color(0xFF1B2D52) to Color(0xFFB3C8FF)
    "travel_visa" -> Color(0xFF0F3534) to Color(0xFF8FE0DC)
    "medical" -> Color(0xFF4A1E2A) to Color(0xFFFFA9BC)
    "education" -> Color(0xFF443410) to Color(0xFFFFD98A)
    "legal_documents" -> Color(0xFF222A55) to Color(0xFFB7C1FF)
    else -> Color(0xFF2B2142) to Color(0xFFCDB5FF)
} else when (id) {
    "banking_finance" -> Color(0xFFE0F5EA) to Color(0xFF087747)
    "property" -> Color(0xFFFFEBD8) to Color(0xFFB85A00)
    "insurance" -> Color(0xFFE1F0FF) to Color(0xFF1767B1)
    "employment" -> Color(0xFFF0E5FF) to Color(0xFF7134BD)
    "vehicle" -> Color(0xFFE3ECFF) to Color(0xFF2457B5)
    "travel_visa" -> Color(0xFFDFF4F3) to Color(0xFF087579)
    "medical" -> Color(0xFFFFE7EC) to Color(0xFFC0304E)
    "education" -> Color(0xFFFFF2D8) to Color(0xFF8A5A0A)
    "legal_documents" -> Color(0xFFE8EBFF) to Color(0xFF394B9B)
    else -> Color(0xFFEDE6FA) to Color(0xFF5B2FB5)
}

private fun categoryIconV2New(id: String): ImageVector = when (id) {
    "banking_finance" -> Icons.Filled.AccountBalance
    "property" -> Icons.Filled.Home
    "insurance" -> Icons.Filled.HealthAndSafety
    "employment" -> Icons.Filled.Work
    "vehicle" -> Icons.Filled.DirectionsCar
    "travel_visa" -> Icons.Filled.Flight
    "medical" -> Icons.Filled.MedicalServices
    "education" -> Icons.Filled.School
    "legal_documents" -> Icons.Filled.Gavel
    else -> Icons.Filled.Description
}

private fun sortLabelV2New(sort: DocumentSortV2New): String = when (sort) {
    DocumentSortV2New.NAME_ASC -> "Name A–Z"
    DocumentSortV2New.NAME_DESC -> "Name Z–A"
    DocumentSortV2New.NEWEST -> "Newest first"
    DocumentSortV2New.OLDEST -> "Oldest first"
    DocumentSortV2New.LARGEST -> "Largest first"
    DocumentSortV2New.SMALLEST -> "Smallest first"
}

private fun documentTypeDisplayNameV2New(document: DocumentRecordV2): String {
    val extension = document.originalFileName.substringAfterLast('.', "")
        .lowercase(Locale.ROOT)
    val mimeType = document.contentType.lowercase(Locale.ROOT)

    return when (extension) {
        "pdf" -> "PDF Document"
        "xlsx", "xls", "xlsm", "xlsb" -> "Excel Spreadsheet"
        "docx", "doc", "rtf" -> "Word Document"
        "pptx", "ppt" -> "PowerPoint Presentation"
        "jpg", "jpeg" -> "JPEG Image"
        "png" -> "PNG Image"
        "gif" -> "GIF Image"
        "bmp" -> "Bitmap Image"
        "webp" -> "WebP Image"
        "svg" -> "SVG Image"
        "txt" -> "Text File"
        "csv" -> "CSV Spreadsheet"
        "mp3", "wav", "m4a", "aac", "ogg", "flac" -> "Audio File"
        "mp4", "m4v", "mov", "avi", "mkv", "webm" -> "Video File"
        "zip" -> "ZIP Archive"
        "rar" -> "RAR Archive"
        "7z" -> "7Z Archive"
        else -> when {
            mimeType == "application/pdf" -> "PDF Document"
            mimeType.contains("spreadsheet") || mimeType.contains("excel") -> "Excel Spreadsheet"
            mimeType.contains("word") || mimeType.contains("msword") -> "Word Document"
            mimeType.contains("presentation") || mimeType.contains("powerpoint") -> "PowerPoint Presentation"
            mimeType.startsWith("image/") -> "${mimeType.substringAfter('/').substringBefore(';').uppercase(Locale.ROOT)} Image"
            mimeType.startsWith("audio/") -> "Audio File"
            mimeType.startsWith("video/") -> "Video File"
            mimeType == "text/plain" -> "Text File"
            mimeType == "text/csv" -> "CSV Spreadsheet"
            mimeType.contains("zip") -> "ZIP Archive"
            else -> "File"
        }
    }
}

private fun documentMetaV2New(document: DocumentRecordV2): String {
    val extension = document.originalFileName.substringAfterLast('.', "")
        .uppercase(Locale.ROOT).take(5)
        .ifBlank { document.contentType.substringAfter('/', "").uppercase(Locale.ROOT).take(5) }
    val date = document.uploadedAt?.toDate()?.let {
        SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(it)
    }
    return listOfNotNull(
        extension.takeIf { it.isNotBlank() },
        formatDocumentBytesNew(document.sizeBytes),
        date
    ).joinToString(", ")
}

private data class DocPaletteV2New(
    val accent: Color,
    val onAccent: Color,
    val container: Color,
    val surface: Color,
    val surface2: Color,
    val muted: Color,
    val line: Color
)

private fun documentPaletteV2New(dark: Boolean): DocPaletteV2New =
    if (dark) DocPaletteV2New(
        accent = Color(0xFFCBA6FF),
        onAccent = Color(0xFF1B0B33),
        container = Color(0xFF302344),
        surface = Color(0xFF211E29),
        surface2 = Color(0xFF211E29),
        muted = Color(0xFFB0A8C2),
        line = Color(0xFF342B40)
    ) else DocPaletteV2New(
        accent = Color(0xFF6F35D5),
        onAccent = Color.White,
        container = Color(0xFFF0E8FD),
        surface = Color.White,
        surface2 = Color(0xFFF1EEF7),
        muted = Color(0xFF625B75),
        line = Color(0xFFE8E2F3)
    )

private fun Modifier.dashedBorderV2New(
    color: Color,
    radius: androidx.compose.ui.unit.Dp
): Modifier = this.drawBehind {
    drawRoundRect(
        color = color,
        cornerRadius = CornerRadius(radius.toPx(), radius.toPx()),
        style = Stroke(
            width = 1.5.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f))
        )
    )
}

private fun formatDashboardStorageV2New(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    bytes < 1024L * 1024L * 1024L ->
        String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}

private fun formatDocumentBytesNew(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes < 1024 * 1024 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    bytes < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    else -> String.format(Locale.US, "%.2f GB", bytes / (1024.0 * 1024.0 * 1024.0))
}

// ───────────────────────── Redesign: components ─────────────────────────

@Composable
private fun DocumentDashboardStatCardV2New(
    label: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier,
    cardColor: Color,
    iconTint: Color = Color.White,
    textColor: Color = iconTint
) {
    Card(
        modifier = modifier.height(88.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = androidx.compose.foundation.BorderStroke(1.dp, iconTint.copy(alpha = 0.28f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            Modifier.fillMaxWidth().fillMaxHeight().padding(horizontal = 3.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Text(
                value,
                modifier = Modifier.fillMaxWidth(),
                color = textColor,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Text(
                label,
                color = textColor.copy(alpha = 0.82f),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 2,
                overflow = TextOverflow.Clip,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

private fun documentDisplayNameV2New(document: DocumentRecordV2): String {
    return document.originalFileName.trim().ifBlank {
        document.title.trim()
    }
}

@Composable
private fun ScopeLabelV2New(scope: String, mine: Boolean, palette: DocPaletteV2New) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accessText = when {
        scope != "SHARED" -> "Personal"
        mine -> "Shared"
        else -> "Spouse"
    }
    val background = when (accessText) {
        "Personal" -> if (dark) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
        "Shared" -> if (dark) Color(0xFF3D2A1F) else Color(0xFFFFEEE5)
        else -> if (dark) Color(0xFF402033) else Color(0xFFFCE8F5)
    }
    val foreground = when (accessText) {
        "Personal" -> if (dark) Color(0xFF8FE0A7) else Color(0xFF21834A)
        "Shared" -> if (dark) Color(0xFFF2A36B) else Color(0xFFEF7B35)
        else -> if (dark) Color(0xFFF19BC4) else Color(0xFFD63384)
    }
    Surface(shape = RoundedCornerShape(10.dp), color = background) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(when (accessText) {
                "Personal" -> Icons.Outlined.Person
                "Shared" -> Icons.Outlined.People
                else -> Icons.Outlined.FavoriteBorder
            }, contentDescription = null, tint = foreground, modifier = Modifier.size(14.dp))
            Text(accessText, style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold, color = foreground, maxLines = 1)
        }
    }
}

@Composable
private fun DocumentDetailRowV2New(
    label: String,
    value: String,
    icon: ImageVector,
    showDivider: Boolean = true
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (dark) Color(0xFFD2A8FF) else Color(0xFF7136B8),
                modifier = Modifier.size(28.dp)
            )
            Text(
                label,
                modifier = Modifier.weight(0.82f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                value,
                modifier = Modifier.weight(1.18f),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                softWrap = true
            )
        }
        if (showDivider) {
            Divider(color = if (dark) Color(0xFF493A56) else Color(0xFFDDD2E8), thickness = 1.dp)
        }
    }
}

@Composable
private fun ScopePillV2New(document: DocumentRecordV2, mine: Boolean, palette: DocPaletteV2New) {
    ScopeLabelV2New(document.scope, mine, palette)
}

@Composable
private fun DocumentSlideFadeIn(
    itemKey: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val alpha = remember(itemKey) { Animatable(0f) }
    // Enter from the right and settle into place moving left.
    val offsetX = remember(itemKey) { Animatable(16f) }

    LaunchedEffect(itemKey) {
        launch {
            alpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
        launch {
            offsetX.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)
            )
        }
    }

    Box(
        modifier = modifier.fillMaxWidth().graphicsLayer {
            this.alpha = alpha.value
            translationX = offsetX.value.dp.toPx()
        }
    ) {
        content()
    }
}

@Composable
private fun DocumentRowV2New(
    document: DocumentRecordV2,
    isRecycleBin: Boolean,
    currentMemberUid: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onMore: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false,
    categoryLabel: String = "Other"
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = documentPaletteV2New(dark)
    val mine = document.ownerUid == currentMemberUid
    Card(
        modifier = Modifier.fillMaxWidth()
            .border(1.dp, palette.line, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                interactionSource = null,
                indication = ripple(color = palette.accent),
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectionMode) {
                Checkbox(checked = selected, onCheckedChange = { onClick() })
            }
            DocumentTypeIconNew(document.contentType, Modifier.size(46.dp))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                val displayName = documentDisplayNameV2New(document)
                val displayNameFontSize = when {
                    displayName.length > 60 -> 11.sp
                    displayName.length > 50 -> 12.sp
                    displayName.length > 40 -> 13.sp
                    displayName.length > 30 -> 14.sp
                    else -> MaterialTheme.typography.bodyLarge.fontSize
                }
                Text(
                    displayName,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = displayNameFontSize,
                        lineHeight = (displayNameFontSize.value * 1.22f).sp
                    )
                )
                Text(
                    documentMetaV2New(document),
                    color = palette.muted,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ScopePillV2New(document, mine, palette)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (dark) Color(0xFF352347) else Color(0xFFF0E5FF)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Outlined.LocalOffer,
                                contentDescription = null,
                                tint = if (dark) Color(0xFFD2A8FF) else Color(0xFF7136B8),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                categoryLabel,
                                color = if (dark) Color(0xFFD2A8FF) else Color(0xFF7136B8),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (isRecycleBin) {
                        val remainingDays = document.purgeAt?.toDate()?.time?.let {
                            kotlin.math.ceil(
                                (it - System.currentTimeMillis()).coerceAtLeast(0L) / 86400000.0
                            ).toInt()
                        }
                        if (remainingDays != null) {
                            val isUrgentRetention = remainingDays < 5
                            val retentionBackground = when {
                                isUrgentRetention -> if (dark) Color(0xFF512331) else Color(0xFFFFE1E6)
                                else -> if (dark) Color(0xFF1D3A2C) else Color(0xFFE4F5E9)
                            }
                            val retentionForeground = when {
                                isUrgentRetention -> if (dark) Color(0xFFFFA0B4) else Color(0xFFB42345)
                                else -> if (dark) Color(0xFF8FE0A7) else Color(0xFF21834A)
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = retentionBackground
                            ) {
                                Text(
                                    if (remainingDays <= 0) "Due" else "$remainingDays days left",
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    color = retentionForeground,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    if (document.favouriteUids[currentMemberUid] == true && !isRecycleBin) {
                        Icon(Icons.Outlined.Favorite, contentDescription = "Favourite",
                            tint = Color(0xFFB45BCE), modifier = Modifier.size(15.dp))
                    }
                }
            }
            if (!isRecycleBin) IconButton(onClick = onMore) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "More document options", tint = palette.muted)
            }
        }
    }
}

@Composable
private fun DocumentGridCardV2New(
    document: DocumentRecordV2,
    isRecycleBin: Boolean,
    currentMemberUid: String,
    modifier: Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    onMore: () -> Unit,
    selectionMode: Boolean = false,
    selected: Boolean = false
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val palette = documentPaletteV2New(dark)
    val mine = document.ownerUid == currentMemberUid
    Card(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).combinedClickable(
            interactionSource = null,
            indication = ripple(color = palette.accent),
            onClick = onClick,
            onLongClick = onLongClick
        ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface)
    ) {
        Column(Modifier.fillMaxWidth().padding(start = 12.dp, top = 12.dp, bottom = 12.dp, end = 4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (selectionMode) {
                    Checkbox(checked = selected, onCheckedChange = { onClick() })
                }
                DocumentTypeIconNew(document.contentType, Modifier.size(44.dp))
                Spacer(Modifier.weight(1f))
                if (!isRecycleBin) IconButton(onClick = onMore) {
                    Icon(Icons.Outlined.MoreVert, contentDescription = "More document options", tint = palette.muted)
                }
            }
            Spacer(Modifier.height(6.dp))
            val displayName = documentDisplayNameV2New(document)
            val displayNameFontSize = when {
                displayName.length > 60 -> 10.sp
                displayName.length > 50 -> 11.sp
                displayName.length > 40 -> 12.sp
                displayName.length > 30 -> 13.sp
                else -> MaterialTheme.typography.bodyMedium.fontSize
            }
            Text(
                displayName,
                modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                softWrap = true,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = displayNameFontSize,
                    lineHeight = (displayNameFontSize.value * 1.22f).sp
                )
            )
            Text(
                documentMetaV2New(document),
                color = palette.muted,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            if (!isRecycleBin && document.favouriteUids[currentMemberUid] == true) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Icon(Icons.Outlined.Favorite, contentDescription = "Favourite",
                        tint = Color(0xFFB45BCE), modifier = Modifier.size(14.dp))
                    Text("Favourite", color = Color(0xFFB45BCE), style = MaterialTheme.typography.labelSmall)
                }
            }
            ScopePillV2New(document, mine, palette)
        }
    }
}

@Composable
private fun CategoryCardV2New(
    name: String,
    icon: ImageVector,
    count: Int,
    folderCount: Int,
    tileBg: Color,
    tileFg: Color,
    palette: DocPaletteV2New,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .border(1.dp, palette.line, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(
                interactionSource = null,
                indication = ripple(color = palette.accent),
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(Modifier.size(36.dp), shape = RoundedCornerShape(11.dp), color = tileBg) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tileFg, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(Modifier.width(9.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    name,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    buildString {
                        append("$count ${if (count == 1) "File" else "Files"}")
                        if (folderCount > 0) {
                            append(" · $folderCount ${if (folderCount == 1) "Folder" else "Folders"}")
                        }
                    },
                    color = palette.muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun FolderCardV2New(
    folder: DocumentFolderV2,
    palette: DocPaletteV2New,
    fileCount: Int,
    subfolderCount: Int,
    modifier: Modifier,
    onOpen: () -> Unit,
    onMore: () -> Unit
) {
    Card(
        modifier = modifier.clip(RoundedCornerShape(18.dp)).clickable(
            interactionSource = null,
            indication = ripple(color = palette.accent),
            onClick = onOpen
        ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface)
    ) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.FolderOpen, null, tint = palette.accent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    folder.name,
                    modifier = Modifier.basicMarquee(iterations = Int.MAX_VALUE),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    buildString {
                        append("$fileCount ${if (fileCount == 1) "File" else "Files"}")
                        if (subfolderCount > 0) {
                            append(" · $subfolderCount ${if (subfolderCount == 1) "Folder" else "Folders"}")
                        }
                    },
                    color = palette.muted,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onMore, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Outlined.MoreVert, contentDescription = "Folder options", tint = palette.muted,
                    modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun EmptyStateV2New(
    palette: DocPaletteV2New,
    title: String,
    body: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = palette.surface)
    ) {
        Column(
            Modifier.fillMaxWidth().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(Modifier.size(56.dp), shape = RoundedCornerShape(28.dp), color = palette.container) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.Description, null, tint = palette.accent)
                }
            }
            Text(title, fontWeight = FontWeight.SemiBold)
            Text(body, color = palette.muted, style = MaterialTheme.typography.bodySmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = palette.onAccent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(actionLabel)
                }
            }
        }
    }
}

@Composable
private fun DocumentTypeIconNew(contentType: String, modifier: Modifier = Modifier) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val (tile, tint, image) = when {
        contentType.contains("pdf", true) ->
            Triple(if (isDark) Color(0xFF4A2020) else Color(0xFFFFE3E3), if (isDark) Color(0xFFFF9A9A) else Color(0xFFC42020), Icons.Outlined.PictureAsPdf)
        contentType.startsWith("image/") ->
            Triple(if (isDark) Color(0xFF1E3350) else Color(0xFFDDEBFF), if (isDark) Color(0xFF9CC4FF) else Color(0xFF1D63C2), Icons.Outlined.Image)
        contentType.contains("spreadsheet", true) || contentType.contains("excel", true) ||
            contentType.contains("sheet", true) ->
            Triple(if (isDark) Color(0xFF1B3A2A) else Color(0xFFDDF4E5), if (isDark) Color(0xFF9BE3BA) else Color(0xFF13733F), Icons.Outlined.Description)
        else ->
            Triple(if (isDark) Color(0xFF302447) else Color(0xFFEBE2FF), if (isDark) Color(0xFFCDB5FF) else Color(0xFF5B2FB5), Icons.Outlined.InsertDriveFile)
    }
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = tile) {
        Box(contentAlignment = Alignment.Center) {
            Icon(image, null, tint = tint, modifier = Modifier.size(24.dp))
        }
    }
}

/**
 * Publishes a completed document download into Downloads/Personal Vault without
 * opening the system Save As picker.
 */
private fun saveDocumentToDownloadsNew(
    context: Context,
    source: File,
    displayName: String,
    mimeType: String
) {
    require(source.isFile && source.length() > 0L) { "The downloaded document is missing or empty." }
    val safeDisplayName = displayName.substringAfterLast('/').substringAfterLast('\\')
        .ifBlank { "document" }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, safeDisplayName)
            put(MediaStore.MediaColumns.MIME_TYPE, mimeType.ifBlank { "application/octet-stream" })
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/Personal Vault")
            put(MediaStore.MediaColumns.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val destination = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IllegalStateException("Unable to create the file in Downloads/Personal Vault.")
        try {
            val output = resolver.openOutputStream(destination, "w")
                ?: throw IllegalStateException("Unable to open the destination file.")
            output.use { stream ->
                source.inputStream().use { input -> input.copyTo(stream) }
            }
            val completedValues = ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            check(resolver.update(destination, completedValues, null, null) > 0) {
                "The file was copied but could not be published in Downloads."
            }
        } catch (error: Exception) {
            resolver.delete(destination, null, null)
            throw error
        }
    } else {
        val externalDownloads = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: context.filesDir
        val downloadsDirectory = File(externalDownloads, "Personal Vault")
        if (!downloadsDirectory.exists() && !downloadsDirectory.mkdirs()) {
            throw IllegalStateException("Unable to create the app Downloads folder.")
        }
        source.copyTo(File(downloadsDirectory, safeDisplayName), overwrite = true)
    }
}

