# STATUS — WhereIsMyCar?

> Questo file è la "memoria" del progetto tra una sessione e l'altra del coding agent.
> Va aggiornato **alla fine di ogni step completato**, prima di chiudere la sessione.
> Il coding agent deve leggere questo file per primo, prima di leggere qualunque step in `steps/`.

---

## 1. Cos'è questo progetto

App Android nativa (Kotlin + Jetpack Compose) chiamata **WhereIsMyCar?**.
Unica funzionalità: salvare/recuperare l'ultima posizione GPS di dove è stata
parcheggiata un'auto. Tre modi per registrarla: dall'app, da un widget in
home screen, tramite tag NFC in auto. Supporta più auto e condivisione
dell'accesso tra utenti diversi tramite link, senza login.

Dettagli completi delle decisioni architetturali: vedi `steps/00-overview-and-conventions.md`.

---

## 2. Stato attuale

- **Step corrente:** `02-android-skeleton`
- **Ultimo step completato:** `01-git-setup`
- **Branch attivo:** `step/02-android-skeleton`
- **Data ultimo aggiornamento:** 2026-09-25

---

## 3. Convenzioni fisse del progetto

- Package name: `com.riccardoconverso.whereismycar`
- minSdk: 26 (Android 8.0) — vedi step 02 per conferma/modifica
- Stack: Kotlin, Jetpack Compose, Firestore (Firebase, piano gratuito Spark)
- Nessuna autenticazione utente: la "sicurezza" è basata sulla non-enumerabilità
  degli ID auto (UUID casuali). Questo è un compromesso accettato esplicitamente
  dall'utente per l'MVP — NON aggiungere login/auth se non richiesto in uno step futuro.
- Un branch Git per ogni step (`step/01-git-setup`, `step/02-android-skeleton`, ...),
  mergiato su `main` solo a step completato e verificato.
- Ogni step ha criteri di accettazione: non passare allo step successivo finché
  non sono tutti soddisfatti.

---

## 4. Decisioni prese (log, non modificare a ritroso — solo aggiungere)

| Data | Decisione |
|------|-----------|
| — | Backend: Firebase Firestore (free tier), no login, ultima posizione soltanto |
| — | Widget: activity trasparente in stile dialog, non widget interattivo complesso |
| — | NFC: URI scheme custom intercettato da intent-filter, nessuna logica sul tag |
| — | Sharing: link con ID auto (UUID) + nome, salvato in locale su chi lo apre |
| 2026-09-25 | Documentazione (`STATUS.md`, `steps/`) tenuta in radice del repo, non in `docs/`: soddisfa il criterio "posizione equivalente" dello step 01 e mantiene i riferimenti `steps/...` già usati nei documenti |
| 2026-09-25 | `google-services.json` ignorato da Git; aggiunto `google-services.json.example` con struttura fittizia come modello |
| 2026-09-25 | Bootstrap del repo eseguito direttamente su `main` (lo step 01 *è* la creazione di `main`); i successivi step useranno branch `step/NN-nome` |

---

## 5. Problemi aperti / cose da decidere durante lo sviluppo

- Il repository GitHub **privato** e il remote `origin` non sono ancora stati
  creati/pushdati: richiede le credenziali GitHub dell'utente. Da fare prima o
  durante lo step 02 (il repo locale è pronto).
- `minSdk 26` e `target/compileSdk` vanno confermati nello step 02 in base
  all'ultima versione stabile di Android Studio/Gradle disponibile.

---

## 6. Prossima azione consigliata

Iniziare da `steps/00-overview-and-conventions.md`, poi `steps/01-git-setup.md`.

---

## Istruzioni per il coding agent su come aggiornare questo file

Ad ogni step completato, aggiorna:
1. La sezione **2. Stato attuale** (step corrente, ultimo completato, branch, data)
2. La tabella **4. Decisioni prese** se durante lo step hai dovuto fare scelte
   implementative non coperte dal documento di step (es. nome di una funzione
   chiave, struttura di una classe condivisa tra più step)
3. La sezione **5. Problemi aperti** con qualunque cosa rimandata o da rivedere
4. NON riscrivere la cronologia esistente, solo aggiungere

Non uscire dallo scope dello step corrente. Se durante l'implementazione scopri
che uno step successivo va rivisto per via di una scelta fatta ora, scrivilo in
"Problemi aperti" invece di modificare direttamente il file dello step futuro.
