package com.example.repository

import com.example.model.AdminUser
import com.example.model.FileItem
import com.example.model.NewsItem
import com.example.model.SocialLinkItem
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// A clean native helper to await Firebase Task results asynchronously
suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnCompleteListener { task ->
        if (task.isSuccessful) {
            continuation.resume(task.result)
        } else {
            continuation.resumeWithException(task.exception ?: RuntimeException("Firebase operation failed"))
        }
    }
}

class FirebaseAuthRepository : AuthRepository {
    private val auth get() = FirebaseAuth.getInstance()
    private val firestore get() = FirebaseFirestore.getInstance()

    override suspend fun login(email: String, password: String): Result<AdminUser> {
        return try {
            val authResult = auth.signInWithEmailAndPassword(email, password).awaitResult()
            val firebaseUser = authResult.user ?: throw Exception("تم تسجيل الدخول ولكن المستخدم فارغ / Successful sign in but user is null")
            
            // Validate admin status in "admins" Firestore collection
            val isAdmin = isUserAdmin(firebaseUser.uid)
            if (isAdmin) {
                Result.success(AdminUser(uid = firebaseUser.uid, email = email, role = "admin"))
            } else {
                auth.signOut() // Sign out unauthorized users
                Result.failure(Exception("هذا الحساب ليس لديه صلاحيات المسؤول / Access denied. You are not registered as an Admin."))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            auth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun resetPassword(email: String): Result<Unit> {
        return try {
            auth.sendPasswordResetEmail(email).awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCurrentUser(): AdminUser? {
        val firebaseUser = auth.currentUser ?: return null
        return try {
            if (isUserAdmin(firebaseUser.uid)) {
                AdminUser(uid = firebaseUser.uid, email = firebaseUser.email ?: "", role = "admin")
            } else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun isUserAdmin(uid: String): Boolean {
        return try {
            val doc = firestore.collection("admins").document(uid).get().awaitResult()
            if (doc.exists()) {
                val role = doc.getString("role")
                role == "admin"
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}

class FirebaseNewsRepository : NewsRepository {
    private val firestore get() = FirebaseFirestore.getInstance()

    override suspend fun getNewsList(includeHidden: Boolean): List<NewsItem> {
        return try {
            val collection = firestore.collection("news")
            val query = if (includeHidden) {
                collection.orderBy("createdAt", Query.Direction.DESCENDING)
            } else {
                collection.whereEqualTo("visible", true)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            }
            
            val snapshot = query.get().awaitResult()
            snapshot.documents.mapNotNull { doc ->
                mapDocToNewsItem(doc)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun getNewsItem(id: String): NewsItem? {
        return try {
            val doc = firestore.collection("news").document(id).get().awaitResult()
            if (doc.exists()) mapDocToNewsItem(doc) else null
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun saveNewsItem(newsItem: NewsItem): Result<Unit> {
        return try {
            val docRef = if (newsItem.id.isEmpty()) {
                firestore.collection("news").document()
            } else {
                firestore.collection("news").document(newsItem.id)
            }
            val idToSave = docRef.id
            val newsMap = hashMapOf(
                "id" to idToSave,
                "titleEn" to newsItem.titleEn,
                "titleAr" to newsItem.titleAr,
                "excerptEn" to newsItem.excerptEn,
                "excerptAr" to newsItem.excerptAr,
                "contentEn" to (newsItem.contentEn ?: ""),
                "contentAr" to (newsItem.contentAr ?: ""),
                "imageUrl" to newsItem.imageUrl,
                "date" to newsItem.date,
                "visible" to newsItem.visible,
                "createdAt" to newsItem.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            docRef.set(newsMap).awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteNewsItem(id: String): Result<Unit> {
        return try {
            firestore.collection("news").document(id).delete().awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDocToNewsItem(doc: DocumentSnapshot): NewsItem? {
        return try {
            NewsItem(
                id = doc.getString("id") ?: doc.id,
                titleEn = doc.getString("titleEn") ?: "",
                titleAr = doc.getString("titleAr") ?: "",
                excerptEn = doc.getString("excerptEn") ?: "",
                excerptAr = doc.getString("excerptAr") ?: "",
                contentEn = doc.getString("contentEn"),
                contentAr = doc.getString("contentAr"),
                imageUrl = doc.getString("imageUrl") ?: "",
                date = doc.getString("date") ?: "",
                visible = doc.getBoolean("visible") ?: true,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }
}

class FirebaseFilesRepository : FilesRepository {
    private val firestore get() = FirebaseFirestore.getInstance()

    override suspend fun getFilesList(includeHidden: Boolean): List<FileItem> {
        return try {
            val collection = firestore.collection("files")
            val query = if (includeHidden) {
                collection.orderBy("createdAt", Query.Direction.DESCENDING)
            } else {
                collection.whereEqualTo("visible", true)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            }
            val snapshot = query.get().awaitResult()
            snapshot.documents.mapNotNull { doc ->
                mapDocToFileItem(doc)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveFileItem(fileItem: FileItem): Result<Unit> {
        return try {
            val docRef = if (fileItem.id.isEmpty()) {
                firestore.collection("files").document()
            } else {
                firestore.collection("files").document(fileItem.id)
            }
            val idToSave = docRef.id
            val fileMap = hashMapOf(
                "id" to idToSave,
                "titleEn" to fileItem.titleEn,
                "titleAr" to fileItem.titleAr,
                "descriptionEn" to fileItem.descriptionEn,
                "descriptionAr" to fileItem.descriptionAr,
                "imageUrl" to fileItem.imageUrl,
                "videoUrl" to fileItem.videoUrl,
                "downloadUrl" to fileItem.downloadUrl,
                "visible" to fileItem.visible,
                "createdAt" to fileItem.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            docRef.set(fileMap).awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteFileItem(id: String): Result<Unit> {
        return try {
            firestore.collection("files").document(id).delete().awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDocToFileItem(doc: DocumentSnapshot): FileItem? {
        return try {
            FileItem(
                id = doc.getString("id") ?: doc.id,
                titleEn = doc.getString("titleEn") ?: "",
                titleAr = doc.getString("titleAr") ?: "",
                descriptionEn = doc.getString("descriptionEn") ?: "",
                descriptionAr = doc.getString("descriptionAr") ?: "",
                imageUrl = doc.getString("imageUrl") ?: "",
                videoUrl = doc.getString("videoUrl") ?: "",
                downloadUrl = doc.getString("downloadUrl") ?: "",
                visible = doc.getBoolean("visible") ?: true,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }
}

class FirebaseSocialLinksRepository : SocialLinksRepository {
    private val firestore get() = FirebaseFirestore.getInstance()

    override suspend fun getSocialLinks(includeHidden: Boolean): List<SocialLinkItem> {
        return try {
            val collection = firestore.collection("socialLinks")
            val query = if (includeHidden) {
                collection.orderBy("createdAt", Query.Direction.DESCENDING)
            } else {
                collection.whereEqualTo("visible", true)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
            }
            val snapshot = query.get().awaitResult()
            snapshot.documents.mapNotNull { doc ->
                mapDocToSocialLink(doc)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    override suspend fun saveSocialLink(link: SocialLinkItem): Result<Unit> {
        return try {
            val docRef = if (link.id.isEmpty()) {
                firestore.collection("socialLinks").document()
            } else {
                firestore.collection("socialLinks").document(link.id)
            }
            val idToSave = docRef.id
            val linkMap = hashMapOf(
                "id" to idToSave,
                "platform" to link.platform,
                "url" to link.url,
                "visible" to link.visible,
                "createdAt" to link.createdAt,
                "updatedAt" to System.currentTimeMillis()
            )
            docRef.set(linkMap).awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteSocialLink(id: String): Result<Unit> {
        return try {
            firestore.collection("socialLinks").document(id).delete().awaitResult()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun mapDocToSocialLink(doc: DocumentSnapshot): SocialLinkItem? {
        return try {
            SocialLinkItem(
                id = doc.getString("id") ?: doc.id,
                platform = doc.getString("platform") ?: "",
                url = doc.getString("url") ?: "",
                visible = doc.getBoolean("visible") ?: true,
                createdAt = doc.getLong("createdAt") ?: System.currentTimeMillis(),
                updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            null
        }
    }
}
