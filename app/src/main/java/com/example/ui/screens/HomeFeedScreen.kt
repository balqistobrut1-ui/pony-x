package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.model.Pin
import com.example.model.PinCategories
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.ui.components.PinHornLogo
import com.example.ui.components.PinMasonryCard
import com.example.ui.theme.PinRed

@Composable
fun HomeFeedScreen(
    pinsState: UiState<List<Pin>>,
    filteredPins: List<Pin>,
    savedPinIds: Set<String>,
    selectedCategory: String,
    userProfile: UserProfile?,
    onSelectCategory: (String) -> Unit,
    onPinClick: (Pin) -> Unit,
    onPinMoreClick: (Pin) -> Unit,
    onToggleSafeModeRequest: (Boolean) -> Unit,
    onUnlockAdult18PlusRequest: () -> Unit,
    onNavigateCreate: () -> Unit
) {
    val safeModeEnabled = userProfile?.safeModeEnabled ?: true
    val allowAdult18Plus = userProfile?.allowAdult18Plus ?: false

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Authentic Pinterest Header + Horizontal Category Underline Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PinHornLogo(size = 32.dp)
                Text(
                    text = "PinHorn",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            // Quick Safe Mode status pill
            Surface(
                shape = RoundedCornerShape(50),
                color = if (safeModeEnabled) {
                    MaterialTheme.colorScheme.surfaceVariant
                } else {
                    PinRed.copy(alpha = 0.14f)
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .testTag("home_safemode_pill")
                    .clickable { onToggleSafeModeRequest(!safeModeEnabled) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (safeModeEnabled) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = "Status Safe Mode",
                        tint = if (safeModeEnabled) MaterialTheme.colorScheme.onSurface else PinRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (safeModeEnabled) "Safe Mode: ON" else "Safe Mode: OFF",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (safeModeEnabled) MaterialTheme.colorScheme.onSurface else PinRed
                    )
                }
            }
        }

        // Pinterest Underline Category Strip
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(PinCategories.all) { category ->
                val selected = category == selectedCategory
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onSelectCategory(category) }
                        .padding(vertical = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (category == "18+ Dewasa" && !allowAdult18Plus) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (category == "Semua") "Untuk Anda" else category,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) {
                                MaterialTheme.colorScheme.onBackground
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .width(if (selected) 28.dp else 0.dp)
                            .height(3.dp)
                            .clip(RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onBackground)
                    )
                }
            }
        }

        when {
            selectedCategory == "18+ Dewasa" && !allowAdult18Plus -> {
                // Locked 18+ Prompt Card
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PinRed.copy(alpha = 0.14f)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Shield,
                                    contentDescription = null,
                                    tint = PinRed,
                                    modifier = Modifier
                                        .padding(14.dp)
                                        .size(30.dp)
                                )
                            }
                            Text(
                                text = "Konten 18+ Terkunci",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Aktifkan filter 18+ dengan verifikasi usia dan verifikasi ulang akun Google untuk menjelajahi pin bertema dewasa non-eksplisit.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = onUnlockAdult18PlusRequest,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PinRed,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.testTag("unlock_18plus_feed_button")
                            ) {
                                Text("Verifikasi & Buka 18+")
                            }
                        }
                    }
                }
            }
            pinsState is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = PinRed)
                }
            }
            pinsState is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = pinsState.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                }
            }
            filteredPins.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PhotoLibrary,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "Belum ada pin di kategori ini",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Unggah inspirasi visual pertama Anda dari galeri perangkat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onNavigateCreate,
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = PinRed)
                        ) {
                            Text("Buat Pin")
                        }
                    }
                }
            }
            else -> {
                LazyVerticalStaggeredGrid(
                    columns = StaggeredGridCells.Adaptive(minSize = 160.dp),
                    contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalItemSpacing = 10.dp,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_masonry_grid")
                ) {
                    items(filteredPins, key = { it.id }) { pin ->
                        PinMasonryCard(
                            pin = pin,
                            safeModeEnabled = safeModeEnabled,
                            isSaved = savedPinIds.contains(pin.id),
                            onClick = { onPinClick(pin) },
                            onMoreClick = { onPinMoreClick(pin) }
                        )
                    }
                }
            }
        }
    }
}
