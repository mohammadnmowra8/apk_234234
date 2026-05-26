package com.example.repository

import com.example.model.AdminUser
import com.example.model.FileItem
import com.example.model.NewsItem
import com.example.model.SocialLinkItem
import kotlinx.coroutines.delay

object SimulatedData {
    var newsList = mutableListOf(
        NewsItem(
            id = "news_1",
            titleEn = "New Jetpack Compose Course Released!",
            titleAr = "إطلاق كورس الجيت باك كومبوز الجديد!",
            excerptEn = "Dive deep into modern declarative UI on Android with MohCode's newest hand-on program.",
            excerptAr = "انغمس في بناء واجهات المستخدم الحديثة على نظام أندرويد مع كورس MohCode الجديد.",
            contentEn = "We are thrilled to launch our newest masterclass on Jetpack Compose. This course covers state management, custom layouts, animations, and clean architecture practices inside real production-grade applications. Sign up to get advanced downloadable resources and direct support from MohCode mentors.",
            contentAr = "يسعدنا جداً إطلاق كورسنّا الاحترافي الجديد الخاص بالجيت باك كومبوز. يغطي هذا الكورس إدارة الحالات، الواجهات المخصصة، الرسوم المتحركة، وأحدث ممارسات الهيكلية النظيفة. انضم اليوم للحصول على موارد وقوالب جاهزة مساعدة للتحميل وتواصل مباشر مع مهندسين MohCode.",
            imageUrl = "https://images.unsplash.com/photo-1607799279861-4dd421887fb3?w=500&auto=format&fit=crop&q=60",
            date = "2026-05-20",
            visible = true,
            createdAt = System.currentTimeMillis() - 86400000 * 2
        ),
        NewsItem(
            id = "news_2",
            titleEn = "Major Platform Update 2.0 Live",
            titleAr = "تحديث المنصة الأبرز 2.0 متاح الآن",
            excerptEn = "Discover our brand new ultra-dark developer interface, supercharged servers, and faster download pools.",
            excerptAr = "اكتشف واجهة المطورين الداكنة كلياً، ومحرك التنزيل السريع، والترقيات الهيكلية الشاملة.",
            contentEn = "We have rolled out version 2.0 of MohCode! This introduces high-speed caching architectures, intuitive sub-headers, and seamless RTL language support. Admin users can now moderate uploads and announcements on the fly straight from the unified management dashboard.",
            contentAr = "لقد قمنا بإطلاق الإصدار 2.0 المحدث من MohCode! هذا التحديث يمنحك واجهة داكنة مريحة جداً للعين، تصفح سريع للملفات، ودعم كامل للغة العربية. يمكن للمسؤولين المشرفين إدارة الأخبار والملفات والروابط بكل سهولة من لوحة التحكم.",
            imageUrl = "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=500&auto=format&fit=crop&q=60",
            date = "2026-05-22",
            visible = true,
            createdAt = System.currentTimeMillis() - 86400000
        ),
        NewsItem(
            id = "news_3",
            titleEn = "Kotlin Multiplatform: The Future of Mobile",
            titleAr = "كوتلن المفتوحة: مستقبل تطبيقات الموبايل",
            excerptEn = "Why cross-platform sharing with Native execution is winning developer hearts globally.",
            excerptAr = "لماذا فازت كوتلن وبناء الأكواد المشتركة قلوب المطورين في جميع أنحاء العالم.",
            contentEn = "Kotlin Multiplatform allows developers to share business logic across Android, iOS, and Web while preserving beautiful Native presentation layers. Learn how to connect KMP projects with Cloud databases synchronously.",
            contentAr = "تسمح كوتلن مالتي بلاتفورم بمشاركة منطق العمل والأكواد البرمجية بين أندرويد وآيفون والويب مع الحفاظ على الأداء وحرية تصميم الواجهات لبلد وبناء تطبيقات حقيقية. تعرف على كيفية ربطها.",
            imageUrl = "https://images.unsplash.com/photo-1542831371-29b0f74f9713?w=500&auto=format&fit=crop&q=60",
            date = "2026-05-23",
            visible = true,
            createdAt = System.currentTimeMillis()
        )
    )

