package com.udistrital.market.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
import com.udistrital.market.data.MockData
import com.udistrital.market.ui.components.AppTopBar
import com.udistrital.market.ui.components.Dropdown
import com.udistrital.market.ui.theme.Gray
import com.udistrital.market.ui.theme.Green
import com.udistrital.market.viewmodel.LoginViewModel

private const val DOMAIN = "@udistrital.edu.co"

@Composable
private fun EmailField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value, onValueChange = onChange,
        label = { Text(stringResource(R.string.email_label)) },
        leadingIcon = { Icon(Icons.Filled.Email, null) },
        suffix = { Text(DOMAIN, color = Green, fontSize = 13.sp) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PasswordField(label: String, value: String, onChange: (String) -> Unit) {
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
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun ErrorText(text: String) {
    Text(text, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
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

        EmailField(vm.email, vm::onEmailChange)
        Spacer(Modifier.height(12.dp))
        PasswordField(stringResource(R.string.password_label), vm.password, vm::onPasswordChange)

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onForgot) {
                Text(stringResource(R.string.forgot_password), color = Green, fontSize = 13.sp)
            }
        }
        if (vm.error) ErrorText(stringResource(R.string.error_fields))
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { vm.submit(onLogin) },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text(stringResource(R.string.sign_in), fontWeight = FontWeight.SemiBold) }

        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.no_account), color = Gray, fontSize = 14.sp)
            TextButton(onClick = onRegister) {
                Text(stringResource(R.string.create_account), color = Green, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun RegisterScreen(onBack: () -> Unit, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var faculty by remember { mutableIntStateOf(0) }
    var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<Int?>(null) }

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.register_title), onBack)
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = name, onValueChange = { name = it; error = null },
                label = { Text(stringResource(R.string.full_name)) },
                singleLine = true, modifier = Modifier.fillMaxWidth()
            )
            EmailField(email) { email = it.trim(); error = null }
            Dropdown(
                stringResource(R.string.faculty), MockData.faculties, faculty,
                { faculty = it }
            )
            PasswordField(stringResource(R.string.password_label), pass) { pass = it; error = null }
            PasswordField(stringResource(R.string.confirm_password), confirm) { confirm = it; error = null }
            error?.let { ErrorText(stringResource(it)) }
            Button(
                onClick = {
                    error = when {
                        name.isBlank() || email.isBlank() || pass.isBlank() -> R.string.error_fields
                        pass != confirm -> R.string.passwords_mismatch
                        else -> null
                    }
                    if (error == null) onDone() // luego: Firebase Authentication
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text(stringResource(R.string.create_account), fontWeight = FontWeight.SemiBold) }
            TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Text(stringResource(R.string.have_account), color = Green)
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(onBack: () -> Unit) {
    var email by remember { mutableStateOf("") }
    val context = LocalContext.current
    val sent = stringResource(R.string.link_sent)

    Column(Modifier.fillMaxSize().background(Color.White)) {
        AppTopBar(stringResource(R.string.recover_title), onBack)
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(stringResource(R.string.recover_info), color = Gray)
            EmailField(email) { email = it.trim() }
            Button(
                onClick = {
                    Toast.makeText(context, sent, Toast.LENGTH_SHORT).show()
                    onBack()
                },
                enabled = email.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(12.dp)
            ) { Text(stringResource(R.string.send_link), fontWeight = FontWeight.SemiBold) }
        }
    }
}
