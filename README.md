# XFLasher

**XFLasher** is an Android root utility for flashing raw `.img` partitions, AnyKernel3 `.zip` packages, and creating/restoring recovery-compatible backups directly from Android without needing a PC or custom recovery.

[![Version](https://img.shields.io/badge/Version-1.9-blue.svg)](#)
[![Platform](https://img.shields.io/badge/Platform-Android%2010%2B%20(API%2029%2B)-green.svg)](#)
[![Root](https://img.shields.io/badge/Root-KernelSU%20%7C%20Magisk%20%7C%20APatch-orange.svg)](#)
[![Language](https://img.shields.io/badge/Language-English%20%7C%20Bahasa%20Indonesia-purple.svg)](#)

---

## Features

- **Flash Raw Partitions (`.img`)**
  - Supports `boot`, `init_boot`, `vendor_boot`, `recovery`, `vbmeta`, `dtbo`, `modem`, `lk` (MediaTek), and `abl` / `xbl` (Qualcomm).
  - Automatic A/B slot detection (`_a` / `_b`).
  - Automatic bootloader/chipset detection (MediaTek vs Qualcomm).

- **Flash AnyKernel3 (`.zip`)**
  - Extracts and executes `META-INF/com/google/android/update-binary` automatically via root shell.
  - Uses Magisk/KernelSU BusyBox or system `unzip`.

- **Risk Warning Graph**
  - Interactive risk assessment before flashing, showing estimated percentages for **Bootloop**, **Hardbrick**, and **Safe**.
  - Extra critical warnings for bootloader/modem/vbmeta partitions.
  - Optional partition-size vs `.img` size verification before writing.

- **Backup & Restore Center**
  - **Automatic Custom Recovery Detection:** Detects TWRP, OrangeFox, and PBRP via storage folders (`/sdcard/TWRP`, `/sdcard/Fox`, `/sdcard/PBRP`), system properties, partition signatures, and recovery logs.
  - **Native Recovery Format:** Creates `.emmc.win` + `.sha2` + `.info` files with proper permissions (`media_rw`) so backups appear directly inside the recovery's Restore menu.
  - **Standard Backup Fallback:** If no custom recovery is detected, saves raw `.img` + `.sha256` backups to `/sdcard/XFLasher_Backups/` and advises moving them to external storage (SD Card / OTG / PC) to prevent data loss on bootloop/hardbrick.
  - One-tap restore and delete from inside the app.

- **Live Terminal UI**
  - Real-time streaming root shell output with ASCII spinner/status and log export.
  - Copy terminal log to clipboard or auto-save to `/sdcard/XFLasher_logs/`.

- **Bilingual UI**
  - Instant language switcher (top-right pill) between **English** and **Bahasa Indonesia**.

- **Settings & Safety Controls**
  - Keep Screen On while flashing
  - Terminal animation toggle
  - Auto-Backup before `.img` flash
  - Partition vs `.img` size check
  - Auto-Reboot after successful flash
  - Auto-save flash logs
  - Vibrate on completion
  - Terminal font size (`11sp` / `13sp` / `15sp`)
  - Clear temporary cache

- **Diagnostics & Developer Links**
  - Export full device + root + recovery + log diagnostics to clipboard with one tap.

---

## Requirements

- **Android 10+ (API 29 or higher)**
- **Root access:** KernelSU, Magisk, or APatch
- **ARM64 / AArch64 device** (recommended standard for modern Android phones)
- **Custom Recovery (Optional but recommended):** OrangeFox, TWRP, or PBRP for direct recovery integration

---

## Download & Installation

1. Go to the **[Releases](../../releases)** tab on this repository.
2. Download the latest APK: `XFLasher-v1.9-release.apk`.
3. If Google Play Protect shows a warning (*"App scan recommended"*), this is normal for self-signed sideloaded root tools — select **Install without scanning** then reinstall.
4. Open **XFLasher** and grant **Root (Superuser)** permission when prompted.
5. Ensure you have a working backup before flashing anything.

### APK Verification (v1.9)
```text
File   : XFLasher-v1.9-release.apk
SHA256 : 7052dd8532ac4e0ca96002b7e384a93bf601a91415c60a79cc6a2d0cc7dedd28
