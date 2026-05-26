package com.example.repository

import com.example.model.AdminUser
import com.example.model.FileItem
import com.example.model.NewsItem
import com.example.model.SocialLinkItem

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<AdminUser>
    suspend fun logout(): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun getCurrentUser(): AdminUser?
    suspend fun isUserAdmin(uid: String): Boolean
}

interface NewsRepository {
    suspend fun getNewsList(includeHidden: Boolean = false): List<NewsItem>
    suspend fun getNewsItem(id: String): NewsItem?
    suspend fun saveNewsItem(newsItem: NewsItem): Result<Unit>
    suspend fun deleteNewsItem(id: String): Result<Unit>
}

interface FilesRepository {
    suspend fun getFilesList(includeHidden: Boolean = false): List<FileItem>
    suspend fun saveFileItem(fileItem: FileItem): Result<Unit>
    suspend fun deleteFileItem(id: String): Result<Unit>
}

interface SocialLinksRepository {
    suspend fun getSocialLinks(includeHidden: Boolean = false): List<SocialLinkItem>
    suspend fun saveSocialLink(link: SocialLinkItem): Result<Unit>
    suspend fun deleteSocialLink(id: String): Result<Unit>
}
