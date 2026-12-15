# Android Device Compatibility & Coverage Matrix

## 1. Supported Specifications

| Requirement | Minimum Supported | Recommended / Target |
| :--- | :--- | :--- |
| **Android Version** | Android 8.0 (API Level 26 - Oreo) | Android 14 / 15 (API Level 34 / 35) |
| **RAM** | 3 GB RAM | 6 GB+ RAM |
| **GPS Module** | Standard AGPS | Dual-frequency AGPS (L1 + L5) |
| **Network** | 3G / HSPA+ | 4G LTE / 5G |

---

## 2. OEM Manufacturer Test Coverage Matrix

| Manufacturer | Tested Devices | Custom OS / ROM | Notes / Known Workarounds |
| :--- | :--- | :--- | :--- |
| **Google** | Pixel 6, Pixel 8 Pro | Stock Android 14/15 | Benchmark target. Zero background service kills. |
| **Samsung** | Galaxy S21, Galaxy A53 | One UI 6.0 | Must whitelist RYDA in 'Never sleeping apps' settings. |
| **Xiaomi / POCO**| Redmi Note 12, POCO F5 | MIUI 14 / HyperOS | Requires manual autostart permission grant. |
| **OnePlus** | OnePlus 11, Nord 3 | OxygenOS 14 | Battery optimization whitelist recommended. |
| **Realme / Oppo**| Realme GT 2 | Realme UI 5.0 | High-accuracy location permission required. |
