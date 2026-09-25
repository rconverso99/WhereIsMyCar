# Step 06 — Supporto multi-auto

## Obiettivo
Estendere l'app perché gestisca più auto contemporaneamente, con un selettore
per passare dall'una all'altra.

## Compiti

1. UI: aggiungere un selettore auto in cima alla schermata principale
   (es. dropdown/chip row con i nomi delle auto in `knownCars`), con l'auto
   selezionata che determina su quale documento Firestore si legge/scrive.
2. Schermata/dialog "Gestisci auto":
   - Lista di `knownCars` con possibilità di rinominare l'alias locale
     (il rename è solo locale, non cambia `name` su Firestore, per
     semplicità — l'agente può annotare questa scelta in STATUS.md se
     preferisce sincronizzarlo)
   - Bottone "Aggiungi nuova auto": crea un nuovo documento Firestore
     (nuovo `carId` UUID) e lo aggiunge a `knownCars`
   - Bottone "Rimuovi" su ogni auto: rimuove solo da `knownCars` locale
     (non cancella il documento Firestore, così chi condivide l'auto non
     perde l'accesso)
3. Ricordare l'ultima auto selezionata (`lastSelectedCarId`) così l'app si
   riapre sempre sull'ultima usata.
4. Verificare che tutto il flusso dello step 04-05 (salva/mostra/apri maps)
   funzioni correttamente per l'auto selezionata, non solo per la prima.

## Criteri di accettazione

- [ ] Possibile avere 2+ auto contemporaneamente, ognuna con la propria
      ultima posizione indipendente
- [ ] Cambio auto selezionata aggiorna correttamente tutta l'UI
- [ ] Creazione nuova auto funzionante (nuovo documento Firestore + entry
      locale)
- [ ] Rimozione locale funzionante senza cancellare il documento remoto
- [ ] Merge su `main`, branch `step/07-sharing` creato
- [ ] `STATUS.md` aggiornato
