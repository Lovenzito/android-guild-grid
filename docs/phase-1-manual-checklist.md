# Phase 1 Manual Checklist — Guild Grid

## Objective

Validate the first navigable mock version of Guild Grid.

This phase proves that the Android project has:

- Base theme.
- Navigation graph.
- Mock Home screen.
- Mock create table flow.
- Mock table screen.
- View mode and edit mode.
- Template-specific mock rendering.
- Basic manual stability validation.

## Commits included

- `chore: create android project`
- `docs: add project documentation`
- `chore: configure project package structure`
- `feat: add base guild theme`
- `feat: add navigation graph`
- `feat: add mock home screen`
- `feat: add mock create table flow`
- `feat: add mock table screen with view and edit modes`
- `fix: stabilize mock table screen layout`

## Manual tests

### App startup

- [ ] App opens without crashing.
- [ ] Home screen appears.
- [ ] App does not freeze after opening.

### Home

- [ ] Shows app title.
- [ ] Shows app description.
- [ ] Shows "+ Nova tabela" button.
- [ ] Shows recent mock tables.
- [ ] Tapping a recent table opens the table screen.

### Create table flow

- [ ] Tapping "+ Nova tabela" opens create table screen.
- [ ] Blank create button starts disabled.
- [ ] Typing a name enables blank create button.
- [ ] Creating a blank table opens table screen.
- [ ] Choosing a template opens table screen.

### Table view mode

- [ ] Table opens in view mode.
- [ ] Checklist appears as checklist.
- [ ] Shopping/inventory appears as compact table.
- [ ] Quick note appears as note-like content.
- [ ] Checkbox can be toggled in view mode.

### Table edit mode

- [ ] Tapping "Editar" enters edit mode.
- [ ] Tapping "Feito" returns to view mode.
- [ ] Android back button in edit mode returns to view mode.
- [ ] Android back button in view mode returns to previous screen.
- [ ] Cell content can be edited in memory.
- [ ] Column name can be edited in memory.
- [ ] Row can be added in memory.
- [ ] Column can be added in memory.

## Known limitations

These are intentionally postponed:

- No Room/SQLite persistence yet.
- No ViewModel yet.
- No real domain use cases yet.
- No real table creation yet.
- No delete row action yet.
- No delete column action yet.
- No delete table action yet.
- No export/share yet.
- No backup/restore yet.

## Notes

The current implementation is a mock UI and navigation foundation.

Data exists only in memory. Closing the app loses mock edits.

The purpose of this phase is to validate navigation, layout, view/edit behavior, and product direction before adding persistence.