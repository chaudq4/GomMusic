package com.chauduong.gommusic.screen

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.chauduong.gommusic.R
import com.chauduong.gommusic.model.PlayState
import com.chauduong.gommusic.viewmodel.PlaybackViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlayerControlView(
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {}, onPause: () -> Unit = {}, onSkipNext: () -> Unit = {}
) {
    val playbackViewModel = hiltViewModel<PlaybackViewModel>()
    var playState by remember {
        mutableStateOf(PlayState())
    }
    var position by remember {
        mutableStateOf(0f)
    }
    var isUserSeeking by remember { mutableStateOf(false) }
    var sliderSeek by remember { mutableStateOf(0f) }

    LaunchedEffect(Unit) {
        playbackViewModel.playbackDispatcher.stateFlow.collectLatest {
            it?.let {
                playState = it
            }
        }
    }
    LaunchedEffect(playState.position) {
        if (!isUserSeeking)
            position =
                if (playState.duration != 0L) playState.position.toFloat() / playState.duration else 0f
    }
    val infiniteTransition = rememberInfiniteTransition(label = "rotate")

    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 8000,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )
    var oldRotation by remember {
        mutableFloatStateOf(0f)
    }
    LaunchedEffect(rotation) {
        if (playState.isPlaying)
            oldRotation = rotation
    }
    LaunchedEffect(Unit) { }
    Box(modifier = modifier.background(Color.White)) {
        Box(
            Modifier
                .padding(vertical = 8.dp, horizontal = 20.dp)
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(12.dp))
                .border(1.dp, color = Color(0xffCCD9E5), RoundedCornerShape(12.dp))
                .clip(RoundedCornerShape(12.dp))


        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                ) {
                    Box(
                        Modifier
                            .align(Alignment.CenterStart)
                            .size(60.dp)
                            .background(Color.Transparent, RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .rotate(if (playState.isPlaying) rotation else oldRotation)

                    ) {
                        if (playState.image == null) {
                            Image(
                                painter = painterResource(R.drawable.default_icon),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }
                        playState.image?.let {
                            Image(
                                bitmap = playState.image!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                            )
                        }
                    }
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 70.dp, end = 150.dp)
                    ) {
                        Text(
                            modifier = Modifier.basicMarquee(),
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            text = playState.title,
                            fontSize = 14.sp,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(text = playState.artist, fontSize = 12.sp, maxLines = 1)


                    }
                    Row(modifier = Modifier.align(Alignment.CenterEnd)) {
                        Box(
                            Modifier
                                .padding(0.dp)
                                .padding(5.dp)
                                .clickable() {
                                    onSkipPrevious()
                                }) {
                            Image(
                                modifier = Modifier.size(35.dp),
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = null
                            )
                        }
                        Box(
                            Modifier
                                .padding(0.dp)
                                .padding(5.dp)
                                .clickable() {
                                    playbackViewModel.resume()
                                }) {
                            Image(
                                modifier = Modifier.size(35.dp),
                                imageVector = if (playState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null
                            )
                        }
                        Box(
                            Modifier
                                .padding(0.dp)
                                .padding(5.dp)
                                .clickable() {
                                    onSkipNext()
                                }) {
                            Image(
                                modifier = Modifier.size(35.dp),
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = null
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                ) {
//                    AndroidView(
//                        factory = { context ->
//                            com.masoudss.lib.WaveformSeekBar(context = context).apply {
//
//                            }
//                        },
//                        update = {
//                            it.
//                        },
//                        modifier = Modifier
//                            .padding(start = 10.dp, end = 50.dp)
//                            .fillMaxWidth()
//                            .align(Alignment.TopCenter)
//                    )

//                    WavySlider( // OR WavySlider2. See the imports above that use "as ..."
//                        value = position,
//                        onValueChange = { position = it },
//                        waveLength = 16.dp,     // Setting this to 0.dp results in a Slider
//                        waveHeight = 16.dp,     // Setting this to 0.dp results in a Slider
//                        waveVelocity = 15.dp to WaveDirection.HEAD, // Speed per second and its direction
//                        waveThickness = 4.dp,   // Defaults to 4.dp irregardless of variant
//                        trackThickness = 4.dp,  // Defaults to a thickness based on variant
//                        incremental = false,    // Whether to gradually increase waveHeight
//                        // animationSpecs = ... // Customize various animations of the wave
//                        // Other options that are available in standard Material 2/3 Slider
//                    )

                    Slider(
                        value = position,
                        onValueChange = {
                            isUserSeeking = true
                            sliderSeek = it
                            position = it

                        },
                        onValueChangeFinished = {
                            isUserSeeking = false
                            val position = sliderSeek * playState.duration
                            playbackViewModel.seekPosition(position.toLong())
                        }, modifier =
                            Modifier
                                .padding(start = 10.dp, end = 50.dp)
                                .align(Alignment.CenterStart)
                                .fillMaxWidth()
                    )
                    Text(
                        modifier = Modifier.align(Alignment.CenterEnd),
                        text = "-${(playState.duration - playState.position).toInt().toTime()}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

fun Int.toTime(): String {
    val totalSeconds = this / 1000
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

@Preview
@Composable
fun PlayerControlViewPreview() {
//    PlayerControlView(PlayState(), {
//
//    })
}