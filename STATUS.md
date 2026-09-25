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

- **Step corrente:** `02-android-skeleton` — scaffolding completato, **build e avvio su emulatore/dispositivo ancora da verificare** (manca l'SDK Android locale, vedi "Problemi aperti")
- **Ultimo step completato:** `01-git-setup`
- **Branch attivo:** `step/02-android-skeleton` (non ancora mergiato su `main`: si aspetta la verifica di build)
- **Data ultimo aggiornamento:** 2026-09-25

---

## 3. Convenzioni fisse del progetto

- Package name: `com.riccardoconverso.whereismycar`
- minSdk: 26 (Android 8.0) — confermato nello step 02; compileSdk/targetSdk = 36 (Android 16, ultimo stabile)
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

---

## 5. Problemi aperti / cose da decidere durante lo sviluppo

- Il repository GitHub **privato** e il remote `origin` non sono ancora stati
  creati/pushdati: richiede le credenziali GitHub dell'utente. Da fare prima o
  durante lo step 02 (il repo locale è pronto).
- ~~`minSdk 26` e `target/compileSdk` da confermare nello step 02~~ → risolto:
  minSdk 26, compileSdk/targetSdk 36.
- **Build dello step 02 NON ancora verificata.** Criteri di accettazione
  "Build Gradle va a buon fine" e "App installabile e avviabile" ancora aperti.
  Per completarli serve sulla macchina Android Studio (con SDK) e JDK 17+:
  oggi sono assenti (`ANDROID_HOME`/`ANDROID_SDK_ROOT` non impostati,
  nessuna installazione in `%LOCALAPPDATA%\Android\Sdk` o `C:\Android\Sdk`,
  e `java` è JDK 11 mentre Gradle/AGP 9 richiedono JDK 17).
  Passi per chiudere: installare Android Studio → aprire il progetto →
  `./gradlew assembleDebug` → avvio su emulatore. Quando build e avvio
  passano, mergiare `step/02-android-skeleton` su `main`, creare
  `step/03-firebase-setup` e aggiornare la sezione 2.
- Il branch `step/02-android-skeleton` resta **non mergiato** su `main` finché
  la build non è verificata (regola: `main` deve sempre essere buildabile).

---

## 6. Prossima azione consigliata

1. Installare **Android Studio** (include Android SDK e JDK 17/21) e aprire la
   cartella del progetto.
2. Eseguire `./gradlew assembleDebug` e avviare l'app su emulatore: deve
   mostrare la schermata con il testo "WhereIsMyCar?".
3. Se la build passa: mergiare `step/02-android-skeleton` su `main`, creare il
   branch `step/03-firebase-setup`, aggiornare la sezione 2 e passare a
   `steps/03-firebase-setup.md`.
4. Se qualcosa non compila, annotare l'errore in "Problemi aperti" e correggere
   sul branch `step/02-android-skeleton`.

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
