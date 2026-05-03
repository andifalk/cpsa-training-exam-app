# CPSA-F Training Exam App

Dieses repository beinhaltet eine interaktive Trainings-Webanwendung für die iSAQB CPSA-F Beispielprüfung mit folgenden Features:
- Separate Teilnehmer-Sessions zur Beantwortung der Prüfungsfragen und Rückmeldung über die korrekten Antworten
- Trainer-Cockpit zur Steuerung der aktuellen Prüfungsfrage, Auswertungen aller Antworten der Teilnehmer und Offenlegung der richtigen Antwort(en)
- Technisch besteht die Anwendung aus einem Angular Frontend und einem Spring Boot Kotlin Backend, beide kommunizieren über eine REST API und WebSocket-Events

## Projektstruktur

```text
backend/   Spring Boot 4.0.6, Kotlin 2.3.20, Maven, Spring Security, WebSocket/STOMP
frontend/  Angular 21, TypeScript, ng2-charts/Chart.js
nginx/     NGINX Reverse-Proxy-Konfiguration
```

## Umgebungen und Profile

### Frontend

Die Angular-App verwendet Environment-Dateien:

- `frontend/src/environments/environment.ts` für Development
- `frontend/src/environments/environment.prod.ts` für Production

Development:

- `apiUrl`: `http://localhost:8080/api`
- `wsUrl`: `ws://localhost:8080/ws`

Production:

- `apiUrl`: `https://isaqb.agile-dev.de/api`
- `wsUrl`: `wss://isaqb.agile-dev.de/ws`

Das Frontend spricht damit im produktiven Betrieb direkt über die Domain mit dem Backend hinter NGINX. Für die lokale Entwicklung wird direkt `localhost:8080` verwendet, ein Angular-Proxy ist nicht mehr nötig.

### Backend

Das Spring-Boot-Backend verwendet Profile:

- `local` für Development
- `prod` für Production

Konfigurationen:

- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/application-local.yml`
- `backend/src/main/resources/application-prod.yml`

Development:

- CORS erlaubt `http://localhost:4200`
- WebSockets erlauben `http://localhost:4200`
- Profil `local` ist der Default

Production:

- CORS erlaubt `https://isaqb.agile-dev.de`
- WebSockets erlauben `https://isaqb.agile-dev.de`
- Profil `prod` wird explizit gesetzt

## Lokale Entwicklung

### Backend starten

```bash
cd backend
./mvnw spring-boot:run
```

Optional explizit mit lokalem Profil:

```bash
cd backend
SPRING_PROFILES_ACTIVE=local ./mvnw spring-boot:run
```

Backend: <http://localhost:8080>

Trainer-Demozugang: `trainer / trainer123`

### Frontend starten

```bash
cd frontend
npm install
npm start
```

Frontend: <http://localhost:4200>

Die App läuft lokal ohne Proxy direkt gegen `localhost:8080`.

## Produktion bauen

### Frontend bauen

```bash
cd frontend
npm run build
```

Das Build landet in `frontend/dist/cpsa-training-exam-frontend`.

### Backend bauen

```bash
cd backend
./mvnw clean package
```

Das Jar liegt danach unter `backend/target/`.

## Produktion ausrollen

### Backend

Backend mit Production-Profil starten:

```bash
cd backend
SPRING_PROFILES_ACTIVE=prod java -jar target/cpsa-training-exam-backend-0.1.0-SNAPSHOT.jar
```

Das Backend lauscht intern auf `localhost:8080` und wird von NGINX nach außen veröffentlicht. Ist der Port auf dem Produktivserver bereits vergeben muss im Spring Profile entsprechend die Property `server.port` auf einen anderen Wert gesetzt werden. 

### Frontend

Das gebaute Angular-Frontend aus `frontend/dist/cpsa-training-exam-frontend` auf den NGINX-Server kopieren, zum Beispiel nach:

```text
/var/www/isaqb.agile-dev.de/frontend
```

## NGINX

Die passende Reverse-Proxy-Konfiguration liegt in:

- [nginx/isaqb.agile-dev.de.conf](./nginx/isaqb.agile-dev.de.conf)

Die Config:

- leitet Port 80 auf HTTPS um
- serviert das Angular-SPA über `index.html`
- proxyt `/api/` auf `http://127.0.0.1:8080/api/`
- proxyt `/ws` als WebSocket-Upgrade auf `http://127.0.0.1:8080/ws`

Die Platzhalter für Zertifikate zeigen auf Let’s-Encrypt-Pfade und müssen an die tatsächliche TLS-Installation angepasst werden.

## Ablauf

1. Teilnehmer registrieren sich mit beliebigem Benutzernamen und Passwort.
2. Trainer meldet sich als **ADMIN** an und öffnet Frage 1.
3. Teilnehmer beantworten die Frage und senden die Antwort ab.
4. Das Trainer-Cockpit zeigt Abgaben / registrierte Teilnehmer.
5. Trainer zeigt Antwortverteilung als Balkendiagramm.
6. Trainer hebt richtige Antwort(en) hervor.
7. Trainer öffnet die nächste Frage.

## Datenmodell

Die Fragen und Musterlösungen liegen in `backend/src/main/resources/questions.yml`. Das Backend liest diese Datei beim Start und liefert Teilnehmern die richtige Antwort erst in der Reveal-Phase aus.

## Tests

Backend:

```bash
cd backend
./mvnw test
```

Frontend:

```bash
cd frontend
npm test
```

## Hinweise für den Trainingsbetrieb

- Die Anwendung nutzt bewusst einen In-Memory-User-Store und In-Memory-Antwortspeicher, damit sie im Training schnell startbar ist.
- Für produktivere Schulungsumgebungen sollten User, Sessions und Antworten in einer Datenbank persistiert werden (Ausbaustufe)
- CSRF-Schutz ist aktiv; Angular sendet das `X-XSRF-TOKEN`-Token als Header zurück.
- WebSocket-Events aktualisieren Trainer- und Teilnehmeransicht bei Phasenwechseln.

## Quelle der Prüfungsinhalte

Die enthaltenen Fragen basieren auf der bereitgestellten [iSAQB CPSA-F Beispielprüfung mit Musterlösung (Stand: 2026.2, 20260327)](https://public.isaqb.org/foundation-exam-questions/mock-de-solutions.pdf) auf Basis des Lehrplans in Version 2025.1-rev2, 20250427.
Die Beispielprüfung und die Fragen sind urheberrechtlich geschützt (Copyright iSAQB® e.V., Copyright- und Nutzungshinweise des Dokuments beachten) und darf im Rahmen von Schulungen eingesetzt, zur
Prüfungsvorbereitung genutzt oder unentgeltlich weitergegeben werden. Weitere kommerzielle Nutzung der Beispielprüfung, auch im Zusammenhang mit der vorliegenden Software ist daher untersagt!

