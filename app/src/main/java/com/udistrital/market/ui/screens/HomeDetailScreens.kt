package com.udistrital.market.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.market.R
import com.udistrital.market.model.DealType
import com.udistrital.market.ui.components.*
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.util.formatPrice
import com.udistrital.market.viewmodel.DetailViewModel
import com.udistrital.market.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    onArticle: (String) -> Unit,
    onNotifications: () -> Unit,
    vm: HomeViewModel = viewModel()
) {
    val articles by vm.articles.collectAsState()
    val query by vm.query.collectAsState()
    val filter by vm.filter.collectAsState()
    val isLoading by vm.isLoading.collectAsState()
    val error by vm.error.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().background(Color.White).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query, onValueChange = { vm.query.value = it },
                placeholder = { Text(stringResource(R.string.search_hint), fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onNotifications) {
                Icon(Icons.Filled.Notifications, stringResource(R.string.notifications_title), tint = Green)
            }
        }

        val chips: List<Pair<DealType?, Int>> = listOf(
            null to R.string.filter_all,
            DealType.SALE to R.string.deal_sale,
            DealType.LOAN to R.string.deal_loan,
            DealType.EXCHANGE to R.string.deal_exchange
        )
        LazyRow(
            Modifier.fillMaxWidth().background(Color.White),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chips) { (type, label) ->
                FilterChip(
                    selected = filter == type,
                    onClick = { vm.filter.value = type },
                    label = { Text(stringResource(label)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Green,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        when {
            isLoading && articles.isEmpty() -> {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(color = Green)
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.loading), color = Gray)
                }
            }
            error != null && articles.isEmpty() -> {
                EmptyState(stringResource(R.string.error_loading), Modifier.fillMaxSize())
            }
            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(stringResource(R.string.recent), fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    }
                    if (articles.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) { EmptyState(stringResource(R.string.no_results)) }
                    }
                    items(articles, key = { it.id }) { a ->
                        ArticleCard(a, onClick = { onArticle(a.id) })
                    }
                }
            }
        }
    }
}

