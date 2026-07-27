package com.gideongeny.scrollable.ui.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gideongeny.scrollable.ui.theme.PrimaryGradientEnd
import com.gideongeny.scrollable.ui.theme.SurfaceColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ContactUsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val emailAddress = "gideongeng@gmail.com"
    val facebookPage = "https://www.facebook.com/gideo.cheruiyot.2025"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("About VividNews", color = Color.White, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceColor)
            )
        },
        containerColor = Color.Black
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // ── Section 1: About ──────────────────────────────────────────
            SectionTitle("About VividNews")
            SectionBody(
                "VividNews is a comprehensive real-time news and media platform designed to keep " +
                "you informed about events happening around the world. From breaking news to in-depth " +
                "regional coverage across Africa, Asia, Europe, the Americas, and Oceania, VividNews " +
                "delivers the stories that matter to you — wherever you are."
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 2: Our Mission ────────────────────────────────────
            SectionTitle("Our Mission")
            SectionBody(
                "We believe that access to reliable, diverse, and timely news is a fundamental right. " +
                "VividNews is built on the principle that everyone, regardless of their location, " +
                "deserves to stay informed about local and global events. Our platform prioritises " +
                "African and Kenyan news coverage alongside international perspectives, ensuring " +
                "that voices from all corners of the world are represented and heard."
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 3: Content & Sources ─────────────────────────────
            SectionTitle("Content & News Sources")
            SectionBody(
                "All news content on VividNews is sourced from reputable international and regional " +
                "news organisations. We partner with established broadcasters across Africa, Europe, " +
                "Asia, and the Americas to ensure accuracy, diversity, and editorial independence. " +
                "Live television channels and radio streams are curated to reflect the full spectrum " +
                "of global reporting, with a particular focus on African and Kenyan news coverage."
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 4: Privacy ────────────────────────────────────────
            SectionTitle("Privacy & Data")
            SectionBody(
                "VividNews does not collect, store, or sell any personally identifiable information. " +
                "The app uses standard analytics to understand how content is consumed in aggregate, " +
                "allowing us to continually improve the user experience. No account registration is " +
                "required to use VividNews. Your reading history stays on your device."
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 5: Contact (email & FB hidden in text) ────────────
            SectionTitle("Get in Touch")

            val contactText = buildAnnotatedString {
                append(
                    "We value your feedback and are continuously working to improve VividNews. " +
                    "If you have questions, encounter any issues, or wish to share suggestions " +
                    "about our editorial coverage, our team would love to hear from you. " +
                    "You are welcome to reach our editorial team directly at "
                )
                pushStringAnnotation(tag = "EMAIL", annotation = "mailto:$emailAddress")
                withStyle(
                    SpanStyle(
                        color = PrimaryGradientEnd,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium
                    )
                ) {
                    append("gideongeng@gmail.com")
                }
                pop()
                append(
                    ". For updates on new features, channel additions, and community news, you can " +
                    "also find us and connect with our growing community of readers online. Follow our " +
                    "updates and community page "
                )
                pushStringAnnotation(tag = "LINK", annotation = facebookPage)
                withStyle(
                    SpanStyle(
                        color = PrimaryGradientEnd,
                        textDecoration = TextDecoration.Underline,
                        fontWeight = FontWeight.Medium
                    )
                ) {
                    append("here")
                }
                pop()
                append(
                    ". We typically respond to inquiries within 24–48 hours on business days. " +
                    "Thank you for being part of the VividNews community."
                )
            }

            ClickableAnnotatedText(
                annotatedString = contactText,
                onEmailClick = {
                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                        data = Uri.parse("mailto:$emailAddress")
                    }
                    try { context.startActivity(intent) } catch (_: Exception) {}
                },
                onLinkClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(facebookPage))
                    try { context.startActivity(intent) } catch (_: Exception) {}
                }
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 6: Advertising ────────────────────────────────────
            SectionTitle("Advertising")
            SectionBody(
                "VividNews is a free application supported by advertising. We use Google AdMob " +
                "to serve contextual advertisements. Ads are clearly demarcated within the app " +
                "and do not influence our editorial content or channel selection. If you have " +
                "concerns about specific advertisements, please contact us using the details above."
            )

            Spacer(Modifier.height(20.dp))

            // ── Section 7: Version ────────────────────────────────────────
            SectionTitle("App Information")
            SectionBody("VividNews · Version 1.6 · © 2025 Gideon Geng. All rights reserved.")

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        color = PrimaryGradientEnd,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
private fun SectionBody(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        color = Color.LightGray,
        lineHeight = 22.sp
    )
}

@Composable
private fun ClickableAnnotatedText(
    annotatedString: androidx.compose.ui.text.AnnotatedString,
    onEmailClick: () -> Unit,
    onLinkClick: () -> Unit
) {
    androidx.compose.foundation.text.ClickableText(
        text = annotatedString,
        style = androidx.compose.ui.text.TextStyle(
            fontSize = 14.sp,
            color = Color.LightGray,
            lineHeight = 22.sp
        ),
        onClick = { offset ->
            annotatedString.getStringAnnotations("EMAIL", offset, offset)
                .firstOrNull()?.let { onEmailClick() }
            annotatedString.getStringAnnotations("LINK", offset, offset)
                .firstOrNull()?.let { onLinkClick() }
        }
    )
}
