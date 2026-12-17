# Sicurezza e qualità del codice

Questo documento descrive i controlli aggiunti con il Lab 8: GitGuardian (segreti nel codice), Snyk (vulnerabilità delle dipendenze) e SonarQube Cloud (qualità del codice). Completano CodeQL, secret scanning e Dependabot descritti in [security.md](security.md).

## 1. Integrazione degli strumenti

Tutti i controlli sono in `.github/workflows/ci.yml` e partono su push e pull request verso `main`.

| Strumento | Dove | Cosa fa | Fallisce se |
| :--- | :--- | :--- | :--- |
| GitGuardian (`ggshield`) | job `Security - GitGuardian` | analizza i commit del push o della PR (`fetch-depth: 0`) | trova un segreto |
| Snyk | job `Security - Snyk` | `snyk test` sull'albero delle dipendenze Maven (dirette e transitive), immagine con JDK 21 | vulnerabilità High o Critical (`--severity-threshold=high`) |
| SonarQube Cloud | step finale del job `test` | analisi con `sonar-maven-plugin` | — (esito del Quality Gate su sonarcloud.io) |

Scelte rispetto alla guida del lab:

- **GitGuardian:** il riferimento `GitGuardian/ggshield/action@v1` non esiste più: l'action si trova in `actions/secret` e non ha un tag `v1` mobile. Usiamo `GitGuardian/ggshield/actions/secret@v1.57.0`, con le variabili `GITHUB_PUSH_BEFORE_SHA`, `GITHUB_PULL_BASE_SHA` ecc. che indicano a ggshield quali commit analizzare.
- **Snyk:** `snyk/actions/maven-3-jdk-21` invece di `maven`, perché il progetto usa Java 21.
- **SonarQube Cloud:** per un progetto Java lo scanner generico deve ricevere le classi compilate; il plugin Maven le trova da solo. Lo step gira nel job `test` dopo `./mvnw verify` e riusa classi e report JaCoCo (`target/site/jacoco/jacoco.xml`): niente seconda compilazione né seconda esecuzione dei test. `sonar.organization`, `sonar.projectKey` e il percorso del report sono nel `pom.xml`; la versione del plugin è fissata in `pluginManagement`. Il checkout del job `test` usa `fetch-depth: 0`, necessario a Sonar per distinguere il codice nuovo.
- **Secret mancanti:** come per `DEPENDABOT_ALERTS_TOKEN`, se `GITGUARDIAN_API_KEY`, `SNYK_TOKEN` o `SONARQUBE_TOKEN` non sono configurati il controllo viene saltato con un warning invece di far fallire la CI. I secret si aggiungono in *Settings > Secrets and variables > Actions*; nel repository personale può farlo solo il proprietario.
- Su SonarQube Cloud va disattivata la *Automatic Analysis*: non può convivere con l'analisi dalla CI.

## 2. Risultati di sicurezza

<!-- DA COMPLETARE dopo il primo run con i secret configurati -->

| Strumento | Avvisi trovati | Esito |
| :--- | :--- | :--- |
| GitGuardian | _da compilare_ | _da compilare_ |
| Snyk | _da compilare_ | _da compilare_ |

Punti da verificare al primo run:

- **Snyk** analizza anche le dipendenze transitive di Spring Boot 3.2.5 (Tomcat, Spring Web). È probabile che segnali vulnerabilità corrette solo in versioni più recenti, da affrontare con l'aggiornamento di Spring Boot già pianificato in [security.md](security.md) per logback.
- **GitGuardian** potrebbe segnalare le password di prova scritte nei test (es. `"Password1"`). Se sono falsi positivi, si escludono con un file `.gitguardian.yaml` motivando la scelta qui.

## 3. Metriche di qualità (SonarQube Cloud)

<!-- DA COMPLETARE con i valori della dashboard sonarcloud.io -->

| Metrica | Prima analisi | Dopo le correzioni |
| :--- | :--- | :--- |
| Quality Gate | _da compilare_ | |
| Bug / Reliability | _da compilare_ | |
| Vulnerabilità / Security hotspot | _da compilare_ | |
| Code smell / Maintainability | _da compilare_ | |
| Copertura | _da compilare_ (JaCoCo: 97,4% linee) | |
| Duplicazioni | _da compilare_ | |

## 4. Lezioni apprese

- **Le guide invecchiano come le dipendenze.** L'action GitGuardian indicata dal lab non esiste più: anche gli strumenti di sicurezza vanno fissati a versioni precise e aggiornati.
- **Strumenti diversi vedono cose diverse.** Dependabot (Lab 7) aveva segnalato solo le dipendenze fissate a mano nel `pom.xml`; Snyk analizza tutto l'albero transitivo. CodeQL e Sonar si sovrappongono sulla sicurezza, ma Sonar aggiunge manutenibilità e duplicazioni.
- **Riusare la build.** Far girare Sonar dopo `verify` nello stesso job evita di compilare ed eseguire i test due volte e garantisce che la copertura mostrata sia quella della build verificata.
- **Un controllo senza credenziali non deve rompere la pipeline.** Saltare con un warning quando manca un secret mantiene la CI utilizzabile da fork e collaboratori, ma rende necessario verificare che i secret siano davvero configurati sul repository principale.
