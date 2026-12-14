# PROIEKTUAREN GUTXIENEKO BALDINTZAK

## 1. Sarrera

Dokumentu honen helburua proiektua garatzeko irakasleek ezarritako gutxieneko baldintzak jasotzea eta horiek betetzeko erabiliko diren irtenbideak zehaztea da.

Proiektua hiru atal nagusitan banatzen da:

- **WPF:** Administrazio-lanak egiteko mahaigaineko aplikazioa.
- **ZPP (Zerbitzu eta Prozesuen Programazioa):** Bezeroen eta zerbitzariaren arteko komunikazioa eta informazioaren kudeaketa.
- **Android:** Langileek erabiliko duten mugikorretarako aplikazioa.

Atal bakoitzak bere garapen-teknologiak eta baldintza espezifikoak izango ditu, baina guztiek sistema berean integratuta funtzionatuko dute.

## 2. WPF – Mahaigaineko aplikazioa

Mahaigaineko aplikazioa WPF teknologia erabiliz garatuko da, .NET 8.0 plataformarekin. Aplikazioaren helburu nagusia ostalaritza-establezimenduaren administrazio eta kudeaketa-lanak zentralizatzea izango da.

### 2.1. Garapen-baldintzak

| Baldintza | Proiektuan izango duen aplikazioa |
|---|---|
| Interfazearen diseinua | Administrazio-aplikazioaren pantailak eta funtzionalitateak garatzea. |
| Erabilgarritasuna | Interfaze argia, intuitiboa eta erabiltzeko erraza diseinatzea. |
| Txostenak eta estatistikak | Fakturazioari, salmentei eta biltegiari buruzko informazioa erakustea. |
| PDF esportazioa | Sortutako txostenak PDF formatuan esportatzeko aukera eskaintzea. |
| Exekutagarria sortzea | Aplikazioa beste ordenagailuetan instalatu eta exekutatu ahal izatea. |
| Instalazioa | WPF bezeroaren instalazioa zerbitzariaren instalaziotik bereiztea. |
| Dokumentazioa | Erabiltzailearen eskuliburuak, dokumentazio teknikoa eta instalazio-gidak prestatzea. |
| Proba funtzionalak | WPF aplikazioaren funtzionamendua egiaztatzeko probak egitea. |

### 2.2. Garatuko diren moduluak

- Fakturazioa.
- Hornitzaileen kudeaketa.
- Eskaeren kudeaketa.
- Biltegiaren kudeaketa.
- Langileen kudeaketa.
- TPV (Terminal Punto de Venta).

## 3. ZPP – Zerbitzu eta Prozesuen Programazioa

ZPP atalean zerbitzari bat garatuko da, WPF eta Android aplikazioen arteko komunikazioa kudeatzeko. Zerbitzariak bezeroen eskaerak jasoko ditu, prozesatuko ditu eta dagokion erantzuna bidaliko du.

### 3.1. Komunikazioa eta sare-protokoloak

| Baldintza | Proiektuan izango duen aplikazioa |
|---|---|
| Socket bidezko komunikazioa | Bezeroen eta zerbitzariaren arteko konexioak ezartzea. |
| TCP komunikazioa | Datuen bidalketa eta jasotze fidagarria kudeatzea. |
| UDP komunikazioa | Denbora errealeko komunikazio arinagoak kudeatzea. |
| Bezero anitzen kudeaketa | Bezero bat baino gehiago aldi berean konektatzea. |
| Socket desberdinak | Bezero bakoitzaren konexioak modu independentean kudeatzea. |

### 3.2. Konkurrentzia eta informazioaren kudeaketa

| Baldintza | Proiektuan izango duen aplikazioa |
|---|---|
| Hariak (Threads) | Konexio eta eskaera desberdinak aldi berean prozesatzea. |
| Lock mekanismoak | Aldi bereko eragiketetan datuen koherentzia bermatzea. |
| Objektuak | Informazioa klase eta objektuen bidez egituratzea. |
| Denbora errealeko komunikazioa | Bezeroen artean informazioaren eguneraketak bidaltzea. |
| Mezu egituratuak | JSON formatuan egituratutako mezuak erabiltzea. |

### 3.3. Segurtasuna eta erroreen kudeaketa

| Baldintza | Proiektuan izango duen aplikazioa |
|---|---|
| Autentifikazioa | Sistemara sartzen diren erabiltzaileen identitatea egiaztatzea. |
| Rolak | Administratzailearen eta langileen baimenak bereiztea. |
| Zifratzea | Bezeroen eta zerbitzariaren arteko komunikazioa babestea. |
| Konexioen kudeaketa | Konexio-galerak eta deskonexioak kontrolatzea. |
| Erroreen kudeaketa | Salbuespenak eta ustekabeko egoerak kontrolatzea. |
| Log-ak | Sistemaren jarduerak eta gertatutako erroreak erregistratzea. |

## 4. Android – Mugikorretarako aplikazioa

Android aplikazioa Kotlin lengoaia eta Jetpack Compose framework-a erabiliz garatuko da. Aplikazio hau langileei zuzenduta egongo da, eta haien eguneroko lanak eta ordutegien kudeaketa erraztuko ditu.

