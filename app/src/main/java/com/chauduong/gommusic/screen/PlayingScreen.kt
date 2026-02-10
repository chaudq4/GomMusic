@file:Suppress("COMPOSE_APPLIER_CALL_MISMATCH")

package com.chauduong.gommusic.screen

import android.util.Log
import android.widget.ImageView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.sharp.ListAlt
import androidx.compose.material.icons.sharp.PlayArrow
import androidx.compose.material.icons.sharp.PlayCircleFilled
import androidx.compose.material.icons.sharp.Repeat
import androidx.compose.material.icons.sharp.SkipNext
import androidx.compose.material.icons.sharp.SkipPrevious
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.rememberSliderState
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
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material3.IconButtonShapes
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.chauduong.gommusic.MainActivity.Companion.LocalColorThemeConfig
import com.chauduong.gommusic.MainActivity.Companion.LocalDataConfig
import com.chauduong.gommusic.R
import com.chauduong.gommusic.model.PlayState
import com.chauduong.gommusic.viewmodel.PlaybackViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayingScreen(onBack: () -> Unit = {}) {
    val playbackViewModel = hiltViewModel<PlaybackViewModel>()
    var playState by remember {
        mutableStateOf(PlayState())
    }
    var isUserSeeking by remember { mutableStateOf(false) }
    var position by remember {
        mutableFloatStateOf(0.3f)
    }
    var sliderSeek by remember { mutableStateOf(0f) }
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
    BackHandler() {
        onBack()
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Text(
            text = "Listening to",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(
                Alignment.TopCenter
            )
        )

        Box(
            Modifier
                .align(Alignment.TopCenter)
                .padding(top = 100.dp)
                .width((rememberWindowWidth() - 200).dp)
                .height((rememberWindowWidth() - 200).dp)
                .clip(RoundedCornerShape((rememberWindowWidth() - 100).dp))
                .rotate(if (playState.isPlaying) rotation else oldRotation)

        ) {
            if (playState.image == null) {
                Image(
                    painter = painterResource(R.drawable.default_icon),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            playState.image?.let {
                Image(
                    bitmap = playState.image!!.asImageBitmap(),
                    contentDescription = null,
                    modifier = Modifier
                        .fillMaxSize(), contentScale = ContentScale.Crop
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(
                    bottom = LocalDataConfig.current.heightWavePlaying - LocalDataConfig.current.largeUnit * 2,
                    start =
                        LocalDataConfig.current.smallUnit,
                    end = LocalDataConfig.current.smallUnit
                )
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            AnimatedVisibility(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 160.dp)
                    .fillMaxWidth(),
                visible = !isUserSeeking,
                enter = slideInVertically() + fadeIn(),
                exit = slideOutVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = playState.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = playState.artist,
                        style = MaterialTheme.typography.titleMedium,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Normal,
                        color = Color.Gray,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }



            CustomSeekbar(
                value = position, onValueChange = {
                    isUserSeeking = true
                    position = it
                    sliderSeek = it
                }, onValueChangeFinished = {
                    isUserSeeking = false
                    val position = sliderSeek * playState.duration
                    playbackViewModel.seekPosition(position.toLong())
                }, modifier = Modifier
                    .padding(bottom = 110.dp)
                    .align(Alignment.BottomCenter)
                    .height(LocalDataConfig.current.heightSeekBarPlaying)
                    .fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .padding(bottom = 90.dp)
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
            ) {
                Text(
                    text = playState.position.toInt().toTime(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(
                        Alignment.CenterStart
                    )
                )
                Text(
                    text = playState.duration.toInt().toTime(),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(
                        Alignment.CenterEnd
                    )
                )
            }
            AnimatedVisibility(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .height(90.dp),
                visible = !isUserSeeking,
                enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight }) + fadeOut()
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(90.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BaseButton(Icons.Sharp.Repeat, onClick = {

                    }, size = 30.dp)
                    BaseButton(Icons.Sharp.SkipPrevious, onClick = {
                        playbackViewModel.previous()
                    })
                    BaseButton(
                        if (playState.isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                        onClick = {
                            playbackViewModel.resume()
                        },
                        size = 90.dp
                    )
                    BaseButton(Icons.Default.SkipNext, onClick = {
                        playbackViewModel.next()
                    })
                    BaseButton(Icons.Default.VolumeUp, onClick = {

                    }, size = 30.dp)
                }
            }

        }
        AndroidView(
            { content ->
                LottieAnimationView(content).apply {
                    setAnimation(R.raw.wave_lottie)
                    repeatCount = 100000
                    repeatMode = LottieDrawable.RESTART
                    playAnimation()
                    scaleType = ImageView.ScaleType.FIT_XY
                }
            }, update = {
                if (!playState.isPlaying && it.isAnimating) {
                    it.pauseAnimation()
                }
                if (playState.isPlaying && !it.isAnimating) {
                    it.resumeAnimation()
                }

            }, modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(LocalDataConfig.current.heightWavePlaying)
        )
    }
}

@Composable
fun rememberWindowWidth(): Int {
    return LocalConfiguration.current.screenWidthDp
}

@Composable
fun BaseButton(icon: ImageVector, onClick: () -> Unit = {}, size: Dp = 40.dp) {
    Box(
        Modifier
            .size(size)
            .clickable(onClick = {
                onClick()
            })
    ) {
        Image(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            colorFilter = ColorFilter.tint(color = LocalColorThemeConfig.current.contentColor)
        )
    }
}

@Preview(showSystemUi = false, showBackground = true)
@Composable
fun PlayingScreenPreview() {
    PlayingScreen()
}