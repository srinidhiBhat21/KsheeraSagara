# COMPLETE SOP DOCUMENT
## Ksheera-Sagara Dairy Management System
### Standard Operating Procedure & Technical Specification Document
### Version 1.0 | For Anti Gravity AI Development Tool

---

# PART 1: PROJECT IDENTITY

---

## 1.1 Project Name
**Ksheera-Sagara** (DairyProfit AI)

## 1.2 Project Tagline
*"Every Drop Counted. Every Rupee Tracked."*

## 1.3 Project Type
Android Mobile Application — Dairy Farm Financial Management System

## 1.4 Target Users
Small to medium-scale dairy farmers managing 2 to 20 cows per farm, primarily in rural and semi-urban India.

## 1.5 Primary Goal
Enable dairy farmers to track daily milk production income, monitor farm expenses by category, analyze individual cow profitability, maintain digital photo records of bills and slips, and generate professional monthly financial reports — all from a single mobile application.

## 1.6 Expected Business Impact
- 20 to 30 percent improvement in farm profitability awareness
- Reduction in manual bookkeeping errors
- Faster identification of loss-making months
- Better decision-making on feed and veterinary costs

---

# PART 2: TECHNICAL ARCHITECTURE

---

## 2.1 Platform
- **Operating System:** Android (Minimum SDK: API 24 / Android 7.0)
- **Language:** Kotlin
- **UI Framework:** Material Design 3 (MD3)
- **IDE:** Android Studio

## 2.2 Frontend Architecture
- **Pattern:** MVVM (Model-View-ViewModel)
- **Navigation:** Jetpack Navigation Component
- **UI Components:** Material Design 3 Cards, Buttons, TextFields, BottomNavigationBar, TopAppBar
- **Charts:** MPAndroidChart Library
- **PDF Generation:** Android PdfDocument API or iText Library

## 2.3 Backend Architecture

### Phase 1 (MVP — Launch Ready)
- **Authentication:** Firebase Authentication (Phone Number + OTP)
- **Database:** Firebase Firestore (Cloud) + Room Database (Local/Offline)
- **File Storage:** Firebase Storage (For uploaded photos)
- **Sync Logic:** WorkManager for background sync

### Phase 2 (Scale)
- **Backend Server:** Node.js + Express
- **Database:** MongoDB Atlas
- **API:** RESTful API

## 2.4 Data Flow Architecture
```
User Action
    ?
ViewModel (Business Logic)
    ?
Repository Layer
    ? ?
Room DB    Firebase Firestore
(Local)      (Cloud Sync)
    ?
Firebase Storage
(Photos Only)
```

## 2.5 Authentication Flow
```
App Launch
    ?
Check if user session exists
    ? YES ? Skip to Dashboard
    ? NO
Enter Phone Number
    ?
Send OTP via Firebase Auth
    ?
User enters 6-digit OTP
    ?
Verify OTP
    ? SUCCESS
Fetch all historical data from Firestore
using Phone Number as Primary Key
    ?
Populate Local Room Database
    ?
Navigate to Home Dashboard
```

---

# PART 3: DATABASE SCHEMA

---

## 3.1 Users Collection
```
Collection: users
Document ID: phone_number (Primary Key)

Fields:
- phone_number     : String  (e.g., "+91XXXXXXXXXX")
- full_name        : String
- farm_name        : String  (e.g., "Ksheera-Sagara Farm")
- location         : String
- created_at       : Timestamp
- last_login       : Timestamp
- total_cows       : Integer
```

## 3.2 Cows Collection
```
Collection: cows
Document ID: cow_id (Auto-generated)

Fields:
- cow_id           : String  (Auto UUID)
- user_id          : String  (Foreign Key ? phone_number)
- cow_name         : String  (e.g., "Cow 1 - Jersey")
- breed            : String  (Jersey, HF, Gir, Sahiwal)
- age              : Integer (in years)
- status           : String  (Active / Inactive / Sold)
- added_on         : Timestamp
```

## 3.3 Income Logs Collection
```
Collection: income_logs
Document ID: log_id (Auto-generated)

Fields:
- log_id           : String  (Auto UUID)
- user_id          : String  (Foreign Key ? phone_number)
- cow_id           : String  (Foreign Key ? cow_id)
- date             : String  (YYYY-MM-DD)
- liters_produced  : Float   (e.g., 12.5)
- fat_percentage   : Float   (e.g., 4.2)
- price_per_liter  : Float   (e.g., 30.0)
- total_amount     : Float   (Auto: liters * price)
- timestamp        : Timestamp
- sync_status      : String  (synced / pending)
```

