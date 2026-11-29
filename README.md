# ARKAN CAD PRO V1.11

Android-first, offline-capable CAD and sewer-network field tool.

## Available in the current application

- Arabic CAD-style touch workspace with manual pipe and manhole placement.
- Pipe diameter presets: 250, 315, 400, 500, 600 and 700 mm, with layer-based colors.
- Manhole entry with GL and INV, automatic depth/type classification, and slope-based downstream INV calculation when pipe endpoints are snapped near manholes.
- Manhole schedule and quantity summaries, including pipe lengths by layer and estimated trench/manhole excavation.
- CSV, XLSX and PDF quantity reports.
- DXF import for supported entities: LINE, LWPOLYLINE, POLYLINE, CIRCLE, ARC, ELLIPSE and SPLINE. INSERT manhole recognition depends on block/layer naming; arbitrary nested blocks are not fully expanded.
- DWG import/export through bundled LibreDWG command-line converters. Real-world DWG compatibility still requires testing against the user's drawings.
- DXF and KML export. KML conversion assumes coordinates are UTM in the selected northern-hemisphere zone; default zone is 38N for Iraq. Select the correct zone and provide a valid UTM reference for manually drafted geometry.
- Desktop AutoCAD sample AutoLISP utility: `lisp/ARKAN_SEWER_TOOLS.lsp`.

## Important coordinate limitations

- CAD drawings can use local coordinates, arbitrary project grids, or georeferenced UTM coordinates. The app cannot infer an unknown coordinate reference system reliably.
- For correct KML placement, the drawing must contain valid UTM coordinates in the selected zone, or manual geometry must be tied to a known UTM reference point.
- Do not interpret screen pixels or arbitrary local drawing coordinates as geographic coordinates.
- UTM zone selection controls KML longitude conversion. The current workflow targets northern-hemisphere projects.

## AutoLISP compatibility

Selecting an LSP file on Android does not execute AutoLISP. The sample LSP is intended for desktop AutoCAD: use `APPLOAD`, then run `ARKANINFO` or `ARKANLEN`. A native AutoLISP interpreter compatible with arbitrary AutoCAD LISP files is not included.

## Build APK

1. Open the repository's **Actions** tab.
2. Select **ARKAN Android APK**.
3. Open the latest successful run.
4. Download the artifact named **ARKAN-CAD-PRO-stable-signed-apk**.
5. Extract the ZIP and install the signed APK on Android.

## Remaining validation work

- Test DWG import with representative customer drawings, including blocks, nested inserts, proxy objects, fonts and units.
- Add explicit local-grid/georeferencing workflows before generating KML from non-UTM drawings.
- Expand block expansion and support additional DXF entity types after reviewing real sample files.
- Verify quantities and manhole labels against surveyed project data.
- A successful APK build confirms packaging and compilation, not correctness for every DWG drawing.

## ARKAN CAD PRO engineering modules — development tracker

The following five workstreams are being completed in phases. A green APK build verifies compilation and packaging only; each module still needs field validation with real project files and surveyed values.

| Module | Current code baseline | Remaining development / validation |
|---|---|---|
| 1. Sewer network | Manual manhole entry, GL/INV fields, depth/type classification, pipe placement and endpoint-to-manhole matching exist. | Verify junction/corner placement, network connectivity, invert propagation, duplicate IDs, and end-to-end calculations on a real sewer drawing. |
| 2. Manhole schedule | On-screen schedule and CSV/XLSX/PDF reporting paths exist; rows include IDs, type, depth, GL/INV and coordinates. | Verify coordinate provenance, sorting/numbering, missing-value handling, full schedule export and totals against a sample project. |
| 3. Pipe lengths and slopes | Length totals by layer and diameter exist; endpoint INV values can be matched to manholes. | Connect the segment slope/direction calculation to every pipe row and drawing label; validate diameter/layer mapping and arrow direction. |
| 4. Earthworks, roads and buildings | Basic trench volume and manhole excavation estimates exist. | Integrate the new calculation engine into app screens/reports; add editable road layer dimensions and building element/rebar inputs; verify formulas against agreed measurement rules. |
| 5. DWG/DXF/KML and coordinates | LibreDWG converters, DXF parsing and KML generation exist. | Validate representative DWG/DXF files, block references, drawing units, local-grid georeferencing, UTM zone/hemisphere and exported placement in AlpineQuest. |

### Calculation engine added in this development branch

`EngineeringCalculations.kt` adds reusable validated calculations for:
- pipe segment slope and flow direction, plus length totals by layer and diameter;
- trench excavation, pipe displacement, bedding and backfill above bedding;
- road-layer area, compacted/loose volume and optional tonnage;
- rectangular building-member concrete, formwork and reinforcement weight.

These functions are a calculation foundation, not yet a completed user-facing module. The next integration phase must expose the inputs/results in the Android UI and connect them to reports. Building formwork formulas are simplified geometric estimates and must be checked against the project's measurement method before being used for payment quantities.
