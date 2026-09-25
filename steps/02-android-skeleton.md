# Step 02 — Scheletro progetto Android

## Obiettivo
Avere un progetto Android Studio che compila e si avvia, senza ancora nessuna
funzionalità reale (solo una schermata vuota "WhereIsMyCar?").

## Compiti

1. Creare progetto Android con:
   - Package `com.riccardoconverso.whereismycar`
   - Kotlin + Jetpack Compose
   - minSdk 26, targetSdk/compileSdk = ultimo stabile disponibile
2. Struttura moduli: singolo modulo `app` (nessun multi-modulo, non serve
   per un progetto di questa dimensione).
3. Organizzazione pacchetti interna suggerita (l'agente può adattarla se ha
   senso, annotando la scelta in STATUS.md):
   ```
   com.riccardoconverso.whereismycar/
     data/          // repository Firestore, modelli dati, local prefs
     ui/
       screens/     // schermate Compose (home, condivisione, ecc.)
       theme/       // Material theme
     widget/         // (popolato allo step 08)
     nfc/            // (popolato allo step 09-10)
   ```
4. Schermata iniziale Compose: solo `Text("WhereIsMyCar?")` centrato, tema
   Material 3 di base (colori a scelta dell'agente, non è un requisito di
   design in questo step).
5. Verificare che il progetto compili e sia eseguibile su emulatore/dispositivo.

## Criteri di accettazione

- [ ] Progetto Android Studio valido, apre senza errori
- [ ] Build Gradle va a buon fine (`./gradlew assembleDebug`)
- [ ] App installabile e avviabile, mostra la schermata placeholder
- [ ] Struttura pacchetti come da indicazione (o variante motivata)
- [ ] Merge su `main`, branch `step/03-firebase-setup` creato
- [ ] `STATUS.md` aggiornato
