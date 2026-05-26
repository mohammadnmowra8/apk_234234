# MohCode - Premium Developer Hub (Android App)

MohCode is a high-fidelity, Native Android application with Jetpack Compose featuring an Ultra-Dark theme. It operates as a developer platform where users can view coding resource files, download utilities, stream videos, read platform news, join social links, and log in to a secure Admin Dashboard to perform CRUD operations (add, edit, visibility toggles, deletions) on all resources.

---

## 🎨 Design System & Theme Specifications
- **Background Base Tint**: Deep Charcoal / Pure Black (`#070707`)
- **Card Background & Panels**: Sleek Matte Obsidian (`#131313` / `#1E1E1E`)
- **Branding Accents**: Vibrant Electric Orange (`#FF7A1A` / `#FFA65E`)
- **Card Borders**: High-Contrast Translucent Orange Outlines
- **Adaptive RTL Support**: Dynamic Arabic-to-English translation with layout realignment (LTR ↔ RTL) on-the-fly inside the app.

---

## ⚙️ Offline Simulation Fail-Safe (Zero Configuration Setup)
To allow testing immediately inside the streaming Android Emulator:
- **Auto-Detection Engine**: The app checks if your Firebase configuration is present and valid on boot.
- **Fail-Safe Fallback**: If `google-services.json` is not present, **the app activates a simulated memory database with real-time state manipulation.** All creations, edits, visibility toggles, and deletions will work instantly in memory.

---

## 🚀 Firebase Setup Guide

Follow these steps to connect MohCode to your own Cloud Firebase instance:

### 1. Register Android App
1. Go to [Firebase Console](https://console.firebase.google.com/).
2. Create a new project named `MohCode`.
3. Add an Android Application to the project.
4. Set the **Android Package Name** (Application ID) to:
   * **`com.aistudio.mohcode.whkaxp`**
5. Download your **`google-services.json`** file and place it in the application's code directory:
   * **Location**: `/app/google-services.json`

### 2. Enable Authentication (Email/Password)
1. Go to the **Build > Authentication** section in the Firebase Console.
2. Click **Get Started**, choose the **Sign-in method** tab.
3. Enable **Email/Password** as a sign-in provider, and save changes.

### 3. Create Firestore DB and Seed Data
1. Go to the **Build > Firestore Database** section.
2. Click **Create Database** and configure location.
3. **Important (Admins register)**: Add an admin user document under a collection named `admins` with a custom document ID matching the user's Auth User UID.

#### Collection: `admins`
* **Document ID**: `YOUR_FIREBASE_AUTH_UID` (Obtain this from Firebase Auth after signing up/creating an account)
* **Fields**:
  * `email`: `"admin@mohcode.com" // String`
  * `role`: `"admin" // String`

---

## 🔒 Firestore Security Rules

Copy-paste these rules into the **Firestore > Rules** tab to enforce strict access control:

```javascript
rules_version = '2';

service cloud.firestore {
  match /databases/{database}/documents {
    
    // Helper check to verify if the requesting client is an Admin document
    function isAdmin() {
      return request.auth != null && 
        exists(/databases/$(database)/documents/admins/$(request.auth.uid)) &&
        get(/databases/$(database)/documents/admins/$(request.auth.uid)).data.role == "admin";
    }

    // Public Collections: news, files, socialLinks
    match /news/{document} {
      allow read: if request.auth != null || resource.data.visible == true || isAdmin();
      allow write: if isAdmin();
    }
    
    match /files/{document} {
      allow read: if request.auth != null || resource.data.visible == true || isAdmin();
      allow write: if isAdmin();
    }
    
    match /socialLinks/{document} {
      allow read: if request.auth != null || resource.data.visible == true || isAdmin();
      allow write: if isAdmin();
    }

    // Admins metadata collection is protected
    match /admins/{uid} {
      allow read: if request.auth != null && request.auth.uid == uid;
      allow write: if false; // Only manageable from backend or console
    }
  }
}
```

---

## 🗄️ Firebase Storage Rules

Copy-paste these rules into the **Storage > Rules** tab if enabling picture uploads:

```javascript
rules_version = '2';

service firebase.storage {
  match /b/{bucket}/o {
    match /{allPaths=**} {
      // Allows anyone to view stored screenshots/artwork, but block uploads to authenticated Admins only.
      allow read: if true;
      allow write: if request.auth != null && 
        firestore.exists(/databases/(default)/documents/admins/$(request.auth.uid));
    }
  }
}
```

---

## 📊 Database JSON Seed Data Examples

Use the following structures to populate your database collections in Cloud Firestore:

### Collection: `news`
```json
{
  "news_1": {
    "id": "news_1",
    "titleEn": "New Jetpack Compose Course Released!",
    "titleAr": "إطلاق كورس الجيت باك كومبوز الجديد!",
    "excerptEn": "Dive deep into modern declarative UI on Android with MohCode's newest hand-on program.",
    "excerptAr": "انغمس في بناء واجهات المستخدم الحديثة على نظام أندرويد مع كورس MohCode الجديد.",
    "contentEn": "We are thrilled to launch our newest masterclass on Jetpack Compose. This course covers state management, custom layouts, animations, and clean architecture practices inside real production-grade applications.",
    "contentAr": "يسعدنا جداً إطلاق كورسنّا الاحترافي الجديد الخاص بالجيت باك كومبوز. يغطي هذا الكورس إدارة الحالات، الواجهات المخصصة، الرسوم المتحركة، وأحدث ممارسات الهيكلية النظيفة.",
    "imageUrl": "https://images.unsplash.com/photo-1607799279861-4dd421887fb3",
    "date": "2026-05-20",
    "visible": true,
    "createdAt": 1779296000000,
    "updatedAt": 1779296000000
  }
}
```

### Collection: `files`
```json
{
  "file_1": {
    "id": "file_1",
    "titleEn": "MohCode Admin Panel Starter Kit",
    "titleAr": "قالب لوحة تحكم MohCode الاحترافية",
    "descriptionEn": "A comprehensive Jetpack Compose startup package embedded with Material 3 components, navigation, and pre-integrated dark parameters.",
    "descriptionAr": "حزمة تشغيل متكاملة من جيت باك كومبوز مجهزة مسبقاً بمكونات ماتيريال 3، التنقل المتقدم، وإعدادات الثيم الداكن.",
    "imageUrl": "https://images.unsplash.com/photo-1531403009284-440f080d1e12",
    "videoUrl": "https://www.w3schools.com/html/mov_bbb.mp4",
    "downloadUrl": "https://github.com/mohammadnmowra111/mohcode-starter/archive/refs/heads/main.zip",
    "visible": true,
    "createdAt": 1779296000000,
    "updatedAt": 1779296000000
  }
}
```

### Collection: `socialLinks`
```json
{
  "social_1": {
    "id": "social_1",
    "platform": "Twitter",
    "url": "https://twitter.com/mohcode",
    "visible": true,
    "createdAt": 1779296000000,
    "updatedAt": 1779296000000
  }
}
```
