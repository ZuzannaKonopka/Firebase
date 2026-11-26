# **Firebase w Androidzie – materiały do warsztatu**

Projekt jest już skonfigurowany z chmurą (**Firebase-demo**, baza Firestore z wgranymi regułami `firestore.rules`) i podzielony na **3 gałęzie (branches)** w tym repozytorium:

- **`main`** - gotowa aplikacja pokazowa (`demo`)  Firestore i FCM (Kotlin + Compose, pakiet `pl.zpsm.firebaselab`).
- **`zadania-starter`** - szkielet dla studentów z miejscami `TODO`.
- **`zadania-rozwiazanie`** - gotowe rozwiązanie zadań (do omówienia na koniec).

*(Uwaga: W każdej gałęzi musi znajdować się plik `google-services.json` w folderze `app/`).*

---

## 1. Przygotowanie środowiska i aplikacji

1. Upewnij się, że w Android Studio masz wybraną gałąź **`main`** i kliknij **Run 'app'** (emulator musi mieć obraz **Google Play** i Android 13+).
2. W Android Studio otwórz **Logcat**, filtruj po **`FCM`** i skopiuj token z linijki `Token: ...`.
3. W konsoli Firebase (**Firebase-demo**) przejdź do **Messaging → New campaign → Notifications**:
   - Wpisz dowolny tytuł i treść → **Next**.
   - **Target:** wybierz **Topic** i wpisz **`zpsm_lab`** → **Next**.
   - Przejdź do **Additional options** → w **Custom data** wpisz Key: **`action`**, Value: **`refresh`**.
   - Kliknij **Save as draft** (wersja robocza gotowa do wysłania).

---

## 2. Demo Firestore (gałąź `main`)

1. Uruchom aplikację, wpisz token i otwórz aplikację `FirebaseLab`
2. Wpisz dowolną nazwę → **Dodaj** → dokument pojawia się w `groups/demo/items` (czas `createdAt` nadaje serwer).
3. Edytuj `name` lub `done` bezpośrednio w konsoli Firebase → lista w aplikacji aktualizuje się natychmiast (`snapshots()`).
4. **Interakcja:** Kliknięcie elementu zmienia `done` (`update`), długie przytrzymanie usuwa element (`delete`).
5. **Tryb offline:** Włącz w emulatorze tryb samolotowy → dodaj 2 elementy (mają status *„oczekuje na serwer”*) → wyłącz tryb samolotowy → dane same synchronizują się z bazą.
6. **Reguły bezpieczeństwa:** Wejdź w **Firestore → Rules → Rules Playground** (typ `create`, ścieżka `groups/demo/items/test`):
   - Dane `{"name": ""}` → **Denied**
   - Dane `{"name": "Mleko"}` → **Allowed**

> **Wnioski:** Brak ręcznego odświeżania listy, domyślny cache offline, reguły `Rules` jako jedyna ochrona danych.

---

## 3. Demo FCM – powiadomienia push (gałąź `main`)

1. Uruchom aplikację, wpisz token i zostań na głównym widoku
2. W Firebase wejdź do **Messaging** i wyślij przygotowany szkic kampanii (lub użyj **Send test message** ze skopiowanym tokenem) → powiadomienie wyświetla **system Androida**.
3. Otwórz apkę → wyślij ponownie → wiadomość wpada do `onMessageReceived()`, buduje powiadomienie z **naszego kodu**, a dane `action = refresh` wywołują Toast `FCM: action=refresh`.
4. Widać na dole ekranu telefonu dymek (Toast) FCM: action=refresh, a w Logcat pojawią się odebrane dane – tym razem wiadomość przechwycił nasz własny kod (MyMessagingService)

> **Wnioski:** Różnica między `notification` a `data`, rola tokenu, kanały powiadomień oraz wymóg zgody od Androida 13.

---

## 4. Część praktyczna – zadania dla studentów

### Przygotowanie
1. Udostępnij studentom gałąź **`zadania-starter`** (wraz z plikiem `google-services.json`).
2. Wyświetl kolekcję **`groups`** w Firestore.

### Zadanie 1 – Firestore
Pliki: `Config.kt` (ustaw `GROUP` na swój nick) oraz `ItemsRepository.kt`:
- **TODO 1.1:** `add()` – zapis `Item(name = name)` do `groups/{GROUP}/items` z `.await()`.
- **TODO 1.2:** `observe()` – nasłuch przez `orderBy("createdAt", DESCENDING).snapshots().map { it.toObjects<Item>() }`.
- **Bonus:** `toggle()` – `update("done", !item.done)`.

### Zadanie 2 – FCM
Pliki: `MainActivity.kt` oraz `MyMessagingService.kt`:
- **TODO 2.1:** Prośba o zgodę `POST_NOTIFICATIONS` (API 33+), `subscribeToTopic("zpsm_lab")`, logowanie tokenu.
- **TODO 2.2:** Budowa i wyświetlenie powiadomienia `NotificationCompat` na kanale `lab` w `onMessageReceived()`.
- **Bonus:** Obsługa `action = refresh` → `LabEvents.refresh.tryEmit(Unit)` + Toast w UI.

*(Pełne rozwiązanie znajduje się na gałęzi **`zadania-rozwiazanie`**).*

---