## 3.4 Expense Logs Collection
```
Collection: expense_logs
Document ID: expense_id (Auto-generated)

Fields:
- expense_id       : String  (Auto UUID)
- user_id          : String  (Foreign Key ? phone_number)
- category         : String  (Fodder/Medicine/Labor/Electricity/Other)
- amount           : Float
- date             : String  (YYYY-MM-DD)
- notes            : String  (Optional)
- timestamp        : Timestamp
- sync_status      : String  (synced / pending)
```

## 3.5 Photos Collection
```
Collection: photos
Document ID: photo_id (Auto-generated)

Fields:
- photo_id         : String  (Auto UUID)
- user_id          : String  (Foreign Key ? phone_number)
- photo_url        : String  (Firebase Storage URL)
- category         : String  (Milk Slip/Bill/Health Card/Other)
- date_uploaded    : Timestamp
- description      : String  (Optional)
```

## 3.6 Reviews Collection
```
Collection: reviews
Document ID: review_id (Auto-generated)

Fields:
- review_id        : String  (Auto UUID)
- user_id          : String  (Foreign Key ? phone_number)
- star_rating      : Integer (1 to 5)
- review_text      : String
- submitted_at     : Timestamp
- is_verified_user : Boolean
```

---

# PART 4: COMPLETE SCREEN-BY-SCREEN SPECIFICATION

---

## SCREEN 1: SPLASH SCREEN

### Purpose
Brand introduction. Check login state and route user accordingly.

