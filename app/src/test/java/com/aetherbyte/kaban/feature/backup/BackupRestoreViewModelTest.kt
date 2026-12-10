package com.aetherbyte.kaban.feature.backup

import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.AppError
import com.aetherbyte.kaban.core.common.ConflictReason
import com.aetherbyte.kaban.core.common.SnackbarController
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.domain.model.ImportMode
import com.aetherbyte.kaban.domain.model.ImportSummary
import com.aetherbyte.kaban.fakes.FakeDataManagementRepository
import com.aetherbyte.kaban.fakes.FakePreferencesRepository
import com.aetherbyte.kaban.fakes.FixedClock
import com.aetherbyte.kaban.fakes.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class BackupRestoreViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var dataRepo: FakeDataManagementRepository
    private lateinit var prefsRepo: FakePreferencesRepository
    private lateinit var snackbarController: SnackbarController
    private lateinit var viewModel: BackupRestoreViewModel
    private val clock = FixedClock(LocalDate.of(2026, 11, 20))

    @Before
    fun setup() {
        dataRepo = FakeDataManagementRepository()
        prefsRepo = FakePreferencesRepository()
        snackbarController = SnackbarController()
        viewModel = BackupRestoreViewModel(
            dataManagementRepository = dataRepo,
            preferencesRepository = prefsRepo,
            authRepository = com.aetherbyte.kaban.fakes.FakeAuthRepository(),
            snackbarController = snackbarController,
            clock = clock
        )
    }

    @Test
    fun export_success_callsRepositoryAndUpdatesState() = runTest {
        val out = ByteArrayOutputStream()
        viewModel.onExport(out)

        assertEquals(1, dataRepo.exportedCount)
        val state = viewModel.uiState.value
        assertFalse(state.isWorking)
        assertNull(state.error)
    }

    @Test
    fun export_nullStream_setsError() = runTest {
        viewModel.onExport(null)

        assertEquals(0, dataRepo.exportedCount)
        val state = viewModel.uiState.value
        assertEquals(UiText.Resource(R.string.error_storage), state.error)
    }

    @Test
    fun filePicked_opensImportOptionsDialog() = runTest {
        viewModel.onFilePicked("content://test/uri")

        val state = viewModel.uiState.value
        assertTrue(state.showImportOptionsDialog)
        assertEquals("content://test/uri", state.pendingImportUriString)
    }

    @Test
    fun selectMergeMode_callsRepositoryImport() = runTest {
        viewModel.onFilePicked("content://test/uri")
        dataRepo.importSummaryToReturn = ImportSummary(5, 10, 2, 1)

        val stream = ByteArrayInputStream("{}".toByteArray())
        viewModel.onSelectImportMode(ImportMode.MERGE) { stream }

        assertEquals(1, dataRepo.importedCount)
        val state = viewModel.uiState.value
        assertFalse(state.showImportOptionsDialog)
        assertEquals(ImportSummary(5, 10, 2, 1), state.importSummary)
    }

    @Test
    fun selectReplaceAllMode_opensConfirmDialogThenImport() = runTest {
        viewModel.onFilePicked("content://test/uri")
        viewModel.onSelectImportMode(ImportMode.REPLACE_ALL) { null }

        var state = viewModel.uiState.value
        assertFalse(state.showImportOptionsDialog)
        assertTrue(state.showReplaceConfirmDialog)

        val stream = ByteArrayInputStream("{}".toByteArray())
        viewModel.onConfirmReplaceAll { stream }

        assertEquals(1, dataRepo.importedCount)
        state = viewModel.uiState.value
        assertFalse(state.showReplaceConfirmDialog)
    }

    @Test
    fun deleteData_typedDelete_callsRepositoryDeleteAll() = runTest {
        viewModel.onOpenDeleteDialog()
        assertTrue(viewModel.uiState.value.showDeleteConfirmDialog)

        // Type incorrect text
        viewModel.onDeleteTypedTextChange("delete")
        viewModel.onConfirmDeleteAll()
        assertEquals(0, dataRepo.deletedAllCount)

        // Type exact DELETE
        viewModel.onDeleteTypedTextChange("DELETE")
        viewModel.onConfirmDeleteAll()
        assertEquals(1, dataRepo.deletedAllCount)
        assertFalse(viewModel.uiState.value.showDeleteConfirmDialog)
    }

    @Test
    fun importFailure_setsError() = runTest {
        dataRepo.failNext = AppError.Conflict(ConflictReason.BACKUP_INVALID)

        val stream = ByteArrayInputStream("{}".toByteArray())
        viewModel.onSelectImportMode(ImportMode.MERGE) { stream }

        val state = viewModel.uiState.value
        assertEquals(UiText.Resource(R.string.error_backup_invalid), state.error)
    }
}
