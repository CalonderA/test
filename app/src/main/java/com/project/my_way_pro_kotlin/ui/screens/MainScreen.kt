package com.project.my_way_pro_kotlin.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FormatQuote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.project.my_way_pro_kotlin.data.api.models.Story
import com.project.my_way_pro_kotlin.ui.components.GlassBottomNavBar
import com.project.my_way_pro_kotlin.ui.components.HighlightPosition
import com.project.my_way_pro_kotlin.ui.components.NavTab
import com.project.my_way_pro_kotlin.ui.components.OnboardingOverlay
import com.project.my_way_pro_kotlin.ui.components.OnboardingStep
import com.project.my_way_pro_kotlin.ui.components.SwipeableScreen
import com.project.my_way_pro_kotlin.ui.viewmodel.OnboardingViewModel
import com.project.my_way_pro_kotlin.ui.viewmodel.StoriesViewModel

@Composable
fun MainScreen(
    onNavigateToAuth: () -> Unit,
    onNavigateToHabits: () -> Unit = {},
    onNavigateToProfessions: () -> Unit = {},
    onNavigateToEvents: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToDiary: () -> Unit = {},
    onboardingViewModel: OnboardingViewModel = hiltViewModel(),
    storiesViewModel: StoriesViewModel = hiltViewModel()
) {
    val showOnboarding by onboardingViewModel.showOnboarding.collectAsState()
    
    val onboardingSteps = listOf(
        OnboardingStep(
            title = "Добро пожаловать! 👋",
            description = "Это твой личный помощник для развития. Здесь ты можешь выполнять задания, отслеживать привычки и многое другое.",
            icon = {
                Text(
                    text = "🎯",
                    style = MaterialTheme.typography.displayLarge
                )
            },
            highlightPosition = HighlightPosition.Center
        ),
        OnboardingStep(
            title = "Навигация свайпом 👆",
            description = "Свайпни влево или вправо, чтобы быстро переключаться между разделами приложения.",
            icon = {
                Icon(
                    Icons.Rounded.TouchApp,
                    contentDescription = null,
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.size(64.dp)
                )
            },
            highlightPosition = HighlightPosition.SwipeHint
        ),
        OnboardingStep(
            title = "Нижнее меню 📱",
            description = "Используй нижнее меню для быстрого доступа ко всем разделам: Задания, Привычки, События и Дневник.",
            icon = {
                Icon(
                    Icons.Rounded.Menu,
                    contentDescription = null,
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.size(64.dp)
                )
            },
            highlightPosition = HighlightPosition.BottomNav
        ),
        OnboardingStep(
            title = "Профиль 👤",
            description = "Нажми на иконку профиля в правом верхнем углу, чтобы посмотреть свой прогресс, уровень и баллы.",
            icon = {
                Icon(
                    Icons.Rounded.Person,
                    contentDescription = null,
                    tint = Color(0xFF6366F1),
                    modifier = Modifier.size(64.dp)
                )
            },
            highlightPosition = HighlightPosition.TopRight
        )
    )
    val storiesUiState by storiesViewModel.uiState.collectAsState()
    var currentStoryIndex by remember { mutableStateOf<Int?>(null) }
    var viewedStoryIds by remember { mutableStateOf<Set<String>>(emptySet()) }

    LaunchedEffect(Unit) {
        storiesViewModel.loadStories()
    }

    val canSwipeBetweenTabs = currentStoryIndex == null

    SwipeableScreen(
        currentTab = NavTab.Home,
        // Когда открыт fullscreen-режим сторис, свайпы между экранами блокируем,
        // чтобы свайп работал только внутри сторис
        onSwipeLeft = {
            if (canSwipeBetweenTabs) {
                onNavigateToEvents()
            }
        },
        onSwipeRight = {
            if (canSwipeBetweenTabs) {
                onNavigateToHabits()
            }
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E293B)
                        )
                    )
                )
        ) {
            // Контент главной страницы
            val mainScrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 110.dp)
                    .verticalScroll(mainScrollState),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Заголовок
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Мой Про Путь",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Добро пожаловать!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                    
                    Surface(
                        onClick = onNavigateToProfile,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.1f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                Icons.Default.Person,
                                contentDescription = "Профиль",
                                tint = Color.White
                            )
                        }
                    }
                }
                
                StoriesRow(
                    stories = storiesUiState.stories,
                    errorMessage = storiesUiState.errorMessage,
                    viewedStoryIds = viewedStoryIds,
                    onStoryClick = { index ->
                        currentStoryIndex = index
                        storiesUiState.stories.getOrNull(index)?.id?.let { id ->
                            viewedStoryIds = viewedStoryIds + id
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                QuoteOfDayCard()
                
                Spacer(modifier = Modifier.height(12.dp))
                
                JourneyHighlights()
            }
            
            // Bottom Navigation
            GlassBottomNavBar(
                selectedTab = NavTab.Home,
                onNavigateToTasks = onNavigateToProfessions,
                onNavigateToHabits = onNavigateToHabits,
                onNavigateToHome = { /* Уже на главной */ },
                onNavigateToEvents = onNavigateToEvents,
                onNavigateToDiary = onNavigateToDiary,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
            
            // Story full-screen viewer
            val stories = storiesUiState.stories
            val storyIndex = currentStoryIndex
            if (stories.isNotEmpty() && storyIndex != null && storyIndex in stories.indices) {
                StoryFullScreenViewer(
                    stories = stories,
                    startIndex = storyIndex,
                    onClose = { currentStoryIndex = null }
                )
            }

            // Onboarding Overlay
            if (showOnboarding) {
                OnboardingOverlay(
                    steps = onboardingSteps,
                    onComplete = { onboardingViewModel.completeOnboarding() }
                )
            }
        }
    }
}

