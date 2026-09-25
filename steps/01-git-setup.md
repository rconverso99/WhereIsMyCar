# Step 01 — Setup Git e repository

## Obiettivo
Preparare la struttura del repository prima di scrivere qualunque riga di
codice Android.

## Compiti

1. Inizializzare il repository Git (se non già presente).
2. Creare `.gitignore` per progetti Android/Kotlin/Gradle (build/, .idea/,
   local.properties, *.iml, .gradle/, /captures, google-services.json —
   **deve** essere ignorato perché contiene chiavi di progetto Firebase;
   fornire invece un `google-services.json.example` con struttura fittizia).
3. Creare `README.md` alla radice con:
   - Nome progetto "WhereIsMyCar?"
   - Descrizione breve (2-3 righe) presa da `steps/00-overview-and-conventions.md`
   - Sezione "Setup" (verrà completata negli step successivi man mano che
     serviranno istruzioni, es. come ottenere google-services.json)
   - Sezione "Stato del progetto" che rimanda a `STATUS.md`
4. Copiare in radice del repo la cartella di documentazione fornita
   (`STATUS.md` e `steps/`) così che restino versionate insieme al codice.
5. Creare branch `main` (se non esiste) e primo commit con questi soli file
   (nessun codice Android ancora).
6. Creare il branch `step/02-android-skeleton` da `main`, pronto per lo step
   successivo.

## Criteri di accettazione

- [ ] Repository Git inizializzato con almeno un commit su `main`
- [ ] `.gitignore` presente e corretto per Android/Kotlin
- [ ] `README.md` presente con le sezioni indicate
- [ ] Cartella `docs/steps/` e `docs/STATUS.md` (o posizione equivalente
      concordata) presenti e committati
- [ ] Branch `step/02-android-skeleton` creato e pronto
- [ ] `STATUS.md` aggiornato: step corrente → `02-android-skeleton`,
      ultimo completato → `01-git-setup`
