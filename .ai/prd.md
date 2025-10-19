# Dokument wymagań produktu (PRD) - TaskManager Reporter
## 1. Przegląd produktu
1.1 Cel: Dostarczyć lekką, responsywną aplikację webową umożliwiającą pojedynczym użytkownikom retrospektywne raportowanie czasu pracy na zadaniach, z możliwością natychmiastowej analizy braków względem zadanego harmonogramu.
1.2 Segment użytkowników: indywidualni programiści i inni pracownicy wiedzy raportujący czas pracy na potrzeby projektów lub klientów, bez rozróżnienia ról czy poziomów uprawnień.
1.3 Wyróżniki: minimalny czas wdrożenia, prosty interfejs raportów, płynne przełączanie między widokiem graficznym i tekstowym, konsekwentna obsługa stref czasowych.
1.4 Kontekst techniczny: frontend web responsywny (desktop, tablet, telefon) z lokalizacją początkowo w języku polskim oraz przygotowaniem pod kolejne języki; backend z REST API, autoryzacja oparta o JSON Web Tokens (15 minut) i refresh token (1 godzina); relacyjna baza danych hostowana w infrastrukturze publicznej; automatyczne testy jednostkowe, integracyjne i e2e (Playwright) uruchamiane w GitHub Actions; środowiska dev, test, prod.
1.5 Zależności biznesowe: brak integracji z systemami zewnętrznymi, brak procesów rozliczeniowych; potencjalne rozszerzenia o KPI i backup danych pozostają w backlogu strategicznym.

## 2. Problem użytkownika
2.1 Obecne rozwiązania (notatniki, arkusze) są czasochłonne i zbyt złożone dla szybkiego wprowadzania czasu, szczególnie gdy wymagane są dokładne dane godzinowe.
2.2 Użytkownicy potrzebują prostego narzędzia umożliwiającego szybkie dodawanie bloków pracy, bez konieczności uczenia się skomplikowanych interfejsów lub struktury zadania.
2.3 Raportowanie wymaga natychmiastowego wychwytywania braków i nadwyżek względem harmonogramu w różnych zakresach czasu (dzień, tydzień, miesiąc), co obecnie wymaga manualnej analizy.
2.4 Konieczna jest kontrola dostępu do danych osobistych wraz z minimalnym, lecz bezpiecznym mechanizmem uwierzytelniania oraz odpowiednie zabezpieczenia danych użytkownika.

## 3. Wymagania funkcjonalne
3.1 Zarządzanie kontem
3.1.1 Rejestracja konta za pomocą adresu email i hasła zgodnego z przyjętą polityką bezpieczeństwa (do określenia), z natychmiastowym założeniem konta i zapisaniem danych w bazie w postaci hashy.
3.1.2 Logowanie z wykorzystaniem hasła, generowanie tokenu dostępowego JWT (ważność 15 minut) i refresh tokenu (ważność 60 minut), komunikacja tylko przez HTTPS.
3.1.3 Odświeżanie sesji przy użyciu refresh tokenu oraz możliwość manualnego wylogowania (inwalidacja tokenów).
3.1.4 Zarządzanie preferencjami użytkownika obejmującymi strefę czasową (widok raportów oraz domyślne wartości w formularzach).

3.2 Zarządzanie zadaniami
3.2.1 Przeglądanie listy zadań z podstawowymi atrybutami: unikalna nazwa, kolor z predefiniowanej palety, status (aktywne, zarchiwizowane).
3.2.2 Dodawanie nowych zadań z walidacją unikalności nazwy w obrębie konta użytkownika.
3.2.3 Edycja nazwy i koloru zadania wraz z natychmiastowym odświeżeniem widoków raportów.
3.2.4 Usuwanie zadań bez przypisanych bloków czasu lub zgodnie z ustaloną polityką (np. tylko gdy brak historycznych wpisów).
3.2.5 Archiwizacja zadania uniemożliwiająca rejestrowanie nowych bloków czasu, przy jednoczesnym zachowaniu danych historycznych w raportach.

