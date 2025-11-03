1. Lista tabel z kolumnami, typami danych i ograniczeniami

### users
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Identyfikator użytkownika |
| email | citext | NOT NULL, UNIQUE | Adres email (case-insensitive) |
| password_hash | text | NOT NULL | Hash hasła |
| first_name | varchar(255) | NOT NULL | Imię użytkownika |
| last_name | varchar(255) | NOT NULL | Nazwisko użytkownika |
| default_timezone | text | NOT NULL, CHECK (is_valid_timezone(default_timezone)) | Domyślna strefa czasowa IANA |
| is_active | boolean | NOT NULL DEFAULT true | Flaga aktywności konta |
| created_at | timestamptz | NOT NULL DEFAULT now() | Data utworzenia |
| updated_at | timestamptz | NOT NULL DEFAULT now() | Data ostatniej modyfikacji |

### task_statuses
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | smallserial | PRIMARY KEY | Id statusu |
| code | varchar(32) | NOT NULL, UNIQUE | Kod statusu (`ACTIVE`,`INACTIVE`,`ARCHIVED`) |
| name | varchar(64) | NOT NULL | Nazwa statusu |

### task_colors
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | smallserial | PRIMARY KEY | Id koloru |
| code | varchar(32) | NOT NULL, UNIQUE | Kod logiczny |
| hex_value | varchar(7) | NOT NULL, UNIQUE, CHECK (hex_value ~ '^#[0-9A-Fa-f]{6}$') | Wartość HEX |
| name | varchar(64) | NOT NULL | Nazwa przyjazna |

### tasks
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Id zadania |
| user_id | uuid | NOT NULL, REFERENCES users(id) ON DELETE CASCADE | Właściciel |
| name | varchar(255) | NOT NULL | Nazwa zadania |
| color_id | smallint | NOT NULL, REFERENCES task_colors(id) | Kolor z palety |
| status_id | smallint | NOT NULL, REFERENCES task_statuses(id) | Status zadania |
| status_changed_at | timestamptz | NOT NULL DEFAULT now() | Ostatnia zmiana statusu |
| created_at | timestamptz | NOT NULL DEFAULT now() | Data utworzenia |
| updated_at | timestamptz | NOT NULL DEFAULT now() | Data ostatniej modyfikacji |

### schedule_statuses
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | smallserial | PRIMARY KEY | Id statusu |
| code | varchar(32) | NOT NULL, UNIQUE | Kod (`ACTIVE`,`INACTIVE`,`ARCHIVED`) |
| name | varchar(64) | NOT NULL | Nazwa statusu |

### weekdays
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | smallint | PRIMARY KEY | Wartość liczbowo 1-7 |
| code | varchar(16) | NOT NULL, UNIQUE | Kod (`MONDAY`...`SUNDAY`) |
| name | varchar(32) | NOT NULL | Nazwa dnia |

### work_schedules
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Id harmonogramu |
| user_id | uuid | NOT NULL, REFERENCES users(id) ON DELETE CASCADE | Właściciel |
| name | varchar(255) | NOT NULL | Nazwa harmonogramu |
| status_id | smallint | NOT NULL, REFERENCES schedule_statuses(id) | Status |
| date_range | daterange | NOT NULL, CHECK (lower(date_range) <= upper(date_range)) | Zakres dat obowiązywania (domyślnie `[lower, upper]`) |
| created_at | timestamptz | NOT NULL DEFAULT now() | Data utworzenia |
| updated_at | timestamptz | NOT NULL DEFAULT now() | Data ostatniej modyfikacji |

### schedule_slots
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Id slotu |
| schedule_id | uuid | NOT NULL, REFERENCES work_schedules(id) ON DELETE CASCADE | Harmonogram |
| weekday_id | smallint | NOT NULL, REFERENCES weekdays(id) | Dzień tygodnia |
| starts_at | time with time zone | NOT NULL | Czas rozpoczęcia (z offsetem) |
| ends_at | time with time zone | NOT NULL, CHECK (ends_at > starts_at) | Czas zakończenia |
| created_at | timestamptz | NOT NULL DEFAULT now() | Data utworzenia |
| updated_at | timestamptz | NOT NULL DEFAULT now() | Data ostatniej modyfikacji |

