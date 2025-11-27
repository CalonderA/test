package com.project.my_way_pro_kotlin.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.IntOffset
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun SwipeableScreen(
    currentTab: NavTab,
    onSwipeLeft: () -> Unit,  // Свайп влево -> следующий экран
    onSwipeRight: () -> Unit, // Свайп вправо -> предыдущий экран
    content: @Composable () -> Unit
) {
    var offsetX by remember { mutableFloatStateOf(0f) }
    var shouldNavigate by remember { mutableStateOf<Pair<Boolean, Boolean>?>(null) } // (left, right)
    val swipeThreshold = 80f
    val maxSwipeDistance = 200f
    
    val tabs = NavTab.entries
    val currentIndex = currentTab.ordinal
    val canSwipeLeft = currentIndex < tabs.size - 1
    val canSwipeRight = currentIndex > 0
    
    // Плавная анимация offset с spring эффектом
    val animatedOffset by animateFloatAsState(
        targetValue = offsetX.coerceIn(-maxSwipeDistance, maxSwipeDistance),
        label = "swipeOffset",
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = 400f
        )
    )
    
    // Обработка навигации
    LaunchedEffect(shouldNavigate) {
        shouldNavigate?.let { (swipeLeft, swipeRight) ->
            if (swipeLeft && canSwipeLeft) {
                onSwipeLeft()
            } else if (swipeRight && canSwipeRight) {
                onSwipeRight()
            }
            shouldNavigate = null
            offsetX = 0f
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A)) // Фон чтобы не было черного
    ) {
        // Текущий экран с offset
        Box(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .pointerInput(currentTab) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(offsetX) > swipeThreshold) {
                                shouldNavigate = Pair(offsetX < 0, offsetX > 0)
                            } else {
                                offsetX = 0f
                            }
                        },
                        onDragCancel = {
                            offsetX = 0f
                        },
                        onHorizontalDrag = { _, dragAmount ->
                            val newOffset = offsetX + dragAmount
                            offsetX = when {
                                newOffset < 0 && canSwipeLeft -> {
                                    newOffset.coerceAtLeast(-maxSwipeDistance)
                                }
                                newOffset > 0 && canSwipeRight -> {
                                    newOffset.coerceAtMost(maxSwipeDistance)
                                }
                                else -> 0f
                            }
                        }
                    )
                }
        ) {
            content()
        }
        
        // Визуальная подсказка - градиентный overlay сбоку при свайпе
        if (abs(animatedOffset) > 10f) {
            val progress = (abs(animatedOffset) / maxSwipeDistance).coerceIn(0f, 1f)
            val alpha = progress * 0.4f
            
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset {
                        IntOffset(
                            if (animatedOffset < 0) {
                                // Свайп влево - показываем справа
                                (animatedOffset + maxSwipeDistance).roundToInt()
                            } else {
                                // Свайп вправо - показываем слева
                                (animatedOffset - maxSwipeDistance).roundToInt()
                            },
                            0
                        )
                    }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF1E293B).copy(alpha = alpha),
                                Color(0xFF0F172A).copy(alpha = alpha * 0.5f)
                            ),
                            startX = if (animatedOffset < 0) 0f else Float.POSITIVE_INFINITY,
                            endX = if (animatedOffset < 0) Float.POSITIVE_INFINITY else 0f
                        )
                    )
            )
        }
    }
}
