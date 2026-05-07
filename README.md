# Smart Drug Inventory
### B.Tech CSE Capstone Project | Android + Kotlin + Firebase

> **Safe. Smart. Reliable.**  
> A complete drug inventory management system for clinics and pharmacies — featuring real-time expiry alerts, smart low-stock detection, analytics dashboards, and push notifications.

---

## 📱 Screenshots Overview

| Splash | Login | Dashboard | Inventory |
|--------|-------|-----------|-----------|
| Green branded splash | Email + Google auth | Stats + quick actions | Searchable medicine list |

| Add Medicine | Alerts | Analytics | Profile |
|-------------|--------|-----------|---------|
| Full form with date picker | Real-time alert feed | Pie + bar charts | Settings + logout |

| Vendor Management | Add Vendor | Purchase Orders |
|------------------|------------|-----------------|
| Vendor list with stats | Complete vendor form | Order tracking & filtering |

| Export Reports | Notification Settings |
|---------------|---------------------|
| CSV & text reports | Comprehensive notification controls |

---

## 🏗️ Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | **Kotlin 1.9** |
| UI | **XML Layouts** + Material Design 3 |
| Architecture | **MVVM** (ViewModel + LiveData + Repository) |
| Backend | **Firebase Firestore** (NoSQL real-time DB) |
| Auth | **Firebase Authentication** (Email + Google) |
| Push Notifications | **Firebase Cloud Messaging (FCM)** |
| Background Tasks | **WorkManager** (daily expiry check) |
| Charts | **MPAndroidChart v3.1** |
| Async | **Kotlin Coroutines + Flow** |
| Navigation | **Jetpack Navigation Component** |
| Min SDK | **24 (Android 7.0)** |
| Target SDK | **34 (Android 14)** |

---

## 📁 Project Structure

```
SmartDrugInventory/
├── app/
│   ├── src/main/
│   │   ├── java/com/smartdrug/inventory/
│   │   │   ├── SmartDrugApp.kt              ← Application class
│   │   │   ├── activities/
│   │   │   │   ├── SplashActivity.kt        ← Entry point
│   │   │   │   ├── AuthActivity.kt          ← Login / Register
│   │   │   │   ├── MainActivity.kt          ← Bottom nav host
│   │   │   │   ├── AddMedicineActivity.kt   ← Add / Edit form
│   │   │   │   ├── MedicineDetailActivity.kt← Detail view
│   │   │   │   ├── VendorManagementActivity.kt← Vendor list & stats
│   │   │   │   ├── AddVendorActivity.kt      ← Add / Edit vendor
│   │   │   │   ├── PurchaseOrderActivity.kt ← Order management
│   │   │   │   └── VendorDetailActivity.kt   ← Vendor details
│   │   │   ├── fragments/
│   │   │   │   ├── DashboardFragment.kt     ← Home stats + alerts
│   │   │   │   ├── InventoryFragment.kt     ← Search + filter list
│   │   │   │   ├── AlertsFragment.kt        ← Expiry + stock alerts
│   │   │   │   ├── AnalyticsFragment.kt     ← Charts + insights
│   │   │   │   └── ProfileFragment.kt       ← User settings
│   │   │   ├── adapters/
│   │   │   │   ├── MedicineAdapter.kt       ← RecyclerView for inventory
│   │   │   │   ├── VendorAdapter.kt         ← RecyclerView for vendors
│   │   │   │   ├── PurchaseOrderAdapter.kt  ← RecyclerView for orders
│   │   │   │   └── AlertAdapters.kt         ← Alert list + preview
│   │   │   ├── models/
│   │   │   │   ├── Medicine.kt              ← Medicine data class
│   │   │   │   ├── Vendor.kt                ← Vendor data class
│   │   │   │   ├── PurchaseOrder.kt         ← Purchase order model
│   │   │   │   ├── DrugAlert.kt             ← Alert model + enums
│   │   │   │   └── UserProfile.kt           ← User profile model
│   │   │   ├── repository/
│   │   │   │   ├── FirebaseRepository.kt    ← Medicine & alerts operations
│   │   │   │   └── VendorRepository.kt      ← Vendor & order operations
│   │   │   ├── viewmodels/
│   │   │   │   ├── MedicineViewModel.kt     ← Inventory + alerts VM
│   │   │   │   ├── VendorViewModel.kt       ← Vendor + orders VM
│   │   │   │   └── ProfileViewModel.kt      ← Profile + auth VM
│   │   │   └── utils/
│   │   │       ├── SmartDrugFCMService.kt   ← Push notifications
│   │   │       ├── ExpiryCheckWorker.kt     ← Daily background check
│   │   │       ├── NotificationService.kt  ← Enhanced notifications
│   │   │       ├── ExportUtils.kt           ← CSV export & reports
│   │   │       ├── DateUtils.kt             ← Date helpers
│   │   │       └── Extensions.kt            ← Kotlin extensions
│   │   ├── res/
│   │   │   ├── layout/                      ← All XML layouts (30+ files)
│   │   │   ├── drawable/                    ← Icons + backgrounds (40+ files)
│   │   │   ├── values/                      ← colors, strings, themes, dimens
│   │   │   ├── navigation/nav_graph.xml     ← Navigation graph
│   │   │   └── menu/bottom_nav_menu.xml     ← Bottom nav menu
│   │   └── AndroidManifest.xml
│   └── google-services.json                 ← ⚠ REPLACE WITH YOUR OWN
├── firestore.rules                           ← Security rules
├── firestore.indexes.json                    ← Composite indexes
├── firebase.json                             ← Firebase CLI config
└── build.gradle                              ← Root Gradle config
```

