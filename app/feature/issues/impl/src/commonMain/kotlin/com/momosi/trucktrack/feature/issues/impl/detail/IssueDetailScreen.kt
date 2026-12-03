package com.momosi.trucktrack.feature.issues.impl.detail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.momosi.trucktrack.core.applinks.issueAppLinkUrl
import com.momosi.trucktrack.core.common.network.FailureReason
import com.momosi.trucktrack.core.issue.model.ActionCapabilities
import com.momosi.trucktrack.core.issue.model.Issue
import com.momosi.trucktrack.core.issue.model.IssueCapabilities
import com.momosi.trucktrack.core.issue.model.IssuePriority
import com.momosi.trucktrack.core.issue.model.IssueStateAction
import com.momosi.trucktrack.core.issue.model.IssueStatus
import com.momosi.trucktrack.core.issue.model.RepairType
import com.momosi.trucktrack.core.issue.model.VehicleSystem
import com.momosi.trucktrack.core.uilibrary.BackHandler
import com.momosi.trucktrack.core.uilibrary.components.Button
import com.momosi.trucktrack.core.uilibrary.components.ButtonRole
import com.momosi.trucktrack.core.uilibrary.components.ButtonStyle
import com.momosi.trucktrack.core.uilibrary.components.ConfirmationDialog
import com.momosi.trucktrack.core.uilibrary.components.ErrorState
import com.momosi.trucktrack.core.uilibrary.components.Icon
import com.momosi.trucktrack.core.uilibrary.components.LoadingSpinner
import com.momosi.trucktrack.core.uilibrary.components.SkeletonBox
import com.momosi.trucktrack.core.uilibrary.components.Text
import com.momosi.trucktrack.core.uilibrary.components.TextField
import com.momosi.trucktrack.core.uilibrary.components.Toolbar
import com.momosi.trucktrack.core.uilibrary.components.TopBarIconButton
import com.momosi.trucktrack.core.uilibrary.icons.TruckTrackIcons
import com.momosi.trucktrack.core.uilibrary.modifier.ShimmerGroup
import com.momosi.trucktrack.core.uilibrary.rememberTextSharer
import com.momosi.trucktrack.core.uilibrary.theme.AppTheme
import com.momosi.trucktrack.core.uilibrary.theme.Shapes
import com.momosi.trucktrack.core.uilibrary.theme.TruckTrackTheme
import com.momosi.trucktrack.core.vehicle.model.VehicleType
import com.momosi.trucktrack.feature.issues.impl.PhotoSourceSheet
import com.momosi.trucktrack.feature.issues.impl.detail.startworking.StartWorkingSheet
import com.momosi.trucktrack.feature.issues.impl.resources.Res
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_assigned
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_cancel_confirm_cancel
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_cancel_confirm_confirm
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_cancel_confirm_message
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_cancel_confirm_title
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_cancel_issue
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_comment_placeholder
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_delete_photo
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_delete_photo_confirm_cancel
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_delete_photo_confirm_confirm
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_delete_photo_confirm_message
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_delete_photo_confirm_title
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_description
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_error
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_description_changed
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_empty
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_priority_changed
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_reassigned_to
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_title_changed
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_history_vehicle_changed
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_photos
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_photos_loading
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_reassign_description
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_reassign_to_me
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_reporter
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_resolve_confirm_cancel
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_resolve_confirm_confirm
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_resolve_confirm_message
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_resolve_confirm_title
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_resolve_issue
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_start_working
import com.momosi.trucktrack.feature.issues.impl.resources.issue_detail_title
import com.momosi.trucktrack.feature.issues.impl.resources.issue_priority_high
import com.momosi.trucktrack.feature.issues.impl.resources.issue_priority_low
import com.momosi.trucktrack.feature.issues.impl.resources.issue_priority_medium
import com.momosi.trucktrack.feature.issues.impl.resources.issue_status_cancelled
import com.momosi.trucktrack.feature.issues.impl.resources.issue_status_done
import com.momosi.trucktrack.feature.issues.impl.resources.issue_status_in_progress
import com.momosi.trucktrack.feature.issues.impl.resources.issue_status_open
import com.momosi.trucktrack.feature.issues.impl.resources.repair_type_damage
import com.momosi.trucktrack.feature.issues.impl.resources.repair_type_fault
import com.momosi.trucktrack.feature.issues.impl.resources.repair_type_installation
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_air
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_body
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_brakes
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_cooling
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_drivetrain
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_electrical
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_engine
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_other
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_tarp
import com.momosi.trucktrack.feature.issues.impl.resources.vehicle_system_tires
import io.github.vinceglb.filekit.PlatformFile
import io.github.vinceglb.filekit.dialogs.FileKitType
import io.github.vinceglb.filekit.dialogs.compose.rememberCameraPickerLauncher
import io.github.vinceglb.filekit.dialogs.compose.rememberFilePickerLauncher
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.ImmutableSet
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
internal fun IssueDetailScreen(
    issueId: Long,
    onBack: (shouldReload: Boolean) -> Unit,
    onNavigateToEdit: () -> Unit,
    onNavigateToFullScreenPhoto: (PhotoItem) -> Unit,
    justCreated: Boolean = false,
    justUpdated: Boolean = false,
    onAcknowledgeEdit: () -> Unit = {},
    viewModel: IssueDetailViewModel = koinViewModel(parameters = { parametersOf(issueId) }),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shouldReload = state.statusChanged || justCreated || justUpdated
    BackHandler(enabled = shouldReload) {
        onBack(true)
    }

    val shareText = rememberTextSharer()

    LaunchedEffect(justUpdated) {
        if (justUpdated) {
            viewModel.onAction(IssueDetailAction.Retry)
            onAcknowledgeEdit()
        }
    }

    IssueDetailScreenContent(
        state = state,
        onBack = { onBack(shouldReload) },
        onRetry = { viewModel.onAction(IssueDetailAction.Retry) },
        onEdit = onNavigateToEdit,
        onShare = { shareText(issueAppLinkUrl(issueId)) },
        onUpdateComment = { viewModel.onAction(IssueDetailAction.UpdateComment(it)) },
        onSendComment = { viewModel.onAction(IssueDetailAction.SendComment) },
        onIssueStart = { viewModel.onAction(IssueDetailAction.IssueStarted(it)) },
        onResolveIssue = { viewModel.onAction(IssueDetailAction.ResolveIssue) },
        onReassignToMe = { viewModel.onAction(IssueDetailAction.ReassignToMe) },
        onCancelIssue = { viewModel.onAction(IssueDetailAction.CancelIssue) },
        onUploadPhoto = { viewModel.onAction(IssueDetailAction.UploadPhoto(it)) },
        onPhotoPickerError = { viewModel.onAction(IssueDetailAction.PhotoPickerFailed(it)) },
        onDeletePhoto = { viewModel.onAction(IssueDetailAction.DeletePhoto(it)) },
        onNavigateToFullScreenPhoto = onNavigateToFullScreenPhoto,
    )
}

