# AILO Langile

Android aplikazioa (Kotlin + Jetpack Compose) jatetxeko langileentzat. Proiektu honetan **interfazea bakarrik** dago: pantailak, nabigazioa eta diseinu-sistema. Ez dago backendik, ezta datu-base edo autentifikazio errealik.

## Pantailak

| Pantaila | Fitxategia | Edukia |
| --- | --- | --- |
| Saioa hasi | `ui/screens/LoginScreen.kt` | AILO marka, erabiltzailea/pasahitza, "Sartu" botoia (Hasierara eramaten du) |
| Hasiera | `ui/screens/HomeScreen.kt` | Gaurko txanda, hurrengo egunak, ekintza azkarrak |
| Ordutegia | `ui/screens/ScheduleScreen.kt` | Asteko egutegia, laburpena, txanden zerrenda (egun/aste ikuspegia) |
| Eskaerak | `ui/screens/RequestsScreen.kt` | Placeholder: "Kudeatu eskaerak" |
| RRHH | `ui/screens/HrScreen.kt` | Placeholder: "Langilearen gunea" |

## Diseinu-sistema

- Koloreak: `ui/theme/Color.kt` (berdea `#174C3B`, korala `#ED775F`, krema `#F7F8F5`...)
- Tipografia: `ui/theme/Type.kt` (Manrope + AILO hitz-markarako Love Ya Like A Sister)
- Konponenteak: `ui/components/` (goiburua, beheko nabigazioa, placeholder orria, marka)
- Ikonoak: `ui/icons/AiloIcons.kt` (24 dp-ko trazu biribilduak)

Fonts are bundled in `app/src/main/res/font/`, so the app works offline.

## Exekutatu

```bash
cd LangileApp
./gradlew assembleDebug
```

APK-a: `app/build/outputs/apk/debug/app-debug.apk`

Android Studio-n: `File > Open...` → aukeratu `LangileApp` karpeta.

- `compileSdk` / `targetSdk`: 37
- `minSdk`: 26
- JDK: 17 edo berriagoa (JDK 21-ekin probatua)

## Oharrak

- Datuak adibidezkoak dira (`Ane Garate`, 2024ko ekainaren 17–23ko txandak).
- "Sartu" botoiak ez du pasahitzik egiaztatzen; zuzenean Hasiera pantaila erakusten du.
- Eskaerak eta RRHH pantailak diseinuko placeholder estiloa jarraitzen dute.
