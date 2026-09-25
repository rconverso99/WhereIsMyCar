# Step 04 — Funzionalità core: "Ho parcheggiato qui" (singola auto)

## Obiettivo
Implementare il cuore dell'app, limitandosi per ora a **una sola auto** (il
multi-auto arriva nello step 06). Alla fine di questo step l'utente deve
poter: aprire l'app, premere un bottone, vedere la posizione salvata su
Firestore.

## Compiti

1. Gestione permessi runtime `ACCESS_FINE_LOCATION` (solo foreground, non
   serve background location per questa app).
2. Schermata principale Compose:
   - Bottone grande "Ho parcheggiato qui"
   - Al tap: richiede permesso se non concesso, altrimenti ottiene la
     posizione corrente (FusedLocationProviderClient, singola rilevazione
     ad alta accuratezza, non tracking continuo) e la salva su Firestore
     tramite `FirestoreCarRepository.updateLastPosition`
   - Mostra stato di caricamento durante la richiesta GPS
   - Mostra conferma (Snackbar/Toast) a salvataggio avvenuto, o errore se
     GPS non disponibile / permesso negato / errore di rete
3. Se non esiste ancora nessuna auto in `knownCars` (primo avvio), creare
   automaticamente un'auto di default (es. "La mia auto") su Firestore e
   salvarla in locale, così il bottone funziona da subito senza richiedere
   configurazione — la vera gestione multi-auto arriva nello step 06.
4. Salvare `carId` e `localAlias` in `knownCars` tramite DataStore/SharedPreferences.

## Criteri di accettazione

- [ ] Permesso posizione richiesto correttamente a runtime, con gestione del
      caso "negato" (messaggio chiaro, non crash)
- [ ] Tap sul bottone salva lat/lng/timestamp reali su Firestore, verificabile
      dalla console Firebase
- [ ] Ogni nuovo salvataggio sovrascrive il precedente (stesso documento)
- [ ] Feedback visivo di successo/errore
- [ ] Merge su `main`, branch `step/05-maps-integration` creato
- [ ] `STATUS.md` aggiornato
