package com.mohammed.notes.feature.auth.presentation.signup_screen

import android.widget.Toast
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mohammed.notes.R
import com.mohammed.notes.feature.auth.presentation.AuthScaffold
import com.mohammed.notes.feature.auth.presentation.AuthSwitchRow
import com.mohammed.notes.feature.core.presentation.components.CustomTextField
import com.mohammed.notes.ui.components.InkButton
import com.mohammed.notes.ui.theme.NotesTheme
import com.mohammed.notes.ui.theme.Space
import com.mohammed.notes.ui.theme.staggeredAppear

@Composable
fun SignUpScreen(
    goToLogin: () -> Unit,
    viewModel: SignUpScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.uiAction.collect { action ->
            when (action) {
                is SignUpScreenViewModel.UiAction.OnToastMessage -> Toast.makeText(
                    context,
                    context.getString(action.messageRes),
                    Toast.LENGTH_SHORT
                ).show()

                SignUpScreenViewModel.UiAction.GoToLoginScreen -> goToLogin()
            }
        }
    }

    SignUpContent(
        state = state,
        onAction = viewModel::onAction,
        onBackToLogin = goToLogin
    )
}

@Composable
fun SignUpContent(
    state: SignUpScreenState,
    onAction: (SignUpScreenAction) -> Unit,
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val emailFocusRequester = remember { FocusRequester() }
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val canSubmit = state.username.isNotBlank() &&
        state.email.isNotBlank() &&
        state.password.isNotBlank()

    AuthScaffold(
        title = stringResource(R.string.auth_signup_title),
        subtitle = stringResource(R.string.auth_signup_subtitle),
        onBack = onBackToLogin,
        modifier = modifier
    ) {
        CustomTextField(
            value = state.username,
            onValueChange = { onAction(SignUpScreenAction.OnUsernameChanged(it)) },
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(
                onNext = { emailFocusRequester.requestFocus() }
            ),
            autofillType = ContentType.Username,
            modifier = Modifier.staggeredAppear(1)
        )
        Spacer(Modifier.height(Space.md))
        CustomTextField(
            value = state.email,
            onValueChange = { onAction(SignUpScreenAction.OnEmailChanged(it)) },
            label = stringResource(R.string.auth_email),
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(
                onNext = { passwordFocusRequester.requestFocus() }
            ),
            autofillType = ContentType.EmailAddress,
            modifier = Modifier
                .staggeredAppear(2)
                .focusRequester(emailFocusRequester)
        )
        Spacer(Modifier.height(Space.md))
        CustomTextField(
            value = state.password,
            onValueChange = { onAction(SignUpScreenAction.OnPasswordChanged(it)) },
            label = stringResource(R.string.auth_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    if (canSubmit) onAction(SignUpScreenAction.OnSignUpClicked)
                }
            ),
            autofillType = ContentType.NewPassword,
            isPassword = true,
            modifier = Modifier
                .staggeredAppear(3)
                .focusRequester(passwordFocusRequester)
        )
        Spacer(Modifier.height(Space.xl))
        InkButton(
            onClick = { onAction(SignUpScreenAction.OnSignUpClicked) },
            enabled = canSubmit,
            modifier = Modifier.staggeredAppear(4)
        ) {
            Text(
                text = stringResource(R.string.auth_signup_action),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.height(Space.md))
        AuthSwitchRow(
            prompt = stringResource(R.string.auth_have_account),
            action = stringResource(R.string.auth_login_action),
            onClick = onBackToLogin,
            modifier = Modifier.staggeredAppear(5)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun SignUpContentPreview() {
    NotesTheme(darkTheme = false) {
        SignUpContent(
            state = SignUpScreenState(
                username = "new_reader",
                email = "reader@example.com",
                password = "secret"
            ),
            onAction = {},
            onBackToLogin = {}
        )
    }
}
