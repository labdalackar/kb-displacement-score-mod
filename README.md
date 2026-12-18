# Knockback Meter (Fabric, Minecraft 1.21.11)

Client-side mod. Hit a mob or player and it shows how many blocks they got knocked back.

- Optional: rolling average of your last N hits (2-50)
- Optional: knockback angle in degrees (0 = straight away from where you were looking, R/L = to your right/left)
- Settings in Mod Menu (Mods > Knockback Meter > Config), saved to `config/knockbackmeter.json`
- Output on the action bar or in chat

Requires Fabric Loader 0.18+, Fabric API, Java 21. Mod Menu is optional.

## Build

    gradle wrapper --gradle-version 9.2   # first time only, creates ./gradlew
    ./gradlew build

The jar ends up in `build/libs/knockbackmeter-1.0.0.jar` (not the `-sources` one). Put it in `.minecraft/mods`.

## Notes

- Distance is horizontal, measured from where the target stood when you hit until it stops moving (max 1.25 s).
- Only hits that actually damage the target count (it must flash red).
- If the target is also walking or being hit by someone else, that movement is included.
