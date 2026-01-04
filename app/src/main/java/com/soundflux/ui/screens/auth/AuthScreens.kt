package com.soundflux.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soundflux.ui.screens.auth.AuthMode
import androidx.compose.material.icons.rounded.Warning
import com.soundflux.ui.components.CenteredButtonText
import com.soundflux.ui.components.NeonButton
import com.soundflux.ui.theme.SoundFluxThemeExtras

@Composable
fun LoginRoute(
    onLoginSuccess: () -> Unit,
    onRegisterClick: () -> Unit,
    onForgotPassword: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by viewModel.loginState.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()

    AuthScreenContainer(
        title = "Log in to SoundFlux",
        subtitle = "To continue, log in to SoundFlux.",
        modifier = modifier
    ) {
        AuthModeToggle(
            mode = authMode,
            onModeChange = viewModel::setAuthMode
        )
        Spacer(Modifier.height(16.dp))
        state.message?.let {
            AuthStatusBanner(
                message = it,
                isError = state.isError,
                onDismiss = viewModel::clearMessages
            )
            Spacer(Modifier.height(16.dp))
        }
        AuthTextField(
            value = state.email,
            onValueChange = viewModel::onLoginEmailChanged,
            label = "Email or username",
            leadingIcon = Icons.Rounded.AlternateEmail,
            isError = state.emailError != null,
            supportingText = state.emailError
        )
        Spacer(Modifier.height(16.dp))
        PasswordField(
            value = state.password,
            onValueChange = viewModel::onLoginPasswordChanged,
            label = "Password",
            isError = state.passwordError != null,
            supportingText = state.passwordError
        )
        Spacer(Modifier.height(8.dp))
        // Forgot password link - right aligned
        Box(modifier = Modifier.fillMaxWidth()) {
            TextButton(
                onClick = onForgotPassword,
                modifier = Modifier.align(Alignment.CenterEnd)
            ) {
                CenteredButtonText(
                    text = "Forgot password?",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        Spacer(Modifier.height(32.dp))
        NeonButton(
            text = if (state.isLoading) "Authenticating…" else "Log In",
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            viewModel.login(onLoginSuccess)
        }
        Spacer(Modifier.height(16.dp))
        // Divider with "OR" text
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.1f)
            )
            Text(
                text = "OR",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.1f)
            )
        }
        Spacer(Modifier.height(16.dp))
        TextButton(
            onClick = onRegisterClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            CenteredButtonText(
                text = "Don't have an account? Sign up",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun RegisterRoute(
    onRegisterSuccess: () -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by viewModel.registerState.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()

    AuthScreenContainer(
        title = "Sign up for SoundFlux",
        subtitle = "Sign up with your email address.",
        modifier = modifier
    ) {
        AuthModeToggle(
            mode = authMode,
            onModeChange = viewModel::setAuthMode
        )
        Spacer(Modifier.height(16.dp))
        state.message?.let {
            AuthStatusBanner(
                message = it,
                isError = state.isError,
                onDismiss = viewModel::clearMessages
            )
            Spacer(Modifier.height(16.dp))
        }
        AuthTextField(
            value = state.name,
            onValueChange = viewModel::onRegisterNameChanged,
            label = "Display name",
            leadingIcon = Icons.Rounded.Person,
            isError = state.nameError != null,
            supportingText = state.nameError
        )
        Spacer(Modifier.height(16.dp))
        AuthTextField(
            value = state.email,
            onValueChange = viewModel::onRegisterEmailChanged,
            label = "Email",
            leadingIcon = Icons.Rounded.AlternateEmail,
            isError = state.emailError != null,
            supportingText = state.emailError
        )
        Spacer(Modifier.height(16.dp))
        PasswordField(
            value = state.password,
            onValueChange = viewModel::onRegisterPasswordChanged,
            label = "Password",
            isError = state.passwordError != null,
            supportingText = state.passwordError
        )
        Spacer(Modifier.height(16.dp))
        PasswordField(
            value = state.confirmPassword,
            onValueChange = viewModel::onRegisterConfirmChanged,
            label = "Confirm password",
            isError = state.confirmError != null,
            supportingText = state.confirmError
        )
        Spacer(Modifier.height(24.dp))
        NeonButton(
            text = if (state.isLoading) "Creating…" else "Sign Up",
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            viewModel.register(onRegisterSuccess)
        }
        Spacer(Modifier.height(16.dp))
        // Divider with "OR" text
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.1f)
            )
            Text(
                text = "OR",
                modifier = Modifier.padding(horizontal = 16.dp),
                color = Color.White.copy(alpha = 0.5f),
                style = MaterialTheme.typography.bodySmall
            )
            Divider(
                modifier = Modifier.weight(1f),
                color = Color.White.copy(alpha = 0.1f)
            )
        }
        Spacer(Modifier.height(16.dp))
        TextButton(
            onClick = onBackToLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            CenteredButtonText(
                text = "Already have an account? Log in",
                color = Color.White.copy(alpha = 0.7f),
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun ForgotPasswordRoute(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory)
) {
    val state by viewModel.resetState.collectAsStateWithLifecycle()
    val authMode by viewModel.authMode.collectAsStateWithLifecycle()

    AuthScreenContainer(
        title = "Reset your password",
        subtitle = "Enter your email address and we'll send you a link to reset your password.",
        modifier = modifier
    ) {
        AuthModeToggle(
            mode = authMode,
            onModeChange = viewModel::setAuthMode
        )
        Spacer(Modifier.height(16.dp))
        state.message?.let {
            AuthStatusBanner(
                message = it,
                isError = state.isError,
                onDismiss = viewModel::clearMessages
            )
            Spacer(Modifier.height(16.dp))
        }
        // Back button - left aligned
        TextButton(
            onClick = onBack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Back to login",
                    color = Color.White.copy(alpha = 0.7f),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f, fill = true)
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        AuthTextField(
            value = state.email,
            onValueChange = viewModel::onResetEmailChanged,
            label = "Email",
            leadingIcon = Icons.Rounded.LockReset,
            isError = state.emailError != null,
            supportingText = state.emailError
        )
        Spacer(Modifier.height(24.dp))
        NeonButton(
            text = if (state.isLoading) "Sending…" else "Send reset link",
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            viewModel.sendReset()
        }
    }
}

@Composable
private fun AuthScreenContainer(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = SoundFluxThemeExtras.neon
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.backgroundGradient.first())
            .windowInsetsPadding(WindowInsets.statusBars),
        contentAlignment = Alignment.TopStart
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(32.dp))
            // Title - left aligned like SoundFlux
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            // Subtitle - left aligned
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.7f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp),
                textAlign = TextAlign.Start
            )
            // Form fields directly on background - no card wrapper
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(0.dp),
                content = content
            )
            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector,
    isError: Boolean,
    supportingText: String?
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { 
            Icon(
                imageVector = leadingIcon, 
                contentDescription = null, 
                tint = Color.White.copy(alpha = 0.7f)
            ) 
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        isError = isError,
        supportingText = supportingText?.let { { 
            Text(
                it, 
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            ) 
        } },
        shape = RoundedCornerShape(4.dp), // SoundFlux uses 4dp radius
        textStyle = MaterialTheme.typography.bodyLarge, // Ensure proper text size
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
            errorIndicatorColor = MaterialTheme.colorScheme.error,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            errorTextColor = Color.White,
            focusedLabelColor = Color.White.copy(alpha = 0.7f),
            unfocusedLabelColor = Color.White.copy(alpha = 0.5f),
            errorLabelColor = Color.White.copy(alpha = 0.7f),
            focusedPlaceholderColor = Color.White.copy(alpha = 0.5f),
            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.5f)
        )
    )
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isError: Boolean,
    supportingText: String?
) {
    var visible by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, style = MaterialTheme.typography.bodyMedium) },
        leadingIcon = { 
            Icon(
                imageVector = Icons.Rounded.Key, 
                contentDescription = null, 
                tint = Color.White.copy(alpha = 0.7f)
            ) 
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }
        },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        isError = isError,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        supportingText = supportingText?.let { { 
            Text(
                it, 
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            ) 
        } },
        shape = RoundedCornerShape(4.dp), // SoundFlux uses 4dp radius
        textStyle = MaterialTheme.typography.bodyLarge, // Ensure proper text size
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = MaterialTheme.colorScheme.primary,
            unfocusedIndicatorColor = Color.White.copy(alpha = 0.2f),
            errorIndicatorColor = MaterialTheme.colorScheme.error,
            cursorColor = MaterialTheme.colorScheme.primary,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            errorTextColor = Color.White,
            focusedLabelColor = Color.White.copy(alpha = 0.7f),
            unfocusedLabelColor = Color.White.copy(alpha = 0.5f),
            errorLabelColor = Color.White.copy(alpha = 0.7f),
            focusedPlaceholderColor = Color.White.copy(alpha = 0.5f),
            unfocusedPlaceholderColor = Color.White.copy(alpha = 0.5f)
        )
    )
}

