# WhereIsMyCar?

App Android nativa (Kotlin + Jetpack Compose) con un'unica funzionalità:
salvare e recuperare l'ultima posizione GPS di dove è stata parcheggiata
un'auto. La posizione può essere registrata dall'app, da un widget in home
screen o tramite tag NFC in auto. Supporta più auto e la condivisione
dell'accesso tra utenti tramite link, senza login.

## Setup

Questa sezione verrà completata negli step successivi, man mano che serviranno
istruzioni operative.

### `google-services.json` (Firebase)

Il file `google-services.json` contiene le chiavi del progetto Firebase e
**non va versionato** (è già presente in `.gitignore`). Per generarlo:

1. Apri la [Firebase Console](https://console.firebase.google.com/) e seleziona
   il progetto.
2. Vai su *Impostazioni progetto* → *App* → la tua app Android
   (`com.riccardoconverso.whereismycar`).
3. Scarica `google-services.json` e posizionalo in `app/`.

In alternativa, usa `google-services.json.example` come modello di riferimento
per la struttura attesa (contiene solo valori fittizi).

> Le istruzioni complete di setup Firebase verranno aggiunte nello step
> `03-firebase-setup`.

## Stato del progetto

Lo stato di avanzamento e le decisioni architetturali sono tracciati in
[`STATUS.md`](./STATUS.md). Gli step di lavoro sono nella cartella
[`steps/`](./steps).
