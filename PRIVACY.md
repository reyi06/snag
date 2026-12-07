# Snag Privacy Policy

Last updated: 2026-10-28

Snag is an on-device Android media downloader. This policy describes what the app handles and where it goes.

## Summary

- Snag has no Snag account, analytics, advertising, telemetry, or backend server. Optional TikTok and Instagram sign-ins happen inside the app's own WebView and are never sent to Snag.
- Downloaded media, history, settings, bookmarks, and WebView cookies stay on the device.
- The clipboard is read only when you explicitly tap the floating crown or the notification's **Save copied link** action.
- Links are sent directly to the source platform and, when enabled, to the optional TikWM fallback service.

## Clipboard

Snag does not continuously monitor the clipboard. When you tap the crown or **Save copied link**, Snag briefly opens a transparent activity, reads the clipboard, checks for a TikTok URL, and queues the download. The clipboard contents are not sent anywhere except when resolving the copied link with the source platform.

## Media and links

Snag resolves links directly with the source platform. Depending on the link, requests may go to TikTok, Instagram, Facebook, or another host returned by those services. Those services handle data under their own privacy policies.

If you sign in to Instagram inside Snag, the session cookie lives in Android's WebView cookie store and is handed to the bundled yt-dlp runtime on the device so it can resolve posts your account can already see. Snag never sees your password, and the cookie is not sent anywhere else.

When **Allow TikWM fallback** is enabled, Snag may send the post URL to TikWM as a fallback when first-party extraction fails. You can disable this in Settings.

## Local data

Snag stores the following locally:

- download history and file metadata;
- saved profile bookmarks;
- app settings;
- WebView cookies used for public pages and the optional TikTok and Instagram sign-ins.

Downloaded files are written through Android MediaStore to `Downloads/Snag`.

## Permissions

- Internet and network state: resolve links and download media.
- Notifications: show download and Scroll mode status.
- Display over other apps: show the optional floating crown.
- Foreground service: keep downloads and Scroll mode running.

Snag does not request Accessibility access.

## Data sharing

Snag does not sell data, serve ads, or include third-party analytics. Network requests are limited to the source platform, optional TikWM fallback, and the media hosts needed to download a file.

## Children

Snag is not directed at children under 13 and does not knowingly collect personal information from children.

## Changes

Material changes to this policy will be published in the repository and with the next release.

## Contact

For privacy questions, open an issue at <https://github.com/reyi06/snag/issues>.
