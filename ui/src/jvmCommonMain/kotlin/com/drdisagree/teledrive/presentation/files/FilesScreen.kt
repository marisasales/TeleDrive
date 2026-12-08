package com.drdisagree.teledrive.presentation.files

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Deselect
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileRenameOutline
import androidx.compose.material.icons.filled.DriveFolderUpload
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.OfflinePin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.FolderOff
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.material3.ToggleFloatingActionButton
import com.drdisagree.teledrive.presentation.components.WorkspaceTopAppBar as TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.drdisagree.teledrive.domain.model.DriveFile
import com.drdisagree.teledrive.domain.model.FileTileSize
import com.drdisagree.teledrive.domain.model.DriveFolder
import com.drdisagree.teledrive.domain.model.FileSortField
import com.drdisagree.teledrive.domain.model.SortDirection
import com.drdisagree.teledrive.core.telegram.RemoteDocument
import com.drdisagree.teledrive.domain.model.ViewMode
import com.drdisagree.teledrive.presentation.common.AppBackHandler
import com.drdisagree.teledrive.presentation.common.CollectSnackbarMessages
import com.drdisagree.teledrive.presentation.common.add
import com.drdisagree.teledrive.presentation.common.isInitialLoad
import com.drdisagree.teledrive.presentation.common.rememberPosition
import com.drdisagree.teledrive.presentation.common.resolve
import com.drdisagree.teledrive.presentation.components.ActionMenu
import com.drdisagree.teledrive.presentation.components.BlockingProgressDialog
import com.drdisagree.teledrive.presentation.components.BottomBarSnackbarHost
import com.drdisagree.teledrive.presentation.components.CollectionShortcuts
import com.drdisagree.teledrive.presentation.components.ConfirmDialog
import com.drdisagree.teledrive.presentation.components.EmptyState
import com.drdisagree.teledrive.presentation.components.FileGridItem
import com.drdisagree.teledrive.presentation.components.ViewModeToggle
import com.drdisagree.teledrive.presentation.components.SortMenu
import com.drdisagree.teledrive.presentation.components.FileInfoSheet
import com.drdisagree.teledrive.presentation.components.FileListItem
import com.drdisagree.teledrive.presentation.components.FolderGridItem
import com.drdisagree.teledrive.presentation.components.FolderColorPalette
import com.drdisagree.teledrive.presentation.components.FolderInfoSheet
import com.drdisagree.teledrive.presentation.components.FolderPickerDialog
import com.drdisagree.teledrive.presentation.components.FolderRow
import com.drdisagree.teledrive.presentation.components.MenuAction
import com.drdisagree.teledrive.presentation.components.RefreshAction
import com.drdisagree.teledrive.presentation.components.RefreshableContent
import com.drdisagree.teledrive.presentation.components.RenameDialog
import com.drdisagree.teledrive.presentation.components.keyboardCollection
import com.drdisagree.teledrive.presentation.components.keyboardCollectionItem
import com.drdisagree.teledrive.presentation.components.liftedTopAppBarColors
import com.drdisagree.teledrive.presentation.components.pinchZoom
import com.drdisagree.teledrive.presentation.components.rememberDragSelect
import com.drdisagree.teledrive.presentation.components.rememberKeyboardCollection
import com.drdisagree.teledrive.presentation.components.rememberToolbarLift
import com.drdisagree.teledrive.presentation.components.skeleton.CollectionSkeleton
import com.drdisagree.teledrive.presentation.navigation.FabBottomBarInset
import com.drdisagree.teledrive.presentation.navigation.LocalBottomBarInset
import com.drdisagree.teledrive.presentation.platform.FileDropArea
import com.drdisagree.teledrive.presentation.platform.LocalDeleteConsentLauncher
import com.drdisagree.teledrive.presentation.platform.LocalFileRevealer
import com.drdisagree.teledrive.presentation.platform.LocalFileSharer
import com.drdisagree.teledrive.presentation.platform.LocalFolderPicker
import com.drdisagree.teledrive.presentation.platform.LocalPlatformCapabilities
import com.drdisagree.teledrive.presentation.platform.LocalMultiFilePicker
import com.drdisagree.teledrive.presentation.platform.PickResult
import com.drdisagree.teledrive.presentation.preview.PreviewSequence
import com.drdisagree.teledrive.presentation.components.TipIconButton
import com.drdisagree.teledrive.presentation.components.TooltippedContent
import com.drdisagree.teledrive.presentation.shortcuts.LocalShortcutBindings
import com.drdisagree.teledrive.presentation.shortcuts.ShortcutAction
import com.drdisagree.teledrive.resources.Res
import com.drdisagree.teledrive.resources.common_actions
import com.drdisagree.teledrive.resources.common_add
import com.drdisagree.teledrive.resources.common_add_favorites
import com.drdisagree.teledrive.resources.common_back
import com.drdisagree.teledrive.resources.common_cancel
import com.drdisagree.teledrive.resources.common_clear_selection
import com.drdisagree.teledrive.resources.common_confirm_trash_count_title
import com.drdisagree.teledrive.resources.common_create
import com.drdisagree.teledrive.resources.common_deselect_all
import com.drdisagree.teledrive.resources.common_download
import com.drdisagree.teledrive.resources.common_no_subfolders
import com.drdisagree.teledrive.resources.common_free_space
import com.drdisagree.teledrive.resources.common_make_available_offline
import com.drdisagree.teledrive.resources.common_move_trash
import com.drdisagree.teledrive.resources.common_organize
import com.drdisagree.teledrive.resources.common_remove_from_offline
import com.drdisagree.teledrive.resources.common_rename
import com.drdisagree.teledrive.resources.common_restore_trash_emptied
import com.drdisagree.teledrive.resources.common_select_all
import com.drdisagree.teledrive.resources.common_selection_count
import com.drdisagree.teledrive.resources.common_share
import com.drdisagree.teledrive.resources.common_storage_actions
import com.drdisagree.teledrive.resources.common_upload
import com.drdisagree.teledrive.resources.files
import com.drdisagree.teledrive.resources.files_add_files
import com.drdisagree.teledrive.resources.files_add_folder
import com.drdisagree.teledrive.resources.files_archive
import com.drdisagree.teledrive.resources.files_back_import_appear
import com.drdisagree.teledrive.resources.files_copy
import com.drdisagree.teledrive.resources.files_copy_here
import com.drdisagree.teledrive.resources.files_copy_to
import com.drdisagree.teledrive.resources.files_delete_local
import com.drdisagree.teledrive.resources.files_delete_local_copies
import com.drdisagree.teledrive.resources.files_file_exists_message
import com.drdisagree.teledrive.resources.files_file_keep_both
import com.drdisagree.teledrive.resources.files_file_replace
import com.drdisagree.teledrive.resources.files_files_exist_message
import com.drdisagree.teledrive.resources.files_files_exist_title
import com.drdisagree.teledrive.resources.files_folder_exists_message
import com.drdisagree.teledrive.resources.files_folder_exists_title
import com.drdisagree.teledrive.resources.files_folder_keep_both
import com.drdisagree.teledrive.resources.files_folder_merge
import com.drdisagree.teledrive.resources.files_folders_exist_message
import com.drdisagree.teledrive.resources.files_folders_exist_title
import com.drdisagree.teledrive.resources.files_hide
import com.drdisagree.teledrive.resources.files_move
import com.drdisagree.teledrive.resources.files_move_here
import com.drdisagree.teledrive.resources.files_move_to
import com.drdisagree.teledrive.resources.files_new_folder
import com.drdisagree.teledrive.resources.files_nothing_here_yet
import com.drdisagree.teledrive.resources.files_only_files_verified_telegram
import com.drdisagree.teledrive.resources.files_rename_file
import com.drdisagree.teledrive.resources.files_rename_folder
import com.drdisagree.teledrive.resources.files_search
import com.drdisagree.teledrive.resources.app_search_files
import com.drdisagree.teledrive.resources.files_share_destination_confirm
import com.drdisagree.teledrive.resources.files_share_destination_title
import com.drdisagree.teledrive.resources.files_show_in_file_manager
import com.drdisagree.teledrive.resources.files_sort
import com.drdisagree.teledrive.resources.search_section_folders
import com.drdisagree.teledrive.resources.search_section_files
import com.drdisagree.teledrive.resources.view_mode_grid
import com.drdisagree.teledrive.resources.view_mode_list
import com.drdisagree.teledrive.resources.files_sort_date_modified
import com.drdisagree.teledrive.resources.files_sort_name
import com.drdisagree.teledrive.resources.files_sort_size
import com.drdisagree.teledrive.resources.files_sort_type
import com.drdisagree.teledrive.resources.info_details
import com.drdisagree.teledrive.resources.nav_files
import com.drdisagree.teledrive.resources.note_edit_action
import com.drdisagree.teledrive.resources.note_new
import com.drdisagree.teledrive.resources.preview_remove_favorites
import com.drdisagree.teledrive.resources.preview_share_chooser_title
import java.io.File
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class,
    ExperimentalComposeUiApi::class
)
@Composable
fun FilesScreen(
    focusFileId: String? = null,
    onOpenFolder: (String) -> Unit,
    onOpenCrumb: (String?) -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onOpenSearch: () -> Unit,
    onNewNote: (String?) -> Unit,
    onEditNote: (String, String) -> Unit,
    onBack: (() -> Unit)?,
    onReplaceFolder: (String) -> Unit,
    viewModel: FilesViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val renameTarget by viewModel.renameTarget.collectAsStateWithLifecycle()
    val files = viewModel.pagedFiles.collectAsLazyPagingItems()
    val infoTarget by viewModel.infoTarget.collectAsStateWithLifecycle()
    val refreshing by viewModel.refreshing.collectAsStateWithLifecycle()
    val allSelected by viewModel.allSelected.collectAsStateWithLifecycle()
    val isDesktop = LocalPlatformCapabilities.current.isDesktop
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateFolder by remember { mutableStateOf(false) }
    var confirmDeleteLocal by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showAddMenu by remember { mutableStateOf(false) }
    var showMovePicker by remember { mutableStateOf(false) }
    var showCopyPicker by remember { mutableStateOf(false) }
    var showTelegramImport by remember { mutableStateOf(false) }
    var showTelegramImportDestination by remember { mutableStateOf(false) }
    var selectedTelegramDocuments by remember { mutableStateOf<List<RemoteDocument>>(emptyList()) }
    var remoteImportConfirmedUnencrypted by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showSelectionOverflow by remember { mutableStateOf(false) }
    var confirmTrash by remember { mutableStateOf(false) }
    val uploadPicker = LocalMultiFilePicker.current
    val onPickUploads = {
        uploadPicker.pick { references ->
            if (references.isNotEmpty()) viewModel.importAndUpload(references)
        }
    }
    val folderUploadPicker = LocalFolderPicker.current
    val onPickUploadFolder = {
        folderUploadPicker.pick { result ->
            if (result is PickResult.Picked) viewModel.importAndUpload(listOf(result.path))
        }
    }

    val deleteConsentLauncher = LocalDeleteConsentLauncher.current

    CollectSnackbarMessages(viewModel.messages, snackbarHostState)
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(state.folderGone) {
        if (!state.folderGone) return@LaunchedEffect
        val survivor = viewModel.onFolderGone()
        lifecycleOwner.lifecycle.currentStateFlow.first { it.isAtLeast(Lifecycle.State.RESUMED) }
        if (survivor != null) onReplaceFolder(survivor) else onBack?.invoke()
    }
    LaunchedEffect(Unit) {
        viewModel.deleteConsentRequests.collect { request ->
            deleteConsentLauncher.launch(request) { granted ->
                if (granted) viewModel.retryLocalCopyRemoval()
            }
        }
    }

    val working by viewModel.working.collectAsStateWithLifecycle()
    working?.let { BlockingProgressDialog(message = it.resolve()) }

    AppBackHandler(enabled = state.selectionMode) { viewModel.clearSelection() }

    val gridState = rememberLazyGridState()
    gridState.rememberPosition(viewModel.listPosition, state.folders.size + files.itemCount)
    var fabVisible by remember { mutableStateOf(true) }
    val listScrolls by remember {
        derivedStateOf { gridState.canScrollForward || gridState.canScrollBackward }
    }
    LaunchedEffect(listScrolls) { if (!listScrolls) fabVisible = true }
    val fabScrollConnection = remember {
        object : NestedScrollConnection {
            @Suppress("SameReturnValue")
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!listScrolls) return Offset.Zero
                when {
                    available.y < -FAB_SCROLL_THRESHOLD -> fabVisible = false
                    available.y > FAB_SCROLL_THRESHOLD -> fabVisible = true
                }
                return Offset.Zero
            }
        }
    }
    val lifted by rememberToolbarLift(gridState)
    val bindings = LocalShortcutBindings.current

    val keyboardShortcutModifier = if (isDesktop) {
        Modifier.onPreviewKeyEvent { event ->
            val modalOrEditorOpen = showCreateFolder || showSortMenu || showAddMenu ||
                    showMovePicker || showCopyPicker || showTelegramImport ||
                    showTelegramImportDestination || showSelectionOverflow || confirmTrash ||
                    confirmDeleteLocal || renameTarget != null || infoTarget != null
            if (modalOrEditorOpen || event.type != KeyEventType.KeyDown) {
                false
            } else when {
                bindings.matches(ShortcutAction.SEARCH, event) -> {
                    onOpenSearch()
                    true
                }
                bindings.matches(ShortcutAction.NEW_FOLDER, event) -> {
                    showCreateFolder = true
                    true
                }
                else -> false
            }
        }
    } else Modifier

    var highlightedFileId by remember(focusFileId) { mutableStateOf<String?>(null) }
    LaunchedEffect(focusFileId) {
        val target = focusFileId ?: return@LaunchedEffect
        // The effect starts before paging has anything, so wait for the first
        // page rather than giving up on an empty list.
        snapshotFlow { files.itemCount to files.loadState.refresh }
            .first { (count, refresh) -> count > 0 && refresh !is LoadState.Loading }

        var rounds = 0
        while (rounds++ < FOCUS_PAGE_LIMIT) {
            val index = (0 until files.itemCount)
                .firstOrNull { files.peek(it)?.id == target }
            if (index != null) {
                gridState.animateScrollToItem(state.folders.size + index)
                highlightedFileId = target
                delay(FOCUS_HIGHLIGHT_MS.milliseconds)
                highlightedFileId = null
                return@LaunchedEffect
            }
            if (files.loadState.append.endOfPaginationReached) return@LaunchedEffect

            val loaded = files.itemCount
            files[loaded - 1]
            val grew = withTimeoutOrNull(FOCUS_PAGE_WAIT_MS.milliseconds) {
                snapshotFlow { files.itemCount to files.loadState.append.endOfPaginationReached }
                    .first { (count, ended) -> count > loaded || ended }
            }
            if (grew == null) return@LaunchedEffect
        }
    }

    val density = LocalDensity.current
    var snackbarHeight by remember { mutableStateOf(0.dp) }
    val fabLift by animateDpAsState(targetValue = snackbarHeight, label = "fabLift")

    FileDropArea(onDropped = { references -> viewModel.importAndUpload(references) }) {
        Box(modifier = Modifier.fillMaxSize().then(keyboardShortcutModifier)) {
            Scaffold(
                snackbarHost = {},
                topBar = {
                    if (state.selectionMode) {
                        TopAppBar(
                            colors = liftedTopAppBarColors(lifted),
                            title = {
                                Text(
                                    text = stringResource(
                                        Res.string.common_selection_count,
                                        state.selectionCount
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            navigationIcon = {
                                TipIconButton(tooltip = stringResource(Res.string.common_clear_selection), icon = Icons.Filled.Close, onClick = viewModel::clearSelection)
                            },
                            actions = {
                                TipIconButton(
                                    tooltip = if (allSelected) stringResource(Res.string.common_deselect_all) else stringResource(Res.string.common_select_all),
                                    icon = if (allSelected) Icons.Filled.Deselect else Icons.Filled.SelectAll,
                                    onClick = {
                                        if (allSelected) viewModel.clearSelection() else viewModel.selectAll()
                                    }
                                )
                                TipIconButton(tooltip = stringResource(Res.string.files_move), icon = Icons.AutoMirrored.Filled.DriveFileMove, onClick = { showMovePicker = true })
                                TipIconButton(tooltip = stringResource(Res.string.common_move_trash), icon = Icons.Filled.DeleteOutline, onClick = { confirmTrash = true })
                                Box {
                                    TipIconButton(tooltip = stringResource(Res.string.common_actions), icon = Icons.Filled.MoreVert, onClick = { showSelectionOverflow = true })
                                    val fileRevealer = LocalFileRevealer.current
                                    val revealPath = state.capabilities.soleLocalPath
                                        ?.takeIf { path -> remember(path) { File(path).exists() } }
                                    val editableNote = state.capabilities.canEditNote &&
                                            state.selectionCount == 1 &&
                                            state.folderSelection.isEmpty()
                                    val filesOnly = !state.folderInSelection

                                    val organize = buildList {
                                        add(
                                            MenuAction(
                                                label = stringResource(
                                                    if (state.allSelectedFavorite) {
                                                        Res.string.preview_remove_favorites
                                                    } else {
                                                        Res.string.common_add_favorites
                                                    }
                                                ),
                                                icon = if (state.allSelectedFavorite) {
                                                    Icons.Filled.Star
                                                } else {
                                                    Icons.Filled.StarOutline
                                                }
                                            ) { viewModel.favoriteSelected(!state.allSelectedFavorite) }
                                        )
                                        add(
                                            MenuAction(
                                                label = stringResource(
                                                    if (state.allSelectedAvailableOffline) {
                                                        Res.string.common_remove_from_offline
                                                    } else {
                                                        Res.string.common_make_available_offline
                                                    }
                                                ),
                                                icon = Icons.Filled.OfflinePin
                                            ) { viewModel.setSelectedAvailableOffline(!state.allSelectedAvailableOffline) }
                                        )
                                        add(
                                            MenuAction(
                                                label = stringResource(Res.string.files_hide),
                                                icon = Icons.Filled.VisibilityOff
                                            ) { viewModel.hideSelected(true) }
                                        )
                                        add(
                                            MenuAction(
                                                label = stringResource(Res.string.files_archive),
                                                icon = Icons.Filled.Archive
                                            ) { viewModel.archiveSelected(true) }
                                        )
                                    }

                                    val storage = buildList {
                                        if (state.folderInSelection || state.capabilities.canDownload) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_download),
                                                    icon = Icons.Filled.Download
                                                ) { viewModel.downloadSelected() }
                                            )
                                        }
                                        if (filesOnly && state.capabilities.canUpload) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_upload),
                                                    icon = Icons.Filled.Upload
                                                ) { viewModel.uploadSelected() }
                                            )
                                        }
                                        if (filesOnly && state.capabilities.canFreeUpSpace) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_free_space),
                                                    icon = Icons.Filled.CleaningServices
                                                ) { confirmDeleteLocal = true }
                                            )
                                        }
                                        if (fileRevealer != null && revealPath != null) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.files_show_in_file_manager),
                                                    icon = Icons.Filled.FolderOpen
                                                ) { fileRevealer.reveal(revealPath) }
                                            )
                                        }
                                    }

                                    val actions = buildList {
                                        if (filesOnly) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_share),
                                                    icon = Icons.Filled.Share
                                                ) { viewModel.shareSelected() }
                                            )
                                        }
                                        if (state.selectionCount == 1) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_rename),
                                                    icon = Icons.Filled.DriveFileRenameOutline
                                                ) { viewModel.requestRenameSelected() }
                                            )
                                        }
                                        if (filesOnly) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.files_copy),
                                                    icon = Icons.Filled.ContentCopy
                                                ) { showCopyPicker = true }
                                            )
                                        }
                                        if (storage.isNotEmpty()) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.common_storage_actions),
                                                    icon = Icons.Filled.Storage,
                                                    children = storage
                                                )
                                            )
                                        }
                                        add(
                                            MenuAction(
                                                label = stringResource(Res.string.common_organize),
                                                icon = Icons.Filled.Tune,
                                                children = organize
                                            )
                                        )
                                        if (editableNote) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.note_edit_action),
                                                    icon = Icons.Filled.EditNote
                                                ) { viewModel.editSelectedNote() }
                                            )
                                        }
                                        if (state.selectionCount + state.folderSelection.size == 1) {
                                            add(
                                                MenuAction(
                                                    label = stringResource(Res.string.info_details),
                                                    icon = Icons.Outlined.Info
                                                ) { viewModel.showInfoForSelection() }
                                            )
                                        }
                                    }

                                    ActionMenu(
                                        expanded = showSelectionOverflow,
                                        onDismissRequest = { showSelectionOverflow = false },
                                        actions = actions
                                    )
                                }
                            }
                        )
                    } else {
                        FilesTopAppBar(
                            colors = liftedTopAppBarColors(lifted),
                            title = stringResource(Res.string.files),
                            navigationIcon = {
                                onBack?.let {
                                    IconButton(onClick = it) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.common_back))
                                    }
                                }
                            },
                            actions = { showInlineSearch, searchFieldModifier ->
                                RefreshAction(
                                    refreshing = refreshing,
                                    onRefresh = viewModel::refresh
                                )
                                if (showInlineSearch && isDesktop) {
                                    ShortcutTooltip(stringResource(Res.string.files_search), modifier = searchFieldModifier) {
                                        FilesSearchField(
                                            modifier = Modifier.fillMaxWidth(),
                                            onClick = onOpenSearch
                                        )
                                    }
                                } else if (showInlineSearch) {
                                    FilesSearchField(
                                        modifier = searchFieldModifier,
                                        onClick = onOpenSearch
                                    )
                                } else {
                                    TipIconButton(
                                        tooltip = stringResource(Res.string.files_search),
                                        icon = Icons.Filled.Search,
                                        onClick = onOpenSearch
                                    )
                                }
                                if (isDesktop) {
                                    TipIconButton(
                                        tooltip = stringResource(Res.string.files_new_folder),
                                        icon = Icons.Filled.CreateNewFolder,
                                        onClick = { showCreateFolder = true }
                                    )
                                } else {
                                    TipIconButton(
                                        tooltip = stringResource(Res.string.files_new_folder),
                                        icon = Icons.Filled.CreateNewFolder,
                                        onClick = { showCreateFolder = true }
                                    )
                                }
                                ViewModeToggle(
                                    viewMode = state.viewMode,
                                    onModeChange = viewModel::setViewMode,
                                    gridDescription = stringResource(Res.string.view_mode_grid),
                                    listDescription = stringResource(Res.string.view_mode_list)
                                )
                                TipIconButton(
                                    tooltip = stringResource(Res.string.files_sort),
                                    icon = Icons.AutoMirrored.Filled.Sort,
                                    onClick = { showSortMenu = true }
                                )
                                SortMenu(
                                    expanded = showSortMenu,
                                    current = state.sortField,
                                    direction = state.sortDirection,
                                    onDismiss = { showSortMenu = false },
                                    onSelect = { field, direction ->
                                        showSortMenu = false
                                        viewModel.setSort(field, direction)
                                    }
                                )
                            }
                        )
                    }
                },
                floatingActionButton = {
                    AnimatedVisibility(
                        visible = fabVisible && !state.selectionMode,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        FloatingActionButtonMenu(
                            expanded = showAddMenu,
                            modifier = Modifier.padding(
                                bottom = fabLift + if (LocalBottomBarInset.current > 0.dp) {
                                    FabBottomBarInset
                                } else {
                                    0.dp
                                }
                            ),
                            button = {
                                ToggleFloatingActionButton(
                                    checked = showAddMenu,
                                    onCheckedChange = { showAddMenu = it }
                                ) {
                                    Icon(
                                        imageVector = if (showAddMenu) {
                                            Icons.Filled.Close
                                        } else {
                                            Icons.Filled.Add
                                        },
                                        contentDescription = stringResource(Res.string.common_add),
                                        tint = if (showAddMenu) {
                                            MaterialTheme.colorScheme.onPrimary
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                }
                            }
                        ) {
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    showAddMenu = false
                                    showTelegramImport = true
                                },
                                icon = { Icon(Icons.Filled.Download, contentDescription = null) },
                                text = { Text("Importar do Telegram") }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    showAddMenu = false
                                    onPickUploads()
                                },
                                icon = { Icon(Icons.Filled.Upload, contentDescription = null) },
                                text = { Text(stringResource(Res.string.files_add_files)) }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    showAddMenu = false
                                    onPickUploadFolder()
                                },
                                icon = {
                                    Icon(
                                        Icons.Filled.DriveFolderUpload,
                                        contentDescription = null
                                    )
                                },
                                text = { Text(stringResource(Res.string.files_add_folder)) }
                            )
                            FloatingActionButtonMenuItem(
                                onClick = {
                                    showAddMenu = false
                                    onNewNote(state.folderId)
                                },
                                icon = { Icon(Icons.Filled.EditNote, contentDescription = null) },
                                text = { Text(stringResource(Res.string.note_new)) }
                            )
                        }
                    }
                }
            ) { padding ->
                var everLoaded by remember(state.folderId) { mutableStateOf(false) }
                val loadingNow = !state.loaded || files.isInitialLoad
                LaunchedEffect(loadingNow) {
                    if (!loadingNow) everLoaded = true
                }
                val isLoading = loadingNow && !everLoaded
                val isEmpty = files.itemCount == 0 && state.folders.isEmpty() && !loadingNow
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = padding.calculateTopPadding())
                        .nestedScroll(fabScrollConnection)
                ) {
                    if (state.breadcrumbs.size > 1) {
                        Breadcrumbs(crumbs = state.breadcrumbs, onOpen = onOpenCrumb)
                    }
                    RefreshableContent(
                        isRefreshing = refreshing,
                        onRefresh = viewModel::refresh,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        if (isLoading) {
                            CollectionSkeleton(
                                columns = if (state.viewMode == ViewMode.GRID) state.gridSize else 1,
                                contentPadding = PaddingValues(
                                    start = 12.dp,
                                    end = 12.dp,
                                    top = 12.dp,
                                    bottom = 100.dp + padding.calculateBottomPadding() +
                                            LocalBottomBarInset.current
                                ),
                                horizontalSpacing = 10.dp,
                                verticalSpacing = 10.dp
                            )
                        } else if (isEmpty) {
                            EmptyState(
                                icon = Icons.Outlined.FolderOff,
                                title = stringResource(Res.string.files_nothing_here_yet),
                                description = stringResource(Res.string.files_back_import_appear)
                            )
                        } else {
                            FilesContent(
                                highlightedFileId = highlightedFileId,
                                gridState = gridState,
                                state = state,
                                files = files,
                                padding = PaddingValues(
                                    bottom = padding.calculateBottomPadding() +
                                            LocalBottomBarInset.current
                                ),
                                onOpenFolder = onOpenFolder,
                                onOpenFile = onOpenFile,
                                onRequestTrash = { confirmTrash = true },
                                onBack = onBack,
                                viewModel = viewModel
                            )
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
            ) {
                BottomBarSnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.onSizeChanged { size ->
                        snackbarHeight = with(density) { size.height.toDp() }
                    }
                )
            }
        }
    }

    val folderConflict by viewModel.folderConflict.collectAsStateWithLifecycle()
    folderConflict?.let { conflict ->
        val single = conflict.names.singleOrNull()
        AlertDialog(
            onDismissRequest = viewModel::cancelFolderImport,
            title = {
                Text(
                    if (single != null) {
                        stringResource(Res.string.files_folder_exists_title, single)
                    } else {
                        stringResource(Res.string.files_folders_exist_title)
                    }
                )
            },
            text = {
                Text(
                    if (single != null) {
                        stringResource(
                            Res.string.files_folder_exists_message,
                            conflict.renamed.getValue(single)
                        )
                    } else {
                        stringResource(Res.string.files_folders_exist_message)
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::mergeIntoExistingFolders,
                    shapes = ButtonDefaults.shapes()
                ) { Text(stringResource(Res.string.files_folder_merge)) }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = viewModel::cancelFolderImport,
                        shapes = ButtonDefaults.shapes()
                    ) { Text(stringResource(Res.string.common_cancel)) }
                    TextButton(
                        onClick = viewModel::keepBothFolders,
                        shapes = ButtonDefaults.shapes()
                    ) { Text(stringResource(Res.string.files_folder_keep_both)) }
                }
            }
        )
    }

    val fileConflict by viewModel.fileConflict.collectAsStateWithLifecycle()
    fileConflict?.let { conflict ->
        val single = conflict.pending.singleOrNull()
        AlertDialog(
            onDismissRequest = viewModel::cancelFileImport,
            title = {
                Text(
                    if (single != null) {
                        stringResource(Res.string.files_folder_exists_title, single.file.name)
                    } else {
                        stringResource(Res.string.files_files_exist_title)
                    }
                )
            },
            text = {
                Text(
                    stringResource(
                        if (single != null) {
                            Res.string.files_file_exists_message
                        } else {
                            Res.string.files_files_exist_message
                        }
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = viewModel::replaceExistingFiles,
                    shapes = ButtonDefaults.shapes()
                ) { Text(stringResource(Res.string.files_file_replace)) }
            },
            dismissButton = {
                Row {
                    TextButton(
                        onClick = viewModel::cancelFileImport,
                        shapes = ButtonDefaults.shapes()
                    ) { Text(stringResource(Res.string.common_cancel)) }
                    TextButton(
                        onClick = viewModel::keepBothFiles,
                        shapes = ButtonDefaults.shapes()
                    ) { Text(stringResource(Res.string.files_file_keep_both)) }
                }
            }
        )
    }

    if (showMovePicker || showCopyPicker || showTelegramImportDestination) {
        val moving = showMovePicker
        val importingTelegram = showTelegramImportDestination
        FolderPickerHost(
            title = stringResource(
                when {
                    importingTelegram -> Res.string.files_copy_to
                    moving -> Res.string.files_move_to
                    else -> Res.string.files_copy_to
                }
            ),
            confirmLabel = stringResource(
                when {
                    importingTelegram -> Res.string.files_copy_here
                    moving -> Res.string.files_move_here
                    else -> Res.string.files_copy_here
                }
            ),
            loadChildren = viewModel::childFolders,
            createFolder = viewModel::createFolderIn,
            excludedFolderIds = state.folderSelection,
            onConfirm = { target ->
                showMovePicker = false
                showCopyPicker = false
                showTelegramImportDestination = false
                when {
                    importingTelegram -> {
                        showTelegramImport = false
                        val selected = selectedTelegramDocuments
                        scope.launch {
                            var imported = 0
                            var failed = 0
                            selected.forEach { document ->
                                when (viewModel.importTelegramDocument(
                                    document,
                                    target,
                                    confirmUnencrypted = remoteImportConfirmedUnencrypted
                                )) {
                                    is com.drdisagree.teledrive.core.common.AppResult.Success -> imported++
                                    is com.drdisagree.teledrive.core.common.AppResult.Failure -> failed++
                                }
                            }
                            selectedTelegramDocuments = emptyList()
                            remoteImportConfirmedUnencrypted = false
                            snackbarHostState.showSnackbar(
                                if (failed == 0) "Importados: $imported"
                                else "Importados: $imported Â· Falhas: $failed"
                            )
                        }
                    }
                    moving -> viewModel.moveSelected(target)
                    else -> viewModel.copySelected(target)
                }
            },
            onDismiss = {
                showMovePicker = false
                showCopyPicker = false
                showTelegramImportDestination = false
            }
        )
    }
    if (showTelegramImport) {
        TelegramImportDialog(
            viewModel = viewModel,
            onChooseDestination = { documents, confirmedUnencrypted ->
                selectedTelegramDocuments = documents
                remoteImportConfirmedUnencrypted = confirmedUnencrypted
                showTelegramImport = false
                showTelegramImportDestination = true
            },
            onDismiss = { showTelegramImport = false }
        )
    }
    if (showCreateFolder) {
        RenameDialog(
            title = stringResource(Res.string.files_new_folder),
            initialValue = "",
            confirmLabel = stringResource(Res.string.common_create),
            onConfirm = {
                showCreateFolder = false
                viewModel.createFolder(it)
            },
            onDismiss = { showCreateFolder = false }
        )
    }
    renameTarget?.let { target ->
        RenameDialog(
            title = if (target.isFolder) stringResource(Res.string.files_rename_folder) else stringResource(
                Res.string.files_rename_file
            ),
            initialValue = target.name,
            confirmLabel = stringResource(Res.string.common_rename),
            onConfirm = viewModel::confirmRename,
            onDismiss = viewModel::dismissRename
        )
    }
    if (confirmTrash) {
        ConfirmDialog(
            title = stringResource(
                Res.string.common_confirm_trash_count_title,
                state.selectionCount
            ),
            message = stringResource(Res.string.common_restore_trash_emptied),
            confirmLabel = stringResource(Res.string.common_move_trash),
            destructive = true,
            onConfirm = {
                confirmTrash = false
                viewModel.trashSelected()
            },
            onDismiss = { confirmTrash = false }
        )
    }
    if (confirmDeleteLocal) {
        ConfirmDialog(
            title = stringResource(Res.string.files_delete_local_copies),
            message = stringResource(Res.string.files_only_files_verified_telegram),
            confirmLabel = stringResource(Res.string.files_delete_local),
            destructive = true,
            onConfirm = {
                confirmDeleteLocal = false
                viewModel.deleteLocalCopies()
            },
            onDismiss = { confirmDeleteLocal = false }
        )
    }
    LaunchedEffect(Unit) {
        viewModel.editRequests.collect { request ->
            onEditNote(request.fileId, request.title)
        }
    }

    val fileSharer = LocalFileSharer.current
    val shareChooserTitle = stringResource(Res.string.preview_share_chooser_title)
    LaunchedEffect(Unit) {
        viewModel.shareRequests.collect { request ->
            fileSharer.share(request.paths, request.mimeType, shareChooserTitle)
        }
    }

    val sharedUris by viewModel.sharedUris.collectAsStateWithLifecycle()
    if (sharedUris.isNotEmpty()) {
        FolderPickerHost(
            title = stringResource(Res.string.files_share_destination_title),
            confirmLabel = stringResource(Res.string.files_share_destination_confirm),
            loadChildren = viewModel::childFolders,
            createFolder = viewModel::createFolderIn,
            onConfirm = { target -> viewModel.acceptShare(sharedUris, target) },
            onDismiss = viewModel::dismissShare
        )
    }

    val folderInfoTarget by viewModel.folderInfoTarget.collectAsStateWithLifecycle()
    folderInfoTarget?.let { folder ->
        FolderInfoSheet(
            folder = folder,
            colorKey = state.folderColors[folder.id],
            onColorSelected = { colorKey -> viewModel.setFolderColor(folder.id, colorKey) },
            onDismiss = viewModel::dismissFolderInfo
        )
    }

    infoTarget?.let { file ->
        FileInfoSheet(file = file, onDismiss = viewModel::dismissInfo)
    }
}

