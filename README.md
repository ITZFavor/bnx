# PARALLAX (Fabric, Minecraft 1.21.1)
*The world isn't broken. You're just seeing it differently.*

## Build
JDK 21. Run `gradle wrapper --gradle-version 8.12` once, then `./gradlew build`.
Jar: build/libs/parallax-1.0.0.jar (needs Fabric API). `./gradlew runClient` to test.

## Content
Surface anomalies (about 1 per 80 chunks): Closet (3x3 shed whose back wall is a door),
lone doorway, floating island, Echo Arches (7 identical arches, one with a cracked brick),
Drift doorway (one-way door to a fixed far-off spot).

Interiors (dimension parallax:interior, built on first entry): Hall (31x30, pillared, 3 drift doors),
Corridor (repeats every 16 blocks; you are silently slid back so it never ends), Pool (tiled, waist-deep).

The Tall Figure (parallax:void_figure): fully black, silent, harmless. In ~35% of surface anomalies
and ~55% of interiors. Look at it ~3.5s or come within 5 blocks and it vanishes in smoke.

Items: Threshold, Drift Door, Tall Figure Spawn Egg.
Command (op): /parallax enter [hall|corridor|pool]

Anomalies only generate in new chunks. Placed Threshold blocks work anywhere.
