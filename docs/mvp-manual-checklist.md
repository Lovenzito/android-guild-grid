# MVP Manual Checklist - Guild Grid

## Objective

Validate the current end-to-end MVP of Guild Grid after the core table, persistence, template, checklist, export and sharing work.

This checklist proves that the app can:

- Create blank tables and template tables.
- Persist local data with Room/SQLite.
- Open tables in view mode by default.
- Enter and leave edit mode intentionally.
- Edit cells, rows and columns.
- Use boolean columns as checkboxes.
- Render checklist-like tables as checklists.
- Delete rows, columns and tables with safe confirmation where needed.
- Share tables as TXT, CSV and PDF through the Android share sheet.

## Commits included

- `dc590c3 test: add phase 3 persistence checklist`
- `063b76d feat: persist row deletions`
- `1a043c4 feat: persist column deletions`
- `414b44c fix: remove duplicated table card footer`
- `e938a89 fix: hide duplicate create action on empty home`
- `78595d8 feat: confirm table deletion`
- `b53f61e fix: make table edit header scroll with content`
- `e2b8d01 feat: add boolean columns to tables`
- `060a27f fix: refine table editor actions and labels`
- `124fae2 fix: align edit and done table actions`
- `f794cda feat: create real tables from templates`
- `711970f feat: render boolean text tables as checklist`
- `8d99fe4 feat: add table text formatter`
- `cb9f8b2 feat: share table as text`
- `1c4f551 feat: export table to csv`
- `b070c53 feat: export table to pdf`

## Build validation

- [x] `assembleDebug` completes successfully.
- [x] App installs on emulator or device.
- [x] App opens without crashing.
- [x] Home screen appears.
- [x] No obvious UI overlap appears on first launch.

## Manual tests

### Home

- [x] Empty state appears when there are no tables.
- [x] Empty Home shows only one primary create action.
- [x] "+ Nova tabela" opens the create table screen.
- [x] Created tables appear on Home after returning.
- [x] Existing table cards show name, type and summary.
- [x] Tapping a table card opens the correct table.
- [x] Tapping "Excluir" on a table asks for confirmation.
- [x] Confirming table deletion removes the table from Home.
- [x] Canceling table deletion keeps the table.

### Blank table creation

- [x] Open create table screen.
- [x] Blank create action starts disabled with an empty name.
- [x] Typing a name enables "Criar em branco".
- [x] Creating a blank table opens the table screen.
- [x] Blank table starts with one column and one row.
- [x] Returning to Home shows the new blank table.
- [x] Closing and reopening the app keeps the table.

### Template creation

- [x] Create "Nota rapida" from template.
- [x] Create "Checklist" from template.
- [x] Create "Compras" from template.
- [x] Create "Inventario" from template.
- [x] Create "Controle financeiro" from template.
- [x] Create "Estoque simples" from template.
- [x] Each template creates real persisted columns.
- [x] Each created template opens the table screen.
- [x] Returning to Home shows each created template table.
- [x] Closing and reopening the app keeps all template tables.

### View and edit modes

- [x] Opening a table starts in view mode.
- [x] "Editar" enters edit mode.
- [x] "Feito" returns to view mode.
- [x] Android back in edit mode returns to view mode.
- [x] Android back in view mode returns to Home.
- [x] Header actions stay aligned in view mode.
- [x] Header actions stay aligned in edit mode.
- [x] Edit controls scroll with the table content when needed.

### Cell editing and persistence

- [x] Edit a text cell.
- [x] Tap "Feito".
- [x] Reopen the table.
- [x] Edited text remains saved.
- [x] Close and reopen the app.
- [x] Edited text remains saved.
- [x] Empty text cells render with a readable fallback.

### Rows

- [x] Add a row.
- [x] Edit a cell in the new row.
- [x] Tap "Feito".
- [x] Reopen the table.
- [x] New row remains saved.
- [x] New row value remains saved.
- [x] Delete a row.
- [x] Tap "Feito".
- [x] Reopen the table.
- [x] Deleted row does not return.

