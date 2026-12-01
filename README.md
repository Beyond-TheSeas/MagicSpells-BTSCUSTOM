# MagicSpells BTSCUSTOM

Fork de MagicSpells (nisovin) adapté à Beyond the Seas sur Minecraft 1.12.2. Dépôt : https://github.com/Beyond-TheSeas/MagicSpells-BTSCUSTOM Le code utile est dans `recovered-source`. Le script `build-visual-patch.ps1` recompile les classes et ressources modifiées par-dessus un jar de base et produit un jar `BTSCUSTOM-MagicSpells-Apliie-rebuilt-…`.

Adaptations visibles dans les sources : sorts de dégâts branchés sur l'implémentation 1.12.2, et contournement des dégâts MMOItems (`magicspells-pain-mmoitems-bypass`).

Ce dossier contient aussi une chaîne de compilation locale (Maven portable, Git portable, BuildTools, sources Bukkit, CraftBukkit et Spigot). Ces outils ne font pas partie du plugin et ne sont pas versionnés.

## Version

1.0, telle que déclarée dans `recovered-source/src/main/resources/plugin.yml`. Les jars locaux portent le préfixe `BTSCUSTOM`. API Bukkit déclarée : 1.12.

## Dépendances

Aucune dépendance obligatoire. Dépendances souples déclarées : GriefPrevention, Vault, ProtocolLib, WorldGuard, Residence, PowerNBT, LibsDisguises, NoCheatPlus, PlaceholderAPI, Citizens, GlowAPI, XGlow.

Auteurs d'origine : nisovin, TheComputerGeek2, Chronoken.
