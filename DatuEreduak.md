# Datu-ereduen dokumentua (AILO / LangileApp)

> **Proiektua:** Ostalaritzarako kudeaketa (AILO) — LangileApp (Android) + TPV/WPF testuingurua  
> **Data:** 2026-12-16  
> **Iturriak (errepositorioan):** `LangileApp/BBDD.md`, `langileordutegia.txt`, `tablak.txt`, `carpeta sin título/firestore.rules`, `carpeta sin título/firestore.indexes.json`, `carpeta sin título/tools/Seed/*`, `carpeta sin título/tools/SeedTpv/*`, `LangileApp/app/src/main/java/**` (UI).

---

## 1. Laburpena

Proiektuak **Cloud Firestore** (NoSQL, dokumentu-zuzenekoa) erabiltzen du datu-base nagusi gisa. Ez dago taula erlazionalik; SQL kontzeptuen baliokidetasuna hau da:

| SQL | Firestore | Adibidea |
|---|---|---|
| Taula | Bilduma (*collection*) | `langileak` |
| Errenkada | Dokumentua (*document*) | `langileak/{uid}` |
| Zutabea | Eremua (*field*) | `izena`, `rola` |
| Gako primarioa | Dokumentu IDa | Firebase Auth `uid` |
| Atzerriko gakoa | `DocumentReference` / `*Id` | `sailaRef`, `langileId` |
| 1:N (menpekoa) | Azpibilduma (*subcollection*) | `langileak/{id}/fitxaketak/{id}` |
| JOIN | Desnormalizazioa + erreferentzia | `langileRef` + `langileIzena` |

**Firebase proiektua:** `ostalaritzakudeaketa` (BBDD.md arabera).  
**Oharrak egoeraz:** Android aplikazioak (`LangileApp`) pantaila/nahien UIa du, baina **ez dago datu-eredu/Firestore eredu-klaserik inplementatuta** `app/src/main/java`-n (oraingoz UI osagaiak eta nabigazioa). Datu-eredu hau proiektuko diseinu-dokumentuetan eta arau/indizeetan definitutako ereduan oinarritzen da.

---

## 2. Moduluak eta bildumen mapa

Bi eremu nagusi daude:

1. **Langileen kudeaketa** (CRM/langile app): enpresa, sailak, langileak, ordutegiak, txandak, fitxaketak, eskaerak, gertakariak, audit.
2. **TPV modulua** (SQLite `tpv.db`-tik Firestore-ra mapatua): erabiltzaileak, mahaiak, produktuak, erreserbak, pedidoak eta lineak.

### 2.1. Erlazio-diagrama (logikoa)

```mermaid
erDiagram
    ENPRESAK ||--o{ SAILAK : dauka
    ENPRESAK ||--o{ LANGILEAK : enplegatzen_du
    SAILAK ||--o{ LANGILEAK : taldea
    LANGILEAK ||--o{ ORDUTEGIAK : du
    ORDUTEGIAK ||--o{ TXANDAK : osatzen_du
    LANGILEAK ||--o{ TXANDAK : esleituta
    LANGILEAK ||--o{ ESKAERAK : egiten_du
    LANGILEAK ||--o{ FITXAKETAK : erregistratzen_du
    LANGILEAK ||--o{ DOKUMENTUAK : dauka
    LANGILEAK ||--o{ GERTAKARIAK : jakinarazten_du
    LANGILEAK ||--o{ AUDIT : aktorea

    ERABILTZAILEAK ||--o{ ERRESERBAK : sortzen_du
    MAHAIAK ||--o{ ERRESERBAK : hartzen_du
    ERABILTZAILEAK ||--o{ PEDIDOAK : egiten_du
    PEDIDOAK ||--o{ LINEAK : ditu
    PRODUKTUAK ||--o{ LINEAK : erreferentzia
```

> Oharra: Firestore-n erlazioak ez dira DBko FK derrigortuak; erreferentzia (`*Ref`) eta/edo ID (`*Id`) eremuekin adierazten dira.

