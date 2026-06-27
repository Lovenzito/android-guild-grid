# Phase 3 Persistence Checklist — Guild Grid

## Objective

Validate the first real persistence layer of Guild Grid using Room and SQLite.

This phase proves that the app can create, observe, open and edit real local tables, instead of relying only on mock data.

## Commits included

- `chore: add room dependencies`
- `feat: add room entities`
- `feat: add room database`
- `fix: apply safe drawing insets to app screens`
- `feat: add table dao`
- `feat: add table structure daos`
- `feat: add database provider`
- `feat: add table repository`
- `feat: add table aggregate repository methods`
- `feat: add create blank table transaction`
- `feat: add create blank table use case`
- `chore: add lifecycle viewmodel dependencies`
- `feat: add create table view model`
- `feat: connect create table screen to view model`
- `feat: observe real tables on home`
- `feat: observe real table detail`
- `fix: show friendly row labels in table editor`
- `feat: persist cell edits`
- `feat: persist column renames`
- `feat: persist row additions`
- `feat: persist column additions`

## Persistence architecture validated

- [ ] Room dependencies compile correctly.
- [ ] KSP/Room code generation works.
- [ ] `TableEntity` exists.
- [ ] `ColumnEntity` exists.
- [ ] `RowEntity` exists.
- [ ] `CellEntity` exists.
- [ ] `GuildGridDatabase` registers all entities.
- [ ] `TableDao` works.
- [ ] `ColumnDao` works.
- [ ] `RowDao` works.
- [ ] `CellDao` works.
- [ ] `GuildGridDatabaseProvider` creates the database instance.
- [ ] `TableRepository` coordinates table operations.
- [ ] UseCases call repository methods.
- [ ] ViewModels expose UI state from real data.

## Manual tests

### App startup

- [ ] App opens without crashing.
- [ ] Home screen appears.
- [ ] Empty state appears when there are no tables.

### Create blank table

- [ ] Tap "+ Nova tabela".
- [ ] Type a table name.
- [ ] Tap "Criar em branco".
- [ ] App creates a real table in Room.
- [ ] App navigates to the created table.
- [ ] Created table appears in Home after returning.

### Open real table

- [ ] Opening a real table shows the saved table name.
- [ ] Opening a real table shows the initial column.
- [ ] Opening a real table shows the initial row/cell.

### Persist cell edits

- [ ] Edit the first cell.
- [ ] Tap "Feito".
- [ ] Return to Home.
- [ ] Reopen the table.
- [ ] Edited cell value is still saved.
- [ ] Close and reopen the app.
- [ ] Edited cell value is still saved.

### Persist column renames

- [ ] Rename "Coluna 1".
- [ ] Tap "Feito".
- [ ] Return to Home.
- [ ] Reopen the table.
- [ ] Column name is still saved.
- [ ] Close and reopen the app.
- [ ] Column name is still saved.

### Persist row additions

- [ ] Add a new row.
- [ ] Edit a cell in the new row.
- [ ] Tap "Feito".
- [ ] Return to Home.
- [ ] Reopen the table.
- [ ] New row still exists.
- [ ] New row value is still saved.

### Persist column additions

- [ ] Add a new column.
- [ ] Edit a cell in the new column.
- [ ] Tap "Feito".
- [ ] Return to Home.
- [ ] Reopen the table.
- [ ] New column still exists.
- [ ] New column value is still saved.

## Known limitations

These are intentionally postponed:

- No delete row action yet.
- No delete column action yet.
- No delete table action yet.
- No real templates persisted yet.
- Template cards still create mock template tables.
- Table view/edit UI still needs polish.
- No export/share yet.
- No backup/restore yet.
- No automated tests yet.
- No dependency injection framework yet.
- No Room schema export yet.

## Notes

The current persistence layer validates the core table model:

- Table
- Column
- Row
- Cell

The app now stores real local data using SQLite through Room.

The next technical steps are deletion flows, real templates, and UI polish around table editing.