# GboxMail360 📧

A powerful Android application for sending bulk personalized emails using Gmail API with advanced features like HTML templates, contact management, and campaign tracking.

## 🚀 Features

- **Google Sign-In Authentication** - Secure OAuth2 authentication with Firebase
- **Bulk Email Campaigns** - Send personalized emails to multiple recipients
- **HTML Email Support** - Rich text formatting with HTML templates
- **Template Management** - Create, edit, and save email templates
- **Contact Management** - Import contacts from CSV/Excel files
- **Gmail Contact Sync** - Fetch contacts directly from Gmail
- **Personalization** - Use placeholders like `{{email}}` for dynamic content
- **Campaign Delay** - Set custom delays between emails
- **Email Preview** - Preview HTML emails before sending
- **ObjectBox Database** - Fast local storage for contacts and templates

## 📱 Screenshots

[Add screenshots here]

## 🛠️ Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM
- **Database:** ObjectBox
- **Authentication:** Firebase Auth + Google Sign-In
- **Email API:** Gmail API
- **Build System:** Gradle (Kotlin DSL)

## 📋 Prerequisites

- Android Studio Hedgehog or later
- Android SDK 28 or higher
- Google Cloud Console project with Gmail API enabled
- Firebase project configured

## 🔧 Setup Instructions

### 1. Clone the Repository

```bash
git clone https://github.com/abuzershaikh/GboxMail360.git
cd GboxMail360
```

### 2. Firebase Configuration

1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com)
2. Add an Android app with package name: `com.bulkemailsend.gboxmail360`
3. Download `google-services.json` and place it in `app/` directory
4. Enable **Google Sign-In** in Firebase Authentication

### 3. Google Cloud Console Setup

1. Go to [Google Cloud Console](https://console.cloud.google.com)
2. Enable **Gmail API**
3. Create OAuth 2.0 credentials:
   - Application type: Android
   - Package name: `com.bulkemailsend.gboxmail360`
   - SHA-1 certificate fingerprint: (Get from `./gradlew signingReport`)

### 4. Get SHA-1 Certificate

```bash
./gradlew signingReport
```

Copy the SHA-1 fingerprint and add it to:
- Firebase Console → Project Settings → Your App → Add Fingerprint
- Google Cloud Console → Credentials → OAuth Client

### 5. Build and Run

```bash
./gradlew assembleDebug
./gradlew installDebug
```

## 📦 Dependencies

```kotlin
// Firebase & Google Sign-In
implementation("com.google.firebase:firebase-auth-ktx")
implementation("com.google.android.gms:play-services-auth")

// Gmail API
implementation("com.google.api-client:google-api-client-android:2.8.1")
implementation("com.google.apis:google-api-services-gmail:v1-rev20220404-2.0.0")

// ObjectBox Database
implementation("io.objectbox:objectbox-kotlin")

// Jetpack Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.activity:activity-compose")

// Excel/CSV Support
implementation("org.apache.poi:poi:5.2.5")
implementation("com.opencsv:opencsv:5.9")
```

## 🔐 Security Notes

⚠️ **Important:** Never commit these files to version control:
- `google-services.json`
- `*.keystore` files
- `local.properties`
- API keys

These files are already added to `.gitignore`.

## 📖 Usage

1. **Sign In** - Use Google Sign-In to authenticate
2. **Create Template** - Design your email template with HTML
3. **Add Contacts** - Import from CSV/Excel or sync from Gmail
4. **Create Campaign** - Select template, contacts, and configure settings
5. **Send Emails** - Start campaign and track progress

## 🎯 Placeholder Support

Use these placeholders in your email templates:
- `{{email}}` - Recipient's email address
- More placeholders can be added as needed

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Developer

**Abuzer Shaikhar**
- GitHub: [@abuzershaikh](https://github.com/abuzershaikh)
- Email: abuzershaikhar@gmail.com

## 🤝 Contributing

Contributions, issues, and feature requests are welcome!

## ⭐ Show your support

Give a ⭐️ if this project helped you!

## 📝 Changelog

### Version 1.0.0 (Initial Release)
- Google Sign-In authentication
- Bulk email sending with Gmail API
- HTML template support
- Contact management
- Campaign tracking
- ObjectBox database integration

---

Made with ❤️ by Abuzer Shaikhar
