package com.chauduong.gommusic.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester.Companion.createRefs
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.navigation.NavHost
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.VerticalPager
import androidx.wear.compose.foundation.pager.rememberPagerState
import kotlinx.coroutines.launch

const val ROUTE_PLAYBACK_SCREEN = "ROUTE_PLAYBACK_SCREEN"
const val ROUTE_SETTING_SCREEN = "ROUTE_SETTING_SCREEN"
const val ROUTE_PLAYLIST_SCREEN = "ROUTE_PLAYLIST_SCREEN"
const val ROUTE_FAVORITE_SCREEN = "ROUTE_FAVORITE_SCREEN"


@Composable
fun MusicAppScreen() {
    val pagerState = rememberPagerState(initialPage = 0) {
        4
    }
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .background(Color(0xffEDF1F1))
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            HorizontalPager(
                pagerState, modifier = Modifier
                    .padding(bottom = 200.dp)
                    .fillMaxSize()
            ) {
                when (pagerState.currentPage) {
                    0 -> {
                        PlaybackScreen()
                    }

                    1 -> {

                    }

                    2 -> {

                    }

                    3 -> {

                    }
                }

            }
            if (pagerState.currentPage != 3) {
                PlayerControlView(
                    modifier = Modifier
                        .padding(bottom = 70.dp)
                        .height(130.dp)
                        .align(Alignment.BottomCenter)

                )
            }
            BottomMenu(
                modifier = Modifier
                    .background(Color.White)
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(70.dp), pagerState = pagerState
            )
        }


    }
}

@Composable
fun BottomMenu(modifier: Modifier = Modifier, pagerState: PagerState) {
    val listMenuItem = mutableListOf<MenuBottomItem>()
    val scope = rememberCoroutineScope()
    listMenuItem.add(MenuBottomItem(0, "Discover", Icons.Default.Home))
    listMenuItem.add(MenuBottomItem(1, "Favorite", Icons.Default.FavoriteBorder))
    listMenuItem.add(MenuBottomItem(2, "Playlist", Icons.Default.QueueMusic))
    listMenuItem.add(MenuBottomItem(3, "Setting", Icons.Default.Settings))
    Row(modifier = modifier, horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
        listMenuItem.forEach {
            ButtonMenuItem(
                isSelected = pagerState.currentPage == it.index,
                it.title,
                icon = it.icon
            ) {
                scope.launch {
                    pagerState.animateScrollToPage(it.index)
                }
            }
        }
    }
}

data class MenuBottomItem(val index: Int, val title: String, val icon: ImageVector)

@Composable
fun ButtonMenuItem(isSelected: Boolean, title: String, icon: ImageVector, onClick: () -> Unit) {
    Column(
        modifier =
            Modifier
                .width(80.dp)
                .height(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(
                    if (isSelected) Color(0xffEBF4F5) else Color.Transparent,
                    shape = RoundedCornerShape(8.dp)

                )
                .clickable() {
                    onClick.invoke()
                },
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp))
        Text(
            text = title,
            fontSize = 12.sp,
            color = if (isSelected) Color.Black else Color(0xff93989D)
        )
    }
}