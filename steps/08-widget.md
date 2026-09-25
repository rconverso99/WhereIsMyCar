# Step 08 — Widget home screen

## Obiettivo
Aggiungere un widget installabile in home screen con un solo bottone, che
apre un dialog di scelta auto e salva la posizione senza aprire l'app intera.

## Compiti

1. Valutare Glance (Jetpack Compose per widget) vs `AppWidgetProvider` +
   `RemoteViews` classico. Preferire Glance se la versione delle dipendenze
   del progetto lo supporta bene, altrimenti usare RemoteViews. Annotare la
   scelta in `STATUS.md`.
2. Widget minimale: un solo bottone/icona con etichetta "Parcheggiata qui"
   (o icona auto), dimensione fissa piccola (1x1 o 2x1 celle).
3. Al tap sul widget: avviare una **Activity con tema trasparente** (stile
   dialog, `Theme.Material3.Dialog` o equivalente), che:
   - Mostra la lista di `knownCars` (letta da DataStore/SharedPreferences,
     stesso storage usato dall'app)
   - Al tap su un'auto: ottiene la posizione corrente e la salva su
     Firestore per quella auto (stessa logica dello step 04, riusare il
     repository esistente, non duplicare codice)
   - Mostra un feedback (Toast) e chiude subito l'activity
   - Se `knownCars` è vuota, mostrare messaggio "Apri prima l'app per
     configurare un'auto" e chiudere
4. Gestire il permesso di localizzazione anche da questo flusso: se non
   concesso, mostrare messaggio e reindirizzare all'app principale (un
   dialog trasparente non è il posto giusto per il flusso di richiesta
   permesso di sistema completo).

## Criteri di accettazione

- [ ] Widget installabile in home screen
- [ ] Tap sul widget apre il dialog di scelta auto senza aprire l'intera app
- [ ] Selezione auto salva correttamente la posizione (verificabile su
      Firestore)
- [ ] Caso "nessuna auto configurata" gestito
- [ ] Caso "permesso posizione mancante" gestito senza crash
- [ ] Merge su `main`, branch `step/09-nfc-write` creato
- [ ] `STATUS.md` aggiornato
