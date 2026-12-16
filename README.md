# Buggs Zone

Project Zomboid 42.23 server configuration and original compatibility add-ons for the Buggs multiplayer group.

## Joining

Use the [Steam collection](https://steamcommunity.com/sharedfiles/filedetails/?id=3857430508). Steam downloads the server's selection on join. Keep Inventory Tetris off. For Viewpoint, enable ZombieBuddy, Viewpoint and Recoil & ADS before restarting, review the Java prompts and join the server. See [ViewSync](https://steamcommunity.com/sharedfiles/filedetails/?id=3857415756) for the optional client add-on. Avoid using two versions of the same mod.

## Server configuration

- [Server mod order](server/mods.txt) contains 205 enabled IDs. [Steam downloads](server/workshop.txt) contains 178 Workshop IDs. One download can supply multiple mods. Order within the two lists is independent.
- Preserve your own server settings and back up the world and A-Life data. Join each list with semicolons for the Mods and WorkshopItems settings. Never commit credentials, database files, player saves, private server settings or raw logs.
- Use the current UsefulBarrels variant. The MP-suffixed item is the legacy variant.
- [StalkerZ Emissions](https://steamcommunity.com/sharedfiles/filedetails/?id=3852109675) requires Moodle Framework. A server administrator manages emission scheduling in game. Make sure players know to find shelter when the warning starts.

## Creator roster

[Buggs Zone](https://steamcommunity.com/sharedfiles/filedetails/?id=3857428516) adds nine factions with two named residents each. Loners trade information with the Ecologists. Duty and Freedom disagree over access to the Zone. Clear Sky tracks storms, the Military holds crossings, and the Mercenaries move between clients. Bandits and Monolith start hostile. The server imports these records through A-Life Creator and skips future imports if any Buggs Zone record exists. Disabling the item leaves the records in the world. Remove or edit them in Creator.

Load [A-Life](https://steamcommunity.com/sharedfiles/filedetails/?id=3803984183) before [Voices](https://steamcommunity.com/sharedfiles/filedetails/?id=3839386402), then BuggsZone. The voice library supplies outlaw and survivor performances. Audio is not included in this repository.

## TV playback

[Working TVs](https://steamcommunity.com/sharedfiles/filedetails/?id=3821610732) provides playback. [KnoxCom Cable](https://steamcommunity.com/sharedfiles/filedetails/?id=3835184588) provides scheduled programming. Review the Java prompt, use a powered TV and select a KnoxCom station. Ordinary text broadcasts may have no video. Playback depends on external services and can contact media hosts directly from each player's PC.

## Testing

The isolated server copy reached startup, loaded 205 mod IDs, imported 9 factions and 18 profiles, reported 696 recordings and 12 voice profiles, loaded 42 channel files and shut down cleanly. This was a server smoke test. Client playback, all multiplayer interactions and long-running faction events still need in-game testing. Startup also logged an existing compatibility error with a third-party anti-cheat hook and warnings for map room IDs. No security controls were changed.

Run tests/verify.py with Python 3 and lupa installed. Pass the installed A-Life mod folder, the server Lua file, the official voice pack folder, and the Project Zomboid game folder as arguments. The harness calls the installed Creator record validators and replaces storage with an in-memory copy.

## Layout

Workshop/BuggsZone is the upload source. ViewSync contains the original Java source for the separate client compatibility item. Build with JDK 25 against the installed ZombieBuddy.jar and projectzomboid.jar. No third-party binaries or mod assets are bundled.
