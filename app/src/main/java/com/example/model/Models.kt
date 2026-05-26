package com.example.model

import java.io.Serializable

data class NewsItem(
    val id: String = "",
    val titleEn: String = "",
    val titleAr: String = "",
    val excerptEn: String = "",
    val excerptAr: String = "",
    val contentEn: String? = null,
    val contentAr: String? = null,
    val imageUrl: String = "",
    val date: String = "", // formatted as yyyy-MM-dd
    val visible: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

data class FileItem(
    val id: String = "",
    val titleEn: String = "",
    val titleAr: String = "",
    val descriptionEn: String = "",
    val descriptionAr: String = "",
    val imageUrl: String = "",
    val videoUrl: String = "",
    val downloadUrl: String = "",
    val visible: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

data class SocialLinkItem(
    val id: String = "",
    val platform: String = "", // e.g., Twitter, Facebook, YouTube, LinkedIn, Telegram, Discord
    val url: String = "",
    val visible: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) : Serializable

data class AdminUser(
    val uid: String = "",
    val email: String = "",
    val role: String = "admin"
) : Serializable