    var filesList = mutableListOf(
        FileItem(
            id = "file_1",
            titleEn = "MohCode Admin Panel Starter Kit",
            titleAr = "قالب لوحة تحكم MohCode الاحترافية",
            descriptionEn = "A comprehensive Jetpack Compose startup package embedded with Material 3 components, navigation, and pre-integrated dark parameters.",
            descriptionAr = "حزمة تشغيل متكاملة من جيت باك كومبوز مجهزة مسبقاً بمكونات ماتيريال 3، التنقل المتقدم، وإعدادات الثيم الداكن.",
            imageUrl = "https://images.unsplash.com/photo-1531403009284-440f080d1e12?w=500&auto=format&fit=crop&q=60",
            videoUrl = "https://www.w3schools.com/html/mov_bbb.mp4",
            downloadUrl = "https://github.com/mohammadnmowra111/mohcode-starter/archive/refs/heads/main.zip",
            visible = true,
            createdAt = System.currentTimeMillis() - 100000
        ),
        FileItem(
            id = "file_2",
            titleEn = "Clean Architecture Handbook PDF",
            titleAr = "كتيب الهيكلية النظيفة للهواتف الذكية",
            descriptionEn = "A clean design architecture handbook utilizing repository interfaces, state decoupling, view models, and local-data fail-safe controllers.",
            descriptionAr = "كتيب مرجعي شامل لتصميم وهيكلة تطبيقات الهاتف باستخدام أنماط المستودعات، وفصل البيانات عن واجهة العرض.",
            imageUrl = "https://images.unsplash.com/photo-1506880018603-83d5b814b5a6?w=500&auto=format&fit=crop&q=60",
            videoUrl = "https://www.w3schools.com/html/movie.mp4",
            downloadUrl = "https://github.com/mohammadnmowra111/clean-handbook/raw/main/book.pdf",
            visible = true,
            createdAt = System.currentTimeMillis() - 50000
        )
    )

    var socialLinksList = mutableListOf(
        SocialLinkItem(
            id = "social_1",
            platform = "Twitter",
            url = "https://twitter.com/mohcode",
            visible = true,
            createdAt = System.currentTimeMillis()
        ),
        SocialLinkItem(
            id = "social_2",
            platform = "YouTube",
            url = "https://youtube.com/mohcode",
            visible = true,
            createdAt = System.currentTimeMillis()
        ),
        SocialLinkItem(
            id = "social_3",
            platform = "Discord",
            url = "https://discord.gg/mohcode",
            visible = true,
            createdAt = System.currentTimeMillis()
        ),
        SocialLinkItem(
            id = "social_4",
            platform = "Telegram",
            url = "https://t.me/mohcode",
            visible = true,
            createdAt = System.currentTimeMillis()
        )
    )

    var currentAdmin: AdminUser? = null
}

class SimulatedAuthRepository : AuthRepository {
    override suspend fun login(email: String, password: String): Result<AdminUser> {
        delay(800)
        return if (email == "admin@mohcode.com" && password == "admin123") {
            val admin = AdminUser(uid = "admin_uid_123", email = email, role = "admin")
            SimulatedData.currentAdmin = admin
            Result.success(admin)
        } else {
            Result.failure(Exception("البريد الإلكتروني أو كلمة المرور غير صحيحة / Incorrect email or password. Use: admin@mohcode.com / admin123"))
        }
    }

    override suspend fun logout(): Result<Unit> {
        delay(300)
        SimulatedData.currentAdmin = null
        return Result.success(Unit)
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        delay(500)
        return if (email.contains("@")) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("الرجاء إدخال بريد إلكتروني صحيح / Please enter a valid email"))
        }
    }

    override suspend fun getCurrentUser(): AdminUser? {
        return SimulatedData.currentAdmin
    }

    override suspend fun isUserAdmin(uid: String): Boolean {
        return uid == "admin_uid_123"
    }
}

