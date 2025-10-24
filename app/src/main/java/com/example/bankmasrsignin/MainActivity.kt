package com.example.bankmasrsignin

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bankmasrsignin.ui.theme.BankMasrSignInTheme
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BankMasrSignInTheme {
                var currentLocale by remember { mutableStateOf(Locale.getDefault().language) }
                val localizedContext = remember(currentLocale) {
                    updateLocale(this, currentLocale)
                }
                var username by remember { mutableStateOf("") }
                var password by remember { mutableStateOf("") }


                Scaffold(
                    modifier = Modifier.statusBarsPadding()
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding).padding(horizontal = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CompositionLocalProvider(
                            LocalContext provides localizedContext,
                            LocalLayoutDirection provides if (currentLocale == "ar") LayoutDirection.Rtl else LayoutDirection.Ltr
                        ) {
                            Header(
                                currentLocale = currentLocale,
                                onChangeLocale = { newLang ->
                                    currentLocale = newLang
                                }
                            )
                            InputField("username", username, onValueChange = { username = it })
                            InputField("password", password, onValueChange = { password = it })
                            Text(
                                text = stringResource(R.string.forget_password),
                                modifier = Modifier.fillMaxWidth().align(Alignment.Start),
                                fontSize = 10.sp,
                                textDecoration = TextDecoration.Underline
                            )
                            LoginButton(username, password)
                            Help()
                            Divider(
                                color = Color(0XFFE8EAEA),
                                thickness = 2.dp,
                            )
                            Row {
                            ImageService(stringResource(R.string.products), R.drawable.our_products)
                            ImageService(stringResource(R.string.exchange), R.drawable.exchange_rate)
                            ImageService(stringResource(R.string.security), R.drawable.security_tips)
                            ImageService(stringResource(R.string.branch), R.drawable.nearest_branch_or_atm)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun updateLocale(context: Context, languageCode: String): Context {
    val locale = Locale(languageCode)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)
    return context.createConfigurationContext(config)
}

@Composable
fun Header(currentLocale: String, onChangeLocale: (String) -> Unit) {
    val languageText = stringResource(R.string.lan)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth().padding(top = 50.dp)
    ) {
        Image(painter = painterResource(id = R.drawable.bm_icon), contentDescription = "Bank Masr Icon")

        TextButton(
            onClick = {
                val newLang = if (currentLocale == "en") "ar" else "en"
                onChangeLocale(newLang)
            },
            colors = ButtonDefaults.textButtonColors(
                contentColor = colorResource(id = R.color.primary)
            )) {
            Text(languageText, fontWeight = FontWeight.Bold)
        }
    }
}
@Composable
fun LoginButton(username: String, password: String){
    val loginText = stringResource(R.string.login)
    var isEnabled = true
    if(username.isEmpty() || password.isEmpty()) isEnabled = false
    TextButton(
        onClick = {},
        enabled = isEnabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(7.dp),
        colors = ButtonDefaults.textButtonColors(contentColor = Color.White, containerColor = colorResource(id = R.color.primary), disabledContentColor = Color.White,disabledContainerColor = Color(0xFFEFD0D4))) {
        Text(loginText)
    }
}

@Composable
fun InputField(
    type: String = "username",
    value: String,
    onValueChange: (String) -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }

    val placeholder = if (type == "username")
        stringResource(R.string.username_text)
    else
        stringResource(R.string.password_text)

    val label = if (type == "username")
        stringResource(R.string.username)
    else
        stringResource(R.string.password)

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = colorResource(id = R.color.primary),
            unfocusedBorderColor = Color(0xFF747777),
            focusedLabelColor = Color.Black
        ),
        modifier = Modifier.fillMaxWidth(),
        visualTransformation = if (type == "password" && !passwordVisible)
            PasswordVisualTransformation()
        else
            VisualTransformation.None,
        trailingIcon = {
            if (type == "password") {
                val image = if (passwordVisible)
                    painterResource(id = R.drawable.visible)
                else
                    painterResource(id = R.drawable.hide)

                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        painter = image,
                        modifier = Modifier.size(24.dp),
                        contentDescription = "eye icon"
                    )
                }
            }
        }
    )
}

@Composable
fun Help(){
    val helpText = stringResource(R.string.help)
    val callText = stringResource(R.string.callus)
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "$helpText ",
            fontSize = 10.sp
        )

        Text(
            text = callText,
            color = colorResource(R.color.primary),
            textDecoration = TextDecoration.Underline,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            modifier = Modifier.clickable {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)

            }
        )
    }

}

@Composable
fun ImageService(serviceText: String, image: Int) {
    Column(
        modifier = Modifier.padding(horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = image),
            contentDescription = serviceText,
            modifier = Modifier
                .size(65.dp)
                .padding(4.dp)
        )
        Text(
            text = serviceText,
            fontSize = 11.sp,
            fontWeight = FontWeight.W400,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Black
        )
    }
}
