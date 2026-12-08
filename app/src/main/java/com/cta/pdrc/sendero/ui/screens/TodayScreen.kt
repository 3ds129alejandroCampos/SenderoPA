package com.cta.pdrc.sendero.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.cta.pdrc.sendero.data.model.Feeling
import com.cta.pdrc.sendero.data.model.UserSession
import com.cta.pdrc.sendero.ui.components.AudioRecorderCard
import com.cta.pdrc.sendero.ui.components.FeelingSelectorCard
import com.cta.pdrc.sendero.ui.components.PhotoPickerCard
import com.cta.pdrc.sendero.ui.theme.SenderoBackground
import com.cta.pdrc.sendero.ui.theme.SenderoCardWhite
import com.cta.pdrc.sendero.ui.theme.SenderoError
import com.cta.pdrc.sendero.ui.theme.SenderoPrimary
import com.cta.pdrc.sendero.ui.theme.SenderoPrimarySoft
import com.cta.pdrc.sendero.ui.theme.SenderoSageBadgeBg
import com.cta.pdrc.sendero.ui.theme.SenderoSageBadgeText
import com.cta.pdrc.sendero.ui.theme.SenderoTextSecondary
import com.cta.pdrc.sendero.util.DateUtils
import com.cta.pdrc.sendero.util.ImageUtils
import com.cta.pdrc.sendero.viewmodel.TodayUiState

@Composable
fun TodayScreen(
    user: UserSession,
    uiState: TodayUiState,
    onToggleRecording: () -> Unit,
    onTogglePreview: () -> Unit,
    onSelectFeeling: (Feeling) -> Unit,
    onPhotoSelected: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onSaveDay: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val todayLabel = remember { DateUtils.formatTodaySpanish() }
    var showPhotoDialog by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    // Microphone permission launcher
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onToggleRecording()
        }
    }

    // Camera capture launcher
    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            onPhotoSelected(uri)
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val file = ImageUtils.createCameraImageFile(context)
            val uri = ImageUtils.getFileProviderUri(context, file)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        }
    }

    // Gallery photo picker launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onPhotoSelected(uri)
        }
    }

    fun launchCamera() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            val file = ImageUtils.createCameraImageFile(context)
            val uri = ImageUtils.getFileProviderUri(context, file)
            pendingCameraUri = uri
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun handleMicClick() {
        if (uiState.isRecording) {
            onToggleRecording()
            return
        }
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onToggleRecording()
        } else {
            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SenderoBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = todayLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SenderoTextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Bienvenido, ${user.name}",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(SenderoPrimarySoft)
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Hoy",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = SenderoPrimary
                    )
                }
                IconButton(onClick = onLogout) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Logout,
                        contentDescription = "Cerrar sesión",
                        tint = SenderoTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        // Card 1: Voice Recorder (Microphone sensor)
        AudioRecorderCard(
            isRecording = uiState.isRecording,
            displaySeconds = uiState.displaySeconds,
            maxSeconds = uiState.maxSeconds,
            progress = uiState.progress,
            hasRecordedAudio = uiState.recordedAudioFile != null,
            isPreviewPlaying = uiState.isPreviewPlaying,
            onMicClick = ::handleMicClick,
            onPreviewClick = onTogglePreview
        )

        // Card 2: Feeling color selector
        FeelingSelectorCard(
            selectedFeeling = uiState.selectedFeeling,
            onSelectFeeling = onSelectFeeling
        )

        // Card 3: Optional photo (Camera sensor / Gallery)
        PhotoPickerCard(
            photoFile = uiState.photoFile,
            onPickPhotoClick = { showPhotoDialog = true },
            onRemovePhotoClick = onRemovePhoto
        )

        // Feedback banners
        if (!uiState.errorMessage.isNullOrBlank()) {
            Surface(
                color = SenderoError.copy(alpha = 0.10f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.errorMessage,
                    color = SenderoError,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        if (!uiState.successMessage.isNullOrBlank()) {
            Surface(
                color = SenderoSageBadgeBg,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = uiState.successMessage,
                    color = SenderoSageBadgeText,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }

        // Save button
        Button(
            onClick = onSaveDay,
            enabled = !uiState.isUploading && !uiState.isRecording,
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SenderoPrimary,
                contentColor = Color.White,
                disabledContainerColor = SenderoPrimary.copy(alpha = 0.6f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            if (uiState.isUploading) {
                CircularProgressIndicator(
                    color = Color.White,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Guardando...",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
            } else {
                Text(
                    text = "Guardar mi día",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
    }

    if (showPhotoDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoDialog = false },
            containerColor = SenderoCardWhite,
            title = {
                Text(
                    text = "Foto de tu día",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Elige cómo quieres agregar la foto de hoy:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            showPhotoDialog = false
                            launchCamera()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SenderoPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoCamera,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Tomar foto con cámara")
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoDialog = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = SenderoPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Elegir de galería", color = SenderoPrimary)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoDialog = false }) {
                    Text("Cancelar", color = SenderoTextSecondary)
                }
            }
        )
    }
}
