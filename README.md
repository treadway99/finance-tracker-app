# Finance Tracker App

A comprehensive personal finance management application built with Kotlin, Jetpack Compose, Room Database, and Firebase.

## 🌟 Features

### Core Features
- **User Authentication**
  - Email/Password authentication
  - Google Sign-In
  - Biometric authentication (Fingerprint/Face ID)
  - Password reset functionality

- **Transaction Management**
  - Add, edit, and delete income/expense transactions
  - Categorize transactions with custom or default categories
  - Add notes, payment methods, and tags
  - Set recurring transactions (daily, weekly, monthly, yearly)
  - Filter and search transactions

- **Budget Planning**
  - Set monthly budgets per category
  - Real-time budget tracking
  - Alert notifications when approaching budget limits
  - Budget utilization visualization

- **Categories**
  - Default categories (Food, Transportation, Shopping, etc.)
  - Create custom categories with icons and colors
  - Income and expense category types

### Analytics & Reports
- **Spending Breakdown**: Pie charts showing spending by category
- **Income vs Expense**: Bar/line charts comparing monthly income and expenses
- **Trends**: Visualize spending patterns over time
- **Export Options**: Export data to CSV, Excel, or PDF

### Financial Tools
- **Debt Tracker**: Manage borrowed and lent money with due dates
- **Savings Goals**: Set and track savings goals with progress indicators
- **Bill Reminders**: Get notifications for upcoming bills
- **Currency Converter**: Real-time currency conversion (optional)

### Cloud & Sync
- **Firebase Firestore**: Cloud data synchronization
- **Multi-device Support**: Access data from any device
- **Offline Mode**: Full functionality with local Room database
- **Auto-sync**: Automatic cloud synchronization when online

### Security
- **Biometric Lock**: Secure app with fingerprint or face recognition
- **Encrypted Storage**: SQLCipher support for sensitive data (optional)
- **Backup & Restore**: Encrypted backups to Google Drive

## 🏗️ Architecture

### Tech Stack
- **Language**: Kotlin
- **UI**: Jetpack Compose + Material 3
- **Architecture**: MVVM (Model-View-ViewModel)
- **Dependency Injection**: Hilt
- **Local Database**: Room
- **Cloud Backend**: Firebase (Auth, Firestore, Storage, Cloud Messaging)
- **Asynchronous**: Kotlin Coroutines + Flow
- **Navigation**: Jetpack Navigation Compose

### Project Structure
```
app/
├── data/
│   ├── local/
│   │   ├── dao/           # Room DAOs
│   │   ├── entity/        # Room Entities
│   │   ├── FinanceDatabase.kt
│   │   └── Converters.kt
│   └── repository/        # Repository implementations
├── domain/
│   ├── model/            # Domain models
│   └── repository/       # Repository interfaces
├── di/                   # Hilt modules
├── presentation/
│   ├── screens/          # Compose UI screens
│   ├── viewmodel/        # ViewModels
│   ├── theme/            # App theme & styling
│   └── navigation/       # Navigation setup
├── services/            # Background services
└── util/                # Utility classes
```

## 🚀 Getting Started

### Prerequisites
- Android Studio Hedgehog or later
- JDK 17
- Android SDK (minimum API 26, target API 34)
- Firebase project setup

### Firebase Setup
1. Create a Firebase project at [Firebase Console](https://console.firebase.google.com/)
2. Add an Android app to your Firebase project
3. Download `google-services.json`
4. Place it in the `app/` directory
5. Enable the following services:
   - Authentication (Email/Password, Google)
   - Cloud Firestore
   - Cloud Storage
   - Cloud Messaging (optional)

### Installation
1. Clone the repository:
   ```bash
   git clone https://github.com/yourusername/finance-tracker.git
   cd finance-tracker
   ```

2. Open the project in Android Studio

3. Update `google-services.json` with your Firebase configuration

4. Sync Gradle and build the project

5. Run the app on an emulator or physical device

## 📱 Screens

### Authentication
- **Login Screen**: Email/password and Google sign-in
- **Register Screen**: New user registration
- **Forgot Password**: Password reset via email

### Main App
- **Home**: Dashboard with balance overview and recent transactions
- **Reports**: Analytics with charts and spending breakdowns
- **Budgets**: Budget management and tracking
- **Settings**: App preferences and account management

## 🎨 UI/UX Features

- **Material 3 Design**: Modern, clean interface
- **Dark/Light Mode**: System-based or manual theme switching
- **Dynamic Colors**: Material You support (Android 12+)
- **Animations**: Smooth transitions and interactions
- **Accessibility**: TalkBack support, scalable fonts
- **Bottom Navigation**: Easy access to main sections
- **FAB**: Quick add transaction button

## 🔐 Security Features

- Firebase Authentication with email verification
- Biometric authentication for app lock
- Secure data transmission with HTTPS
- Optional encrypted local database (SQLCipher)
- Token-based API authentication

## 📊 Database Schema

### Room Entities
- `TransactionEntity`: Income/expense records
- `CategoryEntity`: Transaction categories
- `BudgetEntity`: Budget definitions
- `DebtEntity`: Debt tracking
- `SavingsGoalEntity`: Savings goals
- `BillReminderEntity`: Bill reminders
- `UserEntity`: User preferences

## 🔄 Sync Strategy

1. **Local-first**: All operations work offline
2. **Background sync**: Automatic sync when network available
3. **Conflict resolution**: Last-write-wins strategy
4. **Optimistic updates**: Immediate UI updates, sync in background

## 📦 Dependencies

Key libraries used:
- Jetpack Compose (UI)
- Room (Local database)
- Hilt (Dependency injection)
- Firebase (Backend services)
- Coroutines & Flow (Async operations)
- Vico (Charts)
- Apache POI (Excel export)
- OpenCSV (CSV export)
- iText7 (PDF generation)

## 🧪 Testing

```bash
# Run unit tests
./gradlew test

# Run instrumented tests
./gradlew connectedAndroidTest
```

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

## 📧 Contact

For questions or support, please open an issue on GitHub.

## 🙏 Acknowledgments

- Material Design 3 guidelines
- Firebase documentation
- Jetpack Compose samples
- Android developer community

---

**Note**: This is a sample finance management application. For production use, ensure proper security audits and compliance with financial data regulations.
