# Raport startowy: co jest do zrobienia

Data: 2026-11-08. Cel: przygotować projekt do wystawienia na AWS jako projekt do CV.

Stan wyjściowy sprawdzony na kopii projektu:

- `mvn verify`: 159 testów, 9 błędów, aplikacja nie startuje (`NoSuchFieldError`
  w kliencie OpenAI przy Jacksonie 2.21.4).
- Po przypięciu Jacksona 2.19.2: 159/159 testów, pokrycie linii 77,5%, aplikacja wstaje.

Ustalenia z właścicielem projektu: klucze w historii gita są z roboczych kont i nie
wymagają działań. Raporty `.md` zostają niezacommitowane.

## Zakres

### 1. Start aplikacji i asystent AI
- [ ] Zastąpić nieutrzymywanego klienta `openai-gpt3-java` wywołaniem przez `RestClient`.
- [ ] Zmienić wyłączony model `gpt-3.5-turbo-instruct` i przenieść nazwę do konfiguracji.
- [ ] Dopasować testy i potwierdzić start aplikacji.

### 2. Bezpieczeństwo
- [ ] `/survey` tylko po zalogowaniu i z dziennym limitem wywołań.
- [ ] Hasło administratora demo ze zmiennej środowiskowej zamiast `admin/admin` na produkcji.
- [ ] Włączyć ochronę `frameOptions`.
- [ ] Zastąpić `th:utext` przez `th:text`.
- [ ] Podbić `org.json` (CVE-2023-5072).

### 3. Konfiguracja produkcyjna
- [ ] Usunąć wymuszony profil `dev` z `application.properties`.
- [ ] Dodać profil `prod`: baza ze zmiennych, bez `show-sql`, nagłówki proxy, Swagger wyłączony.
- [ ] Dodać health check (Actuator).
- [ ] Zastąpić `ddl-auto=update` migracjami Flyway.

### 4. Pogoda
- [ ] Przejść na adres OpenWeather pasujący do parametrów i parsowania w kodzie.
- [ ] Kodować nazwę miasta, używać HTTPS, obsłużyć błędy bez odpowiedzi 500.

### 5. To, co widzi rekruter
- [ ] Naprawić błędne skróty SRI w szablonach.
- [ ] Realne dane demo zamiast losowych produktów i zepsutych obrazków.
- [ ] Dokończyć lub ukryć drzewo kategorii („Strona w Budowie”).
- [ ] Poprawić README.

### 6. Porządki w repozytorium
- [ ] Przestać śledzić `target/`.
- [ ] Usunąć hack z `System.setOut` w `Email.java` i `System.err` w kontrolerze.
- [ ] Sprawdzić, czy potrzebne jest repozytorium Clojars w `pom.xml`.

### 7. Infrastruktura
- [ ] Wieloetapowy `Dockerfile`, `.dockerignore`, `compose.prod.yaml` (aplikacja, PostgreSQL, Caddy).
- [ ] GitHub Actions: testy i budowa obrazu.
- [ ] Terraform: EC2 `t4g.small`, security group, role IAM, alert budżetowy.

## Poza zakresem tego etapu
- Faktyczne wdrożenie na AWS i założenie zasobów (koszty, konto, domena).
- Commity i push.
- Unieważnianie kluczy.

Wyniki opisze `RAPORT_WYKONANE.md`.
