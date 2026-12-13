# STATUS — WhereIsMyCar?

> Questo file è la "memoria" del progetto tra una sessione e l'altra del coding agent.
> Va aggiornato **alla fine di ogni step completato**, prima di chiudere la sessione.
> Il coding agent deve leggere questo file per primo, prima di leggere qualunque step in `steps/`.

---

## 1. Cos'è questo progetto

App Android nativa (Kotlin + Jetpack Compose) chiamata **WhereIsMyCar?**.
Unica funzionalità: salvare/recuperare l'ultima posizione GPS di dove è stata
parcheggiata un'auto. Tre modi per registrarla: dall'app, da un widget in
home screen, tramite tag NFC in auto. Supporta più auto e condivisione
dell'accesso tra utenti diversi tramite link, senza login.

Dettagli completi delle decisioni architetturali: vedi `steps/00-overview-and-conventions.md`.

---

## 2. Stato attuale

- **Step corrente:** post-MVP — **aggiornamenti in-app + NFC MIME** (v0.2.5)
- **Ultimo step completato:** `11-polish` — rifinitura finale: tema verde coerente con l'icona, gestione errori di rete con **timeout + "Riprova"**, README finale. **Verifica E2E dei tre entry point** (app, widget, NFC) su emulatore, nessun crash
- **Post-MVP:** fix scrittura NFC (`FLAG_READER_SKIP_NDEF_CHECK` rimosso) e controllo aggiornamenti da GitHub Releases con download, verifica firma e installazione tramite package installer
- **Branch attivo:** `main`
- **Data ultimo aggiornamento:** 2026-12-13

---

## 3. Convenzioni fisse del progetto

- Package name: `com.riccardoconverso.whereismycar`
- minSdk: 26 (Android 8.0) — confermato nello step 02; compileSdk/targetSdk = 37 (Android 17, ultimo stabile, platform `android-37.0` installata sulla macchina)
- Stack: Kotlin, Jetpack Compose, Firestore (Firebase, piano gratuito Spark)
- Nessuna autenticazione utente: la "sicurezza" è basata sulla non-enumerabilità
  degli ID auto (UUID casuali). Questo è un compromesso accettato esplicitamente
  dall'utente per l'MVP — NON aggiungere login/auth se non richiesto in uno step futuro.
- Un branch Git per ogni step (`step/01-git-setup`, `step/02-android-skeleton`, ...),
  mergiato su `main` solo a step completato e verificato.
- Ogni step ha criteri di accettazione: non passare allo step successivo finché
  non sono tutti soddisfatti.

---

## 4. Decisioni prese (log, non modificare a ritroso — solo aggiungere)