### Columns

- [x] Rename a text column.
- [x] Tap "Feito".
- [x] Reopen the table.
- [x] Renamed column remains saved.
- [x] Add a text column.
- [x] Edit a cell in the new text column.
- [x] Reopen the table.
- [x] New text column and value remain saved.
- [x] Add a checkbox column.
- [x] Toggle at least one checkbox.
- [x] Reopen the table.
- [x] Checkbox values remain saved.
- [x] Delete a column.
- [x] Reopen the table.
- [x] Deleted column and its cells do not return.

### Checklist rendering

- [x] Checklist template opens as a checklist in view mode.
- [x] Checklist item checkbox can be toggled in view mode.
- [x] Checklist item state persists after reopening the table.
- [x] A custom table with exactly one checkbox column and one text column renders as checklist.
- [x] Adding a third column to that custom table returns it to compact table rendering.
- [x] Checkbox cells in compact table rendering stay centered.

### Quick note rendering

- [x] Quick note template opens in a note-like view.
- [x] Empty quick note content shows a readable fallback.
- [x] Edited quick note content persists after reopening the table.

### Compact table rendering

- [x] Shopping table renders as compact table.
- [x] Inventory table renders as compact table.
- [x] Finance table renders as compact table.
- [x] Stock table renders as compact table.
- [x] Wide tables can be horizontally scrolled.
- [x] Tall tables can be vertically scrolled.

### TXT sharing

- [x] Open a normal table with data.
- [x] Tap "Compartilhar como TXT".
- [x] Android share sheet opens.
- [x] Shared TXT file has a readable file name.
- [x] Shared TXT content includes the table title.
- [x] Shared TXT content respects column order.
- [x] Shared TXT content respects row order.
- [x] Checklist TXT uses checklist-style markers.
- [x] Empty rows or blank cells have readable fallbacks.

### CSV sharing

- [x] Open a normal table with data.
- [x] Tap "Compartilhar como CSV".
- [x] Android share sheet opens.
- [x] Shared CSV file has a readable file name.
- [x] CSV includes column headers.
- [x] CSV respects column order.
- [x] CSV respects row order.
- [x] CSV opens in a spreadsheet app.
- [x] Values with comma, quote or line break remain valid CSV.
- [x] Boolean values export consistently.

### PDF sharing

- [x] Open a normal table with data.
- [x] Tap "Compartilhar como PDF".
- [x] Android share sheet opens.
- [x] Shared PDF file has a readable file name.
- [x] PDF opens in a PDF viewer.
- [x] PDF includes the table title.
- [x] PDF includes column headers.
- [x] PDF respects column order.
- [x] PDF respects row order.
- [x] PDF remains readable for a small table.
- [x] PDF does not crash on empty rows or blank cells.

### Stability edge cases

- [x] Create a table with a very short name.
- [x] Create a table with a long name.
- [x] Create a table with spaces and symbols in the name.
- [x] Share TXT from a table with a long name.
- [x] Share CSV from a table with a long name.
- [x] Share PDF from a table with a long name.
  - Achado corrigido: o titulo longo do PDF quebrava fora da area util da pagina.
- [x] Delete the last visible table.
- [x] Home returns to empty state.
- [x] Rotate device or emulator if orientation is enabled.
- [x] App does not lose saved data after process restart.

## Known limitations

These are intentionally postponed:

- No search yet.
- No favorites yet.
- No duplicate table action yet.
- No trash/restore flow yet.
- No folders yet.
- No manual backup/restore yet.
- No automated tests for the MVP flow yet.
- Export/share failures still have limited user-facing feedback.
- `MockTableColumn` and `MockTableRow` names still represent real UI models and should be renamed later.

## Notes

This checklist is the stabilization gate before starting the organization phase.

If a core MVP flow fails here, fix it before adding search, favorites, duplicate, trash or folders.
