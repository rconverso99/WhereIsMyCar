# WhereIsMyCar?

App Android nativa (**Kotlin + Jetpack Compose**) con un'unica funzionalità:
salvare e recuperare l'ultima posizione GPS di dove è stata parcheggiata
un'auto. La posizione può essere registrata in tre modi:

1. dall'app (bottone "Ho parcheggiato qui");
2. da un **widget** in home screen (dialog di scelta auto);
3. tramite un **tag NFC** in auto (salvataggio automatico al tocco).

Supporta **più auto** e la **condivisione dell'accesso** tra utenti tramite link,
senza login.

Backend dati: **Firebase Firestore** (piano gratuito Spark). Non c'è
autenticazione utente: l'accesso a un'auto dipende dal possesso del suo ID (UUID
casuale non enumerabile). Vedi "Limiti noti".

---

## Requisiti

- **Android Studio** (include Android SDK e un JDK 17+). Il progetto usa
  `minSdk` 26, `compileSdk`/`targetSdk` 37.
- Per la build da riga di comando: un **JDK 17+** (Android Studio ne include uno,
  il "JBR").
- Un progetto **Firebase** con Firestore abilitato (vedi sotto).
- Opzionale, per provare widget e NFC: un dispositivo/emulatore con supporto e,
  per l'NFC, dei tag riscrivibili (es. NTAG213/215).

---

## Setup

### 1. Firebase — passaggi manuali (una tantum)

Il progetto Firebase di questo repository **esiste già**:
`whereismycar-rconverso99` (vedi `.firebaserc`). Se lavori su questo repo puoi
saltare i punti 1–3 e fare solo il **punto 4** (ottenere
`app/google-services.json`) e, se necessario, il **punto 5** (regole).

Istruzioni per creare un progetto da zero:

1. **Crea il progetto Firebase** — [Firebase Console](https://console.firebase.google.com/) →
   *Crea progetto* → nome a piacere → piano **Spark (gratuito)**.
2. **Abilita Firestore** — *Build* → *Firestore Database* → *Crea database* →
   **Native mode**.
3. **Registra l'app Android** — *Impostazioni progetto* → *App* → *Aggiungi app*
   → Android. Package name **esatto**: `com.riccardoconverso.whereismycar`.
4. **Scarica `google-services.json`** e mettilo in **`app/google-services.json`**.
   È in `.gitignore` (non va versionato); `google-services.json.example` è solo
   un modello.
5. **Pubblica le regole Firestore** — in *Firestore Database* → *Rules* incolla
   il contenuto di `firestore.rules` → *Pubblica*.

> Con la [Firebase CLI](https://firebase.google.com/docs/cli) (`firebase login`),
> in alternativa alla console:
> ```powershell
> firebase apps:sdkconfig ANDROID "1:231968428372:android:4e9cbd68ae398be690b8c1" `
>   --project whereismycar-rconverso99 --out app/google-services.json
> firebase deploy --only firestore:rules
> ```

> ⚠️ Senza `app/google-services.json` la build **fallisce**.

### 2. Build da riga di comando

Il percorso dell'SDK va in `local.properties` (non versionato); Android Studio lo
genera alla prima apertura del progetto. Da terminale:

```powershell
# Usa il JDK incluso in Android Studio (JDK 17+), non quello di sistema
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"

./gradlew assembleDebug        # compila l'APK di debug
./gradlew testDebugUnitTest    # esegue i test unitari

# installa e avvia su emulatore/dispositivo collegato
./gradlew installDebug
adb shell am start -n com.riccardoconverso.whereismycar/.MainActivity
```

---

## Come si usa

### Salvare la posizione dall'app

Apri l'app → al primo avvio viene creata automaticamente un'auto ("La mia auto").
Premi **"Ho parcheggiato qui"**: l'app chiede il permesso di posizione (la prima
volta) e salva lat/lng/orario su Firestore. Sotto al bottone compare la posizione
salvata, con **"Portami qui"** che apre Google Maps.

### Gestire più auto

Chip "Gestisci" in alto → *Gestisci auto*:
- **Aggiungi nuova auto** — crea un nuovo documento Firestore;
- **Rinomina** — cambia solo il nome mostrato **su questo telefono** (alias
  locale), non il `name` su Firestore;
- **Rimuovi** — toglie l'auto solo da questo telefono (il documento Firestore
  resta);
- **Tag NFC** e **Condividi** — vedi sotto.

### Usare il widget

Tieni premuto sulla home screen → *Widget* → **WhereIsMyCar?** → trascina il
widget in una cella. Al tap si apre un piccolo dialog con la lista delle auto: scegline
una e la posizione viene salvata e confermata con un messaggio.

### Associare un tag NFC

1. In *Gestisci auto* → **Tag NFC** sull'auto desiderata.
2. Avvicina un tag NFC **vuoto o riscrivibile** al telefono: l'app scrive un
   record NDEF con `whereismycar://park?car={carId}`.
3. Feedback "Tag NFC scritto correttamente" e ritorno automatico.

Da quel momento, **appoggiare il telefono al tag** salva automaticamente la
posizione per quell'auto (con breve vibrazione e messaggio), senza aprire l'app.

### Condividere un'auto

In *Gestisci auto* → **Condividi** sull'auto: si apre lo share sheet di sistema
con un link `whereismycar://join?car={carId}&name={nome}`. Chi lo apre (con l'app
installata) vede *"Vuoi aggiungere l'auto '…'?"* e, se conferma, l'auto viene
aggiunta e entrambi usano lo stesso documento Firestore.

---

## Architettura (sintesi)

```
app/src/main/java/com/riccardoconverso/whereismycar/
  data/            FirestoreCarRepository, modelli (Car, CarPosition),
                   ParkCarUseCase, local/KnownCarsStore, location/LocationProvider
  ui/              MainViewModel, theme/, screens/ (HomeScreen, ManageCarsDialog…)
  widget/          CarWidgetProvider + WidgetParkActivity (RemoteViews)
  nfc/             NfcWriteActivity (scrittura), NfcParkActivity (lettura), NfcPayload
```

- Stato UI e orchestrazione in `MainViewModel`; persistenza locale delle auto
  conosciute in `KnownCarsStore` (SharedPreferences).
- Dettagli e decisioni architetturali step-by-step in `steps/` e `STATUS.md`.

---

## Limiti noti

- **Nessun login reale:** l'accesso a un'auto dipende dal possesso del suo ID
  (UUID non indovinabile). Compromesso accettato per l'MVP. Le regole Firestore
  vietano l'elenco (`list`) e la cancellazione, e limitano le scritture.
- **Nessun fallback web** per i link di condivisione: se il destinatario non ha
  l'app installata, il link non fa nulla.
- **Solo l'ultima posizione** per auto: nessuno storico.
- **NFC:** la scrittura/lettura richiede un dispositivo con NFC e tag
  riscrivibili; su dispositivi senza NFC l'app funziona normalmente (le funzioni
  NFC mostrano un messaggio).
- **Widget:** va aggiunto manualmente alla home screen.
- **Alias locale:** rinominare un'auto cambia solo il nome sul dispositivo, non
  il `name` condiviso su Firestore.
- Il permesso di posizione, nei flussi "tocca e vai" (widget/NFC), viene
  segnalato con un messaggio e non con un dialog bloccante.

---

## Stato del progetto

Lo stato di avanzamento e le decisioni sono tracciati in
[`STATUS.md`](./STATUS.md). I passi di lavoro sono nella cartella
[`steps/`](./steps).