@Composable
private fun AuthModeToggle(
    mode: AuthMode,
    onModeChange: (AuthMode) -> Unit
) {
    val isNetwork = mode == AuthMode.NETWORK
    val headline = if (isNetwork) "Live backend enabled" else "Offline demo mode"
    val body = if (isNetwork) {
        "Talking to Firebase. Make sure Email/Password is enabled in Firebase Console."
    } else {
        "No network required. Data stays local for quick demos. Switch to Live for real accounts."
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White.copy(alpha = 0.05f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isNetwork) Icons.Rounded.Cloud else Icons.Rounded.CloudOff,
                contentDescription = null,
                tint = if (isNetwork) Color(0xFF6FFFE9) else Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(28.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.75f)
                )
            }
            Switch(
                checked = isNetwork,
                onCheckedChange = { checked ->
                    onModeChange(if (checked) AuthMode.NETWORK else AuthMode.OFFLINE)
                },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF00C6FF),
                    uncheckedThumbColor = Color.White,
                    uncheckedTrackColor = Color.White.copy(alpha = 0.3f)
                )
            )
        }
    }
}

@Composable
private fun AuthStatusBanner(
    message: String,
    isError: Boolean,
    onDismiss: () -> Unit
) {
    val icon = if (isError) Icons.Rounded.Warning else Icons.Rounded.CheckCircle
    val tint = if (isError) Color(0xFFFF8A80) else Color(0xFF6FFFE9)
    val background = if (isError) Color(0x33FF1744) else Color(0x3321D399)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = background
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = message,
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Dismiss",
                    tint = Color.White.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun RowWithLink(
    label: String,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    TextButton(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(imageVector = icon, contentDescription = null)
                Spacer(Modifier.width(4.dp))
            }
            HighlightedLinkText(
                text = label,
                modifier = Modifier.weight(1f, fill = true)
            )
        }
    }
}

@Composable
private fun HighlightedLinkText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.7f),
        style = MaterialTheme.typography.bodyMedium,
        modifier = modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}
