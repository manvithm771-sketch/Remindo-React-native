package com.pixel.callreminderprototype.feature.dropbuy

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.pixel.callreminderprototype.core.designsystem.RemindoColors
import com.pixel.callreminderprototype.core.designsystem.components.SwipeDeleteButton
import com.pixel.callreminderprototype.core.designsystem.components.SwipeRightButton
import com.pixel.callreminderprototype.core.designsystem.components.UniverseDustBackground
import com.pixel.callreminderprototype.core.util.DateTimeUtils

@Composable
fun DropbuyScreen(
    onBack: () -> Unit,
    onAddProduct: () -> Unit,
    onOpenDetail: (String) -> Unit,
    viewModel: DropbuyViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsStateWithLifecycle()

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.PaperTan)
                        }
                        Text("Dropbuy", color = RemindoColors.PaperTan, style = MaterialTheme.typography.headlineMedium)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(onClick = { viewModel.checkAllNow() }) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Check prices now", tint = RemindoColors.DropbuyBorder)
                        }
                        Button(
                            onClick = {
                                viewModel.resetDraft()
                                onAddProduct()
                            },
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.RustAccent)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Track")
                        }
                    }
                }
            }

            if (products.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(RemindoColors.DropbuyCardBg)
                            .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(20.dp))
                            .padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("No tracked products yet", color = RemindoColors.DropbuyTextLight, style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "Paste any Amazon, Flipkart, Myntra, or online store share message. Dropbuy monitors prices in the background and notifies you when your target hits.",
                            color = RemindoColors.DropbuyBorder,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                items(products, key = { it.id }) { product ->
                    val sym = DateTimeUtils.currencySymbol(product.currency)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(RemindoColors.DropbuyCardBg)
                            .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(18.dp))
                            .clickable { onOpenDetail(product.id) }
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.Black.copy(alpha = 0.35f)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!product.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = product.imageUrl,
                                    contentDescription = product.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.ShoppingBag, contentDescription = null, tint = RemindoColors.DropbuyBorder)
                            }
                        }

                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = product.title,
                                color = RemindoColors.DropbuyTextLight,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${product.storeName ?: "Store"} • Current $sym${product.currentPrice ?: "--"} • Target $sym${product.targetPrice}",
                                color = if (product.alerted) RemindoColors.DropbuyGreen else RemindoColors.DropbuyBorder,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Added ${DateTimeUtils.formatDropbuyListDate(product.createdAt)}",
                                color = RemindoColors.DropbuyBorder.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DropbuyAddProductScreen(
    onBack: () -> Unit,
    viewModel: DropbuyViewModel = hiltViewModel()
) {
    val draft by viewModel.draft.collectAsStateWithLifecycle()
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = RemindoColors.DropbuyTextLight,
        unfocusedBorderColor = RemindoColors.DropbuyBorder,
        focusedContainerColor = RemindoColors.DropbuyCardBg,
        unfocusedContainerColor = RemindoColors.DropbuyCardBg,
        focusedTextColor = RemindoColors.DropbuyTextLight,
        unfocusedTextColor = RemindoColors.DropbuyTextLight,
        focusedLabelColor = RemindoColors.DropbuyBorder,
        unfocusedLabelColor = RemindoColors.DropbuyBorder
    )

    UniverseDustBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.PaperTan)
                }
                Text("Add Product", color = Color.White, style = MaterialTheme.typography.headlineMedium)
            }

            OutlinedTextField(
                value = draft.rawInput,
                onValueChange = viewModel::updateRawInput,
                label = { Text("Paste Product URL or Share Message") },
                minLines = 2,
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { viewModel.extractFromLink() },
                enabled = !draft.isFetchingMetadata,
                shape = RoundedCornerShape(999.dp),
                colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.RustAccent),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (draft.isFetchingMetadata) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.size(8.dp))
                }
                Text(if (draft.isFetchingMetadata) "Fetching Product Info..." else "Fetch Product Metadata", fontWeight = FontWeight.Bold)
            }

            if (draft.metadataNotice != null) {
                Text(draft.metadataNotice.orEmpty(), color = RemindoColors.DropbuyBorder, style = MaterialTheme.typography.bodyMedium)
            }

            OutlinedTextField(
                value = draft.title,
                onValueChange = viewModel::updateTitle,
                label = { Text("Product Name") },
                colors = fieldColors,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = draft.currentPrice,
                    onValueChange = viewModel::updateCurrentPrice,
                    label = { Text("Current Price (${DateTimeUtils.currencySymbol(draft.currency)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = draft.targetPrice,
                    onValueChange = viewModel::updateTargetPrice,
                    label = { Text("Target Price (${DateTimeUtils.currencySymbol(draft.currency)})") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Text("CHECK INTERVAL", color = RemindoColors.DropbuyBorder, style = MaterialTheme.typography.labelSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val intervals = listOf(15 to "15m", 30 to "30m", 60 to "1h", 180 to "3h", 360 to "6h", 720 to "12h")
                intervals.forEach { (mins, label) ->
                    FilterChip(
                        selected = draft.checkIntervalMinutes == mins,
                        onClick = { viewModel.updateInterval(mins) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RemindoColors.DropbuyGreen,
                            selectedLabelColor = Color.Black,
                            containerColor = RemindoColors.DropbuyCardBg,
                            labelColor = RemindoColors.DropbuyTextLight
                        )
                    )
                }
            }

            if (draft.errorMessage != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = RemindoColors.DeleteRed.copy(alpha = 0.25f)) {
                    Text(draft.errorMessage.orEmpty(), color = Color.White, modifier = Modifier.padding(12.dp))
                }
            }

            SwipeRightButton(
                label = "Swipe right to track product",
                onCompleted = { viewModel.saveProduct(onSaved = onBack) }
            )
        }
    }
}