/** Deep trees keep only the last three folders inline, so the row never grows past one line. */
@Composable
private fun Breadcrumbs(
    crumbs: List<FolderCrumb>,
    onOpen: (String?) -> Unit
) {
    var showCollapsed by remember { mutableStateOf(false) }
    val inlineCount = INLINE_CRUMBS.coerceAtMost(crumbs.size)
    val collapsed = crumbs.dropLast(inlineCount)
    val inline = crumbs.takeLast(inlineCount)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (collapsed.isNotEmpty()) {
            Box {
                CrumbLabel(
                    text = "â€¦",
                    current = false,
                    onClick = { showCollapsed = true }
                )
                DropdownMenu(
                    expanded = showCollapsed,
                    onDismissRequest = { showCollapsed = false }
                ) {
                    collapsed.forEach { crumb ->
                        DropdownMenuItem(
                            text = { Text(crumb.name.resolve()) },
                            onClick = {
                                showCollapsed = false
                                onOpen(crumb.id)
                            }
                        )
                    }
                }
            }
            CrumbSeparator()
        }
        inline.forEachIndexed { index, crumb ->
            if (index > 0) CrumbSeparator()
            CrumbLabel(
                text = crumb.name.resolve(),
                current = index == inline.lastIndex,
                onClick = { onOpen(crumb.id) },
                modifier = Modifier.weight(1f, fill = false)
            )
        }
    }
}