### UI Elements
- Full-screen background: Deep Green (#1B5E20)
- Center Logo: Cow icon with milk drop
- App Name: "KSHEERA-SAGARA" in bold white text
- Tagline: "Every Drop Counted" in light white text
- Loading spinner at the bottom

### Logic
```
On App Launch:
  IF Firebase session token exists AND is valid:
    Navigate ? Home Dashboard
  ELSE:
    Navigate ? Login Screen
Duration: 2.5 seconds maximum
```

---

## SCREEN 2: LOGIN & OTP VERIFICATION SCREEN

### Purpose
Authenticate the user via Phone Number and One-Time Password.

### UI Elements
- Top Section: App logo and name
- White card container in the center
- Title text: "Login to Your Farm Account"
- Input Field 1: Phone Number (with +91 prefix, 10-digit limit)
- Button: "SEND OTP" — Blue (#2196F3), full width
- Divider line
- Six individual square OTP boxes for digit entry
- Button: "VERIFY & LOGIN" — Green (#4CAF50), full width
- Text link: "Resend OTP" (appears after 30 seconds)
- Error states: Invalid number, Wrong OTP, Network error

### Logic
```
Step 1:
  User enters 10-digit phone number
  Tap "SEND OTP"
  Firebase sends SMS OTP

Step 2:
  User enters 6-digit OTP
  Tap "VERIFY & LOGIN"
  Firebase verifies OTP

Step 3 (On Success):
  Query Firestore: WHERE user_id == phone_number
  IF user exists:
    Pull all data to Room DB
    Navigate ? Home Dashboard (existing account)
  IF user does not exist:
    Create new user document in Firestore
    Navigate ? Profile Setup Screen
```

---

## SCREEN 3: PROFILE SETUP SCREEN (First Time Only)

### Purpose
Collect basic farm information for new users.

### UI Elements
- Header: "Set Up Your Farm Profile"
- Input: Farmer Full Name
- Input: Farm Name
- Input: Village/Location
- Dropdown: Number of Cows (2-20)
- Button: "START MY FARM JOURNEY" — Green

### Logic
```
On Submit:
  Create user document in Firestore
  Navigate ? Home Dashboard
```

---

## SCREEN 4: HOME DASHBOARD

### Purpose
Main control center. Displays real-time financial overview of the farm.

### UI Design Reference
Based on provided wireframe image.

### UI Elements
```
TOP SECTION:
- Status Bar: Dark background
- Header Bar: Solid Green (#4CAF50)
  - Text: "KSHEERA-SAGARA" — White, Bold, Center-aligned
  - Right icon: Profile/Settings icon

CARDS SECTION (Vertical Stack):
Card 1 — Monthly Income
  - Background: Light Grey (#F5F5F5)
  - Label: "Monthly Income" — Dark text, small
  - Value: "Rs. 45,000" — Green (#4CAF50), Large Bold

Card 2 — Total Expense
  - Background: Light Grey (#F5F5F5)
  - Label: "Total Expense" — Dark text, small
  - Value: "Rs. 28,000" — Red (#F44336), Large Bold

Card 3 — Net Profit
  - Background: Light Green (#E8F5E9)
  - Border: 2dp solid Dark Green (#388E3C)
  - Label: "Net Profit" — Dark text, small
  - Value: "Rs. 17,000" — Dark Green, Large Bold
  - Sub-label: "CHECK" — indicator badge

STATS ROW:
  - Text: "5 Active Cows | Avg: Rs.8.50/L"
  - Font: Medium, Grey color

ACTION BUTTONS (Side by Side):
  - Button 1: "+ Add Income" — Blue (#2196F3), half width
  - Button 2: "+ Add Expense" — Red (#F44336), half width

BOTTOM NAVIGATION BAR:
  - Tab 1: Home (House icon) — Active state Green
  - Tab 2: Analytics (Chart icon)
  - Tab 3: Cows (Cow icon)
  - Tab 4: More (Menu icon)
```

### Logic
```
On Screen Load:
  Query Room DB for current month data
  Calculate:
    Monthly Income = SUM(income_logs WHERE month = current)
    Total Expense = SUM(expense_logs WHERE month = current)
    Net Profit = Monthly Income - Total Expense
  
  IF Net Profit > 0: Show Green
  IF Net Profit < 0: Show Red
  IF Net Profit = 0: Show Yellow

  Active Cows = COUNT(cows WHERE status = "Active")
  Avg Price = AVG(income_logs.price_per_liter)

On "+ Add Income" tap:
  Navigate ? Income Entry Screen

On "+ Add Expense" tap:
  Navigate ? Expense Entry Screen
```

---

## SCREEN 5: INCOME ENTRY SCREEN (Add Milk Production Log)

### Purpose
Daily entry of milk production data per cow.

### UI Design Reference
Based on provided wireframe image.

### UI Elements
```
HEADER:
  - Background: Blue (#2196F3)
  - Title: "Add Income" — White, Bold

FORM SECTION (Vertical):
  Field 1 — Select Cow
    - Type: Dropdown Spinner
    - Options: List of all active cows from DB
    - Placeholder: "Select Cow"

  Field 2 — Date
    - Type: DatePicker (Calendar popup)
    - Default: Today's date (auto-filled)
    - Format: "May 04, 2026"

  Field 3 — Liters
    - Type: Decimal number input
    - Placeholder: "Enter liters produced"
    - Suffix text: "L"

  Field 4 — Fat Content %
    - Type: Decimal number input
    - Placeholder: "Enter fat percentage"
    - Suffix text: "%"

  Field 5 — Price/Liter
    - Type: Decimal number input
    - Placeholder: "Enter price per liter"
    - Prefix text: "Rs."

AUTO-CALCULATED TOTAL BOX:
  - Background: Light Green (#E8F5E9)
  - Border: Green
  - Text: "TOTAL: Rs. [calculated value]"
  - Updates in real-time as user types

FOOTER BUTTONS (Side by Side):
  - "SAVE" — Green (#4CAF50), left half
  - "CANCEL" — Grey (#9E9E9E), right half
```

### Logic
```
Real-time Calculation:
  total_amount = liters_produced * price_per_liter
  Update Total Box on every keystroke

On SAVE:
  Validate: All fields must be filled
  IF valid:
    Create income_log object
    Save to Room DB (immediate)
    Attempt sync to Firestore
    IF online: sync_status = "synced"
    IF offline: sync_status = "pending"
    Show success toast: "Income Saved!"
    Navigate back ? Home Dashboard
  IF invalid:
    Highlight empty fields in red
    Show error message
```

---

## SCREEN 6: EXPENSE ENTRY SCREEN

### Purpose
Log all farm-related costs by category.

### UI Elements
```
HEADER:
  - Background: Red (#F44336)
  - Title: "Add Expense" — White, Bold

FORM SECTION:
  Field 1 — Expense Category
    - Type: Dropdown
    - Options:
      * Fodder (Feed)
      * Medicine & Veterinary
      * Labor & Wages
      * Electricity
      * Equipment
      * Miscellaneous

  Field 2 — Amount
    - Type: Decimal number input
    - Prefix: "Rs."

  Field 3 — Date
    - Type: DatePicker
    - Default: Today's date

  Field 4 — Notes (Optional)
    - Type: Multi-line TextField
    - Placeholder: "Add a note (optional)"
    - Max: 200 characters

FOOTER BUTTONS:
  - "SAVE" — Green
  - "CANCEL" — Grey
```

### Logic
```
On SAVE:
  Validate: Category and Amount are required
  Create expense_log object
  Save to Room DB
  Sync to Firestore if online
  Update Dashboard totals
  Navigate back ? Home Dashboard
```

---

## SCREEN 7: COW ANALYSIS SCREEN

### Purpose
Individual cow performance tracking and herd management.

### UI Elements
```
HEADER:
  - Background: Dark Green (#2E7D32)
  - Title: "Cow Analysis" — White

FILTER ROW:
  - Month selector (Previous / Current Month)
  - Sort by: "Highest Producer" or "Lowest Producer"

COW LIST (RecyclerView):
  Each Cow Card contains:
  - Cow Name & Breed tag
  - Total Liters this month: "248 L"
  - Total Income generated: "Rs. 7,440"
  - Fat % Average: "4.1%"
  - Profitability bar (Green progress bar)
  - Status badge: Active / Inactive

FLOATING ACTION BUTTON:
  - Icon: "+" (Plus)
  - Color: Green
  - Action: Opens "Add New Cow" dialog
```

### Add New Cow Dialog
```
Fields:
  - Cow Name / ID
  - Breed (Dropdown: Jersey, HF, Gir, Sahiwal, Other)
  - Age
  - Date Added to Farm

Buttons: "ADD COW" / "CANCEL"
```

### Logic
```
On Load:
  Query cows WHERE user_id = current_user
  For each cow:
    Calculate: SUM(income_logs WHERE cow_id = this_cow)
    Calculate: AVG(fat_percentage WHERE cow_id = this_cow)
    Calculate: Profitability Score = income - (avg_expense / total_cows)
```

---

## SCREEN 8: ANALYTICS & MONTHLY REPORT SCREEN

### Purpose
Visual financial insights and monthly PDF report generation.

### UI Elements
```
HEADER:
  - Background: Red (#F44336)
  - Title: "Analytics & Reports" — White
  - Right icon: Calendar/Month selector

SECTION 1 — Expense Breakdown:
  Title: "Expense Breakdown"
  - Pie Chart (MPAndroidChart)
    * Fodder: 45% — Green segment
    * Medicine: 30% — Orange segment
    * Labor: 20% — Blue segment
    * Other: 5% — Grey segment
  - Legend below chart with exact amounts:
    * "Fodder: 45% (Rs. 12,600)"
    * "Medicine: 30% (Rs. 8,400)"
    * "Labor: 20% (Rs. 5,600)"
    * "Other: 5% (Rs. 1,400)"

SECTION 2 — Monthly Trends:
  Title: "Income vs Expense Trend"
  - Line Graph (MPAndroidChart)
    * Blue line: Income trend
    * Red line: Expense trend
    * X-axis: Days of month
    * Y-axis: Amount in Rs.

SECTION 3 — Summary Cards:
  - "Best Day": Day with highest income
  - "Highest Expense": Biggest single expense
  - "Average Daily Income": Rs. XXXX

PDF BUTTON:
  - Full-width Blue button
  - Text: "Generate PDF Report"
  - Icon: Download/PDF icon
```

### PDF Report Content
```
Page 1 — Header:
  - Farm Name
  - Month and Year
  - Farmer Name

Page 2 — Income Summary:
  - Table of all income entries
  - Columns: Date | Cow | Liters | Price | Total

Page 3 — Expense Summary:
  - Table of all expense entries
  - Columns: Date | Category | Amount | Notes

Page 4 — Financial Summary:
  - Total Income
  - Total Expenses
  - Net Profit / Loss (color-coded)
  - Pie chart image

Footer on all pages:
  - "Generated by Ksheera-Sagara App"
  - Date of generation
```

---

## SCREEN 9: PHOTO RECORDS SCREEN

### Purpose
Digital record-keeping of milk slips, bills, and cow health cards.

### UI Elements
```
HEADER:
  - Background: Blue (#1565C0)
  - Title: "Photo Records" — White

SEARCH & FILTER BAR:
  - Search box: "Search by date or category"
  - Filter chips: All | Milk Slip | Bill | Health Card

PHOTO GRID (3-column):
  Each photo thumbnail shows:
  - Image preview
  - Category badge at top-right
  - Date stamp at bottom

FLOATING ACTION BUTTON:
  - Camera icon
  - Green color
  - Tap: Opens camera or gallery picker

EMPTY STATE (when no photos):
  - Illustration of camera
  - Text: "No records yet. Tap + to add your first photo"
```

### Logic
```
On Camera FAB tap:
  Show dialog:
    Option 1: "Take Photo"
    Option 2: "Choose from Gallery"

On photo capture:
  Compress image (max 800KB)
  Show category selection:
    - Milk Slip
    - Medicine Bill
    - Electricity Bill
    - Cow Health Card
    - Other
  Upload to Firebase Storage
  Path: /users/{phone_number}/photos/{photo_id}
  Save URL to Firestore photos collection
  Display in grid
```

---

## SCREEN 10: RATING & REVIEW SCREEN

### Purpose
Allow users to rate the app and share their experience with the farming community.

### UI Elements
```
HEADER:
  - Background: Orange (#FF6F00)
  - Title: "Rate & Review" — White

YOUR REVIEW SECTION:
  - Title: "How was your experience?"
  - 5 large interactive stars
    * Empty: Grey outline
    * Filled: Gold (#FFC107)
  - Rating label: "Tap to rate"
  - Multi-line TextField:
    * Placeholder: "Write your review here..."
    * Max: 500 characters
    * Character counter shown
  - "SUBMIT REVIEW" button — Green, full width

COMMUNITY REVIEWS SECTION:
  - Title: "What Other Farmers Say"
  - Star average display: "4.3 ? (128 reviews)"
  - Rating breakdown bars:
    * 5 stars: [========  ] 65%
    * 4 stars: [=====     ] 20%
    * 3 stars: [==        ] 10%
    * 2 stars: [=         ] 3%
    * 1 star:  [          ] 2%

REVIEW LIST (RecyclerView):
  Each review card shows:
  - Star rating (filled stars)
  - Review text
  - Date posted
  - "Verified Farmer" badge if account is active
```

### Logic
```
On Submit:
  Validate: Star rating must be selected
  Save to Firestore reviews collection
  Update global average rating
  Show confirmation: "Thank you for your feedback!"
  Disable submit button (one review per user)

On Load:
  Fetch all reviews from Firestore
  Calculate average rating
  Display in list sorted by newest first
```

---

# PART 5: SCREEN NAVIGATION MAP

---

```
[SPLASH SCREEN]
      ?
[LOGIN SCREEN] ?? [OTP VERIFICATION]
      ?
[PROFILE SETUP] (First time only)
      ?
[HOME DASHBOARD] ?————————————————————?
      ?              ?                 |
[+ Add Income]   [Back after save]     |
      ?              ?                 |
[INCOME ENTRY] ———? [Save/Cancel]      |
                                       |
[HOME DASHBOARD]                       |
      ?              ?                 |
[+ Add Expense]  [Back after save]     |
      ?              ?                 |
[EXPENSE ENTRY] ——? [Save/Cancel]      |
                                       |
[BOTTOM NAVIGATION]                    |
      ?                                |
[HOME] ——————————————————————————————??|
[ANALYTICS] ? [PDF Generation]         |
[COWS] ? [Add Cow Dialog]              |
[MORE] ? [PHOTO RECORDS]               |
       ? [RATING & REVIEWS]            |
```

---

# PART 6: BUSINESS LOGIC & CALCULATIONS

---

## 6.1 Core Financial Calculations
```
Monthly Income:
  = SUM of all income_logs.total_amount
    WHERE date is within current calendar month
    AND user_id = logged_in_user

Total Expense:
  = SUM of all expense_logs.amount
    WHERE date is within current calendar month
    AND user_id = logged_in_user

Net Profit:
  = Monthly Income - Total Expense

Average Price Per Liter:
  = AVG(income_logs.price_per_liter)
    WHERE month = current month

Income Entry Total:
  = liters_produced * price_per_liter
  (Calculated in real-time on input)
```

## 6.2 Cow Performance Score
```
Individual Cow Income:
  = SUM(income_logs.total_amount WHERE cow_id = this_cow)

Individual Cow Cost Share:
  = Total Monthly Expense / Total Active Cows

Individual Cow Profit:
  = Individual Cow Income - Individual Cow Cost Share

Profitability Score (0 to 100):
  = (Individual Cow Profit / Monthly Income) * 100
```

## 6.3 Analytics Calculations
```
Expense Category Percentage:
  = (Category Total / Total Expense) * 100

Monthly Trend:
  = Group income and expense by date
    Plot each day's values on line graph

Best Day:
  = MAX(daily income total) for current month
```

---

# PART 7: SYNC & OFFLINE LOGIC

---

## 7.1 Offline-First Strategy
```
On Any Data Save:
  Step 1: Save to Room DB immediately (instant local storage)
  Step 2: Mark record as sync_status = "pending"
  Step 3: Check internet connection
  Step 4 (IF online): Push to Firestore, update sync_status = "synced"
  Step 5 (IF offline): Schedule WorkManager task to sync later

On Internet Reconnect:
  WorkManager triggers background sync
  Push all "pending" records to Firestore
  Update sync_status to "synced"
```

## 7.2 Login Data Restoration
```
On Successful OTP Verification:
  IF existing user:
    Step 1: Query Firestore for all documents WHERE user_id = phone_number
    Step 2: Pull: income_logs, expense_logs, cows, photos, reviews
    Step 3: Insert all records into local Room DB
    Step 4: Navigate to Home Dashboard with populated data
  IF new user:
    Step 1: Create new Firestore user document
    Step 2: Navigate to Profile Setup Screen
```

---

# PART 8: COLOR CODES & DESIGN SYSTEM

---

```
PRIMARY GREEN:     #4CAF50 (Income, Profit, Success)
DARK GREEN:        #2E7D32 (Headers, Borders)
LIGHT GREEN BG:    #E8F5E9 (Profit cards, Total boxes)
PRIMARY BLUE:      #2196F3 (Income actions, Links)
DARK BLUE:         #1565C0 (Photo screen header)
PRIMARY RED:       #F44336 (Expense actions, Loss)
ORANGE:            #FF6F00 (Reviews section)
GREY (Inactive):   #9E9E9E (Cancel buttons, Empty states)
GOLD (Stars):      #FFC107 (Rating stars)
WHITE:             #FFFFFF (Text on colored headers)
DARK TEXT:         #212121 (Primary body text)
LIGHT TEXT:        #757575 (Secondary/helper text)
CARD BACKGROUND:   #F5F5F5 (All information cards)
```

---

# PART 9: ANTI GRAVITY FINAL INSTRUCTION SET

---

## Complete Build Command for Anti Gravity

**INSTRUCTION 1 — Project Setup:**
Create a new Android project using Kotlin with MVVM architecture. Set minimum SDK to API 24. Enable ViewBinding and DataBinding.

**INSTRUCTION 2 — Dependencies:**
Add Firebase Auth, Firebase Firestore, Firebase Storage, Room Database, MPAndroidChart, WorkManager, Glide (image loading), iText PDF library, and Material Design 3.

**INSTRUCTION 3 — Authentication:**
Build the complete Phone Number and OTP login flow using Firebase Authentication. On successful login, restore all user data from Firestore to Room DB.

**INSTRUCTION 4 — Build All Screens:**
Build all 10 screens as specified in Part 4 of this document. Match exact color codes from Part 8.

**INSTRUCTION 5 — Navigation:**
Implement Bottom Navigation with 4 tabs (Home, Analytics, Cows, More). Connect all screens as shown in the Navigation Map in Part 5.

**INSTRUCTION 6 — Database:**
Create all Room DB entities and DAOs matching the schema in Part 3. Create all Firestore collection structures as specified.

**INSTRUCTION 7 — Business Logic:**
Implement all calculations from Part 6. Ensure real-time total calculation on Income Entry screen.

**INSTRUCTION 8 — Sync Logic:**
Implement the offline-first sync strategy from Part 7 using WorkManager for background sync.

**INSTRUCTION 9 — PDF Generation:**
Build the PDF generation service that compiles income table, expense table, pie chart snapshot, and net profit summary into a shareable PDF file.

**INSTRUCTION 10 — Data Integrity:**
Every data record must be tied to the user's phone number as the primary key so that switching phones restores 100 percent of data.