---

## 3. Langileen kudeaketa modulua

### 3.1. `enpresak/{enpresaId}`
Enpresaren datu orokorrak.

| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `izena` | string | Bai | Izen komertziala |
| `helbidea` | map | Ez | `{kalea, hiria, probintzia, postaKodea, herrialdea}` |
| `telefonoa` | string | Ez | Telefonoa |
| `email` | string | Ez | Emaila |
| `logoUrl` | string | Ez | Storage URLa |
| `orduEremua` | string | Bai | `"Europe/Madrid"` |
| `moneta` | string | Bai | `"EUR"` |
| `ezarpenak` | map | Ez | `{oporEgunMax, astekoOrduMax, ...}` |
| `aktiboa` | boolean | Bai | Aktibo/inaktibo |
| `schemaVersion` | number | Bai | Hasieran `1` |
| `sortzeData` | timestamp | Bai | `serverTimestamp()` |
| `eguneratzeData` | timestamp | Bai | `serverTimestamp()` |

### 3.2. `sailak/{sailaId}`
Lan-sailak (Sukaldea, Jangela, Terraza, Administrazioa...).

| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `izena` | string | Bai | Sailaren izena |
| `deskribapena` | string | Ez | Azalpena |
| `kolorea` | string | Ez | UI kolorea (`#RRGGBB`) |
| `arduradunRef` | reference | Ez | `langileak/{langileId}` |
| `enpresaRef` | reference | Bai | `enpresak/{enpresaId}` |
| `aktiboa` | boolean | Bai | Martxan dagoen |
| `sortzeData` | timestamp | Bai | |
| `eguneratzeData` | timestamp | Bai | |

### 3.3. `langileak/{langileId}` (dokumentu nagusia)
**IDa = Firebase Auth `uid`** (gomendatua arauengatik).

| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `kodea` | string | Bai | Giza-kodea (`EMP-014`), bakarra izan beharko luke |
| `authUid` | string | Bai | Auth uid (IDarekin bat) |
| `enpresaRef` | reference | Bai | `enpresak/{id}` |
| `izena` | string | Bai | Izena |
| `abizena` | string | Bai | 1. abizena |
| `bigarrenAbizena` | string | Ez | 2. abizena |
| `email` | string | Bai | Auth emaila |
| `telefonoa` | string | Ez | |
| `jaiotzeData` | string | Ez | `"YYYY-MM-DD"` |
| `helbidea` | map | Ez | Helbide egituratua |
| `nan` | string | Ez | **Sentikorra** |
| `gizarteSegurantzaZenbakia` | string | Ez | **Sentikorra** |
| `rola` | string | Bai | `ADMIN` \| `KUDEATZAILEA` \| `LANGILEA` |
| `sailaRef` | reference | Ez | `sailak/{id}` |
| `kargua` | string | Ez | Lanpostua |
| `kontratua` | map | Bai | Ikus azpiegitura |
| `aktiboa` | boolean | Bai | Egoera |
| `bajaData` | string/null | Ez | `"YYYY-MM-DD"` |
| `bajaArrazoia` | string/null | Ez | |
| `argazkiUrl` | string/null | Ez | Storage URLa |
| `txandaLehenetsia` | string | Ez | `GOIZEKO` \| `ARRATSALDEKO` \| `GAUEKO` \| `TXANDALAKA` |
| `hizkuntza` | string | Ez | `eu` \| `es` \| `en` |
| `ohikoKokapena` | string/null | Ez | |
| `azkenSarreraData` | timestamp/null | Ez | Azken fitxaketa |
| `bertsioa` | number | Bai | Konkurrentzia optimistakoa |
| `sortzeData` / `eguneratzeData` | timestamp | Bai | |
| `sortuZuenaRef` | reference/null | Ez | |

