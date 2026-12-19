package com.orionst.homebookkeeper.feature.auth.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.orionst.homebookkeeper.feature.auth.resources.Res
import com.orionst.homebookkeeper.feature.auth.resources.hide_password
import com.orionst.homebookkeeper.feature.auth.resources.show_password
import com.orionst.homebookkeeper.feature.auth.resources.signin
import com.orionst.homebookkeeper.feature.auth.resources.signup
import com.orionst.homebookkeeper.ui.messages.resources.Res as MessagesRes
import com.orionst.homebookkeeper.ui.messages.resources.email
import com.orionst.homebookkeeper.ui.messages.resources.local_note
import com.orionst.homebookkeeper.ui.messages.resources.password
import com.orionst.homebookkeeper.ui.messages.resources.reset
import org.jetbrains.compose.resources.stringResource

@Composable
fun SignInForm(
    busy: Boolean,
    onSignIn: (String, String) -> Unit,
    onRegister: (String, String) -> Unit,
    onResetPassword: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }
    var password by remember {
        mutableStateOf("")
    }

    var passwordVisible by remember {
        mutableStateOf(false)
    }
    val focusManager = LocalFocusManager.current
    val canSignIn = !busy && email.isNotBlank() && password.isNotEmpty()

    fun submit() {
        if (canSignIn) {
            passwordVisible = false
            focusManager.clearFocus()
            onSignIn(email.trim(), password)
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(stringResource(MessagesRes.string.local_note))
        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            readOnly = busy,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
            ),
            keyboardActions = KeyboardActions(
                onNext = {
                    focusManager.moveFocus(FocusDirection.Next)
                },
            ),
            label = {
                Text(stringResource(MessagesRes.string.email))
            },
        )
        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            readOnly = busy,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(
                onDone = {
                    submit()
                },
            ),
            visualTransformation = if (passwordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                IconButton(
                    onClick = {
                        passwordVisible = !passwordVisible
                    },
                ) {
                    Icon(
                        imageVector = if (passwordVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = stringResource(
                            if (passwordVisible) {
                                Res.string.hide_password
                            } else {
                                Res.string.show_password
                            }
                        ),
                    )
                }
            },
            label = {
                Text(stringResource(MessagesRes.string.password))
            },
        )
        Button(
            onClick = ::submit,
            enabled = canSignIn,
        ) {
            Text(stringResource(Res.string.signin))
        }
        OutlinedButton(
            onClick = {
                passwordVisible = false
                focusManager.clearFocus()
                onRegister(email.trim(), password)
            },
            enabled = canSignIn,
        ) {
            Text(stringResource(Res.string.signup))
        }
        TextButton(
            onClick = {
                passwordVisible = false
                focusManager.clearFocus()
                onResetPassword(email.trim())
            },
            enabled = !busy && email.isNotBlank(),
        ) {
            Text(stringResource(MessagesRes.string.reset))
        }
    }
}
