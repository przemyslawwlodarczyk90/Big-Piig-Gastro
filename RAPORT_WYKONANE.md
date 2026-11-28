# Raport końcowy: co zostało zrobione

Data: 2026-11-08. Plan: `RAPORT_START.md`.

**Stan:** aplikacja znowu startuje, a cały stos produkcyjny działa lokalnie przez HTTPS. Nic nie jest
zacommitowane ani wdrożone na AWS. Nie sprawdzono jeszcze prawdziwych wywołań OpenAI i OpenWeather
ani samego wdrożenia na AWS.

## Wyniki weryfikacji

| Sprawdzenie | Przed | Po |
|---|---|---|
| Testy jednostkowe (`mvnw verify`) | 159, w tym 9 błędów | 172, wszystkie przechodzą |
| Testy na PostgreSQL (`-Ppostgres-it`) | nieuruchamiane | 4, wszystkie przechodzą |
| Pokrycie linii (próg 70%) | brak wyniku, build przerwany | 79,8% |
| Start aplikacji | `NoSuchFieldError` | start profilu `prod` ok. 12 s |
| Terraform `fmt` i `validate` | brak | przechodzą |

### Test całego stosu lokalnie
Uruchomione: Caddy z HTTPS, aplikacja w profilu `prod` i PostgreSQL 17.

| Scenariusz | Wynik |
|---|---|
| `http://` | 308 na `https://` |
| `/actuator/health` | `UP` |
| `/actuator/env` | 404 |
| Gość na `/survey` | przekierowanie na `https://localhost/user/login` |
| `admin` / `admin` | odrzucone |
| Administrator z hasłem ze zmiennej | zalogowany, panel 200 |
| Zwykły użytkownik na `/admin/panel` | 403 |
| Ciasteczko JWT | `Secure; HttpOnly; SameSite=Lax` |
| Nagłówki | `Strict-Transport-Security`, `X-Frame-Options: DENY`, `X-Content-Type-Options` |
| Pogoda bez klucza | komunikat o niedostępności zamiast błędu 500 |
| Asystent bez klucza | komunikat o błędzie |
| Limit asystenta | zablokowany po 5 próbach |
| Migracja Flyway | wykonana na pustej bazie |

Pamięć po starcie: aplikacja ok. 307 MiB, baza ok. 54 MiB, Caddy ok. 14 MiB. Stos testowy został usunięty.

## Co zostało zrobione

### Start aplikacji i asystent AI
- Klienta `openai-gpt3-java` zastąpiłem własnym `OpenAiClient` opartym na `RestClient` i Chat Completions.
- Wyłączony model zmieniłem na `gpt-5.6-terra` (zamiennik z dokumentacji OpenAI); można go zmienić przez `OPENAI_MODEL`.
- Odpowiedź jest dzielona na linie, bo poprzedni podział po `" - "` rozbijał pozycje typu „Piec - 2 szt.”.

### Bezpieczeństwo
- `/survey` wymaga logowania i ma limity: 5 zapytań dziennie na użytkownika i 50 na aplikację.
- Do promptu trafiają tylko znane wartości z formularza.
- Konto administratora demo bierze hasło z `DEMO_ADMIN_PASSWORD`. Bez tej zmiennej hasło jest losowe i nieznane.
- Włączyłem ochronę przed osadzaniem strony w ramce, a `th:utext` zastąpiłem przez `th:text`.
- Podbiłem `org.json` do 20250517 (CVE-2023-5072) i usunąłem repozytorium Clojars z `pom.xml`.

### Konfiguracja
- Nowy profil `prod`: wymaga zmiennych bazy, obsługuje nagłówki proxy, ma bezpieczne ciasteczka i wyłączony Swagger.
- Usunąłem wymuszony profil `dev` oraz plik `application-dev.properties`.
- Dodałem Actuator, ale publiczny jest tylko endpoint `health`.
- Schemat tworzy teraz Flyway (`V1__baseline_schema.sql`, wygenerowany na PostgreSQL 17), a Hibernate działa w trybie `validate`.

### Pogoda
- Integracja korzysta teraz z OpenWeather, bo stary kod wysyłał parametry OpenWeather na adres AccuWeather.
- Nazwa miasta jest kodowana, używany jest HTTPS, dodałem limity czasu i obsługę błędów.
- Klucz API nie trafia do logów.
- Strona `weather_error.html` wypisywała dosłownie `${error}`. Poprawiłem to oraz błędny adres przekierowania w `POST /api/weather`.

### To, co widzi rekruter
- W 27 szablonach podmieniłem skróty SRI na obliczone z plików na CDN.
- Dane demo: 20 produktów z opisami, 5 ilustracji SVG, zapasy magazynowe i 3 zamówienia z pozycjami.
  Producenci są fikcyjni, a ceny przykładowe.