@Composable
private fun CrumbSeparator() {
    Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = null,
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.onSurfaceVariant
    )
}

@Composable
private fun CrumbLabel(
    text: String,
    current: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (current) {
            MaterialTheme.colorScheme.onSurface
        } else {
            MaterialTheme.colorScheme.primary
        },
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .clip(MaterialTheme.shapes.small)
            .then(
                if (current) Modifier else Modifier.clickable(role = Role.Button, onClick = onClick)
            )
            .padding(horizontal = 6.dp, vertical = 4.dp)
    )
}

private const val INLINE_CRUMBS = 3

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilesTopAppBar(
    title: String,
    colors: TopAppBarColors,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable RowScope.(showInlineSearch: Boolean, searchModifier: Modifier) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        // App-bar actions are measured before the title: never let search consume their full width.
        val showInlineSearch = maxWidth >= 600.dp
        val searchWidth = (maxWidth * 0.35f).coerceIn(180.dp, 420.dp)
        // Keep the search near the workspace center while reserving all trailing actions.
        val searchEndGap = ((maxWidth - searchWidth) / 2 - 192.dp).coerceAtLeast(0.dp)
        TopAppBar(
            title = {
                Text(title, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            },
            colors = colors,
            navigationIcon = navigationIcon,
            actions = { actions(showInlineSearch, Modifier.width(searchWidth + searchEndGap).padding(end = searchEndGap)) }
        )
    }
}

