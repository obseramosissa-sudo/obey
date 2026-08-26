package com.example.ethiospot.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ethiospot.data.model.User
import com.example.ethiospot.data.repository.EthioSpotRepository
import com.example.ethiospot.ui.components.EthioSpotBrandLogo
import com.example.ethiospot.ui.theme.*

enum class AuthTab {
    SIGN_IN,
    SIGN_UP,
    FORGOT_PASSWORD
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    onAuthSuccess: (User) -> Unit,
    onBack: () -> Unit,
    initialTab: AuthTab = AuthTab.SIGN_IN
) {
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(initialTab) }

    // Form inputs
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf("owner") } // "owner" or "user"
    var showPassword by remember { mutableStateOf(false) }

    // State
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    fun handleSignIn() {
        if (email.isBlank() || password.isBlank()) {
            errorMessage = "Please enter both email and password."
            return
        }
        errorMessage = null
        isLoading = true
        val result = EthioSpotRepository.signIn(email, password)
        isLoading = false
        result.fold(
            onSuccess = { user ->
                Toast.makeText(context, "Welcome back, ${user.name}!", Toast.LENGTH_SHORT).show()
                onAuthSuccess(user)
            },
            onFailure = { err ->
                errorMessage = err.message ?: "Sign in failed. Please check credentials."
            }
        )
    }

    fun handleSignUp() {
        if (fullName.isBlank()) {
            errorMessage = "Please enter your full name."
            return
        }
        if (email.isBlank() || !email.contains("@")) {
            errorMessage = "Please enter a valid email address."
            return
        }
        if (password.length < 6) {
            errorMessage = "Password must be at least 6 characters."
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Passwords do not match."
            return
        }

        errorMessage = null
        isLoading = true
        val result = EthioSpotRepository.signUp(fullName, email, password, selectedRole)
        isLoading = false
        result.fold(
            onSuccess = { user ->
                Toast.makeText(context, "Account created successfully! Welcome to EthioSpot.", Toast.LENGTH_SHORT).show()
                onAuthSuccess(user)
            },
            onFailure = { err ->
                errorMessage = err.message ?: "Sign up failed."
            }
        )
    }

    fun handleForgotPassword() {
        if (email.isBlank() || !email.contains("@")) {
            errorMessage = "Please enter your account email address."
            return
        }
        errorMessage = null
        isLoading = true
        val result = EthioSpotRepository.resetPassword(email)
        isLoading = false
        result.fold(
            onSuccess = { msg ->
                successMessage = msg
                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            },
            onFailure = { err ->
                errorMessage = err.message ?: "Failed to send reset email."
            }
        )
    }

    fun handleGoogleLogin() {
        isLoading = true
        val result = EthioSpotRepository.signInWithGoogle()
        isLoading = false
        result.fold(
            onSuccess = { user ->
                Toast.makeText(context, "Signed in with Google as ${user.name}", Toast.LENGTH_SHORT).show()
                onAuthSuccess(user)
            },
            onFailure = { err ->
                errorMessage = err.message ?: "Google sign in failed."
            }
        )
    }

    fun handleQuickDemoLogin(role: String) {
        EthioSpotRepository.switchDemoUser(role)
        val user = EthioSpotRepository.currentUser.value
        if (user != null) {
            Toast.makeText(context, "Logged in as ${user.name} (${user.role.uppercase()})", Toast.LENGTH_SHORT).show()
            onAuthSuccess(user)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (currentTab == AuthTab.SIGN_IN) "Sign In" else if (currentTab == AuthTab.SIGN_UP) "Create Account" else "Reset Password", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(SurfaceLight),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                EthioSpotBrandLogo()
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "One Unified Ethiopian Account",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimaryLight,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Access business management tools, bookmarks, ratings, and verified listings.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondaryLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tab Selector
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (currentTab == AuthTab.SIGN_IN) BrandGreen else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    currentTab = AuthTab.SIGN_IN
                                    errorMessage = null
                                    successMessage = null
                                }
                        ) {
                            Text(
                                text = "Sign In",
                                color = if (currentTab == AuthTab.SIGN_IN) Color.White else TextPrimaryLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (currentTab == AuthTab.SIGN_UP) BrandGreen else Color.Transparent,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    currentTab = AuthTab.SIGN_UP
                                    errorMessage = null
                                    successMessage = null
                                }
                        ) {
                            Text(
                                text = "Sign Up",
                                color = if (currentTab == AuthTab.SIGN_UP) Color.White else TextPrimaryLight,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Error / Success Banners
                AnimatedVisibility(visible = errorMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage ?: "",
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = successMessage != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BrandGreenContainer),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = BrandGreen)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = successMessage ?: "",
                                color = OnBrandGreenContainer,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // Google Login One-Click Button
                OutlinedButton(
                    onClick = { handleGoogleLogin() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("google_login_btn"),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, BorderLight),
                    colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                ) {
                    Icon(
                        Icons.Filled.AccountCircle,
                        contentDescription = null,
                        tint = BrandGoldDark,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "Continue with Google",
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimaryLight,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderLight)
                    Text(
                        "  or with email  ",
                        fontSize = 12.sp,
                        color = TextSecondaryLight
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = BorderLight)
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            if (currentTab == AuthTab.SIGN_UP) {
                item {
                    // Full Name
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it },
                        label = { Text("Full Name") },
                        placeholder = { Text("e.g. Selamawit Bekele") },
                        leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_fullname_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Role Selector: Explorer vs Business Owner
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = "Account Type",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextSecondaryLight
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedRole == "owner") BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    if (selectedRole == "owner") BrandGreen else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedRole = "owner" }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Storefront,
                                            contentDescription = null,
                                            tint = if (selectedRole == "owner") BrandGreen else TextSecondaryLight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Business Owner",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (selectedRole == "owner") BrandGreen else TextPrimaryLight
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Manage listings, products & offers",
                                        fontSize = 10.5.sp,
                                        color = TextSecondaryLight
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selectedRole == "user") BrandGreenContainer else MaterialTheme.colorScheme.surfaceVariant,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.5.dp,
                                    if (selectedRole == "user") BrandGreen else Color.Transparent
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { selectedRole = "user" }
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.Explore,
                                            contentDescription = null,
                                            tint = if (selectedRole == "user") BrandGreen else TextSecondaryLight,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            "Explorer",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = if (selectedRole == "user") BrandGreen else TextPrimaryLight
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "Save places, review & discover",
                                        fontSize = 10.5.sp,
                                        color = TextSecondaryLight
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            item {
                // Email
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("e.g. selam.owner@ethiospot.com") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_email_input"),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                if (currentTab != AuthTab.FORGOT_PASSWORD) {
                    // Password
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        placeholder = { Text("At least 6 characters") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_password_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (currentTab == AuthTab.SIGN_UP) {
                    // Confirm Password
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirm Password") },
                        placeholder = { Text("Re-enter password") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_confirm_password_input"),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (currentTab == AuthTab.SIGN_IN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            currentTab = AuthTab.FORGOT_PASSWORD
                            errorMessage = null
                            successMessage = null
                        }) {
                            Text("Forgot password?", color = BrandGreen, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                // Submit Button
                Button(
                    onClick = {
                        when (currentTab) {
                            AuthTab.SIGN_IN -> handleSignIn()
                            AuthTab.SIGN_UP -> handleSignUp()
                            AuthTab.FORGOT_PASSWORD -> handleForgotPassword()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("auth_submit_btn"),
                    colors = ButtonDefaults.buttonColors(containerColor = BrandGreen),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(
                            text = when (currentTab) {
                                AuthTab.SIGN_IN -> "Sign In to EthioSpot"
                                AuthTab.SIGN_UP -> "Create My Account"
                                AuthTab.FORGOT_PASSWORD -> "Send Reset Instructions"
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }

                if (currentTab == AuthTab.FORGOT_PASSWORD) {
                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(onClick = { currentTab = AuthTab.SIGN_IN }) {
                        Text("Back to Sign In", color = BrandGreen, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // Fast Demo Switcher for convenience and evaluation
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderLight),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = BrandGold, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "Quick Demo Credentials",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                        Text(
                            "One-click login with pre-configured Ethiopian accounts:",
                            fontSize = 11.5.sp,
                            color = TextSecondaryLight,
                            modifier = Modifier.padding(top = 2.dp, bottom = 10.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SuggestionChip(
                                onClick = { handleQuickDemoLogin("owner") },
                                label = { Text("Owner (Selam)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGreen) },
                                modifier = Modifier.weight(1f)
                            )
                            SuggestionChip(
                                onClick = { handleQuickDemoLogin("admin") },
                                label = { Text("Admin (Abebe)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Filled.Shield, contentDescription = null, modifier = Modifier.size(14.dp), tint = BrandGoldDark) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SuggestionChip(
                                onClick = { handleQuickDemoLogin("user") },
                                label = { Text("Explorer (Yohannes)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                icon = { Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = TextSecondaryLight) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}
