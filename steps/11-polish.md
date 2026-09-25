# Step 11 — Rifinitura e hardening

## Obiettivo
Ripulire l'app dopo che tutte le funzionalità core sono implementate:
gestione errori robusta, UI coerente, README completo.

## Compiti

1. Rivedere tutti i punti in cui è stato annotato "TODO"/"a discrezione" negli
   step precedenti e chiuderli o documentarli esplicitamente.
2. Gestione errori di rete uniforme (Firestore offline/irraggiungibile):
   messaggi chiari invece di crash o stati bloccati.
3. Icona app e nome visualizzato definitivi ("WhereIsMyCar?").
4. Piccola passata di design coerente (colori, spaziature) sulle schermate
   principali — non serve un design system elaborato, solo coerenza visiva.
5. `README.md` finale con:
   - Descrizione del progetto
   - Istruzioni di build/setup complete (incluso setup Firebase step-by-step)
   - Come associare un tag NFC
   - Come condividere un'auto
   - Limiti noti (nessun login reale, nessun fallback web per i link di
     condivisione, sicurezza basata su ID non enumerabili)
6. Verifica finale di tutti e tre gli entry point (app, widget, NFC) su un
   dispositivo reale, per ognuna delle auto configurate.

## Criteri di accettazione

- [ ] Nessun crash noto nei flussi principali
- [ ] README completo e sufficiente per un utente nuovo che clona il repo
- [ ] Tutti e tre gli entry point testati e funzionanti end-to-end
- [ ] Merge finale su `main`
- [ ] `STATUS.md` aggiornato con "MVP completo"
