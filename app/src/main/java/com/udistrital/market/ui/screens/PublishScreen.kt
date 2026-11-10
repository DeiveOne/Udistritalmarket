package com.udistrital.market.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.market.R
import com.udistrital.market.data.MockData
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.ui.components.AppTopBar
import com.udistrital.market.ui.components.Dropdown
import com.udistrital.market.ui.components.SegmentedControl
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.ui.theme.GreenLight
import com.udistrital.market.viewmodel.PublishViewModel

@Composable
fun PublishScreen(onPublished: () -> Unit, vm: PublishViewModel = viewModel()) {
    val context = LocalContext.current
    val okMsg = stringResource(R.string.published_ok)
    val categories = ItemCategory.entries.map { stringResource(it.label) }
    val deals = DealType.entries.map { stringResource(it.label) }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.publish_title))
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(stringResource(R.string.photos), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Placeholder: la selección real de fotos se implementa en el siguiente avance.
                Column(
                    Modifier.size(72.dp).background(GreenLight, RoundedCornerShape(12.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.CameraAlt, null, tint = Green)
                    Text(stringResource(R.string.add), fontSize = 11.sp, color = Green)
                }
                repeat(2) {
                    Box(Modifier.size(72.dp).background(Color(0xFFEFF1F3), RoundedCornerShape(12.dp)))
                }
            }

            OutlinedTextField(
                value = vm.title, onValueChange = { vm.title = it; vm.error = false },
                label = { Text(stringResource(R.string.listing_title)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Dropdown(stringResource(R.string.category), categories, vm.categoryIndex, { vm.categoryIndex = it })

            Text(stringResource(R.string.deal_type), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            SegmentedControl(deals, vm.dealType.ordinal, { vm.dealType = DealType.entries[it] })

            if (vm.dealType == DealType.SALE || vm.dealType == DealType.LOAN) {
                OutlinedTextField(
                    value = vm.price, onValueChange = { p -> vm.price = p.filter { it.isDigit() }; vm.error = false },
                    label = { Text(stringResource(R.string.price)) },
                    prefix = { Text("$ ") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = vm.description, onValueChange = { vm.description = it },
                label = { Text(stringResource(R.string.description)) },
                minLines = 3, modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Dropdown(
                    stringResource(R.string.faculty), MockData.faculties, vm.facultyIndex,
                    { vm.facultyIndex = it }, Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vm.subject, onValueChange = { vm.subject = it },
                    label = { Text(stringResource(R.string.subject)) },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            if (vm.error) {
                Text(stringResource(R.string.fill_required), color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
            }
        }
        HorizontalDivider()
        Button(
            onClick = {
                if (vm.publish()) {
                    Toast.makeText(context, okMsg, Toast.LENGTH_SHORT).show()
                    onPublished()
                }
            },
            modifier = Modifier.fillMaxWidth().padding(12.dp).height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text(stringResource(R.string.publish_button), fontWeight = FontWeight.SemiBold) }
    }
}
