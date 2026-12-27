# XFLasher

**XFLasher** is an Android root utility for flashing raw `.img` partitions, installing AnyKernel3 `.zip` packages, and creating/restoring recovery-compatible backups directly from Android — without needing a PC or custom recovery.

![Version](https://img.shields.io/badge/Version-2.0-blue)
![Platform](https://img.shields.io/badge/Platform-Android%2013%2B%20(API%2033%2B)-green)
![Root](https://img.shields.io/badge/Root-KernelSU%20%7C%20Magisk%20%7C%20APatch-orange)
![Language](https://img.shields.io/badge/Language-English%20%7C%20Bahasa%20Indonesia%20%7C%20Portugu%C3%AAs%20BR-purple)

---

## Features

### Modern Interface
- Built with **Jetpack Compose**, with Liquid Glass, Miuix and Material 3 themes.
- Six destinations (Home, Flash, Backup, Tools, About, Settings), with a floating bar on phones and a rail on tablets.
- Independent navigation styles, wallpaper controls and appearance profiles in Settings.
- English, Bahasa Indonesia and Brazilian Portuguese, selectable from Home or Settings.
- New adaptive launcher icon; the Flash tab uses a lightning-bolt icon.

### Flash
- **Image:** flash raw `.img` files to `boot`, `init_boot`, `vendor_boot`, `recovery`, `vbmeta`, `dtbo`, `modem`, `lk`, `abl`, or `xbl`.
- **AnyKernel:** install AnyKernel3 `.zip` packages automatically through `update-binary`.
- **Queue:** prepare and run multiple flashes in sequence.
- **Profiles:** save and load flash configurations.
- Flash options directly on the screen: verify after write (SHA256), auto-backup before flash, sparse image expansion, decompression (`.gz`, `.lz4`, `.zst`, `.xz`, `.bz2`), and optional write to the inactive A/B slot.
- **Simulation (dry run)** produces a detailed 7-part report without writing to any partition.

### Backup & Restore
- **Recovery:** detects TWRP, OrangeFox, and PBRP automatically and stores backups in the recovery's native format so they appear in its Restore menu.
- **Partition files:** raw partition backup/restore to `/sdcard/XFLasher_Backups`, optional gzip compression, and SHA256 checksum validation on restore.
- Automatic fallback to standard `.img` backup when no custom recovery is found, with a reminder to copy backups to external storage.

### Tools
- **Boot & AVB patcher** — fstab patch, KernelSU injection, vbmeta patch, AVB footer removal.
- **Boot watchdog** — auto-restore a boot backup when Android fails to finish booting.
- **Partitions & slots** — scan block partitions, copy slot data, switch active slot.
- **Super / dynamic partitions** — `lpdump`, logical partition list, metadata backup, resize plan.
- **JavaScript automation** — run structured ES6 scripts against a safe root helper API (`xf`).
- **Inspect files** — ZIP contents, boot image & kernel info, SHA256 / MD5 checksums.
- **Flash history** — recent flash attempts, exit codes, and checksums.

An **experimental features notice** is shown once per session the first time Tools is opened.

### Engine
- Native C helper binary for faster flash/backup with automatic shell fallback.
- Sparse image expansion, compressed image support, and header sanity check to prevent wrong-partition flashes.
- Slot-aware partition resolution and boot/AVB inspection.

### Safety & Maintenance
- Automatic cleanup of selected files after a successful flash.
- Patch outputs saved to `/storage/emulated/0/XFLasher_outputs`.
- Live terminal with a PC-like layout (wide panel, no text wrapping, horizontal & vertical scrolling).
- Diagnostics export, cache cleanup, and reboot control from the Home screen.

---

## Requirements

- **Android 13+ (API 33+)**
- **Root:** KernelSU, Magisk, or APatch
- **ARM64 / AArch64 device**
- Custom recovery (optional): TWRP, OrangeFox, or PBRP

---

## Download & Installation

1. Open the **Releases** section of this repository.
2. Download the latest APK: `XFLasher-v2.0-release.apk`.
3. If Google Play Protect shows a warning (normal for self-signed sideloaded root tools), choose **Install without scanning**.
4. Grant **Root (Superuser)** access when using a feature that requires it.
5. Always create a backup before flashing.

### APK Verification (official v2.0 release)
```text
File   : XFLasher-v2.0-release.apk
SHA256 : 1406665e478afce31a2e3f9c82b864c56adc7b518fbb57a346a811415f21db3c