@Composable
internal fun FilesSearchField(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = MaterialTheme.shapes.small
    Row(
        modifier = modifier
            .height(48.dp)
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(Res.string.app_search_files),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FilesContent(
    highlightedFileId: String?,
    gridState: LazyGridState,
    state: FilesUiState,
    files: LazyPagingItems<DriveFile>,
    padding: PaddingValues,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onRequestTrash: () -> Unit,
    onBack: (() -> Unit)?,
    viewModel: FilesViewModel
) {
    val isDesktop = LocalPlatformCapabilities.current.isDesktop
    BoxWithConstraints(Modifier.fillMaxSize()) {
        // Reserve master-detail for genuinely wide panes with both child folders and files.
        // Otherwise a folder-only view becomes a narrow stacked list with an empty main pane.
        if (isDesktop && maxWidth >= 1280.dp && state.folders.isNotEmpty() && files.itemCount > 0) {
            Row(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .padding(top = padding.calculateTopPadding(), bottom = padding.calculateBottomPadding())
                ) {
                    Text(
                        text = stringResource(Res.string.search_section_folders),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 8.dp)
                    )
                    if (state.folders.isEmpty()) {
                        Text(
                            text = stringResource(Res.string.common_no_subfolders),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                        )
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(state.folders, key = { "master-folder-${it.id}" }) { folder ->
                                FolderGridItem(
                                    folder = folder,
                                    selected = folder.id in state.folderSelection,
                                    onClick = {
                                        if (state.selectionMode) viewModel.toggleFolderSelection(folder.id)
                                        else onOpenFolder(folder.id)
                                    },
                                    onLongClick = { viewModel.toggleFolderSelection(folder.id) },
                                    folderColor = FolderColorPalette.colorForKey(
                                        state.folderColors[folder.id]
                                    ),
                                    folderColorKey = state.folderColors[folder.id],
                                    onFolderColorSelected = { colorKey ->
                                        viewModel.setFolderColor(folder.id, colorKey)
                                    },
                                    // Centre the fixed-width card inside the 280.dp master pane.
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .wrapContentWidth(Alignment.CenterHorizontally)
                                        .widthIn(max = 240.dp)
                                )
                            }
                        }
                    }
                }
                VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                FilesGridContent(
                    highlightedFileId = highlightedFileId,
                    gridState = gridState,
                    state = state.copy(folders = emptyList()),
                    files = files,
                    padding = padding,
                    onOpenFolder = onOpenFolder,
                    onOpenFile = onOpenFile,
                    onRequestTrash = onRequestTrash,
                    onBack = onBack,
                    viewModel = viewModel
                )
            }
        } else {
            FilesGridContent(
                highlightedFileId = highlightedFileId,
                gridState = gridState,
                state = state,
                files = files,
                padding = padding,
                onOpenFolder = onOpenFolder,
                onOpenFile = onOpenFile,
                onRequestTrash = onRequestTrash,
                onBack = onBack,
                viewModel = viewModel
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FilesGridContent(
    highlightedFileId: String?,
    gridState: LazyGridState,
    state: FilesUiState,
    files: LazyPagingItems<DriveFile>,
    padding: PaddingValues,
    onOpenFolder: (String) -> Unit,
    onOpenFile: (String, PreviewSequence) -> Unit,
    onRequestTrash: () -> Unit,
    onBack: (() -> Unit)?,
    viewModel: FilesViewModel
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
    val isDesktop = LocalPlatformCapabilities.current.isDesktop
    val fileTileSize = FileTileSize.fromGridSize(state.gridSize)
    val gridMode = state.viewMode == ViewMode.GRID
    val fileWidth = fileTileSize.tileWidthDp.dp
    val columns = if (gridMode) {
        ((maxWidth - 24.dp + 10.dp) / (fileWidth + 10.dp)).toInt().coerceAtLeast(1)
    } else 1
    // Desktop cards flow like CSS grid: pick how many fit the pane, then spread the
    // remaining cells across the row so no dead strip is left on the right.
    val folderColumns = if (gridMode && isDesktop) {
        ((maxWidth - 24.dp + 10.dp) / (DESKTOP_FOLDER_TARGET_WIDTH + 10.dp))
            .toInt().coerceAtLeast(1)
    } else 1
    val fileColumns = if (gridMode && isDesktop) {
        ((maxWidth - 24.dp + 10.dp) / (fileWidth + 10.dp)).toInt().coerceAtLeast(1)
    } else 1
    val fileSpan = if (gridMode) fileTileSize.fileSpan else 1
    val gridCells = if (gridMode) GridCells.FixedSize(FILE_GRID_CELL_SIZE) else GridCells.Fixed(1)
    val keyboard = rememberKeyboardCollection(gridState, columns)
    val itemCount = state.folders.size + files.itemCount
    val toggleAt: (Int) -> Unit = { index ->
        if (index < state.folders.size) {
            viewModel.toggleFolderSelection(state.folders[index].id)
        } else {
            files.peek(index - state.folders.size)?.let { viewModel.toggleSelection(it.id) }
        }
    }
    val selectIfNone: (Int) -> Unit = { index -> if (!state.selectionMode) toggleAt(index) }
    val shortcuts = CollectionShortcuts(
        onToggleSelect = toggleAt,
        onSelectAll = viewModel::selectAll,
        onDelete = { index ->
            selectIfNone(index)
            onRequestTrash()
        },
        onRename = { index ->
            if (index < state.folders.size) {
                viewModel.requestRename(null, state.folders[index].id)
            } else {
                files.peek(index - state.folders.size)?.let { viewModel.requestRename(it.id, null) }
            }
        },
        onCut = { index ->
            selectIfNone(index)
            viewModel.cutSelected()
        },
        onPaste = viewModel::paste,
        onBack = onBack,
        onClear = if (state.selectionMode) viewModel::clearSelection else null
    )
    val dragSelect = rememberDragSelect(
        gridState = gridState,
        onStart = viewModel::startRangeSelection,
        onRange = { range ->
            val folderIds = mutableListOf<String>()
            val fileIds = mutableListOf<String>()
            for (index in range) {
                if (index < state.folders.size) {
                    folderIds += state.folders[index].id
                } else {
                    val fileIndex = index - state.folders.size
                    if (fileIndex < files.itemCount) {
                        files.peek(fileIndex)?.let { fileIds += it.id }
                    }
                }
            }
            viewModel.extendRangeSelection(fileIds, folderIds)
        },
        onEnd = viewModel::endRangeSelection
    )
    LazyVerticalGrid(
        state = gridState,
        columns = gridCells,
        modifier = Modifier
            .fillMaxSize()
            .keyboardCollection(
                keyboard,
                itemCount,
                shortcuts,
                label = stringResource(Res.string.nav_files)
            )
            .pinchZoom(onZoomIn = viewModel::zoomIn, onZoomOut = viewModel::zoomOut)
            .then(dragSelect),
        contentPadding = padding.add(horizontal = 12.dp, top = 12.dp, bottom = 100.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val showGridSections = state.viewMode == ViewMode.GRID &&
                state.folders.isNotEmpty() &&
                files.itemCount > 0

        if (showGridSections) {
            item(key = "grid-folders-section", span = { GridItemSpan(maxLineSpan) }) {
                FilesGridSectionHeading(
                    title = stringResource(Res.string.search_section_folders),
                    count = state.folders.size
                )
            }
        }

        items(
            count = state.folders.size,
            key = { "folder-${state.folders[it].id}" },
            span = { index ->
                when {
                    state.viewMode != ViewMode.GRID -> GridItemSpan(1)
                    !isDesktop -> GridItemSpan(minOf(MOBILE_FOLDER_SPAN, maxLineSpan))
                    else -> {
                        val perRow = folderColumns.coerceIn(1, maxLineSpan)
                        // Equal width for every folder; leftover cells stay centred instead of
                        // stretching only the first cards of a row.
                        GridItemSpan((maxLineSpan / perRow).coerceAtLeast(1))
                    }
                }
            }
        ) { index ->
            val folder = state.folders[index]
            val folderSelected = folder.id in state.folderSelection
            if (state.viewMode == ViewMode.GRID) {
                val onClick = {
                    if (!isDesktop && state.selectionMode) {
                        viewModel.toggleFolderSelection(folder.id)
                    } else {
                        viewModel.clearSelection()
                        onOpenFolder(folder.id)
                    }
                }
                val onLongClick = { viewModel.toggleFolderSelection(folder.id) }
                if (isDesktop) {
                    FolderGridItem(
                        folder = folder,
                        selected = folderSelected,
                        onClick = onClick,
                        onLongClick = onLongClick,
                        clickToSelect = state.desktopClickToSelect,
                        onDoubleClick = { viewModel.clearSelection(); onOpenFolder(folder.id) },
                        folderColor = FolderColorPalette.colorForKey(
                            state.folderColors[folder.id]
                        ),
                        folderColorKey = state.folderColors[folder.id],
                        onFolderColorSelected = { colorKey ->
                            viewModel.setFolderColor(folder.id, colorKey)
                        },
                        modifier = Modifier.keyboardCollectionItem(keyboard, index).animateItem()
                    )
                } else {
                    FolderGridItem(
                        folder = folder,
                        selected = folderSelected,
                        onClick = onClick,
                        onLongClick = onLongClick,
                        clickToSelect = isDesktop && state.desktopClickToSelect,
                        onDoubleClick = { viewModel.clearSelection(); onOpenFolder(folder.id) },
                        folderColor = FolderColorPalette.colorForKey(
                            state.folderColors[folder.id]
                        ),
                        folderColorKey = state.folderColors[folder.id],
                        onFolderColorSelected = { colorKey ->
                            viewModel.setFolderColor(folder.id, colorKey)
                        },
                        modifier = Modifier.keyboardCollectionItem(keyboard, index).animateItem()
                    )
                }
            } else {
                FolderRow(
                    folder = folder,
                    selected = folderSelected,
                    showSelectionControl = isDesktop && (!state.desktopClickToSelect || folderSelected),
                    clickToSelect = isDesktop && state.desktopClickToSelect,
                    onDoubleClick = { viewModel.clearSelection(); onOpenFolder(folder.id) },
                    folderColor = FolderColorPalette.colorForKey(
                        state.folderColors[folder.id]
                    ),
                    folderColorKey = state.folderColors[folder.id],
                    onFolderColorSelected = { colorKey ->
                        viewModel.setFolderColor(folder.id, colorKey)
                    },
                    onClick = {
                        if (!isDesktop && state.selectionMode) {
                            viewModel.toggleFolderSelection(folder.id)
                        } else {
                            viewModel.clearSelection()
                            onOpenFolder(folder.id)
                        }
                    },
                    onLongClick = { viewModel.toggleFolderSelection(folder.id) },
                    modifier = Modifier
                        .keyboardCollectionItem(keyboard, index)
                        .animateItem()
                )
            }
        }

        if (showGridSections) {
            item(key = "grid-files-divider", span = { GridItemSpan(maxLineSpan) }) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
            item(key = "grid-files-section", span = { GridItemSpan(maxLineSpan) }) {
                FilesGridSectionHeading(
                    title = stringResource(Res.string.search_section_files),
                    count = files.itemCount
                )
            }
        }

        if (isDesktop && state.viewMode == ViewMode.LIST && files.itemCount > 0) {
            item(key = "desktop-file-columns-header", span = { GridItemSpan(maxLineSpan) }) {
                DesktopFileColumnsHeader()
            }
        }

        items(
            count = files.itemCount,
            key = files.itemKey { "file-${it.id}" },
            span = { index ->
                when {
                    state.viewMode != ViewMode.GRID -> GridItemSpan(1)
                    !isDesktop -> GridItemSpan(minOf(fileSpan, maxLineSpan))
                    else -> {
                        val perRow = fileColumns.coerceIn(1, maxLineSpan)
                        // Equal width for every file. Distributing remainder cells per item made
                        // the first card of each row wider (and taller) than the rest.
                        GridItemSpan((maxLineSpan / perRow).coerceAtLeast(1))
                    }
                }
            }
        ) { index ->
            val file = files[index] ?: return@items
            val selected = file.id in state.selection
            val highlighted = file.id == highlightedFileId
            val openFile = {
                onOpenFile(
                    file.id,
                    PreviewSequence(
                        folderId = state.folderId,
                        filterByFolder = true,
                        sortField = state.sortField,
                        sortDirection = state.sortDirection
                    )
                )
            }
            if (state.viewMode == ViewMode.GRID) {
                FileGridItem(
                    file = file,
                    selected = selected,
                    showMetadata = true,
                    thumbnailAspectRatio = fileTileSize.thumbnailAspectRatio,
                    clickToSelect = isDesktop && state.desktopClickToSelect,
                    onDoubleClick = openFile,
                    onClick = {
                        if (!isDesktop && state.selectionMode) viewModel.toggleSelection(file.id)
                        else openFile()
                    },
                    onLongClick = { viewModel.toggleSelection(file.id) },
                    modifier = Modifier
                        .keyboardCollectionItem(keyboard, state.folders.size + index)
                        .animateItem()
                        .focusHighlight(highlighted)
                )
            } else {
                FileListItem(
                    file = file,
                    selected = selected,
                    selectionMode = state.selectionMode,
                    desktopColumns = isDesktop,
                    clickToSelect = isDesktop && state.desktopClickToSelect,
                    onDoubleClick = openFile,
                    onClick = {
                        if (!isDesktop && state.selectionMode) viewModel.toggleSelection(file.id)
                        else openFile()
                    },
                    onLongClick = { viewModel.toggleSelection(file.id) },
                    modifier = Modifier
                        .keyboardCollectionItem(keyboard, state.folders.size + index)
                        .animateItem()
                        .focusHighlight(highlighted)
                )
            }
        }
    }
    }
}

@Composable
private fun FilesGridSectionHeading(title: String, count: Int) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun DesktopFileColumnsHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(48.dp))
        Spacer(Modifier.width(14.dp))
        Text(
            text = stringResource(Res.string.files_sort_name),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(2.2f)
        )
        Text(
            text = stringResource(Res.string.files_sort_type),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.8f)
        )
        Text(
            text = stringResource(Res.string.files_sort_size),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = stringResource(Res.string.files_sort_date_modified),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(112.dp)
        )
    }
}

