package com.example.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.FormatSize
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.shia.QuranRepositoryData
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CardEmerald
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.viewmodel.ToolkitUiState
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuranReaderScreen(
    uiState: ToolkitUiState,
    onFontSizeChange: (Float) -> Unit,
    onLastSurahChange: (Int) -> Unit,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showTransliteration by remember { mutableStateOf(true) }
    var showUrdu by remember { mutableStateOf(true) }
    var showTajweedTips by remember { mutableStateOf(true) }
    var showFontSlider by remember { mutableStateOf(false) }

    val surahs = QuranRepositoryData.surahs
    val initialPage = remember(uiState.localState.lastSurahNumber) {
        surahs.indexOfFirst { it.number == uiState.localState.lastSurahNumber }.coerceAtLeast(0)
    }
    val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { surahs.size })
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current.density

    LaunchedEffect(pagerState.currentPage) {
        onLastSurahChange(surahs[pagerState.currentPage].number)
    }

    val activeSurah = surahs[pagerState.currentPage]

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OrnamentalSectionHeader(
                    title = "Holy Quran & Tajweed",
                    subtitle = "Uthmani script • English, Roman Urdu & Qaida",
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    trailing = {
                        IconButton(
                            onClick = { showFontSlider = !showFontSlider },
                            modifier = Modifier.testTag("quran_font_size_toggle")
                        ) {
                            Icon(
                                Icons.Rounded.FormatSize,
                                contentDescription = "Adjust Arabic font size",
                                tint = RadiantGold
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = CardEmerald.copy(alpha = 0.7f),
                    contentColor = RadiantGold,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp))
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Mushaf Surahs") },
                        modifier = Modifier.testTag("tab_mushaf")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Qaida & Tajweed") },
                        modifier = Modifier.testTag("tab_tajweed")
                    )
                }

                if (showFontSlider && selectedTab == 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CardEmerald.copy(alpha = 0.85f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Arabic Size", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.width(12.dp))
                            Slider(
                                value = uiState.localState.quranFontSizeSp,
                                onValueChange = onFontSizeChange,
                                valueRange = 20f..38f,
                                colors = SliderDefaults.colors(
                                    thumbColor = RadiantGold,
                                    activeTrackColor = BurnishedGold
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                // 3D Coverflow Surah Selector
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 42.dp),
                    pageSpacing = 12.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp)
                ) { page ->
                    val surah = surahs[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                    val absOffset = pageOffset.absoluteValue.coerceIn(0f, 1f)
                    val isFav = "surah_${surah.number}" in uiState.localState.favoriteIds

                    Perspective3DCard(
                        cornerRadius = 22.dp,
                        glowColor = if (absOffset < 0.3f) RadiantGold else TurquoiseGlow,
                        onClick = { scope.launch { pagerState.animateScrollToPage(page) } },
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationY = pageOffset * -18f
                                val scale = 1f - (absOffset * 0.08f)
                                scaleX = scale
                                scaleY = scale
                                alpha = 1f - (absOffset * 0.3f)
                                cameraDistance = 12f * density
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Surah ${surah.number} • ${surah.revelationPlace}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SoftTealMint
                                )
                                Text(
                                    text = surah.englishName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = RadiantGold
                                )
                                Text(
                                    text = "${surah.totalAyahs} Ayahs",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                IconButton(onClick = { onToggleFavorite("surah_${surah.number}") }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                        contentDescription = "Bookmark Surah",
                                        tint = RadiantGold
                                    )
                                }
                                Text(
                                    text = surah.arabicName,
                                    style = quranArabicTextStyle(22f),
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }
                    }
                }

                // Toggles row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = showTransliteration,
                        onClick = { showTransliteration = !showTransliteration },
                        label = { Text("Transliteration") }
                    )
                    FilterChip(
                        selected = showUrdu,
                        onClick = { showUrdu = !showUrdu },
                        label = { Text("Roman Urdu") }
                    )
                    FilterChip(
                        selected = showTajweedTips,
                        onClick = { showTajweedTips = !showTajweedTips },
                        label = { Text("Tajweed") }
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = BurnishedGold.copy(alpha = 0.1f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                BurnishedGold.copy(alpha = 0.3f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = activeSurah.virtueNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = RadiantGold,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }

                    items(activeSurah.ayahs, key = { "${activeSurah.number}_${it.number}" }) { ayah ->
                        Perspective3DCard(cornerRadius = 20.dp) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(32.dp)
                                            .clip(CircleShape)
                                            .background(BurnishedGold.copy(alpha = 0.18f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${ayah.number}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = RadiantGold
                                        )
                                    }
                                    if (showTajweedTips) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = TurquoiseGlow.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = "Tajweed Rule",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = SoftTealMint,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = ayah.arabic,
                                    style = quranArabicTextStyle(uiState.localState.quranFontSizeSp),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                GoldOrnamentalDivider()

                                if (showTransliteration) {
                                    Text(
                                        text = ayah.transliteration,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontStyle = FontStyle.Italic,
                                        color = RadiantGold
                                    )
                                }

                                Text(
                                    text = ayah.english,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )

                                if (showUrdu) {
                                    Text(
                                        text = "Urdu: ${ayah.urduRoman}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                if (showTajweedTips) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = ObsidianEmerald.copy(alpha = 0.65f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Rounded.RecordVoiceOver,
                                                contentDescription = null,
                                                tint = SoftTealMint,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = ayah.tajweedTip,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SoftTealMint
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            } else {
                // Noorani / Madani Qaida & Tajweed Guide
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(QuranRepositoryData.tajweedLessons, key = { it.id }) { lesson ->
                        Perspective3DCard(cornerRadius = 22.dp) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = BurnishedGold.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = lesson.level,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RadiantGold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = lesson.arabicTerm,
                                        style = quranArabicTextStyle(18f),
                                        color = SoftTealMint
                                    )
                                }
                                Text(
                                    text = lesson.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = lesson.summary,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                GoldOrnamentalDivider()
                                lesson.examples.forEach { example ->
                                    Text(
                                        text = "• $example",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = RadiantGold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
