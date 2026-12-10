package com.ktt.tracker.ui

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AuthHost(vm: MainViewModel, canCancel: Boolean) {
    var signup by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var pw by remember { mutableStateOf("") }
    var pw2 by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    val error = localError ?: vm.authError

    fun submit() {
        localError = null; vm.authError = null
        when {
            signup && name.isBlank() -> localError = "Enter your name"
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> localError = "Enter a valid email"
            pw.length < 6 -> localError = "Password must be at least 6 characters"
            signup && pw != pw2 -> localError = "Passwords do not match"
            signup -> vm.signup(name, email, pw)
            else -> vm.login(email, pw)
        }
    }

    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Navy, Color(0xFF0F4C5C), Teal)))) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().imePadding().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (canCancel) Row(Modifier.fillMaxWidth()) {
                TextButton(onClick = { vm.addingAccount.value = false }) { Text("Cancel", color = Color.White) }
            } else Spacer(Modifier.height(24.dp))
            Spacer(Modifier.height(12.dp))
            Box(Modifier.size(88.dp).clip(CircleShape).background(Color.White.copy(alpha = .14f)), Alignment.Center) {
                Icon(Icons.Default.LocationOn, null, tint = Amber, modifier = Modifier.size(52.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text("KTT Tracker", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text("Every journey, remembered.", color = Color.White.copy(alpha = .8f), fontSize = 14.sp)
            Spacer(Modifier.height(24.dp))

            Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(8.dp)) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(if (signup) "Create account" else if (canCancel) "Add another account" else "Welcome back", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (signup) OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Full name") }, leadingIcon = { Icon(Icons.Default.Person, null) }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, leadingIcon = { Icon(Icons.Default.Email, null) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(
                        pw, { pw = it }, Modifier.fillMaxWidth(), label = { Text("Password") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = { TextButton(onClick = { showPw = !showPw }) { Text(if (showPw) "Hide" else "Show") } },
                        visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), singleLine = true, shape = RoundedCornerShape(14.dp),
                    )
                    if (signup) OutlinedTextField(pw2, { pw2 = it }, Modifier.fillMaxWidth(), label = { Text("Confirm password") }, leadingIcon = { Icon(Icons.Default.Lock, null) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = RoundedCornerShape(14.dp))
                    error?.let { Text(it, color = Color(0xFFD92D20), fontSize = 13.sp) }
                    Button(onClick = ::submit, Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) {
                        Text(if (signup) "Sign up" else "Log in", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    TextButton(onClick = { signup = !signup; localError = null; vm.authError = null }, Modifier.align(Alignment.CenterHorizontally)) {
                        Text(if (signup) "Already have an account? Log in" else "New here? Create an account")
                    }
                }
            }
            if (!signup) {
                Spacer(Modifier.height(16.dp))
                Column(
                    Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = .14f)).clickable { email = "demo@ktt.com"; pw = "demo123" }.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("Tap to use demo account", color = Amber, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Text("demo@ktt.com / demo123  ·  priya@ktt.com / priya123", color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}
