# HoopLive Tournament

Mobile-first Android starter for tournament management and real-time basketball scoring.

## Included
- Google Sign-In through Firebase Authentication and Android Credential Manager
- Default `viewer` user profile on first sign-in
- `admin`, `scorer`, and `viewer` role-aware UI
- Firestore tournament, team, player, schedule, standings, and leaderboard data
- Realtime Database live score, clock state, fouls/timeouts fields, and play-by-play
- Atomic score updates using RTDB transactions
- FCM Cloud Function for game-live/final notifications
- Public Firebase Hosting live-score page
- Realtime Database and Firestore security rules

## Firebase setup
1. Create a Firebase project and register Android package `com.flaviano.hooplive`.
2. In Authentication > Sign-in method, enable Google.
3. Add SHA-1 and SHA-256 for debug and release certificates in Project settings > Your apps.
4. Download the real `google-services.json` into `app/google-services.json`. The included `.example` file is not usable.
5. Create Firestore and Realtime Database. Deploy rules:
   `firebase deploy --only database,firestore`
6. Set the first organizer role manually at `users/{uid}/role = admin` in Realtime Database. Do not let a client self-promote.
7. For push notifications, install function dependencies, build, and deploy: `cd functions && npm install && npm run build && cd .. && firebase deploy --only functions`.
8. Replace the Firebase web configuration in `web/index.html`, then run `firebase deploy --only hosting`.

## SHA commands
- Debug SHA: `./gradlew signingReport`
- Alternative: `keytool -list -v -alias androiddebugkey -keystore ~/.android/debug.keystore -storepass android -keypass android`
- Release SHA: `keytool -list -v -keystore /path/to/your-upload-keystore.jks -alias YOUR_ALIAS`

After adding fingerprints, download a fresh `google-services.json`.

## Current data model
Firestore:
- `tournaments/{id}`: name, logoUrl, startDate, endDate, venue, format, divisions
- `teams/{id}`: tournamentId, name, logoUrl, coachName, division, wins, losses, pointsFor, pointsAgainst
- `players/{id}`: tournamentId, teamId, identity fields, stats map
- `games/{id}`: tournamentId, teams, date/time, venue, round, status

Realtime Database:
- `users/{uid}`
- `games/{gameId}/live`
- `games/{gameId}/events/{eventId}`
- `games/{gameId}/playerStats/{playerId}`

## Important production notes
- The sample clock stores canonical `clockSeconds` and `clockRunning`; for a competition-grade clock, also store `clockStartedAt` using server timestamp and derive display time locally.
- Deploy Cloud Functions from a trusted backend for final standings aggregation and anti-cheat audit logs.
- Firestore rules use `users/{uid}` in Firestore, while the Android sample creates profiles in RTDB. For production, mirror the profile to Firestore or change Firestore rules to custom claims. The safest option is Firebase custom claims managed by Admin SDK.
- Public Hosting cannot read the authenticated-only RTDB rules as written. For a truly public score page, expose a sanitized `publicGames/{gameId}` node with public read and backend-only write, or require Google sign-in on the web page.