3.3 Harmonogramy pracy
3.3.1 Tworzenie i edycja wielu harmonogramów określających przedziały dat (bez nachodzenia się) wraz z przypisaniem strefy czasowej.
3.3.2 Definiowanie szczegółowych przedziałów dziennych (np. poniedziałek 07:00–13:00) z walidacją braku konfliktów w obrębie tego samego harmonogramu.
3.3.3 Aktywacja/wyłączenie harmonogramu z natychmiastowym wpływem na raporty.
3.3.4 Raporty respektują aktywny harmonogram w czasie przeszłym zgodnie z obowiązującą wówczas strefą czasową oraz zmianami DST.

3.4 Rejestrowanie czasu pracy
3.4.1 Dodawanie bloków czasu retrospektywnie w zakresie od 1 minuty do 24 godzin w obrębie jednej doby użytkownika.
3.4.2 Wiązanie bloków czasu z zadaniem aktywnym w momencie rejestracji.
3.4.3 Walidacja braku nachodzących się bloków w obrębie tego samego dnia oraz niespójności względem harmonogramu (np. komunikaty o brakach vs. plan).
3.4.4 Edycja i usuwanie istniejących bloków czasu z uwzględnieniem ponownej walidacji konfliktów.

3.5 Raportowanie
3.5.1 Widok graficzny oparty o wspólne komponenty: oś X podzielona na sloty 15-minutowe (00:00–23:59), oś Y reprezentuje dni w wybranym zakresie (dzienny, tygodniowy, miesięczny).
3.5.2 Nakładanie na widok graficzny informacji o harmonogramie oraz blokach czasu; brak możliwości edycji bezpośrednio z wykresu w MVP.
3.5.3 Widok tekstowy zawiera listę bloków czasu oraz sumy dla wybranego okresu (dzień, tydzień, miesiąc); harmonogram nie jest prezentowany tekstowo.
3.5.4 Jedno kliknięcie umożliwia przełączanie między widokiem graficznym i tekstowym przy zachowaniu bieżącego zakresu dat.
3.5.5 Raporty generowane na żądanie (bez obowiązkowego cache), prezentujące dane w strefie czasowej użytkownika wraz z oznaczeniem braków względem harmonogramu.

3.6 Bezpieczeństwo i zgodność
3.6.1 Przechowywanie haseł w postaci hashy zgodnych z aktualnym standardem (parametry do zdefiniowania).
3.6.2 Brak szyfrowania danych w bazie poza hasłami, chyba że dostępne jest bezpłatne rozwiązanie natywne dla hostingu.

3.7 Testy i operacje
3.7.1 Automatyczne testy jednostkowe, integracyjne i e2e (Playwright) uruchamiane w CI GitHub Actions przy każdym merge request oraz na gałęzi głównej.
3.7.2 Środowiska dev, test, prod z przewidywaną możliwością migracji schematu bazy.
3.7.3 Plan backupów i retencji danych do doprecyzowania przed wdrożeniem produkcyjnym.

## 4. Granice produktu
4.1 Założenia: każdy użytkownik ma dostęp wyłącznie do własnych danych; brak różnic w typach kont; komunikacja odbywa się poprzez przeglądarkę w trybie online; brak wymagań dotyczących dostępności poza responsywnością.
4.2 Poza zakresem MVP: szczegółowe opisy zadań, hierarchie i cykl życia zadań, planowanie przyszłych okresów, integracje z narzędziami typu JIRA, przypomnienia, import/eksport danych, płatności, rozbudowany onboarding, monitoring błędów, rozbudowane dashboardy KPI.
4.3 Zależności i ryzyka: brak ustalonej polityki backupów i retencji danych; brak decyzji w sprawie minimalnych wymagań dotyczących haseł oraz parametrów funkcji hashującej; konieczność doprecyzowania modelu przechowywania czasu w bazie (UTC vs lokalny) i wpływu zmiany strefy na dane historyczne.

