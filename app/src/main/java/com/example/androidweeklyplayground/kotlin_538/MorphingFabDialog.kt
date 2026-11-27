package com.example.androidweeklyplayground.kotlin_538

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.androidweeklyplayground.ui.theme.AndroidWeeklyPlaygroundTheme
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph

@Destination<RootGraph>
@Composable
fun MorphingFabDialog() {
    val sharedElementKey = "morph_fab"
    var isShowingDialog by remember { mutableStateOf(false) }
    Scaffold { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .background(Color.Blue)
        ) {
            SharedTransitionLayout {
                AnimatedContent(
                    targetState = isShowingDialog,
                    transitionSpec = {
                        fadeIn(tween(7000)) togetherWith
                                fadeOut(tween(durationMillis = 7000))
                    },
                    modifier = Modifier.fillMaxSize(),
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (it) {
                            false -> {
                                FloatingActionButton(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(16.dp)
                                        .imePadding()
                                        .sharedBounds(
                                            sharedContentState = rememberSharedContentState(
                                                sharedElementKey
                                            ),
                                            boundsTransform = BoundsTransform { _, _ ->
                                                tween(
                                                    durationMillis = 7000
                                                )
                                            },
                                            enter = fadeIn(animationSpec = tween(durationMillis = 7000)),
                                            exit = fadeOut(animationSpec = tween(durationMillis = 7000)),
                                            animatedVisibilityScope = this@AnimatedContent,
                                        ),
                                    onClick = { isShowingDialog = true },
                                    shape = CircleShape
                                ) {
                                    Image(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = null
                                    )
                                }
                            }

                            true -> {
                                // Modal scrim
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black.copy(alpha = 0.75f))
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = {
                                                isShowingDialog = false
                                            } // Clicking outside dismisses
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Dialog Surface morphs directly from the FAB
                                    Surface(
                                        modifier = Modifier
                                            .padding(24.dp)
                                            .wrapContentWidth()
                                            .wrapContentHeight()
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = {} // Prevents click on dialog card from dismissing
                                            )
                                            .sharedBounds(
                                                sharedContentState = rememberSharedContentState(
                                                    sharedElementKey
                                                ),
                                                animatedVisibilityScope = this@AnimatedContent,
                                                boundsTransform = BoundsTransform { _, _ ->
                                                    tween(
                                                        durationMillis = 7000
                                                    )
                                                },
                                                enter = fadeIn(animationSpec = tween(durationMillis = 7000)),
                                                exit = fadeOut(animationSpec = tween(durationMillis = 7000)),
                                            ),
                                        shape = MaterialTheme.shapes.large,
                                        tonalElevation = AlertDialogDefaults.TonalElevation,
                                    ) {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Text(
                                                text = "This area typically contains the supportive text " +
                                                        "which presents the details regarding the Dialog's purpose."
                                            )
                                            Spacer(modifier = Modifier.height(24.dp))
                                            TextButton(
                                                onClick = { isShowingDialog = false },
                                                modifier = Modifier.align(Alignment.End),
                                            ) {
                                                Text("Confirm")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MorphingFabDialogPreview() {
    AndroidWeeklyPlaygroundTheme {
        MorphingFabDialog()
    }
}