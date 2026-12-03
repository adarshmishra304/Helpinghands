# 🤝 Helping Hands

**Helping Hands** is a native Android app that connects people who need financial help (**Beneficiaries**) with people willing to give it (**Donors**), with every request reviewed by a platform moderator (**Admin**) before it goes public.

Everything runs on-device: accounts, requests and donations are stored in a local SQLite database, so there is no backend to set up.

![Platform](https://img.shields.io/badge/platform-Android-3DDC84?logo=android&logoColor=white)
![Language](https://img.shields.io/badge/language-Java-orange)
![Min SDK](https://img.shields.io/badge/minSdk-25-blue)
![Target SDK](https://img.shields.io/badge/targetSdk-37-blue)
![Database](https://img.shields.io/badge/database-SQLite-003B57?logo=sqlite&logoColor=white)

---

## 📑 Table of Contents

- [How It Works](#-how-it-works)
- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Getting Started](#-getting-started)
- [Creating the First Admin Account](#-creating-the-first-admin-account)
- [Using the App](#-using-the-app)
- [Project Structure](#-project-structure)
- [Database Schema](#-database-schema)
- [Screens & Navigation](#-screens--navigation)
- [Business Rules](#-business-rules)
- [Theming](#-theming)
- [Testing](#-testing)
- [Known Limitations](#-known-limitations)
- [Roadmap](#-roadmap)
- [Contributing](#-contributing)
- [License](#-license)

---

## 🔄 How It Works

```
 Beneficiary                    Admin                       Donor
 ───────────                    ─────                       ─────
 Creates a request  ─────►  Reviews request
 (title, details,            ├─ Approve ─────────────►  Sees it under "Browse"
  amount needed)             └─ Reject (with note)          │
        ▲                                                   ▼
        │                                              Donates an amount
        │                                                   │
        └──────── Progress bar updates ◄────────────────────┘
                  (₹ collected / ₹ needed)
```

1. A **Beneficiary** registers and submits an assistance request with a target amount.
2. The request starts as `PENDING`. An **Admin** approves or rejects it and can leave a note.
3. Only `APPROVED` requests are visible to **Donors**, who can contribute any amount up to what is still needed.
4. Everyone sees funding progress; Admins see every donation on the platform.

---

## ✨ Features

### 👤 Beneficiary
- Register and log in as a Beneficiary
- Create assistance requests (title, description, amount needed in ₹)
- Track all of your own requests with their status (`PENDING`, `APPROVED`, `REJECTED`)
- See funding progress for each request (collected vs. target, with a progress bar)
- View your profile and log out

### 💝 Donor
- Register and log in as a Donor
- Browse all approved requests from the community
- Donate to a request, with validation so you can't over-fund it
- Personal dashboard showing total donated and number of donations
- Full donation history, including which request and beneficiary each donation went to
- View your profile and log out

### 🛡️ Admin
- Admin-only account type (cannot be selected on the public registration screen)
- Review every submitted request along with the beneficiary's name and email
- Approve or reject pending requests and attach an admin note
- Platform-wide donation overview: total amount raised, total donation count, and a list of every donation with donor and request

### 🔐 Security & Data
- Passwords are hashed with **SHA-256** before being stored; plain-text passwords are never saved
- Email is normalised (trimmed and lower-cased) and enforced `UNIQUE`
- Role is restricted at the database level to `DONOR`, `BENEFICIARY` or `ADMIN` via a `CHECK` constraint
- Donations are recorded inside a **SQLite transaction** so the amount check and the insert happen atomically
- Input validation on all forms (email format, 10-digit phone, 8+ character password, positive amounts)

---

## 🛠️ Tech Stack

| Area | Technology |
| --- | --- |
| Language | Java (source/target compatibility 11) |
| UI | Android XML layouts, Material Components (Material 3 DayNight theme) |
| Navigation | `BottomNavigationView`, explicit `Intent`s with extras |
| Persistence | SQLite via `SQLiteOpenHelper` |
| Build | Gradle (Kotlin DSL), version catalog (`libs.versions.toml`) |
| Android Gradle Plugin | 9.4.1 |
| Gradle Wrapper | 9.6.0 |
| Compile / Target SDK | 37 |
| Min SDK | 25 (Android 7.1) |
| Testing | JUnit 4.13.2, AndroidX Test (JUnit ext 1.3.0), Espresso 3.7.0 |

Key libraries: `androidx.appcompat` 1.8.0, `com.google.android.material` 1.14.0, `androidx.constraintlayout` 2.2.2, `androidx.activity-ktx` 1.13.0.

---

## 🚀 Getting Started

### Prerequisites

- **Android Studio**, recent stable release (the project uses AGP 9.x, so keep Android Studio up to date)
- **JDK**: Android Studio's bundled JDK works. The Gradle daemon JVM criteria in `gradle/gradle-daemon-jvm.properties` request a newer JDK and the Foojay toolchain resolver can download it automatically
- **Android SDK Platform 37** and matching build tools (Android Studio will offer to install them)
- An Android emulator or physical device running **Android 7.1 (API 25) or higher**
- Internet access on first sync, to download Gradle and dependencies

### Installation

```bash
# 1. Get the code
git clone https://github.com/adarshmishra304/Helpinghands.git
cd Helpinghands

# 2. Build a debug APK from the command line (optional)
./gradlew assembleDebug        # macOS / Linux
gradlew.bat assembleDebug      # Windows
```

Or in Android Studio:

1. **File → Open** and select the project folder.
2. Wait for **Gradle sync** to finish.
3. Pick an emulator or connected device.
4. Click **Run ▶** (`Shift + F10`).

The debug APK is written to `app/build/outputs/apk/debug/`.

### Useful Gradle commands

```bash
./gradlew assembleDebug            # build debug APK
./gradlew installDebug             # build and install on a connected device
./gradlew test                     # run local unit tests
./gradlew connectedAndroidTest     # run instrumented tests (device/emulator required)
./gradlew clean                    # clean build outputs
```

---

## 🔑 Creating the First Admin Account

For safety, the public registration screen only offers **Donor** and **Beneficiary**. There is no default admin, so you create one using the built-in setup screen.

1. Open `app/src/main/java/com/example/helpinghands/activities/MainActivity.java`.
2. Find the commented-out block under `// Admin privileges` and **uncomment** it:

   ```java
   startActivity(new Intent(
           MainActivity.this,
           AdminSetupActivity.class
   ));
   ```
3. Run the app. It opens the **Admin Setup** screen first. Enter a name, email, 10-digit phone number and a password (8+ characters), then tap **Create Admin**.
4. **Re-comment that block** and run the app again. Leaving it enabled would let anyone who installs the app create an admin account.
5. Log in with the admin email and password.

> ⚠️ Don't ship a build with the admin setup launch enabled. See [Known Limitations](#-known-limitations).

---

## 📱 Using the App

### As a Beneficiary
1. **Register** → choose *Beneficiary*.
2. **Log in** to reach the Beneficiary dashboard.
3. Tap **Create Request**, fill in the title, description and amount, and submit.
4. Open **My Requests** to follow its status and funding progress.

### As an Admin
1. **Log in** with your admin account.
2. Open **Manage Requests**, review pending requests, and tap **Approve** or **Reject**.
3. Open **View Donations** to see the platform totals and every donation.

### As a Donor
1. **Register** → choose *Donor*.
2. **Log in** to reach the Donor dashboard.
3. Tap **Explore Requests**, choose a request and tap **Donate**.
4. Enter an amount and confirm. Check **History** to review your giving.

---

## 📁 Project Structure

```
Helpinghands/
├── build.gradle.kts                 # Root build file
├── settings.gradle.kts              # Project name & repositories
├── gradle.properties
├── gradle/
│   ├── libs.versions.toml           # Version catalog (dependencies & plugins)
│   ├── gradle-daemon-jvm.properties # Daemon JVM toolchain criteria
│   └── wrapper/                     # Gradle wrapper (9.6.0)
└── app/
    ├── build.gradle.kts             # App module config
    └── src/
        ├── main/
        │   ├── AndroidManifest.xml
        │   ├── java/com/example/helpinghands/
        │   │   ├── activities/      # All screens (see table below)
        │   │   └── database/
        │   │       └── DatabaseHelper.java   # Schema + all data access
        │   └── res/
        │       ├── layout/          # One XML layout per activity
        │       ├── menu/            # Bottom navigation menu
        │       ├── values/          # colors, strings, themes
        │       ├── values-night/    # Dark theme overrides
        │       ├── drawable/        # Launcher icon vectors
        │       ├── mipmap-*/        # Launcher icons
        │       └── xml/             # Backup & data-extraction rules
        ├── test/                    # Local unit tests
        └── androidTest/             # Instrumented tests
```

The app is intentionally simple: one `DatabaseHelper` class handles the schema and every query, and each screen is a single `Activity` with its own layout. There are no separate model, adapter or utility packages. List screens build their rows programmatically.

---

## 🗄️ Database Schema

Database file: **`HelpingHands.db`** (version `1`), created by `DatabaseHelper.onCreate()`.

### `users`

| Column | Type | Notes |
| --- | --- | --- |
| `user_id` | INTEGER | Primary key, autoincrement |
| `name` | TEXT | Not null |
| `email` | TEXT | Not null, **unique**, stored lower-case |
| `phone` | TEXT | Not null |
| `password_hash` | TEXT | Not null, SHA-256 hex digest |
| `role` | TEXT | Not null, `CHECK` in (`DONOR`, `BENEFICIARY`, `ADMIN`) |

### `assistance_requests`

| Column | Type | Notes |
| --- | --- | --- |
| `request_id` | INTEGER | Primary key, autoincrement |
| `beneficiary_id` | INTEGER | Not null, FK → `users.user_id` |
| `title` | TEXT | Not null |
| `description` | TEXT | Not null |
| `amount_needed` | REAL | Not null, target in ₹ |
| `status` | TEXT | Default `PENDING` (`PENDING` / `APPROVED` / `REJECTED`) |
| `admin_note` | TEXT | Optional moderator comment |
| `created_at` | DATETIME | Default `CURRENT_TIMESTAMP` |

### `donations`

| Column | Type | Notes |
| --- | --- | --- |
| `donation_id` | INTEGER | Primary key, autoincrement |
| `donor_id` | INTEGER | Not null, FK → `users.user_id` |
| `request_id` | INTEGER | Not null, FK → `assistance_requests.request_id` |
| `amount` | REAL | Not null, in ₹ |
| `donation_date` | DATETIME | Default `CURRENT_TIMESTAMP` |
| `payment_status` | TEXT | Default `PENDING`; set to `RECORDED` by the app |

### Relationships

```
users (BENEFICIARY) 1 ───< assistance_requests 1 ───< donations >─── 1 users (DONOR)
```

### Main `DatabaseHelper` methods

| Area | Methods |
| --- | --- |
| Accounts | `registerUser`, `createAdminAccount`, `loginUser`, `getUserRole`, `getUserDetails` |
| Requests | `submitAssistanceRequest`, `getBeneficiaryRequests`, `getAllAssistanceRequests`, `getApprovedRequests`, `updateRequestStatus` |
| Donations | `recordDonation`, `getDonorDonationHistory`, `getAllDonations` |
| Statistics | `getTotalDonated`, `getDonationCount`, `getTotalPlatformDonations`, `getTotalDonationCount`, `getCollectedAmount`, `getRequestTargetAmount` |

---

## 🧭 Screens & Navigation

| Activity | Role | Purpose |
| --- | --- | --- |
| `MainActivity` | All | Launcher; initialises the database, links to Login and Register |
| `RegisterActivity` | All | Create a Donor or Beneficiary account |
| `LoginActivity` | All | Authenticate and route to the right dashboard by role |
| `AdminSetupActivity` | Admin | One-time admin account creation (see above) |
| `DonorDashboardActivity` | Donor | Stats (total donated, count), explore requests, bottom navigation |
| `BrowseRequestsActivity` | Donor | List approved requests with funding progress and a Donate button |
| `DonationActivity` | Donor | Enter and validate a donation amount |
| `DonationHistoryActivity` | Donor | Past donations with details |
| `BeneficiaryDashboardActivity` | Beneficiary | Entry point to create and view requests |
| `CreateRequestActivity` | Beneficiary | Submit a new assistance request |
| `MyRequestsActivity` | Beneficiary | Own requests with status, admin note and progress |
| `AdminDashboardActivity` | Admin | Entry point to moderation and donations overview |
| `ManageRequestsActivity` | Admin | Approve or reject pending requests |
| `AdminDonationsActivity` | Admin | Platform totals and all donations |
| `ProfileActivity` | Donor / Beneficiary | View account details and log out |
| `DashboardActivity` | – | Generic placeholder dashboard, not used by the main login flow |

**Navigation data** is passed between screens using intent extras: `USER_ID`, `USER_ROLE`, `USER_EMAIL` and `REQUEST_ID`.

The bottom navigation menu defines four items: **Home**, **Requests**, **History** and **Profile**.

---

## 📏 Business Rules

- Email addresses are unique and case-insensitive.
- Phone numbers must be exactly **10 digits**.
- Passwords must be at least **8 characters**.
- New requests always start as **`PENDING`**.
- Only **`APPROVED`** requests can receive donations.
- A donation must be **greater than zero** and finite.
- A donation can't exceed the **remaining amount** (`amount_needed` minus total already donated). Once a request is fully funded, further donations are rejected.
- Amounts are displayed in **Indian Rupees (₹)**.

---

## 🎨 Theming

The app uses a Material 3 `DayNight` theme (`Theme.Material3.DayNight.NoActionBar`) with a calm navy-and-blue palette.

| Token | Hex | Use |
| --- | --- | --- |
| `primary` | `#173B67` | Main brand colour |
| `primary_dark` | `#102A4C` | Status bar |
| `primary_light` | `#E8F0FA` | Soft highlights |
| `accent` | `#4A90E2` | Secondary / accent |
| `background` | `#F5F7FB` | Screen background |
| `text_primary` | `#14213D` | Main text |
| `text_secondary` | `#718096` | Supporting text |
| `border` | `#DCE3ED` | Dividers and outlines |
| `success` | `#21865B` | Approved / positive |
| `error` | `#D64545` | Rejected / errors |

Colours live in `res/values/colors.xml`; theme definitions are in `res/values/themes.xml` and `res/values-night/themes.xml`.

---

## 🧪 Testing

The project ships with Android Studio's placeholder tests only:

- `app/src/test/.../ExampleUnitTest.java`
- `app/src/androidTest/.../ExampleInstrumentedTest.java`

```bash
./gradlew test
./gradlew connectedAndroidTest
```

`DatabaseHelper` is a good first target for real tests (registration, login, donation limits), for example with Robolectric or instrumented tests on an in-memory database.

---

## ⚠️ Known Limitations

This is a learning/demo-grade project. Before any real-world use, be aware of the following:

- **No real payments.** Donations are only *recorded* in the local database (`payment_status = RECORDED`). No money moves.
- **Local-only data.** The database lives on one device, so donors, beneficiaries and admins on different phones can't see each other's data. A real deployment needs a backend (REST API plus a server database, or something like Firebase).
- **Password hashing is basic.** SHA-256 without a salt is not suitable for production. Use a slow, salted algorithm such as bcrypt, scrypt or Argon2, ideally on a server.
- **No persistent session.** The user ID is passed through intents, so you log in again after the app is closed.
- **Admin bootstrap is manual.** Creating the first admin requires editing and uncommenting code in `MainActivity` (see above). It should be removed or protected before release.
- **Destructive database upgrades.** `onUpgrade` drops all tables and recreates them, so raising `DATABASE_VERSION` wipes user data. Write proper migrations before changing the schema.
- **Debug toast on launch.** `MainActivity` shows a "Helping Hands Database Created!" toast every time. Remove it for release builds.
- **Backups are enabled** (`allowBackup="true"`). Review `backup_rules.xml` and `data_extraction_rules.xml` if you don't want user data included in device backups.
- **Release optimisation is off.** R8 minification is disabled in the `release` build type.
- **Unused/legacy screen.** `DashboardActivity` is not part of the main login flow.
- **Identifier mismatch.** Kotlin/Java namespace is `com.example.helpinghands`, while the `applicationId` is `com.example.helping_hands`. Pick one before publishing.
- **Placeholder identity.** Package names still use `com.example`.

---

## 🗺️ Roadmap

Ideas for taking the project further:

- [ ] Cloud backend and authentication (Firebase / REST API)
- [ ] Real payment gateway integration (e.g. UPI / Razorpay)
- [ ] Salted, slow password hashing and persistent sessions
- [ ] `RecyclerView` + `ViewModel` / Room architecture
- [ ] Request categories, images and document uploads for verification
- [ ] Search and filter in Browse Requests
- [ ] Push notifications for approvals and donations
- [ ] Anonymous donations and donation receipts
- [ ] Admin user management (disable users, change roles)
- [ ] Automated unit and UI tests
- [ ] Localisation (Hindi, Kannada and others)

---

## 🤝 Contributing

Contributions are welcome.

1. Fork the repository
2. Create a branch: `git checkout -b feature/your-feature`
3. Commit your changes: `git commit -m "Add your feature"`
4. Push the branch: `git push origin feature/your-feature`
5. Open a Pull Request

Please keep changes focused, follow the existing code style, and describe how you tested them.

---

## 📄 License

No license file is currently included in this repository. If you plan to share or reuse the code, add a `LICENSE` file (for example MIT or Apache-2.0) to make the terms explicit.

---

<p align="center">Made with ❤️ to connect people who need help with people who can give it.</p>