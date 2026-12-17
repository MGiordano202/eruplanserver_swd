# Sicurezza e qualità del codice

Controlli del Lab 8: GitGuardian (segreti), Snyk (dipendenze vulnerabili) e SonarQube Cloud (qualità). Si aggiungono a CodeQL e Dependabot ([security.md](security.md)).

## 1. Integrazione degli strumenti

In `ci.yml`, su push e pull request verso `main`:

| Strumento | Dove | Fallisce se |
| :--- | :--- | :--- |
| GitGuardian (`ggshield`) | job `Security - GitGuardian`, analizza i commit del push o della PR | trova un segreto |
| Snyk | job `Security - Snyk`, `snyk test` sulle dipendenze Maven dirette e transitive | vulnerabilità High o Critical |
| SonarQube Cloud | step finale del job `test`, `sonar-maven-plugin` | Quality Gate su sonarcloud.io |

- **GitGuardian:** l'action della guida (`ggshield/action@v1`) non esiste più; usiamo `ggshield/actions/secret` v1.57.0.
- **Snyk:** immagine `maven-3-jdk-21`, come il progetto. Il repository è importato anche nella dashboard di Snyk; il suo check sulle PR è disattivato perché ripeteva il job con soglia più bassa (anche Medium).
- **Sonar:** il plugin Maven riusa classi e report JaCoCo di `verify`, senza compilare né testare una seconda volta. Chiavi in `pom.xml`, token nel secret `SONARQUBE_TOKEN`; l'*Automatic Analysis* è disattivata perché non convive con l'analisi da CI.
- Senza il secret, ogni controllo viene saltato con un warning.

## 2. Risultati di sicurezza

Prima analisi: 17 dicembre 2026.

**GitGuardian:** nessun segreto nei commit analizzati.

**Snyk:** 117 vulnerabilità (29 Critical, 88 High), quasi tutte nelle dipendenze portate da Spring Boot 3.2.5: Tomcat embed (28), Netty, Spring Web/MVC, Jackson, Thymeleaf. Dependabot non le vedeva: segnalava solo le dipendenze fissate a mano. La 3.5, ultima linea 3.x, non riceve patch pubbliche da giugno 2026: abbiamo quindi rimosso 7 dipendenze mai usate (fra cui Thymeleaf e nekohtml, che portava xerces 2.11), portato firebase-admin a 9.12.0 e aggiornato a **Spring Boot 4.1.3** (Spring 7, Hibernate 7, Tomcat 11, Jackson 3 con `use-jackson2-defaults` per non cambiare il JSON dell'app). 424 test e PIT invariati.

Dopo l'aggiornamento Snyk segnalava **5 vulnerabilità High**. Due venivano da Cloud Storage, modulo di Firebase non usato (`jackson-databind` 2, `conscrypt`): escluso. Le altre 3 avevano già una versione corretta, non ancora adottata da Spring Boot 4.1.3 o da firebase-admin: la fissiamo nel `pom.xml` (`jackson-databind` 3.1.10, `jaxb-core` 4.0.10, `guava` 33.7.2-jre), senza eccezioni nella policy di Snyk. Test e copertura invariati.

**SonarQube Cloud:** 23 vulnerabilità e 2 bug, corretti così:

| Rilievo | Correzione |
| :--- | :--- |
| Log Injection (5) | `login` e `registra` scrivevano nel log tutto il body, **password in chiaro comprese**: ora solo l'endpoint. Il body del piano diventa la sua lunghezza; il CF invitato è ripulito da CR/LF |
| Entity JPA come `@RequestBody` (3, Critical) | `MembroRequest`, `AppoggioRequest`, `ResidenzaRequest` senza `id` e nucleo. Prima un `id` nel JSON faceva **sovrascrivere a `save()` l'appoggio di un altro nucleo**; due test web lo verificano |
| `printStackTrace`/`System.out` (2) | `logger.error` |
| Action non fissate a uno SHA (10) | SHA completo (tag in commento), aggiornati da Dependabot (`github-actions`) |
| `checks: write` a livello di workflow | spostato sul job `test` |
| Codice da fork in `docker-build.yml` | build solo dopo un `push` su `main` di questo repository |
| Asserzioni nei test (2 bug) | `assertTrue`/`assertFalse` su `equals` |
| Password hard-coded in `Validator` | falso positivo: è `PASSWORD_REGEX` |

## 3. Metriche di qualità (SonarQube Cloud)

| Metrica | Prima analisi | Dopo le correzioni |
| :--- | :--- | :--- |
| Quality Gate | Red (Security Rating sul nuovo codice) | _prossima analisi_ |
| Vulnerabilità / Bug | 23 (E) / 2 (D) | 1 falso positivo / 0 attesi |
| Code smell | 18 (A, ~1,5 h) | 0 attesi |
| Copertura | 96,4% | 97,0% (JaCoCo) |
| Duplicazioni / Hotspot | 0,0% / 0 | — |

I 18 code smell erano iniezioni su campo (`@Autowired`): ora campi `final` e costruttore (`@RequiredArgsConstructor`). Dopo le modifiche: 424 test verdi, PIT 95% (681/715).

## 4. Lezioni apprese

- **I rilievi "Minor" possono nascondere i più gravi:** una Log Injection era in realtà una fuga di password, un "usa un DTO" una sovrascrittura di dati altrui.
- **Strumenti diversi vedono cose diverse:** Dependabot 9 avvisi, Snyk 117; Sonar trova anche problemi nei workflow.
- **Ridurre e aggiornare prima di accettare:** togliendo dipendenze inutili le vulnerabilità sono scese da 117 a 5; le ultime sembravano senza correzione, ma bastava fissare a mano la versione corretta, non ancora adottata dal framework.
- **Le guide invecchiano come le dipendenze:** anche le action vanno fissate e aggiornate.
- **Riusare la build:** Sonar dopo `verify` mostra la copertura della build verificata, senza costi in più.
