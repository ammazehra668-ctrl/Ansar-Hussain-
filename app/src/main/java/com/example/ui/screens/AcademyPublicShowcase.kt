package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.AcademyCatalog
import com.example.data.firebase.GoogleSignInButton
import com.example.ui.components.CinematicEntrance
import com.example.ui.components.GoldOrnamentalDivider
import com.example.ui.components.OrnamentalSectionHeader
import com.example.ui.components.Perspective3DCard
import com.example.ui.theme.BurnishedGold
import com.example.ui.theme.CrimsonRuby
import com.example.ui.theme.ObsidianEmerald
import com.example.ui.theme.RadiantGold
import com.example.ui.theme.SoftTealMint
import com.example.ui.theme.TurquoiseGlow
import com.example.ui.theme.quranArabicTextStyle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AcademyPublicShowcase(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var authError by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                CinematicEntrance {
                    Perspective3DCard(
                        cornerRadius = 28.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Box(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_academy_banner),
                                    contentDescription = "Al-Sadiq Online Quran Academy International Sanctuary",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    ObsidianEmerald.copy(alpha = 0.2f),
                                                    ObsidianEmerald.copy(alpha = 0.94f)
                                                )
                                            )
                                        )
                                )
                                Column(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = BurnishedGold.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "Alsadiqonlinequranacademy.com",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RadiantGold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                    Text(
                                        text = "Al-Sadiq Online Quran Academy",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = "1-on-1 Shia Quran, Tajweed, Hifz & Fiqh Classes Worldwide",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SoftTealMint
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Sign in with Google to access the Academy Portal: book a free trial class, view your teacher & live class link, track Sabaq/Tajweed progress, or manage the Academy as Admin.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                authError?.let { msg ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = CrimsonRuby.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = CrimsonRuby,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }

                                GoogleSignInButton(
                                    onAuthSuccess = {
                                        authError = null
                                        onAuthSuccess()
                                    },
                                    onAuthError = { msg -> authError = msg },
                                    label = "Sign in with Google for Academy Portal"
                                )

                                OutlinedButton(
                                    onClick = {
                                        context.startActivity(
                                            Intent(Intent.ACTION_VIEW, Uri.parse(AcademyCatalog.ACADEMY_URL))
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("showcase_visit_website_btn")
                                ) {
                                    Icon(Icons.Rounded.Language, contentDescription = null, tint = RadiantGold)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Visit Alsadiqonlinequranacademy.com", color = RadiantGold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                OrnamentalSectionHeader(
                    title = "International Shia Curriculum",
                    subtitle = "Serving UK, USA, Canada, Europe, Australia & Gulf",
                    icon = Icons.Rounded.Public
                )
            }

            items(AcademyCatalog.courses, key = { it.id }) { course ->
                CinematicEntrance {
                    Perspective3DCard(
                        cornerRadius = 22.dp,
                        glowColor = TurquoiseGlow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = TurquoiseGlow.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = course.ageGroup,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SoftTealMint,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = course.arabicTitle,
                                    style = quranArabicTextStyle(18f),
                                    color = RadiantGold
                                )
                            }
                            Text(
                                text = course.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = course.duration,
                                style = MaterialTheme.typography.labelMedium,
                                color = RadiantGold
                            )
                            Text(
                                text = course.summary,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            GoldOrnamentalDivider()
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                course.highlights.forEach { hl ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = BurnishedGold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = hl,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onBackground
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
