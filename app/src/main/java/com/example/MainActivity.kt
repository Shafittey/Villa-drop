package com.example

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.VillaStopRepository
import com.example.ui.VillaDropScreen
import com.example.ui.VillaDropViewModel
import com.example.ui.theme.VillaDropTheme

class MainActivity : ComponentActivity() {

    private val viewModel: VillaDropViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repository = VillaStopRepository(db.villaStopDao())
        VillaDropViewModel.Factory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(uiState.keepScreenAwake) {
                if (uiState.keepScreenAwake) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                }
            }

            VillaDropTheme {
                VillaDropScreen(
                    uiState = uiState,
                    events = viewModel.events,
                    onInputChanged = viewModel::onInputChanged,
                    onSubmitInput = viewModel::submitInput,
                    onCheckOffStop = viewModel::checkOffStop,
                    onUndoComplete = viewModel::undoComplete,
                    onMoveToTop = viewModel::moveToTop,
                    onAdjustGuestCount = viewModel::adjustGuestCount,
                    onReaddFromHistory = viewModel::readdFromHistory,
                    onToggleHistorySheet = viewModel::setHistorySheetOpen,
                    onToggleClearDialog = viewModel::setClearDialogOpen,
                    onConfirmClearQueue = viewModel::clearActiveQueue,
                    onClearHistory = viewModel::clearHistory,
                    onToggleKeepAwake = viewModel::toggleKeepScreenAwake,
                )
            }
        }
    }
}
