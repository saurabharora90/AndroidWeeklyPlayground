package com.example.androidweeklyplayground.jetc_287

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.androidweeklyplayground.ui.theme.AndroidWeeklyPlaygroundTheme
import com.ramcosta.composedestinations.annotation.Destination
import com.ramcosta.composedestinations.annotation.RootGraph

@OptIn(ExperimentalMaterial3Api::class)
@Destination<RootGraph>
@Composable
fun ChatDrawScopeOverlay(
    modifier: Modifier = Modifier,
    messages: List<Message> = listOf(
        Message(content = "Hey! How are you?", isFromCurrentUser = false),
        Message(content = "I am doing great! Thanks", isFromCurrentUser = true),
        Message(content = "Want to grab lunch later", isFromCurrentUser = false, hasEmoji = true),
        Message(content = "Sure! What time?", isFromCurrentUser = true),
        Message(content = "I am free after 1pm", isFromCurrentUser = true, hasEmoji = true),
        Message(content = "Lets do 1:30?", isFromCurrentUser = false),
        Message(content = "Perfect. See you then!", isFromCurrentUser = true),
    )
) {
    val emojis = remember { listOf("❤️", "👍", "😂", "😮", "😢") }
    var showReactionOverlayForIndex by remember { mutableIntStateOf(-1) }
    var selectedMessageBounds by remember { mutableStateOf<Rect?>(null) }
    val messageScale by animateFloatAsState(
        targetValue = if (showReactionOverlayForIndex != -1) 1.05f else 1f,
        animationSpec = spring()
    )
    val emojiScale by animateFloatAsState(
        targetValue = if (showReactionOverlayForIndex != -1) 1f else 0f,
        animationSpec = spring()
    )

    Box(modifier) {

        Scaffold(
            modifier = modifier,
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = "John Doe")
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                )
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .padding(paddingValues)
                    .consumeWindowInsets(paddingValues),
                contentPadding = PaddingValues(vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(messages) { index, message ->
                    MessageBubble(
                        message = message,
                        isSelected = showReactionOverlayForIndex == index,
                        onLongPress = {
                            showReactionOverlayForIndex = index
                            selectedMessageBounds = it
                        },
                    )
                }
            }
        }

        selectedMessageBounds?.let { bounds ->
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures {
                            showReactionOverlayForIndex = -1
                            selectedMessageBounds = null
                        }
                    })
            {
                scale(messageScale, pivot = bounds.center) {

                    drawPath(
                        path = Path().apply {
                            fillType = PathFillType.EvenOdd

                            addRect(
                                Rect(
                                    left = 0f,
                                    top = 0f,
                                    right = size.width,
                                    bottom = size.height
                                )
                            )

                            addRoundRect(
                                RoundRect(rect = bounds, cornerRadius = CornerRadius(16.dp.toPx()))
                            )
                        },
                        color = Color.Black.copy(alpha = 0.6f)
                    )
                }
            }
            with(LocalDensity.current) {
                val scaledBottom = bounds.center.y + (bounds.height / 2f * messageScale)
                EmojiSelector(
                    emojis = emojis,
                    modifier = Modifier
                        .offset(
                            x = bounds.left.toDp(),
                            y = scaledBottom.toDp()
                        )
                        .graphicsLayer {
                            scaleX = emojiScale
                            scaleY = emojiScale
                            alpha = emojiScale
                        }
                        .padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun MessageBubble(
    message: Message,
    isSelected: Boolean,
    onLongPress: (Rect) -> Unit,
    modifier: Modifier = Modifier
) {
    var messageBounds by remember { mutableStateOf<Rect?>(null) }
    val scale = remember { Animatable(1f) }
    LaunchedEffect(isSelected) {
        if (isSelected)
            scale.animateTo(1.05f, spring())
        else
            scale.animateTo(1f, spring())
    }
    Box(
        modifier = modifier
            .padding(horizontal = 8.dp)
            .fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .align(if (message.isFromCurrentUser) Alignment.CenterEnd else Alignment.CenterStart)
                .onGloballyPositioned {
                    messageBounds = it.boundsInRoot()
                }
                .combinedClickable(
                    interactionSource = null,
                    indication = null,
                    onLongClick = { onLongPress(messageBounds!!) },
                    onClick = {}
                )
        ) {
            Text(
                text = message.content,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                    }
                    .background(
                        color = if (message.isFromCurrentUser)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.secondary,
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            )
        }
    }
}

@Composable
private fun EmojiSelector(emojis: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .background(
                color = MaterialTheme.colorScheme.secondary,
                shape = CircleShape
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        emojis.forEach {
            Text(text = it, fontSize = 20.sp)
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun ChatDrawScopeOverlayPreview() {
    AndroidWeeklyPlaygroundTheme {
        ChatDrawScopeOverlay()
    }
}

data class Message(
    val content: String,
    val isFromCurrentUser: Boolean,
    val hasEmoji: Boolean = false
)