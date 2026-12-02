package com.udistrital.market.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.market.R
import com.udistrital.market.model.ChatMessage
import com.udistrital.market.ui.components.AppTopBar
import com.udistrital.market.ui.components.ArticleImage
import com.udistrital.market.ui.components.Avatar
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.util.formatPrice
import com.udistrital.market.viewmodel.ChatViewModel
import com.udistrital.market.viewmodel.MessagesViewModel

@Composable
fun MessagesScreen(onChat: (String) -> Unit, vm: MessagesViewModel = viewModel()) {
    val chats by vm.chats.collectAsState()

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.messages_title))
        LazyColumn {
            items(chats) { chat ->
                Row(
                    Modifier.fillMaxWidth().clickable { onChat(chat.articleId) }.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Avatar(chat.name, 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(chat.name, fontWeight = FontWeight.SemiBold)
                        Text(chat.lastMessage, color = Gray, fontSize = 13.sp, maxLines = 1)
                    }
                    Text(chat.time, color = Gray, fontSize = 11.sp)
                }
                HorizontalDivider(Modifier.padding(start = 76.dp))
            }
        }
    }
}

@Composable
fun ChatScreen(articleId: String, onBack: () -> Unit, vm: ChatViewModel = viewModel()) {
    val article = vm.article
    val messages by vm.messages.collectAsState()
    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.lastIndex)
    }

    Column(Modifier.fillMaxSize().background(Color(0xFFF5F9F7))) {
        AppTopBar(vm.sellerName, onBack)
        article?.let {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFFEFF1F3)).padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArticleImage(it.category, Modifier.size(36.dp).background(Color.White, RoundedCornerShape(6.dp)), it.imageUrl)
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(it.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    Text(formatPrice(it.price), fontSize = 12.sp, color = Green, fontWeight = FontWeight.Bold)
                }
            }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { MessageBubble(it) }
        }
        Row(
            Modifier.fillMaxWidth().background(Color.White).imePadding().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { /* adjuntar: fuera del alcance */ }) {
                Icon(Icons.Filled.AttachFile, null, tint = Gray)
            }
            OutlinedTextField(
                value = vm.input, onValueChange = { vm.input = it },
                placeholder = { Text(stringResource(R.string.type_message)) },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(6.dp))
            IconButton(
                onClick = vm::send,
                modifier = Modifier.size(44.dp).background(Green, CircleShape)
            ) { Icon(Icons.AutoMirrored.Filled.Send, null, tint = Color.White) }
        }
    }
}

@Composable
private fun MessageBubble(msg: ChatMessage) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.mine) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = if (msg.mine) Color(0xFFDDF6E4) else Color.White,
            border = if (msg.mine) null else BorderStroke(1.dp, Color(0xFFE5E7EB)),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(Modifier.padding(10.dp)) {
                Text(msg.text, fontSize = 14.sp)
                Text(msg.time, fontSize = 10.sp, color = Gray)
            }
        }
    }
}