`kontratua` (mapa):
| Eremua | Mota | Oh. |
|---|---|---|
| `mota` | string | `INDEFINITUA` \| `ALDI_BATERAKOA` \| `PRAKTIKAK` \| `BEZEROZ_KANPOKOA` |
| `hasieraData` | string | `"YYYY-MM-DD"` |
| `amaieraData` | string/null | |
| `astekoOrduak` | number | 40 |
| `lanaldia` | string | `OSOA` \| `PARTZIALA` |
| `soldataGordina` | number | **Sentikorra** |
| `kategoria` | string | |
| `oharra` | string | |

**Segurtasuna:** pasahitzik ez da Firestore-n gordetzen (Firebase Auth). Datu sentikorrak (NAN, SS, soldata) arau/eremu-bereizketaz babestu.

### 3.4. `langileak/{langileId}/dokumentuak/{dokId}` (azpibilduma)

| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `mota` | string | Bai | `KONTRATUA` \| `NOMINA` \| `NAN` \| `ZIURTAGIRIA` \| `BESTE` |
| `izena` | string | Bai | Fitxategi-izen erakusgarria |
| `fitxategiUrl` | string | Bai | Storage URLa |
| `mime` | string | Ez | MIME mota |
| `tamainaBytes` | number | Ez | |
| `data` | string | Bai | `"YYYY-MM-DD"` |
| `igorleRef` | reference | Ez | |
| `ikusia` | boolean | Bai | |
| `sortzeData` | timestamp | Bai | |

### 3.5. `langileak/{langileId}/fitxaketak/{fitxaketaId}` (azpibilduma)

| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `mota` | string | Bai | `SARRERA` \| `IRTEERA` \| `ATSEDEN_HASIERA` \| `ATSEDEN_AMAIA` |
| `data` | timestamp | Bai | Une zehatza (UTC) |
| `dataKatea` | string | Bai | `"YYYY-MM-DD"` (iragazkia) |
| `ordua` | string | Ez/Bai* | `"HH:mm:ss"` (langileordutegia.txt) |
| `langileId` | string | Bai | Auth uid (arauak) |
| `txandaRef` | reference/null | Ez | `txandak/{id}` |
| `kokapena` | geopoint/null | Ez | GPS (aukerakoa) |
| `gailua` | string | Ez | `Android`/`WPF`... |
| `iturria` | string | Ez | `ANDROID` \| `WPF` \| `ADMIN` |
| `oharra` | string/null | Ez | |
| `baliozkoa` | boolean | Ez/Bai* | Adminak baliogabetu dezake |
| `sortzeData` | timestamp | Bai | |

\*Iturrien artean alde txikiak daude (`ordua`/`baliozkoa`/`iturria` langileordutegia.txt-en agertzen dira; BBDD.md-n oinarrizkoena). Inplementazioan eremu hauek bateratzea gomendatzen da.

**Arauak (firestore.rules):** langileak bere fitxaketa sor dezake (`create` bere uid-arekin); update/delete admin soilik.

---

## 4. Ordutegiak eta txandak

### 4.1. `ordutegiak/{ordutegiId}` (asteko burua)
| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `langileId` | string | Bai | Auth uid |
| `langileRef` | reference | Bai | `langileak/{id}` |
| `enpresaRef` | reference | Ez/Bai | |
| `sailaRef` | reference | Ez | Sail lehenetsia |
| `astea` | string | Bai | ISO astea (`2026-W24`) |
| `hasieraData` | string | Bai | Astelehena `YYYY-MM-DD` |
| `amaieraData` | string | Bai | Igandea `YYYY-MM-DD` |
| `urtea` | number | Ez/Bai* | 2026 |
| `asteZenbakia` | number | Ez/Bai* | 24 |
| `egoera` | string | Bai | `ZIRRIBORROA` \| `ARGITARATUA` |
| `orduGuztira` | number | Bai | Asteko ordu efektiboak |
| `lanEgunak` | number | Ez/Bai* | |
| `atsedenEgunak` | number | Ez/Bai* | |
| `argitaratzaileaRef` | reference/null | Ez | |
| `argitaratzeData` | timestamp/null | Ez | |
| `oharra` | string | Ez | |
| `bertsioa` | number | Bai | |
| `sortzeData` / `eguneratzeData` | timestamp | Bai | |

