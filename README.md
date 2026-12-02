# SB QoL (Fabric 26.2)

Mod QoL client-side **modulaire et léger** pour Hypixel SkyBlock sur Minecraft `26.2`, conçu pour regrouper et ajouter facilement des correctifs pratiques au fil du temps sans impact sur les FPS.

## Prérequis
- **Minecraft :** `26.2`
- **Fabric Loader :** `>= 0.19.3`
- **Fabric API**
- **Fabric Language Kotlin**
- *(Optionnel)* **Mod Menu** pour ouvrir la configuration directement depuis la liste des mods.

## Fonctionnalités actuelles
- **Clic gauche sur les coffres de Powder (`Crystal Hollows` / `Crystal Nucleus`) :**
  - Convertit le clic gauche (y compris en gardant le clic gauche maintenu pendant le minage) sur les coffres (`Chest` / `Trapped Chest`) en interaction directe (`useItemOn`), pour ouvrir instantanément les coffres avec *Great Explorer* niveau 20 sans relâcher la pioche.
  - Empêche le cassage client du coffre et n'active pas la capacité clic droit de la pioche/drill.
  - Cooldown anti-spam de `1500 ms` par position de coffre (réinitialisé dès que le coffre disparaît).
  - Limité par défaut aux `Crystal Hollows` / `Crystal Nucleus` sur SkyBlock pour ne pas gêner sur ton île privée.

## Installation & Mises à jour automatiques
1. Télécharge `sb-qol-<version>.jar` depuis les [Releases GitHub](https://github.com/TomVernierFetu/sb-qol/releases).
2. Place le `.jar` dans le dossier `mods/` de ton instance Fabric `26.2`.
3. **Auto-updater intégré :** au démarrage du jeu, le mod vérifie en arrière-plan la dernière Release GitHub, télécharge les mises à jour dans `mods/`, nettoie l'ancien `.jar` et t'avertit dans le chat au lancement suivant.

## Commandes en jeu

| Commande | Effet |
| :--- | :--- |
| `/sbqol` | Ouvre l'interface graphique de configuration (`SB QoL`). |
| `/sbqol toggle` | Active ou désactive complètement le mod. |
| `/sbqol chest` | Active ou désactive le clic gauche sur les coffres de powder. |
| `/sbqol chonly` | Bascule entre *Crystal Hollows uniquement* et *Partout dans SkyBlock*. |
| `/sbqol update` | Vérifie immédiatement s'il y a une mise à jour sur GitHub Releases. |

## Options disponibles (`config/sb-qol.json`)
Modifiables via `/sbqol`, **Mod Menu** ou directement dans `config/sb-qol.json` :

- **Mod Active** (`enabled`) : active/désactive toutes les fonctionnalités du mod.
- **Clic Gauche Coffres Powder** (`leftClickPowderChests`) : ouvre les coffres au clic gauche en minant.
- **Crystal Hollows Uniquement** (`onlyCrystalHollows`) : limite le clic gauche sur les coffres aux Crystal Hollows / Crystal Nucleus.

## Compilation manuelle
```bash
./gradlew build
```
Le `.jar` compilé est généré dans `build/libs/`.
