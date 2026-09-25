# Step 10 — Lettura tag NFC (registrazione automatica al tocco)

## Obiettivo
Quando il telefono viene appoggiato su un tag già associato (step 09), l'app
deve salvare automaticamente la posizione corrente per l'auto associata,
senza richiedere interazione dell'utente oltre al gesto fisico di avvicinare
il telefono.

## Compiti

1. Aggiungere `intent-filter` nel manifest per intercettare
   `android.nfc.action.NDEF_DISCOVERED` con schema `whereismycar://park`
   (in aggiunta all'intent-filter di sharing dello step 07, sono schemi
   diversi sotto lo stesso custom scheme).
2. Creare una Activity dedicata (o riusare quella trasparente del widget,
   step 08, se ha senso condividere logica) che:
   - Riceve l'Intent NFC, estrae `carId` dall'URI
   - Verifica che l'auto sia tra le `knownCars` locali; se non lo è,
     mostrare errore ("Questo tag non è associato a un'auto conosciuta su
     questo telefono") invece di salvare alla cieca
   - Se valida: ottiene la posizione corrente e la salva su Firestore
     (stesso repository/metodo degli altri flussi)
   - Mostra un feedback minimo (Toast + eventualmente vibrazione breve) e
     chiude/torna in background, senza restare aperta
3. Gestire il caso "app in background" vs "app chiusa": entrambi devono
   funzionare, dato che l'NFC può attivarsi in qualunque stato dell'app.
4. Gestire il permesso posizione mancante con un messaggio via notifica o
   Toast (non si può bloccare l'utente con un dialog di permesso runtime
   in un flusso "tocca e vai" — decidere il comportamento più sensato e
   annotarlo in STATUS.md).

## Criteri di accettazione

- [ ] Avvicinare il telefono a un tag associato salva la posizione corretta
      senza altre interazioni
- [ ] Funziona sia con app in foreground/background sia con app completamente
      chiusa
- [ ] Tag non riconosciuto (carId non tra le knownCars) gestito con errore
      chiaro, nessun salvataggio "a caso"
- [ ] Merge su `main`, branch `step/11-polish` creato
- [ ] `STATUS.md` aggiornato
