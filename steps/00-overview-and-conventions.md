# Step 00 — Overview architetturale e convenzioni

> Questo documento non richiede codice. Va letto per intero prima di iniziare
> qualunque altro step, perché fissa le decisioni che tutti gli step successivi
> danno per scontate.

## 1. Cosa stiamo costruendo

Un'app Android (Kotlin + Jetpack Compose) con **una sola funzionalità**:
registrare/recuperare l'ultima posizione GPS di un'auto parcheggiata.

Tre entry point per la stessa azione ("salva qui la posizione"):
1. Bottone dentro l'app
2. Widget home screen → dialog di scelta auto → salva
3. Tag NFC in auto → apertura automatica app → salva senza UI

Più un secondo flusso: apertura Google Maps sulla posizione salvata.
Più un terzo flusso: gestione multi-auto e condivisione via link.

## 2. Stack tecnico

- **Linguaggio/UI:** Kotlin + Jetpack Compose (incluso per i widget, tramite Glance
  se disponibile nella versione del progetto, altrimenti RemoteViews classico —
  deciso nello step 08)
- **Backend dati:** Firebase Firestore, piano gratuito (Spark). Nessun Cloud Function
  a pagamento, nessun uso che ecceda i limiti free tier con <100 utenti.
- **Nessuna autenticazione utente.** Non aggiungere Firebase Auth, Google Sign-In,
  o simili a meno che non venga esplicitamente richiesto in futuro.
- **Package name:** `com.riccardoconverso.whereismycar`
- **minSdk:** 26 (Android 8.0) — target/compileSdk: l'ultimo stabile disponibile
  al momento dell'implementazione

## 3. Modello dati (Firestore)

Collezione unica `cars`:

```
cars/{carId}                      // carId = UUID v4 generato client-side, NON incrementale/indovinabile
  name: string                    // es. "Panda di Riccardo"
  lastPosition: {
    lat: number
    lng: number
    timestamp: number             // epoch millis
    accuracy: number | null       // metri, se disponibile
  } | null
  createdAt: number               // epoch millis
```

Non serve nessuna sottocollezione né storico: ogni salvataggio sovrascrive
interamente il campo `lastPosition`.

### Nota sulla "sicurezza" (importante, non cambiare senza chiedere)

Non essendoci login, l'accesso a un'auto è governato dal **possesso dell'ID
(UUID) dell'auto**, non da un vero controllo utente. Le regole Firestore devono:
- Permettere `get` (lettura di un documento specifico se se ne conosce l'ID)
  e `update` sul campo `lastPosition` a chiunque
- **Vietare `list`** sulla collezione `cars` (nessuno deve poter enumerare
  tutte le auto esistenti)
- Vietare `delete` e la creazione di campi arbitrari (solo `name`, `lastPosition`,
  `createdAt` ammessi in scrittura)

Questo è un compromesso di sicurezza accettato esplicitamente per l'MVP
(utenti < 100, dato non sensibile in modo critico). Va documentato come tale
nel README, non "risolto" autonomamente aggiungendo autenticazione.

## 4. Stato locale sul device (SharedPreferences o DataStore)

Ogni telefono mantiene in locale la lista delle auto che l'utente "conosce"
(le sue + quelle condivise con lui):

```
knownCars: List<{ carId: String, localAlias: String }>
lastSelectedCarId: String?   // per ricordare l'ultima auto usata nel widget/NFC singolo
```

Quando l'utente crea un'auto, viene aggiunta automaticamente a `knownCars` sul
suo device. Quando apre un link di condivisione, l'auto condivisa viene
aggiunta a `knownCars` sul suo device.

## 5. Flusso di condivisione

Link nel formato (URI scheme custom, nessun dominio web richiesto per l'MVP):

```
whereismycar://join?car={carId}&name={urlEncodedName}
```

L'utente che possiede l'auto lo genera e lo condivide (share sheet di sistema:
WhatsApp, SMS, email, copia negli appunti — tutti gratuiti, nessuna infrastruttura
di link dinamici necessaria). Chi lo apre (se ha l'app installata, tramite
intent-filter) vede una conferma "Vuoi aggiungere l'auto '{name}'?" e in caso
affermativo la aggiunge a `knownCars`.

**Limite noto e accettato:** se il destinatario non ha ancora installato l'app,
il link non fa nulla (niente pagina web di fallback per l'MVP). Non è richiesto
risolverlo ora.

## 6. Flusso NFC

Due funzionalità distinte:

- **Scrittura tag** (dentro l'app, in fase di setup): l'utente sceglie un'auto
  e "scrive" sul tag NFC un record NDEF contenente l'URI
  `whereismycar://park?car={carId}`.
- **Lettura tag** (uso quotidiano): il telefono viene appoggiato al tag,
  Android intercetta l'URI tramite intent-filter, l'app si apre (o viene
  richiamata in background se possibile), salva immediatamente la posizione
  corrente per quel `carId`, mostra un feedback minimo (Toast/vibrazione) e si
  chiude/torna in background. Nessuna interazione utente richiesta.

## 7. Flusso widget

Il widget in home mostra un solo bottone. Al tap si apre una **Activity con
tema trasparente/dialog** (non una vera nuova schermata a pieno schermo) che
mostra la lista di `knownCars`: tap su un'auto → salva subito la posizione per
quella auto → Toast di conferma → l'activity si chiude automaticamente.

## 8. Convenzioni di repository e versioning

- Repo GitHub **privato**.
- Un branch per ogni step: `step/01-git-setup`, `step/02-android-skeleton`, ecc.
- Ogni branch viene mergiato su `main` solo quando lo step è completo e i
  criteri di accettazione di quello step sono soddisfatti.
- `main` deve sempre essere in stato funzionante (buildabile) dopo ogni merge.
- Commit message in italiano o inglese, purché chiari e riferiti allo step
  (es. `feat(step-04): salvataggio posizione su Firestore`).
- Tag Git opzionali a fine step maggiori (es. `v0.1-core-feature`), non
  obbligatori per ogni step.

## 9. Regola generale per il coding agent

- Non anticipare funzionalità di step successivi.
- Non introdurre librerie, servizi esterni o pattern architetturali non
  previsti in questo documento senza segnalarlo esplicitamente in
  `STATUS.md` → sezione "Problemi aperti".
- Se un requisito di uno step è ambiguo, scegliere l'opzione più semplice
  che soddisfa i criteri di accettazione e annotare la scelta in `STATUS.md`.