\*`urtea/asteZenbakia/lanEgunak/atsedenEgunak` `langileordutegia.txt`-en zehazten dira; BBDD.md oinarrizkoagoa da. Bateratzea gomendagarria.

### 4.2. `txandak/{txandaId}`
| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `ordutegiRef` | reference/null | Ez | `ordutegiak/{id}` |
| `langileId` | string | Bai | Auth uid |
| `langileRef` | reference | Bai | `langileak/{id}` |
| `langileIzena` | string | Ez | Desnormalizatua |
| `enpresaRef` | reference | Ez/Bai | |
| `sailaId` | string | Ez | Iragazkirako |
| `sailaRef` | reference/null | Ez | `sailak/{id}` |
| `sailaIzena` | string | Ez | Desnormalizatua |
| `data` | string | Bai | `"YYYY-MM-DD"` |
| `astekoEguna` | string | Ez | `AL`..`IG` |
| `hasiera` | string | Bai | `"HH:mm"` |
| `amaiera` | string | Bai | `"HH:mm"` |
| `hasieraOrduaMin` / `amaieraOrduaMin` | number | Ez | Ordenaziorako |
| `atsedenaMinutu` | number | Bai | |
| `orduak` | number | Bai | Ordu efektiboak |
| `mota` | string | Bai | `GOIZEKOA`/`ARRATSALDEKOA`/`GAUEKOA`/`ERDIKOA`/`ZATITUA`/`ATSEDENA` (ikus 7. atala) |
| `egoera` | string | Bai | `PLANIFIKATUA` \| `EGIAZTATUA` \| `ALDATUA` \| `EZEZTATUA` |
| `oharra` | string/null | Ez | |
| `bertsioa` | number | Bai | |
| `sortzeData` / `eguneratzeData` | timestamp | Bai | |

**Indizeak:** `data+sailaRef`, `langileId+data` (firestore.indexes.json).

---

## 5. Eskaerak, gertakariak eta audit

### 5.1. `eskaerak/{eskaeraId}`
| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `langileId` | string | Bai | Auth uid |
| `langileRef` | reference | Bai | |
| `langileIzena` | string | Ez | Desnormalizatua |
| `enpresaRef` | reference | Ez/Bai | |
| `mota` | string | Bai | `OPORRAK` \| `EGUN_LIBREA` \| `TXANDA_ALDAKETA` \| `BAJA` \| `BESTE` |
| `egoera` | string | Bai | `ZAIN` \| `ONARTUTA` \| `UKATUTA` \| `BERTAN_BEHERA` |
| `hasieraData` / `amaieraData` | string | Bai | `"YYYY-MM-DD"` |
| `egunKopurua` | number | Ez | |
| `txandaRef` | reference/null | Ez | Aldatu nahi den txanda |
| `txandaData` | string | Ez | |
| `ordezkoTxanda` | map/null | Ez | `{data, hasiera, amaiera, sailaRef, sailaIzena}` |
| `trukeLangileId` / `trukeLangileRef` | string/ref | Ez | |
| `arrazoia` | string | Ez | |
| `adminOharra` | string/null | Ez | |
| `ebazleRef` | reference/null | Ez | |
| `ebazteData` | timestamp/null | Ez | |
| `eranskinak` | array<string> | Ez | Storage URLak |
| `sortzeData` / `eguneratzeData` | timestamp | Bai | |

**Arauak:** langileak sortu dezake, baina `egoera` derrigor `"ZAIN"` eta `langileId` berea; eguneratzea kudeatzaileak edo langileak (berea bertan behera) arauen arabera.

