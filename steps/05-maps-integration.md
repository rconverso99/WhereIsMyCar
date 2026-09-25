# Step 05 — Visualizzazione posizione e apertura Google Maps

## Obiettivo
Poter vedere dove è stata salvata l'ultima posizione e aprire Google Maps con
un tap per raggiungerla.

## Compiti

1. Nella schermata principale, mostrare sotto al bottone la posizione salvata
   correntemente (letta da Firestore, con listener in tempo reale o singola
   query — a scelta dell'agente, ma preferire un listener `addSnapshotListener`
   così l'UI si aggiorna da sola se la posizione cambia da un altro
   dispositivo/entry point):
   - Timestamp formattato ("Parcheggiata alle 14:32")
   - Eventualmente indirizzo leggibile (reverse geocoding con
     `android.location.Geocoder`) — opzionale, se semplice da aggiungere,
     altrimenti solo lat/lng grezze
2. Bottone/card cliccabile "Portami qui" che apre Google Maps con un Intent
   verso l'URI `geo:{lat},{lng}?q={lat},{lng}(Auto)`, con fallback a
   `https://maps.google.com/?q={lat},{lng}` se nessuna app gestisce lo
   schema `geo:`.
3. Gestire il caso "nessuna posizione salvata ancora" (mostrare stato vuoto,
   non crash).

## Criteri di accettazione

- [ ] Posizione corrente mostrata in UI, aggiornata automaticamente se cambia
- [ ] Tap apre Google Maps (o browser come fallback) sulla posizione corretta
- [ ] Stato vuoto gestito correttamente al primo avvio
- [ ] Merge su `main`, branch `step/06-multi-car` creato
- [ ] `STATUS.md` aggiornato