---

## 🚀 Setup Instructions

### Step 1 — Firebase Project Setup

1. Go to [Firebase Console](https://console.firebase.google.com)
2. Click **Add Project** → Name it `SmartDrugInventory`
3. Enable **Google Analytics** (optional)
4. Click **Add App** → Android
5. Enter package name: `com.smartdrug.inventory`
6. Download **google-services.json** and place it at `app/google-services.json`

### Step 2 — Enable Firebase Services

In Firebase Console, enable:

| Service | How |
|---------|-----|
| **Authentication** | Build → Authentication → Sign-in method → Enable **Email/Password** and **Google** |
| **Firestore Database** | Build → Firestore Database → Create database → Start in **production mode** |
| **Cloud Messaging** | Build → Cloud Messaging (enabled by default) |

### Step 3 — Google Sign-In Web Client ID

1. In Firebase Console → Authentication → Sign-in method → Google
2. Copy the **Web client ID**
3. Open `app/src/main/res/values/strings.xml`
4. Replace `YOUR_GOOGLE_WEB_CLIENT_ID_HERE` with your actual Web Client ID

### Step 4 — Deploy Firestore Rules & Indexes

```bash
# Install Firebase CLI (if not installed)
npm install -g firebase-tools

# Login
firebase login

# Select your project
firebase use --add

# Deploy rules and indexes
firebase deploy --only firestore
```

### Step 5 — Open in Android Studio

1. Open **Android Studio** (Electric Eel or later)
2. File → Open → Select the `SmartDrugInventory` folder
3. Wait for Gradle sync to complete
4. Connect an Android device (API 24+) or start an emulator
5. Click ▶ **Run**

---

## 🗄️ Firestore Data Structure

```
users/
  {uid}/                          ← One document per user
    name: "Dr. Rajesh Kumar"
    email: "dr@example.com"
    clinicName: "City Medical Store"
    city: "Ludhiana"
    notifyExpiryDays: 30
    fcmToken: "..."

    medicines/
      {medicineId}/               ← One document per medicine
        name: "Paracetamol 500mg"
        genericName: "Acetaminophen"
        batchNumber: "BAT-2024-001"
        category: "Analgesic / Pain Relief"
        manufacturer: "Cipla Ltd"
        supplier: "MedSupply Co"
        quantity: 150
        minimumStock: 20
        unitPrice: 2.5
        mrp: 4.0
        expiryDate: Timestamp
        manufactureDate: Timestamp
        location: "Shelf A-3"
        userId: "{uid}"
        createdAt: Timestamp
        updatedAt: Timestamp

    vendors/
      {vendorId}/                 ← One document per vendor
        name: "MedSupply Co"
        contactPerson: "John Smith"
        email: "contact@medsupply.com"
        phone: "+1234567890"
        address: "123 Main St, City, State 12345"
        city: "City"
        state: "State"
        postalCode: "12345"
        country: "Country"
        taxId: "123456789"
        licenseNumber: "DL123456"
        paymentTerms: "Net 30"
        notes: "Reliable supplier"
        isActive: true
        rating: 4.5
        totalOrders: 12
        userId: "{uid}"
        createdAt: Timestamp
        updatedAt: Timestamp

    purchaseOrders/
      {orderId}/                  ← One document per purchase order
        orderNumber: "PO-123456789"
        vendorId: "{vendorId}"
        vendorName: "MedSupply Co"
        orderDate: Timestamp
        expectedDeliveryDate: Timestamp
        actualDeliveryDate: Timestamp
        status: "PENDING"           ← PENDING | CONFIRMED | PROCESSING | SHIPPED | DELIVERED | CANCELLED
        items: [
          {
            medicineId: "{medicineId}"
            medicineName: "Paracetamol 500mg"
            batchNumber: "BAT-2024-001"
            quantity: 100
            unitPrice: 2.5
            total: 250.0
          }
        ]
        subtotal: 1000.0
        taxAmount: 180.0
        discountAmount: 50.0
        totalAmount: 1130.0
        paymentStatus: "PENDING"     ← PENDING | PARTIAL | PAID | OVERDUE | CANCELLED
        paymentMethod: "Bank Transfer"
        notes: "Urgent order"
        createdBy: "{uid}"
        userId: "{uid}"
        createdAt: Timestamp
        updatedAt: Timestamp

    alerts/
      {alertId}/                  ← Auto-generated on add/edit medicine
        medicineId: "..."
        medicineName: "Paracetamol 500mg"
        alertType: "EXPIRY_WARNING"   ← EXPIRY_CRITICAL | EXPIRY_WARNING | LOW_STOCK | OUT_OF_STOCK
        status: "ACTIVE"              ← ACTIVE | DISMISSED | RESOLVED
        message: "Expires in 18 days"
        daysUntilExpiry: 18
        currentStock: 150
        userId: "{uid}"
        createdAt: Timestamp
```

---

## ✨ Key Features

### 🏠 Dashboard
- Real-time stat cards: Total medicines, Expiring Soon, Low Stock, Active Alerts
- Live alert feed (top 5)
- Quick-action buttons (Add Medicine, Add Stock, Analytics)
- Personalised greeting with user name

### 📦 Inventory Management
- Full CRUD: Add, Edit, View, Delete medicines
- Batch number, category, manufacturer, supplier tracking
- Expiry date + manufacture date picker
- Min-stock threshold per medicine
- Unit price + MRP + total value calculation
- Search by name, generic name, batch number, supplier
- Filter chips: All / In Stock / Expiring Soon / Low Stock / Expired
- Colour-coded status pills (green / amber / red)

### 🔔 Smart Alerts
- **Auto-generated** on every add/update — no manual entry needed
- Four alert types: Expired, Expiring ≤7d (Critical), Expiring ≤30d (Warning), Low Stock, Out of Stock
- Tab filters: All / Expiry / Stock
- Dismiss individual alerts
- Summary bar: Critical / Warning / Total counts
- Daily background check via **WorkManager** (fires local notifications)
- **FCM push notifications** for remote alerts

### 📊 Analytics
- Bar chart — Monthly units dispensed (6 months)
- Pie/donut chart — Drug category distribution
- Insight cards: Most used drug, Expired count, Total inventory value (₹), Expiry waste %
- Time-period filter: Week / Month / Quarter

### 📊 Export Reports
- **CSV Export:** Generate CSV reports for vendors, purchase orders, and medicines
- **Summary Reports:** Text-based statistical overview with key metrics
- **File Sharing:** Direct sharing via email, messaging apps, and cloud storage
- **Batch Export:** Export all data types in a single operation
- **Real-time Data:** Export current inventory and vendor data instantly
- **Custom Formatting:** Proper CSV escaping and data formatting for compatibility
- **Multiple Formats:** Support for both CSV and text-based reports

### 👥 Vendor Management
- **Supplier Records:** Complete vendor profiles with contact information, business details, and ratings
- **Purchase Order Tracking:** Full order lifecycle management from creation to delivery
- **Vendor Statistics:** Real-time stats for total vendors, active suppliers, pending orders, and total order value
- **Advanced Search:** Search vendors by name, contact person, email, or phone
- **Order Filtering:** Filter orders by status (Pending, Confirmed, Processing, Shipped, Delivered, Cancelled)
- **Preferred Vendors:** Automatic identification of high-performing suppliers based on ratings and order history
- **Payment Tracking:** Monitor payment status for all purchase orders
- **Rating System:** Rate vendors based on performance and reliability

### 👤 Profile
- Avatar with initials
- Edit: Name, clinic name, city, phone
- **Enhanced Notification Settings:** Granular control over all notification types
  - Expiry alerts (7/15/30/60 days before expiry)
  - Stock alerts (low stock vs out-of-stock)
  - Vendor notifications (orders, delays)
  - Automated reports (daily digest, weekly reports)
  - Master push notification toggle
- **Export Reports:** CSV and text-based reports with file sharing
- Change password via email reset link
- Logout with confirmation

---

## 🎨 Design System

| Token | Value |
|-------|-------|
| Primary Green | `#2E7D32` |
| Secondary Green | `#66BB6A` |
| Warning Amber | `#F9A825` |
| Critical Red | `#D32F2F` |
| Background | `#F5F7F6` |
| Card Radius | `12dp` |
| Button Radius | `12dp` |
| Font | System sans-serif |

---

## 🔒 Security

- All Firestore data is **scoped per authenticated user** — users cannot access each other's data
- Firestore rules validate field types on write
- Google Sign-In uses secure OAuth 2.0 flow
- FCM token is stored per-user for targeted notifications

---

## 🧪 Testing the App

### Quick Test Flow:
1. Register with a new email/password
2. Tap **+ Add Medicine** → Fill in details → Set expiry date to 5 days from now → Save
3. Go to **Alerts** tab → A Critical alert should appear automatically
4. Go to **Analytics** → Pie chart shows your category
5. Dismiss an alert from the Alerts tab
6. Edit the medicine → Change quantity to 2 → An Out-of-Stock alert appears

### Vendor Management Test Flow:
1. From Dashboard, tap **👥 Vendors** → Vendor Management screen opens
2. Tap **+** button → Add a new vendor with complete details
3. Verify vendor appears in the list with correct information
4. Tap on vendor → View detailed vendor information
5. Tap **Create New Order** → Add a purchase order for the vendor
6. Go to **Purchase Orders** → Verify order appears with correct status
7. Update order status → Confirm status changes are reflected
8. Search for vendor by name → Verify search functionality works

### Export Reports Test Flow:
1. From Profile tab, tap **Export Reports** → Export options dialog appears
2. Select **Medicines Report (CSV)** → Verify CSV file is generated and shared
3. Select **Summary Report (Text)** → Verify summary dialog shows statistics
4. Select **Complete Export** → Verify multiple reports are generated
5. Share exported file via email or messaging app → Confirm file accessibility

### Notification Settings Test Flow:
1. From Profile tab, tap **Notification Settings** → Settings dialog opens
2. Change expiry alert timing to 7 days → Verify setting is saved
3. Disable low stock alerts → Verify setting persists
4. Enable daily digest → Verify preference is stored
5. Add a medicine with expiry in 5 days → Verify notification appears (if enabled)
6. Reduce medicine quantity to below minimum → Verify stock alert (if enabled)

---

## 📋 Dependencies Summary

```gradle
// Firebase
firebase-bom:32.5.0
firebase-auth-ktx
firebase-firestore-ktx
firebase-messaging-ktx

// Architecture
lifecycle-viewmodel-ktx:2.6.2
navigation-fragment-ktx:2.7.4

// Charts
MPAndroidChart:v3.1.0

// WorkManager
work-runtime-ktx:2.8.1

// Coroutines
kotlinx-coroutines-android:1.7.3
```

---

## 👨‍💻 Developer

**B.Tech CSE — Final Year Capstone Project**  
Department of Computer Science & Engineering  
Punjab, India

> Built with ❤️ using Kotlin + Firebase + Material Design 3

---

## 📄 License

This project is developed for academic purposes as a B.Tech CSE Capstone Project.  
All rights reserved © 2024.
