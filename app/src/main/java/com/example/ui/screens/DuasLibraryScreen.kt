package com.example.ui.screens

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.shia.DuaCategory
import com.example.domain.shia.DuasZiyaratData
import com.example.domain.shia.SacredTextItem
import com.example.ui.components.CinematicEntrance
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.VelvetEmerald
import com.example.ui.theme.quranArabicTextStyle
import com.example.ui.viewmodel.ToolkitUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuasLibraryScreen(
    uiState: ToolkitUiState,
    onToggleFavorite: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf(DuaCategory.ALL) }
    var activeItem by remember { mutableStateOf<SacredTextItem?>(null) }

    val filteredItems = remember(selectedCategory) {
        if (selectedCategory == DuaCategory.ALL) {
            DuasZiyaratData.sacredTexts
        } else {
            DuasZiyaratData.sacredTexts.filter { it.category == selectedCategory }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                OrnamentalSectionHeader(
                    title = "Mafatih Duas & Ziyarat",
                    subtitle = "Authentic Shia supplications, Taqeebat & Ahlulbayt wisdom",
                    icon = Icons.Rounded.AutoAwesome
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DuaCategory.entries) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) },
                            modifier = Modifier.testTag("dua_cat_${category.name.lowercase()}")
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredItems, key = { it.id }) { item ->
                    val isFav = item.id in uiState.localState.favoriteIds
                    CinematicEntrance {
                        Perspective3DCard(
                            cornerRadius = 22.dp,
                            glowColor = if (item.category == DuaCategory.ZIYARAT) TurquoiseGlow else BurnishedGold,
                            onClick = { activeItem = item },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dua_card_${item.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                            text = item.category.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RadiantGold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = item.arabicTitle,
                                            style = quranArabicTextStyle(17f),
                                            color = SoftTealMint
                                        )
                                        IconButton(onClick = { onToggleFavorite(item.id) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                                contentDescription = "Save ${item.title}",
                                                tint = RadiantGold
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = item.occasion,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SoftTealMint
                                )
                                Text(
                                    text = item.translation,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    activeItem?.let { item ->
        ModalBottomSheet(
            onDismissRequest = { activeItem = null },
            containerColor = VelvetEmerald,
            contentColor = MaterialTheme.colorScheme.onBackground
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = item.arabicTitle,
                    style = quranArabicTextStyle(24f),
                    color = RadiantGold
                )
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = item.occasion,
                    style = MaterialTheme.typography.bodySmall,
                    color = SoftTealMint
                )
                GoldOrnamentalDivider()
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ObsidianEmerald.copy(alpha = 0.72f)
                ) {
                    Text(
                        text = item.arabicText,
                        style = quranArabicTextStyle(uiState.localState.quranFontSizeSp),
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.End,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp)
                    )
                }
                Text(
                    text = item.transliteration,
                    style = MaterialTheme.typography.bodyMedium,
                    fontStyle = FontStyle.Italic,
                    color = RadiantGold
                )
                Text(
                    text = item.translation,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = BurnishedGold.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "Roman Urdu: ${item.urduNote}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SoftTealMint,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
