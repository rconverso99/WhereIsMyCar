# Step 03 — Setup Firebase/Firestore

## Obiettivo
Collegare il progetto Android a Firebase e predisporre Firestore con le regole
di sicurezza descritte nello step 00, senza ancora implementare la logica di
salvataggio della posizione (quella è lo step 04).

## Compiti

1. Documentare in `README.md` (sezione "Setup" da completare) i passaggi
   **manuali** che l'utente (Riccardo) deve fare sulla console Firebase,
   perché il coding agent non ha accesso al browser:
   - Creare progetto Firebase (piano Spark/gratuito)
   - Abilitare Firestore in modalità "Native mode"
   - Registrare l'app Android con package `com.riccardoconverso.whereismycar`
   - Scaricare `google-services.json` e posizionarlo in `app/`
2. Aggiungere le dipendenze Gradle necessarie (Firebase BoM, Firestore KTX,
   plugin `com.google.gms.google-services`).
3. Creare le **Firestore Security Rules** secondo le regole dello step 00:
   - `get` e `update` (solo sui campi ammessi) permessi a chiunque conosca
     l'ID documento
   - `list` sulla collezione `cars` negato
   - `delete` negato
   - `create` permesso solo con i campi `name`, `lastPosition`, `createdAt`
   Salvarle in un file `firestore.rules` in radice, da incollare manualmente
   nella console (documentare questo passaggio nel README).
4. Creare una classe `FirestoreCarRepository` (o nome equivalente) in
   `data/` con solo lo scheletro dei metodi che serviranno negli step
   successivi (`createCar`, `updateLastPosition`, `getCar`, senza
   implementazione ancora, o con implementazione minima già funzionante se
   l'agente preferisce fare tutto in questo step — a discrezione).
5. Verificare che l'app compili con le nuove dipendenze (non serve ancora
   testare una scrittura reale su Firestore, salvo che l'agente voglia
   already verificare la connessione con un test manuale/log).

## Criteri di accettazione

- [ ] `google-services.json.example` presente, `google-services.json` reale
      ignorato da Git
- [ ] Dipendenze Firebase/Firestore aggiunte e progetto compila
- [ ] `firestore.rules` presente in repo, coerente con le regole descritte
- [ ] README aggiornato con istruzioni setup Firebase per l'utente
- [ ] Scheletro `FirestoreCarRepository` presente
- [ ] Merge su `main`, branch `step/04-core-feature` creato
- [ ] `STATUS.md` aggiornato (incluso: ricordare a Riccardo che deve fare
      i passaggi manuali sulla console prima di procedere)
