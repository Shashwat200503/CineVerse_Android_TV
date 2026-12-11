package com.cineverse.tv.ui.player

import android.app.Activity
import android.os.SystemClock
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.tv.material3.Text
import com.cineverse.tv.ui.theme.CineColors
import com.cineverse.tv.util.MediaTypes
import com.cineverse.tv.util.PlayerConfig
import com.cineverse.tv.ui.components.LoadingSpinner
import kotlinx.coroutines.delay
import java.util.Locale
import androidx.media3.common.MediaItem as ExoMediaItem

private const val SEEK_STEP_MS = 10_000L
private const val SAVE_INTERVAL_MS = 3_000L
private const val HIDE_CONTROLS_AFTER_MS = 4_000L

private data class AudioOption(
    val group: Tracks.Group,
    val index: Int,
    val label: String,
    val selected: Boolean
)

@Composable
fun PlayerScreen(
    type: String,
    id: Int,
    season: Int,
    episode: Int,
    onBack: () -> Unit,
    vm: PlayerViewModel = hiltViewModel()
) {
    LaunchedEffect(type, id, season, episode) { vm.load(type, id, season, episode) }
    val info by vm.info.collectAsStateWithLifecycle()
    val ready = info

    if (ready == null) {
        BackHandler { onBack() }
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            LoadingSpinner()
        }
    } else {
        PlayerContent(
            title = ready.item.title,
            subtitle = if (type == MediaTypes.TV && season > 0) "Season $season  •  Episode $episode" else "",
            resumeMs = ready.resumeMs,
            onSaveProgress = vm::saveProgress,
            onBack = onBack
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
private fun PlayerContent(
    title: String,
    subtitle: String,
    resumeMs: Long,
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val saveProgress by rememberUpdatedState(onSaveProgress)

    // ---- The native ExoPlayer (no WebView anywhere) ----
    val exo = remember {
        ExoPlayer.Builder(context)
            .setHandleAudioBecomingNoisy(true)
            .build()
            .apply {
                setAudioAttributes(AudioAttributes.DEFAULT, true)
                setMediaItem(ExoMediaItem.fromUri(PlayerConfig.SAMPLE_VIDEO_URL), resumeMs)
                prepare()
                playWhenReady = true
            }
    }

    // ---- UI state ----
    var isPlaying by remember { mutableStateOf(false) }
    var playbackState by remember { mutableIntStateOf(Player.STATE_IDLE) }
    var positionMs by remember { mutableLongStateOf(resumeMs) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var audioOptions by remember { mutableStateOf<List<AudioOption>>(emptyList()) }
    var controlsVisible by remember { mutableStateOf(true) }
    var interactionTick by remember { mutableIntStateOf(0) }
    var zoomToFill by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var menuIndex by remember { mutableIntStateOf(0) }
    var toast by remember { mutableStateOf<String?>(null) }
    var toastTick by remember { mutableIntStateOf(0) }

    fun showToast(text: String) {
        toast = text
        toastTick++
    }

    fun poke() {
        controlsVisible = true
        interactionTick++
    }

    // ---- Player listener + release ----
    DisposableEffect(exo) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                if (state == Player.STATE_READY && exo.duration > 0) durationMs = exo.duration
                if (state == Player.STATE_ENDED && exo.duration > 0) {
                    saveProgress(exo.duration, exo.duration)   // finished: leaves Continue Watching
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                audioOptions = buildAudioOptions(tracks)
            }

            override fun onPlayerError(error: PlaybackException) {
                Log.e("CineVersePlayer", "Playback error: ${error.errorCodeName}", error)
                errorMessage = when (error.errorCode) {
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                    PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                        "Can't reach the video server. Check your internet connection."
                    else -> "This video can't be played (${error.errorCodeName})."
                }
            }
        }
        exo.addListener(listener)
        onDispose {
            exo.removeListener(listener)
            val d = exo.duration
            if (d > 0) {
                val pos = if (exo.playbackState == Player.STATE_ENDED) d else exo.currentPosition
                saveProgress(pos, d)
            }
            exo.release()
        }
    }

    // ---- Fullscreen / immersive, keep the screen on ----
    DisposableEffect(Unit) {
        val window = (view.context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        view.keepScreenOn = true
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            view.keepScreenOn = false
        }
    }

    // Pause and save when the app goes to the background
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        exo.pause()
        val d = exo.duration
        if (d > 0) saveProgress(exo.currentPosition, d)
    }

    // ---- Position polling + periodic progress saving ----
    LaunchedEffect(exo) {
        var lastSave = 0L
        while (true) {
            positionMs = exo.currentPosition.coerceAtLeast(0L)
            val d = exo.duration
            if (d > 0) durationMs = d
            val now = SystemClock.elapsedRealtime()
            if (exo.isPlaying && d > 0 && now - lastSave >= SAVE_INTERVAL_MS) {
                lastSave = now
                saveProgress(positionMs, d)
            }
            delay(250)
        }
    }

    // ---- Controls visibility ----
    LaunchedEffect(isPlaying) { if (!isPlaying) controlsVisible = true }
    LaunchedEffect(controlsVisible, isPlaying, interactionTick, menuOpen) {
        if (controlsVisible && isPlaying && !menuOpen) {
            delay(HIDE_CONTROLS_AFTER_MS)
            controlsVisible = false
        }
    }
    LaunchedEffect(toastTick) {
        if (toast != null) {
            delay(2000)
            toast = null
        }
    }
    LaunchedEffect(Unit) {
        if (resumeMs > 3000) showToast("Resumed from ${formatTime(resumeMs)}")
    }

    // ---- Actions ----
    fun seekBy(delta: Long) {
        val max = if (exo.duration > 0) exo.duration else Long.MAX_VALUE
        exo.seekTo((exo.currentPosition + delta).coerceIn(0L, max))
        showToast(if (delta > 0) "+${delta / 1000}s" else "−${-delta / 1000}s")
    }

    fun togglePlay() {
        if (exo.playbackState == Player.STATE_ENDED) {
            exo.seekTo(0L)
            exo.play()
        } else if (exo.playWhenReady) {
            exo.pause()
        } else {
            exo.play()
        }
    }

    fun selectAudio(option: AudioOption) {
        exo.trackSelectionParameters = exo.trackSelectionParameters
            .buildUpon()
            .setOverrideForType(TrackSelectionOverride(option.group.mediaTrackGroup, option.index))
            .build()
        showToast("Audio: ${option.label}")
    }

    fun retry() {
        errorMessage = null
        exo.prepare()
        exo.play()
    }

    fun handleKey(e: KeyEvent): Boolean {
        if (e.type != KeyEventType.KeyDown) return false

        if (errorMessage != null) {
            return when (e.key) {
                Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> { retry(); true }
                else -> false
            }
        }

        if (menuOpen) {
            return when (e.key) {
                Key.DirectionUp -> { menuIndex = (menuIndex - 1).coerceAtLeast(0); true }
                Key.DirectionDown -> {
                    menuIndex = (menuIndex + 1).coerceAtMost((audioOptions.size - 1).coerceAtLeast(0))
                    true
                }
                Key.DirectionCenter, Key.Enter, Key.NumPadEnter -> {
                    audioOptions.getOrNull(menuIndex)?.let { selectAudio(it) }
                    menuOpen = false
                    true
                }
                Key.DirectionLeft, Key.DirectionRight -> true
                else -> false
            }
        }

        poke()
        return when (e.key) {
            Key.DirectionCenter, Key.Enter, Key.NumPadEnter, Key.Spacebar, Key.MediaPlayPause -> {
                togglePlay(); true
            }
            Key.MediaPlay -> { exo.play(); true }
            Key.MediaPause -> { exo.pause(); true }
            Key.DirectionLeft, Key.MediaRewind -> { seekBy(-SEEK_STEP_MS); true }
            Key.DirectionRight, Key.MediaFastForward -> { seekBy(SEEK_STEP_MS); true }
            Key.DirectionUp -> {
                if (audioOptions.isEmpty()) {
                    showToast("Audio track information isn't available yet")
                } else {
                    menuIndex = audioOptions.indexOfFirst { it.selected }.coerceAtLeast(0)
                    menuOpen = true
                }
                true
            }
            Key.DirectionDown -> {
                zoomToFill = !zoomToFill
                showToast(if (zoomToFill) "Screen: fill" else "Screen: fit")
                true
            }
            else -> false
        }
    }

    BackHandler {
        if (menuOpen) menuOpen = false else onBack()
    }

    val rootFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) {
        repeat(5) {
            delay(150)
            if (runCatching { rootFocus.requestFocus() }.isSuccess) return@LaunchedEffect
        }
    }

    // ---- UI ----
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocus)
            .focusable()
            .onKeyEvent { handleKey(it) }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    useController = false
                    player = exo
                    isFocusable = false
                    isFocusableInTouchMode = false
                    setShutterBackgroundColor(android.graphics.Color.BLACK)
                }
            },
            update = {
                it.resizeMode = if (zoomToFill) {
                    AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                } else {
                    AspectRatioFrameLayout.RESIZE_MODE_FIT
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Buffering: circular loader
        if (playbackState == Player.STATE_BUFFERING && errorMessage == null) {
            LoadingSpinner(modifier = Modifier.align(Alignment.Center), diameter = 56.dp)
        }

        // Paused / ended icon
        if (!isPlaying && playbackState != Player.STATE_BUFFERING && errorMessage == null) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000)),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.size(34.dp)) {
                    val w = size.width
                    val h = size.height
                    val tri = Path().apply {
                        moveTo(w * 0.2f, 0f)
                        lineTo(w, h / 2f)
                        lineTo(w * 0.2f, h)
                        close()
                    }
                    drawPath(tri, Color.White)
                }
            }
        }

        // Controls overlay
        AnimatedVisibility(
            visible = controlsVisible || menuOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color(0xCC000000), Color.Transparent)))
                        .padding(start = 32.dp, end = 32.dp, top = 20.dp, bottom = 30.dp)
                ) {
                    Text(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    if (subtitle.isNotBlank()) {
                        Text(subtitle, color = CineColors.Muted, fontSize = 14.sp)
                    }
                }

                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD000000))))
                        .padding(start = 32.dp, end = 32.dp, top = 40.dp, bottom = 18.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(formatTime(positionMs), color = Color.White, fontSize = 13.sp)
                        Spacer(Modifier.width(12.dp))
                        SeekBar(positionMs, durationMs, Modifier.weight(1f))
                        Spacer(Modifier.width(12.dp))
                        Text(formatTime(durationMs), color = Color.White, fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "◀ ▶  Seek 10s      OK  Play / Pause      ▲  Audio      ▼  Fit / Fill      Back  Exit",
                        color = CineColors.Muted,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Audio track menu
        if (menuOpen) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .width(380.dp)
                    .background(CineColors.Surface, RoundedCornerShape(14.dp))
                    .padding(20.dp)
            ) {
                Text("Audio", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                audioOptions.forEachIndexed { i, option ->
                    val highlighted = i == menuIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 3.dp)
                            .border(
                                width = if (highlighted) 2.dp else 0.dp,
                                color = if (highlighted) Color.White else Color.Transparent,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .background(
                                if (highlighted) CineColors.SurfaceVariant else Color.Transparent,
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.label,
                            color = Color.White,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        if (option.selected) {
                            Text("Selected", color = CineColors.Primary, fontSize = 13.sp)
                        }
                    }
                }
                if (audioOptions.size == 1) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Only one audio track is available in this video.",
                        color = CineColors.Muted,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("▲ ▼ choose    OK select    Back close", color = CineColors.Muted, fontSize = 12.sp)
            }
        }

        // Small message (seek, audio, screen mode, resume)
        toast?.let {
            Text(
                text = it,
                color = Color.White,
                fontSize = 16.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 70.dp)
                    .background(Color(0xAA000000), RoundedCornerShape(8.dp))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }

        // Playback error
        errorMessage?.let { message ->
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .background(CineColors.Surface, RoundedCornerShape(14.dp))
                    .padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Playback problem", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(message, color = CineColors.Muted, fontSize = 15.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Text("OK  Retry        Back  Exit", color = CineColors.Muted, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun SeekBar(position: Long, duration: Long, modifier: Modifier = Modifier) {
    val fraction = if (duration > 0) (position.toFloat() / duration).coerceIn(0f, 1f) else 0f
    Box(
        modifier = modifier
            .height(6.dp)
            .clip(RoundedCornerShape(3.dp))
            .background(Color(0x55FFFFFF))
    ) {
        Box(
            Modifier
                .fillMaxWidth(fraction)
                .fillMaxHeight()
                .background(CineColors.Primary)
        )
    }
}

private fun buildAudioOptions(tracks: Tracks): List<AudioOption> {
    val options = mutableListOf<AudioOption>()
    for (group in tracks.groups) {
        if (group.type != C.TRACK_TYPE_AUDIO) continue
        for (i in 0 until group.length) {
            if (!group.isTrackSupported(i)) continue
            val format = group.getTrackFormat(i)
            val language = format.language
                ?.takeIf { it != "und" }
                ?.let { Locale.forLanguageTag(it).getDisplayLanguage(Locale.ENGLISH) }
                ?.takeIf { it.isNotBlank() }
            val base = format.label ?: language ?: "Audio track ${options.size + 1}"
            val channels = when (format.channelCount) {
                1 -> "Mono"
                2 -> "Stereo"
                6 -> "5.1"
                else -> null
            }
            val label = if (channels != null) "$base ($channels)" else base
            options.add(AudioOption(group, i, label, group.isTrackSelected(i)))
        }
    }
    return options
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%d:%02d", minutes, seconds)
    }
}
