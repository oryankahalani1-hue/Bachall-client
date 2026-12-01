# Bachall Client (Fabric, Minecraft 1.21.11)

Client-side mod with a module-card menu, per-module settings, profiles and a drag-and-drop HUD layout editor.

- **Right Shift**: open the module menu (rebindable in Controls)
- **Edit HUD Layout**: drag any enabled element where you want it; positions are saved to `config/bachall_editor.json`
- **Menu tabs**: Mods (card grid with filters + search; click a switch to toggle, click a card for its settings), Settings, Profiles (3 save slots)
- Modules: FPS, Coordinates, CPS, Keystrokes, Clock, Direction, Speedometer
- **Styled title screen**: gradient + drifting particles, animated pixel logo, hover-animated buttons. Toggle it and the particles in the menu (Right Shift in game, or *Bachall Settings* on the title screen).
- **Visuals**: animated menu with sliding toggles, chroma/solid accent themes (click *Theme* in the menu), accent-bar HUD elements, keys that light up and fade, and snap guides in the layout editor

## Build
1. Install JDK 21.
2. Generate the Gradle wrapper once: `gradle wrapper --gradle-version 9.2.1`
   (or copy gradlew + gradle/ from the official Fabric example mod).
3. `./gradlew build` -> jar in build/libs/
4. Put the jar and Fabric API (1.21.11) in your mods folder, or `./gradlew runClient` to test.

## Add a module
Extend `TextModule` (one line of text) or `Module` (custom drawing), then add it to the list in
`ModuleManager`. It appears in the menu and the layout editor automatically.

## Build without installing anything (GitHub)
1. Create a new GitHub repo and upload the contents of this folder (including the hidden `.github` folder).
2. Open the **Actions** tab -> **Build mod** -> wait for the green check.
3. Open the finished run and download the **bachall-editor-jar** artifact. Use the jar named `bachall-editor-1.0.0.jar`
   (not the `-sources` one) in your mods folder, together with Fabric API for 1.21.11.