private enum class IssueDetailPhase { Loading, Error, Loaded }

@Composable
private fun IssueDetailScreenContent(
    state: IssueDetailState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onEdit: () -> Unit,
    onShare: () -> Unit,
    onUpdateComment: (String) -> Unit,
    onSendComment: () -> Unit,
    onIssueStart: (Issue) -> Unit,
    onResolveIssue: () -> Unit,
    onReassignToMe: () -> Unit,
    onCancelIssue: () -> Unit,
    onUploadPhoto: (PlatformFile) -> Unit,
    onPhotoPickerError: (Throwable) -> Unit,
    onDeletePhoto: (Long) -> Unit,
    onNavigateToFullScreenPhoto: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResolveConfirmation by rememberSaveable { mutableStateOf(false) }
    var showCancelConfirmation by rememberSaveable { mutableStateOf(false) }
    var showStartWorkingDialog by rememberSaveable { mutableStateOf(false) }
    var photoPendingDeletion by remember { mutableStateOf<PhotoItem?>(null) }

    if (showStartWorkingDialog) {
        StartWorkingSheet(
            issueId = state.issueId,
            onIssueStart = {
                showStartWorkingDialog = false
                onIssueStart(it)
            },
            onDismiss = { showStartWorkingDialog = false },
        )
    }

    photoPendingDeletion?.let { photo ->
        ConfirmationDialog(
            title = stringResource(Res.string.issue_detail_delete_photo_confirm_title),
            message = stringResource(Res.string.issue_detail_delete_photo_confirm_message),
            confirmText = stringResource(Res.string.issue_detail_delete_photo_confirm_confirm),
            dismissText = stringResource(Res.string.issue_detail_delete_photo_confirm_cancel),
            onConfirm = {
                photoPendingDeletion = null
                onDeletePhoto(photo.id)
            },
            onDismiss = { photoPendingDeletion = null },
            confirmButtonRole = ButtonRole.Warning,
        )
    }

    if (showResolveConfirmation) {
        ConfirmationDialog(
            title = stringResource(Res.string.issue_detail_resolve_confirm_title),
            message = stringResource(Res.string.issue_detail_resolve_confirm_message),
            confirmText = stringResource(Res.string.issue_detail_resolve_confirm_confirm),
            dismissText = stringResource(Res.string.issue_detail_resolve_confirm_cancel),
            onConfirm = {
                showResolveConfirmation = false
                onResolveIssue()
            },
            onDismiss = { showResolveConfirmation = false },
            confirmButtonRole = ButtonRole.Positive,
        )
    }

    if (showCancelConfirmation) {
        ConfirmationDialog(
            title = stringResource(Res.string.issue_detail_cancel_confirm_title),
            message = stringResource(Res.string.issue_detail_cancel_confirm_message),
            confirmText = stringResource(Res.string.issue_detail_cancel_confirm_confirm),
            dismissText = stringResource(Res.string.issue_detail_cancel_confirm_cancel),
            onConfirm = {
                showCancelConfirmation = false
                onCancelIssue()
            },
            onDismiss = { showCancelConfirmation = false },
            confirmButtonRole = ButtonRole.Warning,
        )
    }

    val phase = when (state.content) {
        is IssueDetailContent.Loading -> IssueDetailPhase.Loading
        is IssueDetailContent.Error -> IssueDetailPhase.Error
        is IssueDetailContent.Loaded -> IssueDetailPhase.Loaded
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppTheme.colors.surfaceContainer),
    ) {
        Toolbar(
            title = stringResource(Res.string.issue_detail_title, state.issueId),
            onBack = onBack,
            actions = {
                TopBarIconButton(
                    icon = TruckTrackIcons.Share,
                    onClick = onShare,
                    modifier = Modifier.testTag("issue_detail_share_button"),
                )
                if (phase == IssueDetailPhase.Loaded && state.capabilities.editing.canEditAny) {
                    TopBarIconButton(
                        icon = TruckTrackIcons.Edit,
                        onClick = onEdit,
                        modifier = Modifier.testTag("issue_detail_edit_button"),
                    )
                }
            },
        )

        Crossfade(targetState = phase, modifier = Modifier.weight(1f)) { targetPhase ->
            when (targetPhase) {
                IssueDetailPhase.Loading -> IssueDetailSkeleton()

                IssueDetailPhase.Error -> {
                    var lastFailureReason by remember { mutableStateOf(FailureReason.Other) }
                    (state.content as? IssueDetailContent.Error)?.let { lastFailureReason = it.reason }
                    ErrorState(
                        reason = lastFailureReason,
                        message = stringResource(Res.string.issue_detail_error),
                        onRetry = onRetry,
                        retryButtonModifier = Modifier.testTag("issue_detail_retry_button"),
                    )
                }

                IssueDetailPhase.Loaded -> {
                    var lastLoadedContent by remember { mutableStateOf<IssueDetailContent.Loaded?>(null) }
                    (state.content as? IssueDetailContent.Loaded)?.let { lastLoadedContent = it }
                    val content = lastLoadedContent ?: return@Crossfade
                    LoadedContent(
                        issue = content.issue,
                        history = content.history,
                        photosContent = state.photosContent,
                        commentText = state.commentText,
                        isSendingComment = state.isSendingComment,
                        nextStateAction = state.capabilities.actions.nextStateAction,
                        isMechanicActionLoading = state.isMechanicActionLoading,
                        isUploadingPhoto = state.isUploadingPhoto,
                        canDeletePhotos = state.capabilities.actions.canDeletePhotos,
                        deletingPhotoIds = state.deletingPhotoIds,
                        isCancellingIssue = state.isCancellingIssue,
                        onUpdateComment = onUpdateComment,
                        onSendComment = onSendComment,
                        onStartWorking = { showStartWorkingDialog = true },
                        onResolveIssue = { showResolveConfirmation = true },
                        onReassignToMe = onReassignToMe,
                        onCancelIssue = { showCancelConfirmation = true },
                        onUploadPhoto = onUploadPhoto,
                        onPhotoPickerError = onPhotoPickerError,
                        onPhotoClick = onNavigateToFullScreenPhoto,
                        onPhotoDeleteClick = { photoPendingDeletion = it },
                    )
                }
            }
        }
    }
}

