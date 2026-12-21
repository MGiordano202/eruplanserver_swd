# Sicurezza del codice

A ogni pull request il progetto cerca vulnerabilità con le funzioni integrate in GitHub (*shift left*): CodeQL, secret scanning e Dependabot. Il Lab 8 aggiunge GitGuardian, Snyk e SonarQube Cloud ([Security_and_Quality.md](Security_and_Quality.md)).

## Code scanning (CodeQL)

`.github/workflows/codeql-analysis.yml` usa il setup *advanced*; il *default setup* è disattivato, perché le due configurazioni non possono convivere.

- **Analisi:** linguaggio `java`, `build-mode: manual` (CodeQL osserva `./mvnw clean compile` su JDK 21), suite `security-and-quality`.
- **Quality gate:** uno step legge il SARIF e fa fallire il job se un risultato ha *security severity* ≥ 7.0 (High o Critical).

## Secret scanning

Secret scanning e **push protection** sono attivi: un push con un segreto riconosciuto viene bloccato prima di arrivare su GitHub. Le password del database e le credenziali Firebase restano fuori dal repository: Docker Compose le legge da `secrets/`, escluso da `.gitignore` ([Docker.md](Docker.md)).

## Dependabot

- **Alert e security update** attivi.
- **Version update** (`.github/dependabot.yml`): `maven` ogni giorno (prefisso `deps:`, al massimo 10 PR) e `github-actions` ogni settimana (prefisso `ci:`), che aggiorna le action fissate a uno SHA. La repo è un fork, quindi gli aggiornamenti di versione sono stati attivati a mano nelle impostazioni.
- **Revisori:** l'opzione `reviewers` non esiste più; i tre revisori delle modifiche a `pom.xml` sono in `.github/CODEOWNERS`.

## Integrazione nella CI

In `ci.yml` i controlli di sicurezza partono dopo i test (`needs: test`), come workflow riusabili:

| Job | Workflow | Fallisce se |
| :--- | :--- | :--- |
| `Security - CodeQL` | `codeql-analysis.yml` | avvisi CodeQL High/Critical |
| `Security - Dependabot alerts` | `dependabot-alerts.yml` (avviabile anche a mano) | alert Dependabot High/Critical aperti |

`GITHUB_TOKEN` non può leggere gli alert Dependabot: il job usa il secret `DEPENDABOT_ALERTS_TOKEN` (permesso *Dependabot alerts: read*). Le PR di Dependabot non ricevono i secret: lì il job salta il controllo con un warning.

Una **ruleset** su `main` vieta i push diretti e rende obbligatori 6 check (test, PITest, CodeQL, Dependabot alerts, GitGuardian, Snyk): senza CI verde il merge è bloccato.

## Policy di sicurezza

- **Priorità:** High e Critical bloccano il merge e si correggono subito; Medium, Low e note si correggono oppure si chiudono con *Dismiss* e una motivazione, riportata qui.
- **PR di Dependabot:** si uniscono una alla volta, con la CI verde e dopo la revisione dei CODEOWNERS.
- **Segreti:** solo in GitHub Secrets o nei file di Docker secrets. Un segreto finito in un commit è compromesso: va ruotato e poi rimosso, perché resta nella cronologia di git.

## Risultati e metriche

| Strumento | Avvisi | Esito | Tempo di risoluzione |
| :--- | :--- | :--- | :--- |
| Dependabot | 9: 3 High, 2 Moderate, 4 Low | tutti corretti, chiusi al merge su `main` il 17/12 | correzione dei High pronta in 25 min; 13 giorni fino al merge |
| CodeQL | 8 Medium | chiusi come *won't fix* | stesso giorno (4/12) |
| CodeQL | 13 note di qualità | 6 corretti, 7 chiusi | 4 giorni (17/12 → 21/12) |
| Secret scanning | 0 | — | — |

**Dependabot.** Gli avvisi venivano da `mssql-jdbc` 12.6.0 e logback 1.4.11, fissati a mano nel `pom.xml`. Le PR di Dependabot portavano `logback-core` a 1.5.34, incompatibile con Spring Boot 3.2.5: 88 test su 422 fallivano. Per questo abbiamo scelto `mssql-jdbc` 12.6.5 e logback 1.4.14, che correggono i 3 High. I 6 Moderate/Low richiedevano logback 1.5, cioè Spring Boot ≥ 3.3. Senza configurazione di logback né *receiver* erano poco sfruttabili: il rischio è stato accettato fino al passaggio a Spring Boot 4.1.3 (Lab 8).

**CodeQL, 8 Medium** (*Information exposure through an error message*, `GNFControl`). I `catch (Exception e)` restituiscono `e.getMessage()`: sono messaggi di dominio del service, pensati per l'app e verificati dai test. Rischio residuo: anche un errore imprevisto restituirebbe il suo messaggio. La correzione prevista è separare le eccezioni di dominio da quelle impreviste, con messaggio generico e stato 500.

**CodeQL, 13 note.** Sono comparse con la suite `security-and-quality` al merge su `main`.
- **Corrette:** 5 `@Override` mancanti in `GNFServiceImpl` e il parametro inutilizzato `request` in `URControl.registra`.
- **Chiuse come *won't fix*:** 7 `call-to-object-tostring`, segnalate su `@Builder` delle entity. È il `toString()` del builder generato da Lombok, mai chiamato. Aggiungere `@ToString` a entity JPA con relazioni bidirezionali causerebbe ricorsione e caricamenti lazy.
