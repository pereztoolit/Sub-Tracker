package com.example.trackifyv1.ui.theme.screens.register

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.trackifyv1.models.AuthViewModel
import com.example.trackifyv1.navigation.ROUTE_LOGIN

private val Cyan400    = Color(0xFF00C2D1)
private val Navy900    = Color(0xFF060D1F)
private val Navy800    = Color(0xFF0B1630)
private val Electric   = Color(0xFF1A73E8)
private val CardDark   = Color(0xFF111827)
private val MutedBlue  = Color(0xFF6B7A99)
private val BorderBlue = Color(0xFF1E2F55)

@Composable
fun RegisterScreen(navController: NavController) {
    val context: Context = LocalContext.current
    val viewModel: AuthViewModel = viewModel()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmpassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor      = Cyan400,
        unfocusedBorderColor    = BorderBlue,
        focusedTextColor        = Color.White,
        unfocusedTextColor      = Color.White,
        focusedContainerColor   = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        cursorColor             = Cyan400,
        focusedLabelColor       = Cyan400,
        unfocusedLabelColor     = MutedBlue
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Navy900, Navy800, Navy900)))
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(78.dp)
                .background(
                    Brush.linearGradient(listOf(Electric, Cyan400)),
                    RoundedCornerShape(20.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CreditCard, null, tint = Color.White, modifier = Modifier.size(36.dp))
        }

        Spacer(Modifier.height(16.dp))

        Text("SubTrack", fontSize = 26.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace, color = Color.White)

        Spacer(Modifier.height(4.dp))

        Text("Create your account", fontSize = 14.sp, color = MutedBlue, fontFamily = FontFamily.Monospace)

        Spacer(Modifier.height(28.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardDark.copy(alpha = 0.9f), RoundedCornerShape(14.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text("Personal Details", color = Cyan400, fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace, fontSize = 13.sp)

            OutlinedTextField(value = name, onValueChange = { name = it },
                label = { Text("Full Name") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = fieldColors)

            OutlinedTextField(value = email, onValueChange = { email = it },
                label = { Text("Email Address") }, singleLine = true,
                modifier = Modifier.fillMaxWidth(), colors = fieldColors)

            OutlinedTextField(value = password, onValueChange = { password = it },
                label = { Text("Password") }, singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = Cyan400)
                    }
                },
                modifier = Modifier.fillMaxWidth(), colors = fieldColors)

            OutlinedTextField(value = confirmpassword, onValueChange = { confirmpassword = it },
                label = { Text("Confirm Password") }, singleLine = true,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            null, tint = Cyan400)
                    }
                },
                modifier = Modifier.fillMaxWidth(), colors = fieldColors)
        }

        Spacer(Modifier.height(20.dp))

        Button(
            onClick = { viewModel.register(name, email, password, confirmpassword, navController, context) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Electric)
        ) {
            Text("Register", color = Color.White, fontSize = 15.sp,
                fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        }

        Spacer(Modifier.height(12.dp))

        OutlinedButton(
            onClick = { navController.navigate(ROUTE_LOGIN) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            border = ButtonDefaults.outlinedButtonBorder,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Navy900, contentColor = Cyan400)
        ) {
            Text("Already have an account? Login", fontFamily = FontFamily.Monospace)
        }

        Spacer(Modifier.height(24.dp))

        Text("© 2026 Perez · SubTrack", fontSize = 11.sp,
            color = BorderBlue, fontFamily = FontFamily.Monospace)
        Spacer(Modifier.height(8.dp))
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun RegisterScreenPreview() {
    RegisterScreen(rememberNavController())
}
