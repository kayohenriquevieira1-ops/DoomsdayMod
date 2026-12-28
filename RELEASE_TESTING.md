# Release testing checklist

Do not publish a stable release until these checks pass on the exact candidate JAR.

## Environment
- [ ] Minecraft Java Edition 1.20.1.
- [ ] Forge 47.3.10 or newer in the 1.20.1 line.
- [ ] Java 17.
- [ ] Test with the mod alone, then with a small representative mod set.
- [ ] Record the exact JAR filename and SHA-256 checksum.

## Startup and content
- [ ] Client starts without errors or missing registry entries.
- [ ] Dedicated server starts without client-only class errors.
- [ ] All four armour sets appear in the creative tab.
- [ ] Stormbreaker and Vibranium Shield have correct names, icons and models.
- [ ] Brazilian Portuguese and English translations load.

## Armour and rendering
- [ ] Equip each full set in first- and third-person.
- [ ] Inspect every armour slot on both player model variants.
- [ ] Confirm the player's skin does not show through opaque suit areas.
- [ ] Check textures, overlays, clipping, held-item pose and inventory preview.

## Abilities and items
- [ ] Ability key is visible and configurable in Controls.
- [ ] Test every set ability with the full set equipped.
- [ ] Test cooldowns, effects, particles, sounds and damage.
- [ ] Test Stormbreaker and Vibranium Shield behaviour.
- [ ] Confirm important effects are authoritative on the server.

## Multiplayer
- [ ] Test two clients on a dedicated Forge server.
- [ ] Confirm projectile movement and impacts are synchronised.
- [ ] Confirm damage and effects are applied server-side.
- [ ] Check disconnect/reconnect and death/respawn.

## Packaging and publication
- [ ] CI passes on the exact release commit.
- [ ] JAR contains mods.toml, assets and language files.
- [ ] JAR filename and in-mod version match the release tag.
- [ ] CurseForge game version, Forge loader and categories are correct.
- [ ] Project icon and gameplay screenshots are ready.
- [ ] Changelog matches the actual JAR.
- [ ] Third-party IP and distribution permissions have been reviewed.

Attach logs and screenshots to failed checks. CI compilation alone is not a substitute for this checklist.
