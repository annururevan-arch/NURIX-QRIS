# NURIX QRIS

Android application source for NURIX QRIS.

## Build APK from GitHub on an Android phone

1. Create a new **public or private** GitHub repository named `NURIX-QRIS`.
2. Extract this ZIP on your phone. Upload the **contents inside** the `NURIX-QRIS` folder to the repository root. Keep `.github/workflows/android.yml` (enable “show hidden files” if needed).
3. Open the repository on GitHub, choose **Actions**, then **Build NURIX QRIS APK**.
4. If prompted, enable GitHub Actions. Tap **Run workflow** on the `main` branch.
5. Open the completed workflow run. Under **Artifacts**, download `NURIX-QRIS-debug-apk`.
6. Extract the downloaded artifact ZIP and install `app-debug.apk`. Android may ask you to allow installs from that browser or file manager.

The workflow creates a debug APK for testing. It is not a Play Store release build and is not signed with a production signing key.