### 5.2. `gertakariak/{gertakariId}`
| Eremua | Mota | Derrig. | Deskribapena |
|---|---|---:|---|
| `langileId` / `langileRef` | string/ref | Bai | Nork jakinarazi |
| `sailaRef` | reference/null | Ez | |
| `izenburua` | string | Bai | |
| `deskribapena` | string | Bai | |
| `mota` | string | Bai | `ISTRIPUA` \| `MATXURA` \| `BEZEROAREN_KEXA` \| `SEGURTASUNA` \| `BESTE` |
| `lehentasuna` | string | Bai | `BAXA` \| `NORMALA` \| `ALTUA` \| `KRITIKOA` |
| `egoera` | string | Bai | `IREKIA` \| `AZTERTZEN` \| `ITXITA` |
| `irudiaUrl` | string/null | Ez | |
| `sortzeData` / `eguneratzeData` | timestamp | Bai | |

### 5.3. `audit/{auditId}`
Zerbitzariak (Admin SDK) idatzia; bezeroek ezin dute idatzi (`allow write: if false`).

| Eremua | Mota | Deskribapena |
|---|---|---|
| `aktoreId` / `aktoreRef` | string/ref | Nork |
| `ekintza` | string | `SORTU` \| `EGUNERATU` \| `EZABATU` \| `SAIO_HASIERA`... |
| `entitatea` | string | Bilduma/entitatea |
| `entitateId` | string | Dokumentu IDa |
| `aurretik` / `ondoren` | map/null | Aldaketa |
| `ts` | timestamp | Une zehatza |
| `ip` / `gailua` / `correlationId` | string/null | Trazabilitatea |

---

## 6. TPV modulua (SQLite -> Firestore mapaketa)

Iturria: `tablak.txt` (SQLite `tpv.db` / `Eskema.sql`). Migrazio-printzipioak: ID numerikoak string bihurtu, `0/1` -> boolean, data testuak -> timestamp, FK -> `DocumentReference`, `ingredientes` CSV -> array.

### 6.1. `erabiltzaileak/{erabiltzaileId}`
| Eremua | Mota | Derrig. | Jatorria (SQLite) |
|---|---|---:|---|
| `id` | string | Bai | `Usuario.id` |
| `login` | string | Bai | `login` (UNIQUE) |
| `passHash` | string | Bai | `passHash` |
| `izena` | string | Bai | `nombre` |
| `rola` | string | Bai | `admin` \| `usuario` |
| `aktiboa` | boolean | Bai | `activo` (0/1) |
| `sortzeData` | timestamp | Bai | |

### 6.2. `mahaiak/{mahaiId}`
| Eremua | Mota | Derrig. | Jatorria |
|---|---|---:|---|
| `id` | string | Bai | `Mesa.id` |
| `zenbakia` | number | Bai | `numMesa` (UNIQUE) |
| `edukiera` | number | Bai | `capacidad` |

### 6.3. `produktuak/{produktuId}`
| Eremua | Mota | Derrig. | Jatorria |
|---|---|---:|---|
| `id` | string | Bai | `Producto.id` |
| `izena` | string | Bai | `nombre` (UNIQUE) |
| `prezioa` | number | Bai | `precio >= 0` |
| `stocka` | number | Bai | `stock >= 0` |
| `osagaiak` | array<string> | Ez | `ingredientes` (CSV -> array) |
| `kategoria` | string | Bai | `categoria` |
| `aktiboa` | boolean | Bai | `activo` |

### 6.4. `erreserbak/{erreserbaId}`
| Eremua | Mota | Derrig. | Jatorria |
|---|---|---:|---|
| `id` | string | Bai | `Reserva.id` |
| `mahaiRef` | reference | Bai | `idMesa -> mahaiak/{id}` |
| `data` | timestamp/null | Ez | `fecha` |
| `txanda` | string | Bai | `bazkaria` \| `afaria` |
| `komentsalKopurua` | number | Bai | `numComensales` |
| `erabiltzaileRef` | reference | Bai | `idUsuario -> erabiltzaileak/{id}` |
| `bezeroIzena` | string | Bai | `nombreCliente` |
| `oharrak` | string | Ez | `observaciones` |
| `egoera` | string | Bai | `aktiboa` \| `bertan_behera` |
| `sortzeData` | timestamp | Bai | |