## 5. Historyjki użytkowników
### US-001
ID: US-001
Tytuł: Rejestracja konta
Opis: Jako użytkownik chcę założyć konto przy użyciu emaila i hasła, aby zacząć rejestrować czas pracy.
Kryteria akceptacji:
1. Formularz akceptuje poprawny email i hasło spełniające politykę bezpieczeństwa.
2. Po wysłaniu poprawnych danych konto zostaje utworzone, a hasło zapisane jako hash.
3. Użytkownik otrzymuje potwierdzenie utworzenia konta i może przejść do logowania.

### US-002
ID: US-002
Tytuł: Logowanie do aplikacji
Opis: Jako użytkownik chcę zalogować się do aplikacji, aby uzyskać dostęp do swoich danych.
Kryteria akceptacji:
1. Podanie poprawnego emaila i hasła zwraca token JWT (15 minut) oraz refresh token (60 minut).
2. Podanie błędnych danych powoduje czytelny komunikat błędu.
3. Sesja jest utrzymywana tylko dla danego użytkownika i wygasa po upływie czasu ważności tokenu.

### US-003
ID: US-003
Tytuł: Odświeżenie sesji
Opis: Jako użytkownik chcę automatycznie odświeżyć sesję przed jej wygaśnięciem, aby kontynuować pracę bez ponownego logowania.
Kryteria akceptacji:
1. Refresh token o ważności 60 minut pozwala uzyskać nowy token dostępu bez ponownego logowania.
2. Wykorzystanie unieważnionego lub wygasłego refresh tokenu skutkuje komunikatem o konieczności logowania.
3. Odświeżenie sesji nie zmienia aktualnie otwartego widoku.

### US-004
ID: US-004
Tytuł: Wylogowanie
Opis: Jako użytkownik chcę się wylogować, aby mieć pewność, że nikt nieuzauthorizedowany nie uzyska dostępu do moich danych.
Kryteria akceptacji:
1. Wylogowanie usuwa token dostępu i refresh token po stronie klienta.
2. Dalsze próby użycia unieważnionych tokenów są odrzucane po stronie serwera.
3. Użytkownik zostaje przekierowany do ekranu logowania.

### US-005
ID: US-005
Tytuł: Ustawienie strefy czasowej
Opis: Jako użytkownik chcę zdefiniować swoją domyślną strefę czasową, aby raporty i formularze były spójne z moim lokalnym czasem.
Kryteria akceptacji:
1. Formularz profilu umożliwia wybór strefy czasowej z listy standardowych identyfikatorów (np. Europe/Warsaw).
2. Zmiana strefy czasowej wpływa natychmiast na prezentację dat i godzin na raportach.
3. Wszystkie nowe bloki czasu i harmonogramy domyślnie przyjmują wybraną strefę czasową, z możliwością jej modyfikacji.

### US-006
ID: US-006
Tytuł: Przegląd listy zadań
Opis: Jako użytkownik chcę zobaczyć listę wszystkich moich zadań z ich kolorami i statusem, aby wiedzieć, na co mogę raportować czas.
Kryteria akceptacji:
1. Lista pokazuje nazwę, kolor i status każdego zadania.
2. Zadania archiwalne są oznaczone i domyślnie ukryte lub filtrowalne.
3. Widok odświeża się natychmiast po dodaniu lub zmianie zadania.

### US-007
ID: US-007
Tytuł: Dodawanie zadania
Opis: Jako użytkownik chcę dodać zadanie z unikalną nazwą i kolorem, aby przypisywać do niego czas pracy.
Kryteria akceptacji:
1. Formularz waliduje unikalność nazwy w obrębie mojego konta.
2. Użytkownik wybiera kolor z predefiniowanej listy; brak możliwości podania dowolnego kodu.
3. Po zapisaniu zadanie pojawia się na liście i jest dostępne w formularzu rejestracji czasu.