@Composable
private fun LoadedContent(
    issue: IssueUi,
    history: ImmutableList<IssueHistoryUi>,
    photosContent: IssuePhotosContent,
    commentText: String,
    isSendingComment: Boolean,
    nextStateAction: IssueStateAction?,
    isMechanicActionLoading: Boolean,
    isUploadingPhoto: Boolean,
    canDeletePhotos: Boolean,
    deletingPhotoIds: ImmutableSet<Long>,
    isCancellingIssue: Boolean,
    onUpdateComment: (String) -> Unit,
    onSendComment: () -> Unit,
    onStartWorking: () -> Unit,
    onResolveIssue: () -> Unit,
    onReassignToMe: () -> Unit,
    onCancelIssue: () -> Unit,
    onUploadPhoto: (PlatformFile) -> Unit,
    onPhotoPickerError: (Throwable) -> Unit,
    onPhotoClick: (PhotoItem) -> Unit,
    onPhotoDeleteClick: (PhotoItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val photoPickerLauncher = rememberFilePickerLauncher(
        type = FileKitType.Image,
        onError = onPhotoPickerError,
        onResult = { file -> file?.let { onUploadPhoto(it) } },
    )
    val cameraLauncher = rememberCameraPickerLauncher(
        onError = onPhotoPickerError,
        onResult = { file -> file?.let { onUploadPhoto(it) } },
    )
    var showPhotoSourceSheet by rememberSaveable { mutableStateOf(false) }

    if (showPhotoSourceSheet) {
        PhotoSourceSheet(
            onTakePhoto = {
                showPhotoSourceSheet = false
                cameraLauncher.launch()
            },
            onChooseFromGallery = {
                showPhotoSourceSheet = false
                photoPickerLauncher.launch()
            },
            onDismiss = { showPhotoSourceSheet = false },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        PeopleStrip(reportedByName = issue.reportedByName, assignedToName = issue.assignedToName)

        val navBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp + navBarBottom),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item { HeaderCard(issue = issue) }
            if (issue.description.isNotBlank()) {
                item { DescriptionCard(description = issue.description) }
            }
            if (nextStateAction == IssueStateAction.Reassign) {
                item {
                    ReassignCard(
                        isLoading = isMechanicActionLoading,
                        onReassignToMe = onReassignToMe,
                        modifier = Modifier.animateItem(),
                    )
                }
            }
            item {
                PhotosCard(
                    photosContent = photosContent,
                    isUploading = isUploadingPhoto,
                    canDeletePhotos = canDeletePhotos,
                    canAddPhoto = issue.status != IssueStatus.Done,
                    deletingPhotoIds = deletingPhotoIds,
                    onPhotoClick = onPhotoClick,
                    onPhotoDeleteClick = onPhotoDeleteClick,
                    onAddPhoto = { showPhotoSourceSheet = true },
                )
            }
            item {
                HistoryCard(
                    history = history,
                    commentText = commentText,
                    isSending = isSendingComment,
                    canComment = issue.status != IssueStatus.Done,
                    onUpdateComment = onUpdateComment,
                    onSend = onSendComment,
                )
            }
        }

        when (nextStateAction) {
            IssueStateAction.StartWorking, IssueStateAction.ResolveIssue -> {
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                AnimatedVisibility(
                    visible = !isImeVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    MechanicActionBar(
                        actionType = nextStateAction,
                        isLoading = isMechanicActionLoading,
                        onStartWorking = onStartWorking,
                        onResolveIssue = onResolveIssue,
                    )
                }
            }

            IssueStateAction.Cancel -> {
                val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
                AnimatedVisibility(
                    visible = !isImeVisible,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically(),
                ) {
                    CancelIssueBar(
                        isLoading = isCancellingIssue,
                        onCancelIssue = onCancelIssue,
                    )
                }
            }

            IssueStateAction.Reassign, null -> Unit
        }
    }
}