### time_entries
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Id wpisu |
| user_id | uuid | NOT NULL, REFERENCES users(id) ON DELETE CASCADE | Właściciel |
| task_id | uuid | NOT NULL, REFERENCES tasks(id) ON DELETE RESTRICT | Powiązane zadanie |
| started_at | timestamptz | NOT NULL | Czas rozpoczęcia |
| ended_at | timestamptz | NOT NULL, CHECK (ended_at > started_at) | Czas zakończenia |
| entry_span | tstzrange | GENERATED ALWAYS AS (tstzrange(started_at, ended_at, '[)')) STORED | Zakres czasu |
| note | text | NULL | Notatka użytkownika |
| created_at | timestamptz | NOT NULL DEFAULT now() | Data utworzenia |
| updated_at | timestamptz | NOT NULL DEFAULT now() | Data ostatniej modyfikacji |

### refresh_tokens
| Kolumna | Typ | Ograniczenia | Opis |
| --- | --- | --- | --- |
| id | uuid | PRIMARY KEY, DEFAULT gen_random_uuid() | Id wpisu |
| user_id | uuid | NOT NULL, REFERENCES users(id) ON DELETE CASCADE | Właściciel |
| token_hash | bytea | NOT NULL, UNIQUE | Hash SHA-256 tokenu |
| created_at | timestamptz | NOT NULL DEFAULT now() | Czas utworzenia |
| expires_at | timestamptz | NOT NULL | Czas wygaśnięcia |
| revoked_at | timestamptz | NULL | Moment unieważnienia |

2. Relacje między tabelami

- `users` 1—N `tasks`
- `users` 1—N `work_schedules`
- `users` 1—N `time_entries`
- `users` 1—N `refresh_tokens`
- `task_statuses` 1—N `tasks`
- `task_colors` 1—N `tasks`
- `schedule_statuses` 1—N `work_schedules`
- `weekdays` 1—N `schedule_slots`
- `work_schedules` 1—N `schedule_slots`
- `tasks` 1—N `time_entries`

3. Indeksy

- `users_email_uidx` na `users(email)` (UNIQUE, zapewnia wyszukiwanie po emailu).
- `tasks_user_name_uidx` na `tasks(user_id, lower(name))` (UNIQUE INDEX zapewniający unikalność nazw w obrębie użytkownika; wymaga triggera do normalizacji lub kolumny `name_search`).
- `tasks_user_status_idx` na `tasks(user_id, status_id)` do filtrowania list.
- `work_schedules_user_status_idx` na `work_schedules(user_id, status_id)`.
- `time_entries_user_started_idx` na `time_entries(user_id, started_at)` do raportów czasowych.
- `time_entries_user_range_excl` jako `EXCLUDE USING gist (user_id WITH =, entry_span WITH &&)` zapobiegający nakładaniu wpisów użytkownika.
- `schedule_slots_schedule_day_excl` jako `EXCLUDE USING gist (schedule_id WITH =, weekday_id WITH =, tstzrange(starts_at, ends_at, '[)') WITH &&)` chroniący przed kolizjami slotów dnia.
- `work_schedules_active_daterange_excl` jako częściowy `EXCLUDE USING gist (user_id WITH =, date_range WITH &&)` aktywny tylko dla `status_id` odpowiadającego `ACTIVE`, aby uniemożliwić nakładanie aktywnych harmonogramów.

4. Zasady PostgreSQL (RLS)

- RLS aktywne na `tasks`, `work_schedules`, `schedule_slots`, `time_entries`.
  - Politikę `FOR SELECT/INSERT/UPDATE/DELETE USING (user_id = current_setting('app.current_user_id')::uuid)`.
  - Insert/Update dodatkowo `WITH CHECK (user_id = current_setting('app.current_user_id')::uuid)`.
- Brak RLS na `users`, `refresh_tokens`, `task_statuses`, `schedule_statuses`, `task_colors`, `weekdays`.

5. Dodatkowe uwagi

- Funkcja `is_valid_timezone(text)` powinna walidować identyfikatory IANA (np. przez porównanie z `pg_timezone_names`).
- Triggery `set_updated_at()` aktualizują `updated_at` przy zmianach w tabelach, gdzie kolumna występuje.
- Dla unikalności nazw zadań mimo wielkości liter i spacji zalecany trigger normalizujący do kolumny `name_search` (`varchar`) przechowującej znormalizowaną wartość używaną w indeksie unikalnym.
- Dodatkowy trigger `time_entries` powinien weryfikować, że `started_at` i `ended_at`, po przeliczeniu na strefę użytkownika (`default_timezone`), mieszczą się w jednej dobie.
- Slowniki (`task_statuses`, `schedule_statuses`, `weekdays`, `task_colors`) należy zainicjalizować danymi startowymi (statusy, 16 kolorów, dni tygodnia).

