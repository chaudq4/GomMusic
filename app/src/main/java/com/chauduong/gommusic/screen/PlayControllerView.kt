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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.chauduong.gommusic.MainActivity.Companion.LocalColorThemeConfig
import com.chauduong.gommusic.MainActivity.Companion.LocalDataConfig
import com.chauduong.gommusic.R
import com.chauduong.gommusic.model.PlayState
import com.chauduong.gommusic.viewmodel.PlaybackViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun PlayerControlView(
    modifier: Modifier = Modifier,
    onSkipPrevious: () -> Unit = {}, onPause: () -> Unit = {}, onSkipNext: () -> Unit = {},
    onClickShowPlaying: () -> Unit = {},
    playState: PlayState = PlayState()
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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                LocalColorThemeConfig.current.backgroundMenuBottom, RoundedCornerShape(
                    topStart = LocalDataConfig.current.radiusControlView,
                    topEnd = LocalDataConfig.current.radiusControlView
                )
            )
            .clickable() {
                onClickShowPlaying()
            }
            .padding(
                vertical = LocalDataConfig.current.smallUnit,
                horizontal = LocalDataConfig.current.smallUnit
            )
    ) {

        Box(
            Modifier
                .align(Alignment.CenterStart)
                .size(LocalDataConfig.current.sizeThumbSmall)
                .background(
                    Color.Transparent,
                    RoundedCornerShape(LocalDataConfig.current.sizeThumbSmall / 2)
                )
                .clip(RoundedCornerShape(LocalDataConfig.current.sizeThumbSmall / 2))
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
                .padding(
                    start = LocalDataConfig.current.sizeThumbSmall + LocalDataConfig.current.smallUnit,
                    end = LocalDataConfig.current.paddingEndContentController,
                    bottom = LocalDataConfig.current.heightSeekBar + LocalDataConfig.current.smallUnit
                )
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                modifier = Modifier.basicMarquee(),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                text = playState.title,
                fontSize = 15.sp,
                style = MaterialTheme.typography.titleMedium
            )
            Text(text = playState.artist, fontSize = 12.sp, maxLines = 1)
        }
        Row(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(bottom = LocalDataConfig.current.heightSeekBar + LocalDataConfig.current.smallUnit)
        ) {
            Box(
                Modifier
                    .padding(0.dp)
                    .padding(LocalDataConfig.current.smallUnit / 3)
                    .clickable() {
                        onSkipPrevious()
                    }) {
                Image(
                    modifier = Modifier.size(LocalDataConfig.current.sizeButtonController),
                    imageVector = Icons.Default.SkipPrevious,
                    contentDescription = null
                )
            }
            Box(
                Modifier
                    .padding(0.dp)
                    .padding(LocalDataConfig.current.smallUnit / 3)
                    .clickable() {
                        playbackViewModel.resume()
                    }) {
                Image(
                    modifier = Modifier.size(LocalDataConfig.current.sizeButtonController),
                    imageVector = if (playState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null
                )
            }
            Box(
                Modifier
                    .padding(0.dp)
                    .padding(LocalDataConfig.current.smallUnit / 3)
                    .clickable() {
                        onSkipNext()
                    }) {
                Image(
                    modifier = Modifier.size(LocalDataConfig.current.sizeButtonController),
                    imageVector = Icons.Default.SkipNext,
                    contentDescription = null
                )
            }
        }

        Text(
            text = "-${(playState.duration - playState.position).toInt().toTime()}",
            modifier = Modifier
                .align(
                    Alignment.BottomEnd
                )
                .padding(bottom = LocalDataConfig.current.heightSeekBar),
            color = LocalColorThemeConfig.current.secondText,
            fontSize = 12.sp
        )
        CustomSeekbar(
            value = position, onValueChange = {
                isUserSeeking = true
                sliderSeek = it
                position = it
            }, onValueChangeFinished = {
                isUserSeeking = false
                val position = sliderSeek * playState.duration
                playbackViewModel.seekPosition(position.toLong())
            },
            colorTrack = LocalColorThemeConfig.current.primaryColor,
            colorBackground = LocalColorThemeConfig.current.colorBackground,
            colorThumb = LocalColorThemeConfig.current.primaryColor,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = LocalDataConfig.current.sizeThumbSmall + LocalDataConfig.current.smallUnit)
                .fillMaxWidth()
                .height(LocalDataConfig.current.heightSeekBar)
        )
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