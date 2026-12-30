"""One resource pack with only the creatures: ModernArch's textures, and Fresh Animations for those that the ModernArch FA Extension covers.

Any other, animated, would be missing its eyes: Fresh Animations keeps them in parts of the texture that ModernArch leaves empty.
Only for one's own computer: neither pack may be shared changed.

    python creatures.py <folder with the three packs> <the pack to write.zip>
"""
import json
import os
import re
import sys
import zipfile

# What rotrBLOCKS already has a texture for, and is not a creature.
OBJECTS = {
    "equipment", "decorated_pot", "chest", "shield", "banner", "cushion", "boat", "chest_boat", "conduit", "end_crystal", "end_portal", "armorstand",
    "bell", "beacon", "enchantment", "experience", "lead_knot", "minecart", "fishing", "projectiles", "trident", "bed", "signs",
}
ANIMATED = re.compile(
    r"allay|bee|bee_stinger|(cold_|warm_)?(chicken|cow|pig)|mooshroom|sheep|sheep_wool|creeper|creeper_charge|enderman|evoker|pillager|vindicator"
    r"|illusioner|villager|wandering_trader|witch"
)
# Textures of Fresh Animations that ModernArch has none for.
EXTRAS = re.compile(r"(cow|bee|illager|villager|enderman|creeper|allay)/(?!.*baby)")
TEXTURES = "assets/minecraft/textures/entity/"


def open_pack(folder, start):
    return zipfile.ZipFile(os.path.join(folder, next(name for name in os.listdir(folder) if name.startswith(start))))


def main(folder, target):
    modern = open_pack(folder, "ModernArch v")
    extension = open_pack(folder, "ModernArch FA Extension")
    animations = open_pack(folder, "FreshAnimations_v")
    files = {}

    # The extension last: its textures replace those of ModernArch.
    for pack in (modern, extension):
        for name in pack.namelist():
            kind, _, texture = name.removeprefix(TEXTURES).partition("/")
            if name.startswith(TEXTURES) and texture.endswith((".png", ".mcmeta")) and kind not in OBJECTS:
                files[name] = pack.read(name)

    textures = {name.removeprefix(TEXTURES) for name in files}
    for name in animations.namelist():
        base, extension_name = os.path.splitext(name.rsplit("/", 1)[-1])
        texture = name.partition("/textures/entity/")[2]
        model = extension_name in (".jem", ".properties") and ANIMATED.fullmatch(base)
        extra = extension_name == ".png" and texture not in textures and EXTRAS.match(texture)
        if model or extra or extension_name == ".jpm":
            files[name] = animations.read(name)

    # Fresh Animations keeps part of its files in folders for each version, and its description says which.
    description = json.loads(animations.read("pack.mcmeta").decode("utf-8-sig"))
    description["pack"]["description"] = "Criaturas: ModernArch + Fresh Animations\nSolo para este PC"
    with zipfile.ZipFile(target, "w", zipfile.ZIP_STORED) as pack:
        pack.writestr("pack.mcmeta", json.dumps(description))
        pack.writestr("pack.png", modern.read("pack.png"))
        for name in sorted(files):
            pack.writestr(name, files[name])


if __name__ == "__main__":
    main(*sys.argv[1:])
