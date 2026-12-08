package com.cta.pdrc.sendero

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.cta.pdrc.sendero.ui.components.MainTab
import com.cta.pdrc.sendero.ui.components.SenderoBottomBar
import com.cta.pdrc.sendero.ui.screens.AuthScreen
import com.cta.pdrc.sendero.ui.screens.CalendarScreen
import com.cta.pdrc.sendero.ui.screens.TodayScreen
import com.cta.pdrc.sendero.ui.theme.SenderoBackground
import com.cta.pdrc.sendero.ui.theme.SenderoTheme
import com.cta.pdrc.sendero.viewmodel.AuthViewModel
import com.cta.pdrc.sendero.viewmodel.CalendarViewModel
import com.cta.pdrc.sendero.viewmodel.TodayViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            SenderoTheme {
                SenderoApp()
            }
        }
    }
}

@Composable
private fun SenderoApp(
    authViewModel: AuthViewModel = viewModel(),
    todayViewModel: TodayViewModel = viewModel(),
    calendarViewModel: CalendarViewModel = viewModel()
) {
    val authState by authViewModel.uiState.collectAsState()
    val todayState by todayViewModel.uiState.collectAsState()
    val calendarState by calendarViewModel.uiState.collectAsState()

    val currentUser = authState.session
    if (currentUser == null) {
        AuthScreen(
            uiState = authState,
            onModeChange = authViewModel::setRegisterMode,
            onNameChange = authViewModel::onNameChange,
            onEmailChange = authViewModel::onEmailChange,
            onPasswordChange = authViewModel::onPasswordChange,
            onSubmit = authViewModel::submit
        )
        return
    }

    var selectedTab by rememberSaveable { mutableStateOf(MainTab.TODAY) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SenderoBackground,
        bottomBar = {
            SenderoBottomBar(
                selectedTab = selectedTab,
                onSelectTab = { newTab ->
                    if (newTab != selectedTab) {
                        calendarViewModel.stopPlayback()
                        todayViewModel.clearMessages()
                        selectedTab = newTab
                    }
                }
            )
        }
    ) { innerPadding ->
        when (selectedTab) {
            MainTab.TODAY -> {
                TodayScreen(
                    user = currentUser,
                    uiState = todayState,
                    onToggleRecording = todayViewModel::toggleRecording,
                    onTogglePreview = todayViewModel::togglePreview,
                    onSelectFeeling = todayViewModel::selectFeeling,
                    onPhotoSelected = todayViewModel::setPhotoFromUri,
                    onRemovePhoto = todayViewModel::removePhoto,
                    onSaveDay = {
                        todayViewModel.saveDay(
                            userId = currentUser.id,
                            onSaved = {
                                calendarViewModel.loadRegisters(currentUser.id)
                            }
                        )
                    },
                    onLogout = {
                        calendarViewModel.stopPlayback()
                        authViewModel.logout()
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            MainTab.CALENDAR -> {
                CalendarScreen(
                    user = currentUser,
                    uiState = calendarState,
                    onRefresh = { calendarViewModel.loadRegisters(currentUser.id) },
                    onSelectDate = calendarViewModel::selectDate,
                    onTogglePlayAudio = calendarViewModel::togglePlaySelectedAudio,
                    onStopAudio = calendarViewModel::stopPlayback,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
