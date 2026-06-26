# PeacePages

PeacePages is a Java + Android Studio mindfulness and journaling app scaffolded with MVVM, Firebase Authentication, Cloud Firestore, Room, WorkManager, Material Components, and MPAndroidChart.

## Firebase setup

1. Create a Firebase Android app with package name `com.peacepages.app`.
2. Enable Email/Password and Google sign-in in Firebase Authentication.
3. Download `google-services.json` and place it at `app/google-services.json`.
4. Copy your Web client ID into `app/src/main/res/values/firebase_config.xml` as `google_web_client_id`.
5. Deploy the included Firestore rules from `firestore.rules`.

The Gradle Google Services plugin is applied only when `app/google-services.json` exists, so the project can be opened before credentials are added.

## Architecture

- `data/local`: Room cache and DAO.
- `data/remote`: Firestore path helpers.
- `data/repository`: Firebase/Auth/Room repositories.
- `ui/*`: Fragments, activities, adapters, and view models.
- `worker`: daily reminder WorkManager job.
- `util`: export, lock, locale, formatting, and result helpers.
