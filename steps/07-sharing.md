# Step 07 — Condivisione auto tramite link

## Obiettivo
Permettere di condividere l'accesso a un'auto con un altro utente/dispositivo
tramite link, secondo il flusso descritto nello step 00 (sezione 5).

## Compiti

1. Aggiungere `intent-filter` nel manifest per lo schema `whereismycar://`,
   così l'app si apre quando l'utente tocca un link di questo tipo (da
   WhatsApp, email, note, ecc.).
2. Nella schermata "Gestisci auto" (step 06), aggiungere per ogni auto un
   bottone "Condividi": genera l'URI
   `whereismycar://join?car={carId}&name={urlEncodedName}` e apre lo share
   sheet di sistema (`Intent.ACTION_SEND`, tipo testo) così l'utente può
   inviarlo con qualunque app installata.
3. Gestire l'apertura del link in arrivo:
   - Parsing dei parametri `car` e `name` dall'Intent
   - Dialog di conferma "Vuoi aggiungere l'auto '{name}'?"
   - Se confermato: verifica che il documento `car` esista davvero su
     Firestore (evita di aggiungere ID inventati/rotti), poi aggiunge a
     `knownCars` locale e seleziona quell'auto come attiva
   - Se il `carId` non esiste su Firestore, mostrare errore chiaro
4. Gestire il caso in cui l'auto sia già presente in `knownCars` (non
   duplicare, mostrare "Auto già presente").

## Criteri di accettazione

- [ ] Link generato correttamente e condivisibile tramite share sheet
- [ ] Apertura del link su un secondo dispositivo/installazione aggiunge
      correttamente l'auto condivisa
- [ ] Da quel momento entrambi i dispositivi leggono/scrivono sullo stesso
      documento Firestore (verificabile salvando da un device e vedendo
      l'aggiornamento sull'altro)
- [ ] Gestione errori (ID inesistente, auto già presente)
- [ ] Merge su `main`, branch `step/08-widget` creato
- [ ] `STATUS.md` aggiornato
