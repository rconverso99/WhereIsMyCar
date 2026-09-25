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

> Il repo è privato: per scaricare dalla pagina Release devi avere accesso al
> repository. In alternativa condividi direttamente il **file APK** (WhatsApp,
> Drive, ecc.). L'APK è autosufficiente: **non serve configurare nulla**.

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
   `whereismycar://park?car={carId}`.
3. Da ora **appoggia il telefono al tag** per salvare la posizione al volo
   (vibrazione + messaggio, nessuna interazione).

### Condividere un'auto
*Gestisci auto* → **Condividi** → invia il link. Chi lo apre con l'app installata
vede *"Vuoi aggiungere l'auto '…'?"* e, se conferma, la aggiunge.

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

---

## 🧱 Architettura (sintesi)

```
app/src/main/java/com/riccardoconverso/whereismycar/
  data/     FirestoreCarRepository, modelli (Car, CarPosition), ParkCarUseCase,
            local/KnownCarsStore (SharedPreferences), location/LocationProvider
  ui/       MainViewModel, theme/, screens/ (HomeScreen, ManageCarsDialog…)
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
- **Widget** da aggiungere manualmente alla home.
- La **rinomina** cambia solo l'alias locale, non il `name` condiviso.
- Il permesso di posizione nei flussi "tocca e vai" (widget/NFC) è segnalato con
  un messaggio, non con un dialog bloccante.

---

## 📄 Licenza

Progetto personale, uso privato. Nessuna licenza pubblica esplicita.