### 6.5. `pedidoak/{pedidoId}`
| Eremua | Mota | Derrig. | Jatorria |
|---|---|---:|---|
| `id` | string | Bai | `Pedido.id` |
| `erabiltzaileRef` | reference | Bai | `idUsuario` |
| `dataOrdua` | timestamp | Bai | `fechaHora` |
| `egoera` | string | Bai | `irekita` \| `kobratuta` \| `deuseztatuta` |
| `guztira` | number | Bai | `total` (desnormalizatua) |
| `sortzeData` | timestamp | Bai | |

### 6.6. `pedidoak/{pedidoId}/lineak/{lineaId}` (azpibilduma)
| Eremua | Mota | Derrig. | Jatorria |
|---|---|---:|---|
| `id` | string | Bai | `LineaPedido.id` |
| `produktuRef` | reference | Bai | `idProducto` |
| `kantitatea` | number | Bai | `cantidad > 0` |
| `unitatePrezioa` | number | Bai | `precioUnitario` (hist. izoztua) |
| `produktuIzena` | string | Ez | Desnormalizatua (aukerakoa) |

**Arrazoia:** azpibildumak pedido-lineak isolatzen ditu eta eskaera bakoitzaren irakurketa atomikoagoa egiten du.

---

## 7. Enumerazioak / balio kontrolatuak

| Eremua | Balioak |
|---|---|
| `langileak.rola` | `ADMIN`, `KUDEATZAILEA`, `LANGILEA` |
| `langileak.txandaLehenetsia` | `GOIZEKO`, `ARRATSALDEKO`, `GAUEKO`, `TXANDALAKA` |
| `kontratua.mota` | `INDEFINITUA`, `ALDI_BATERAKOA`, `PRAKTIKAK`, `BEZEROZ_KANPOKOA` |
| `kontratua.lanaldia` | `OSOA`, `PARTZIALA` |
| `ordutegiak.egoera` | `ZIRRIBORROA`, `ARGITARATUA` |
| `txandak.mota` | `GOIZEKOA`, `ARRATSALDEKOA`, `GAUEKOA`, `ERDIKOA`, `ZATITUA`, `ATSEDENA` (dokumentu batzuetan `GOIZEKO/ARRATSALDEKO` forma laburra ageri da) |
| `txandak.egoera` | `PLANIFIKATUA`, `EGIAZTATUA`, `ALDATUA`, `EZEZTATUA` |
| `fitxaketak.mota` | `SARRERA`, `IRTEERA`, `ATSEDEN_HASIERA`, `ATSEDEN_AMAIA/ATSEDEN_AMAIERA` |
| `eskaerak.mota` | `OPORRAK`, `EGUN_LIBREA`, `TXANDA_ALDAKETA`, `BAJA`, `BESTE` |
| `eskaerak.egoera` | `ZAIN`, `ONARTUTA`, `UKATUTA`, `BERTAN_BEHERA` |
| `gertakariak.mota` | `ISTRIPUA`, `MATXURA`, `BEZEROAREN_KEXA`, `SEGURTASUNA`, `BESTE` |
| `gertakariak.lehentasuna` | `BAXA`, `NORMALA`, `ALTUA`, `KRITIKOA` |
| `gertakariak.egoera` | `IREKIA`, `AZTERTZEN`, `ITXITA` |
| `erreserbak.txanda` | `bazkaria`, `afaria` |
| `erreserbak.egoera` | `aktiboa`, `bertan_behera` |
| `pedidoak.egoera` | `irekita`, `kobratuta`, `deuseztatuta` |

> **Koherentzia-oharra:** dokumentuetan aldaera txikiak daude (`GOIZEKO` vs `GOIZEKOA`, `ATSEDEN_AMAIA` vs `ATSEDEN_AMAIERA`). Inplementazioan balio multzo bakarra finkatu eta konstante/enum gisa zentralizatzea gomendatzen da.

