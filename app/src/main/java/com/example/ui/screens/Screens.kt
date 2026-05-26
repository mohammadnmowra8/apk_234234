package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.model.AdminUser
import com.example.model.FileItem
import com.example.model.NewsItem
import com.example.model.SocialLinkItem
import com.example.repository.RepositoryProvider
import com.example.ui.theme.*
import com.example.util.Language
import com.example.util.LanguageManager
import com.example.viewmodel.*

// Helper to safely navigate web content
fun openUrl(context: Context, url: String) {
    if (url.isBlank()) {
        Toast.makeText(context, "الرابط غير متوفر / URL not available", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        context.startActivity(intent)
    } catch (e: Exception) {
        Toast.makeText(context, "خطأ فتح الرابط / Unable to open URL", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun WarningBanner() {
    if (!RepositoryProvider.isFirebaseAvailable) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0x22FF7A1A)),
            border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Warning",
                    tint = PrimaryOrange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "محاكاة قاعدة البيانات نشطة لمشاهدة التطبيق دون إعداد Firebase.",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Local simulation fallback active. Read/Write works completely in preview.",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------
// Navigation Bar & Top Header
// ---------------------------------------------------------
@Composable
fun AppHeader(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    currentUser: AdminUser?,
    onLanguageToggle: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isAr = LanguageManager.isAr

    Surface(
        color = CardBackground,
        border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(bottom = 4.dp)) {
            // Top branding row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Shimmer header branding
                Text(
                    text = "MohCode",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 26.sp,
                    color = PrimaryOrange,
                    modifier = Modifier.clickable { onNavigate("home") }
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Language switcher button
                    Button(
                        onClick = onLanguageToggle,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1C1C1C)),
                        border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.padding(end = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Language,
                            contentDescription = "Language",
                            tint = PrimaryOrange,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAr) "English" else "العربية",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Admin logout / login indicators
                    if (currentUser != null) {
                        IconButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .background(Color(0xFF2C1414), CircleShape)
                                .size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = Color.Red,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = { onNavigate("login") },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            modifier = Modifier.testTag("login_header_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Login,
                                contentDescription = "Login",
                                tint = Color.Black,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = LanguageManager.select("Login", "دخول"),
                                color = Color.Black,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Custom Subheader horizontal Navigation Bars for compact mobile viewports
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isHomeActive = currentRoute == "home"
                val isNewsActive = currentRoute == "news" || currentRoute.startsWith("news_detail")
                val isDashActive = currentRoute == "dashboard"

                // Navigation Tabs
                NavTabButton(
                    label = LanguageManager.select("Home", "الرئيسية"),
                    isActive = isHomeActive,
                    onClick = { onNavigate("home") },
                    icon = Icons.Default.Home,
                    modifier = Modifier.weight(1f)
                )

                NavTabButton(
                    label = LanguageManager.select("Latest News", "الأخبار"),
                    isActive = isNewsActive,
                    onClick = { onNavigate("news") },
                    icon = Icons.Default.Article,
                    modifier = Modifier.weight(1f)
                )

                if (currentUser != null && currentUser.role == "admin") {
                    NavTabButton(
                        label = LanguageManager.select("Dashboard", "الإدارة"),
                        isActive = isDashActive,
                        onClick = { onNavigate("dashboard") },
                        icon = Icons.Default.Dashboard,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun NavTabButton(
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) Color(0xFF26190F) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isActive) PrimaryOrange else Color.Transparent,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (isActive) PrimaryOrange else TextSecondary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = if (isActive) Color.White else TextSecondary,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ---------------------------------------------------------
// Footer Component
// ---------------------------------------------------------
@Composable
fun AppFooter(
    socialLinks: List<SocialLinkItem>,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(CardBackground)
            .border(BorderStroke(1.dp, Color(0xFF1A1A1A)))
            .padding(vertical = 24.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Platform links
        Text(
            text = LanguageManager.select("Connect with us", "تواصل معنا"),
            fontSize = 14.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(
            modifier = Modifier.padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val visibleLinks = socialLinks.filter { it.visible }
            if (visibleLinks.isEmpty()) {
                // Fallback default social icons when database has no configured socials yet
                SocialPlatformButton(platform = "Twitter", onClick = { openUrl(context, "https://twitter.com") })
                SocialPlatformButton(platform = "YouTube", onClick = { openUrl(context, "https://youtube.com") })
                SocialPlatformButton(platform = "Discord", onClick = { openUrl(context, "https://discord.com") })
            } else {
                for (link in visibleLinks) {
                    SocialPlatformButton(platform = link.platform, onClick = { openUrl(context, link.url) })
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Divider(color = Color(0xFF222222), thickness = 1.dp, modifier = Modifier.padding(horizontal = 32.dp))
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "© 2026 MohCode. All rights reserved.",
            fontSize = 11.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Text(
            text = LanguageManager.select("Powered by premium Android native development", "مُطور برمجياً بأحدث واجهات أندرويد الأصلية"),
            fontSize = 10.sp,
            color = PrimaryOrange.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun SocialPlatformButton(
    platform: String,
    onClick: () -> Unit
) {
    val icon = when (platform.lowercase()) {
        "twitter" -> Icons.Default.Share
        "youtube" -> Icons.Default.PlayArrow
        "discord" -> Icons.Default.Hearing
        "telegram" -> Icons.Default.Send
        else -> Icons.Default.Link
    }
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .background(Color(0xFF1E1E1E), CircleShape)
            .border(BorderStroke(1.dp, Color(0xFF333333)), CircleShape)
            .size(42.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = platform,
            tint = PrimaryOrange,
            modifier = Modifier.size(18.dp)
        )
    }
}

// ---------------------------------------------------------
// 1. HOME SCREEN / FEATURED CONTENT
// ---------------------------------------------------------
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    dashboardViewModel: DashboardViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val filesState by viewModel.filesState.collectAsStateWithLifecycle()
    val socialLinks by viewModel.socialLinksState.collectAsStateWithLifecycle()

    // Trigger update if coming back to files on real databases
    LaunchedEffect(Unit) {
        viewModel.loadData()
        dashboardViewModel.loadAllData()
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = { AppFooter(socialLinks = socialLinks) }
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                WarningBanner()
            }

            // Central Display Hub Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardBackground),
                    border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.4f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = LanguageManager.select("Featured Content", "المحتوى المميّز"),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = LanguageManager.select(
                                "Discover our latest premium releases and developer resources",
                                "اكتشف أحدث إصداراتنا البرمجية المتميزة وموارد المطورين الجاهزة"
                            ),
                            fontSize = 12.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center,
                            lineHeight = 18.sp
                        )
                    }
                }
            }

            // Grid content of featured files
            when (val state = filesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = PrimaryOrange)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardBackground),
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, Color.Red.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "خطأ / Error: ${state.message}",
                                modifier = Modifier.padding(16.dp),
                                color = Color.Red,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
                is UiState.Empty -> {
                    item {
                        EmptyStateBlock()
                    }
                }
                is UiState.Success -> {
                    val visibleFiles = state.data.filter { it.visible }
                    if (visibleFiles.isEmpty()) {
                        item { EmptyStateBlock() }
                    } else {
                        items(visibleFiles) { fileItem ->
                            FileCard(fileItem = fileItem, onWatchVideo = { openUrl(context, fileItem.videoUrl) }, onDownload = { openUrl(context, fileItem.downloadUrl) })
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun FileCard(
    fileItem: FileItem,
    onWatchVideo: () -> Unit,
    onDownload: () -> Unit
) {
    val isAr = LanguageManager.isAr
    
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("file_item_${fileItem.id}")
    ) {
        Column {
            // Card Cover Image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(Color(0xFF161616))
            ) {
                if (fileItem.imageUrl.isNotBlank()) {
                    AsyncImage(
                        model = fileItem.imageUrl,
                        contentDescription = "File Cover",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Source,
                        contentDescription = "Media File Placeholder",
                        tint = PrimaryOrange.copy(alpha = 0.3f),
                        modifier = Modifier
                            .size(64.dp)
                            .align(Alignment.Center)
                    )
                }

                // Decorative Tag
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .border(1.dp, PrimaryOrange, RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Verified, contentDescription = "Verified", tint = PrimaryOrange, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Native", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Translated titles description
                Text(
                    text = LanguageManager.select(fileItem.titleEn, fileItem.titleAr),
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = LanguageManager.select(fileItem.descriptionEn, fileItem.descriptionAr),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (fileItem.videoUrl.isNotBlank()) {
                        Button(
                            onClick = onWatchVideo,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            border = BorderStroke(1.dp, Color(0xFF444444)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = LanguageManager.select("Watch", "مشاهدة"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Button(
                        onClick = onDownload,
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(imageVector = Icons.Default.HorizontalRule, contentDescription = "Download Details Spacer", displayIconSpacerHackAndSearchIconInstead())
                        Icon(imageVector = Icons.Default.Download, contentDescription = "Download", tint = Color.Black)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = LanguageManager.select("Download", "تحميل"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun displayIconSpacerHackAndSearchIconInstead(): Modifier = Modifier.size(0.dp)

@Composable
fun EmptyStateBlock() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CloudQueue,
            contentDescription = "Empty",
            tint = PrimaryOrange.copy(alpha = 0.4f),
            modifier = Modifier.size(64.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = LanguageManager.select("No downloads published yet.", "لا يوجد محتوى منشور حالياً."),
            fontSize = 14.sp,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            text = LanguageManager.select("Check back soon for latest files.", "تفقّد لوحة التحكم لاحقاً للمزيد من الملفات."),
            fontSize = 11.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

// ---------------------------------------------------------
// 2. LATEST NEWS SCREEN
// ---------------------------------------------------------
@Composable
fun LatestNewsScreen(
    viewModel: NewsViewModel,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val newsState by viewModel.newsState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.loadNews()
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
    ) { innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(12.dp))
                // Large Section Headers
                Text(
                    text = LanguageManager.select("Latest News", "آخر الأخبار البرمجية"),
                    color = Color.White,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = LanguageManager.select("Stay updated with our newest releases and developer logs", "احصل على المستجدات والبيانات الحصرية لمنصتنا أولاً بأول"),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                )
                Divider(color = Color(0xFF222222), thickness = 1.dp)
            }

            when (val state = newsState) {
                is UiState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = PrimaryOrange)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Card(colors = CardDefaults.cardColors(containerColor = CardBackground), modifier = Modifier.fillMaxWidth()) {
                            Text(text = "Error: ${state.message}", color = Color.Red, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
                is UiState.Empty -> {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(imageVector = Icons.Default.Newspaper, contentDescription = "No news", tint = TextSecondary, modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = LanguageManager.select("No articles found.", "لا توجد أخبار منشورة حالياً."), color = Color.White)
                        }
                    }
                }
                is UiState.Success -> {
                    val publicNews = state.data.filter { it.visible }
                    if (publicNews.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 64.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(imageVector = Icons.Default.Newspaper, contentDescription = "No news", tint = TextSecondary, modifier = Modifier.size(48.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = LanguageManager.select("No articles found.", "لا توجد أخبار منشورة حالياً."), color = Color.White)
                            }
                        }
                    } else {
                        items(publicNews) { newsItem ->
                            NewsCard(newsItem = newsItem, onReadMore = { onNavigate("news_detail/${newsItem.id}") })
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@Composable
fun NewsCard(
    newsItem: NewsItem,
    onReadMore: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("news_item_card_${newsItem.id}")
    ) {
        Column {
            if (newsItem.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = newsItem.imageUrl,
                    contentDescription = "News Cover",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Column(modifier = Modifier.padding(16.dp)) {
                // Info metadata log
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Calendar",
                        tint = PrimaryOrange,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = newsItem.date,
                        color = PrimaryOrange,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = LanguageManager.select(newsItem.titleEn, newsItem.titleAr),
                    fontSize = 18.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = LanguageManager.select(newsItem.excerptEn, newsItem.excerptAr),
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 18.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onReadMore,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        border = BorderStroke(1.dp, PrimaryOrange),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = LanguageManager.select("Read More", "اقرأ المزيد"),
                            color = PrimaryOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// 2.1 NEWS DETAILS SCREEN
// ---------------------------------------------------------
@Composable
fun NewsDetailsScreen(
    newsId: String,
    viewModel: NewsViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val detailState by viewModel.selectedNewsDetail.collectAsStateWithLifecycle()

    LaunchedEffect(newsId) {
        viewModel.selectNewsItemById(newsId)
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardBackground)
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = LanguageManager.select("Article Details", "تفاصيل المقالة"),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkBackground)
        ) {
            when (val state = detailState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = PrimaryOrange)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text(text = "Error: ${state.message}", color = Color.Red, textAlign = TextAlign.Center)
                    }
                }
                is UiState.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "Article details not available", color = Color.White)
                    }
                }
                is UiState.Success -> {
                    val item = state.data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (item.imageUrl.isNotBlank()) {
                            item {
                                AsyncImage(
                                    model = item.imageUrl,
                                    contentDescription = "Cover Image",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        item {
                            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = "Date", tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(text = item.date, color = PrimaryOrange, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = LanguageManager.select(item.titleEn, item.titleAr),
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 32.sp
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                Divider(color = Color(0xFF222222))
                                Spacer(modifier = Modifier.height(16.dp))

                                // Render content or fallback to excerpt
                                val articleText = LanguageManager.select(
                                    item.contentEn ?: item.excerptEn,
                                    item.contentAr ?: item.excerptAr
                                )

                                Text(
                                    text = articleText,
                                    color = TextSecondary,
                                    fontSize = 14.sp,
                                    lineHeight = 22.sp,
                                    textAlign = TextAlign.Justify
                                )
                            }
                        }

                        item { Spacer(modifier = Modifier.height(32.dp)) }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// 3. LOGIN SCREEN
// ---------------------------------------------------------
@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val loginState by authViewModel.loginState.collectAsStateWithLifecycle()
    val forgotState by authViewModel.forgotPasswordState.collectAsStateWithLifecycle()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var forgotPasswordEmail by remember { mutableStateOf("") }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }

    // Intercept login success state
    LaunchedEffect(loginState) {
        if (loginState is UiState.Success) {
            Toast.makeText(context, "تم تسجيل الدخول بنجاح / Logged in as Admin!", Toast.LENGTH_SHORT).show()
            onLoginSuccess()
            authViewModel.resetLoginState()
        }
    }

    LaunchedEffect(forgotState) {
        forgotState?.onSuccess { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
            authViewModel.clearForgotPasswordState()
            showForgotPasswordDialog = false
        }?.onFailure { e ->
            Toast.makeText(context, e.localizedMessage ?: "فشل إعادة التعيين / Reset failed", Toast.LENGTH_LONG).show()
            authViewModel.clearForgotPasswordState()
        }
    }

    Scaffold(containerColor = DarkBackground, contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, PrimaryOrange),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .maxWidthCheck()
                    .testTag("login_card")
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color(0xFF26190F), CircleShape)
                            .border(BorderStroke(1.dp, PrimaryOrange), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Auth Icon",
                            tint = PrimaryOrange,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = LanguageManager.select("Welcome Back", "مرحباً بك مجدداً"),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = LanguageManager.select("Sign in to access your dashboard", "سجل الدخول للمتابعة إلى الإدارة"),
                        fontSize = 12.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                        textAlign = TextAlign.Center
                    )

                    // Error presentation banner
                    if (loginState is UiState.Error) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF2B1414)),
                            border = BorderStroke(1.dp, Color.Red),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        ) {
                            Text(
                                text = (loginState as UiState.Error).message,
                                color = Color.Red,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Fields
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text(LanguageManager.select("Email Address", "البريد الإلكتروني"), fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryOrange,
                            focusedLabelColor = PrimaryOrange,
                            unfocusedBorderColor = Color(0xFF333333)
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Email, contentDescription = "Email", tint = TextSecondary) }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text(LanguageManager.select("Password", "كلمة المرور"), fontSize = 12.sp) },
                        modifier = Modifier.fillMaxWidth().testTag("password_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = PrimaryOrange,
                            focusedLabelColor = PrimaryOrange,
                            unfocusedBorderColor = Color(0xFF333333)
                        ),
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        leadingIcon = { Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock", tint = TextSecondary) },
                        trailingIcon = {
                            IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                    contentDescription = "Show/Hide Password",
                                    tint = TextSecondary
                                )
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Forgot Password Anchor Link
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = LanguageManager.select("Forgot password?", "نسيت كلمة المرور؟"),
                            color = PrimaryOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable {
                                    forgotPasswordEmail = email
                                    showForgotPasswordDialog = true
                                }
                                .padding(vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Submit
                    Button(
                        onClick = { authViewModel.login(email.trim(), password) },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("submit_login_button"),
                        enabled = loginState !is UiState.Loading
                    ) {
                        if (loginState is UiState.Loading) {
                            CircularProgressIndicator(color = Color.Black, modifier = Modifier.size(24.dp))
                        } else {
                            Text(
                                text = LanguageManager.select("Sign In", "تسجيل الدخول وبدء العمل"),
                                color = Color.Black,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Demo Admin: admin@mohcode.com / admin123",
                        fontSize = 10.sp,
                        color = TextSecondary.copy(alpha = 0.5f)
                    )
                }
            }

            // Forgot password dialog form
            if (showForgotPasswordDialog) {
                Dialog(onDismissRequest = { showForgotPasswordDialog = false }) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardBackground),
                        border = BorderStroke(1.dp, PrimaryOrange),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = LanguageManager.select("Password Recovery", "استعادة كلمة المرور"),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                IconButton(onClick = { showForgotPasswordDialog = false }) {
                                    Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = forgotPasswordEmail,
                                onValueChange = { forgotPasswordEmail = it },
                                label = { Text(LanguageManager.select("Enter Registered Email", "أدخل البريد الإلكتروني المسجل"), fontSize = 11.sp) },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryOrange,
                                    unfocusedBorderColor = Color(0xFF333333)
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { showForgotPasswordDialog = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = LanguageManager.select("Cancel", "إلغاء"), color = Color.White)
                                }

                                Button(
                                    onClick = { authViewModel.sendForgotPasswordEmail(forgotPasswordEmail.trim()) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = LanguageManager.select("Submit", "إرسال"), color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------
// 4. ADMIN DASHBOARD SCREEN (Manage News, Files, Social Links)
// ---------------------------------------------------------
@Composable
fun AdminDashboardScreen(
    authViewModel: AuthViewModel,
    dashboardViewModel: DashboardViewModel,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(0) } // 0: Manage News, 1: Manage Files, 2: Social Links

    val newsList by dashboardViewModel.newsList.collectAsStateWithLifecycle()
    val filesList by dashboardViewModel.filesList.collectAsStateWithLifecycle()
    val socialLinks by dashboardViewModel.socialLinks.collectAsStateWithLifecycle()
    val isLoading by dashboardViewModel.isLoading.collectAsStateWithLifecycle()

    // Add state dialog toggles
    var showNewsDialog by remember { mutableStateOf<NewsItem?>(null) }
    var newsToDelete by remember { mutableStateOf<String?>(null) }

    var showFileDialog by remember { mutableStateOf<FileItem?>(null) }
    var fileToDelete by remember { mutableStateOf<String?>(null) }

    var showSocialDialog by remember { mutableStateOf<SocialLinkItem?>(null) }
    var socialToDelete by remember { mutableStateOf<String?>(null) }

    // Display messages
    LaunchedEffect(Unit) {
        dashboardViewModel.loadAllData()
        dashboardViewModel.uiMessages.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = DarkBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (selectedTab) {
                        0 -> showNewsDialog = NewsItem() // New news
                        1 -> showFileDialog = FileItem() // New file
                        2 -> showSocialDialog = SocialLinkItem() // New social link
                    }
                },
                containerColor = PrimaryOrange,
                modifier = Modifier.testTag("dashboard_add_fab")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Create New Document", tint = Color.Black)
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            WarningBanner()

            // Dashboard Welcome Card Welcome Banner
            Card(
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = LanguageManager.select("Dashboard", "لوحة الإدارة"),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                        Text(
                            text = LanguageManager.select("Welcome back, Admin", "مرحباً بعودتك، أيها المسؤول المشرف"),
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }

                    Button(
                        onClick = onLogout,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C1414)),
                        border = BorderStroke(1.dp, Color.Red),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout", tint = Color.Red, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = LanguageManager.select("Logout", "خروج"), color = Color.Red, fontSize = 11.sp)
                    }
                }
            }

            // Central Tab Control Row
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent,
                divider = {},
                edgePadding = 0.dp,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = PrimaryOrange
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(LanguageManager.select("Manage News", "إدارة الأخبار"), fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    selectedContentColor = PrimaryOrange,
                    unselectedContentColor = TextSecondary
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(LanguageManager.select("Manage Files", "إدارة الملفات"), fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    selectedContentColor = PrimaryOrange,
                    unselectedContentColor = TextSecondary
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text(LanguageManager.select("Social Links", "شبكات التواصل"), fontWeight = FontWeight.Bold, fontSize = 12.sp) },
                    selectedContentColor = PrimaryOrange,
                    unselectedContentColor = TextSecondary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimaryOrange)
                }
            } else {
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (selectedTab) {
                        0 -> {
                            // News List rows
                            if (newsList.isEmpty()) {
                                EmptyDashboardStateBlock()
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(newsList) { item ->
                                        NewsManagementRow(
                                            item = item,
                                            onEdit = { showNewsDialog = item },
                                            onToggleVisibility = { dashboardViewModel.toggleNewsVisibility(item) },
                                            onDelete = { newsToDelete = item.id }
                                        )
                                    }
                                }
                            }
                        }
                        1 -> {
                            // Files list rows
                            if (filesList.isEmpty()) {
                                EmptyDashboardStateBlock()
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filesList) { item ->
                                        FileManagementRow(
                                            item = item,
                                            onEdit = { showFileDialog = item },
                                            onToggleVisibility = { dashboardViewModel.toggleFileVisibility(item) },
                                            onDelete = { fileToDelete = item.id }
                                        )
                                    }
                                }
                            }
                        }
                        2 -> {
                            // Social Links rows
                            if (socialLinks.isEmpty()) {
                                EmptyDashboardStateBlock()
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(socialLinks) { item ->
                                        SocialLinkManagementRow(
                                            item = item,
                                            onEdit = { showSocialDialog = item },
                                            onToggleVisibility = { dashboardViewModel.toggleSocialLinkVisibility(item) },
                                            onDelete = { socialToDelete = item.id }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- Dialog Modal Forms ---

        // News Dialog (Add/Edit)
        if (showNewsDialog != null) {
            NewsModalForm(
                item = showNewsDialog!!,
                onDismiss = { showNewsDialog = null },
                onSave = { updated ->
                    dashboardViewModel.saveNewsItem(updated)
                    showNewsDialog = null
                }
            )
        }

        // News Delete Confirmation
        if (newsToDelete != null) {
            DeleteConfirmationDialog(
                title = LanguageManager.select("Delete Article", "حذف المقالة"),
                onDismiss = { newsToDelete = null },
                onConfirm = {
                    dashboardViewModel.deleteNewsItem(newsToDelete!!)
                    newsToDelete = null
                }
            )
        }

        // Files Dialog (Add/Edit)
        if (showFileDialog != null) {
            FileModalForm(
                item = showFileDialog!!,
                onDismiss = { showFileDialog = null },
                onSave = { updated ->
                    dashboardViewModel.saveFileItem(updated)
                    showFileDialog = null
                }
            )
        }

        // Files Delete Confirmation
        if (fileToDelete != null) {
            DeleteConfirmationDialog(
                title = LanguageManager.select("Delete File Download", "حذف الملف"),
                onDismiss = { fileToDelete = null },
                onConfirm = {
                    dashboardViewModel.deleteFileItem(fileToDelete!!)
                    fileToDelete = null
                }
            )
        }

        // Social Links Dialog
        if (showSocialDialog != null) {
            SocialLinksModalForm(
                item = showSocialDialog!!,
                onDismiss = { showSocialDialog = null },
                onSave = { updated ->
                    dashboardViewModel.saveSocialLink(updated)
                    showSocialDialog = null
                }
            )
        }

        // Social Delete Confirmation
        if (socialToDelete != null) {
            DeleteConfirmationDialog(
                title = LanguageManager.select("Delete Connection URL", "حذف رابط التواصل الاجتماعي"),
                onDismiss = { socialToDelete = null },
                onConfirm = {
                    dashboardViewModel.deleteSocialLink(socialToDelete!!)
                    socialToDelete = null
                }
            )
        }
    }
}

// ---------------------------------------------------------
// Small components in rows for Admin Panel lists
// ---------------------------------------------------------
@Composable
fun NewsManagementRow(
    item: NewsItem,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // News Cover Preview Thumbnail
            AsyncImage(
                model = item.imageUrl.ifBlank { "https://images.unsplash.com/photo-1607799279861-4dd421887fb3" },
                contentDescription = "Thumbnail",
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, Color(0xFF333333)), RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.titleEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Text(text = item.date, fontSize = 11.sp, color = TextSecondary)
            }

            // Visible status icons, edit and trash toggles
            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (item.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Visibility Indicator",
                    tint = if (item.visible) PrimaryOrange else TextSecondary
                )
            }

            IconButton(onClick = onEdit) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Item", tint = Color.White)
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Trash delete", tint = Color.Red)
            }
        }
    }
}

@Composable
fun FileManagementRow(
    item: FileItem,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = item.imageUrl.ifBlank { "https://images.unsplash.com/photo-1531403009284-440f080d1e12" },
                contentDescription = "Cover Image Preview",
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(BorderStroke(1.dp, Color(0xFF333333)), RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.titleEn,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Color.White
                )
                Text(
                    text = LanguageManager.select("Download URL", "رابط تحميل متاح"),
                    fontSize = 10.sp,
                    color = PrimaryOrange
                )
            }

            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (item.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Visibility",
                    tint = if (item.visible) PrimaryOrange else TextSecondary
                )
            }

            IconButton(onClick = onEdit) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit File", tint = Color.White)
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete File", tint = Color.Red)
            }
        }
    }
}

@Composable
fun SocialLinkManagementRow(
    item: SocialLinkItem,
    onEdit: () -> Unit,
    onToggleVisibility: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        border = BorderStroke(1.dp, Color(0xFF1E1E1E)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFF1E1E1E), CircleShape)
                    .border(BorderStroke(1.dp, PrimaryOrange.copy(alpha = 0.5f)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                val icon = when (item.platform.lowercase()) {
                    "twitter" -> Icons.Default.Share
                    "youtube" -> Icons.Default.PlayArrow
                    "discord" -> Icons.Default.Hearing
                    "telegram" -> Icons.Default.Send
                    else -> Icons.Default.Link
                }
                Icon(imageVector = icon, contentDescription = item.platform, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.platform,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Text(
                    text = item.url,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onToggleVisibility) {
                Icon(
                    imageVector = if (item.visible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                    contentDescription = "Toggle Visible",
                    tint = if (item.visible) PrimaryOrange else TextSecondary
                )
            }

            IconButton(onClick = onEdit) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit link platform", tint = Color.White)
            }

            IconButton(onClick = onDelete) {
                Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete Link", tint = Color.Red)
            }
        }
    }
}

@Composable
fun EmptyDashboardStateBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = LanguageManager.select("Empty list. Tap the '+' floating action button below to create elements.", "تم مسح القائمة بنجاح. اضغط على الزر العائم الأدنى '+' لإضافة عنصر جديد."),
            color = TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center,
            lineHeight = 18.sp
        )
    }
}

// ---------------------------------------------------------
// MODAL FORMS DIALOGS
// ---------------------------------------------------------

// --- News Modal Form Dialog ---
@Composable
fun NewsModalForm(
    item: NewsItem,
    onDismiss: () -> Unit,
    onSave: (NewsItem) -> Unit
) {
    var titleEn by remember { mutableStateOf(item.titleEn) }
    var titleAr by remember { mutableStateOf(item.titleAr) }
    var excerptEn by remember { mutableStateOf(item.excerptEn) }
    var excerptAr by remember { mutableStateOf(item.excerptAr) }
    var contentEn by remember { mutableStateOf(item.contentEn ?: "") }
    var contentAr by remember { mutableStateOf(item.contentAr ?: "") }
    var imageUrl by remember { mutableStateOf(item.imageUrl) }
    var dateString by remember { mutableStateOf(item.date.ifBlank { "2026-05-23" }) }
    var visible by remember { mutableStateOf(item.visible) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(1.dp, PrimaryOrange),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(20.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (item.id.isEmpty()) LanguageManager.select("Create Article", "إنشاء مقالة جديدة") else LanguageManager.select("Edit Article", "تعديل مقالة خبرية"),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    ModalInput(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = "Title (English)"
                    )
                }

                item {
                    ModalInput(
                        value = titleAr,
                        onValueChange = { titleAr = it },
                        label = "العنوان (عربي)"
                    )
                }

                item {
                    ModalInput(
                        value = excerptEn,
                        onValueChange = { excerptEn = it },
                        label = "Excerpt (English)",
                        singleLine = false
                    )
                }

                item {
                    ModalInput(
                        value = excerptAr,
                        onValueChange = { excerptAr = it },
                        label = "مقتطف وجيز (عربي)",
                        singleLine = false
                    )
                }

                item {
                    ModalInput(
                        value = contentEn,
                        onValueChange = { contentEn = it },
                        label = "Content Body (English)",
                        singleLine = false
                    )
                }

                item {
                    ModalInput(
                        value = contentAr,
                        onValueChange = { contentAr = it },
                        label = "نص المقالة الأساسي (عربي)",
                        singleLine = false
                    )
                }

                item {
                    ModalInput(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = LanguageManager.select("Image URL", "رابط الصورة")
                    )
                }

                item {
                    ModalInput(
                        value = dateString,
                        onValueChange = { dateString = it },
                        label = LanguageManager.select("Date (yyyy-MM-dd)", "التاريخ (yyyy-MM-dd)")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = LanguageManager.select("Visible Public", "ظهور للعامة"), color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = visible,
                            onCheckedChange = { visible = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryOrange, checkedTrackColor = Color(0xFF26190F))
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = LanguageManager.select("Cancel", "إلغاء"), color = Color.White)
                        }

                        Button(
                            onClick = {
                                onSave(
                                    item.copy(
                                        titleEn = titleEn,
                                        titleAr = titleAr,
                                        excerptEn = excerptEn,
                                        excerptAr = excerptAr,
                                        contentEn = contentEn.ifBlank { null },
                                        contentAr = contentAr.ifBlank { null },
                                        imageUrl = imageUrl,
                                        date = dateString,
                                        visible = visible
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = LanguageManager.select("Save", "حفظ البيانات"), color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- Files Modal Form Dialog ---
@Composable
fun FileModalForm(
    item: FileItem,
    onDismiss: () -> Unit,
    onSave: (FileItem) -> Unit
) {
    var titleEn by remember { mutableStateOf(item.titleEn) }
    var titleAr by remember { mutableStateOf(item.titleAr) }
    var descEn by remember { mutableStateOf(item.descriptionEn) }
    var descAr by remember { mutableStateOf(item.descriptionAr) }
    var imageUrl by remember { mutableStateOf(item.imageUrl) }
    var videoUrl by remember { mutableStateOf(item.videoUrl) }
    var downloadUrl by remember { mutableStateOf(item.downloadUrl) }
    var visible by remember { mutableStateOf(item.visible) }

    // Simulation selector launcher for custom image upload option (when Storage is configured)
    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            // Under simulation we simulate an upload success and give it a premium graphic URL
            imageUrl = "https://images.unsplash.com/photo-1542831371-29b0f74f9713?w=500&auto=format&fit=crop"
        }
    }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(1.dp, PrimaryOrange),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
        ) {
            LazyColumn(modifier = Modifier.padding(20.dp)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (item.id.isEmpty()) LanguageManager.select("Upload Asset", "إدراج إصدار جديد") else LanguageManager.select("Edit Asset", "تعديل المورد"),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryOrange
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    ModalInput(
                        value = titleEn,
                        onValueChange = { titleEn = it },
                        label = "Title (English)"
                    )
                }

                item {
                    ModalInput(
                        value = titleAr,
                        onValueChange = { titleAr = it },
                        label = "العنوان (عربي)"
                    )
                }

                item {
                    ModalInput(
                        value = descEn,
                        onValueChange = { descEn = it },
                        label = "Description (English)",
                        singleLine = false
                    )
                }

                item {
                    ModalInput(
                        value = descAr,
                        onValueChange = { descAr = it },
                        label = "الوصف تفصيلاً (عربي)",
                        singleLine = false
                    )
                }

                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                        ModalInput(
                            value = imageUrl,
                            onValueChange = { imageUrl = it },
                            label = LanguageManager.select("Image URL", "رابط الصورة")
                        )
                        Button(
                            onClick = { pickerLauncher.launch("image/*") },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF26190F)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.align(Alignment.End),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AddPhotoAlternate, contentDescription = "Pick Image", tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = LanguageManager.select("Pick Photo", "اختر صورة"), color = PrimaryOrange, fontSize = 10.sp)
                        }
                    }
                }

                item {
                    ModalInput(
                        value = videoUrl,
                        onValueChange = { videoUrl = it },
                        label = LanguageManager.select("Video Embed Stream URL (Optional)", "رابط الفيديو المرفق (اختياري)")
                    )
                }

                item {
                    ModalInput(
                        value = downloadUrl,
                        onValueChange = { downloadUrl = it },
                        label = LanguageManager.select("Download Resource URL (Optional)", "رابط التنزيل المباشر للملف (اختياري)")
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = LanguageManager.select("Public Visible", "ظهور للعامة"), color = Color.White, fontSize = 13.sp)
                        Switch(
                            checked = visible,
                            onCheckedChange = { visible = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = PrimaryOrange, checkedTrackColor = Color(0xFF26190F))
                        )
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(20.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = LanguageManager.select("Cancel", "إلغاء"), color = Color.White)
                        }

                        Button(
                            onClick = {
                                onSave(
                                    item.copy(
                                        titleEn = titleEn,
                                        titleAr = titleAr,
                                        descriptionEn = descEn,
                                        descriptionAr = descAr,
                                        imageUrl = imageUrl,
                                        videoUrl = videoUrl,
                                        downloadUrl = downloadUrl,
                                        visible = visible
                                    )
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(text = LanguageManager.select("Save Asset", "حفظ المورد"), color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- Social Links Modal Form Dialog ---
@Composable
fun SocialLinksModalForm(
    item: SocialLinkItem,
    onDismiss: () -> Unit,
    onSave: (SocialLinkItem) -> Unit
) {
    var platform by remember { mutableStateOf(item.platform.ifBlank { "Twitter" }) }
    var url by remember { mutableStateOf(item.url) }
    var visible by remember { mutableStateOf(item.visible) }
    var showDropdown by remember { mutableStateOf(false) }

    val platforms = listOf("Twitter", "Facebook", "Instagram", "LinkedIn", "YouTube", "TikTok", "Discord", "Telegram")

    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(1.dp, PrimaryOrange),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (item.id.isEmpty()) LanguageManager.select("Add Connection Link", "إضافة منصة جديدة") else LanguageManager.select("Edit Platform Link", "تعديل رابط المنصة"),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryOrange
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Custom Combo-Box/Select styled dropdown option
                Text(
                    text = LanguageManager.select("Select Media Platform", "حدد نوع الشبكة"),
                    color = TextSecondary,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(bottom = 6.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E1E1E))
                        .border(BorderStroke(1.dp, Color(0xFF333333)), RoundedCornerShape(8.dp))
                        .clickable { showDropdown = true }
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val icon = when (platform.lowercase()) {
                                "twitter" -> Icons.Default.Share
                                "youtube" -> Icons.Default.PlayArrow
                                "discord" -> Icons.Default.Hearing
                                "telegram" -> Icons.Default.Send
                                else -> Icons.Default.Link
                            }
                            Icon(imageVector = icon, contentDescription = platform, tint = PrimaryOrange, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(text = platform, color = Color.White, fontSize = 13.sp)
                        }
                        Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = "Dropdown indicator", tint = Color.White)
                    }

                    DropdownMenu(
                        expanded = showDropdown, 
                        onDismissRequest = { showDropdown = false },
                        modifier = Modifier.background(CardBackgroundSecondary)
                    ) {
                        platforms.forEach { name ->
                            DropdownMenuItem(
                                text = { Text(name, color = Color.White) },
                                onClick = {
                                    platform = name
                                    showDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                ModalInput(
                    value = url,
                    onValueChange = { url = it },
                    label = LanguageManager.select("Platform Destination URL", "رابط عنوان المنصة")
                )

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = LanguageManager.select("Visible Public", "تفعيل ظهور الرابط"), color = Color.White, fontSize = 13.sp)
                    Switch(
                        checked = visible,
                        onCheckedChange = { visible = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = PrimaryOrange, checkedTrackColor = Color(0xFF26190F))
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = LanguageManager.select("Cancel", "إلغاء"), color = Color.White)
                    }

                    Button(
                        onClick = {
                            onSave(item.copy(platform = platform, url = url, visible = visible))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = LanguageManager.select("Add", "حفظ الرابط"), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Static reusable helper input field
@Composable
fun ModalInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    singleLine: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 11.sp) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = PrimaryOrange,
            focusedLabelColor = PrimaryOrange,
            unfocusedBorderColor = Color(0xFF333333),
            unfocusedLabelColor = TextSecondary,
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White
        ),
        singleLine = singleLine,
        maxLines = if (singleLine) 1 else 4
    )
}

// General Delete Confirm Dialog widget
@Composable
fun DeleteConfirmationDialog(
    title: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            border = BorderStroke(1.dp, Color.Red),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = LanguageManager.select("Are you sure you want to delete this resource permanently? This action is irreversible.", "هل أنت متأكد من حذف هذا العنصر نهائياً؟ هذا الإجراء لا يمكن التراجع عنه."),
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF222222)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = LanguageManager.select("Cancel", "إلغاء"), color = Color.White)
                    }

                    Button(
                        onClick = onConfirm,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = LanguageManager.select("Delete", "تأكيد الحذف"), color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Adaptive modifier checks
@Composable
fun Modifier.maxWidthCheck(): Modifier = this.widthIn(max = 480.dp)
