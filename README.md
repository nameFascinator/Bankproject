# Bankprojekt — Java Banking System + JavaFX UI (HTW Berlin)

University project for **Programmierung 3 (HTW Berlin)**: a small banking system with an extensible domain model, a bank management layer, and a **JavaFX UI** (programmatic MVC + FXML variant).

## Features
- **Domain model:** accounts (multiple types with rules/validation), customers, `Geldbetrag` (money value object), exceptions.
- **Bank layer:** create/manage accounts via **factory abstraction** (`Kontofabrik` + specialized factories), basic analytics with Streams.
- **Standing orders:** recurring transfers via `ScheduledExecutorService`, restored after deserialization (`readObject`).
- **JavaFX UI:** reactive bindings (balance/lock state/customer data), input validation + user feedback (FXML controller).

## Tech stack
Java, JavaFX (FXML), MVC, Concurrency (Executors/Futures), Serialization, Streams, Design Patterns

## Run
- Configure **JavaFX** in your IDE
- Run **`KontoStarter`** (FXML UI entry point)

## Project structure (high level)
- `bankprojekt.basisdaten` — domain model (accounts/customers/money)
- `bankprojekt.verwaltung` — `Bank` management layer
- `bankprojekt.fabriken` — account factories
- `bankprojekt.oberflaeche` — JavaFX UI (MVC + FXML)

## Screenshots
Add images to `docs/` and link them here:
`![UI](docs/ui.png)`

## Notes
Educational project; persistence uses Java serialization (no database).
