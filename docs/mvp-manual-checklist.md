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

- [ ] `assembleDebug` completes successfully.
- [ ] App installs on emulator or device.
- [ ] App opens without crashing.
- [ ] Home screen appears.
- [ ] No obvious UI overlap appears on first launch.

## Manual tests

### Home

- [ ] Empty state appears when there are no tables.
- [ ] Empty Home shows only one primary create action.
- [ ] "+ Nova tabela" opens the create table screen.
- [ ] Created tables appear on Home after returning.
- [ ] Existing table cards show name, type and summary.
- [ ] Tapping a table card opens the correct table.
- [ ] Tapping "Excluir" on a table asks for confirmation.
- [ ] Confirming table deletion removes the table from Home.
- [ ] Canceling table deletion keeps the table.

### Blank table creation

- [ ] Open create table screen.
- [ ] Blank create action starts disabled with an empty name.
- [ ] Typing a name enables "Criar em branco".
- [ ] Creating a blank table opens the table screen.
- [ ] Blank table starts with one column and one row.
- [ ] Returning to Home shows the new blank table.
- [ ] Closing and reopening the app keeps the table.

### Template creation

- [ ] Create "Nota rapida" from template.
- [ ] Create "Checklist" from template.
- [ ] Create "Compras" from template.
- [ ] Create "Inventario" from template.
- [ ] Create "Controle financeiro" from template.
- [ ] Create "Estoque simples" from template.
- [ ] Each template creates real persisted columns.
- [ ] Each created template opens the table screen.
- [ ] Returning to Home shows each created template table.
- [ ] Closing and reopening the app keeps all template tables.

### View and edit modes

- [ ] Opening a table starts in view mode.
- [ ] "Editar" enters edit mode.
- [ ] "Feito" returns to view mode.
- [ ] Android back in edit mode returns to view mode.
- [ ] Android back in view mode returns to Home.
- [ ] Header actions stay aligned in view mode.
- [ ] Header actions stay aligned in edit mode.
- [ ] Edit controls scroll with the table content when needed.

### Cell editing and persistence

- [ ] Edit a text cell.
- [ ] Tap "Feito".
- [ ] Reopen the table.
- [ ] Edited text remains saved.
- [ ] Close and reopen the app.
- [ ] Edited text remains saved.
- [ ] Empty text cells render with a readable fallback.

### Rows

- [ ] Add a row.
- [ ] Edit a cell in the new row.
- [ ] Tap "Feito".
- [ ] Reopen the table.
- [ ] New row remains saved.
- [ ] New row value remains saved.
- [ ] Delete a row.
- [ ] Tap "Feito".
- [ ] Reopen the table.
- [ ] Deleted row does not return.

### Columns

- [ ] Rename a text column.
- [ ] Tap "Feito".
- [ ] Reopen the table.
- [ ] Renamed column remains saved.
- [ ] Add a text column.
- [ ] Edit a cell in the new text column.
- [ ] Reopen the table.
- [ ] New text column and value remain saved.
- [ ] Add a checkbox column.
- [ ] Toggle at least one checkbox.
- [ ] Reopen the table.
- [ ] Checkbox values remain saved.
- [ ] Delete a column.
- [ ] Reopen the table.
- [ ] Deleted column and its cells do not return.

### Checklist rendering

- [ ] Checklist template opens as a checklist in view mode.
- [ ] Checklist item checkbox can be toggled in view mode.
- [ ] Checklist item state persists after reopening the table.
- [ ] A custom table with exactly one checkbox column and one text column renders as checklist.
- [ ] Adding a third column to that custom table returns it to compact table rendering.
- [ ] Checkbox cells in compact table rendering stay centered.

### Quick note rendering

- [ ] Quick note template opens in a note-like view.
- [ ] Empty quick note content shows a readable fallback.
- [ ] Edited quick note content persists after reopening the table.

### Compact table rendering

- [ ] Shopping table renders as compact table.
- [ ] Inventory table renders as compact table.
- [ ] Finance table renders as compact table.
- [ ] Stock table renders as compact table.
- [ ] Wide tables can be horizontally scrolled.
- [ ] Tall tables can be vertically scrolled.

### TXT sharing

- [ ] Open a normal table with data.
- [ ] Tap "Compartilhar como TXT".
- [ ] Android share sheet opens.
- [ ] Shared TXT file has a readable file name.
- [ ] Shared TXT content includes the table title.
- [ ] Shared TXT content respects column order.
- [ ] Shared TXT content respects row order.
- [ ] Checklist TXT uses checklist-style markers.
- [ ] Empty rows or blank cells have readable fallbacks.

### CSV sharing

- [ ] Open a normal table with data.
- [ ] Tap "Compartilhar como CSV".
- [ ] Android share sheet opens.
- [ ] Shared CSV file has a readable file name.
- [ ] CSV includes column headers.
- [ ] CSV respects column order.
- [ ] CSV respects row order.
- [ ] CSV opens in a spreadsheet app.
- [ ] Values with comma, quote or line break remain valid CSV.
- [ ] Boolean values export consistently.

### PDF sharing

- [ ] Open a normal table with data.
- [ ] Tap "Compartilhar como PDF".
- [ ] Android share sheet opens.
- [ ] Shared PDF file has a readable file name.
- [ ] PDF opens in a PDF viewer.
- [ ] PDF includes the table title.
- [ ] PDF includes column headers.
- [ ] PDF respects column order.
- [ ] PDF respects row order.
- [ ] PDF remains readable for a small table.
- [ ] PDF does not crash on empty rows or blank cells.

### Stability edge cases

- [ ] Create a table with a very short name.
- [ ] Create a table with a long name.
- [ ] Create a table with spaces and symbols in the name.
- [ ] Share TXT from a table with a long name.
- [ ] Share CSV from a table with a long name.
- [ ] Share PDF from a table with a long name.
- [ ] Delete the last visible table.
- [ ] Home returns to empty state.
- [ ] Rotate device or emulator if orientation is enabled.
- [ ] App does not lose saved data after process restart.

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
