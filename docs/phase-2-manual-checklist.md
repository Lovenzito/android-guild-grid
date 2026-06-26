# Phase 2 Manual Checklist — Guild Grid

## Objective

Validate the shared UI component layer and table renderer refactor before starting Room/SQLite persistence.

This phase proves that Guild Grid has reusable visual building blocks and that the mock table screen is no longer concentrated in a single large file.

## Commits included

- `feat: add shared ui components`
- `feat: add empty state component`
- `feat: add template card component`
- `feat: add table card component`
- `feat: add screen header component`
- `refactor: extract table renderer components`

## Shared components validated

- [ ] `GuildScreen`
- [ ] `GuildPrimaryButton`
- [ ] `GuildFullWidthPrimaryButton`
- [ ] `GuildSecondaryButton`
- [ ] `GuildScreenTitle`
- [ ] `GuildScreenDescription`
- [ ] `GuildSectionTitle`
- [ ] `GuildEmptyState`
- [ ] `GuildTemplateCard`
- [ ] `GuildTableCard`
- [ ] `GuildScreenHeader`

## Table renderers validated

- [ ] `ChecklistViewContent`
- [ ] `QuickNoteViewContent`
- [ ] `CompactTableViewContent`
- [ ] `TableEditContent`

## Manual tests

### Home

- [ ] Home opens normally.
- [ ] Title and description render correctly.
- [ ] "+ Nova tabela" button works.
- [ ] Recent table cards still appear.
- [ ] Tapping a recent table opens the table screen.

### Create table

- [ ] Create table screen opens.
- [ ] Back button works.
- [ ] Blank table button starts disabled.
- [ ] Typing a name enables blank creation.
- [ ] Template cards render correctly.
- [ ] Template cards show disabled message when no name is typed.
- [ ] Tapping a template opens the table screen.

### Table screen

- [ ] Table opens in view mode.
- [ ] Header shows title and mode.
- [ ] Edit button changes to Done in edit mode.
- [ ] Done returns to view mode.
- [ ] Android back button in edit mode returns to view mode.
- [ ] Android back button in view mode returns to previous screen.

### Renderers

- [ ] Checklist renders as checklist.
- [ ] Checklist checkbox can be toggled.
- [ ] Quick note renders as note-like content.
- [ ] Shopping/inventory/finance/stock render as compact table.
- [ ] Edit mode allows cell editing.
- [ ] Edit mode allows column renaming.
- [ ] Edit mode allows adding row.
- [ ] Edit mode allows adding column.

## Known limitations

These are intentionally postponed:

- No Room/SQLite persistence yet.
- No ViewModel yet.
- No Repository yet.
- No real UseCases yet.
- No real table creation yet.
- No delete row.
- No delete column.
- No delete table.
- No export/share.
- No backup/restore.

## Notes

The goal of this phase is not to add new product behavior.

The goal is to reduce UI duplication and make the mock screens easier to replace with real data later.

The app is now ready to start the persistence layer.