@Composable
internal fun ShortcutTooltip(
    label: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    TooltippedContent(tooltip = label, modifier = modifier, content = content)
}

private val FILE_GRID_CELL_SIZE = 48.dp
private val DESKTOP_FOLDER_TARGET_WIDTH = 250.dp
private const val MOBILE_FOLDER_SPAN = 2

@Composable
internal fun FolderPickerHost(
    title: String,
    confirmLabel: String,
    loadChildren: suspend (String?) -> List<DriveFolder>,
    createFolder: suspend (String?, String) -> Boolean,
    onConfirm: (String?) -> Unit,
    onDismiss: () -> Unit,
    excludedFolderIds: Set<String> = emptySet()
) {
    val childrenCache = remember { mutableStateMapOf<String, List<DriveFolder>>() }
    val namesCache = remember { mutableStateMapOf<String, String>() }
    val parentsCache = remember { mutableStateMapOf<String, String?>() }
    var requestedLevel by remember { mutableStateOf<String?>(ROOT_KEY) }
    var reloadToken by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(requestedLevel, reloadToken) {
        val level = requestedLevel ?: return@LaunchedEffect
        val parentId = level.takeIf { it != ROOT_KEY }
        val folders = loadChildren(parentId)
        childrenCache[level] = folders
        folders.forEach { folder ->
            namesCache[folder.id] = folder.name
            parentsCache[folder.id] = parentId
        }
    }

    FolderPickerDialog(
        title = title,
        confirmLabel = confirmLabel,
        childrenOf = { parentId ->
            val key = parentId ?: ROOT_KEY
            childrenCache[key] ?: run {
                requestedLevel = key
                emptyList()
            }
        },
        nameOf = { namesCache[it].orEmpty() },
        parentOf = { parentsCache[it] },
        excludedFolderIds = excludedFolderIds,
        onCreateFolder = { parentId, name ->
            scope.launch {
                if (createFolder(parentId, name)) {
                    childrenCache.remove(parentId ?: ROOT_KEY)
                    requestedLevel = parentId ?: ROOT_KEY
                    reloadToken++
                }
            }
        },
        onConfirm = onConfirm,
        onDismiss = onDismiss
    )
}

