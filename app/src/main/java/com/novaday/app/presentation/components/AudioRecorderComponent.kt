package com.novaday.app.presentation.components

import android.Manifest
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.novaday.app.domain.model.NovaAudio
import com.novaday.app.presentation.theme.NovaPurple
import com.novaday.app.presentation.theme.NovaWhiteAlpha15
import com.novaday.app.presentation.theme.NovaWhiteAlpha60
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Section Magnétophone réutilisable aux 3 niveaux.
 * - Enregistrement via MediaRecorder
 * - Lecture via MediaPlayer
 * - Gestion permission RECORD_AUDIO
 */
@Composable
fun AudioRecorderSection(
    audios      : List<NovaAudio>,
    parentType  : String,
    onSave      : (path: String, nom: String, durationMs: Long) -> Unit,
    onDelete    : (Long) -> Unit,
    modifier    : Modifier = Modifier
) {
    val context      = LocalContext.current
    val scope        = rememberCoroutineScope()

    var hasPermission    by remember { mutableStateOf(false) }
    var isRecording      by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableStateOf(0) }
    var playingId        by remember { mutableStateOf<Long?>(null) }

    var recorder     by remember { mutableStateOf<MediaRecorder?>(null) }
    var player       by remember { mutableStateOf<MediaPlayer?>(null) }
    var currentPath  by remember { mutableStateOf<String?>(null) }
    var recordStart  by remember { mutableStateOf(0L) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasPermission = granted }

    // Vérif permission au démarrage
    LaunchedEffect(Unit) {
        hasPermission = context.checkSelfPermission(Manifest.permission.RECORD_AUDIO) ==
                android.content.pm.PackageManager.PERMISSION_GRANTED
    }

    // Timer d'enregistrement
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingSeconds = 0
            while (isRecording) {
                delay(1000)
                recordingSeconds++
            }
        }
    }

    // Nettoyage au dispose
    DisposableEffect(Unit) {
        onDispose {
            recorder?.release()
            player?.release()
        }
    }

    fun formatDuration(seconds: Int): String {
        val m = seconds / 60
        val s = seconds % 60
        return "%02d:%02d".format(m, s)
    }

    fun formatDurationMs(ms: Long) = formatDuration((ms / 1000).toInt())

    fun stopPlayback() {
        player?.stop()
        player?.release()
        player = null
        playingId = null
    }

    fun startPlayback(audio: NovaAudio) {
        stopPlayback()
        try {
            player = MediaPlayer().apply {
                setDataSource(audio.path)
                prepare()
                start()
                setOnCompletionListener { playingId = null }
            }
            playingId = audio.id
        } catch (e: Exception) {
            playingId = null
        }
    }

    fun startRecording() {
        val dir  = File(context.filesDir, "audios").also { it.mkdirs() }
        val ts   = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val file = File(dir, "NOVA_AUDIO_$ts.mp4")
        currentPath = file.absolutePath

        @Suppress("DEPRECATION")
        recorder = (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            MediaRecorder(context) else MediaRecorder()).apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recordStart = System.currentTimeMillis()
        isRecording = true
    }

    fun stopRecording() {
        val duration = System.currentTimeMillis() - recordStart
        try {
            recorder?.stop()
            recorder?.release()
        } catch (_: Exception) {}
        recorder = null
        isRecording = false

        val path = currentPath ?: return
        val nom  = "Mémo ${audios.size + 1}"
        onSave(path, nom, duration)
        currentPath = null
    }

    // ── Animation bouton enregistrement ────────────────────────────────────────
    val infiniteTransition = rememberInfiniteTransition(label = "rec_pulse")
    val recScale by infiniteTransition.animateFloat(
        initialValue  = 1f,
        targetValue   = 1.15f,
        animationSpec = infiniteRepeatable(
            animation  = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_scale"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        colors   = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.08f)),
        shape    = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ── En-tête ────────────────────────────────────────────────────
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🎙", fontSize = 16.sp, modifier = Modifier.padding(end = 6.dp))
                    Text(
                        "MAGNÉTOPHONE",
                        style         = MaterialTheme.typography.labelSmall,
                        color         = Color.White.copy(alpha = 0.5f),
                        fontSize      = 10.sp,
                        letterSpacing = 1.sp
                    )
                }
                if (audios.isNotEmpty()) {
                    Text(
                        "${audios.size} mémo${if (audios.size > 1) "s" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = NovaPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            // ── Bouton enregistrement ──────────────────────────────────────
            if (!hasPermission) {
                OutlinedButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) },
                    modifier = Modifier.fillMaxWidth(),
                    colors   = ButtonDefaults.outlinedButtonColors(contentColor = NovaPurple),
                    border   = androidx.compose.foundation.BorderStroke(1.dp, NovaPurple.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Default.Mic, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Autoriser le microphone")
                }
            } else {
                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    // Bouton principal
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .scale(if (isRecording) recScale else 1f)
                            .clip(CircleShape)
                            .background(
                                if (isRecording) Color(0xFFFF4757).copy(alpha = 0.9f)
                                else NovaPurple.copy(alpha = 0.8f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(
                            onClick = {
                                if (isRecording) stopRecording() else startRecording()
                            }
                        ) {
                            Icon(
                                if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = if (isRecording) "Arrêter" else "Enregistrer",
                                tint     = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    AnimatedVisibility(visible = isRecording) {
                        Row(
                            modifier          = Modifier.padding(start = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFF4757))
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                formatDuration(recordingSeconds),
                                style      = MaterialTheme.typography.titleMedium,
                                color      = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (!isRecording) {
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Appuie pour enregistrer",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.4f)
                        )
                    }
                }
            }

            // ── Liste des enregistrements ──────────────────────────────────
            if (audios.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = NovaWhiteAlpha15)
                Spacer(Modifier.height(8.dp))

                audios.forEach { audio ->
                    val isPlaying = playingId == audio.id

                    Row(
                        modifier          = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Play/Pause
                        IconButton(
                            onClick  = {
                                if (isPlaying) stopPlayback()
                                else startPlayback(audio)
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isPlaying) NovaPurple.copy(alpha = 0.3f)
                                    else Color.White.copy(alpha = 0.1f)
                                )
                        ) {
                            Icon(
                                if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                null,
                                tint     = if (isPlaying) NovaPurple else NovaWhiteAlpha60,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                audio.nom.ifBlank { "Mémo" },
                                style      = MaterialTheme.typography.bodyMedium,
                                color      = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                formatDurationMs(audio.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }

                        // Supprimer
                        IconButton(
                            onClick  = {
                                if (isPlaying) stopPlayback()
                                onDelete(audio.id)
                                // Supprimer le fichier physique
                                try { File(audio.path).delete() } catch (_: Exception) {}
                            },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                null,
                                tint     = Color.White.copy(alpha = 0.3f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
      