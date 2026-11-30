package com.gideongeny.scrollable.ui.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.gideongeny.scrollable.data.local.UserPreferences
import com.gideongeny.scrollable.ui.auth.AuthViewModel
import com.gideongeny.scrollable.ui.theme.DarkBackground
import com.gideongeny.scrollable.ui.theme.PrimaryGradientEnd
import com.gideongeny.scrollable.ui.theme.PrimaryGradientStart
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    userPreferences: UserPreferences,
    onBack: () -> Unit,
    onNavigateToLogin: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val currentTheme by userPreferences.themeMode.collectAsState(initial = "auto")
    val dynamicColorEnabled by userPreferences.dynamicColor.collectAsState(initial = true)
    val user by authViewModel.user.collectAsState()
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        TopAppBar(
            title = {
                Text(
                    "Settings",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
            },
            navigationIcon = {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = DarkBackground,
                titleContentColor = Color.White,
                navigationIconContentColor = Color.White
            )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Appearance ────────────────────────────────────
            SectionLabel("Appearance")
            SettingsCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Theme Mode",
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeModeButton(
                            label = "Auto",
                            icon = { Icon(Icons.Default.SettingsBrightness, null) },
                            selected = currentTheme == "auto",
                            onClick = { scope.launch { userPreferences.setThemeMode("auto") } },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeButton(
                            label = "Light",
                            icon = { Icon(Icons.Default.LightMode, null) },
                            selected = currentTheme == "light",
                            onClick = { scope.launch { userPreferences.setThemeMode("light") } },
                            modifier = Modifier.weight(1f)
                        )
                        ThemeModeButton(
                            label = "Dark",
                            icon = { Icon(Icons.Default.DarkMode, null) },
                            selected = currentTheme == "dark",
                            onClick = { scope.launch { userPreferences.setThemeMode("dark") } },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                                Text(
                                    "Dynamic Theming",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = Color.White
                                )
                                Text(
                                    "Match accent colors to your wallpaper",
                                    color = Color.White.copy(alpha = 0.5f),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Switch(
                                checked = dynamicColorEnabled,
                                onCheckedChange = { enabled ->
                                    scope.launch { userPreferences.setDynamicColor(enabled) }
                                },
                                colors = SwitchDefaults.colors(
                                    checkedTrackColor = PrimaryGradientStart
                                )
                            )
                        }
                    }
                }
            }

            // ── Account ───────────────────────────────────────
            SectionLabel("Account")
            SettingsCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (user == null || user?.isAnonymous == true) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountCircle, null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Not signed in", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text("Sign in to sync your library", color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = {
                                authViewModel.signOut()
                                onNavigateToLogin()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGradientStart),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Sign In")
                        }
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.AccountCircle, null, tint = PrimaryGradientEnd, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(user?.displayName ?: "User", color = Color.White, fontWeight = FontWeight.SemiBold)
                                Text(user?.email ?: "", color = Color.White.copy(alpha = 0.6f), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        Button(
                            onClick = { authViewModel.signOut() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB71C1C)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Log Out")
                        }
                    }
                }
            }

            // ── Permissions & Privacy (expandable) ────────────
            SectionLabel("Permissions & Privacy")
            ExpandableSettingsCard(
                title = "Permissions & Privacy",
                icon = Icons.Default.Security,
                summary = "Why the app needs certain permissions"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    PermissionRow(
                        icon = Icons.Default.Wifi,
                        name = "Internet",
                        description = "Required to fetch the latest breaking news articles, images, and live updates from our global network of RSS feeds and news APIs."
                    )
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    PermissionRow(
                        icon = Icons.Default.Notifications,
                        name = "Notifications",
                        description = "Used to send you up to 10 breaking news alerts per day. You can manage or disable this in your device's notification settings at any time."
                    )
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    PermissionRow(
                        icon = Icons.Default.PlayCircle,
                        name = "Foreground Service",
                        description = "Allows audio article snippets and radio to continue playing when you switch to another app. Your media controls will appear in the notification bar."
                    )
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    PermissionRow(
                        icon = Icons.Default.Lock,
                        name = "Privacy Policy",
                        description = "VividNews does not sell your data. Anonymous analytics may be collected to improve app performance. Your reading history is stored locally on your device only."
                    )
                }
            }

            // ── About (expandable) ────────────────────────────
            SectionLabel("About")
            ExpandableSettingsCard(
                title = "About VividNews",
                icon = Icons.Default.Info,
                summary = "Version 4.1 — Built with ❤️ in Kenya"
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    AboutRow(label = "App Name", value = "VividNews")
                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "Version", value = "4.1 (Build 26)")
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "Developer", value = "Gideon Geng")
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "Platform", value = "Android (Jetpack Compose)")
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "News Sources", value = "Reuters, BBC, Al Jazeera, The Guardian, NPR, CNN, Nation Africa, The Star Kenya & more")
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "Description", value = "The fastest, most beautiful news reader in the world. VividNews delivers breaking local and international news, live TV streams, sports, and radio — all in one elegant app.")
                    Divider(color = Color.White.copy(alpha = 0.08f))
                    AboutRow(label = "Contact", value = "support@vividnews.app")
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────
// Reusable components
// ─────────────────────────────────────────────────────────

@Composable
private fun SectionLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = PrimaryGradientEnd
    )
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.03f))
                )
            )
            .padding(16.dp)
    ) {
        content()
    }
}

@Composable
private fun ExpandableSettingsCard(
    title: String,
    icon: ImageVector,
    summary: String,
    content: @Composable () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(if (expanded) 180f else 0f, label = "chevron")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.03f))
                )
            )
    ) {
        // Header row — always visible
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Icon(icon, contentDescription = null, tint = PrimaryGradientEnd, modifier = Modifier.size(22.dp))
                Column {
                    Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                    Text(summary, color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall)
                }
            }
            Icon(
                Icons.Default.KeyboardArrowDown,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.rotate(rotation)
            )
        }

        // Expandable body
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) {
                Divider(color = Color.White.copy(alpha = 0.1f), modifier = Modifier.padding(bottom = 12.dp))
                content()
            }
        }
    }
}

@Composable
private fun PermissionRow(icon: ImageVector, name: String, description: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(icon, contentDescription = null, tint = PrimaryGradientStart, modifier = Modifier.size(20.dp).padding(top = 2.dp))
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium)
            Text(description, color = Color.White.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.White.copy(alpha = 0.5f), style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.4f))
        Text(value, color = Color.White, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(0.6f))
    }
}

@Composable
private fun ThemeModeButton(
    label: String,
    icon: @Composable () -> Unit,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = if (selected)
        Brush.linearGradient(listOf(PrimaryGradientStart, PrimaryGradientEnd))
    else
        Brush.linearGradient(listOf(Color.White.copy(alpha = 0.07f), Color.White.copy(alpha = 0.07f)))

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable { onClick() }
            .padding(vertical = 12.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            CompositionLocalProvider(LocalContentColor provides Color.White) {
                icon()
            }
            Text(
                label,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
            )
        }
    }
}