### US-008
ID: US-008
Tytuł: Edycja zadania
Opis: Jako użytkownik chcę zmienić nazwę lub kolor istniejącego zadania, aby utrzymać spójność danych.
Kryteria akceptacji:
1. Edycja utrzymuje unikalność nazwy po zapisaniu.
2. Zmiana koloru aktualizuje powiązane wizualizacje raportów bez przeładowania strony.
3. Zapisanie zmian potwierdza komunikat o powodzeniu.

### US-009
ID: US-009
Tytuł: Archiwizacja zadania
Opis: Jako użytkownik chcę zarchiwizować zadanie, aby zapobiec dalszemu raportowaniu czasu, zachowując dane historyczne.
Kryteria akceptacji:
1. Zadanie archiwalne nie pojawia się w formularzu dodawania bloków czasu.
2. Historyczne wpisy nadal widnieją w raportach.
3. Status archiwalny można cofnąć, przywracając możliwość raportowania.

### US-010
ID: US-010
Tytuł: Usuwanie zadania
Opis: Jako użytkownik chcę usunąć zadanie bez historycznych wpisów, aby utrzymać listę w porządku.
Kryteria akceptacji:
1. System odrzuca usunięcie zadania, które posiada powiązane bloki czasu lub wymagane jest wcześniejsze przeniesienie danych.
2. Po potwierdzeniu usunięcia zadanie znika z listy oraz formularzy.
3. Po usunięciu użytkownik otrzymuje komunikat potwierdzający.

### US-011
ID: US-011
Tytuł: Tworzenie harmonogramu pracy
Opis: Jako użytkownik chcę zdefiniować harmonogram pracy w wybranym zakresie dat i strefie czasowej, aby raporty wskazywały moje planowane godziny.
Kryteria akceptacji:
1. Harmonogram obejmuje daty początkową i końcową bez możliwości nachodzenia na inny aktywny harmonogram.
2. Użytkownik przypisuje strefę czasową oraz przedziały godzin dla poszczególnych dni tygodnia.
3. Po zapisaniu harmonogram uwidacznia się w raporcie graficznym jako tło.

### US-012
ID: US-012
Tytuł: Edycja harmonogramu
Opis: Jako użytkownik chcę zmodyfikować istniejący harmonogram, aby odwzorować zmiany w moim planie pracy.
Kryteria akceptacji:
1. Formularz uniemożliwia wprowadzenie zachodzących na siebie przedziałów czasu.
2. Zmiana strefy czasowej aktualizuje interpretację istniejących przedziałów od chwili zapisu.
3. Raporty odświeżają się automatycznie po modyfikacji harmonogramu.

### US-013
ID: US-013
Tytuł: Dezaktywacja harmonogramu
Opis: Jako użytkownik chcę czasowo wyłączyć harmonogram, aby nie wpływał na raporty.
Kryteria akceptacji:
1. Dezaktywacja dostępna jest z poziomu listy harmonogramów.
2. Nieaktywny harmonogram pozostaje widoczny na liście jako wyłączony, lecz nie jest uwzględniany w raportach bieżących.
3. Ponowna aktywacja przywraca pełną funkcjonalność bez potrzeby reedycji danych.

### US-014
ID: US-014
Tytuł: Dodawanie bloku czasu
Opis: Jako użytkownik chcę dodać blok czasu dla zadania, aby odwzorować przepracowane godziny.
Kryteria akceptacji:
1. Blok musi mieścić się w jednej dobie użytkownika i mieć długość od 1 minuty do 24 godzin.
2. System odrzuca blok nachodzący na inny wpis w tym samym dniu.
3. W przypadku braku harmonogramu lub przekroczenia planu użytkownik otrzymuje informację o różnicach.

### US-015
ID: US-015
Tytuł: Edycja bloku czasu
Opis: Jako użytkownik chcę zmodyfikować istniejący blok czasu, aby poprawić błędnie wprowadzone dane.
Kryteria akceptacji:
1. Zmiana czasu rozpoczęcia lub zakończenia nie może powodować nachodzenia na inny blok.
2. Zmiana zadania jest możliwa tylko na aktywne zadanie.
3. Po zapisaniu zmian użytkownik otrzymuje komunikat potwierdzający.