- Strona główna pokazuje logowanie albo wylogowanie zależnie od stanu użytkownika.
- Ukryłem drzewo kategorii, a jego adres przekierowuje na `/categories`.
- Ceny mają dopisek „zł”.
- Usunąłem `main.js`, bo wywoływał nieistniejącą funkcję i nic nie robił.
- README napisałem od nowa pod kątem rekrutacji. Doszły też: `docs/DEPLOY_AWS.md` oraz aktualizacje w `docs/DEVELOPMENT.md` i `docs/INVENTORY.md`.

### Porządki
- `target/` nie jest już śledzony. Usunięcie 39 plików z indeksu jest **w staged**; to jedyne zmiany w staged.
- `Email.java` nie podmienia już globalnie `System.out`, a kontroler nie używa `System.err`.
- Wykluczyłem `android-json` z zależności testowych, bo jego klasy kolidowały z `org.json`.

### Infrastruktura
- `Dockerfile` (wieloetapowy, warstwy, użytkownik bez roota), `.dockerignore`, `compose.prod.yaml`, `deploy/Caddyfile`, `.env.example`.
- `deploy/deploy.sh` (sekrety z SSM) i `deploy/backup-db.sh` (`pg_dump` do S3).
- GitHub Actions: `ci.yml` (testy i obraz arm64/amd64 w GHCR) oraz `deploy.yml` (ręczne wdrożenie przez OIDC i SSM).
- Terraform w `infra/terraform`: EC2 `t4g.small`, security group tylko z portami 80 i 443, role IAM, bucket S3 z retencją, Elastic IP, alert budżetowy. Domyślny region to `eu-central-1`.

## Czego nie sprawdzono

| Element | Co wiadomo | Jak sprawdzić |
|---|---|---|
| Wywołanie OpenAI | Sprawdzone tylko na lokalnym serwerze testowym, bez prawdziwego klucza | Ustaw klucz i wyślij ankietę |
| OpenWeather | Jak wyżej; potrzebny klucz z OpenWeather, klucz AccuWeather nie zadziała | Ustaw klucz i sprawdź miasto |
| Wdrożenie na AWS | Terraform przeszedł tylko `validate`, a `apply` nie był uruchamiany; `user_data`, `deploy.sh` i `backup-db.sh` nie były wykonane | Pierwsze wdrożenie według `docs/DEPLOY_AWS.md` |
| GitHub Actions | Workflowy nie były uruchamiane | Pierwszy push |
| Obraz arm64 | Zbudowany tylko amd64; obrazy bazowe mają wariant arm64 | Pierwszy przebieg CI |
| Wygląd w przeglądarce | Sprawdzane przez HTTP, bez przeglądarki; JS Bootstrapa i jQuery wcześniej były prawdopodobnie blokowane, więc teraz mogą zmienić działanie stron | Przeklikaj sklep przed wysłaniem linku |

## Znalezione, ale niezmienione
1. **`EmailTest` w ogóle się nie uruchamia:** używa JUnit 4, a silnik vintage jest wykluczony. Jeden z jego testów podaje `Order` i oczekuje pustego wyniku, więc po włączeniu nie przejdzie.
2. **Powtórne użycie tego samego tokenu CSRF daje 403:** curl z tym samym tokenem dostał 403 przy drugim wysłaniu, a świeży token działa. Przycisk Wstecz w przeglądarce może dawać ten sam efekt. Przyczyny nie badałem.
3. **Wolne kończenie testów:** Surefire zgłasza `Surefire is going to kill self fork JVM` i czeka ok. 30 s na końcu. Build kończy się sukcesem.
4. **Mniej czytelne szczegóły zamówienia:** widać „Produkt #1” zamiast nazwy i surowy status `NEW_ORDER`.
5. **Publiczne konto demo:** `user@example.com` może zmienić każdy, więc może je też zepsuć. Dobrym rozwiązaniem byłoby okresowe odtwarzanie bazy.
6. **Limit AI liczy też nieudane próby** i jest trzymany w pamięci, więc restart go zeruje.
7. **Nazwa `/api/*`** jest myląca, bo te adresy zwracają strony HTML. Warto o tym pamiętać na rozmowie.
8. **Istniejące bazy PostgreSQL:** baza utworzona przez `ddl-auto=update` zostanie oznaczona jako wersja 1, a różnice w schemacie zatrzymają start. Lokalną bazę H2 ten problem nie dotyczy.

## Co zostało po Twojej stronie
1. Przejrzyj zmiany i zacommituj je. Raporty są nieśledzone, więc nie dodawaj ich przez `git add -A` ani `git add .`.
2. Kup domenę lub wybierz istniejącą i przygotuj konto AWS.
3. Wygeneruj klucz OpenWeather i ustaw limit wydatków w OpenAI.
4. Wdróż według `docs/DEPLOY_AWS.md`.
