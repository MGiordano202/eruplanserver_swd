# Sicurezza del codice

A ogni pull request il progetto cerca vulnerabilità con le funzioni integrate in GitHub (*shift left*): CodeQL, secret scanning e Dependabot.

## Code scanning (CodeQL)

`.github/workflows/codeql-analysis.yml` usa il setup *advanced* (il *default setup* è disattivato: le due configurazioni non possono convivere).

- **Linguaggio:** `java`, con `build-mode: manual`: CodeQL osserva la build `./mvnw clean compile` su JDK 21.
- **Query:** suite `security-and-quality` (sicurezza e qualità del codice).
- **Quality gate:** uno step legge il SARIF prodotto e fa fallire il job se c'è almeno un risultato con *security severity* ≥ 7.0 (High o Critical).

## Secret scanning

Secret scanning e **push protection** sono attivi: un push che contiene un segreto riconosciuto viene bloccato prima di arrivare su GitHub. Non sono stati definiti pattern personalizzati. Le password del database e le credenziali Firebase sono già fuori dal repository: Docker Compose le legge da file in `secrets/`, esclusi da `.gitignore` ([Docker.md](Docker.md)).

## Dependabot

- **Alert e security update** attivi: Dependabot apre una PR per ogni dipendenza vulnerabile.
- **Version update** (`.github/dependabot.yml`): ecosistema `maven`, controllo giornaliero, al massimo 10 PR aperte, messaggi di commit con prefisso `deps:`.
- **Revisori:** l'opzione `reviewers` non è più supportata da Dependabot; i revisori delle PR che toccano `pom.xml` sono definiti in `.github/CODEOWNERS`.

## Integrazione nella CI

In `ci.yml` i controlli di sicurezza partono solo dopo che i test sono passati (`needs: test`):

| Job | Cosa fa | Fallisce se |
| :--- | :--- | :--- |
| `Security - CodeQL` | richiama `codeql-analysis.yml` (workflow riusabile, così CodeQL gira una volta sola) | avvisi CodeQL High/Critical |
| `Security - Dependabot alerts` | legge gli alert aperti tramite API | alert Dependabot High/Critical aperti |

Con il Lab 8 si aggiungono GitGuardian, Snyk e SonarQube Cloud: vedi [Security_and_Quality.md](Security_and_Quality.md).

Il token automatico `GITHUB_TOKEN` non può leggere gli alert Dependabot: il job usa il secret `DEPENDABOT_ALERTS_TOKEN` (token con permesso *Dependabot alerts: read*). Se il secret manca, il job lo segnala con un warning e il controllo si fa a mano dalla scheda *Security*.

## Policy di sicurezza

- **Priorità:** High e Critical bloccano il merge e vanno corretti subito; Medium e Low vanno valutati entro lo sprint: si correggono oppure si chiudono con una motivazione scritta (*Dismiss*), riportata qui.
- **PR di Dependabot:** si uniscono solo con la CI verde (test, JaCoCo, PITest, controlli di sicurezza) e dopo la revisione dei CODEOWNERS.
- **Segreti:** mai nel codice né nei file di configurazione versionati, ma solo in GitHub Secrets o nei file di Docker secrets. Un segreto finito in un commit si considera compromesso: va ruotato (generato di nuovo) e poi rimosso dal codice, perché resta nella cronologia di git.

## Risultati e metriche

Prima analisi: 4 dicembre 2026.

| Strumento | Avvisi trovati | Esito |
| :--- | :--- | :--- |
| CodeQL | 8 Medium, 0 High/Critical | 8 chiusi come *won't fix* |
| Secret scanning | 0 | — |
| Dependabot | 9: 3 High, 2 Moderate, 4 Low | 3 High corretti, 6 accettati |

**Dependabot.** Gli avvisi venivano da tre dipendenze fissate a mano nel `pom.xml`: `mssql-jdbc` 12.6.0 e `logback-classic`/`logback-core` 1.4.11.

- La PR proposta per `logback-core` (1.5.34) è incompatibile con Spring Boot 3.2.5: `LoggerContext.getConfigurationLock()` cambia firma da logback 1.5.7, e 88 test su 422 fallivano all'avvio del contesto Spring.
- Inoltre le PR di Dependabot portavano `logback-classic` e `logback-core` a versioni diverse.
- Abbiamo quindi aggiornato `mssql-jdbc` a 12.6.5 e logback a 1.4.14, l'ultima versione compatibile, che corregge i 3 avvisi High. Tutti i 422 test passano. **Tempo di correzione: circa 25 minuti** dalla segnalazione al commit sul branch (la chiusura degli avvisi avviene al merge su `main`).
- I 6 avvisi Moderate/Low restanti si correggono solo in logback 1.5.x, quindi richiedono l'aggiornamento a Spring Boot ≥ 3.3. Sono sfruttabili solo se l'attaccante controlla la configurazione di logback o se si usano i componenti che ricevono log via rete (*receiver*): il progetto non ha file di configurazione di logback né receiver, quindi il rischio è stato accettato fino all'aggiornamento di Spring Boot, poi fatto con il Lab 8 (Spring Boot 4.1.3, logback 1.5.38: vedi [Security_and_Quality.md](Security_and_Quality.md)).

**CodeQL.** Gli 8 avvisi sono della regola *Information exposure through an error message*, in `GNFControl`: i blocchi `catch (Exception e)` restituiscono `e.getMessage()` al client. I messaggi sono quelli di dominio lanciati dal service (es. "Utente da invitare non trovato."). Sono pensati per l'app e verificati dai test. Gli avvisi sono stati chiusi come *won't fix*.

Rischio residuo: anche un errore imprevisto (database, `NullPointerException`) restituirebbe il suo messaggio. La correzione prevista è separare le eccezioni di dominio da quelle impreviste e rispondere a queste con un messaggio generico e stato 500.
