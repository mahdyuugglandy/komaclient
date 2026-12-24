# KOMA CLIENT — PvP Edition (Minecraft Forge 1.8.9)

**ENTER A DIFFERENT WORLD.**

A real, client-side-only **Minecraft Java 1.8.9** Forge mod built for BedWars & PvP with a dark purple aesthetic, full `Right Shift` ClickGUI, drag-and-drop HUD Editor, customizable Crosshair, BedWars scoreboard/inventory tools, Profiles, Themes, and atomic JSON configuration.

## Specifications
- **Mod ID:** `koma`
- **Version:** `1.0.0`
- **Minecraft:** `1.8.9`
- **Forge:** `11.15.1.2318`
- **Java:** `Java 8 (JDK 1.8)`
- **Package:** `com.koma.client`
- **Side:** Client-side only (no server plugin required)

## Installation (After Building JAR)
1. Install **Minecraft Forge 1.8.9 (`11.15.1.2318`)**.
2. Locate your Minecraft `mods` folder:
   - Windows: `%appdata%\.minecraft\mods`
   - Linux: `~/.minecraft/mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
3. Copy `KOMA-CLIENT-1.0.0.jar` into the `mods` folder.
4. Launch Minecraft with the Forge 1.8.9 profile.
5. Press **`Right Shift`** in-game to open the KOMA ClickGUI (`Right Alt` toggles HUD, `Right Ctrl` opens HUD Editor).

## Building `KOMA-CLIENT-1.0.0.jar`

### Option A — GitHub Actions (Recommended, Zero Local Setup)
1. Push this `KOMA-CLIENT/` folder to a GitHub repository.
2. Open the **Actions** tab and run **Build KOMA CLIENT 1.8.9 JAR** (or push a tag like `v1.0.0`).
3. Download `KOMA-CLIENT-1.0.0.jar` from the build Artifacts or GitHub Releases!

### Option B — Local Build (Requires Java 8 + Gradle 4.10.3)
```bash
gradle setupDecompWorkspace
gradle clean build
```
Output JAR:
```
build/libs/KOMA-CLIENT-1.0.0.jar
```

## Configuration Files
Saved atomically inside `config/koma/`:
- `main.json` — Mod version & active profile
- `hud.json` — Position, scale, opacity, border, background & shadow per element
- `modules.json` — Enabled state & typed settings for all 20 modules
- `profiles.json` — `KOMA DEFAULT`, `KOMA BEDWARS`, `KOMA PVP`, `KOMA MINIMAL` + custom exports
- `keybinds.json` — Rebound key codes
- `theme.json` — Active theme (`Purple Void`, `Dark Galaxy`, `Neon Violet`, `Midnight`, `Minimal Purple`), accent & logo toggle

Corrupt JSON files are preserved untouched and safely fall back to defaults without crashing Minecraft.

## Fair Play Guarantee
KOMA CLIENT contains **only** visual, informational, and customization utilities. It strictly excludes KillAura, Aim Assist, AutoClicker, Reach, Velocity/Anti-KB, Scaffold, X-Ray, ESP, hidden entity radar, packet manipulation, and automated inventory/combat actions.
