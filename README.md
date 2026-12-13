# FrnlKT

Frontend Semantic UI Runtime (`Frnl`) for Kotlin / Android in the **ULTRST Armada** ecosystem.

## Responsibilities
- Attaches `ComponentState`, state-resolved events, and theme tokens directly to native UI components
- Attack/Sustain/Release (`EnvelopeSpec`) visual parameter contracts
- Runtime boundary validation via `FrnlRuntime`

## Layering
`GutKT` -> `KrnlKT` -> `FrnlKT` -> `KloksKT` -> `FloksKT` -> `SkipoKT`.

## Build & Test
```bash
gradle test --no-daemon
```
