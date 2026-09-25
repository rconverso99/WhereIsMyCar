# WhereIsMyCar?

App Android nativa (Kotlin + Jetpack Compose) con un'unica funzionalità:
salvare e recuperare l'ultima posizione GPS di dove è stata parcheggiata
un'auto. La posizione può essere registrata dall'app, da un widget in home
screen o tramite tag NFC in auto. Supporta più auto e la condivisione
dell'accesso tra utenti tramite link, senza login.

## Setup

### Requisiti

- **Android Studio** (include Android SDK e un JDK 17+; il progetto usa
  `compileSdk`/`targetSdk` 37, `minSdk` 26).
- Per la build da riga di comando serve un **JDK 17+** (Android Studio ne
  include uno: il "JBR").

### Firebase — passaggi manuali (una tantum)

Il progetto usa **Firebase Firestore** (piano gratuito **Spark**) e **non ha
login**: l'accesso a un'auto dipende solo dal possesso del suo ID (UUID
generato client-side, non enumerabile). I passaggi seguenti vanno fatti una
volta sola sulla [Firebase Console](https://console.firebase.google.com/) e
richiedono un account Google (il coding agent non ha accesso al browser).

> ℹ️ Il progetto Firebase di questo repository **esiste già**:
> `whereismycar-rconverso99` (vedi `.firebaserc`). Lavorando su questo repo puoi
> saltare i punti 1–3 e fare solo il **punto 4** (ottenere
> `app/google-services.json`) e, se necessario, il **punto 5** (regole).
> I punti 1–3 servono solo se ricrei il progetto da zero.
>
> In alternativa alla console, con la
> [Firebase CLI](https://firebase.google.com/docs/cli) (`firebase login`):
> ```powershell
> firebase apps:sdkconfig ANDROID "1:231968428372:android:4e9cbd68ae398be690b8c1" `
>   --project whereismycar-rconverso99 --out app/google-services.json
> firebase deploy --only firestore:rules
> ```

1. **Crea il progetto Firebase** — *Crea progetto* → nome a piacere
   (es. `WhereIsMyCar`) → resta sul piano **Spark (gratuito)**. Google
   Analytics è opzionale.
2. **Abilita Firestore** — menu *Build* → *Firestore Database* → *Crea
   database* → scegli **Native mode** (non Datastore) → posizione a piacere →
   per ora avvia in *modalità di test* (le regole vere le pubblichi al punto 5).
3. **Registra l'app Android** — *Impostazioni progetto* (ingranaggio) → *App* →
   *Aggiungi app* → Android. Il *package name* deve essere **esattamente**:
   `com.riccardoconverso.whereismycar`. L'hash SHA-1 non serve per questo MVP.
4. **Scarica `google-services.json`** dall'app appena registrata e mettilo in
   **`app/google-services.json`**. Il file è in `.gitignore` e non verrà
   versionato; `google-services.json.example` è solo un modello con valori
   fittizi.
5. **Pubblica le Firestore Security Rules** — apri il file `firestore.rules`
   in radice, copiane il contenuto, poi in Firebase Console → *Firestore
   Database* → scheda *Rules* → incolla (sostituendo le regole di test) →
   *Pubblica*.

> ⚠️ Senza `app/google-services.json` la build **fallisce**: il plugin
> `com.google.gms.google-services` lo richiede.

### Build da riga di comando

Il percorso dell'SDK va in `local.properties` (non versionato); Android Studio
lo genera automaticamente alla prima apertura del progetto. Da terminale:

```powershell
# Usa il JDK incluso in Android Studio (JDK 17+), non quello di sistema
$env:JAVA_HOME="C:\Program Files\Android\Android Studio\jbr"

./gradlew assembleDebug       # compila l'APK di debug
./gradlew testDebugUnitTest   # esegue i test unitari
```

## Stato del progetto

Lo stato di avanzamento e le decisioni architetturali sono tracciati in
[`STATUS.md`](./STATUS.md). Gli step di lavoro sono nella cartella
[`steps/`](./steps).