@Composable
private fun PeopleStrip(
    reportedByName: String,
    assignedToName: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surfaceContainerHighest)
            .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
        PersonCell(
            role = stringResource(Res.string.issue_detail_reporter),
            name = reportedByName,
            icon = TruckTrackIcons.Edit,
            modifier = Modifier.weight(1f),
        )
        PersonCell(
            role = stringResource(Res.string.issue_detail_assigned),
            name = assignedToName,
            icon = TruckTrackIcons.AssignmentInd,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PersonCell(
    role: String,
    name: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier,
    ) {
        Icon(imageVector = icon, tint = AppTheme.colors.onSurface, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = role.uppercase(),
                style = AppTheme.typography.labelSmall,
                color = AppTheme.colors.onSurfaceVariant,
            )
            Text(
                text = name,
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurface,
            )
        }
    }
}

@Composable
private fun HeaderCard(issue: IssueUi, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.CardShape)
            .background(AppTheme.colors.surfaceContainerLowest, Shapes.CardShape)
            .padding(start = 12.dp, end = 14.dp, top = 12.dp, bottom = 12.dp),
    ) {
        Column {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = issue.title,
                    style = AppTheme.typography.titleSmall,
                    color = AppTheme.colors.onSurface,
                    modifier = Modifier.weight(1f),
                )
                StatusChip(status = issue.status)
            }
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    PriorityIndicator(priority = issue.priority)
                    if (issue.vehicleLabel.isNotEmpty()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Icon(imageVector = issue.vehicleType.vehicleIcon(), tint = AppTheme.colors.onSurfaceVariant, modifier = Modifier.size(15.dp))
                            Text(text = issue.vehicleLabel, style = AppTheme.typography.bodySmall, color = AppTheme.colors.onSurfaceVariant)
                        }
                    }
                }
                Text(
                    text = issue.createdAtFormatted,
                    style = AppTheme.typography.labelSmall,
                    color = AppTheme.colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    modifier = Modifier.weight(1f),
                )
            }
            val repairType = issue.repairType
            val vehicleSystem = issue.vehicleSystem
            if (repairType != null && vehicleSystem != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${repairType.displayName()} · ${vehicleSystem.displayName()}",
                    style = AppTheme.typography.bodySmall,
                    color = AppTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun StatusChip(status: IssueStatus, modifier: Modifier = Modifier) {
    val containerColor = status.containerColor()
    val contentColor = status.contentColor()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .background(containerColor, Shapes.CardShape)
            .padding(horizontal = 10.dp, vertical = 4.dp),
    ) {
        Icon(imageVector = status.icon(), tint = contentColor, modifier = Modifier.size(13.dp))
        Text(text = status.displayName().uppercase(), style = AppTheme.typography.labelSmall, color = contentColor)
    }
}

@Composable
private fun PriorityIndicator(priority: IssuePriority, modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier,
    ) {
        Icon(imageVector = priority.indicatorIcon(), tint = priority.indicatorColor(), modifier = Modifier.size(15.dp))
        Text(text = priority.displayName().uppercase(), style = AppTheme.typography.labelSmall, color = priority.indicatorColor())
    }
}

@Composable
private fun DescriptionCard(description: String, modifier: Modifier = Modifier) {
    CardContainer(title = stringResource(Res.string.issue_detail_description), modifier = modifier) {
        Text(
            text = description,
            style = AppTheme.typography.bodyMedium,
            color = AppTheme.colors.onSurface,
        )
    }
}

