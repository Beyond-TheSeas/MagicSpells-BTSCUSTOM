# Build MagicSpells patch

## Build normal

From this directory, run:

```powershell
.\build-visual-patch.ps1
```

The script finds the highest `BTSCUSTOM-MagicSpells-Apliie-rebuilt-visual*.jar` version and uses it as the base. It never uses the generated `modern-particles` JAR as a base.

It then overlays:

- the mandatory BTS Visual2 and modern-dust classes;
- every Java source in `recovered-source\src\main\java` modified after the selected base JAR;
- every resource in `recovered-source\src\main\resources` modified after the selected base JAR.

The output is `BTSCUSTOM-MagicSpells-Apliie-rebuilt-modern-particles.jar`.

The build fails instead of silently dropping a changed source when that source does not compile. Fix the reported Java error first, then run the command again.

## Include an older changed file

The timestamp rule only includes files newer than the base JAR. Force an older source or resource with a path relative to its source root:

```powershell
.\build-visual-patch.ps1 `
  -ExtraSource 'com\nisovin\magicspells\spells\targeted\PainSpell.java' `
  -ExtraResource 'general.yml'
```

## Use a specific base JAR

```powershell
.\build-visual-patch.ps1 -OriginalJar 'C:\path\to\BTSCUSTOM-MagicSpells-Apliie-rebuilt-visual6.jar'
```

## Verify the output

```powershell
jar tf .\BTSCUSTOM-MagicSpells-Apliie-rebuilt-modern-particles.jar
Get-FileHash -Algorithm SHA256 .\BTSCUSTOM-MagicSpells-Apliie-rebuilt-modern-particles.jar
```

Deploy only the generated JAR, then fully restart the server. Do not use `/reload`.
