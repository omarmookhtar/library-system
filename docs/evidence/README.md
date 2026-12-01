# Evidence from the local end-to-end run

This folder holds what was captured while running the whole system on one machine
(PostgreSQL 16, Eureka, the gateway and the four services, all built with `mvn package`):

| File | What it shows |
|---|---|
| `eureka-registry.txt` | the five services registered and UP in Eureka (gateway on 8085) |
| `eureka-apps.json` | the raw Eureka response |
| `aspect-log-sample.txt` | real `@Around` timing lines and `@AfterReturning` audit lines from borrowing-service |

The end-to-end script that produced these checks is `verify/flow.py` in the repository root:
34 checks through the gateway (login, catalog, BR-1..BR-9, the fine of 5 EGP per late day, paying a fine,
the reports and the gateway security rules). All 34 passed after the gateway filter fix described in the report.
