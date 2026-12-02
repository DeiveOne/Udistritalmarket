package com.udistrital.market.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.udistrital.market.R
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.model.ItemCondition
import com.udistrital.market.ui.components.*
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.ui.theme.GreenLight
import com.udistrital.market.viewmodel.PublishViewModel

/** FORMULARIO 2: Publicar artículo. */
@Composable
fun PublishScreen(onPublished: () -> Unit, vm: PublishViewModel = viewModel()) {
    val context = LocalContext.current
    val okMsg = stringResource(R.string.published_ok)
    val categories = ItemCategory.entries.map { stringResource(it.label) }
    val deals = DealType.entries.map { stringResource(it.label) }
    val conditions = ItemCondition.entries.map { stringResource(it.label) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        vm.onImageSelected(context, uri)
    }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.publish_title))
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(stringResource(R.string.photos), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GreenLight)
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center
                ) {
                    if (vm.imageUri != null) {
                        AsyncImage(
                            model = vm.imageUri,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Filled.CameraAlt, null, tint = Green)
                            Text(stringResource(R.string.add), fontSize = 11.sp, color = Green)
                        }
                    }
                }
                repeat(2) {
                    Box(Modifier.size(72.dp).background(Color(0xFFEFF1F3), RoundedCornerShape(12.dp)))
                }
            }

            OutlinedTextField(
                value = vm.title, onValueChange = vm::onTitleChange,
                label = { Text(stringResource(R.string.listing_title)) },
                isError = vm.titleError != null,
                supportingText = fieldError(vm.titleError),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            Dropdown(stringResource(R.string.category), categories, vm.categoryIndex, vm::onCategoryChange)

            Text(stringResource(R.string.deal_type), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            SegmentedControl(deals, vm.dealType.ordinal, { vm.onDealTypeChange(DealType.entries[it]) })

            Text(stringResource(R.string.item_condition), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            SegmentedControl(conditions, vm.condition.ordinal, { vm.onConditionChange(ItemCondition.entries[it]) })

            if (vm.needsPrice) {
                OutlinedTextField(
                    value = vm.price, onValueChange = vm::onPriceChange,
                    label = { Text(stringResource(R.string.price)) },
                    prefix = { Text("$ ") },
                    isError = vm.priceError != null,
                    supportingText = fieldError(vm.priceError),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            OutlinedTextField(
                value = vm.description, onValueChange = vm::onDescriptionChange,
                label = { Text(stringResource(R.string.description)) },
                isError = vm.descriptionError != null,
                supportingText = fieldError(vm.descriptionError),
                minLines = 3, modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Dropdown(
                    stringResource(R.string.faculty), vm.faculties, vm.facultyIndex,
                    vm::onFacultyChange, Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = vm.subject, onValueChange = vm::onSubjectChange,
                    label = { Text(stringResource(R.string.subject)) },
                    singleLine = true, modifier = Modifier.weight(1f)
                )
            }
            vm.generalError?.let { FormErrorText(stringResource(it)) }
        }
        HorizontalDivider()
        SubmitButton(
            text = stringResource(R.string.publish_button),
            loading = vm.isLoading,
            modifier = Modifier.padding(12.dp)
        ) {
            vm.publish(conditions[vm.condition.ordinal]) {
                Toast.makeText(context, okMsg, Toast.LENGTH_SHORT).show()
                onPublished()
            }
        }
    }
}