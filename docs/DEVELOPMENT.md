# Uruchomienie lokalne

Projekt wymaga JDK 25. Spring Boot 3.5.16, Lombok i narzedzia testowe sa
zaktualizowane pod ten JDK. Kod jest kompilowany do bytecode Java 25.

## Windows

```powershell
.\scripts\dev.ps1
```

Skrypt znajduje JDK 25 z `JAVA25_HOME`, `JAVA_HOME` albo katalogu `%USERPROFILE%/.jdks`.
Mozna tez wskazac sciezke jawnie:

```powershell
.\scripts\dev.ps1 -JavaHome C:\Users\twoj-login\.jdks\openjdk-25.0.2
.\scripts\dev.ps1 -Verify
.\scripts\dev.ps1 -Port 8091
```

Maven Wrapper pobiera ustalona wersje Mavena. Ustawienie Javy dotyczy tylko
wywolania skryptu i nie zmienia globalnej konfiguracji komputera.

Profil `local` uruchamia aplikacje na `http://localhost:8080` z plikowa baza H2 w
`.local-data/`. Dane przezywaja restart; katalog nie trafia do Gita. Docker ani
PostgreSQL nie sa potrzebne w tym profilu. Dane demonstracyjne powstaja tylko
w bazie bez użytkowników. Szablon `.env.example` podaje lokalne hasła dla kont
`user@example.com` i `admin@example.com`. Dane obejmują też 20 produktów i trzy zamówienia.

Skrypt kopiuje `.env.example` do `.env`, jeśli plik jeszcze nie istnieje.
Generuje i zapisuje `JWT_SECRET` w `.env`, jeśli sekret nie jest skonfigurowany.
Spring czyta `.env` jako plik właściwości. Wpisuj po jednej parze `KEY=VALUE` w wierszu.
Zmiana hasła w `.env` wpływa na kolejny seed w pustej bazie.
Ścieżkę do osobnej bazy H2 można wskazać zmienną `LOCAL_DB_URL`.
Instrukcja uruchomienia w macOS i Linuksie jest w [README](../README.md#uruchomienie-lokalne).
Pogoda (OpenWeather) i asystent AI wymagaja prawdziwych `WEATHER_API_KEY` i `OPENAI_API_KEY`.
Bez nich sklep dziala, a te funkcje pokazuja komunikat o bledzie. Asystent wymaga zalogowania.

## IntelliJ: blad JVM target 5

1. Otworz projekt jako projekt Maven z `pom.xml` i wykonaj Reload All Maven Projects.
2. Project Structure: Project SDK i Module SDK ustaw na JDK 25, language level na 25.
3. Java Compiler: Project bytecode version i target modulu `Projekt-Sklep` ustaw na 25.
4. Maven Runner i Maven Importer: wybierz Project JDK 25. Wlacz annotation processing.

W `pom.xml` poziomy `release`, `source` i `target` sa jawnie ustawione na 25.
Lokalne pliki `.idea` nie sa wersjonowane; import Mavena jest zrodlem konfiguracji.

## PostgreSQL i wdrozenie

Domyślny profil używa PostgreSQL. W `.env` ustaw `DB_PASSWORD` i `JWT_SECRET`,
a następnie uruchom bazę poleceniem `docker compose up -d`. Domyślnie używany jest
użytkownik `user` i baza `pgDB`. Jeśli zmieniasz nazwę bazy, ustaw też odpowiadający
jej `DB_URL`. Przy lokalnym uruchomieniu po HTTP ustaw `JWT_COOKIE_SECURE=false`.

Schemat tworza migracje Flyway z `src/main/resources/db/migration`, a Hibernate tylko go
sprawdza (`ddl-auto=validate`). Kazda zmiana encji wymaga nowej migracji `V2__opis.sql`.
Istniejaca baza utworzona przez `ddl-auto=update` zostaje oznaczona jako wersja 1. Jesli jej
schemat rozni sie od migracji, aplikacja zglosi to przy starcie; w takim przypadku najprosciej
usunac lokalny wolumen bazy.

Na AWS uzywaj profilu `prod`, nie `local`. Instrukcja: [DEPLOY_AWS.md](DEPLOY_AWS.md).
