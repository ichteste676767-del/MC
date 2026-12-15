# Cozy Pixel Mod (Tanne) – so bekommst du die fertige Mod

1. Auf github.com einloggen (kostenloses Konto reicht) → oben rechts "+" → "New repository".
   Name z. B. cozy-pixel-mod, auf "Public" lassen → "Create repository".
2. Auf der neuen Seite auf "uploading an existing file" klicken.
3. Den ENTPACKTEN Ordner-Inhalt (alles in CozyPixelMod, auch den Ordner .github) reinziehen → "Commit changes".
   Tipp: Wenn der Ordner .github nicht mit hochgeladen wird (versteckter Ordner), lege die Datei per
   "Add file → Create new file" mit dem Namen .github/workflows/build.yml an und kopiere den Inhalt rein.
4. Oben auf den Reiter "Actions" → dort läuft "Mod bauen" (ca. 3–5 Minuten).
5. Grüner Haken → draufklicken → unten bei "Artifacts" auf "cozy-pixel-mod" klicken → ZIP entpacken.
   Darin liegt die .jar-Datei: Das ist deine Mod. Die kommt in den Mods-Ordner vom NoRisk Client.
6. Roter Haken (Fehler)? Klick drauf, kopiere die rote Fehlermeldung und schick sie Claude.

Benötigt im Client: Fabric API (ist beim NoRisk Client meist schon dabei).
