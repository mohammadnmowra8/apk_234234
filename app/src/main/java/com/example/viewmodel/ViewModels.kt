package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.AdminUser
import com.example.model.FileItem
import com.example.model.NewsItem
import com.example.model.SocialLinkItem
import com.example.repository.RepositoryProvider
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Unified UI State for MVVM architecture.
sealed interface UiState<out T> {
    object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
    object Empty : UiState<Nothing>
}

// ---------------------------------------------------------
// AuthViewModel
// ---------------------------------------------------------
class AuthViewModel : ViewModel() {
    private val repository get() = RepositoryProvider.authRepository

    private val _currentUser = MutableStateFlow<AdminUser?>(null)
    val currentUser: StateFlow<AdminUser?> = _currentUser.asStateFlow()

    private val _loginState = MutableStateFlow<UiState<AdminUser>?>(null)
    val loginState: StateFlow<UiState<AdminUser>?> = _loginState.asStateFlow()

    private val _forgotPasswordState = MutableStateFlow<Result<String>?>(null)
    val forgotPasswordState: StateFlow<Result<String>?> = _forgotPasswordState.asStateFlow()

    init {
        checkCurrentUser()
    }

    fun checkCurrentUser() {
        viewModelScope.launch {
            _currentUser.value = repository.getCurrentUser()
        }
    }

    fun validateEmail(email: String): Boolean {
        return email.isNotBlank() && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    fun login(email: String, password: String) {
        if (!validateEmail(email)) {
            _loginState.value = UiState.Error("الرجاء إدخال بريد إلكتروني صحيح / Please enter a valid email address.")
            return
        }
        if (password.isBlank()) {
            _loginState.value = UiState.Error("كلمة المرور مطلوبة / Password cannot be blank.")
            return
        }

        _loginState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            result.onSuccess { admin ->
                _currentUser.value = admin
                _loginState.value = UiState.Success(admin)
            }.onFailure { exception ->
                _loginState.value = UiState.Error(exception.localizedMessage ?: "فشل تسجيل الدخول / Authentication failed.")
            }
        }
    }

    fun resetLoginState() {
        _loginState.value = null
    }

    fun sendForgotPasswordEmail(email: String) {
        if (!validateEmail(email)) {
            _forgotPasswordState.value = Result.failure(Exception("البريد الإلكتروني المدخل غير صحيح / Invalid email address."))
            return
        }
        viewModelScope.launch {
            val result = repository.resetPassword(email)
            result.onSuccess {
                _forgotPasswordState.value = Result.success("تم إرسال رابط استعادة كلمة المرور / Password reset email sent.")
            }.onFailure { exception ->
                _forgotPasswordState.value = Result.failure(exception)
            }
        }
    }

    fun clearForgotPasswordState() {
        _forgotPasswordState.value = null
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentUser.value = null
            _loginState.value = null
        }
    }
}

// ---------------------------------------------------------
// HomeViewModel
// ---------------------------------------------------------
class HomeViewModel : ViewModel() {
    private val filesRepo get() = RepositoryProvider.filesRepository
    private val socialRepo get() = RepositoryProvider.socialLinksRepository

    private val _filesState = MutableStateFlow<UiState<List<FileItem>>>(UiState.Loading)
    val filesState: StateFlow<UiState<List<FileItem>>> = _filesState.asStateFlow()

    private val _socialLinksState = MutableStateFlow<List<SocialLinkItem>>(emptyList())
    val socialLinksState: StateFlow<List<SocialLinkItem>> = _socialLinksState.asStateFlow()

    init {
        loadData()
    }

    fun loadData() {
        _filesState.value = UiState.Loading
        viewModelScope.launch {
            try {
                // Fetch public visible items
                val files = filesRepo.getFilesList(includeHidden = false)
                val links = socialRepo.getSocialLinks(includeHidden = false)
                
                _socialLinksState.value = links
                
                if (files.isEmpty()) {
                    _filesState.value = UiState.Empty
                } else {
                    _filesState.value = UiState.Success(files)
                }
            } catch (e: Exception) {
                _filesState.value = UiState.Error(e.localizedMessage ?: "حدث خطأ غير متوقع / Unable to fetch content.")
            }
        }
    }
}

// ---------------------------------------------------------
// NewsViewModel
// ---------------------------------------------------------
class NewsViewModel : ViewModel() {
    private val repository get() = RepositoryProvider.newsRepository

    private val _newsState = MutableStateFlow<UiState<List<NewsItem>>>(UiState.Loading)
    val newsState: StateFlow<UiState<List<NewsItem>>> = _newsState.asStateFlow()

    private val _selectedNewsDetail = MutableStateFlow<UiState<NewsItem>>(UiState.Loading)
    val selectedNewsDetail: StateFlow<UiState<NewsItem>> = _selectedNewsDetail.asStateFlow()

    init {
        loadNews()
    }

