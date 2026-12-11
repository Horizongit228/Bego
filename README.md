# Bego 0.10.0 — Connection Update
Normalized inventory icons with safe margins, representative red tab icons, localized color names, automatic stud-grid alignment relative to the selected part, body-surface stacking, side height alignment, Shift bypasses automatic alignment, R rotates, preview shares the server plan. Assembly lighting samples adjacent blocks. Existing IDs and saves unchanged. Java 21 / Fabric 1.21.1. In-game verification pending.

## 0.10.1
Smooth tiles are finishing surfaces: catalog placement on their upper face or resting directly on their top is rejected by the shared preview/server validation, including Shift mode. The legacy brick is blocked when directly targeting a tile top. Side and bottom placement remain available. Existing worlds are unchanged.

## 0.11.0 — Individual removal
Left-click intercepts vanilla mining for assemblies and legacy multipart bricks. Server raycast selects one piece, verifies permissions and removes all its UUID fragments, returning one item in survival. Empty-hand right click remains available. Gold selection outline replaces whole-section outline. Ordinary blocks keep vanilla mining. Explosion/commands remain whole-cell operations. In-game verification pending.

## 0.12.0 — Vehicles experimental
Creative-only assembler: select two opposite block corners, then click clear ground to spawn a driveable copy (original preserved). Shift-click resets. Requires 4 wheels, engine and seat; face-connected parts; up to 12×6×12 blocks and 2048 parts. Right-click vehicle to ride, WASD to drive, Shift to dismount, owner creative sneak-right-click empty vehicle to discard. Server-authoritative movement with gravity and conservative box collision; no real wheel physics or suspension yet. Vehicle parts use the existing construction engine. No survival conversion.