private const val ROOT_KEY = "__root__"

private const val FAB_SCROLL_THRESHOLD = 6f


/** Draws over the item, since both item shapes paint their own background. */
@Composable
private fun Modifier.focusHighlight(active: Boolean): Modifier {
    val alpha by animateFloatAsState(
        targetValue = if (active) FOCUS_TINT_ALPHA else 0f,
        label = "focusHighlight"
    )
    val tint = MaterialTheme.colorScheme.secondary
    return drawWithContent {
        drawContent()
        if (alpha <= 0f) return@drawWithContent
        val corners = CornerRadius(FOCUS_TINT_RADIUS.toPx())
        drawRoundRect(color = tint, alpha = alpha * FOCUS_FILL_SCALE, cornerRadius = corners)
        // A tint alone disappears against a bright thumbnail, so the outline
        // carries the signal and the fill only softens it.
        drawRoundRect(
            color = tint,
            alpha = alpha,
            cornerRadius = corners,
            style = Stroke(width = FOCUS_OUTLINE_WIDTH.toPx())
        )
    }
}

private const val FOCUS_PAGE_LIMIT = 10
private const val FOCUS_PAGE_WAIT_MS = 5_000L
private const val FOCUS_HIGHLIGHT_MS = 1_800L
private const val FOCUS_TINT_ALPHA = 0.9f
private const val FOCUS_FILL_SCALE = 0.25f
private val FOCUS_OUTLINE_WIDTH = 3.dp
private val FOCUS_TINT_RADIUS = 18.dp