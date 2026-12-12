package com.emirgasic.forecastfm.feature.locationdetails.placerecommendation

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.emirgasic.forecastfm.R
import com.emirgasic.forecastfm.core.ui.components.common.DetailRow
import com.emirgasic.forecastfm.core.ui.components.common.LoadingScreen
import com.emirgasic.forecastfm.core.ui.components.common.TagChip
import com.emirgasic.forecastfm.ui.theme.LocalForecastColors

@Composable
fun PlaceRecommendationDetailScreen(
    navController: NavController,
    recommendationId: String?,
    modifier: Modifier = Modifier,
    viewModel: PlaceRecommendationDetailViewModel = viewModel()
) {
    val context = LocalContext.current
    val forecastColors = LocalForecastColors.current
    val recommendation by viewModel.recommendation.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    LaunchedEffect(recommendationId) {
        if (!recommendationId.isNullOrBlank()) {
            viewModel.loadRecommendation(recommendationId)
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
            recommendation?.let { place ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "← Back",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = forecastColors.title,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(forecastColors.card)
                            .clickable {
                                navController.popBackStack()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, forecastColors.border),
                        colors = CardDefaults.cardColors(
                            containerColor = forecastColors.surface
                        )
                    ) {
                        AsyncImage(
                            model = place.imageUrl,
                            contentDescription = place.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = place.name,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = forecastColors.title
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_nav_map_solid),
                            contentDescription = "Location",
                            modifier = Modifier.size(20.dp),
                            tint = forecastColors.primary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = place.location,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontSize = 18.sp
                            ),
                            color = forecastColors.body
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        TagChip(text = place.category)
                        TagChip(text = place.weatherCondition)
                        if (place.suitableFor.isNotEmpty()) {
                            TagChip(text = place.suitableFor.joinToString(", "))
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "About",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = forecastColors.title
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = place.description,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 18.sp,
                            lineHeight = 28.sp
                        ),
                        color = forecastColors.body
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text(
                        text = "Details",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = forecastColors.title
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DetailRow(
                        label = "Suitable for",
                        value = place.suitableFor.joinToString(", ").ifBlank { "Any" },
                        labelSize = 18.sp,
                        valueSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DetailRow(
                        label = "Weather",
                        value = place.weatherCondition,
                        labelSize = 18.sp,
                        valueSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DetailRow(
                        label = "Age Group",
                        value = place.ageGroup.joinToString(", ").ifBlank { "All Ages" },
                        labelSize = 18.sp,
                        valueSize = 18.sp
                    )

                    Spacer(modifier = Modifier.height(28.dp))

                    Button(
                        onClick = {
                            val address = place.address?.takeIf { it.isNotBlank() }
                                ?: "${place.name}, ${place.location}"
                            val uri = Uri.parse("geo:0,0?q=${Uri.encode(address)}")
                            val intent = Intent(Intent.ACTION_VIEW, uri)
                            try {
                                context.startActivity(intent)
                            } catch (_: ActivityNotFoundException) {
                                // Ignore if no maps activity is installed
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = forecastColors.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Get Directions",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 18.sp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}