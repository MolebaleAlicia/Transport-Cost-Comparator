# Transport Cost Comparator

Android app | Java | SQLite | Android Studio

An Android app that helps commuters estimate their daily and monthly transport costs, see how much they travel each month, and get recommendations for reducing travel costs. Every calculation is saved to an on-device SQLite database, so past reports can be viewed offline.

## Try it on your phone

Download the latest APK from the repository's Releases page, tap the file, allow **Install unknown apps** if asked, then open **Transport Cost Comparator**. Requires **Android 7.0 (API 24)** or newer.

## Images

| Home | Usage details | Dates picked |
| :---: | :---: | :---: |
| ![Home](screenshots/home.jpeg) | ![Usage details](screenshots/usage-details.jpeg) | ![Dates picked](screenshots/dates-picked.jpeg) |

| Transport report | Saved reports | Reports summary |
| :---: | :---: | :---: |
| ![Transport report](screenshots/transport-report.jpeg) | ![Saved reports](screenshots/saved-reports.jpeg) | ![Reports summary](screenshots/reports-summary.jpeg) |

## Features

* Splash screen with logo, app name, developer name and a loading animation
* Action Bar navigation to Home, Details, Reports and Help on every screen
* "Listen to Me" button that plays a transport-related audio recording (tap again to stop)
* Capture transport usage: mode of transport, distance per day (km), cost per km (R/km) and transport type
* Android DatePicker for travel days: each date picked counts as one travel day (tap a date again to remove it)
* Automatic calculations: daily cost, monthly cost and total monthly distance
* Cost category and recommendation (Low, Moderate, High, Very High) with tailored advice
* Offline history: every report is stored in SQLite with the date it was created
* Details screen: browse saved reports and open any of them
* Reports screen: summary of all reports (total, average, most expensive, cheapest) plus every report in full
* Help screen explaining how to use the app
* Input validation: clear messages for empty or invalid values, comma decimals and dates from different months

## How the calculations work

* **Daily cost:** distance per day (km) × cost per km (R/km)
* **Monthly cost:** daily cost × number of travel days
* **Monthly distance:** distance per day (km) × number of travel days

The number of travel days is the number of dates selected in the DatePicker.

| Monthly cost | Category |
| :--- | :--- |
| Below R1 000 | Low |
| R1 000–R2 499 | Moderate |
| R2 500–R3 999 | High |
| R4 000 and above | Very High |

## Tech stack

| Component | Technology |
| :--- | :--- |
| Language | Java |
| IDE | Android Studio |
| Storage | SQLite (`SQLiteOpenHelper`) |
| UI | XML layouts, Material Components, Toolbar |
| Audio | `MediaPlayer` |
| Min SDK / Target SDK | 24 / 36 |

## Technical highlights

* **Multi-activity architecture:** seven screens share an abstract `BaseActivity` (toolbar + navigation); data moves via Intent extras
* **SQLite persistence:** custom `SQLiteOpenHelper` with schema versioning, parameterised queries and safe `Cursor` handling, fully offline
* **Separation of concerns:** model classes, `TransportCalculator`, `Recommendation` and `DatabaseHelper` kept apart from the UI
* **Reliable input:** validation that focuses the faulty field, locale-safe decimals, one-month rule for travel dates
* **Lifecycle awareness:** `MediaPlayer` released in `onStop`/`onDestroy`, state kept across rotation, database closed on destroy
* **Modern UI:** Material Components and edge-to-edge window-inset handling for Android 15 and 16

## Project structure

```text
app/src/main/java/com/example/transportcostcomparator/
├── SplashActivity.java       # Logo, developer name, loading animation
├── MainActivity.java         # Home screen + "Listen to Me" audio
├── InputActivity.java        # Input form, DatePicker, validation, saving
├── ResultsActivity.java      # Single transport report
├── DetailsActivity.java      # List of saved reports
├── ReportsActivity.java      # Summary of all reports
├── HelpActivity.java         # Instructions
├── BaseActivity.java         # Shared Toolbar / navigation
├── DatabaseHelper.java       # SQLite create / insert / query
├── TransportReport.java      # Saved report model
├── Transport.java            # Input model
├── TransportCalculator.java  # Cost and distance calculations
└── Recommendation.java       # Category + recommendation logic
```

## How to run

1. Open Android Studio, choose **File > Open** and select the `TransportCostComparator` folder.
2. Wait for the Gradle sync to finish.
3. Select an emulator or a USB-connected phone and press **Run**.
````[cite: 2, 3, 4]

---

### Step 4: Check Rendering and Fix Any Broken Links

1. View `README.md` directly on GitHub (not inside the raw code editor).
2. Check that every screenshot loads without a broken-image icon. If an image does not load, verify that the path in `![alt](path)` matches the exact folder and file casing in GitHub (GitHub paths are case-sensitive).
3. If you distribute an APK as mentioned under **Try it on your phone**, go to your repository's **Releases** sidebar on GitHub and click **Draft a new release** to upload the `.apk` file[cite: 2].

*Verification:* Every image in the **Images** tables renders visibly on GitHub, and clicking **Releases** shows your build (or the release section).
