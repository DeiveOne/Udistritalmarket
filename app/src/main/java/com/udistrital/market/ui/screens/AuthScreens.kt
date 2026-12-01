package com.udistrital.market.ui.screens

import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.udistrital.market.R
import com.udistrital.market.ui.components.AppTopBar
import com.udistrital.market.ui.components.Dropdown
import com.udistrital.market.ui.components.FormErrorText
import com.udistrital.market.ui.components.SubmitButton
import com.udistrital.market.ui.components.fieldError
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.viewmodel.ForgotPasswordViewModel
import com.udistrital.market.viewmodel.FormValidators
import com.udistrital.market.viewmodel.LoginViewModel
import com.udistrital.market.viewmodel.RegisterViewModel

@Composable
private fun EmailField(value: String, onChange: (String) -> Unit, @StringRes error: Int?) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(stringResource(R.string.email_label)) },
        leadingIcon = { Icon(Icons.Filled.Email, null) },
        suffix = { if ('@' !in value) Text(FormValidators.DOMAIN, color = Green, fontSize = 13.sp) },
        isError = error != null,
        supportingText = fieldError(error),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit, @StringRes error: Int?) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Filled.Lock, null) },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility, null)
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        isError = error != null,
        supportingText = fieldError(error),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun LoginScreen(
    onLogin: () -> Unit,
    onRegister: () -> Unit,
    onForgot: () -> Unit,
    vm: LoginViewModel = viewModel()
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(72.dp).background(Green, RoundedCornerShape(18.dp)),
            contentAlignment = Alignment.Center
        ) { Icon(Icons.Filled.School, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
        Spacer(Modifier.height(16.dp))
        Text(stringResource(R.string.app_name), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(stringResource(R.string.login_subtitle), color = Gray, fontSize = 14.sp)
        Spacer(Modifier.height(32.dp))

        EmailField(vm.email, vm::onEmailChange, vm.emailError)
        Spacer(Modifier.height(4.dp))
        PasswordField(stringResource(R.string.password_label), vm.password, vm::onPasswordChange, vm.passwordError)

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onForgot) {
                Text(stringResource(R.string.forgot_password), color = Green, fontSize = 13.sp)
            }
        }
        vm.generalError?.let { FormErrorText(stringResource(it)) }
        Spacer(Modifier.height(8.dp))
        SubmitButton(stringResource(R.string.sign_in), vm.isLoading) { vm.submit(onLogin) }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.no_account), color = Gray, fontSize = 14.sp)
            TextButton(onClick = onRegister) {
                Text(stringResource(R.string.create_account), color = Green, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/** FORMULARIO 1: Registro de usuario. */
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onDone: () -> Unit,
    vm: RegisterViewModel = viewModel()
) {
    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.register_title), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = vm.name, onValueChange = vm::onNameChange,
                label = { Text(stringResource(R.string.full_name)) },
                leadingIcon = { Icon(Icons.Filled.Person, null) },
                isError = vm.nameError != null,
                supportingText = fieldError(vm.nameError),
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            EmailField(vm.email, vm::onEmailChange, vm.emailError)
            Dropdown(stringResource(R.string.faculty), vm.faculties, vm.facultyIndex, vm::onFacultyChange)
            PasswordField(stringResource(R.string.password_label), vm.password, vm::onPasswordChange, vm.passwordError)
            PasswordField(stringResource(R.string.confirm_password), vm.confirm, vm::onConfirmChange, vm.confirmError)
            vm.generalError?.let { FormErrorText(stringResource(it)) }
            SubmitButton(stringResource(R.string.create_account), vm.isLoading) { vm.submit(onDone) }
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.have_account), color = Green)
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit, vm: ForgotPasswordViewModel = viewModel()) {
    val context = LocalContext.current
    val sent = stringResource(R.string.reset_email_sent)

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.recover_title), onBack)
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(stringResource(R.string.recover_info), color = Gray)
            EmailField(vm.email, vm::onEmailChange, vm.emailError)
            vm.generalError?.let { FormErrorText(stringResource(it)) }
            SubmitButton(stringResource(R.string.send_link), vm.isLoading) {
                vm.submit {
                    Toast.makeText(context, sent, Toast.LENGTH_LONG).show()
                    onBack()
                }
            }
        }
    }
}