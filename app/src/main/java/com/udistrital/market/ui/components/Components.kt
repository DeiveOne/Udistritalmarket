@file:OptIn(ExperimentalMaterial3Api::class)

package com.udistrital.market.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udistrital.market.R
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.ui.theme.GreenLight
import com.udistrital.market.util.formatPrice
import coil.compose.AsyncImage

@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = { Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp) },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back))
                }
            }
        },
        actions = actions,
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
    )
}

@Composable
fun ArticleImage(
    category: ItemCategory,
    modifier: Modifier = Modifier,
    imageUrl: String = "",
    imageUri: android.net.Uri? = null
) {
    Box(modifier.background(GreenLight), contentAlignment = Alignment.Center) {
        val base64Bitmap = remember(imageUrl) {
            if (imageUrl.startsWith("data:image") || (imageUrl.length > 80 && !imageUrl.startsWith("http") && !imageUrl.startsWith("content"))) {
                try {
                    val cleanBase64 = if ("," in imageUrl) imageUrl.substringAfter(",") else imageUrl
                    val bytes = android.util.Base64.decode(cleanBase64, android.util.Base64.DEFAULT)
                    android.graphics.BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } catch (_: Exception) {
                    null
                }
            } else null
        }

        when {
            base64Bitmap != null -> {
                Image(
                    bitmap = base64Bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            imageUrl.isNotBlank() || imageUri != null -> {
                AsyncImage(
                    model = imageUri ?: imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            else -> {
                Icon(category.icon, null, tint = Green.copy(alpha = 0.6f), modifier = Modifier.size(48.dp))
            }
        }
    }
}

@Composable
fun Tag(text: String, bg: Color, fg: Color = Color.White) {
    Text(
        text, color = fg, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(bg, RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    )
}

@Composable
fun RatingChip(rating: Double) {
    Row(
        Modifier
            .background(Color(0xFFFFF4D6), RoundedCornerShape(8.dp))
            .padding(horizontal = 5.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Filled.Star, null, tint = Color(0xFFF5B301), modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(2.dp))
        Text(rating.toString(), fontSize = 10.sp)
    }
}

@Composable
fun Avatar(name: String, size: Dp = 40.dp) {
    Box(
        Modifier.size(size).clip(CircleShape).background(Green.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Text(name.first().uppercase(), color = Green, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun ArticleCard(article: Article, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Box {
            ArticleImage(article.category, Modifier.fillMaxWidth().height(100.dp), article.imageUrl)
            Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Tag(article.faculty, Color(0xCC374151))
                if (article.status != "ON_SALE") {
                    val (statusLabel, statusBg) = when (article.status) {
                        "SOLD" -> stringResource(R.string.status_sold) to Color(0xFFC62828)
                        "PAUSED" -> stringResource(R.string.status_paused) to Color(0xFFD97706)
                        "ARCHIVED" -> stringResource(R.string.status_archived) to Color(0xFF4B5563)
                        "ON_LOAN" -> stringResource(R.string.status_on_loan) to Color(0xFF2563EB)
                        else -> stringResource(article.dealType.label) to Green
                    }
                    Tag(statusLabel, statusBg)
                } else {
                    Tag(stringResource(article.dealType.label), Green)
                }
            }
        }
        Column(Modifier.padding(10.dp)) {
            Text(
                article.title, maxLines = 1, overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.SemiBold, fontSize = 13.sp
            )
            Spacer(Modifier.height(2.dp))
            Text(
                if (article.dealType == DealType.EXCHANGE) stringResource(article.dealType.label)
                else formatPrice(article.price),
                color = if (article.dealType == DealType.EXCHANGE) Green else Color.Unspecified,
                fontWeight = FontWeight.Bold, fontSize = 14.sp
            )
            Spacer(Modifier.height(4.dp))
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(article.sellerName, fontSize = 11.sp, color = Gray, maxLines = 1, modifier = Modifier.weight(1f))
                RatingChip(article.rating)
            }
        }
    }
}

@Composable
fun SegmentedControl(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .background(Color(0xFFE9EEF0), RoundedCornerShape(10.dp))
            .padding(3.dp)
    ) {
        options.forEachIndexed { i, label ->
            val sel = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (sel) Color.White else Color.Transparent)
                    .clickable { onSelect(i) }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label, fontSize = 13.sp,
                    color = if (sel) Green else Gray,
                    fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun Dropdown(
    label: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = options[selectedIndex], onValueChange = {}, readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
            modifier = Modifier.fillMaxWidth()
        )
        Box(Modifier.matchParentSize().clickable { open = true })
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEachIndexed { i, o ->
                DropdownMenuItem(text = { Text(o) }, onClick = { onSelect(i); open = false })
            }
        }
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, color = Gray)
    }
}
