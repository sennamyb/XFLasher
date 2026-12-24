# XFLasher UI Direction

## Concept

XFLasher uses a **MUI X-style control console** aesthetic: dense graphite surfaces, crisp 1dp hairlines, square-ish controls, compact typography, and a single muted blue accent for primary actions and active state. The palette is deliberately minimal: one accent, neutral gray for warnings, and one muted rose for errors; no green/amber/red rainbow. No gradients, no glow, no glass cards, no decorative grids, no oversized pill shapes.

The UI is designed for root/flashing work: the user should always see what file is selected, which partition is targeted, and what will happen before confirming. There is no estimated-risk graph or risk-score panel.

The only liquid-glass treatment lives on the navigation chrome (bottom bar and navigation rail): a translucent surface wash, a soft blue lens bloom that tracks the active destination, a refracted rim line, and a glass lens behind the active icon tile. Dimensions, item order, labels, hit targets, and the flat hairline divider stay unchanged, and no cards or content panels use glass.

## Tokens

Implemented in `app/src/main/kotlin/com/xflasher/app/ui/Theme.kt`.

- Canvas `#0A0E13`, surface `#10161E`, elevated `#161F2A`, hairline `#222C38`
- Text: `#E7EEF6` primary, `#9CAABC` secondary, `#6F7D8F` muted
- Accent: `#5E97D8` muted blue, dim container `#1B3149`
- Semantic tones: success/info reuse the accent blue, warning uses neutral gray `#AAB4C0`, danger uses muted rose `#D08C8C`
- Light scheme exists for room-light use; the app defaults to dark because it is a system/root utility used alongside recovery and flashing screens.
- Shapes: 4dp chips, 6dp inputs / buttons / checkboxes / tabs, 8dp panels and terminal blocks. No full-pill cards or pill switches.
- Spacing rhythm: 4 / 6 / 8 / 10 / 12 / 14 / 16dp; screen gutters 16dp.
- Type: sans-serif; headings 18–26sp semibold/bold, body 12–14sp, labels 11–13sp; monospace only for paths, hashes, command output, and partition names.
- Tap targets: minimum 44–48dp height on all interactive rows and buttons.
- Elevation: flat surfaces with 1dp borders; shadow only on framework dialogs/snackbars.

## Components

All reusable pieces live in `app/src/main/kotlin/com/xflasher/app/ui/Components.kt`:

- `Panel` — flat bordered surface, radius 8dp, no tonal elevation.
- `ScreenHeader` — page title with optional subtitle, back button, and trailing actions.
- `PrimaryAction` / `SecondaryAction` / `DangerAction` — 6dp-radius, flat buttons with 44dp minimum height; only one primary accent action per section.
- `MuiTab` / `MuiTabRow` / `SegmentTab` — underline tabs and compact segmented filters.
- `MuiSwitch` / `SwitchRow` — compact 41×22dp track with 16dp thumb.
- `CheckRow` / `ChoiceRow` — square checkbox and radio rows for partitions, fstab modes, and script templates.
- `NavRow` — dense navigation row with optional leading icon, subtitle, trailing text, and chevron.
- `KeyValueRow`, `StatusChip`, `MonoBlock`, `Notice`, `EmptyState`, `XFTextField`, `ConfirmDialog` — structured data display and confirmation patterns.

## Layout and information architecture

- Phone (<600dp): bottom navigation bar with five destinations — Beranda, Flash, Backup, Alat, Tentang. The bar is a flat hairline-topped surface with a compact active indicator, not a floating pill.
- Tablet/wide (>=600dp): navigation rail on the left, content centered with an 820dp max width.
- Each page is a single `LazyColumn` with 16dp gutters. Long queues, profiles, partitions, history, ZIP entries, and log output scroll in the same list.
- **Beranda** — device identity/status first, then primary actions, quick links to the most-used tools, root/security state, device details, and recovery/maintenance.
- **Flash** — tabs for Image, AnyKernel, Antrean, Profil. Image flow is ordered as File & partisi tujuan → header check → options → run / simulate / add to queue. No risk-estimate graph is shown. The Flash tab uses a lightning-bolt icon. "Simulasi tanpa menulis" emits a structured report (target/slot, header & OS, image vs partition size, running vs image kernel, root/ramdisk, AVB/verity, SHA256 integrity, and a plain-language conclusion) without writing anything. After a successful real flash, the selected file is cleared from the picker.
- **Backup** — tabs for Recovery and File partisi; creation flow then saved backups or partition restore flow.
- **Alat** — searchable tool hub grouped by task: Boot & partisi, Analisis & skrip, Sistem & preferensi. Every tool has a leading icon and a one-line purpose. On first open in a session, a clear pop-up tells the user that all tools in this menu are experimental, with backup advice and a single "Saya mengerti" acknowledgement. Boot watchdog is its own tool page under Boot & partisi, separate from Partitions & slots.
- **Otomasi JavaScript** (under Alat) — replaces raw shell scripting with structured JavaScript (Rhino ES6) running through the `xf` host API (`xf.sh`, `xf.run`, `xf.prop`, `xf.partition`, `xf.slot`, `xf.sha256`, `xf.exists`, `xf.read`, `xf.log`, `xf.sleep`) plus `SLOT`, `PART_DIR`, `LOG_FILE`, `TMP_DIR`, and `BLOCK_*` globals. Templates show loops, variables, and exit-code checks; a 120-second timeout and a ClassShutter restrict scripts to the host API.
- **Patch boot & AVB** (under Alat) — offline tools for boot fstab/KernelSU patching, vbmeta verity flags, and AVB footer removal. Results are copied to `/storage/emulated/0/XFLasher_outputs` and never flashed automatically; each tool explains its purpose in plain Indonesian.
- **Tentang** — app purpose, engine capabilities, update checker, links (GitHub `https://github.com/sennamyb/XFLasher`, Telegram), and app info.
- Terminal output uses a full-screen dialog with safe-drawing insets and a PC-style log pane: minimal side gutters, single-line monospace output (`softWrap = false`), and shared horizontal + vertical scrolling so long lines stay readable instead of wrapping or being clipped.
- Language: all user-facing strings go through `Lang.t(en, id)`; switching language recomposes the whole content tree. Indonesian copy uses plain, explicit wording: "Simulasi tanpa menulis" instead of "Uji kering", "Patch image boot" instead of mixed English fragments, "Salin slot" instead of "Cermin slot", and consistent "Muat ulang" / "Pindai" / "Periksa" verbs.

## App icon

- Adaptive icon background: solid graphite `#0E131A`.
- Foreground: a geometric split X monogram (white main stroke, muted blue cross stroke `#5E97D8`) above two partition slot blocks. No gradient, no lightning bolt, no glow.
- `ic_xflasher_logo` mirrors the same mark on a bordered graphite square for legacy/in-app use.