    fun loadNews() {
        _newsState.value = UiState.Loading
        viewModelScope.launch {
            try {
                // Fetch public visible news items sorted by date/created desc
                val news = repository.getNewsList(includeHidden = false)
                if (news.isEmpty()) {
                    _newsState.value = UiState.Empty
                } else {
                    _newsState.value = UiState.Success(news)
                }
            } catch (e: Exception) {
                _newsState.value = UiState.Error(e.localizedMessage ?: "فشل تحميل الأخبار / Unable to load news feed.")
            }
        }
    }

    fun selectNewsItemById(id: String) {
        _selectedNewsDetail.value = UiState.Loading
        viewModelScope.launch {
            val item = repository.getNewsItem(id)
            if (item != null) {
                _selectedNewsDetail.value = UiState.Success(item)
            } else {
                _selectedNewsDetail.value = UiState.Error("الخبر غير متوفر / Article not found.")
            }
        }
    }
}

// ---------------------------------------------------------
// DashboardViewModel
// ---------------------------------------------------------
class DashboardViewModel : ViewModel() {
    private val newsRepo get() = RepositoryProvider.newsRepository
    private val filesRepo get() = RepositoryProvider.filesRepository
    private val socialRepo get() = RepositoryProvider.socialLinksRepository

    private val _newsList = MutableStateFlow<List<NewsItem>>(emptyList())
    val newsList: StateFlow<List<NewsItem>> = _newsList.asStateFlow()

    private val _filesList = MutableStateFlow<List<FileItem>>(emptyList())
    val filesList: StateFlow<List<FileItem>> = _filesList.asStateFlow()

    private val _socialLinks = MutableStateFlow<List<SocialLinkItem>>(emptyList())
    val socialLinks: StateFlow<List<SocialLinkItem>> = _socialLinks.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _uiMessages = MutableSharedFlow<String>()
    val uiMessages: SharedFlow<String> = _uiMessages.asSharedFlow()

    init {
        loadAllData()
    }

    fun loadAllData() {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                _newsList.value = newsRepo.getNewsList(includeHidden = true)
                _filesList.value = filesRepo.getFilesList(includeHidden = true)
                _socialLinks.value = socialRepo.getSocialLinks(includeHidden = true)
            } catch (e: Exception) {
                _uiMessages.emit("خطأ متجر البيانات / Resource loads failed: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    // --- News Actions ---
    fun saveNewsItem(newsItem: NewsItem) {
        if (newsItem.titleEn.isBlank() || newsItem.titleAr.isBlank()) {
            viewModelScope.launch { _uiMessages.emit("الحقول مطلوبة باللغتين / Titles in both languages are mandatory.") }
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = newsRepo.saveNewsItem(newsItem)
            result.onSuccess {
                _uiMessages.emit("تم حفظ الخبر بنجاح / News article saved successfully.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("حدث خطأ أثناء الحفظ / Save failed: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun deleteNewsItem(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = newsRepo.deleteNewsItem(id)
            result.onSuccess {
                _uiMessages.emit("تم حذف الخبر بنجاح / News article deleted successfully.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("فشل الحذف / Delete failed: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun toggleNewsVisibility(item: NewsItem) {
        saveNewsItem(item.copy(visible = !item.visible))
    }

    // --- Files Actions ---
    fun saveFileItem(fileItem: FileItem) {
        if (fileItem.titleEn.isBlank() || fileItem.titleAr.isBlank()) {
            viewModelScope.launch { _uiMessages.emit("العناوين مطلوبة باللغتين / Download titles are mandatory in both languages.") }
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = filesRepo.saveFileItem(fileItem)
            result.onSuccess {
                _uiMessages.emit("تم حفظ الملف بنجاح / File record stored successfully.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("فشل حفظ الملف / File save failure: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun deleteFileItem(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = filesRepo.deleteFileItem(id)
            result.onSuccess {
                _uiMessages.emit("تم حذف الملف بنجاح / File deleted.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("فشل حذف الملف / Error deleting file: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun toggleFileVisibility(item: FileItem) {
        saveFileItem(item.copy(visible = !item.visible))
    }

    // --- Social Links Actions ---
    fun saveSocialLink(link: SocialLinkItem) {
        if (link.platform.isBlank() || link.url.isBlank()) {
            viewModelScope.launch { _uiMessages.emit("الرجاء توفير المنصة والرابط / Platform type and Link URL are mandatory.") }
            return
        }
        _isLoading.value = true
        viewModelScope.launch {
            val result = socialRepo.saveSocialLink(link)
            result.onSuccess {
                _uiMessages.emit("تم حفظ الرابط بنجاح / Social link saved successfully.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("فشل الحفظ / Save failed: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun deleteSocialLink(id: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = socialRepo.deleteSocialLink(id)
            result.onSuccess {
                _uiMessages.emit("تم حذف الرابط / Link deleted.")
                loadAllData()
            }.onFailure {
                _uiMessages.emit("فشل حذف الرابط / Error deleting link: ${it.localizedMessage}")
                _isLoading.value = false
            }
        }
    }

    fun toggleSocialLinkVisibility(item: SocialLinkItem) {
        saveSocialLink(item.copy(visible = !item.visible))
    }
}