@Composable
private fun StoriesRow(
    stories: List<Story>,
    errorMessage: String?,
    viewedStoryIds: Set<String>,
    onStoryClick: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, top = 8.dp, bottom = 4.dp)
    ) {
        Text(
            text = "Истории пути",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(4.dp))

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = "Ошибка загрузки сторис: $errorMessage",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFF97373),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp)
            )
        } else if (stories.isEmpty()) {
            Text(
                text = "Сторисы скоро появятся 👀",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                stories.forEachIndexed { index, story ->
                    val isViewed = story.id != null && viewedStoryIds.contains(story.id)
                    StoryBubble(
                        story = story,
                        isViewed = isViewed,
                        onClick = { onStoryClick(index) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StoryBubble(
    story: Story,
    isViewed: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(72.dp)
            .clickable { onClick() }
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(64.dp)
                .background(
                    brush = if (isViewed) {
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF6B7280),   // серый
                                Color(0xFF374151)
                            )
                        )
                    } else {
                        Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF38BDF8),
                                Color(0xFF6366F1)
                            )
                        )
                    },
                    shape = CircleShape
                )
                .padding(3.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(Color(0xFF020617))
            ) {
                AsyncImage(
                    model = story.thumbnailUrl ?: story.imageUrl,
                    contentDescription = story.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = story.title ?: "",
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.9f),
            maxLines = 2,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StoryFullScreenViewer(
    stories: List<Story>,
    startIndex: Int,
    onClose: () -> Unit
) {
    val safeStart = startIndex.coerceIn(0, stories.lastIndex)
    var currentIndex by remember(stories, safeStart) { mutableStateOf(safeStart) }
    val story = stories[currentIndex]

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
    ) {
        // Фон-изображение
        AsyncImage(
            model = story.imageUrl ?: story.thumbnailUrl,
            contentDescription = story.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Верхняя панель: прогресс-бар сторис + кнопка закрытия
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, start = 12.dp, end = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Прогресс-бар по количеству сторис
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { index, _ ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    if (index <= currentIndex) {
                                        Color.White
                                    } else {
                                        Color.White.copy(alpha = 0.3f)
                                    }
                                )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Заголовок сториса (слева)
                    Text(
                        text = story.title ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White,
                        maxLines = 1
                    )

                    // Кнопка закрытия (справа)
                    Surface(
                        onClick = onClose,
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.4f)
                    ) {
                        Box(
                            modifier = Modifier.padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Закрыть сторис",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.Start
            ) {
                if (!story.title.isNullOrBlank()) {
                    Text(
                        text = story.title ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!story.text.isNullOrBlank()) {
                    Text(
                        text = story.text ?: "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.95f)
                    )
                }

                Text(
                    text = "Нажми, чтобы закрыть",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }
        }

        // Свайпы для перехода между сторисами (влево/вправо), как в популярных приложениях
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(stories, startIndex) {
                    detectHorizontalDragGestures { _, dragAmount ->
                        val threshold = 60f
                        if (dragAmount > threshold) {
                            // свайп вправо -> предыдущая сторис
                            if (currentIndex > 0) {
                                currentIndex -= 1
                            }
                        } else if (dragAmount < -threshold) {
                            // свайп влево -> следующая сторис
                            if (currentIndex < stories.lastIndex) {
                                currentIndex += 1
                            }
                        }
                    }
                }
        )
    }
}

@Composable
private fun JourneyHighlights() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Сегодня в фокусе",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            HighlightCard(
                title = "Привычки",
                subtitle = "Добавь одну маленькую победу",
                accentStart = Color(0xFF34D399),
                accentEnd = Color(0xFF10B981),
                icon = Icons.Rounded.AutoGraph,
                modifier = Modifier.weight(1f)
            )
            HighlightCard(
                title = "События",
                subtitle = "Загляни в новые мероприятия",
                accentStart = Color(0xFF38BDF8),
                accentEnd = Color(0xFF3B82F6),
                icon = Icons.Rounded.Event,
                modifier = Modifier.weight(1f)
            )
        }
        InspirationBanner()
    }
}

@Composable
private fun HighlightCard(
    title: String,
    subtitle: String,
    accentStart: Color,
    accentEnd: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(24.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(accentStart.copy(alpha = 0.9f), accentEnd.copy(alpha = 0.9f))
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.25f),
                    shape = RoundedCornerShape(24.dp)
                )
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun InspirationBanner() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(26.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF8B5CF6).copy(alpha = 0.85f),
                            Color(0xFFEC4899).copy(alpha = 0.85f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Следующий шаг",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Выбери одно дело, которое сделает твой день лучше — даже маленький шаг продвигает вперёд.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    lineHeight = MaterialTheme.typography.bodyMedium.lineHeight
                )
            }
        }
    }
}

@Composable
private fun QuoteOfDayCard(
    quote: String = "«Каждый день — это возможность сделать шаг вперёд»",
    author: String = "— Мой Про Путь"
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.Transparent
        )
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(30.dp))
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF1C2541),
                            Color(0xFF202B47),
                            Color(0xFF1B2338)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    color = Color.White.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(26.dp)
                )
                .padding(horizontal = 24.dp, vertical = 22.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFACC15),
                                        Color(0x40FACC15)
                                    )
                                ),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatQuote,
                            contentDescription = null,
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Цитата дня",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Небольшое напоминание о важном",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }

                Text(
                    text = quote,
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Start,
                    lineHeight = MaterialTheme.typography.titleLarge.lineHeight
                )
                Text(
                    text = author,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}
