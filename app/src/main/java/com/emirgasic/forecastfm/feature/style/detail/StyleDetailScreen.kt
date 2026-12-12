package com.emirgasic.forecastfm.feature.style.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.emirgasic.forecastfm.core.ui.components.common.DetailRow
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.TagChip
import com.emirgasic.forecastfm.di.ServiceLocator
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun StyleDetailScreen(
    navController: NavController,
    outfitId: String?,
    modifier: Modifier = Modifier,
    viewModel: StyleDetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return StyleDetailViewModel(
                    outfitRepository = ServiceLocator.provideOutfitRepository()
                ) as T
            }
        }
    )
) {
    val context = LocalContext.current
    val outfit by viewModel.outfit.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val forecastColors = LocalForecastColors.current

    LaunchedEffect(outfitId) {
        if (!outfitId.isNullOrBlank()) {
            viewModel.loadOutfit(outfitId)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(forecastColors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        if (isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingScreen()
            }
        } else {
            outfit?.let { item ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "← Back",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = forecastColors.title,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(forecastColors.card)
                            .clickable { navController.popBackStack() }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                            .shadow(
                                elevation = 3.dp,
                                shape = RoundedCornerShape(16.dp),
                                ambientColor = forecastColors.shadow.copy(alpha = 0.25f),
                                spotColor = forecastColors.shadow.copy(alpha = 0.4f)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, forecastColors.border),
                        colors = CardDefaults.cardColors(
                            containerColor = forecastColors.surface
                        )
                    ) {
                        AsyncImage(
                            model = item.imageUrl,
                            contentDescription = item.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, forecastColors.border),
                        colors = CardDefaults.cardColors(
                            containerColor = forecastColors.card
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = forecastColors.title,
                                    modifier = Modifier.weight(1f)
                                )

                                if (!item.price.isNullOrBlank()) {
                                    Text(
                                        text = item.price,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = forecastColors.primary,
                                        modifier = Modifier
                                            .padding(start = 10.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(forecastColors.surface)
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TagChip(text = item.weatherCondition)
                                TagChip(text = item.season)
                            }
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, forecastColors.border),
                        colors = CardDefaults.cardColors(
                            containerColor = forecastColors.card
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Where to Buy",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = forecastColors.title
                            )

                            DetailRow(
                                label = "Store",
                                value = item.storeName ?: "Not available"
                            )

                            DetailRow(
                                label = "Address",
                                value = item.storeAddress ?: "Not available"
                            )

                            if (!item.storePhone.isNullOrBlank()) {
                                HorizontalDivider(color = forecastColors.border)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(forecastColors.surface)
                                        .clickable {
                                            val intent = Intent(Intent.ACTION_DIAL).apply {
                                                data = Uri.parse("tel:${item.storePhone}")
                                            }
                                            try {
                                                context.startActivity(intent)
                                            } catch (_: ActivityNotFoundException) {
                                            }
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Phone",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = forecastColors.muted
                                    )
                                    Text(
                                        text = item.storePhone,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = forecastColors.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                val address = item.storeAddress?.takeIf { it.isNotBlank() } ?: "Sarajevo"
                                val uri = Uri.parse("geo:0,0?q=${Uri.encode(address)}")
                                val intent = Intent(Intent.ACTION_VIEW, uri)
                                try {
                                    context.startActivity(intent)
                                } catch (_: ActivityNotFoundException) {
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = forecastColors.primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "Get Directions to Store",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        if (!item.productUrl.isNullOrBlank()) {
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(item.productUrl))
                                    try {
                                        context.startActivity(intent)
                                    } catch (_: ActivityNotFoundException) {
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, forecastColors.border)
                            ) {
                                Text(
                                    text = "Buy Online",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = forecastColors.title
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}