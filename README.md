# 🚗 WhereIsMyCar?

App Android nativa (Kotlin + Jetpack Compose) che serve a **non perdere più
l'auto**: salva l'ultima posizione in cui hai parcheggiato e te la fa ritrovare
in un tap.

Puoi registrare la posizione in **tre modi** — dall'app, da un **widget** in home
screen o con un **tag NFC** appoggiato in auto — e puoi gestire **più auto** e
**condividerle** con chi vuoi tramite un link, **senza account**.

> Backend: Firebase Firestore (piano gratuito). Nessun login: l'accesso a un'auto
> dipende dal possesso del suo ID (UUID non indovinabile). Vedi *Limiti noti*.

---

## 📲 Download e installazione (per te e i tuoi amici)

1. Scarica l'APK dall'ultima release:
   **[⬇️ WhereIsMyCar — ultima release](https://github.com/rconverso99/WhereIsMyCar/releases/latest)**
   (file `WhereIsMyCar-<versione>.apk`).
2. Aprilo sul telefono. Android chiederà di consentire l'installazione da
   **"Origini sconosciute"** per l'app da cui lo apri (File, Chrome, WhatsApp…):
   concedi il permesso e continua.
3. Installa e apri l'app. Alla prima pressione di **"Ho parcheggiato qui"**
   concedi il permesso di **posizione** ("Durante l'uso dell'app").
4. Fatto! Al primo avvio viene creata automaticamente un'auto ("La mia auto").

> Il repository è pubblico: le release sono scaricabili da chiunque abbia il
> link. L'APK è autosufficiente: **non serve configurare nulla**.

---

## 📸 Screenshot

| Home | Gestisci auto |
|:---:|:---:|
| ![Home](docs/screenshots/home.png) | ![Gestisci auto](docs/screenshots/manage-cars.png) |

| Widget (scegli auto) | "Portami qui" su Google Maps |
|:---:|:---:|
| ![Widget](docs/screenshots/widget.png) | ![Maps](docs/screenshots/maps.png) |

---

## ✨ Funzionalità

- 📍 **"Ho parcheggiato qui"** — un bottone salva lat/lng/orario della posizione
  corrente su Firestore.
- 🔄 **Aggiornamento in tempo reale** — sotto al bottone vedi sempre l'ultima
  posizione salvata, aggiornata anche se arriva da un altro dispositivo.
- 🗺️ **"Portami qui"** — apre Google Maps sulla posizione salvata (con fallback
  al browser).
- 🏷️ **Indirizzo leggibile** — reverse geocoding (es. "P.za del Duomo, Milano").
- 🚙 **Multi-auto** — selettore a chip + schermata *Gestisci auto* per aggiungere,
  rinominare (alias locale) e rimuovere auto.
- 🧩 **Widget home screen** — un bottone che apre un piccolo dialog per scegliere
  l'auto e salvare al volo, senza aprire tutta l'app.
- 📡 **Tag NFC** — scrivi il tag una volta (associandolo a un'auto), poi
  appoggiare il telefono al tag **salva automaticamente** la posizione.
- 🔔 **Aggiornamenti in-app** — all'apertura l'app controlla le release GitHub:
  se c'è una versione nuova propone di scaricarla e installarla, verificando
  prima la firma dell'APK.
- 🔧 **Configura NFC** — pannello che controlla "Avvio tramite NFC" e le
  restrizioni batteria, con scorciatoie dirette alle impostazioni di sistema.
- 🔗 **Condivisione senza account** — genera un link `whereismycar://join?…`; chi
  lo apre aggiunge la stessa auto e da quel momento leggete/scrivete lo stesso
  dato.
- 🎨 **Tema chiaro/scuro** con colori del brand.

---

## 🧠 Come si usa

### Salvare la posizione
Apri l'app → **Ho parcheggiato qui**. La posizione compare nella card sotto al
bottone, con il pulsante **Portami qui**.

### Gestire più auto
Chip **Gestisci** in alto → *Gestisci auto*:

| Azione | Cosa fa |
|---|---|
| **Aggiungi nuova auto** | crea un nuovo documento Firestore per una nuova auto |
| **Rinomina** | cambia solo il nome mostrato **su questo telefono** (alias locale) |
| **Rimuovi** | toglie l'auto solo da questo telefono (il dato su Firestore resta) |
| **Condividi** | apre lo share sheet con il link di invito |
| **Tag NFC** | associa un tag fisico all'auto |

### Widget
Tieni premuto sulla home screen → **Widget** → **WhereIsMyCar?** → trascina il
widget in una cella. Al tap scegli l'auto e la posizione viene salvata.

### Tag NFC
1. *Gestisci auto* → **Tag NFC** sull'auto.
2. Avvicina un tag NFC **vuoto o riscrivibile** (es. NTAG213/215): l'app scrive
   un record NDEF di tipo MIME `application/vnd.whereismycar.park` con l'ID
   dell'auto. I tag scritti con le versioni precedenti (`whereismycar://...`)
   restano supportati, ma vanno **riscritti una volta** con la v0.2.5.
3. Da ora **appoggia il telefono al tag** per salvare la posizione al volo
   (vibrazione + messaggio, nessuna interazione). Funziona anche con l'app
   completamente chiusa, purché lo schermo sia acceso e sbloccato.

> ⚠️ A **schermo bloccato o spento** Android standard non legge i tag NFC: il
> polling è attivo solo a schermo sbloccato (`SCREEN_STATE_ON_UNLOCKED`). L'app
> usa `showWhenLocked`/`turnScreenOn` per i dispositivi che consegnano i tag da
> bloccato, ma su Android stock serve sbloccare. Per un'automazione affidabile
> a telefono bloccato servirebbe un trigger diverso, es. Bluetooth/Android Auto.

> ℹ️ Da **Android 17** l'activity che riceve l'intent NFC è protetta con
> `android.permission.DISPATCH_NFC_MESSAGE`: senza questo permesso il sistema
> NFC scarta l'activity e mostra la notifica "Apri". Inoltre i tag con **URI
> custom** passano dal dispatcher dei link e mostrano una conferma: per questo
> dalla **v0.2.5** il tag usa un record **MIME**, che viene consegnato
> direttamente all'app e avvia il salvataggio senza prompt.
>
> 🔧 Se compare ancora una conferma di Android, apri l'app e tocca **Configura**
> nel riquadro NFC (o il chip **NFC**): l'app apre direttamente le schermate
> **Avvio tramite NFC** e **Batteria/Autostart** e ricontrolla al ritorno.

### Condividere un'auto
*Gestisci auto* → **Condividi** → invia il link. Chi lo apre con l'app installata
vede *"Vuoi aggiungere l'auto '…'?"* e, se conferma, la aggiunge.

### Aggiornamenti automatici
All'apertura l'app interroga l'ultima release pubblica su GitHub. Se trova una
versione più recente mostra un dialog con le novità; **Aggiorna** scarica l'APK,
ne verifica package, `versionCode` e certificato di firma, poi passa la palla al
package installer di Android. Il sistema chiede sempre conferma; al primo
aggiornamento potrebbe essere necessario consentire a *WhereIsMyCar?* di
installare app sconosciute. Non esiste installazione silenziosa.

Il controllo è silenzioso se offline o se GitHub non risponde, e avviene al
massimo una volta ogni 30 minuti per processo.

---

## 🛠️ Sviluppo (build da sorgente)

### Requisiti
- **Android Studio** (include Android SDK + JDK 17+). Il progetto usa `minSdk` 26,
  `compileSdk`/`targetSdk` 37.
- Un progetto **Firebase** con Firestore abilitato.

### 1. Firebase (una tantum)
Il progetto Firebase di questo repo esiste già: `whereismycar-rconverso99`
(vedi `.firebaserc`). Per lavorarci serve solo il file di configurazione:

1. [Firebase Console](https://console.firebase.google.com/) → progetto
   `whereismycar-rconverso99` → *Impostazioni progetto* → *App* → app Android
   `com.riccardoconverso.whereismycar` → scarica **`google-services.json`**.
2. Mettilo in **`app/google-services.json`** (è in `.gitignore`).

Con la [Firebase CLI](https://firebase.google.com/docs/cli), in alternativa:

```powershell
firebase apps:sdkconfig ANDROID "1:231968428372:android:4e9cbd68ae398be690b8c1" `
  --project whereismycar-rconverso99 --out app/google-services.json
firebase deploy --only firestore:rules   # pubblica le regole di sicurezza
```

> Aprendo un progetto da zero i passi sono: crea progetto (Spark), abilita
> Firestore in *Native mode*, registra l'app Android con il package esatto,
> scarica `google-services.json`, pubblica `firestore.rules`.
> ⚠️ Senza `app/google-services.json` la build fallisce.

### 2. Build

```powershell
# build di debug
./gradlew assembleDebug
# test unitari
./gradlew testDebugUnitTest
# APK di release (firmato se esiste keystore.properties)
./gradlew assembleRelease
```

Gli APK finiscono in `app/build/outputs/apk/<debug|release>/`.

### 3. Firma della release (per distribuire)
La release è firmata automaticamente se esiste `keystore.properties` in radice
(**non versionato**):

```properties
storeFile=C:/percorso/whereismycar-release.jks
storePassword=...
keyAlias=whereismycar
keyPassword=...
```

Senza questo file `assembleRelease` produce un APK **non firmato** (non
installabile). Conserva il keystore e la password in un posto sicuro: servono per
pubblicare aggiornamenti con la stessa firma.

### 4. Pubblicare un aggiornamento
L'app controlla `releases/latest` del repository pubblico. Per pubblicare:

1. Incrementa **sempre** `versionCode` (es. da 2 a 3) e aggiorna `versionName`
   (es. da `0.2.0` a `0.2.1`) in `app/build.gradle.kts`.
2. Builda e rinomina l'APK:
   ```powershell
   ./gradlew assembleRelease
   Copy-Item app/build/outputs/apk/release/app-release.apk WhereIsMyCar-0.2.1.apk
   ```
3. Crea la release GitHub allegando l'APK:
   ```powershell
   gh release create v0.2.1 WhereIsMyCar-0.2.1.apk `
     --title "WhereIsMyCar v0.2.1" --notes "Novità..."
   ```
4. Verifica che l'API pubblica risponda (una richiesta anonima):
   `https://api.github.com/repos/rconverso99/WhereIsMyCar/releases/latest`.

Il controllo aggiornamenti è attivo solo nelle build **release** (in debug viene
saltato, perché un APK release non può essere installato sopra una build debug
firmata diversamente). GitHub limita le richieste anonime a 60/ora per IP:
l'app controlla al massimo ogni 30 minuti e ignora gli errori.

---

## 🧱 Architettura (sintesi)

```
app/src/main/java/com/riccardoconverso/whereismycar/
  data/     FirestoreCarRepository, modelli (Car, CarPosition), ParkCarUseCase,
            local/KnownCarsStore (SharedPreferences), location/LocationProvider,
            update/ (GitHubUpdateChecker, UpdateInstaller)
  ui/       MainViewModel, theme/, screens/ (HomeScreen, ManageCarsDialog,
            UpdateDialog…)
  widget/   CarWidgetProvider + WidgetParkActivity (RemoteViews)
  nfc/      NfcWriteActivity, NfcParkActivity, NfcPayload
```

Dettagli e decisioni passo-passo: cartella [`steps/`](./steps) e
[`STATUS.md`](./STATUS.md).

---

## ⚠️ Limiti noti

- **Nessun login reale:** l'accesso a un'auto dipende dal possesso del suo ID
  (UUID non indovinabile). Le regole Firestore vietano l'elenco (`list`) e la
  cancellazione e limitano le scritture. Compromesso accettato per l'MVP.
- **Nessun fallback web** per i link di condivisione: se il destinatario non ha
  l'app, il link non fa nulla.
- **Solo l'ultima posizione** per auto (nessuno storico).
- **NFC** richiede un telefono con NFC e tag riscrivibili; senza NFC l'app
  funziona comunque.
- **NFC a schermo bloccato:** Android standard non legge i tag a schermo
  bloccato/spento. L'app tenta `showWhenLocked`/`turnScreenOn` sui dispositivi
  che lo consentono, ma non è garantito; per l'automazione a telefono bloccato
  serve un trigger diverso (es. Bluetooth/Android Auto).
- **Widget** da aggiungere manualmente alla home.
- La **rinomina** cambia solo l'alias locale, non il `name` condiviso.
- Il permesso di posizione nei flussi "tocca e vai" (widget/NFC) è segnalato con
  un messaggio, non con un dialog bloccante.
- **Aggiornamenti:** la prima installazione della v0.2.0 (o successiva) va fatta
  manualmente; da lì in poi l'app propone le release nuove. Android richiede
  sempre la conferma dell'utente e il permesso "installa app sconosciute" per
  l'app: non è possibile un aggiornamento silenzioso. Se GitHub è irraggiungibile
  il controllo fallisce senza disturbare l'utente.

---

## 📄 Licenza

Progetto personale. Nessuna licenza pubblica esplicita (tutti i diritti riservati).
