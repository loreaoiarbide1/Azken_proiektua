# BBDD.md — Firestore datu-basea (langileen kudeaketa)

> **Proiektua:** Ostalaritzarako CRM · AILO  
> **Firebase proiektua:** `ostalaritzakudeaketa`  
> **Aplikazioak:** .NET 8 WPF (mahaigaina) + Kotlin/Jetpack Compose (Android)  
> **Datu-basea:** Cloud Firestore (Native mode, ez-erlazionala)  
> **Bertsioa:** 1.0 · 2026-12-04

---

## Aurkibidea

1. [Firestore ez da taula erlazionalen datu-basea](#1-firestore-ez-da-taula-erlazionalen-datu-basea)
2. [Nola sortu Firestore datu-basea](#2-nola-sortu-firestore-datu-basea)
3. [Datu-ereduaren mapa](#3-datu-ereduaren-mapa)
4. [Bildumak eta eremuak](#4-bildumak-eta-eremuak)
5. [Konbentzioak](#5-konbentzioak)
6. [Dokumentuen adibideak](#6-dokumentuen-adibideak)
7. [Indizeak](#7-indizeak)
8. [Segurtasun-arauak](#8-segurtasun-arauak)
9. [Kodea: .NET 8 WPF](#9-kodea-net-8-wpf)
10. [Kodea: Android Jetpack Compose](#10-kodea-android-jetpack-compose)
11. [Hasierako datuak sortzeko script-a](#11-hasierako-datuak-sortzeko-script-a)
12. [Lineaz kanpoko cachea, kostuak eta mugak](#12-lineaz-kanpoko-cachea-kostuak-eta-mugak)
13. [Egiaztapen-zerrenda](#13-egiaztapen-zerrenda)

---

## 1. Firestore ez da taula erlazionalen datu-basea

Firestore **dokumentu-zuzeneko** datu-basea da. Ez dago `CREATE TABLE`rik, ezta `JOIN`ik ere. Hona hemen baliokidetza:

| SQL kontzeptua | Firestore kontzeptua | Adibidea |
| --- | --- | --- |
| Taula | **Bilduma** (*collection*) | `langileak` |
| Errenkada | **Dokumentua** (*document*) | `langileak/Ab3x...` |
| Zutabea | **Eremua** (*field*) | `izena`, `email`, `rola` |
| Gako primarioa | **Dokumentuaren IDa** | Firebase Auth `uid` |
| Atzerriko gakoa | **Erreferentzia** (`DocumentReference`) | `sailaRef` |
| Taula erlazionatua | **Azpibilduma** (*subcollection*) | `langileak/{id}/dokumentuak` |
| `JOIN` | **Desnormalizazioa** edo bigarren irakurketa | `langileRef` + `langileIzena` |

### 1.1. Firestore-ren ezaugarri nagusiak

- **Eskemarik gabea:** lehen idazketak sortzen ditu bilduma eta eremuak automatikoki. Ez da aldez aurretik `CREATE TABLE` egin behar.
- **Dokumentu bakoitzak bere egitura du:** bi dokumentuk eremu desberdinak izan ditzakete, baina gomendagarria da egitura bera mantentzea.
- **Azpibildumak:** dokumentu baten barruan beste bilduma bat egon daiteke (adibidez, langile baten dokumentuak edo fitxaketak).
- **Erreferentziak:** `DocumentReference` eremuak beste dokumentu bat seinalatzen du; ez dago atzerriko gakorik derrigorrez.
- **Denbora erreala:** `snapshotListener` bidez UI-a automatikoki eguneratzen da.
- **Lineaz kanpoko cachea:** Android SDK-k tokiko cachea du; .NET SDK-k memoria-cachea du.
- **Dokumentuaren muga:** 1 MiB dokumentuko. Zerrenda handiak azpibildumetan edo dokumentu bananduetan gorde.

> **Garrantzitsua:** Firestore-n ez dago “taula” hitzik. Dokumentu honetan “taula” esaten denean, **bilduma** esan nahi da.

---

## 2. Nola sortu Firestore datu-basea

### 2.1. Kontsolatik (urratsak)

1. Joan [Firebase Console](https://console.firebase.google.com/) → aukeratu `ostalaritzakudeaketa` proiektua.
2. Ezkerreko menuan: **Build → Firestore Database → Create database**.
3. Aukeratu **Native mode** (ez Realtime Database).
4. Aukeratu kokapena: `europe-west1` (Belgika) edo `eur3` (Europako eskualde anitza). **Kokapena ezin da geroago aldatu.**
5. Sortu ondoren, **Start collection** botoia agertuko da:
   - Collection ID: `langileak`
   - Add document → **Auto-ID** edo ID propioa (gomendioa: Firebase Auth `uid`).
   - Gehitu eremuak: `izena` (string), `rola` (string), `aktiboa` (boolean), `sortzeData` (timestamp)…
6. Azpibilduma sortzeko: ireki dokumentua → **Start collection** → adibidez `dokumentuak`.
7. **Indexes** fitxan konposatutako indizeak gehitu (ikus [7. atala](#7-indizeak)).
8. **Rules** fitxan segurtasun-arauak itsatsi (ikus [8. atala](#8-segurtasun-arauak)).

> Kontsolak ez du hutsik dagoen bildumarik uzten; lehen dokumentua sortzean “taula” sortzen da. Kode bidez ere sor daiteke (ikus 11. atala).

### 2.2. CLI bidez (gomendatua talde-lanerako)

```bash
# Firebase CLI instalatu (behin)
npm install -g firebase-tools

firebase login

# Proiektuaren erroan
firebase init firestore
# Aukeratu: ostalaritzakudeaketa
# Rules: firestore.rules
# Indexes: firestore.indexes.json

# Arauak eta indizeak argitaratu
firebase deploy --only firestore:rules,firestore:indexes
```

> Repoaren erroan prest daude: `firebase.json`, `.firebaserc`, `firestore.rules`, `firestore.indexes.json` eta `tools/Seed` proiektua. Beraz, `firebase init` egin beharrean, zuzenean `firebase deploy` egin daiteke.

### 2.3. Emulatzailea (garapenean probatzeko)

```bash
firebase emulators:start --only firestore,auth
```

Android/WPF aplikazioak emuladorearen aurka proba daitezke, ekoizpeneko datuak ukitu gabe:

```kotlin
// Android: emuladorea erabili
FirebaseFirestore.getInstance().useEmulator("10.0.2.2", 8080)
FirebaseAuth.getInstance().useEmulator("10.0.2.2", 9099)
```

```csharp
// .NET: emuladorea erabili
Environment.SetEnvironmentVariable("FIRESTORE_EMULATOR_HOST", "localhost:8080");
var db = new FirestoreDbBuilder { ProjectId = "ostalaritzakudeaketa" }.Build();
```

### 2.4. Android proiektua prestatu

Dagoeneko `app/google-services.json` fitxategia badago (`com.langileapp` paketearentzat). Gehitu dependentziak `app/build.gradle.kts` fitxategian:

```kotlin
dependencies {
    // Firebase BoM (dagoeneko 35.2.0)
    implementation(platform("com.google.firebase:firebase-bom:35.2.0"))
    implementation("com.google.firebase:firebase-firestore")
    implementation("com.google.firebase:firebase-auth")

    // .await() erabiltzeko korrutinetan
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.10.2")
}
```

`google-services` plugina jada konfiguratuta dago:

```kotlin
// app/build.gradle.kts
plugins {
    id("com.google.gms.google-services")
}
```

### 2.5. .NET WPF proiektua prestatu

```bash
cd src/WPF/Ostalaritza_aplikazioa/Ostalaritza_aplikazioa

dotnet add package Google.Cloud.Firestore
dotnet add package FirebaseAdmin   # soilik admin tresna/zerbitzarirako
```

> ⚠️ **Segurtasun-oharra:** ez sartu *service account* gakoa (`*.json`) WPF bezeroan banatzen den instalatzailean. Gako horrek proiektu osoa kontrolatzen du. Ekoizpenean:
> - **WPF langilea** → ZPP zerbitzarira (TCP/TLS) → zerbitzariak Admin SDK-rekin idazten du.
> - **WPF administratzailea** → irakurketa zuzena Firestore bidez, baina gakoa makinan babestuta edo zerbitzariaren bidez.
> - **Android** → Firebase Auth + Firestore SDK + segurtasun-arauak.
>
> Google.Cloud.Firestore .NET SDK-k ez du Firebase Auth erabiltzaile-tokena zuzenean erabiltzen; beraz, WPF-ren irakurketa/idazketa egokiena ZPP zerbitzaritik pasatzea da.

---

## 3. Datu-ereduaren mapa

```mermaid
erDiagram
    ENPRESA ||--o{ SAILA : "dauka"
    ENPRESA ||--o{ LANGILEA : "enplegatzen du"
    SAILA ||--o{ LANGILEA : "taldekatzen du"
    LANGILEA ||--o{ ORDUTEGIA : "astekoa"
    ORDUTEGIA ||--o{ TXANDA : "txandak"
    LANGILEA ||--o{ ESKAERA : "egiten du"
    LANGILEA ||--o{ FITXAKETA : "erregistratzen du"
    LANGILEA ||--o{ DOKUMENTUA : "dauka"
    LANGILEA ||--o{ GERTAKARIA : "sortzen du"
    LANGILEA ||--o{ AUDIT : "eragiten du"

    ENPRESA {
        string izena
        map helbidea
        string orduEremua
    }
    SAILA {
        string izena
        reference arduradunRef
    }
    LANGILEA {
        string kodea
        string izena
        string email
        string rola
        reference sailaRef
        map kontratua
        boolean aktiboa
    }
    ORDUTEGIA {
        string langileId
        string astea
        string egoera
    }
    TXANDA {
        string langileId
        string data
        string hasiera
        string amaiera
    }
    ESKAERA {
        string langileId
        string mota
        string egoera
    }
    FITXAKETA {
        string mota
        timestamp data
    }
    DOKUMENTUA {
        string mota
        string fitxategiUrl
    }
    GERTAKARIA {
        string izenburua
        string lehentasuna
    }
    AUDIT {
        string ekintza
        timestamp ts
    }
```

### 3.1. Bildumen zerrenda osoa

| Bilduma / azpibilduma | “Taula” | Erabilera |
| --- | --- | --- |
| `enpresak/{enpresaId}` | Enpresak | Enpresaren datu orokorrak eta ezarpenak |
| `sailak/{sailaId}` | Sailak / departamentuak | Sukaldea, jangela, terraza, administrazioa… |
| `langileak/{langileId}` | **Langileak** | Dokumentu nagusia: rola, kontratua, saila, egoera |
| `langileak/{langileId}/dokumentuak/{dokId}` | Langileen dokumentuak | Kontratuak, nominak, NAN, ziurtagiriak |
| `langileak/{langileId}/fitxaketak/{fitxaketaId}` | Fitxaketak | Sarrera/irteera eta atseden erregistroak |
| `ordutegiak/{ordutegiId}` | Ordutegiak | Langile baten asteko ordutegi-burua |
| `txandak/{txandaId}` | Txandak | Eguneko txanda bakoitza (goizekoa, arratsaldekoa…) |
| `eskaerak/{eskaeraId}` | Eskaerak | Oporrak, egun libreak, txanda-aldaketak, bajak |
| `gertakariak/{gertakariId}` | Gertakariak | Gorabeherak, istripuak, oharrak, argazkiekin |
| `audit/{auditId}` | Audit-loga | Nork zer aldatu duen (trazabilitatea) |

> Etorkizuneko moduluetarako (fakturazioa, biltegia, TPV) bilduma gehiago daude arkitektura-dokumentuan: `produktuak`, `salmentak`, `fakturak`, `hornitzaileak`, `eskaerak` (hornitzaileena), `biltegia`. Dokumentu hau **langileen kudeaketara** zentratzen da.

---

## 4. Bildumak eta eremuak

### 4.1. `enpresak/{enpresaId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `izena` | string | Bai | Enpresaren izen komertziala |
| `helbidea` | map | Ez | `{ kalea, hiria, probintzia, postaKodea, herrialdea }` |
| `telefonoa` | string | Ez | Harremanetarako telefonoa |
| `email` | string | Ez | Helbide elektronikoa |
| `logoUrl` | string | Ez | Storage-ko logoaren URLa |
| `orduEremua` | string | Bai | `"Europe/Madrid"` |
| `moneta` | string | Bai | `"EUR"` |
| `ezarpenak` | map | Ez | `{ oporEgunMax, astekoOrduMax, txandaGoizekoa: {hasiera, amaiera}, ... }` |
| `aktiboa` | boolean | Bai | Enpresa aktiboa den |
| `schemaVersion` | number | Bai | Datu-egituraren bertsioa (hasieran `1`) |
| `sortzeData` | timestamp | Bai | `serverTimestamp()` |
| `eguneratzeData` | timestamp | Bai | `serverTimestamp()` |

### 4.2. `sailak/{sailaId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `izena` | string | Bai | `"Sukaldea"`, `"Jangela"`, `"Terraza"`, `"Administrazioa"` |
| `deskribapena` | string | Ez | Sailaren azalpena |
| `kolorea` | string | Ez | UI-rako kolorea, adibidez `"#ED775F"` |
| `arduradunRef` | reference | Ez | `langileak/{langileId}` |
| `enpresaRef` | reference | Bai | `enpresak/{enpresaId}` |
| `aktiboa` | boolean | Bai | Saila martxan dagoen |
| `sortzeData` | timestamp | Bai | |
| `eguneratzeData` | timestamp | Bai | |

### 4.3. `langileak/{langileId}` — dokumentu nagusia

> **Dokumentuaren IDa = Firebase Auth `uid`.** Horrela segurtasun-arauak sinpleak dira (`request.auth.uid == langileId`) eta langileak bere dokumentua zuzenean irakur dezake. Langile bat sortu aurretik, sortu Firebase Auth erabiltzailea Admin SDK-rekin eta erabili haren `uid`.

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `kodea` | string | Bai | Giza-kode irakurgarria, adibidez `"EMP-014"` (bakarra) |
| `authUid` | string | Bai | Firebase Auth `uid` (berdina dokumentuaren IDarekin) |
| `enpresaRef` | reference | Bai | `enpresak/{enpresaId}` |
| `izena` | string | Bai | Izena |
| `abizena` | string | Bai | Lehen abizena |
| `bigarrenAbizena` | string | Ez | Bigarren abizena |
| `email` | string | Bai | Firebase Auth-eko email bera |
| `telefonoa` | string | Ez | |
| `jaiotzeData` | string | Ez | `"YYYY-MM-DD"` (ordua ez duenez, string seguruagoa) |
| `helbidea` | map | Ez | `{ kalea, hiria, probintzia, postaKodea, herrialdea }` |
| `nan` | string | Ez | NAN/NIF — **datu sentikorra** |
| `gizarteSegurantzaZenbakia` | string | Ez | **Datu sentikorra** |
| `rola` | string | Bai | `ADMIN` \| `KUDEATZAILEA` \| `LANGILEA` |
| `sailaRef` | reference | Ez | `sailak/{sailaId}` |
| `kargua` | string | Ez | `"Sukaldaria"`, `"Zerbitzaria"`, `"Arduraduna"`… |
| `kontratua` | map | Bai | Ikus beheko azpiegitura |
| `aktiboa` | boolean | Bai | Lanean dagoen ala ez |
| `bajaData` | string \| null | Ez | `"YYYY-MM-DD"` baja egonez gero |
| `bajaArrazoia` | string \| null | Ez | |
| `argazkiUrl` | string \| null | Ez | Firebase Storage-ko argazkia |
| `txandaLehenetsia` | string | Ez | `GOIZEKO` \| `ARRATSALDEKO` \| `GAUEKO` \| `TXANDALAKA` |
| `hizkuntza` | string | Ez | `"eu"` \| `"es"` \| `"en"` |
| `ohikoKokapena` | string \| null | Ez | `"Sukaldea"`, `"Jangela"`… |
| `azkenSarreraData` | timestamp \| null | Ez | Azken fitxaketa (sarrera) |
| `bertsioa` | number | Bai | Konkurrentzia optimistakoa (hasieran `1`) |
| `sortzeData` | timestamp | Bai | `serverTimestamp()` |
| `eguneratzeData` | timestamp | Bai | `serverTimestamp()` |
| `sortuZuenaRef` | reference \| null | Ez | Nork sortu duen |

#### `kontratua` azpiegitura

| Eremua | Mota | Deskribapena |
| --- | --- | --- |
| `mota` | string | `INDEFINITUA` \| `ALDI_BATERAKOA` \| `PRAKTIKAK` \| `BEZEROZ_KANPOKOA` |
| `hasieraData` | string | `"YYYY-MM-DD"` |
| `amaieraData` | string \| null | `null` kontratu indefinitearentzat |
| `astekoOrduak` | number | Adibidez `40` |
| `lanaldia` | string | `OSOA` \| `PARTZIALA` |
| `soldataGordina` | number | Urteko soldata gordina (€) — **datu sentikorra** |
| `kategoria` | string | Lanbide-kategoria |
| `oharra` | string | Ez |

> ⚠️ **Inoiz ez gorde pasahitzik** `langileak` dokumentuan. Pasahitza Firebase Auth-ek kudeatzen du. `nan` eta `soldataGordina` bezalako datuak babestu behar dira arauekin; behar izanez gero, bilduma bereizi batean gorde (adibidez `langileak/{id}/pribatua/datuak`) admin-soilekin.

### 4.4. `langileak/{langileId}/dokumentuak/{dokId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `mota` | string | Bai | `KONTRATUA` \| `NOMINA` \| `NAN` \| `ZIURTAGIRIA` \| `BESTE` |
| `izena` | string | Bai | Erakusteko izena |
| `fitxategiUrl` | string | Bai | Firebase Storage-ko URLa |
| `mime` | string | Ez | `application/pdf`, `image/jpeg`… |
| `tamainaBytes` | number | Ez | Fitxategiaren tamaina |
| `data` | string | Bai | Dokumentuaren data `"YYYY-MM-DD"` |
| `igorleRef` | reference | Ez | Nork igo duen |
| `ikusia` | boolean | Bai | Langileak ikusi duen |
| `sortzeData` | timestamp | Bai | |

### 4.5. `langileak/{langileId}/fitxaketak/{fitxaketaId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `mota` | string | Bai | `SARRERA` \| `IRTEERA` \| `ATSEDEN_HASIERA` \| `ATSEDEN_AMAIA` |
| `data` | timestamp | Bai | Une zehatza (UTC) |
| `dataKatea` | string | Bai | `"YYYY-MM-DD"` erraz iragazteko |
| `langileId` | string | Bai | Auth `uid` (arauetarako) |
| `txandaRef` | reference \| null | Ez | `txandak/{txandaId}` |
| `kokapena` | geopoint \| null | Ez | GPS kokapena (aukerakoa) |
| `gailua` | string | Ez | `"Android"`, `"WPF"`, gailuaren modeloa |
| `oharra` | string \| null | Ez | |
| `sortzeData` | timestamp | Bai | |

> Fitxaketak azpibilduma gisa gordetzeak langile bakoitzaren historikoa isolatzen du. Hilabeteko txostena egiteko: `dataKatea >= "2026-12-01"` eta `dataKatea <= "2026-12-31"`.

### 4.6. `ordutegiak/{ordutegiId}` — asteko burua

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `langileId` | string | Bai | Auth `uid` |
| `langileRef` | reference | Bai | `langileak/{langileId}` |
| `enpresaRef` | reference | Bai | |
| `astea` | string | Bai | `"2026-W49"` (ISO astea) |
| `hasieraData` | string | Bai | Astelehena `"YYYY-MM-DD"` |
| `amaieraData` | string | Bai | Igandea `"YYYY-MM-DD"` |
| `egoera` | string | Bai | `ZIRRIBORROA` \| `ARGITARATUA` |
| `orduGuztira` | number | Bai | Astean zeharreko orduak (adibidez `40`) |
| `argitaratzaileaRef` | reference \| null | Ez | Nork argitaratu duen |
| `argitaratzeData` | timestamp \| null | Ez | |
| `bertsioa` | number | Bai | |
| `sortzeData` | timestamp | Bai | |
| `eguneratzeData` | timestamp | Bai | |

> **Zergatik burua eta txandak bereizita?** Asteko ordutegia dokumentu bakar batean gordetzea erraza da irakurtzeko, baina “gaur nor dago lanean?” bezalako administrazio-kontsultetarako txanda bakoitza dokumentu bat izatea eraginkorragoa da. Hori dela eta, `txandak` bilduma independentea da.

### 4.7. `txandak/{txandaId}` — txanda bakoitza

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `ordutegiRef` | reference \| null | Ez | `ordutegiak/{ordutegiId}` |
| `langileId` | string | Bai | Auth `uid` |
| `langileRef` | reference | Bai | `langileak/{langileId}` |
| `enpresaRef` | reference | Bai | |
| `sailaRef` | reference \| null | Ez | `sailak/{sailaId}` |
| `data` | string | Bai | `"YYYY-MM-DD"` |
| `hasiera` | string | Bai | `"HH:mm"` |
| `amaiera` | string | Bai | `"HH:mm"` |
| `atsedenaMinutu` | number | Bai | Adibidez `30` |
| `orduak` | number | Bai | Ordu efektiboak (atsedena kenduta) |
| `mota` | string | Bai | `GOIZEKO` \| `ARRATSALDEKO` \| `GAUEKO` \| `ERDIKO` \| `ATSEDENA` |
| `egoera` | string | Bai | `PLANIFICATUA` \| `EGIAZTATUA` \| `ALDATUTA` \| `EZEZTATUA` |
| `oharra` | string \| null | Ez | |
| `sortzeData` | timestamp | Bai | |
| `eguneratzeData` | timestamp | Bai | |

### 4.8. `eskaerak/{eskaeraId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `langileId` | string | Bai | Auth `uid` (arauetarako) |
| `langileRef` | reference | Bai | `langileak/{langileId}` |
| `enpresaRef` | reference | Bai | |
| `mota` | string | Bai | `OPORRAK` \| `EGUN_LIBREA` \| `TXANDA_ALDAKETA` \| `BAJA` \| `BESTE` |
| `hasieraData` | string | Bai | `"YYYY-MM-DD"` |
| `amaieraData` | string | Bai | `"YYYY-MM-DD"` |
| `egunKopurua` | number | Ez | |
| `arrazoia` | string | Ez | Langilearen azalpena |
| `txandaRef` | reference \| null | Ez | Aldatu nahi den txanda |
| `txandaBerria` | map \| null | Ez | `{ data, hasiera, amaiera, sailaRef }` |
| `egoera` | string | Bai | `ZAIN` \| `ONARTUTA` \| `UKATUTA` \| `BERTAN_BEHERA` |
| `sortzeData` | timestamp | Bai | |
| `ebazteData` | timestamp \| null | Ez | |
| `ebazleRef` | reference \| null | Ez | Admin/kudeatzailea |
| `adminOharra` | string \| null | Ez | |
| `eranskinak` | array\<string\> | Ez | Storage-ko URLak (max 10) |

### 4.9. `gertakariak/{gertakariId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `langileId` | string | Bai | Nork jakinarazi duen |
| `langileRef` | reference | Bai | |
| `sailaRef` | reference \| null | Ez | |
| `izenburua` | string | Bai | Laburpena |
| `deskribapena` | string | Bai | Xehetasuna |
| `mota` | string | Bai | `ISTRIPUA` \| `MATXURA` \| `BEZEROAREN_KEXA` \| `SEGURTASUNA` \| `BESTE` |
| `lehentasuna` | string | Bai | `BAXA` \| `NORMALA` \| `ALTUA` \| `KRITIKOA` |
| `irudiaUrl` | string \| null | Ez | Storage-ko argazkia |
| `egoera` | string | Bai | `IREKIA` \| `AZTERTZEN` \| `ITXITA` |
| `sortzeData` | timestamp | Bai | |
| `eguneratzeData` | timestamp | Bai | |

### 4.10. `audit/{auditId}`

| Eremua | Mota | Derrigorrezkoa | Deskribapena |
| --- | --- | --- | --- |
| `aktoreId` | string | Bai | Auth `uid` |
| `aktoreRef` | reference \| null | Ez | `langileak/{uid}` |
| `ekintza` | string | Bai | `SORTU` \| `EGUNERATU` \| `EZABATU` \| `SAIO_HASIERA`… |
| `entitatea` | string | Bai | `langileak`, `txandak`, `eskaerak`… |
| `entitateId` | string | Bai | Dokumentuaren IDa |
| `aurretik` | map \| null | Ez | Aldaketaren aurretiko datuak |
| `ondoren` | map \| null | Ez | Aldaketaren osteko datuak |
| `ts` | timestamp | Bai | `serverTimestamp()` |
| `ip` | string \| null | Ez | |
| `gailua` | string \| null | Ez | |
| `correlationId` | string \| null | Ez | Mezu/eragiketa lotzeko |

> `audit` bilduma **zerbitzariak soilik** idazten du (Admin SDK). Bezeroek ezingo dute aldatu.

### 4.11. TPV bildumak (SQLite-tik migratuta)

> Iturria: `tpv.db` (SQLite). Mapaketa osoa eta eremu-motak: `tablak.txt`. Datu-migrazioa: `tools/SeedTpv`.

| Bilduma | "Taula" | Eremu nagusiak |
| --- | --- | --- |
| `erabiltzaileak/{id}` | Usuario | `login`, `passHash`, `izena`, `rola`, `aktiboa` |
| `mahaiak/{id}` | Mesa | `zenbakia`, `edukiera` |
| `produktuak/{id}` | Producto | `izena`, `prezioa`, `stocka`, `osagaiak[]`, `kategoria`, `aktiboa` |
| `erreserbak/{id}` | Reserva | `mahaiRef`, `data`, `txanda`, `komentsalKopurua`, `erabiltzaileRef`, `bezeroIzena`, `egoera` |
| `pedidoak/{id}` | Pedido | `erabiltzaileRef`, `dataOrdua`, `egoera`, `guztira` |
| `pedidoak/{pedidoId}/lineak/{id}` | LineaPedido | `produktuRef`, `kantitatea`, `unitatePrezioa`, `produktuIzena` |

Migrazioan: atzerriko gakoak `DocumentReference` bihurtu dira, `INTEGER` 0/1 -> `boolean`, eta data-testuak -> `Timestamp`.

---

## 5. Konbentzioak

### 5.1. Izenak

- **Bildumak:** pluralez, minuskulaz, azenturik gabe: `langileak`, `sailak`, `txandak`, `eskaerak`.
- **Eremuak:** `camelCase`: `bigarrenAbizena`, `sortzeData`, `sailaRef`.
- **Enum balioak:** MAIUSKULAZ eta marra baxuekin: `ALDI_BATERAKOA`, `EGUN_LIBREA`.
- **Dokumentu IDak:** Firebase Auth `uid` langileentzat; bestela Auto-ID. Ez erabili izenak edo emailak ID gisa.

### 5.2. Data eta orduak

| Kasua | Mota | Adibidea |
| --- | --- | --- |
| Une zehatza (fitxaketa, audit) | Firestore `Timestamp` | `serverTimestamp()` |
| Eguna soilik (jaiotza, oporrak) | string `YYYY-MM-DD` | `"2026-12-04"` |
| Ordua soilik (txanda) | string `HH:mm` | `"15:30"` |
| Astea | string ISO | `"2026-W49"` |

> Data soilak string gisa gordetzeak saihesten du ordu-eremuaren nahasmena (UTC vs Europe/Madrid). Une zehatzak beti UTC bezala gorde eta UI-an `Europe/Madrid`-era bihurtu.

### 5.3. Erreferentziak eta desnormalizazioa

- Gorde `langileRef` (`DocumentReference`) erlazioa egiteko.
- Gorde `langileId` string gisa arauetarako eta kontsulta errazetarako.
- Irakurketa askoko datuak desnormalizatu: adibidez `txandak` dokumentuan `langileIzena` eta `saila` gordetzea, UI-an `JOIN`ik ez egiteko. Baina datua aldatzen denean eguneratu behar da (Cloud Function edo zerbitzariaren bidez).
- Ez gorde dokumentu handirik (argazkiak, PDFak) Firestore-n: erabili **Firebase Storage** eta gorde `fitxategiUrl`.

### 5.4. Konkurrentzia eta bertsioa

Dokumentu kritikoetan `bertsioa` eremua erabili:

```text
1. Irakurri dokumentua → bertsioa = 3
2. Eguneratu: non bertsioa == 3 → bertsioa = 4
3. Beste norbaitek aldatu badu, transakzioa berriro saiatu
```

Firestore transakzioak erabili (`RunTransactionAsync` .NET-en, `runTransaction` Androiden).

### 5.5. Firestore-ren mugak

| Muga | Balioa | Ondorioa |
| --- | --- | --- |
| Dokumentuaren tamaina | 1 MiB | Ez gorde PDFak/argazkiak zuzenean |
| Eremu kopurua dokumentuko | 20.000 | Ez da arazoa normalean |
| Idazketa segundoko dokumentu batean | ~1/s | Ez erabili kontagailu bakarra (erabili banatutako kontagailua) |
| Batch-eko eragiketak | 500 | Seed script-a batch-etan zatitu |
| Bildumaren sakonera | 100 | Ez nesting gehiegi |
| Kontsulta baten emaitza | 1 MiB inguru | Paginatu `limit()` + `startAfter()` |
| `UNIQUE` murrizketa | Ez dago | `kodea`/`email` bakarra izateko, egiaztatu transakzioan edo zerbitzarian |

---

## 6. Dokumentuen adibideak

### 6.1. Langile bat

```json
{
  "kodea": "EMP-014",
  "authUid": "F3k9...Xy2",
  "enpresaRef": "enpresak/enp-001",
  "izena": "Ane",
  "abizena": "Garate",
  "bigarrenAbizena": "Lasa",
  "email": "ane.garate@ailo.eus",
  "telefonoa": "+34 600 123 456",
  "jaiotzeData": "1998-04-12",
  "helbidea": {
    "kalea": "Kale Nagusia 12, 3B",
    "hiria": "Bilbo",
    "probintzia": "Bizkaia",
    "postaKodea": "48001",
    "herrialdea": "ES"
  },
  "nan": "12345678Z",
  "gizarteSegurantzaZenbakia": "281234567890",
  "rola": "LANGILEA",
  "sailaRef": "sailak/saila-jangela",
  "kargua": "Zerbitzaria",
  "kontratua": {
    "mota": "INDEFINITUA",
    "hasieraData": "2024-06-01",
    "amaieraData": null,
    "astekoOrduak": 40,
    "lanaldia": "OSOA",
    "soldataGordina": 24000,
    "kategoria": "Ostalaritza-langilea",
    "oharra": ""
  },
  "aktiboa": true,
  "bajaData": null,
  "bajaArrazoia": null,
  "argazkiUrl": "https://storage.googleapis.com/.../ane.jpg",
  "txandaLehenetsia": "ARRATSALDEKO",
  "hizkuntza": "eu",
  "ohikoKokapena": "Jangela",
  "azkenSarreraData": "2026-12-04T07:58:12Z",
  "bertsioa": 1,
  "sortzeData": "2026-11-20T09:00:00Z",
  "eguneratzeData": "2026-12-04T07:58:12Z",
  "sortuZuenaRef": "langileak/ADMIN_UID"
}
```

### 6.2. Txanda bat

```json
{
  "ordutegiRef": "ordutegiak/ord-2026-w49-emp014",
  "langileId": "F3k9...Xy2",
  "langileRef": "langileak/F3k9...Xy2",
  "enpresaRef": "enpresak/enp-001",
  "sailaRef": "sailak/saila-jangela",
  "data": "2026-12-04",
  "hasiera": "15:30",
  "amaiera": "23:30",
  "atsedenaMinutu": 30,
  "orduak": 7.5,
  "mota": "ARRATSALDEKO",
  "egoera": "PLANIFICATUA",
  "oharra": "",
  "sortzeData": "2026-11-28T10:00:00Z",
  "eguneratzeData": "2026-11-28T10:00:00Z"
}
```

### 6.3. Eskaera bat

```json
{
  "langileId": "F3k9...Xy2",
  "langileRef": "langileak/F3k9...Xy2",
  "enpresaRef": "enpresak/enp-001",
  "mota": "OPORRAK",
  "hasieraData": "2026-12-20",
  "amaieraData": "2026-12-27",
  "egunKopurua": 8,
  "arrazoia": "Gabonak familiarekin",
  "txandaRef": null,
  "txandaBerria": null,
  "egoera": "ZAIN",
  "sortzeData": "2026-12-04T11:15:00Z",
  "ebazteData": null,
  "ebazleRef": null,
  "adminOharra": null,
  "eranskinak": []
}
```

### 6.4. Fitxaketa bat

```json
{
  "mota": "SARRERA",
  "data": "2026-12-04T07:58:12Z",
  "dataKatea": "2026-12-04",
  "langileId": "F3k9...Xy2",
  "txandaRef": "txandak/tx-2026-12-04-emp014",
  "kokapena": { "latitude": 43.2630, "longitude": -2.9350 },
  "gailua": "Android / Pixel 8",
  "oharra": "",
  "sortzeData": "2026-12-04T07:58:12Z"
}
```

---

## 7. Indizeak

Firestore-k indize automatikoak sortzen ditu eremu bakarretarako, baina **berdintasuna + ordena** konbinatzen denean indize konposatua behar da. Kontsolak errore-mezu bat emango du beharrezkoa denean, eta esteka bat indizea sortzeko.

| Bilduma | Eremuak | Kontsulta |
| --- | --- | --- |
| `langileak` | `aktiboa` ASC, `izena` ASC | Langile aktiboen zerrenda |
| `langileak` | `aktiboa` ASC, `rola` ASC, `izena` ASC | Rolaren arabera iragazitako langileak |
| `langileak` | `sailaRef` ASC, `aktiboa` ASC | Saileko langileak |
| `langileak` | `email` ASC | Email bidez bilatu |
| `langileak` | `kodea` ASC | Giza-kode bidez bilatu (`EMP-014`) |
| `txandak` | `data` ASC, `sailaRef` ASC | Eguneko txandak sailez |
| `txandak` | `langileId` ASC, `data` ASC | Langile baten txandak |
| `eskaerak` | `egoera` ASC, `sortzeData` DESC | Zain dauden eskaerak |
| `eskaerak` | `langileId` ASC, `egoera` ASC | Langile baten eskaerak |
| `gertakariak` | `egoera` ASC, `lehentasuna` DESC, `sortzeData` DESC | Irekitako gertakariak |
| `fitxaketak` (collection group) | `langileId` ASC, `data` DESC | Langile baten fitxaketak |
| `audit` | `entitatea` ASC, `entitateId` ASC, `ts` DESC | Dokumentu baten historikoa |

### `firestore.indexes.json` adibidea

```json
{
  "indexes": [
    {
      "collectionGroup": "langileak",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "aktiboa", "order": "ASCENDING" },
        { "fieldPath": "izena", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "langileak",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "aktiboa", "order": "ASCENDING" },
        { "fieldPath": "rola", "order": "ASCENDING" },
        { "fieldPath": "izena", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "txandak",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "data", "order": "ASCENDING" },
        { "fieldPath": "sailaRef", "order": "ASCENDING" }
      ]
    },
    {
      "collectionGroup": "eskaerak",
      "queryScope": "COLLECTION",
      "fields": [
        { "fieldPath": "egoera", "order": "ASCENDING" },
        { "fieldPath": "sortzeData", "order": "DESCENDING" }
      ]
    },
    {
      "collectionGroup": "fitxaketak",
      "queryScope": "COLLECTION_GROUP",
      "fields": [
        { "fieldPath": "langileId", "order": "ASCENDING" },
        { "fieldPath": "data", "order": "DESCENDING" }
      ]
    }
  ],
  "fieldOverrides": []
}
```

```bash
firebase deploy --only firestore:indexes
```

---

## 8. Segurtasun-arauak

### 8.1. Rola custom claim gisa

Rola **ez** da Firestore-ko `rola` eremutik irakurtzen arauetan (bezeroak ezin du aldatu, baina tinta gehiago kostatzen da). Erabili Firebase Auth **custom claim**:

```csharp
// Admin SDK / ZPP zerbitzaria (behin, langilea sortzean)
await FirebaseAuth.DefaultInstance.SetCustomUserClaimsAsync(uid, new Dictionary<string, object>
{
    ["role"] = "ADMIN" // edo "KUDEATZAILEA", "LANGILEA"
});
```

> Erabiltzaileak berriro saioa hasi edo tokena berritu behar du claim berria ikusteko.

### 8.2. `firestore.rules`

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function isSignedIn() {
      return request.auth != null;
    }

    function isAdmin() {
      return isSignedIn() && request.auth.token.role == 'ADMIN';
    }

    function isManager() {
      return isSignedIn()
        && request.auth.token.role in ['ADMIN', 'KUDEATZAILEA'];
    }

    // langileak/{langileId} dokumentuaren IDa = Auth uid
    function isSelf(langileId) {
      return isSignedIn() && request.auth.uid == langileId;
    }

    // ---------- Enpresa eta sailak ----------
    match /enpresak/{enpresaId} {
      allow read: if isSignedIn();
      allow write: if isAdmin();
    }

    match /sailak/{sailaId} {
      allow read: if isSignedIn();
      allow write: if isManager();
    }

    // ---------- Langileak ----------
    match /langileak/{langileId} {
      // Langileak bere dokumentua irakurri dezake; adminak guztiak.
      allow get: if isManager() || isSelf(langileId);
      allow list: if isManager();
      allow create, update, delete: if isAdmin();

      match /dokumentuak/{dokId} {
        allow read: if isAdmin() || isManager() || isSelf(langileId);
        allow write: if isAdmin() || isManager();
      }

      match /fitxaketak/{fitxaketaId} {
        allow read: if isAdmin() || isManager() || isSelf(langileId);
        allow create: if isSelf(langileId)
          && request.resource.data.langileId == request.auth.uid;
        allow update, delete: if isAdmin();
      }
    }

    // ---------- Ordutegiak eta txandak ----------
    match /ordutegiak/{ordutegiId} {
      allow read: if isManager()
        || (isSignedIn() && resource.data.langileId == request.auth.uid);
      allow write: if isManager();
    }

    match /txandak/{txandaId} {
      allow read: if isManager()
        || (isSignedIn() && resource.data.langileId == request.auth.uid);
      allow write: if isManager();
    }

    // ---------- Eskaerak ----------
    match /eskaerak/{eskaeraId} {
      allow read: if isManager()
        || (isSignedIn() && resource.data.langileId == request.auth.uid);

      allow create: if isSignedIn()
        && request.resource.data.langileId == request.auth.uid
        && request.resource.data.egoera == 'ZAIN';

      // Langileak bere eskaera bertan behera utz dezake; kudeatzaileak ebazten du.
      allow update: if isManager()
        || (isSignedIn()
            && resource.data.langileId == request.auth.uid
            && request.resource.data.egoera == 'BERTAN_BEHERA');

      allow delete: if isAdmin();
    }

    // ---------- Gertakariak ----------
    match /gertakariak/{gertakariId} {
      allow read: if isSignedIn();
      allow create: if isSignedIn();
      allow update, delete: if isManager();
    }

    // ---------- Audit ----------
    match /audit/{auditId} {
      allow read: if isAdmin();
      allow write: if false; // zerbitzariak soilik (Admin SDK)
    }
  }
}
```

### 8.3. Arauen probak

```bash
firebase emulators:start --only firestore,auth
# Beste terminal batean:
firebase emulators:exec --only firestore,auth "npm test"
```

> Arauak argitaratu aurretik probatu **emulatzailean**. Firestore arauak ez dira “konfigurazio” hutsa: segurtasun-geruza nagusia dira.

---

## 9. Kodea: .NET 8 WPF

### 9.1. Modeloak

```csharp
using Google.Cloud.Firestore;

namespace Ostalaritza_aplikazioa.Models;

[FirestoreData]
public class Langilea
{
    [FirestoreDocumentId]
    public string Id { get; set; } = "";

    [FirestoreProperty("kodea")]
    public string Kodea { get; set; } = "";

    [FirestoreProperty("authUid")]
    public string AuthUid { get; set; } = "";

    [FirestoreProperty("izena")]
    public string Izena { get; set; } = "";

    [FirestoreProperty("abizena")]
    public string Abizena { get; set; } = "";

    [FirestoreProperty("email")]
    public string Email { get; set; } = "";

    [FirestoreProperty("rola")]
    public string Rola { get; set; } = "LANGILEA";

    [FirestoreProperty("sailaRef")]
    public DocumentReference? SailaRef { get; set; }

    [FirestoreProperty("kontratua")]
    public Kontratua Kontratua { get; set; } = new();

    [FirestoreProperty("aktiboa")]
    public bool Aktiboa { get; set; } = true;

    [FirestoreProperty("bertsioa")]
    public long Bertsioa { get; set; } = 1;

    [FirestoreProperty("sortzeData")]
    public Timestamp SortzeData { get; set; }

    [FirestoreProperty("eguneratzeData")]
    public Timestamp EguneratzeData { get; set; }
}

[FirestoreData]
public class Kontratua
{
    [FirestoreProperty("mota")]
    public string Mota { get; set; } = "INDEFINITUA";

    [FirestoreProperty("hasieraData")]
    public string HasieraData { get; set; } = "";

    [FirestoreProperty("amaieraData")]
    public string? AmaieraData { get; set; }

    [FirestoreProperty("astekoOrduak")]
    public long AstekoOrduak { get; set; }

    [FirestoreProperty("lanaldia")]
    public string Lanaldia { get; set; } = "OSOA";

    [FirestoreProperty("soldataGordina")]
    public double SoldataGordina { get; set; }
}
```

### 9.2. Errepositorioa (CRUD + denbora erreala)

```csharp
using Google.Cloud.Firestore;
using Ostalaritza_aplikazioa.Models;

namespace Ostalaritza_aplikazioa.Data;

public sealed class LangileRepository
{
    private readonly FirestoreDb _db;
    private readonly CollectionReference _langileak;

    public LangileRepository(FirestoreDb db)
    {
        _db = db;
        _langileak = db.Collection("langileak");
    }

    // Langile aktiboen zerrenda (behin-behineko irakurketa)
    public async Task<List<Langilea>> AktiboakLortuAsync()
    {
        var snapshot = await _langileak
            .WhereEqualTo("aktiboa", true)
            .OrderBy("izena")
            .GetSnapshotAsync();

        return snapshot.Documents
            .Select(d => d.ConvertTo<Langilea>())
            .ToList();
    }

    // Denbora errealeko entzulea (WPF UI automatikoki eguneratzeko)
    public FirestoreChangeListener BehatuAktiboak(Action<List<Langilea>> onChange)
    {
        var query = _langileak
            .WhereEqualTo("aktiboa", true)
            .OrderBy("izena");

        return query.Listen(snapshot =>
        {
            var langileak = snapshot.Documents
                .Select(d => d.ConvertTo<Langilea>())
                .ToList();

            // WPF-eko hari nagusira itzuli
            System.Windows.Application.Current.Dispatcher.Invoke(() => onChange(langileak));
        });
    }

    public async Task SortuAsync(string uid, Langilea langilea)
    {
        var data = new Dictionary<string, object>
        {
            ["kodea"] = langilea.Kodea,
            ["authUid"] = uid,
            ["izena"] = langilea.Izena,
            ["abizena"] = langilea.Abizena,
            ["email"] = langilea.Email,
            ["rola"] = langilea.Rola,
            ["sailaRef"] = langilea.SailaRef!,
            ["kontratua"] = new Dictionary<string, object>
            {
                ["mota"] = langilea.Kontratua.Mota,
                ["hasieraData"] = langilea.Kontratua.HasieraData,
                ["amaieraData"] = langilea.Kontratua.AmaieraData!,
                ["astekoOrduak"] = langilea.Kontratua.AstekoOrduak,
                ["lanaldia"] = langilea.Kontratua.Lanaldia,
                ["soldataGordina"] = langilea.Kontratua.SoldataGordina
            },
            ["aktiboa"] = langilea.Aktiboa,
            ["bertsioa"] = 1,
            ["sortzeData"] = FieldValue.ServerTimestamp,
            ["eguneratzeData"] = FieldValue.ServerTimestamp
        };

        await _langileak.Document(uid).SetAsync(data);
    }

    public async Task EguneratuAsync(string uid, Dictionary<string, object> aldaketak)
    {
        aldaketak["eguneratzeData"] = FieldValue.ServerTimestamp;
        await _langileak.Document(uid).UpdateAsync(aldaketak);
    }

    public async Task EzabatuAsync(string uid)
    {
        await _langileak.Document(uid).DeleteAsync();
    }

    // Transakzioa: bertsioa egiaztatu eta eguneratu
    public async Task<bool> EguneratuBertsioarekinAsync(
        string uid, long esperoBertsioa, Dictionary<string, object> aldaketak)
    {
        return await _db.RunTransactionAsync(async transaction =>
        {
            var docRef = _langileak.Document(uid);
            var snapshot = await transaction.GetSnapshotAsync(docRef);

            if (!snapshot.Exists) return false;
            if (snapshot.GetValue<long>("bertsioa") != esperoBertsioa) return false;

            aldaketak["bertsioa"] = esperoBertsioa + 1;
            aldaketak["eguneratzeData"] = FieldValue.ServerTimestamp;
            transaction.Update(docRef, aldaketak);
            return true;
        });
    }
}
```

### 9.3. WPF ViewModel-a

```csharp
using System.Collections.ObjectModel;
using CommunityToolkit.Mvvm.ComponentModel;
using Google.Cloud.Firestore;
using Ostalaritza_aplikazioa.Data;
using Ostalaritza_aplikazioa.Models;

namespace Ostalaritza_aplikazioa.ViewModels;

public partial class LangileakViewModel : ObservableObject
{
    private readonly LangileRepository _repo;
    private FirestoreChangeListener? _listener;

    public ObservableCollection<Langilea> Langileak { get; } = new();

    public LangileakViewModel(FirestoreDb db)
    {
        _repo = new LangileRepository(db);
    }

    public void Kargatu()
    {
        _listener = _repo.BehatuAktiboak(langileak =>
        {
            Langileak.Clear();
            foreach (var l in langileak) Langileak.Add(l);
        });
    }

    public async Task ItxiAsync()
    {
        if (_listener is not null) await _listener.StopAsync();
    }
}
```

> `CommunityToolkit.Mvvm` paketea behar da `ObservableObject`-entzat: `dotnet add package CommunityToolkit.Mvvm`.

### 9.4. Konexioa

```csharp
using Google.Cloud.Firestore;

// Garapena: service account fitxategia
Environment.SetEnvironmentVariable(
    "GOOGLE_APPLICATION_CREDENTIALS",
    @"C:\aldatu\bidea\ostalaritzakudeaketa-service-account.json");

var db = await FirestoreDb.CreateAsync("ostalaritzakudeaketa");
```

> Ekoizpenean, WPF-k **ez** luke service account-ik izango. Konexioa ZPP zerbitzariaren bidez egin, edo admin-makina bakarrean babestu.

---

## 10. Kodea: Android Jetpack Compose

### 10.1. Modeloak

```kotlin
package com.langileapp.data.model

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

@IgnoreExtraProperties
data class Langilea(
    @DocumentId var id: String? = null,
    val kodea: String = "",
    val authUid: String = "",
    val izena: String = "",
    val abizena: String = "",
    val email: String = "",
    val rola: String = "LANGILEA",
    val sailaRef: DocumentReference? = null,
    val kontratua: Kontratua = Kontratua(),
    val aktiboa: Boolean = true,
    val bertsioa: Long = 1,
    @ServerTimestamp var sortzeData: Date? = null,
    @ServerTimestamp var eguneratzeData: Date? = null,
)

@IgnoreExtraProperties
data class Kontratua(
    val mota: String = "INDEFINITUA",
    val hasieraData: String = "",
    val amaieraData: String? = null,
    val astekoOrduak: Long = 0,
    val lanaldia: String = "OSOA",
    val soldataGordina: Double = 0.0,
)
```

> `@IgnoreExtraProperties` behar da Firestore-n dauden baina modeloan ez dauden eremuak alde batera uzteko. `@ServerTimestamp` eremuak `null` izan behar du idaztean; Firestore-k betetzen du.

### 10.2. Errepositorioa

```kotlin
package com.langileapp.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.langileapp.data.model.Langilea
import kotlinx.coroutines.tasks.await

class LangileRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
) {
    private val langileak = db.collection("langileak")

    // Denbora errealeko zerrenda: UI automatikoki eguneratzen da
    fun behatuAktiboak(onChange: (List<Langilea>) -> Unit): ListenerRegistration =
        langileak
            .whereEqualTo("aktiboa", true)
            .orderBy("izena", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    // Log.e("LangileRepository", "Errorea", error)
                    return@addSnapshotListener
                }
                val emaitza = snapshot?.documents
                    ?.mapNotNull { it.toObject(Langilea::class.java) }
                    .orEmpty()
                onChange(emaitza)
            }

    // Langile bat bere uid bidez
    suspend fun lortu(uid: String): Langilea? =
        langileak.document(uid).get().await().toObject(Langilea::class.java)

    // Sortu (dokumentu IDa = Auth uid)
    suspend fun sortu(uid: String, langilea: Langilea) {
        langileak.document(uid).set(langilea).await()
    }

    // Eguneratu eremu partzialak
    suspend fun eguneratu(uid: String, aldaketak: Map<String, Any>) {
        langileak.document(uid).update(aldaketak).await()
    }

    suspend fun ezabatu(uid: String) {
        langileak.document(uid).delete().await()
    }
}
```

### 10.3. ViewModel-a

```kotlin
package com.langileapp.ui.langileak

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.ListenerRegistration
import com.langileapp.data.LangileRepository
import com.langileapp.data.model.Langilea
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class LangileakViewModel(
    private val repository: LangileRepository = LangileRepository(),
) : ViewModel() {

    private val _langileak = MutableStateFlow<List<Langilea>>(emptyList())
    val langileak: StateFlow<List<Langilea>> = _langileak.asStateFlow()

    private val registration: ListenerRegistration =
        repository.behatuAktiboak { _langileak.value = it }

    override fun onCleared() {
        registration.remove()
        super.onCleared()
    }
}
```

### 10.4. Compose pantaila

```kotlin
@Composable
fun LangileakScreen(
    viewModel: LangileakViewModel = viewModel(),
) {
    val langileak by viewModel.langileak.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(langileak, key = { it.id ?: it.email }) { langilea ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = "${langilea.izena} ${langilea.abizena}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "${langilea.kodea} · ${langilea.rola}",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
```

> `collectAsStateWithLifecycle()` erabiltzeko: `implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.0")`.
>
> `viewModel()` erabiltzeko: `implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.0")`.

### 10.5. Saioa hasi (Firebase Auth)

```kotlin
suspend fun saioaHasi(email: String, pasahitza: String) {
    FirebaseAuth.getInstance()
        .signInWithEmailAndPassword(email, pasahitza)
        .await()
}
```

### 10.6. Fitxaketa bat idatzi

```kotlin
suspend fun fitxatu(uid: String, mota: String) {
    val db = FirebaseFirestore.getInstance()
    val erreferentzia = db.collection("langileak")
        .document(uid)
        .collection("fitxaketak")
        .document()

    erreferentzia.set(
        mapOf(
            "mota" to mota,
            "data" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
            "dataKatea" to java.time.LocalDate.now().toString(),
            "langileId" to uid,
            "gailua" to "Android",
            "sortzeData" to com.google.firebase.firestore.FieldValue.serverTimestamp(),
        )
    ).await()
}
```

---

## 11. Hasierako datuak sortzeko script-a

### 11.1. .NET kontsolako aplikazioa (seed)

Sortu `tools/Seed` proiektu bat:

```bash
dotnet new console -n Seed
cd Seed
dotnet add package Google.Cloud.Firestore
dotnet add package FirebaseAdmin
```

`Program.cs`:

```csharp
using FirebaseAdmin;
using FirebaseAdmin.Auth;
using Google.Apis.Auth.OAuth2;
using Google.Cloud.Firestore;

const string projectId = "ostalaritzakudeaketa";
const string serviceAccount = "ostalaritzakudeaketa-service-account.json";

// Admin SDK (Auth custom claims + Firestore idazketa)
FirebaseApp.Create(new AppOptions
{
    Credential = GoogleCredential.FromFile(serviceAccount),
    ProjectId = projectId
});

var db = await FirestoreDb.CreateAsync(projectId);

// 1. Enpresa
var enpresaRef = db.Collection("enpresak").Document("enp-001");
await enpresaRef.SetAsync(new Dictionary<string, object>
{
    ["izena"] = "AILO Ostalaritza",
    ["helbidea"] = new Dictionary<string, object>
    {
        ["kalea"] = "Kale Nagusia 1",
        ["hiria"] = "Bilbo",
        ["probintzia"] = "Bizkaia",
        ["postaKodea"] = "48001",
        ["herrialdea"] = "ES"
    },
    ["orduEremua"] = "Europe/Madrid",
    ["moneta"] = "EUR",
    ["aktiboa"] = true,
    ["schemaVersion"] = 1,
    ["sortzeData"] = FieldValue.ServerTimestamp,
    ["eguneratzeData"] = FieldValue.ServerTimestamp
});

// 2. Saila
var sailaRef = db.Collection("sailak").Document("saila-jangela");
await sailaRef.SetAsync(new Dictionary<string, object>
{
    ["izena"] = "Jangela",
    ["kolorea"] = "#ED775F",
    ["enpresaRef"] = enpresaRef,
    ["aktiboa"] = true,
    ["sortzeData"] = FieldValue.ServerTimestamp,
    ["eguneratzeData"] = FieldValue.ServerTimestamp
});

// 3. Auth erabiltzailea + custom claim
var user = await FirebaseAuth.DefaultInstance.CreateUserAsync(new UserRecordArgs
{
    Email = "ane.garate@ailo.eus",
    Password = "AldatuPasahitzSegurua123!",
    DisplayName = "Ane Garate"
});

await FirebaseAuth.DefaultInstance.SetCustomUserClaimsAsync(user.Uid,
    new Dictionary<string, object> { ["role"] = "LANGILEA" });

// 4. Langilea (dokumentu IDa = Auth uid)
await db.Collection("langileak").Document(user.Uid).SetAsync(new Dictionary<string, object>
{
    ["kodea"] = "EMP-014",
    ["authUid"] = user.Uid,
    ["enpresaRef"] = enpresaRef,
    ["izena"] = "Ane",
    ["abizena"] = "Garate",
    ["email"] = user.Email!,
    ["rola"] = "LANGILEA",
    ["sailaRef"] = sailaRef,
    ["kargua"] = "Zerbitzaria",
    ["kontratua"] = new Dictionary<string, object>
    {
        ["mota"] = "INDEFINITUA",
        ["hasieraData"] = "2024-06-01",
        ["amaieraData"] = null!,
        ["astekoOrduak"] = 40,
        ["lanaldia"] = "OSOA",
        ["soldataGordina"] = 24000
    },
    ["aktiboa"] = true,
    ["bertsioa"] = 1,
    ["sortzeData"] = FieldValue.ServerTimestamp,
    ["eguneratzeData"] = FieldValue.ServerTimestamp
});

// 5. Txanda adibidea
await db.Collection("txandak").Document("tx-2026-12-04-emp014").SetAsync(
    new Dictionary<string, object>
    {
        ["langileId"] = user.Uid,
        ["langileRef"] = db.Collection("langileak").Document(user.Uid),
        ["enpresaRef"] = enpresaRef,
        ["sailaRef"] = sailaRef,
        ["data"] = "2026-12-04",
        ["hasiera"] = "15:30",
        ["amaiera"] = "23:30",
        ["atsedenaMinutu"] = 30,
        ["orduak"] = 7.5,
        ["mota"] = "ARRATSALDEKO",
        ["egoera"] = "PLANIFICATUA",
        ["sortzeData"] = FieldValue.ServerTimestamp,
        ["eguneratzeData"] = FieldValue.ServerTimestamp
    });

Console.WriteLine($"Seed eginda. Langilearen uid: {user.Uid}");
```

> Script-a **behin** exekutatu. Ez commit-atu `serviceAccount.json`; gehitu `.gitignore`-ra.

### 11.2. Kontsolatik eskuz sortu

Gutxieneko proba bat egiteko:

1. `langileak` bilduma → dokumentua (Auto-ID) → eremuak: `izena` (string), `rola` (string), `aktiboa` (boolean), `sortzeData` (timestamp).
2. `txandak` bilduma → dokumentua → `langileId`, `data`, `hasiera`, `amaiera`, `mota`, `egoera`.
3. `eskaerak` bilduma → dokumentua → `langileId`, `mota`, `egoera`, `hasieraData`, `amaieraData`.

---

## 12. Lineaz kanpoko cachea, kostuak eta mugak

### 12.1. Lineaz kanpoko cachea

- **Android:** Firestore SDK-k tokiko cachea du automatikoki. Lineaz kanpo idazketak ilaran gordetzen dira eta konexioa itzultzean sinkronizatzen dira. Cachearen tamaina konfigura daiteke.
- **.NET WPF:** `Google.Cloud.Firestore`-k memoria-cachea du, baina ez du offline iraunkorrik. Lineaz kanpoko lan-fluxua behar bada, erabili ZPP zerbitzariaren outbox-a edo Room/ SQLite Androiden.
- **Bi aplikazioak:** entzuleak (`Listen` / `addSnapshotListener`) martxan edukitzeak UI automatikoki eguneratzen du, baina konexioa berrezarri behar da `onCleared`/`StopAsync` bidez.

### 12.2. Kostuak

Firestore fakturazioa irakurketa/idazketa kopuruaren araberakoa da:

| Eragiketa | Kostua |
| --- | --- |
| Dokumentu bat irakurri | 1 irakurketa |
| Dokumentu bat idatzi | 1 idazketa |
| Dokumentu bat ezabatu | 1 idazketa |
| Entzulea mantendu | Ez da kobratzen, baina aldaketek irakurketa dakarte |

**Gomendioak:**
- Ez egin `collection.get()` behin eta berriz UI-an; erabili entzulea edo cachea.
- Paginatu zerrenda handiak (`limit(20)`, `startAfter`).
- Ez gorde kontagailu globalik dokumentu bakar batean (hot document); erabili banatutako kontagailua edo Cloud Function.
- Indizeak erabili kontsultak azkarrak izateko.

### 12.3. Mugak

- Dokumentua ≤ **1 MiB**.
- Batch ≤ **500** eragiketa.
- Transakzioa ≤ **500** eragiketa.
- Dokumentu baten idazketa-tasa ≈ **1/s** (iraunkorra).
- Kontsulta baten emaitza ≤ **1 MiB**; paginatu.
- Ez dago `JOIN`ik; desnormalizatu edo bigarren irakurketa egin.
- Ez dago `LIKE` bilaketarik; bilaketa aurreraturako erabili Algolia/Meilisearch edo Cloud Function.

---

## 13. Egiaztapen-zerrenda

- [ ] Firestore **Native mode** sortuta, `europe-west1` kokapenean.
- [ ] Firebase **Auth → Email/Password** gaituta.
- [ ] `enpresak`, `sailak`, `langileak`, `txandak`, `eskaerak` bildumak sortuta.
- [ ] `langileak` dokumentuen IDa = Firebase Auth `uid`.
- [ ] `langileak/{id}/dokumentuak` eta `langileak/{id}/fitxaketak` azpibildumak.
- [ ] Eremuen izenak eta tipoak dokumentu honen arabera.
- [ ] `firestore.indexes.json` argitaratuta.
- [ ] `firestore.rules` argitaratuta eta emulatzailean probatuta.
- [ ] Custom claim `role` ezarrita (`ADMIN`, `KUDEATZAILEA`, `LANGILEA`).
- [ ] `app/google-services.json` Android proiektuan.
- [ ] `Google.Cloud.Firestore` paketea WPF proiektuan.
- [ ] Service account gakoa **ez** dago commit-eginda ezta bezeroan banatuta.
- [ ] Seed script-a exekutatuta eta gutxienez langile bat, txanda bat eta eskaera bat sortuta.
- [ ] Android-en `addSnapshotListener` eta WPF-en `Listen` probatuta.
- [ ] Lineaz kanpoko portaera probatuta (Android cachea).
- [ ] Pribatutasuna: `nan`, `soldataGordina` eta antzeko datuak arauekin babestuta.

---

## Erreferentziaak

- [Cloud Firestore dokumentazioa](https://cloud.google.com/firestore/docs)
- [Firestore datu-eredua](https://cloud.google.com/firestore/docs/data-model)
- [Firestore segurtasun-arauak](https://cloud.google.com/firestore/docs/security/rules-structure)
- [Google.Cloud.Firestore .NET](https://cloud.google.com/dotnet/docs/reference/Google.Cloud.Firestore/latest)
- [Firebase Android SDK](https://firebase.google.com/docs/android/setup)
- Proiektuaren arkitektura: `Proiektoa/ProiektuArkitektura.pdf` (§6 Datu-eredua)