class SimulatedNewsRepository : NewsRepository {
    override suspend fun getNewsList(includeHidden: Boolean): List<NewsItem> {
        delay(400)
        return if (includeHidden) {
            SimulatedData.newsList.toList().sortedByDescending { it.createdAt }
        } else {
            SimulatedData.newsList.filter { it.visible }.sortedByDescending { it.createdAt }
        }
    }

    override suspend fun getNewsItem(id: String): NewsItem? {
        delay(200)
        return SimulatedData.newsList.find { it.id == id }
    }

    override suspend fun saveNewsItem(newsItem: NewsItem): Result<Unit> {
        delay(500)
        val idToUse = if (newsItem.id.isEmpty()) "news_" + System.currentTimeMillis() else newsItem.id
        val updatedItem = newsItem.copy(
            id = idToUse,
            updatedAt = System.currentTimeMillis()
        )
        val index = SimulatedData.newsList.indexOfFirst { it.id == newsItem.id }
        if (index >= 0) {
            SimulatedData.newsList[index] = updatedItem
        } else {
            SimulatedData.newsList.add(updatedItem)
        }
        return Result.success(Unit)
    }

    override suspend fun deleteNewsItem(id: String): Result<Unit> {
        delay(400)
        SimulatedData.newsList.removeAll { it.id == id }
        return Result.success(Unit)
    }
}

class SimulatedFilesRepository : FilesRepository {
    override suspend fun getFilesList(includeHidden: Boolean): List<FileItem> {
        delay(400)
        return if (includeHidden) {
            SimulatedData.filesList.toList().sortedByDescending { it.createdAt }
        } else {
            SimulatedData.filesList.filter { it.visible }.sortedByDescending { it.createdAt }
        }
    }

    override suspend fun saveFileItem(fileItem: FileItem): Result<Unit> {
        delay(500)
        val idToUse = if (fileItem.id.isEmpty()) "file_" + System.currentTimeMillis() else fileItem.id
        val updatedItem = fileItem.copy(
            id = idToUse,
            updatedAt = System.currentTimeMillis()
        )
        val index = SimulatedData.filesList.indexOfFirst { it.id == fileItem.id }
        if (index >= 0) {
            SimulatedData.filesList[index] = updatedItem
        } else {
            SimulatedData.filesList.add(updatedItem)
        }
        return Result.success(Unit)
    }

    override suspend fun deleteFileItem(id: String): Result<Unit> {
        delay(400)
        SimulatedData.filesList.removeAll { it.id == id }
        return Result.success(Unit)
    }
}

class SimulatedSocialLinksRepository : SocialLinksRepository {
    override suspend fun getSocialLinks(includeHidden: Boolean): List<SocialLinkItem> {
        delay(300)
        return if (includeHidden) {
            SimulatedData.socialLinksList.toList().sortedByDescending { it.createdAt }
        } else {
            SimulatedData.socialLinksList.filter { it.visible }.sortedByDescending { it.createdAt }
        }
    }

    override suspend fun saveSocialLink(link: SocialLinkItem): Result<Unit> {
        delay(400)
        val idToUse = if (link.id.isEmpty()) "social_" + System.currentTimeMillis() else link.id
        val updatedItem = link.copy(
            id = idToUse,
            updatedAt = System.currentTimeMillis()
        )
        val index = SimulatedData.socialLinksList.indexOfFirst { it.id == link.id }
        if (index >= 0) {
            SimulatedData.socialLinksList[index] = updatedItem
        } else {
            SimulatedData.socialLinksList.add(updatedItem)
        }
        return Result.success(Unit)
    }

    override suspend fun deleteSocialLink(id: String): Result<Unit> {
        delay(300)
        SimulatedData.socialLinksList.removeAll { it.id == id }
        return Result.success(Unit)
    }
}
