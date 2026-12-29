# zlxzzy visuals 0.1.0 (Fabric, Minecraft 1.21.4)

Stan: kod źródłowy, jeszcze NIE skompilowany i nie uruchomiony w grze.

## Jak zbudować plik .jar
A) Na komputerze: zainstaluj JDK 21 i Gradle 8.11, w folderze projektu uruchom `gradle build`.
B) Na GitHubie: wrzuć cały folder (razem z `.github`) do repozytorium, zakładka Actions,
   workflow "build", pobierz artefakt z jarem.

Jar (ten bez `-sources`) z `build/libs/` wrzuć do `mods/` razem z Fabric API.
Potrzebny jest Fabric Loader dla 1.21.4. Menu: RIGHT SHIFT.

## Co działa w tej wersji (w kodzie)
Menu z 50 kategoriami, wyszukiwarka, ON/OFF, suwaki, bindy, Reset, ukrywanie, opisy,
kolor menu, Toggle All, Panic Mode, zapis ustawień.
Moduły: Particle Effects, Hit Effects, Critical Effects, Fire Visuals (niższy ogień),
FOV Effects, Screen Effects, HUD Visuals, Crosshair Visuals, Trail Effects, Footstep Effects.

Pozostałe 40 kategorii ma w menu etykietę "Wkrótce".

Własny celownik zastępuje też vanillowy wskaźnik siły ataku.

## Lista testów po zbudowaniu
1. RIGHT SHIFT otwiera i zamyka menu.
2. Bind modułu: ustaw, użyj w grze, ESC anuluje, DELETE usuwa.
3. Po restarcie gry ustawienia zostają.
4. Włącz po kolei 10 działających modułów.
