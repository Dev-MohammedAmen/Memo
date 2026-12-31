package com.mohammed.notes.feature.auth.presentation.login_screen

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
fun LoginScreen(
    goToSignUp: () -> Unit,
    goToHome: () -> Unit,
    viewModel: LoginScreenViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current

    /**
     * The previous version called `goToHome()` straight from composition when
     * `loggedIn` was true, which mutated navigation state during a layout pass. Keying a
     * `LaunchedEffect` on the flag keeps the same behaviour but runs it as a side effect.
     */
    LaunchedEffect(state.loggedIn) {
        if (state.loggedIn) goToHome()
    }

    LaunchedEffect(Unit) {
        viewModel.uiAction.collect { action ->
            when (action) {
                is LoginScreenViewModel.UiAction.ShowToast -> Toast.makeText(
                    context,
                    context.getString(action.messageRes),
                    Toast.LENGTH_SHORT
                ).show()

                LoginScreenViewModel.UiAction.NavigateToHome -> goToHome()
            }
        }
    }

    LoginContent(
        state = state,
        onAction = viewModel::onAction,
        onSignUp = goToSignUp
    )
}

@Composable
fun LoginContent(
    state: LoginScreenState,
    onAction: (LoginScreenAction) -> Unit,
    onSignUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val passwordFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    val canSubmit = state.username.isNotBlank() && state.password.isNotBlank()

    AuthScaffold(
        title = stringResource(R.string.auth_login_title),
        subtitle = stringResource(R.string.auth_login_subtitle),
        modifier = modifier
    ) {
        CustomTextField(
            value = state.username,
            onValueChange = { onAction(LoginScreenAction.OnUsernameChange(it)) },
            label = stringResource(R.string.auth_username),
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Next,
            keyboardActions = KeyboardActions(
                onNext = { passwordFocusRequester.requestFocus() }
            ),
            autofillType = ContentType.Username,
            modifier = Modifier.staggeredAppear(1)
        )
        Spacer(Modifier.height(Space.md))
        CustomTextField(
            value = state.password,
            onValueChange = { onAction(LoginScreenAction.OnPasswordChange(it)) },
            label = stringResource(R.string.auth_password),
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(
                onDone = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    if (canSubmit) onAction(LoginScreenAction.OnLoginClicked)
                }
            ),
            autofillType = ContentType.Password,
            isPassword = true,
            modifier = Modifier
                .staggeredAppear(2)
                .focusRequester(passwordFocusRequester)
        )
        Spacer(Modifier.height(Space.xl))
        InkButton(
            onClick = { onAction(LoginScreenAction.OnLoginClicked) },
            enabled = canSubmit,
            modifier = Modifier.staggeredAppear(3)
        ) {
            Text(
                text = stringResource(R.string.auth_login_action),
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.height(Space.md))
        AuthSwitchRow(
            prompt = stringResource(R.string.auth_no_account),
            action = stringResource(R.string.auth_signup_action),
            onClick = onSignUp,
            modifier = Modifier.staggeredAppear(4)
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginContentPreview() {
    NotesTheme(darkTheme = false) {
        LoginContent(
            state = LoginScreenState(username = "reader", password = "secret"),
            onAction = {},
            onSignUp = {}
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginContentDarkPreview() {
    NotesTheme(darkTheme = true) {
        LoginContent(
            state = LoginScreenState(),
            onAction = {},
            onSignUp = {}
        )
    }
}