@Composable
fun DetailScreen(
    articleId: String,
    onBack: () -> Unit,
    onContact: () -> Unit,
    vm: DetailViewModel = viewModel()
) {
    val article by vm.article.collectAsState()
    val isFav by vm.isFavorite.collectAsState()
    val isOwn by vm.isOwnArticle.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var pendingStatus by remember { mutableStateOf<String?>(null) }

    val a = article
    if (a == null) {
        Column(Modifier.fillMaxSize().background(Color.White)) {
            AppTopBar("", onBack)
            EmptyState(stringResource(R.string.article_not_found))
        }
        return
    }

    var editTitle by remember(a) { mutableStateOf(a.title) }
    var editPrice by remember(a) { mutableStateOf(a.price.toString()) }
    var editDescription by remember(a) { mutableStateOf(a.description) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.delete_article)) },
            text = { Text(stringResource(R.string.delete_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    vm.deleteArticle(onBack)
                }) { Text(stringResource(R.string.delete), color = Color.Red) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (pendingStatus != null) {
        val targetStatusName = when (pendingStatus) {
            "ON_SALE" -> stringResource(R.string.status_on_sale)
            "ON_LOAN" -> stringResource(R.string.status_on_loan)
            "SOLD" -> stringResource(R.string.status_sold)
            "PAUSED" -> stringResource(R.string.status_paused)
            "ARCHIVED" -> stringResource(R.string.status_archived)
            else -> pendingStatus.orEmpty()
        }
        val targetSpace = when (pendingStatus) {
            "ON_SALE", "ON_LOAN" -> stringResource(R.string.space_active)
            else -> stringResource(R.string.space_archived)
        }
        AlertDialog(
            onDismissRequest = { pendingStatus = null },
            title = { Text(stringResource(R.string.confirm_status_title)) },
            text = { Text(stringResource(R.string.confirm_status_message, targetStatusName, targetSpace)) },
            confirmButton = {
                TextButton(onClick = {
                    val status = pendingStatus ?: return@TextButton
                    pendingStatus = null
                    vm.confirmStatusChange(status)
                }) { Text(stringResource(R.string.confirm_and_archive), color = Green) }
            },
            dismissButton = {
                TextButton(onClick = { pendingStatus = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text(stringResource(R.string.edit_article)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editTitle,
                        onValueChange = { editTitle = it },
                        label = { Text(stringResource(R.string.listing_title)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editPrice,
                        onValueChange = { editPrice = it.filter { c -> c.isDigit() } },
                        label = { Text(stringResource(R.string.price)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editDescription,
                        onValueChange = { editDescription = it },
                        label = { Text(stringResource(R.string.description)) },
                        minLines = 3
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val p = editPrice.toIntOrNull() ?: a.price
                    vm.updateDetails(editTitle, p, editDescription) {
                        showEditDialog = false
                    }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                ArticleImage(a.category, Modifier.fillMaxSize(), a.imageUrl)
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(12.dp).size(40.dp).background(Color.White.copy(alpha = 0.85f), CircleShape)
                ) { Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.back)) }
            }
            Column(Modifier.padding(16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Tag(a.condition, Color(0xFFE3F5EA), Green)
                    Tag(stringResource(a.dealType.label), Color(0xFFEFF1F3), Color(0xFF374151))
                    val (statusLabel, statusColor) = when (a.status) {
                        "ON_LOAN" -> stringResource(R.string.status_on_loan) to Color(0xFF1E40AF)
                        "SOLD" -> stringResource(R.string.status_sold) to Color(0xFFC62828)
                        "PAUSED" -> stringResource(R.string.status_paused) to Color(0xFFD97706)
                        "ARCHIVED" -> stringResource(R.string.status_archived) to Color(0xFF4B5563)
                        else -> stringResource(R.string.status_on_sale) to Color(0xFF1E40AF)
                    }
                    Tag(statusLabel, Color(0xFFE0E9FF), statusColor)
                }
                Spacer(Modifier.height(10.dp))
                Text(a.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (a.dealType == DealType.EXCHANGE) stringResource(a.dealType.label)
                    else formatPrice(a.price) + " COP",
                    color = Green, fontSize = 20.sp, fontWeight = FontWeight.Bold
                )
                HorizontalDivider(Modifier.padding(vertical = 14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Avatar(a.sellerName, 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(a.sellerName, fontWeight = FontWeight.SemiBold)
                        Text(a.sellerFaculty, fontSize = 12.sp, color = Gray)
                    }
                    RatingChip(a.rating)
                }
                HorizontalDivider(Modifier.padding(vertical = 14.dp))
                Text(stringResource(R.string.description), fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(a.description, color = Color(0xFF374151), fontSize = 14.sp, lineHeight = 20.sp)
            }
        }
        HorizontalDivider()
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedIconButton(onClick = vm::toggleFavorite) {
                Icon(
                    if (isFav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, null,
                    tint = if (isFav) Color(0xFFE53935) else Gray
                )
            }
            if (isOwn) {
                Box {
                    OutlinedButton(onClick = { showStatusMenu = true }) {
                        Text(stringResource(R.string.mark_as))
                    }
                    DropdownMenu(
                        expanded = showStatusMenu,
                        onDismissRequest = { showStatusMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.status_on_sale)) },
                            onClick = { pendingStatus = "ON_SALE"; showStatusMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.status_on_loan)) },
                            onClick = { pendingStatus = "ON_LOAN"; showStatusMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.status_sold)) },
                            onClick = { pendingStatus = "SOLD"; showStatusMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.status_paused)) },
                            onClick = { pendingStatus = "PAUSED"; showStatusMenu = false }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.status_archived)) },
                            onClick = { pendingStatus = "ARCHIVED"; showStatusMenu = false }
                        )
                    }
                }
                IconButton(onClick = { showEditDialog = true }) {
                    Icon(Icons.Filled.Edit, stringResource(R.string.edit_article), tint = Green)
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(Icons.Filled.Delete, stringResource(R.string.delete_article), tint = Color.Red)
                }
            } else {
                Button(
                    onClick = { vm.contactSeller(onContact) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text(stringResource(R.string.contact_seller), fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}