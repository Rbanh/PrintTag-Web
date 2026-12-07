# Filament Tag Generator

A web application for creating and managing NFC tags for 3D printing filaments. Attach tags to your filament spools so 3D printers can automatically detect material properties and adjust settings accordingly.

## Requirements

**Required:**

- Chrome browser on Android (version 89+)
- NFC-enabled Android device
- HTTPS connection (localhost works for testing)
- NTAG215 or NTAG216 NFC tags (recommended)

**Important:**

NFC features do not work on iOS devices, desktop computers, or other browsers due to Web NFC API limitations.

## Compatible NFC Tags

- **NTAG215** (504 bytes) - ✅ Recommended
- **NTAG216** (888 bytes) - ✅ Recommended
- **NTAG213** (180 bytes) - Limited capacity

## Format Specifications

This application supports two open standards:

- **OpenSpool RFID**: Simple JSON-based format for basic filament data
- **OpenPrintTag**: Comprehensive CBOR-based format with advanced fields

**Creating New Tags:**

- Only OpenSpool (JSON) format is supported when creating new tags
- This ensures compatibility and simplicity for most use cases

**Reading/Updating Existing Tags:**

- Both OpenSpool (JSON) and OpenPrintTag (CBOR) formats are fully supported
- You can read, modify, and re-write tags in either format

### OpenSpool JSON Format (Supported Keys)

When creating new tags, the following JSON structure is used:

```json
{
  "materialType": "PLA",
  "colorHex": "FFFFFF",
  "brand": "Bambu Lab",
  "minTemp": 190,
  "maxTemp": 220,
  "bedTempMin": 50,
  "bedTempMax": 60
}
```

**Supported Keys:**

- `materialType` (string) - Material type (e.g., PLA, PETG, ABS, TPU)
- `colorHex` (string) - Hex color code without # (e.g., FFFFFF)
- `brand` (string) - Manufacturer/brand name
- `minTemp` (number) - Minimum nozzle temperature in °C
- `maxTemp` (number) - Maximum nozzle temperature in °C
- `bedTempMin` (number) - Minimum bed temperature in °C
- `bedTempMax` (number) - Maximum bed temperature in °C

Both formats are compatible with various 3D printing ecosystem tools and slicer software.

## Resources

- [OpenSpool RFID Specification](https://openspool.io/rfid.html)
- [OpenPrintTag Specification](https://specs.openprinttag.org/)
- [Web NFC API Documentation](https://developer.mozilla.org/en-US/docs/Web/API/Web_NFC_API)

## License

To be defined

## Copyright

© 2025 [paxx12](https://github.com/paxx12/)

## Elegoo presets and Android app

The Elegoo picker fills editable OpenSpool fields. Use the White and Black shortcuts for Rapid PETG on a Snapmaker U1 with extended firmware. Tap Write to NFC, hold one writable NTAG215 or NTAG216 against the phone, and read it back before mounting it on the inside-facing spool flange. On Android the app uses native NFC and works offline. In Chrome the site uses Web NFC.

To build the local APK, run `./android/build.sh` with JDK 17 or newer, Android SDK platform 35 and build-tools 35.0.0. The build uses a local signing key under `~/.local/share/printtag-elegoo`. Keep that key for upgrades. Install using `adb install -r build/android/PrintTag-Elegoo.apk`.

Import the JSON files in [orcaslicer](orcaslicer/) with **File → Import → Import Configs** in OrcaSlicer 2.5.3 and choose **Snapmaker U1 (0.4 nozzle)**. These are printer-specific starting settings for textured PEI based on Orca's built-in presets. The sticker supplies spool metadata and the slicer supplies printing settings. Both Rapid PETG colors use the same preset. Verify the packaging temperature ranges. For Rapid PETG the tag defaults use the US specification.

Temperature ranges from ELEGOO: [PLA Plus](https://www.elegoo.com/products/elegoo-pla-plus-3d-printer-filament-1-75mm-colored-1kg), [Rapid PLA Plus](https://www.elegoo.com/products/elegoo-rapid-pla-plus-filament-1-75mm-colored-1kg), [PLA Matte](https://www.elegoo.com/products/pla-matte-filament-1-75mm-colored-1kg), [Rapid PETG](https://us.elegoo.com/products/rapid-petg-filament-1-75mm-colored-1kg), [PETG Pro](https://www.elegoo.com/products/petg-pro-filament-1-75mm-colored-1kg), [ABS](https://ca.elegoo.com/collections/new-arrival-filaments/products/abs-filament-1-75mm-colored-1kg), [ASA](https://www.elegoo.com/products/asa-filament-1-75mm-colored-1kg), [TPU 95A](https://www.elegoo.com/products/tpu-filament-1-75mm-colored-1kg).
