# Bego 0.10.0 — Connection Update
Normalized inventory icons with safe margins, representative red tab icons, localized color names, automatic stud-grid alignment relative to the selected part, body-surface stacking, side height alignment, Shift bypasses automatic alignment, R rotates, preview shares the server plan. Assembly lighting samples adjacent blocks. Existing IDs and saves unchanged. Java 21 / Fabric 1.21.1. In-game verification pending.

## 0.10.1
Smooth tiles are finishing surfaces: catalog placement on their upper face or resting directly on their top is rejected by the shared preview/server validation, including Shift mode. The legacy brick is blocked when directly targeting a tile top. Side and bottom placement remain available. Existing worlds are unchanged.

## 0.11.0 — Individual removal
Left-click intercepts vanilla mining for assemblies and legacy multipart bricks. Server raycast selects one piece, verifies permissions and removes all its UUID fragments, returning one item in survival. Empty-hand right click remains available. Gold selection outline replaces whole-section outline. Ordinary blocks keep vanilla mining. Explosion/commands remain whole-cell operations. In-game verification pending.

## 0.12.0 — Vehicles experimental
Creative-only assembler: select two opposite block corners, then click clear ground to spawn a driveable copy (original preserved). Shift-click resets. Requires 4 wheels, engine and seat; face-connected parts; up to 12×6×12 blocks and 2048 parts. Right-click vehicle to ride, WASD to drive, Shift to dismount, owner creative sneak-right-click empty vehicle to discard. Server-authoritative movement with gravity and conservative box collision; no real wheel physics or suspension yet. Vehicle parts use the existing construction engine. No survival conversion.

## 0.13.0 — Vehicle upgrade
Three creative blueprint items spawn Compact, Pickup, Buggy vehicles on clear ground. Adds sport, diesel, electric motors and 4, 6, 12, 16 micro-unit wheels alongside existing 8. WASD driving and Space brake, steering smoothing, mass/power/torque handling, travel-driven wheel rotation, steering angle, axle spin, engine vibration. Blueprint runtime validation checks connectivity and overlaps; custom design supports all engines and wheels. Still experimental, no independent suspension or gear simulation.

## 0.14.0 — Vehicle handling & larger blueprints
Vehicle forward and steering use the seat's open side, including old designs. Client interpolates position, yaw, steering, wheel travel and RPM. Three redesigned multi-block chassis and larger wheels. Existing blueprints retain IDs. Layouts checked for bounding-box overlaps and connectivity before commit and again on use. No real suspension or independent wheel collision yet.

## 0.15.0 — Pixel Precision
Shift + placement snaps all axes to a 1/16 block grid rather than the stud grid. Pixel mover tool: right-click a face to translate the selected catalog part outward by one unit; Shift-right-click moves inward. Preview uses the same validation as the server. Preserves piece UUID, rotation and inventory; validates source/destination permissions and collisions before moving, including multi-cell parts. Legacy multipart brick and active vehicle entities are not movable with this tool.

## 0.16.0 — Direct editing and automatic axles
G/H move the targeted catalog piece outward/inward by one pixel without a tool; remappable keys. Old tool ID retained for saved inventories but hidden from creative tabs. Hold an axle and click the inner axial face of a wheel: nearest coaxial wheel determines exact gap (1–192 pixels), including across blocks. Shared placement preview and server collision validation; one axle item per fitted shaft. Variable dimensions are preserved in assembly NBT and vehicle design NBT, and rendered at the correct length. Moving wheels later does not automatically resize an existing shaft. Static constructions only for nudging. Existing vehicle designs fall back to original part dimensions.

## 0.17.0 — Vehicle Workshop
Aim vehicle assembler at any catalog part: connected face-neighbor scan, color bounding preview and mechanical counters. Right-click converts the component in place to a vehicle without leaving a duplicate. Shift-right-click inspects. Right-click a stationary empty owned vehicle with assembler (or sneak-right-click) restores editable parts, snapping yaw to nearest quarter-turn and positions to micro grid; rollback on failed conversion. Shift-right-click a blueprint builds editable static parts; normal click spawns vehicle. Creative-only workshop. Selection limit 2048 parts and 24×12×24 blocks. Speed action bar. Existing vehicle/part IDs retained. This is not a physics simulation of individual wheels.

## 0.18.0 — Mega Content
2398 manifest-generated variants across 180 forms, plus 1280 classic brick/plate/tile/step/slope size variants. New category tabs: technic, structure, bodywork, rounds, architecture, glazing, vehicle accessories, decor, figures. Shared cuboid definitions for rendered geometry and physical outlines; glass uses translucent textures. Three new engine types, three new wheel types, colored sport/truck seats integrate into existing vehicle simulation. Gear/fan/propeller spin visually on moving vehicles; other mechanisms and figures are static construction parts, not independently simulated. No functional doors, suspension, or electrical lights yet. Existing IDs retained.

## 0.19.0 — Performance overhaul
No catalog IDs removed. Shared model display transforms and minimal texture maps, one classic geometry generation pass per shape, incremental resource generation, bounded thread-local clipped geometry cache, immutable assembly render/collision snapshots, cached targeting boxes, bounded baked quad cache (vanilla untinted models only), cached vehicle render classification and physical parameters, throttled unchanged input (heartbeat every four ticks), reduced parked vehicle physics work, cached selection bounds and light samples, batched construction overlap checks. In-game profiling is still required; no FPS/TPS or RAM improvement claimed without measurements.
