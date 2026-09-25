# Step 09 — Scrittura tag NFC (associazione auto ↔ tag)

## Obiettivo
Permettere di "programmare" un tag NFC fisico (comprato a parte da Riccardo,
tipo NTAG213/215, riscrivibile) in modo che d'ora in poi appoggiare il telefono
su quel tag registri automaticamente la posizione per un'auto specifica.

## Compiti

1. Nella schermata "Gestisci auto" (o dettaglio singola auto), aggiungere
   bottone "Associa tag NFC".
2. Flusso di scrittura:
   - Verificare che il dispositivo supporti NFC (`NfcAdapter.getDefaultAdapter`);
     se assente, mostrare messaggio chiaro e disabilitare l'opzione
   - Mostrare schermata "Avvicina un tag NFC vuoto o riscrivibile al telefono"
   - Usare `NfcAdapter.enableReaderMode` (o dispatch classico con
     `enableForegroundDispatch`, a scelta dell'agente) per intercettare il
     tag appena avvicinato
   - Scrivere un record NDEF di tipo URI con contenuto
     `whereismycar://park?car={carId}` (usare `NdefRecord.createUri`)
   - Confermare la scrittura riuscita con Toast/feedback visivo, poi
     tornare alla schermata precedente
   - Gestire errori: tag non scrivibile, tag rimosso troppo presto, tag
     già formattato con altro contenuto (sovrascrivere comunque, l'utente
     ha scelto esplicitamente di associare quel tag)

## Criteri di accettazione

- [ ] Rilevamento assenza NFC gestito senza crash
- [ ] Scrittura di un tag reale funzionante (verificabile leggendo poi il
      tag con qualunque app NFC reader, o con lo step 10 di questo stesso
      progetto)
- [ ] Feedback chiaro di successo/errore durante la scrittura
- [ ] Merge su `main`, branch `step/10-nfc-read` creato
- [ ] `STATUS.md` aggiornato
