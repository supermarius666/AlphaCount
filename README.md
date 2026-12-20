# AlphaCount — Gestione Mensa Solidale & Predizione Presenze

Progetto per la digitalizzazione operativa di una mensa solidale domenicale (apertura **09:00/09:30 – 12:00**, distribuzione pasti dalle **10:30**, gestione separata dei **bis**) e la successiva predizione dell'affluenza tramite Machine Learning.

## Stato del Progetto

- **Fase 1 (Completata): App Android Offline-First in Kotlin (`:app`)** — Registrazione pasti 1-Tap, coda consegne in tempo reale, conteggio separato bis, statistiche storiche ed export CSV anonimo *Privacy-by-Design*.
- **Fase 2 (Pianificata): Pipeline Dati & ML (`/ml_pipeline`)** — Aggregazione domenicale dei CSV esportati, arricchimento meteo storico 09:00–12:00 tramite Open-Meteo e training con `TimeSeriesSplit` + Quantile Regression.

---

## Fase 1: App Android (Kotlin + Jetpack Compose + Room)

### Caratteristiche Principali

1. **100% Offline-First:** Nessun permesso `INTERNET` nel manifest; tutti i dati risiedono localmente nel database SQLite gestito da **Room** (`alphacount_mensa.db`).
2. **Registrazione Ultra-Rapida (One-Tap):**
   - Contatori live sempre visibili in alto: **Persone oggi** (primi pasti), **Bis erogati**, **Totale porzioni** e spaccato `Uomini / Donne / Altro`.
   - Campo opzionale `tempName` per chiamare la persona al ritiro del pasto.
   - Tre pulsanti grandi ad alto contrasto (`Uomo`, `Donna`, `Altro`): un singolo tocco assegna atomicamente il numero progressivo giornaliero (`#1`, `#2`, ... che riparte da `1` ogni nuova giornata), salva il pasto, svuota il campo nome e mostra un banner di conferma con tasto rapido **Annulla** anti-errore.
   - Sezione separata con pulsante **`+1 Bis`** (`isBis = true`, `isDelivered = true`, `dailyNumber = 0`, `gender = NON_SPECIFICATO`).
3. **Coda Consegna Pasti:**
   - Badge con il numero di pasti in attesa sulla barra di navigazione inferiore.
   - Filtri rapidi **In attesa**, **Consegnati**, **Tutti** e ricerca istantanea per `#numero` o nome.
   - Spunta/tap immediato per segnare il pasto come consegnato.
4. **Privacy by Design & Export CSV:**
   - Il campo `tempName` non viene **mai** estratto dalla query SQL di esportazione (`MealCsvRow`).
   - Esportazione tramite **Storage Access Framework** (*Salva file*) o **Share Sheet** di Android (*Condividi CSV* via Drive, Email, WhatsApp, ecc.) nel formato esatto pronto per la Fase 2:
     ```csv
     data,ora,genere,is_bis
     2026-12-20,10:32:10,UOMO,false
     2026-12-20,10:33:05,DONNA,false
     2026-12-20,11:45:20,NON_SPECIFICATO,true
     ```
   - Funzione **"Svuota nomi giornate passate"** per azzerare i `tempName` dei giorni precedenti lasciando intatti tutti i conteggi statistici.
5. **Grafica Personalizzabile Senza Toccare il Codice:**
   - Tutti gli asset UI risiedono in `app/src/main/assets/custom_ui/` (`ui_app_logo.png`, `ui_bg_main.png`, `ui_btn_uomo.png`, `ui_btn_donna.png`, `ui_btn_altro.png`, `ui_btn_bis.png`, `ui_ic_export_csv.png`, `ui_ic_delivered.png`).
   - Consulta **[`README_GRAFICA.md`](./README_GRAFICA.md)** per dimensioni consigliate e istruzioni di sostituzione.

---

## Come Aprire e Compilare l'App in Android Studio

1. Installa **Android Studio** (Ladybug / Meerkat o successivo) con **Android SDK 35**.
2. Avvia Android Studio e seleziona **Open** -> scegli la cartella radice `AlphaCount`.
3. Attendi il completamento automatico del **Gradle Sync** (Android Studio genererà automaticamente `local.properties` con il percorso del tuo SDK e scaricherà Gradle `8.11.1` e le dipendenze).
4. Collega uno smartphone/tablet Android (Android 8.0 / API 26 o superiore) oppure avvia un emulatore e premi **Run `app` (▶)**, oppure genera l'APK installabile da menu **Build -> Build Bundle(s) / APK(s) -> Build APK(s)**.

---

## Struttura Principale del Progetto

```text
AlphaCount/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── assets/custom_ui/          # 8 file PNG personalizzabili dall'utente
│       │   ├── java/com/alphacount/mensa/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/                  # Room Entity, DAO, AppDatabase, Repository, CsvExporter
│       │   │   └── ui/                    # MealViewModel, Loader asset custom, Tema e 3 Schermate Compose
│       │   └── res/                       # Temi XML, FileProvider paths, icone adattive launcher
│       └── test/java/com/alphacount/mensa/data/
│           └── CsvExporterTest.kt         # Unit test formato CSV e garanzia assenza tempName
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/gradle-wrapper.properties
├── build.gradle.kts
├── settings.gradle.kts
├── README_GRAFICA.md
└── README.md
```
