# ATC Türgen — Mary Halkara Howa Menzili (UTAM) Awiadispetçer Okuw Türgenleşigi

**ATC Türgen** — Mary Halkara Howa Menzili (**UTAM / MYP**) esasynda awiadispetçerler (Air Traffic Controllers) üçin döredilen interaktiw Kotlin / Jetpack Compose okuw-türgenleşik programmasydyr.

## Esasy mümkinçilikler
- **UTAM Radar Simulyatory**: Mary Howa Menziliniň hakyky **RWY 17R/35L (3,800 m)** we **RWY 17L/35R (2,800 m)** parallel zolaklary, `122.200 MHz` (Tower), `124.000 MHz` (Approach), `MURGAB / BAIRAM / SARAGT / YOLOTEN` nokatlary bilen janly radar türgenleşigi.
- **ICAO Radigepleşik Türgenleşigi**: Pilot gaýtalamalaryndaky (Readback) ýalňyşlyklary tapmak, ICAO standart sözlemlerini düzmek we NATO fonetiki elipbiýi.
- **Taktiki Ýagdaýlar**: Wake Turbulence, garşylyklaýyn akym (FL340), zolak päsgelçiligi (Runway Incursion), aragatnaşyk kesilmesi (Squawk 7600) we Wind Shear çözgütleri.
- **Reýting (Leaderboard) we Profil**: Firebase Firestore arkaly okuw sagatlaryny, tamamlama göterimini we dispetçerleriň arasyndaky bäsleşik reýtingini yzarlamak.
- **Goşmaça Okuw Gurallary**: UTAM METAR howa kody derňeýjisi, Şemal komponenti (Crosswind/Headwind) hasaplaýjysy, Tower Light Gun signallary we RVSM/Squawk gollanmasy.

## GitHub arkaly APK ýasamak (GitHub Actions)
Bu taslamada `.github/workflows/android-apk.yml` taýýar gurulgy ýerleşdirilendir:
1. Kody öz GitHub repositoriýaňyza `git push` ediň.
2. GitHub-da **Actions** bölümine giriň we **Build Android APK** işiniň tamamlanmagyna garaşyň (ýa-da **Run workflow** düwmesine basyň).
3. Iş tamamlanandan soň **Artifacts** bölüminden `ATC-Turgen-UTAM-debug-apk` faýlyny ýükläp alyň we Android telefonyňyza guruň.

> Bellik: Eger `app/google-services.json` faýlyny GitHub-a ýüklemek islemeseňiz, GitHub Repository Settings -> Secrets and variables -> Actions bölüminde `GOOGLE_SERVICES_JSON` ady bilen goşup bilersiňiz.
