package com.example.androidweeklyplayground.weekly_560

import android.R.attr.contentDescription
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.androidweeklyplayground.R
import com.example.androidweeklyplayground.helpers.ReusableVerticalLazyList
import com.example.androidweeklyplayground.ui.theme.AndroidWeeklyPlaygroundTheme
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph

@Destination<RootGraph>
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollapsingToolBarLargeTopAppBar(modifier: Modifier = Modifier) {
    val topBarScrollBehaviour = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val collapsedFraction = topBarScrollBehaviour.state.collapsedFraction
    val statusBarHeight = WindowInsets.statusBars.getTop(LocalDensity.current)/2
    Scaffold(
        modifier = modifier,
        topBar = {
            Box {
                val titleBarColor = remember(collapsedFraction) {
                    derivedStateOf {
                        if (collapsedFraction > 0.5f)
                            Color.White
                        else
                            Color.Cyan
                    }
                }
                Image(
                    painter = painterResource(id = R.drawable.scenery),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((TopAppBarDefaults.LargeAppBarExpandedHeight + statusBarHeight.dp) * (1 - collapsedFraction)),
                    contentDescription = "image"
                )
                LargeTopAppBar(
                    title = {
                        Text(text = "Collapsing Toolbar")
                    },
                    navigationIcon = {
                        IconButton(onClick = { /*TODO*/ }) {
                            Icon(imageVector = Icons.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { /*TODO*/ }) {
                            Icon(imageVector = Icons.Filled.Call, contentDescription = "Call")
                        }
                        IconButton(onClick = { /*TODO*/ }) {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Location"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = Color.Black,
                        navigationIconContentColor = titleBarColor.value,
                        titleContentColor = titleBarColor.value,
                        actionIconContentColor = titleBarColor.value
                    ),
                    scrollBehavior = topBarScrollBehaviour
                )
            }
        }) {
        ReusableVerticalLazyList(
            modifier = Modifier
                .padding(it)
                .consumeWindowInsets(it)
                .padding(horizontal = 16.dp)
                .nestedScroll(topBarScrollBehaviour.nestedScrollConnection)
        )
    }
}

@Preview(showSystemUi = true)
@Composable
fun CollapsingToolbarPreview() {
    AndroidWeeklyPlaygroundTheme {
        CollapsingToolBarLargeTopAppBar()
    }
}