@Composable
private fun HistoryCard(
    history: ImmutableList<IssueHistoryUi>,
    commentText: String,
    isSending: Boolean,
    canComment: Boolean,
    onUpdateComment: (String) -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isImeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    LaunchedEffect(isImeVisible, commentText) {
        if (isImeVisible) {
            delay(100)
            bringIntoViewRequester.bringIntoView()
        }
    }
    CardContainer(
        title = stringResource(Res.string.issue_detail_history),
        modifier = modifier.animateContentSize().bringIntoViewRequester(bringIntoViewRequester),
    ) {
        if (history.isEmpty()) {
            Text(
                text = stringResource(Res.string.issue_detail_history_empty),
                style = AppTheme.typography.bodySmall,
                color = AppTheme.colors.onSurfaceVariant,
            )
        } else {
            Column {
                history.forEachIndexed { index, entry ->
                    TimelineStep(entry = entry, isLast = index == history.lastIndex)
                }
            }
        }
        if (canComment) {
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AppTheme.colors.surfaceVariant),
            )
            Spacer(modifier = Modifier.height(14.dp))
            val sendEnabled = !isSending && commentText.isNotBlank()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppTheme.colors.surfaceContainer, RoundedCornerShape(10.dp))
                    .padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            ) {
                TextField(
                    value = commentText,
                    onValueChange = onUpdateComment,
                    textStyle = AppTheme.typography.bodyMedium.copy(color = AppTheme.colors.onSurface),
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp)
                        .testTag("issue_detail_comment_field"),
                    decorationBox = { inner ->
                        if (commentText.isEmpty()) {
                            Text(
                                text = stringResource(Res.string.issue_detail_comment_placeholder),
                                style = AppTheme.typography.bodyMedium,
                                color = AppTheme.colors.onSurfaceVariant,
                            )
                        }
                        inner()
                    },
                )
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.BottomEnd)
                        .clickable(enabled = sendEnabled && !isSending) {
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            onSend()
                        }
                        .testTag("issue_detail_send_comment_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSending) {
                        LoadingSpinner(size = 18.dp, strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = TruckTrackIcons.Send,
                            tint = if (sendEnabled) AppTheme.colors.primary else AppTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TextChangeContent(
    headline: String,
    valueFrom: String,
    valueTo: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(text = headline, style = AppTheme.typography.titleSmall, color = AppTheme.colors.onSurface)
        Text(
            text = valueFrom,
            style = AppTheme.typography.bodySmall.copy(textDecoration = TextDecoration.LineThrough),
            color = AppTheme.colors.outline,
        )
        Text(
            text = valueTo,
            style = AppTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
            color = AppTheme.colors.onSurface,
        )
    }
}

@Composable
private fun TimelineStep(
    entry: IssueHistoryUi,
    isLast: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier.height(IntrinsicSize.Min)) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .width(32.dp)
                .fillMaxHeight(),
        ) {
            when (entry) {
                is IssueHistoryUi.StatusChange -> {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(entry.statusTo.dotColor(), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = entry.statusTo.icon(),
                            tint = entry.statusTo.dotIconColor(),
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }

                is IssueHistoryUi.Comment -> {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(AppTheme.colors.surfaceContainerHighest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TruckTrackIcons.Comment,
                            tint = AppTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                is IssueHistoryUi.AssigneeChange -> {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .background(AppTheme.colors.warning, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TruckTrackIcons.EmojiPeople,
                            tint = AppTheme.colors.onWarning,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                }

                is IssueHistoryUi.TitleChange, is IssueHistoryUi.DescriptionChange -> {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(AppTheme.colors.surfaceContainerHighest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TruckTrackIcons.Edit,
                            tint = AppTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }

                is IssueHistoryUi.PriorityChange -> {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(AppTheme.colors.surfaceContainerHighest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = entry.priorityTo.indicatorIcon(),
                            tint = entry.priorityTo.indicatorColor(),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                is IssueHistoryUi.VehicleChange -> {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(AppTheme.colors.surfaceContainerHighest, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = TruckTrackIcons.Truck,
                            tint = AppTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(14.dp),
                        )
                    }
                }
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .width(2.dp)
                        .background(AppTheme.colors.surfaceContainerHighest),
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 18.dp)) {
            when (entry) {
                is IssueHistoryUi.StatusChange -> {
                    Text(
                        text = entry.statusTo.displayName(),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.onSurface,
                    )
                }

                is IssueHistoryUi.Comment -> {
                    Text(
                        text = entry.commentText,
                        style = AppTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                        color = AppTheme.colors.onSurface,
                    )
                }

                is IssueHistoryUi.AssigneeChange -> {
                    Text(
                        text = stringResource(Res.string.issue_detail_history_reassigned_to, entry.assigneeName),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.onSurface,
                    )
                }

                is IssueHistoryUi.TitleChange -> TextChangeContent(
                    headline = stringResource(Res.string.issue_detail_history_title_changed),
                    valueFrom = entry.titleFrom,
                    valueTo = entry.titleTo,
                )

                is IssueHistoryUi.DescriptionChange -> TextChangeContent(
                    headline = stringResource(Res.string.issue_detail_history_description_changed),
                    valueFrom = entry.descriptionFrom,
                    valueTo = entry.descriptionTo,
                )

                is IssueHistoryUi.PriorityChange -> {
                    Text(
                        text = stringResource(
                            Res.string.issue_detail_history_priority_changed,
                            entry.priorityFrom.displayName(),
                            entry.priorityTo.displayName(),
                        ),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.onSurface,
                    )
                }

                is IssueHistoryUi.VehicleChange -> {
                    Text(
                        text = stringResource(Res.string.issue_detail_history_vehicle_changed, entry.vehicleFrom, entry.vehicleTo),
                        style = AppTheme.typography.titleSmall,
                        color = AppTheme.colors.onSurface,
                    )
                }
            }
            val footer = listOfNotNull(entry.performedByName, entry.createdAtFormatted).joinToString(", ")
            Text(
                text = footer,
                style = AppTheme.typography.labelSmall.copy(fontWeight = FontWeight.Normal),
                color = AppTheme.colors.outline,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun PhotosCard(
    photosContent: IssuePhotosContent,
    isUploading: Boolean,
    canDeletePhotos: Boolean,
    canAddPhoto: Boolean,
    deletingPhotoIds: ImmutableSet<Long>,
    onPhotoClick: (PhotoItem) -> Unit,
    onPhotoDeleteClick: (PhotoItem) -> Unit,
    onAddPhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val title = when (photosContent) {
        is IssuePhotosContent.Loading -> stringResource(Res.string.issue_detail_photos_loading)
        is IssuePhotosContent.Loaded -> stringResource(Res.string.issue_detail_photos, photosContent.items.size)
    }
    CardContainer(title = title, modifier = modifier) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (photosContent is IssuePhotosContent.Loading) {
                ShimmerGroup {
                    repeat(2) {
                        SkeletonBox(modifier = Modifier.size(80.dp), shape = RoundedCornerShape(8.dp))
                    }
                }
            }
            if (photosContent is IssuePhotosContent.Loaded) {
                photosContent.items.forEachIndexed { index, photo ->
                    val isDeleting = photo.id in deletingPhotoIds
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(AppTheme.colors.surfaceVariant)
                            .clickable { onPhotoClick(photo) }
                            .testTag("issue_detail_photo_$index"),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        AsyncImage(
                            model = photo.url,
                            contentDescription = photo.filename,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                        if (isDeleting) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.5f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                LoadingSpinner(size = 24.dp, strokeWidth = 2.dp)
                            }
                        } else if (canDeletePhotos) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(4.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .clickable { onPhotoDeleteClick(photo) }
                                    .testTag("issue_detail_delete_photo_$index"),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = TruckTrackIcons.Close,
                                    contentDescription = stringResource(Res.string.issue_detail_delete_photo),
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }
            if (canAddPhoto) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(AppTheme.colors.surfaceVariant)
                        .clickable(enabled = !isUploading, onClick = onAddPhoto)
                        .testTag("issue_detail_add_photo_button"),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isUploading) {
                        LoadingSpinner(size = 24.dp, strokeWidth = 2.dp)
                    } else {
                        Icon(
                            imageVector = TruckTrackIcons.Add,
                            tint = AppTheme.colors.onSurfaceVariant,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReassignCard(
    isLoading: Boolean,
    onReassignToMe: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.CardShape)
            .background(AppTheme.colors.surfaceContainerLowest, Shapes.CardShape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(
            text = stringResource(Res.string.issue_detail_reassign_description),
            style = AppTheme.typography.bodySmall,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            text = stringResource(Res.string.issue_detail_reassign_to_me),
            onClick = onReassignToMe,
            loading = isLoading,
            icon = TruckTrackIcons.EmojiPeople,
            role = ButtonRole.Warning,
            style = ButtonStyle.Tonal,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier.testTag("issue_detail_reassign_button"),
        )
    }
}

@Composable
private fun MechanicActionBar(
    actionType: IssueStateAction,
    isLoading: Boolean,
    onStartWorking: () -> Unit,
    onResolveIssue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surfaceContainerLowest)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        when (actionType) {
            IssueStateAction.StartWorking -> Button(
                text = stringResource(Res.string.issue_detail_start_working),
                onClick = onStartWorking,
                loading = isLoading,
                icon = TruckTrackIcons.Build,
                role = ButtonRole.Warning,
                modifier = Modifier.fillMaxWidth().testTag("issue_detail_start_working_button"),
            )

            IssueStateAction.ResolveIssue -> Button(
                text = stringResource(Res.string.issue_detail_resolve_issue),
                onClick = onResolveIssue,
                loading = isLoading,
                icon = TruckTrackIcons.Check,
                role = ButtonRole.Positive,
                modifier = Modifier.fillMaxWidth().testTag("issue_detail_resolve_button"),
            )

            IssueStateAction.Reassign, IssueStateAction.Cancel -> Unit
        }
    }
}

@Composable
private fun CancelIssueBar(
    isLoading: Boolean,
    onCancelIssue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(AppTheme.colors.surfaceContainerLowest)
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Button(
            text = stringResource(Res.string.issue_detail_cancel_issue),
            onClick = onCancelIssue,
            loading = isLoading,
            icon = TruckTrackIcons.Close,
            role = ButtonRole.Warning,
            style = ButtonStyle.Tonal,
            modifier = Modifier.fillMaxWidth().testTag("issue_detail_cancel_issue_button"),
        )
    }
}

@Composable
private fun CardContainer(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(Shapes.CardShape)
            .background(AppTheme.colors.surfaceContainerLowest, Shapes.CardShape)
            .padding(16.dp),
    ) {
        Text(
            text = title,
            style = AppTheme.typography.labelLarge,
            color = AppTheme.colors.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 12.dp),
        )
        content()
    }
}

@Composable
private fun IssuePriority.indicatorColor(): Color = when (this) {
    IssuePriority.High -> AppTheme.colors.error
    IssuePriority.Medium -> AppTheme.colors.primary
    IssuePriority.Low -> AppTheme.colors.outline
}

@Composable
private fun IssuePriority.displayName(): String = stringResource(
    when (this) {
        IssuePriority.High -> Res.string.issue_priority_high
        IssuePriority.Medium -> Res.string.issue_priority_medium
        IssuePriority.Low -> Res.string.issue_priority_low
    },
)

@Composable
private fun RepairType.displayName(): String = stringResource(
    when (this) {
        RepairType.Damage -> Res.string.repair_type_damage
        RepairType.Fault -> Res.string.repair_type_fault
        RepairType.Installation -> Res.string.repair_type_installation
    },
)

@Composable
private fun VehicleSystem.displayName(): String = stringResource(
    when (this) {
        VehicleSystem.Electrical -> Res.string.vehicle_system_electrical
        VehicleSystem.Tires -> Res.string.vehicle_system_tires
        VehicleSystem.Body -> Res.string.vehicle_system_body
        VehicleSystem.Engine -> Res.string.vehicle_system_engine
        VehicleSystem.Drivetrain -> Res.string.vehicle_system_drivetrain
        VehicleSystem.Brakes -> Res.string.vehicle_system_brakes
        VehicleSystem.Air -> Res.string.vehicle_system_air
        VehicleSystem.Tarp -> Res.string.vehicle_system_tarp
        VehicleSystem.Cooling -> Res.string.vehicle_system_cooling
        VehicleSystem.Other -> Res.string.vehicle_system_other
    },
)

private fun IssuePriority.indicatorIcon() = when (this) {
    IssuePriority.High -> TruckTrackIcons.Stat2
    IssuePriority.Medium -> TruckTrackIcons.Equal
    IssuePriority.Low -> TruckTrackIcons.ArrowDownward
}

@Composable
private fun IssueStatus.containerColor(): Color = when (this) {
    IssueStatus.Open -> AppTheme.colors.open
    IssueStatus.InProgress -> AppTheme.colors.warning
    IssueStatus.Done -> AppTheme.colors.positive
    IssueStatus.Cancelled -> AppTheme.colors.error
}

@Composable
private fun IssueStatus.contentColor(): Color = when (this) {
    IssueStatus.Open -> AppTheme.colors.onOpen
    IssueStatus.InProgress -> AppTheme.colors.onWarning
    IssueStatus.Done -> AppTheme.colors.onPositive
    IssueStatus.Cancelled -> AppTheme.colors.onError
}

private fun IssueStatus?.icon() = when (this) {
    IssueStatus.Open -> TruckTrackIcons.RadioButtonUnchecked
    IssueStatus.InProgress -> TruckTrackIcons.Build
    IssueStatus.Done -> TruckTrackIcons.Check
    IssueStatus.Cancelled -> TruckTrackIcons.Close
    null -> TruckTrackIcons.RadioButtonUnchecked
}

@Composable
private fun IssueStatus?.displayName(): String = when (this) {
    IssueStatus.Open -> stringResource(Res.string.issue_status_open)
    IssueStatus.InProgress -> stringResource(Res.string.issue_status_in_progress)
    IssueStatus.Done -> stringResource(Res.string.issue_status_done)
    IssueStatus.Cancelled -> stringResource(Res.string.issue_status_cancelled)
    null -> ""
}

@Composable
private fun IssueStatus?.dotColor(): Color = when (this) {
    IssueStatus.Open -> AppTheme.colors.open
    IssueStatus.InProgress -> AppTheme.colors.warning
    IssueStatus.Done -> AppTheme.colors.positive
    IssueStatus.Cancelled -> AppTheme.colors.error
    null -> AppTheme.colors.surfaceVariant
}

@Composable
private fun IssueStatus?.dotIconColor(): Color = when (this) {
    IssueStatus.Open -> AppTheme.colors.onOpen
    IssueStatus.InProgress -> AppTheme.colors.onWarning
    IssueStatus.Done -> AppTheme.colors.onPositive
    IssueStatus.Cancelled -> AppTheme.colors.onError
    else -> AppTheme.colors.onSurface
}

private fun VehicleType?.vehicleIcon() = when (this) {
    VehicleType.Trailer -> TruckTrackIcons.Trailer
    VehicleType.Truck, null -> TruckTrackIcons.Truck
}

private val previewIssue = IssueUi(
    id = 1042,
    title = "Engine warning light — truck won't start",
    description = "Tried to start the engine this morning and the warning light came on. The truck won't start at all. Located at depot gate 3.",
    status = IssueStatus.InProgress,
    priority = IssuePriority.High,
    vehicleLabel = "MA-204-TT · Volvo FH16",
    vehicleType = VehicleType.Truck,
    reportedByName = "Michael Schumacher",
    assignedToName = "Mattia Binotto",
    repairType = RepairType.Fault,
    vehicleSystem = VehicleSystem.Engine,
    createdAtFormatted = "Jun 17, 08:00",
)

private val previewHistory = listOf(
    IssueHistoryUi.StatusChange("1", "Michael Schumacher", "Jun 17, 08:00", IssueStatus.Open),
    IssueHistoryUi.StatusChange("2", "Mattia Binotto", "Jun 17, 09:00", IssueStatus.InProgress),
    IssueHistoryUi.AssigneeChange("3", "Lewis Hamilton", "Jun 17, 09:30", "Lewis Hamilton"),
    IssueHistoryUi.Comment("4", "Mattia Binotto", "Jun 17, 10:00", "Issue diagnosed, spare parts ordered"),
    IssueHistoryUi.Comment("5", "Mattia Binotto", "Jun 17, 13:00", "Parts order delayed, ETA tomorrow morning"),
    IssueHistoryUi.TitleChange("6", "Michael Schumacher", "Jun 17, 13:30", "Engine light", "Engine warning light — truck won't start"),
    IssueHistoryUi.PriorityChange("7", "Michael Schumacher", "Jun 17, 14:00", IssuePriority.Medium, IssuePriority.High),
    IssueHistoryUi.VehicleChange("8", "Lewis Hamilton", "Jun 17, 14:30", "MA-204-TT", "MA-311-TT"),
).toImmutableList()

@Preview
@Composable
private fun IssueDetailLoadedPreview() {
    TruckTrackTheme {
        IssueDetailScreenContent(
            state = IssueDetailState(
                issueId = previewIssue.id,
                content = IssueDetailContent.Loaded(issue = previewIssue, history = previewHistory),
                photosContent = IssuePhotosContent.Loaded(),
                capabilities = IssueCapabilities.None.copy(
                    actions = ActionCapabilities.None.copy(nextStateAction = IssueStateAction.Reassign),
                ),
            ),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onShare = {},
            onUpdateComment = {},
            onSendComment = {},
            onIssueStart = {},
            onResolveIssue = {},
            onReassignToMe = {},
            onCancelIssue = {},
            onUploadPhoto = {},
            onPhotoPickerError = {},
            onDeletePhoto = {},
            onNavigateToFullScreenPhoto = {},
        )
    }
}

@Preview
@Composable
private fun IssueDetailHistoryEmptyPreview() {
    TruckTrackTheme {
        IssueDetailScreenContent(
            state = IssueDetailState(
                issueId = previewIssue.id,
                content = IssueDetailContent.Loaded(issue = previewIssue, history = persistentListOf()),
                photosContent = IssuePhotosContent.Loaded(),
            ),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onShare = {},
            onUpdateComment = {},
            onSendComment = {},
            onIssueStart = {},
            onResolveIssue = {},
            onReassignToMe = {},
            onCancelIssue = {},
            onUploadPhoto = {},
            onPhotoPickerError = {},
            onDeletePhoto = {},
            onNavigateToFullScreenPhoto = {},
        )
    }
}

@Preview
@Composable
private fun IssueDetailFullLoadingPreview() {
    TruckTrackTheme {
        IssueDetailScreenContent(
            state = IssueDetailState(issueId = previewIssue.id),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onShare = {},
            onUpdateComment = {},
            onSendComment = {},
            onIssueStart = {},
            onResolveIssue = {},
            onReassignToMe = {},
            onCancelIssue = {},
            onUploadPhoto = {},
            onPhotoPickerError = {},
            onDeletePhoto = {},
            onNavigateToFullScreenPhoto = {},
        )
    }
}

@Preview
@Composable
private fun IssueDetailNoConnectionPreview() {
    TruckTrackTheme {
        IssueDetailScreenContent(
            state = IssueDetailState(
                issueId = previewIssue.id,
                content = IssueDetailContent.Error(FailureReason.NoConnection),
            ),
            onBack = {},
            onRetry = {},
            onEdit = {},
            onShare = {},
            onUpdateComment = {},
            onSendComment = {},
            onIssueStart = {},
            onResolveIssue = {},
            onReassignToMe = {},
            onCancelIssue = {},
            onUploadPhoto = {},
            onPhotoPickerError = {},
            onDeletePhoto = {},
            onNavigateToFullScreenPhoto = {},
        )
    }
}

@Preview
@Composable
private fun IssueDetailLoadedLargeFontScalePreview() {
    TruckTrackTheme {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale = 1.6f)) {
            IssueDetailScreenContent(
                state = IssueDetailState(
                    issueId = previewIssue.id,
                    content = IssueDetailContent.Loaded(issue = previewIssue, history = previewHistory),
                    photosContent = IssuePhotosContent.Loaded(),
                    capabilities = IssueCapabilities.None.copy(
                        actions = ActionCapabilities.None.copy(nextStateAction = IssueStateAction.Reassign),
                    ),
                ),
                onBack = {},
                onRetry = {},
                onEdit = {},
                onShare = {},
                onUpdateComment = {},
                onSendComment = {},
                onIssueStart = {},
                onResolveIssue = {},
                onReassignToMe = {},
                onCancelIssue = {},
                onUploadPhoto = {},
                onPhotoPickerError = {},
                onDeletePhoto = {},
                onNavigateToFullScreenPhoto = {},
            )
        }
    }
}