---

## 8. Indizeak eta segurtasun-arauak (laburpena)

### 8.1. Indize konposatuak (`firestore.indexes.json`)
Definitutako kontsulta nagusiak:
- `langileak`: `aktiboa+izena`, `aktiboa+rola+izena`, `sailaRef+aktiboa`
- `txandak`: `data+sailaRef`, `langileId+data`
- `eskaerak`: `egoera+sortzeData desc`, `langileId+egoera`
- `gertakariak`: `egoera+lehentasuna desc+sortzeData desc`
- `fitxaketak` (collection group): `langileId+data desc`
- `audit`: `entitatea+entitateId+ts desc`
- TPV: `erreserbak (data+txanda, mahaiRef+data)`, `produktuak (kategoria+aktiboa+izena)`, `pedidoak (erabiltzaileRef+dataOrdua desc, egoera+dataOrdua desc)`

### 8.2. Segurtasun-arauak (`firestore.rules`)
- Autentifikazioa: Firebase Auth. Rolak custom claim bidez (`ADMIN`, `KUDEATZAILEA`, `LANGILEA`).
- `langileak/{id}`: langileak bere dokumentua irakur dezake; kudeatzaileek zerrenda/irakurketa zabalagoa; idazketa admin.
- `fitxaketak`: langileak bere sarrera sortu dezake (`langileId == auth.uid`); aldaketa/ezabaketa admin.
- `ordutegiak/txandak`: irakurketa langileak bereak edo kudeatzailea; idazketa kudeatzailea.
- `eskaerak`: sortzean `egoera == "ZAIN"` eta langile propioa; kudeatzaileak kudeatu.
- `audit`: irakurketa admin, idazketa bezeroari debekatua.
- TPV bildumak: autentikatutako irakurketa orokorra, idazketa rolaren arabera mugatua.

---

## 9. Diseinu-konbentzioak eta erabakiak

- **Denbora:** une zehatzak `Timestamp` (UTC, `serverTimestamp()`); data soila `YYYY-MM-DD`; ordua `HH:mm`.
- **IDak:** langileak = Auth UID; besteak Auto-ID edo ID deterministiko adierazgarriak (adib. `tx-2026-06-17-<uid>`).
- **Desnormalizazioa:** irakurketa arintzeko (`langileIzena`, `sailaIzena`, `produktuIzena`, `guztira`).
- **Konkurrentzia:** `bertsioa` eremua dokumentu kritikoetan (transakzioekin).
- **Mugak:** dokumentu max 1 MiB; fitxategi binarioak Firebase Storage-n; batch max 500.
- **Bakarra izatea:** Firestore-k ez du UNIQUE natiborik (`kodea`, `email`, `login`) — transakzioan edo zerbitzarian egiaztatu.

---

## 10. Inplementazio-egoera (kodea)

- **Android (`LangileApp`)**: Compose UI + nabigazioa (`Home`, `Ordutegia`, `Eskaerak`, `Giza Baliabideak`, `Login`) eta marka-osagaiak. Ez da Firebase/Firestore inplementaziorik edo `data/model` klaserik ikusten iturburu nagusian.
- **Firestore arauak/indizeak**: `carpeta sin título/`-n definituta.
- **Seed tresnak**: `carpeta sin título/tools/Seed` (langileen oinarrizko datuak) eta `tools/SeedTpv` (TPV migrazioa) daude.
- **Dokumentazio lagungarria**: `LangileApp/BBDD.md` da erreferentzia osoena; `langileordutegia.txt` ordutegi/fitxaketa/eskaera eremuen definizio praktikoa; `tablak.txt` TPV mapaketa.

**Hurrengo urrats gomendatua:** modelo hauek Android-en `data class` + errepoko (repository) geruza gisa inplementatzea, eremu-izenak eta enum balioak bateratuta (bereziki txanda/fitxaketa izenetan).
