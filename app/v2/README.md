# PROTOTIP Remote UI v2

The Android app opens the hosted interface at:
https://rustam21057l-cell.github.io/PROTOTIP/app/v2/

The WebView shell is installed once. UI changes can then be published by updating this directory on GitHub Pages; users do not need another APK for ordinary interface changes.

The remote UI currently supports text chat, image and TXT/MD/CSV attachments, local chat history, theme switching, Android speech recognition, and a link back to the legacy native interface. PDF and DOCX handling remains available in the legacy interface.

The page calls the existing Cloudflare Worker. Do not put API keys or secrets in this directory.