| Data | Decisione |
|------|-----------|
| — | Backend: Firebase Firestore (free tier), no login, ultima posizione soltanto |
| — | Widget: activity trasparente in stile dialog, non widget interattivo complesso |
| — | NFC: URI scheme custom intercettato da intent-filter, nessuna logica sul tag |
| — | Sharing: link con ID auto (UUID) + nome, salvato in locale su chi lo apre |
| 2026-09-25 | Documentazione (`STATUS.md`, `steps/`) tenuta in radice del repo, non in `docs/`: soddisfa il criterio "posizione equivalente" dello step 01 e mantiene i riferimenti `steps/...` già usati nei documenti |
| 2026-09-25 | `google-services.json` ignorato da Git; aggiunto `google-services.json.example` con struttura fittizia come modello |
| 2026-09-25 | Bootstrap del repo eseguito direttamente su `main` (lo step 01 *è* la creazione di `main`); i successivi step useranno branch `step/NN-nome` |
| 2026-09-25 | Toolchain Android (step 02): AGP `9.3.0`, Gradle `9.7.0`, Kotlin `2.4.20`, Java 17, Compose BOM `2026.09.00`. Scelta AGP 9.3.0 (non 9.4.x) perché è l'ultima versione dichiarata compatibile con Kotlin 2.4.20; Gradle 9.7.0 è entro il range supportato da entrambi |
| 2026-09-25 | Unico modulo `app`, package `com.riccardoconverso.whereismycar`, struttura pacchetti `data/`, `ui/screens/`, `ui/theme/`, `widget/`, `nfc/` come indicato nello step (i package non ancora usati contengono un `.gitkeep`) |
| 2026-09-25 | Wrapper Gradle incluso nel repo: `gradle-wrapper.jar` + `gradlew`/`gradlew.bat` scaricati dal repo ufficiale `gradle/gradle` al tag `v9.7.0` (non era possibile generarlo con `gradle wrapper`, Gradle non installato) |
| 2026-09-25 | Aggiunto `.gitattributes` per normalizzare i line ending (LF, `*.bat` CRLF) ed evitare i warning CRLF |
| 2026-09-25 | Icona launcher adattiva vettoriale (`mipmap-anydpi-v26` + `drawable/ic_launcher_foreground.xml`), nessun PNG: sufficiente perché minSdk = 26 |
| 2026-09-25 | **AGP 9 = built-in Kotlin:** rimosso il plugin `org.jetbrains.kotlin.android` (non più compatibile con AGP 9, genera errore in fase di apply). Il supporto Kotlin è integrato in AGP. Il plugin Compose `org.jetbrains.kotlin.plugin.compose` resta necessario |
| 2026-09-25 | KGP forzato a `2.4.20` tramite `buildscript { classpath(libs.kotlin.gradle.plugin) }` nel build file di root, per allinearlo alla versione del plugin Compose (AGP 9.3.0 di default userebbe KGP 2.2.10) |
| 2026-09-25 | **Nuovo DSL AGP 9:** `compileSdk`/`minSdk`/`targetSdk` ora sono blocchi (`compileSdk { version = release(37) }`), non più assegnazioni `= Int` |
| 2026-09-25 | compileSdk/targetSdk portati a **37** (Android 17): è la versione stabile installata sulla macchina e AGP 9.3.0 supporta fino ad API 37. Evita il download della platform 36 |
| 2026-09-25 | `local.properties` con `sdk.dir` creato **solo in locale** (è in `.gitignore`); build eseguita con il JBR di Android Studio (JDK 25), non col `java` di sistema (JDK 11) |
| 2026-09-25 | Verifica runtime fatta su emulatore headless (AVD `wimc_test`, system image `android-37.0;google_apis;x86_64`, installata via `sdkmanager`). `assembleDebug` OK, app installata e `MainActivity` in primo piano con testo "WhereIsMyCar?" |
| 2026-09-25 | Aggiunto `.kotlin/` a `.gitignore` |
| 2026-09-25 | Firebase (step 03): BoM `34.19.0`, `firebase-firestore` (le estensioni Kotlin sono incluse nell'artifact principale, i vecchi `*-ktx` non servono più), plugin `com.google.gms.google-services` `4.5.0` |
| 2026-09-25 | Regole Firestore: `get` libero (chi conosce l'ID), `list` e `delete` negati, `create` solo con `name`/`lastPosition`/`createdAt` (e tipi validati), `update` **solo** sul campo `lastPosition`. Il rename di un'auto è solo locale (alias), quindi non serve aggiornare `name` su Firestore (conferma dallo step 06) |
| 2026-09-25 | Verifica build dello step 03 fatta con un `google-services.json` segnaposto copiato da `.example` e poi rimosso: la build reale richiede il file vero, che crea l'utente dalla console Firebase |
| 2026-09-25 | Progetto Firebase `whereismycar-rconverso99` (display name "WhereIsMyCar", piano Spark), database Firestore `(default)` in **`europe-west8`** (Milano). `app/google-services.json` reale scaricato con `firebase apps:sdkconfig` (non versionato) |
| 2026-09-25 | Endpoint regole Firestore: pubblicate con `firebase deploy --only firestore:rules` (richiede `firebase.json` + `.firebaserc`, entrambi versionati). L'API Cloud Firestore viene abilitata automaticamente dal deploy. La creazione del progetto Firebase ha richiesto l'accettazione manuale dei ToS Google Cloud (una tantum, fatta da Riccardo) |
| 2026-09-25 | Step 04 — persistenza locale: **SharedPreferences** (con JSON via `org.json`) invece di DataStore, scelta più semplice per l'MVP. Classe `KnownCarsStore` in `data/local/` |
| 2026-09-25 | Step 04 — architettura: `MainViewModel` (AndroidViewModel) coordina `FirestoreCarRepository` + `KnownCarsStore` + `LocationProvider` (in `data/location/`, singola rilevazione `PRIORITY_HIGH_ACCURACY`). UI stateful/stateless separati in `HomeScreen` (con `HomeContent` previewabile) |
| 2026-09-25 | Step 04 — al primo avvio viene creata automaticamente l'auto **"La mia auto"** su Firestore (nome da `strings.xml` → `default_car_name`), salvata in `knownCars` e in `lastSelectedCarId` |
| 2026-09-25 | Step 04 — dipendenze: `play-services-location` `21.4.0`, `kotlinx-coroutines-play-services` (per `.await()` sui Task Google), `lifecycle-viewmodel-compose`. Permessi `ACCESS_FINE_LOCATION` + `ACCESS_COARSE_LOCATION` |
| 2026-09-25 | Step 04 — verifica E2E su emulatore headless: posizione simulata con `adb emu geo fix`, tap del bottone, doc Firestore riletto via REST API (regole `get` pubbliche) con l'API key di `google-services.json`. Due salvataggi hanno confermato la sovrascrittura dello stesso documento |
| 2026-09-25 | Step 05 — la posizione viene letta con un **listener realtime** Firestore (`observeCar` → `Flow<Car?>` via `callbackFlow` + `addSnapshotListener`), così la UI si aggiorna anche se la posizione cambia da un altro dispositivo/entry point |
| 2026-09-25 | Step 05 — indirizzo con **reverse geocoding best-effort** (`ReverseGeocoder` su `Dispatchers.IO`); se non disponibile si mostrano le coordinate grezze, senza errori |
| 2026-09-25 | Step 05 — `MapsLauncher` apre `geo:{lat},{lng}?q=...` con **fallback** a `https://maps.google.com/?q=...`; restituisce `Boolean` e in caso di fallimento totale la UI mostra una Snackbar (nessun crash) |
| 2026-09-25 | Step 05 — la card mostra "Parcheggiata alle HH:mm" (o con data se non è oggi), indirizzo/coordinate e bottone "Portami qui"; stato vuoto "Nessuna posizione salvata" quando `lastPosition` è `null` |
| 2026-09-25 | Step 06 — selettore auto come riga di `FilterChip` (scrollabile) + chip "Gestisci"; l'auto selezionata determina il documento Firestore su cui si legge/scrive. Il listener viene **riavviato** ad ogni cambio auto |
| 2026-09-25 | Step 06 — "Gestisci auto" è un `AlertDialog`: rinomina alias (dialog con TextField), rimuovi (solo locale), aggiungi. La **rinomina tocca solo `localAlias`**, il `name` su Firestore resta invariato (come da step). L'**ultima auto rimasta non è rimovibile** (bottone disabilitato + messaggio), per evitare uno stato senza auto |
| 2026-09-25 | Step 06 — una nuova auto viene creata con nome `Auto N` (`new_car_name`); `lastSelectedCarId` è salvato ad ogni cambio e usato all'avvio per riaprire sull'ultima auto usata |
| 2026-09-25 | Step 07 — deep link: `intent-filter` per `whereismycar://join` su `MainActivity` con `launchMode="singleTop"`; l'intent è gestito sia in `onCreate` sia in `onNewIntent` (link a app già aperta). Il parsing dei parametri è in `MainViewModel.onDeepLink` |
| 2026-09-25 | Step 07 — il nome condiviso nel link è l'**alias locale** dell'auto (`localAlias`), cioè quello che il mittente vede. Il destinatario lo usa come proprio alias; il `name` su Firestore resta quello originale |
| 2026-09-25 | Step 07 — prima di aggiungere, il link mostra un dialog di conferma ("Vuoi aggiungere l'auto '{nome}'?") e verifica via `getCar` che il documento esista; gestiti "auto già presente" e "auto non trovata". L'auto aggiunta viene selezionata e osservata |
| 2026-09-25 | Step 07 — nota di test: per inviare un deep link da `adb` con più parametri serve quotare l'URI per la shell remota (`adb shell "am start -... -d 'whereismycar://…&name=…'"`), altrimenti la `&` spezza il comando |
| 2026-09-25 | Step 08 — **RemoteViews** invece di Glance: il widget è un singolo bottone, quindi RemoteViews è più semplice, non aggiunge dipendenze e non rischia incompatibilità con il built-in Kotlin di AGP 9 (come consentito dallo step) |
| 2026-09-25 | Step 08 — widget 2x1 (`CarWidgetProvider`), l'intero widget è cliccabile (PendingIntent sull'id radice) e apre `WidgetParkActivity` con tema `Theme.WhereIsMyCar.WidgetDialog` (finestra traslucida, chiusura toccando fuori) |
| 2026-09-25 | Step 08 — `WidgetParkActivity` riusa `KnownCarsStore`, `FirestoreCarRepository` e `LocationProvider` (nessuna logica duplicata): mostra le auto, salva, Toast e si chiude. Se manca il permesso o non ci sono auto, mostra un messaggio + "Apri l'app" (il flusso permesso completo resta nell'app principale) |
| 2026-09-25 | Step 08 — per testare il dialog del widget senza trascinarlo sulla home, è stato aggiunto `app/src/debug/AndroidManifest.xml` che rende `WidgetParkActivity` avviabile da adb **solo in debug** (nel release resta `exported=false`) |
| 2026-09-25 | Step 09 — scrittura NFC con **`NfcAdapter.enableReaderMode`** (scelta al posto di `enableForegroundDispatch`), flag A/B/F/V + `SKIP_NDEF_CHECK`. La callback `onTagDiscovered` arriva su un thread binder: la scrittura NDEF è bloccante lì, poi l'esito torna sulla main thread |
| 2026-09-25 | Step 09 — payload NDEF centralizzato in `nfc/NfcPayload.parkUri(carId)` → `whereismycar://park?car={carId}` (condiviso con lo step 10), con test unitario `NfcPayloadTest`. Scrittura via `Ndef` se già formattato (errore se di sola lettura), altrimenti `NdefFormatable`; i tag già scritti vengono sovrascritti |
| 2026-09-25 | Step 09 — `NfcWriteActivity` esportata solo in debug (come `WidgetParkActivity`) per i test da adb; in release resta `exported=false`. L'emulatore non ha NFC, quindi il percorso "dispositivo senza NFC" è verificato; la scrittura su tag fisico è da testare su device reale |
| 2026-09-25 | Step 10 — `NfcParkActivity` trasparente (`Theme…WidgetDialog`), `exported=true` (necessario per farsi avviare dal dispatch NFC), `singleTop` + `noHistory`. `intent-filter` su `android.nfc.action.NDEF_DISCOVERED` con `android:scheme=whereismycar` e `android:host=park` (distinto dall'host `join` della condivisione) |
| 2026-09-25 | Step 10 — se il `carId` del tag **non è tra le `knownCars`**, l'app mostra "Questo tag non è associato a un'auto conosciuta su questo telefono" e NON salva (nessun salvataggio "a caso") |
| 2026-09-25 | Step 10 — **permesso posizione mancante**: comportamento scelto = **Toast** ("Serve il permesso di posizione: apri l'app per concederlo") e chiusura, **senza** dialog di permesso runtime (un flusso "tocca e vai" non deve bloccare l'utente). Da rivedere eventualmente nello step 11 |
| 2026-09-25 | Step 10 — logica di salvataggio centralizzata in `ParkCarUseCase` (posizione + `updateLastPosition`), ora usata da `MainViewModel`, `WidgetParkActivity` e `NfcParkActivity` (nessuna duplicazione) |
| 2026-09-25 | Step 10 — verifica su emulatore inviando un intent `NDEF_DISCOVERED` esplicito (l'emulatore non ha NFC): stesso intent che invierebbe il sistema NFC. Testato: salvataggio (foreground e app chiusa), tag sconosciuto, permesso mancante |
| 2026-09-25 | Step 11 — tema colori del brand **verde** (coerente con l'icona) e **dynamic color disattivato** di default (`Theme.kt`), così i colori restano coerenti su tutti i dispositivi |
| 2026-09-25 | Step 11 — **errori di rete**: le scritture Firestore (`createCar`, `updateLastPosition`) hanno un **timeout di 15s**; se il server è irraggiungibile l'app non resta bloccata ma mostra un messaggio chiaro. All'avvio, se non riesce a creare l'auto di default, la Home mostra "Impossibile contattare il server…" + bottone **"Riprova"** |
| 2026-09-25 | Step 11 — rimossi i placeholder inutili (`ExampleUnitTest`) e tutti i `.gitkeep`; nessun `TODO` residuo nel codice. README riscritto e completo (setup Firebase, uso dei tre entry point, condivisione, limiti noti) |
| 2026-09-25 | Distribuzione — **firma release** con keystore dedicato in `keystore/` e `keystore.properties` (entrambi in `.gitignore`, NON versionati). `app/build.gradle.kts` firma la release solo se `keystore.properties` esiste, altrimenti produce un APK non firmato |
| 2026-09-25 | Distribuzione — **GitHub Release `v0.1.0`** con APK firmato `WhereIsMyCar-0.1.0.apk` allegato (`assembleRelease`), README con sezione download + screenshot in `docs/screenshots/` |
| 2026-12-13 | **Bug fix NFC:** rimosso `FLAG_READER_SKIP_NDEF_CHECK` dai `READER_FLAGS` di `NfcWriteActivity`. Il flag salta il controllo NDEF e rimuove le tecnologie `Ndef`/`NdefFormatable` dal `Tag` consegnato a `onTagDiscovered`: anche un NTAG213 vuoto e scrivibile veniva rifiutato con "Tag non compatibile (non supporta NDEF)". Riportato da Riccardo su tag reale (ISO 14443-3A, NfcA/MifareUltralight, Type 2, 137 byte, scrivibile) |
| 2026-12-13 | **Repository reso pubblico** (`rconverso99/WhereIsMyCar`) per permettere all'app di leggere le release GitHub senza token. Nessun segreto era versionato (keystore, `google-services.json`, `local.properties`, `keystore.properties` restano ignorati) |
| 2026-12-13 | **Aggiornamenti in-app (v0.2.0, versionCode 2):** l'app interroga `releases/latest` su GitHub all'apertura (throttle 30 min, errori silenziosi, **solo build release**). Se il tag è più recente mostra un dialog con le note; l'utente può scaricare l'APK, che viene verificato (package name, `versionCode` maggiore, stesso certificato SHA-256) prima di passare l'APK al package installer via `FileProvider` + `ACTION_VIEW`. Aggiunti `INTERNET`, `REQUEST_INSTALL_PACKAGES`, provider `FileProvider`, `UpdateDialog`, `GitHubUpdateChecker`, `UpdateInstaller` e test JVM del confronto versioni/parsing |
| 2026-12-13 | La verifica della firma dell'APK scaricato è **obbligatoria**; un download non verificato non viene mai installato. Android richiede comunque la conferma dell'utente e il permesso "installa app sconosciute": nessun aggiornamento silenzioso |
| 2026-12-13 | **v0.2.1 (versionCode 3):** fallback senza API con cache-buster sul redirect `releases/latest` (la CDN GitHub può servire per qualche minuto un redirect "latest" vecchio). Release di verifica end-to-end del flusso v0.2.0 → v0.2.1 |
| 2026-12-13 | **v0.2.2 (versionCode 4):** `NfcParkActivity` con `showWhenLocked`/`turnScreenOn` (manifest + fallback programmatico per API 26). È un **best-effort**: su Android stock il polling NFC è attivo solo a schermo sbloccato (`NFC_POLLING_MODE = SCREEN_STATE_ON_UNLOCKED`), quindi il tag non arriva proprio; su alcuni OEM che consegnano tag da lock screen l'activity può salvare senza sbloccare. Non è una soluzione garantita |
| 2026-12-13 | **v0.2.3 (versionCode 5):** fix del prompt "Apri" su Android 17. `NfcParkActivity` ora dichiara `android:permission="android.permission.DISPATCH_NFC_MESSAGE"`: da API 37 il dispatcher NFC scarta le Activity non protette da questo permesso e mostra la notifica di apertura. Con il permesso il tag avvia direttamente l'activity. Il dispositivo di Riccardo è un Xiaomi 24094RAD4G con Android 17 (SDK 37) |
| 2026-12-13 | **v0.2.4 (versionCode 6):** pannello **Configura NFC** in app. `NfcSetupState` legge `NfcAdapter.isTagIntentAppPreferenceSupported()`/`isTagIntentAllowed()` (API 36+) e `PowerManager.isIgnoringBatteryOptimizations()`; card sulla home + chip **NFC** + dialog con scorciatoie a `ACTION_CHANGE_TAG_INTENT_PREFERENCE`, `ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` (nuovo permesso) e scheda app per Autostart Xiaomi. `MainActivity.onResume` ricontrolla lo stato al ritorno dalle impostazioni. L'app non può concedere i permessi da sola: apre le schermate di sistema e l'utente conferma |
| 2026-12-13 | **v0.2.5 (versionCode 7):** Android 17 `NotificationDispatcher` intercetta anche gli URI custom (`other scheme whereismycar`) e mostra la notifica "Apri" nonostante `DISPATCH_NFC_MESSAGE`. Il tag ora viene scritto come record NDEF **MIME** `application/vnd.whereismycar.park` (payload = carId UTF-8) + AAR, con nuovo `intent-filter` `NDEF_DISCOVERED` su `android:mimeType`; `NfcParkActivity` legge sia il MIME sia il vecchio URI per compatibilità. I tag già scritti vanno riscritti una volta. **Verificato sul device reale** (Xiaomi 24094RAD4G, Android 17): il tag MIME avvia direttamente l'app senza prompt |

---

## 5. Problemi aperti / cose da decidere durante lo sviluppo

- ~~Passaggi manuali Firebase per lo step 03~~ → risolti il 2026-09-25 (progetto,
  Firestore, `google-services.json`, regole). Resta il fatto che
  `app/google-services.json` è locale e non versionato: un nuovo clone deve
  scaricarlo o rigenerarlo (`firebase apps:sdkconfig`), altrimenti la build
  fallisce.
- ~~Repository GitHub privato e remote `origin`~~ → fatto il 2026-09-25:
  https://github.com/rconverso99/WhereIsMyCar (privato, default branch `main`).
  Autenticazione via GitHub CLI `gh` (account `rconverso99`).
- ~~`minSdk 26` e `target/compileSdk` da confermare nello step 02~~ → risolto:
  minSdk 26, compileSdk/targetSdk 37.
- ~~Build dello step 02 da verificare~~ → risolto: `./gradlew assembleDebug`
  OK e app avviata su emulatore (vedi sezione 2).
- **Ambiente build sulla macchina (non nel repo):** per buildare da CLI serve
  usare il JDK di Android Studio, non il `java` di sistema (JDK 11):
  impostare `JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"`.
  Inoltre `local.properties` (con `sdk.dir`) è locale e non versionato: un
  nuovo clone deve rigenerarlo (Android Studio lo fa da solo all'apertura).
- **Strumenti SDK installati localmente durante lo step 02** (fuori dal repo):
  `cmdline-tools/latest`, system image `system-images;android-37.0;google_apis;x86_64`,
  AVD `wimc_test`, `build-tools/36.0.0`. Servono solo per test locali.
- ~~La `HomeScreen` non rileggeva `lastPosition` all'avvio~~ → risolto nello
  step 05 con un listener realtime Firestore.
- ~~Multi-auto~~ → risolto nello step 06 (selettore + gestione auto).
- **Test su dispositivo reale (rimandato):** widget (trascinamento sulla home)
  e NFC (scrittura/lettura su un tag fisico + casi "NFC disattivato", "tag di
  sola lettura", "tag rimosso troppo presto") non sono testabili sull'emulatore
  (senza NFC e con drag-and-drop non automatizzabile in modo affidabile). Su
  emulatore sono stati verificati: provider/widget nel picker, dialog e
  salvataggio, e la lettura NFC simulando l'intent di sistema. Il 2026-12-13
  Riccardo ha provato la scrittura su un NTAG213 reale: falliva per
  `FLAG_READER_SKIP_NDEF_CHECK` (vedi decisioni), rimosso. Dopo il fix il tag
  è stato scritto e riscritto nel formato MIME; la lettura senza prompt è stata
  **verificata sul dispositivo reale** (Xiaomi 24094RAD4G, Android 17).
- **`app/src/debug/AndroidManifest.xml`** esporta `WidgetParkActivity` e
  `NfcWriteActivity` solo in debug, per poterle avviare da `adb` nei test.
  Non incide sul release (`exported=false`).
- **🔑 BACKUP OBBLIGATORIO DEL KEYSTORE:** il keystore di firma è in
  `keystore/whereismycar-release.jks` con la password in `keystore/PASSWORD.txt`
  e `keystore.properties` (tutti **fuori da Git**). Se si perdono, non sarà più
  possibile pubblicare aggiornamenti installabili sopra l'APK già distribuito.
  Copiarli in un luogo sicuro (password manager / backup).
- **Aggiornamenti in-app — test su device reale da fare:** la v0.2.0 va installata
  manualmente una volta (la v0.1.0 non ha il controllo). Da lì in poi serve una
  release con `versionCode` maggiore per vedere il dialog. Android richiede il
  permesso "installa app sconosciute" e la conferma del package installer; il
  controllo è saltato nelle build debug e ignora gli errori di rete/rate limit.
  Pubblicando una nuova versione **incrementare sempre `versionCode`**: la
  verifica dell'APK rifiuta versioni non più recenti.

---

## 6. Prossima azione consigliata

**MVP completo + aggiornamenti in-app + NFC MIME (v0.2.5).** Prossimi passi:
1. Il flusso NFC è **verificato sul dispositivo reale**: tag NTAG213 riscritto
   nel formato MIME e avvio diretto senza prompt. Per i tag già in circolazione
   ricordarsi di riscriverli una volta con la v0.2.5.
2. Testare il best-effort a telefono bloccato: funziona solo se l'OEM consegna
   i tag NFC da lock screen. Per l'automazione garantita serve Bluetooth.
3. Eventuali estensioni future: auto-park via Bluetooth/Android Auto, storico
   posizioni, fallback web per i link di condivisione, login opzionale — oggi
   **fuori scope**.

---

## Istruzioni per il coding agent su come aggiornare questo file

Ad ogni step completato, aggiorna:
1. La sezione **2. Stato attuale** (step corrente, ultimo completato, branch, data)
2. La tabella **4. Decisioni prese** se durante lo step hai dovuto fare scelte
   implementative non coperte dal documento di step (es. nome di una funzione
   chiave, struttura di una classe condivisa tra più step)
3. La sezione **5. Problemi aperti** con qualunque cosa rimandata o da rivedere
4. NON riscrivere la cronologia esistente, solo aggiungere

Non uscire dallo scope dello step corrente. Se durante l'implementazione scopri
che uno step successivo va rivisto per via di una scelta fatta ora, scrivilo in
"Problemi aperti" invece di modificare direttamente il file dello step futuro.
