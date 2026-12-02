package com.udistrital.market.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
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
import com.udistrital.market.model.Transaction
import com.udistrital.market.model.TxStatus
import com.udistrital.market.ui.components.*
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.ui.theme.GreenLight
import com.udistrital.market.util.formatPrice
import com.udistrital.market.viewmodel.AppLanguage
import com.udistrital.market.viewmodel.NotificationsViewModel
import com.udistrital.market.viewmodel.ProfileViewModel
import com.udistrital.market.viewmodel.SettingsViewModel
import com.udistrital.market.viewmodel.TransactionsViewModel

@Composable
fun ProfileScreen(
    onArticle: (String) -> Unit,
    onTransactions: () -> Unit,
    onSettings: () -> Unit,
    vm: ProfileViewModel = viewModel()
) {
    val user by vm.user.collectAsState()
    val active by vm.activeArticles.collectAsState()
    val archived by vm.archivedArticles.collectAsState()
    val favs by vm.favoriteArticles.collectAsState()
    val sales by vm.salesCount.collectAsState()
    val rating by vm.userRating.collectAsState()

    var tab by remember { mutableIntStateOf(0) }
    val shown = when (tab) {
        0 -> active
        1 -> archived
        else -> favs
    }
    val emptyText = when (tab) {
        0 -> stringResource(R.string.no_active_posts)
        1 -> stringResource(R.string.no_archived_posts)
        else -> stringResource(R.string.no_favorites)
    }

    var isEditing by remember { mutableStateOf(false) }
    var editName by remember { mutableStateOf(user.name) }
    var editFaculty by remember { mutableStateOf(user.faculty) }

    LaunchedEffect(user) {
        editName = user.name
        editFaculty = user.faculty
    }

    if (isEditing) {
        AlertDialog(
            onDismissRequest = { isEditing = false },
            title = { Text(stringResource(R.string.edit_profile)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text(stringResource(R.string.full_name)) },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = editFaculty,
                        onValueChange = { editFaculty = it },
                        label = { Text(stringResource(R.string.faculty)) },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    vm.updateProfile(editName, editFaculty) { isEditing = false }
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { isEditing = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier.fillMaxSize().background(Color.White),
        contentPadding = PaddingValues(bottom = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = { isEditing = true }) {
                        Icon(Icons.Filled.Edit, stringResource(R.string.edit_profile), tint = Green)
                    }
                    IconButton(onClick = onTransactions) {
                        Icon(Icons.Filled.ReceiptLong, stringResource(R.string.my_transactions), tint = Green)
                    }
                    IconButton(onClick = onSettings) {
                        Icon(Icons.Filled.Settings, stringResource(R.string.settings_title), tint = Gray)
                    }
                }
                Avatar(user.name, 88.dp)
                Spacer(Modifier.height(10.dp))
                Text(user.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(user.faculty, color = Gray, fontSize = 13.sp)
                Spacer(Modifier.height(16.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    Stat(active.size.toString(), stringResource(R.string.stat_active))
                    Stat(sales.toString(), stringResource(R.string.stat_sales))
                    Stat(rating, stringResource(R.string.stat_rating), star = true)
                }
                Spacer(Modifier.height(12.dp))
                SegmentedControl(
                    listOf(
                        stringResource(R.string.tab_active_posts) + " (${active.size})",
                        stringResource(R.string.tab_archived) + " (${archived.size})",
                        stringResource(R.string.favorites) + " (${favs.size})"
                    ),
                    tab, { tab = it }
                )
            }
        }
        if (shown.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) { EmptyState(emptyText) }
        }
        items(shown, key = { it.id }) { a ->
            Box(Modifier.padding(horizontal = 8.dp)) { ArticleCard(a, { onArticle(a.id) }) }
        }
    }
}

@Composable
private fun Stat(value: String, label: String, star: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            if (star) Icon(Icons.Filled.Star, null, tint = Color(0xFFF5B301), modifier = Modifier.size(16.dp))
        }
        Text(label, fontSize = 12.sp, color = Gray)
    }
}

@Composable
fun TransactionsScreen(onBack: () -> Unit, vm: TransactionsViewModel = viewModel()) {
    val list = vm.transactions

    Column(Modifier.fillMaxSize()) {
        AppTopBar(stringResource(R.string.transactions_title), onBack)
        SegmentedControl(
            listOf(
                stringResource(R.string.tab_active),
                stringResource(R.string.tab_sold),
                stringResource(R.string.tab_bought)
            ),
            vm.selectedTab, vm::onTabChange, Modifier.padding(16.dp)
        )
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (list.isEmpty()) item { EmptyState(stringResource(R.string.no_results)) }
            items(list) { TransactionRow(it) }
        }
    }
}

@Composable
private fun TransactionRow(t: Transaction) {
    val (bg, fg) = when (t.status) {
        TxStatus.ON_SALE -> GreenLight to Green
        TxStatus.SOLD -> Color(0xFFFDE2E2) to Color(0xFFC62828)
        TxStatus.BOUGHT -> Color(0xFFE0E9FF) to Color(0xFF1E40AF)
    }
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ArticleImage(t.category, Modifier.size(48.dp).background(GreenLight, RoundedCornerShape(8.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(t.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, maxLines = 1)
                Text(formatPrice(t.price), fontSize = 13.sp)
                Text(t.date, fontSize = 11.sp, color = Gray)
            }
            Tag(stringResource(t.status.label), bg, fg)
        }
    }
}

@Composable
fun NotificationsScreen(onBack: () -> Unit, vm: NotificationsViewModel = viewModel()) {
    val notifications by vm.notifications.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.notifications_title), onBack)
        if (notifications.isEmpty()) {
            EmptyState(stringResource(R.string.no_notifications))
        }
        LazyColumn {
            items(notifications) { n ->
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(n.title, fontWeight = FontWeight.SemiBold)
                    Text(n.body, color = Color(0xFF374151), fontSize = 14.sp)
                    Text(n.time, color = Gray, fontSize = 11.sp)
                }
                HorizontalDivider()
            }
        }
    }
}

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    vm: SettingsViewModel = viewModel()
) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.settings_title), onBack)
        Column(Modifier.padding(16.dp)) {
            Text(stringResource(R.string.language), fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LanguageRow(stringResource(R.string.language_system), vm.language == AppLanguage.SYSTEM) {
                vm.onLanguageChange(AppLanguage.SYSTEM)
            }
            LanguageRow(stringResource(R.string.spanish), vm.language == AppLanguage.SPANISH) {
                vm.onLanguageChange(AppLanguage.SPANISH)
            }
            LanguageRow(stringResource(R.string.english), vm.language == AppLanguage.ENGLISH) {
                vm.onLanguageChange(AppLanguage.ENGLISH)
            }
            Spacer(Modifier.height(24.dp))
            OutlinedButton(
                onClick = {
                    vm.logout()
                    onLogout()
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.logout))
            }
        }
    }
}

@Composable
private fun LanguageRow(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick, colors = RadioButtonDefaults.colors(selectedColor = Green))
        Text(label)
    }
}