### US-016
ID: US-016
Tytuł: Usuwanie bloku czasu
Opis: Jako użytkownik chcę usunąć blok czasu, aby skorygować błędny wpis.
Kryteria akceptacji:
1. Usunięcie wymaga potwierdzenia użytkownika.
2. Po usunięciu blok przestaje być widoczny w raportach.
3. Aplikacja prezentuje komunikat o pomyślnym usunięciu wpisu.

### US-017
ID: US-017
Tytuł: Raport graficzny dzienny/tygodniowy/miesięczny
Opis: Jako użytkownik chcę zobaczyć graficzny raport czasu względem harmonogramu dla wybranego okresu, aby szybko zidentyfikować braki.
Kryteria akceptacji:
1. Wykres pokazuje oś czasu podzieloną na sloty 15 minut oraz dni w wybranym zakresie.
2. Harmonsgram jest widoczny jako tło, a bloki czasu nakładają się na niego z kolorami zadań.
3. Raport wskazuje różnice pomiędzy zaplanowanym a przepracowanym czasem dla każdego dnia.

### US-018
ID: US-018
Tytuł: Raport tekstowy dzienny/tygodniowy/miesięczny
Opis: Jako użytkownik chcę otrzymać tekstowy raport z listą bloków czasu i sumami, aby móc dokładnie przeanalizować przepracowane godziny.
Kryteria akceptacji:
1. Raport zawiera listę bloków z datą, godziną, czasem trwania i zadaniem.
2. Na końcu raportu prezentowane są sumy dla zadania oraz sumy zbiorcze dla okresu.
3. Harmonogram nie jest prezentowany tekstowo, ale raport wskazuje brakujące godziny względem planu.

### US-019
ID: US-019
Tytuł: Przełączanie między raportami
Opis: Jako użytkownik chcę jednym kliknięciem przełączyć widok między raportem graficznym a tekstowym, aby wybrać wygodniejszą formę analizy.
Kryteria akceptacji:
1. Przełącznik zachowuje wybrany zakres dat i filtrów.
2. Zmiana widoku następuje bez przeładowania strony.
3. Ostatni użyty widok jest zapamiętywany na sesję.

### US-020
ID: US-020
Tytuł: Komunikaty walidacyjne
Opis: Jako użytkownik chcę otrzymywać czytelne komunikaty o błędach, aby szybko poprawić dane.
Kryteria akceptacji:
1. Błędy formularzy wyświetlane są w formie toastów oraz przy odpowiednich polach.
2. Komunikaty opisują przyczynę i sugerują działanie naprawcze.
3. Po usunięciu błędu komunikat znika.

## 6. Metryki sukcesu
6.1 Metryki jakościowe MVP: użytkownik potrafi zidentyfikować brakujące godziny względem harmonogramu w każdym raporcie zakresu w czasie poniżej 10 sekund; przełączanie widoków raportu jest intuicyjne (NPS procesu raportowego >= 8 w badaniu jakościowym).
6.2 Metryki ilościowe do monitorowania po wdrożeniu: liczba aktywnych użytkowników dziennie/tygodniowo, procent dni z kompletnymi wpisami w stosunku do harmonogramu, liczba błędów walidacyjnych na użytkownika, średni czas ładowania raportu.
6.3 Wskaźniki techniczne: 100% pokrycie krytycznych ścieżek testami e2e (logowanie, dodanie bloku, raport), sukcesywny przebieg pipeline CI (>95% zielonych runów), czas odpowiedzi API <500 ms dla raportów przy standardowym obciążeniu.
6.4 Do doprecyzowania: formalna polityka backupów oraz retencji, minimalne wymagania haseł i parametry hashy, model przechowywania czasu (UTC vs lokalny) i wpływ migracji strefy na dane.

