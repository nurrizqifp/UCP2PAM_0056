package com.example.ternakku.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.BrandMark
import com.example.ternakku.ui.components.Caption
import com.example.ternakku.ui.components.DoubleRule
import com.example.ternakku.ui.components.ErrorNote
import com.example.ternakku.ui.components.InkButton
import com.example.ternakku.ui.components.LedgerField
import com.example.ternakku.ui.components.LineButton
import com.example.ternakku.ui.theme.Ink
import com.example.ternakku.ui.theme.InkSoft
import com.example.ternakku.ui.theme.Paper
import com.example.ternakku.ui.theme.Pasture
import com.example.ternakku.ui.theme.Rule

@Composable
fun LoginScreen(
    onGoToRegister: () -> Unit,
    notice: String? = null,
    viewModel: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPassword by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        AuthHeader(
            title = "Masuk ke katalog ternak.",
            subtitle = "Buka buku catatan kandang untuk memantau isi dan harga ternakmu.",
        )

        Spacer(modifier = Modifier.height(16.dp))
        Image(
            painter = painterResource(id = R.drawable.ic_farm_scene),
            contentDescription = "Ilustrasi kandang TernakKU",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(132.dp)
                .clip(RoundedCornerShape(2.dp))
                .border(1.dp, Rule, RoundedCornerShape(2.dp)),
        )

        if (!notice.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            NoticeNote(message = notice)
        }

        if (!state.serverError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            ErrorNote(message = state.serverError!!)
        }

        Spacer(modifier = Modifier.height(24.dp))
        LedgerField(
            label = "Email",
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "mis. budi@kandang.id",
            error = state.emailError,
            enabled = !state.loading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )

        Spacer(modifier = Modifier.height(18.dp))
        LedgerField(
            label = "Kata sandi",
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "Minimal 8 karakter",
            error = state.passwordError,
            enabled = !state.loading,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                PasswordVisibilityToggle(
                    visible = showPassword,
                    onToggle = { showPassword = !showPassword },
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { viewModel.submit() },
            ),
        )

        Spacer(modifier = Modifier.height(28.dp))
        InkButton(
            text = if (state.loading) "Memeriksa..." else "Masuk",
            onClick = viewModel::submit,
            loading = state.loading,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(28.dp))
        DoubleRule()
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Belum punya buku catatan kandang sendiri?",
            style = MaterialTheme.typography.bodyMedium,
            color = InkSoft,
        )
        Spacer(modifier = Modifier.height(12.dp))
        LineButton(
            text = "Daftar akun baru",
            onClick = onGoToRegister,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    onRegistered: (String) -> Unit,
    viewModel: RegisterViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showPassword by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(state.registered) {
        if (state.registered) {
            viewModel.consumeRegistered()
            onRegistered("Akun dibuat")
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Paper)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
    ) {
        AuthHeader(
            title = "Buat katalog ternak baru.",
            subtitle = "Siapkan akun untuk mulai mencatat sapi, kambing, dan ternak lainnya.",
        )

        if (!state.serverError.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            ErrorNote(message = state.serverError!!)
        }

        Spacer(modifier = Modifier.height(24.dp))
        LedgerField(
            label = "Username",
            value = state.username,
            onValueChange = viewModel::onUsernameChange,
            placeholder = "mis. pakbudi (tanpa spasi)",
            error = state.usernameError,
            enabled = !state.loading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                imeAction = ImeAction.Next,
            ),
        )

        Spacer(modifier = Modifier.height(18.dp))
        LedgerField(
            label = "Email",
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            placeholder = "mis. budi@kandang.id",
            error = state.emailError,
            enabled = !state.loading,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
        )

        Spacer(modifier = Modifier.height(18.dp))
        LedgerField(
            label = "Kata sandi",
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            placeholder = "Minimal 8 karakter",
            error = state.passwordError,
            enabled = !state.loading,
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                PasswordVisibilityToggle(
                    visible = showPassword,
                    onToggle = { showPassword = !showPassword },
                )
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = { viewModel.submit() },
            ),
        )

        Spacer(modifier = Modifier.height(28.dp))
        InkButton(
            text = if (state.loading) "Mendaftarkan..." else "Daftar",
            onClick = viewModel::submit,
            loading = state.loading,
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(28.dp))
        DoubleRule()
        Spacer(modifier = Modifier.height(16.dp))
        LineButton(
            text = "Sudah punya akun? Masuk",
            onClick = onBackToLogin,
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
private fun AuthHeader(
    title: String,
    subtitle: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        BrandMark(size = 28.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Caption(text = "TernakKU · Katalog Ternak")
    }
    Spacer(modifier = Modifier.height(10.dp))
    DoubleRule()
    Spacer(modifier = Modifier.height(20.dp))
    Text(
        text = title,
        style = MaterialTheme.typography.displaySmall,
        color = Ink,
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(
        text = subtitle,
        style = MaterialTheme.typography.bodyMedium,
        color = InkSoft,
    )
}

@Composable
private fun NoticeNote(
    message: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(2.dp))
            .background(Pasture.copy(alpha = 0.08f)),
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(Pasture),
        )
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = Pasture,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
        )
    }
}

@Composable
private fun PasswordVisibilityToggle(
    visible: Boolean,
    onToggle: () -> Unit,
) {
    Caption(
        text = if (visible) "tutup" else "lihat",
        color = Pasture,
        modifier = Modifier
            .clip(RoundedCornerShape(2.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 4.dp, vertical = 2.dp),
    )
}