@Composable
fun DropbuyDetailScreen(
    productId: String,
    onBack: () -> Unit,
    viewModel: DropbuyViewModel = hiltViewModel()
) {
    val products by viewModel.products.collectAsStateWithLifecycle()
    val checking by viewModel.isCheckingNow.collectAsStateWithLifecycle()
    val product = products.firstOrNull { it.id == productId }
    val context = LocalContext.current

    UniverseDustBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize().statusBarsPadding(),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = RemindoColors.PaperTan)
                        }
                        Text("Product Details", color = RemindoColors.PaperTan, style = MaterialTheme.typography.headlineMedium)
                    }
                    if (product != null) {
                        IconButton(onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(product.url)))
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open product", tint = RemindoColors.DropbuyTextLight)
                        }
                    }
                }
            }

            if (product == null) {
                item {
                    Text("Product not found.", color = RemindoColors.DropbuyBorder)
                }
            } else {
                val sym = DateTimeUtils.currencySymbol(product.currency)
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(RemindoColors.DropbuyCardBg)
                                .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text("CURRENT PRICE", color = RemindoColors.DropbuyBorder, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$sym${product.currentPrice ?: "--"}", color = RemindoColors.DropbuyTextLight, style = MaterialTheme.typography.titleLarge)
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(RemindoColors.DropbuyCardBg)
                                .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp)
                        ) {
                            Text("TARGET PRICE", color = RemindoColors.DropbuyBorder, style = MaterialTheme.typography.labelSmall)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("$sym${product.targetPrice}", color = RemindoColors.DropbuyGreen, style = MaterialTheme.typography.titleLarge)
                        }
                    }
                }

                item {
                    DropbuyPriceChart(product = product)
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { viewModel.checkSingleProductNow(product.id) },
                            enabled = !checking,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = RemindoColors.RustAccent),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(if (checking) "Checking..." else "Check Price Now", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, "${product.title}\n${product.url}")
                                }
                                runCatching { context.startActivity(Intent.createChooser(sendIntent, "Share product")) }
                            },
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text("Share", color = RemindoColors.DropbuyTextLight)
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(RemindoColors.DropbuyCardBg)
                            .border(2.dp, RemindoColors.DropbuyBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("PRODUCT", color = RemindoColors.DropbuyBorder, style = MaterialTheme.typography.labelSmall)
                        Text(product.title, color = RemindoColors.DropbuyTextLight, style = MaterialTheme.typography.titleMedium)
                        Text("Checks recorded: ${product.totalChecks} • Every ${product.checkIntervalMinutes} min", color = RemindoColors.DropbuyBorder)
                        if (!product.lastCheckError.isNullOrBlank()) {
                            Text(product.lastCheckError.orEmpty(), color = RemindoColors.ActionOrange, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }

                item {
                    SwipeDeleteButton(
                        onDelete = { viewModel.deleteProduct(product.id, onDeleted = onBack) }
                    )
                }
            }
        }
    }
}