### 4.1. Garapen-baldintzak

| Baldintza | Proiektuan izango duen aplikazioa |
|---|---|
| Kotlin | Aplikazioaren programazio-lengoaia. |
| Jetpack Compose | Erabiltzaile-interfazea garatzeko framework-a. |
| Navigation | Pantaila desberdinen arteko nabigazioa kudeatzea. |
| Kamera edo sentsoreak | Kameraren erabilera integratzea, adibidez produktuen kodeak eskaneatzeko. |
| Cloud datu-basea | Firebase erabiliz informazioa hodeian gordetzea eta eskuratzea. |
| Room | Tokiko datu-basea erabiltzea, beharrezkoa bada (aukerakoa). |
| Theme propioa | Aplikazioaren diseinu bisual propioa sortzea. |
| Lokalizazioa | Euskara, gaztelania eta ingelesa eskaintzea. |

### 4.2. Garatuko diren funtzionalitateak

- Langileen autentifikazioa.
- Langilearen informazioa kontsultatzea.
- Lan-ordutegiak kontsultatzea.
- Ordutegien kudeaketa.
- Kameraren bidez produktuen kodeak eskaneatzeko aukera.

## 5. Sistemaren arkitektura eta integrazioa

Proiektuko hiru atalak modu koordinatuan lan egiteko diseinatuko dira.

- WPF aplikazioak administrazio-funtzionalitateak eskainiko ditu.
- Android aplikazioak langileen eguneroko lana eta ordutegien kudeaketa ahalbidetuko ditu.
- ZPP zerbitzariak bi aplikazioen arteko komunikazioa kudeatuko du.
- Firebase erabiliko da sistemaren informazioa hodeian gordetzeko.

Zerbitzaria eta bezeroen aplikazioak modu independentean paketizatu eta instalatu ahal izango dira.

## 6. Dokumentazioa eta probak

Proiektuaren garapenean zehar dokumentazio teknikoa eta erabiltzaileentzako dokumentazioa prestatuko dira.

### 6.1. Dokumentazioa

- WPF aplikazioaren erabiltzailearen eskuliburua.
- Android aplikazioaren erabiltzailearen eskuliburua.
- Administratzailearen eskuliburua.
- Dokumentazio teknikoa.
- WPF aplikazioaren instalazio-gida.
- ZPP zerbitzariaren instalazio-gida.
- Proiektuaren arkitekturaren dokumentazioa.

### 6.2. Proba funtzionalak

Proiektuaren atal bakoitzaren funtzionamendua egiaztatzeko probak egingo dira.

- WPF aplikazioaren proba funtzionalak.
- ZPP zerbitzariaren proba funtzionalak.
- Bezeroen eta zerbitzariaren arteko komunikazio-probak.
- Bezero anitzen konexio-probak.
- Android aplikazioaren funtzionalitate-probak.

Probak GitHub-era igo aurretik exekutatuko dira, garatutako funtzionalitateen funtzionamendu egokia egiaztatzeko.

## 7. Baldintzen jarraipena

Ondorengo taulan proiektuaren gutxieneko baldintzen betetze-maila jasoko da. Garapena aurrera doan heinean, egoera eguneratuko da.

| Atala | Baldintza | Egoera |
|---|---|---|
| WPF | Interfazearen diseinua | Egiteko |
| WPF | Txostenak eta estatistikak | Egiteko |
| WPF | PDF esportazioa | Egiteko |
| WPF | Exekutagarria eta instalazioa | Egiteko |
| WPF | Dokumentazioa | Egiteko |
| WPF | Proba funtzionalak | Egiteko |
| ZPP | Socket bidezko komunikazioa | Egiteko |
| ZPP | TCP komunikazioa | Egiteko |
| ZPP | UDP komunikazioa | Egiteko |
| ZPP | Bezero anitzen kudeaketa | Egiteko |
| ZPP | Konkurrentzia eta Lock-ak | Egiteko |
| ZPP | Objektuen eta mezuen kudeaketa | Egiteko |
| ZPP | Denbora errealeko komunikazioa | Egiteko |
| ZPP | Segurtasuna | Egiteko |
| ZPP | Erroreen kudeaketa eta Log-ak | Egiteko |
| ZPP | Dokumentazioa eta probak | Egiteko |
| Android | Kotlin eta Jetpack Compose | Egiteko |
| Android | Navigation | Egiteko |
| Android | Kamera edo sentsoreak | Egiteko |
| Android | Firebase Cloud | Egiteko |
| Android | Theme propioa | Egiteko |
| Android | Lokalizazioa | Egiteko |

**Egoerak:**
- Egiteko: oraindik garatu edo prestatu gabe.
- Egiten: garapen-prozesuan.
- Berrikusten: garatuta, baina egiaztatzeko edo probatzeko.
- Bukatuta: baldintza bete eta egiaztatuta.

## 8. Ondorioa

Dokumentu honetan jasotako baldintzak proiektuaren garapen osoan zehar kontuan hartuko dira. Helburua ez da soilik aplikazioaren funtzionalitateak garatzea, baizik eta sistema osoa modu seguruan, egituratuan eta erabilgarrian garatzea, irakasleek ezarritako gutxieneko baldintza guztiak betez.