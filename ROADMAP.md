# ROADMAP.md — Guild Grid

Roadmap técnico de implementação do **Guild Grid**, um aplicativo Android offline-first para criar tabelas simples, listas estruturadas, notas, checklists e pequenos controles pessoais.

Este roadmap segue a filosofia do projeto: **escopo pequeno, fases claras, commits rastreáveis, validação visual e documentação objetiva**.

> Objetivo: construir um aplicativo Android simples, offline, sem login, sem backend e sem anúncios no MVP, usando um motor genérico baseado em tabelas.

---

## 1. Princípios do projeto

O Guild Grid deve ser tratado como um produto pequeno e real, não como um experimento infinito.

Regra principal:

```text
Primeiro fazer funcionar.
Depois persistir.
Depois melhorar a experiência.
Depois exportar.
Depois organizar.
Depois polir para loja.
```

O app não deve tentar competir com Excel, Google Sheets, Notion ou Airtable. O valor está em ser mais simples, mais rápido e mais confortável no celular.

O produto deve permanecer fiel a estes princípios:

- Offline first.
- Sem login no MVP.
- Sem backend no MVP.
- Sem anúncios.
- Sem assinatura obrigatória.
- Sem cloud obrigatória.
- Simples antes de poderoso.
- Rápido antes de completo.
- Visualização limpa antes de edição complexa.

---

## 2. Escopo do MVP

O MVP está concluído quando o usuário consegue:

```text
Abrir o app
↓
Criar tabela em branco ou por template
↓
Abrir tabela em modo visualização
↓
Entrar em modo edição
↓
Editar células
↓
Adicionar linha
↓
Adicionar coluna
↓
Voltar para visualização
↓
Fechar e reabrir mantendo dados
↓
Exportar ou compartilhar
```

### 2.1 Funcionalidades obrigatórias do MVP

- Home com lista de tabelas.
- Estado vazio.
- Criação de tabela em branco.
- Criação por templates básicos.
- Persistência local com Room/SQLite.
- Visualização limpa da tabela.
- Modo edição separado.
- Edição de células.
- Adição de linhas.
- Adição de colunas.
- Renomear colunas.
- Excluir linhas.
- Excluir colunas.
- Checklist com marcação/desmarcação em modo visualização.
- Exportação TXT.
- Exportação CSV.
- Exportação PDF.
- Compartilhamento via Android Share Intent.

### 2.2 Funcionalidades negociáveis no MVP

Podem entrar se não atrasarem demais:

- Busca simples.
- Recentes.
- Favoritos.
- Duplicar tabela.
- Lixeira.

### 2.3 Fora do MVP

Não entram no MVP:

```text
Login
Cloud
Backend
IA
Sincronização
Colaboração
Fórmulas avançadas
Gráficos
Marketplace de templates
Assinatura obrigatória
Widgets
Automação
```

---

## 3. Stack técnica

```text
Linguagem: Kotlin
UI: Jetpack Compose
Navegação: Navigation Compose
Persistência: Room
Banco local: SQLite
Estado: ViewModel + StateFlow
Assíncrono: Coroutines
Exportação: PDFDocument, CSV e TXT
Compartilhamento: Android Share Intent + FileProvider
Backup futuro: Storage Access Framework
Build: Gradle
Controle de versão: Git
```

---

## 4. Arquitetura desejada

Estrutura sugerida:

```text
app/
├── core/
│   ├── navigation/
│   ├── theme/
│   ├── util/
│   ├── sharing/
│   ├── export/
│   └── fileprovider/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   ├── entity/
│   │   ├── database/
│   │   └── transaction/
│   └── repository/
├── domain/
│   ├── model/
│   ├── usecase/
│   ├── template/
│   └── rules/
└── presentation/
    ├── home/
    ├── create/
    ├── table/
    ├── export/
    ├── settings/
    └── components/
```

Regra de dependência:

```text
Compose Screen
↓
ViewModel
↓
UseCase
↓
Repository
↓
DAO
↓
Room / SQLite
```

A UI não deve acessar DAO diretamente.

### 4.1 Regra de camadas

A tela deve cuidar de interface.

O ViewModel deve cuidar de estado e eventos da tela.

UseCases devem representar ações de negócio.

Repositories devem coordenar acesso a dados.

DAOs devem conversar com Room.

SQLite deve ser detalhe de persistência, não regra de interface.

---

## 5. Modelo mental do domínio

O núcleo do app é:

```text
Table
Column
Row
Cell
```

Tudo vira tabela:

```text
Nota rápida      = tabela com 1 coluna
Lista de compras = tabela com Item, Qtd, Categoria
Checklist        = tabela com Feito, Item
Inventário       = tabela com Item, Qtd, Local
Finanças simples = tabela com Data, Descrição, Tipo, Valor
Estoque simples  = tabela com Produto, Qtd, Local, Status
```

Essa decisão evita criar entidades diferentes para cada tipo de conteúdo.

Não devem existir entidades centrais como:

```text
NoteEntity
ShoppingListEntity
ChecklistEntity
InventoryEntity
```

Devem existir:

```text
TableEntity
ColumnEntity
RowEntity
CellEntity
```

---

## 6. Modelo de dados recomendado

### 6.1 TableEntity

Representa uma tabela criada pelo usuário.

Campos sugeridos:

```text
id
name
templateKey
createdAt
updatedAt
deletedAt
folderId
isFavorite
```

### 6.2 Por que `templateKey` existe

O campo `templateKey` informa como a tabela nasceu ou qual visualização pode ser usada.

Exemplos:

```text
blank
custom
quick_note
shopping
checklist
inventory
finance
stock
```

Isso não quebra a regra de que tudo é tabela.

`templateKey` não cria uma estrutura especial no banco. Ele apenas ajuda a interface a decidir como renderizar a tabela de forma mais confortável.

Exemplo:

```text
templateKey = checklist
↓
Renderizar como lista com checkboxes
↓
Dados continuam sendo Table + Column + Row + Cell
```

### 6.3 ColumnEntity

Representa uma coluna de uma tabela.

Campos sugeridos:

```text
id
tableId
name
position
type
createdAt
updatedAt
```

Tipos iniciais possíveis:

```text
text
number
boolean
date
money
```

Para o MVP, o app pode armazenar tudo como texto em `Cell.value`, mesmo quando `Column.type` indicar outro tipo.

Exemplo:

```text
Column.type = boolean
Cell.value = "true" ou "false"
```

```text
Column.type = money
Cell.value = "12.50"
```

A validação e a formatação visual podem evoluir depois.

### 6.4 RowEntity

Representa uma linha da tabela.

Campos sugeridos:

```text
id
tableId
position
createdAt
updatedAt
```

### 6.5 CellEntity

Representa o valor de uma célula.

Campos sugeridos:

```text
id
rowId
columnId
value
createdAt
updatedAt
```

### 6.6 FolderEntity

Representa uma pasta de organização.

Campos sugeridos:

```text
id
name
createdAt
updatedAt
```

Pastas podem entrar depois do MVP se atrasarem a entrega.

---

## 7. Regras de banco local

### 7.1 Foreign Keys

Relacionamentos esperados:

```text
Column.tableId → Table.id
Row.tableId    → Table.id
Cell.rowId     → Row.id
Cell.columnId  → Column.id
```

### 7.2 Índices recomendados

Índices úteis:

```text
columns(tableId)
rows(tableId)
cells(rowId)
cells(columnId)
tables(updatedAt)
tables(name)
tables(deletedAt)
tables(isFavorite)
```

Esses índices ajudam busca, listagem, carregamento de tabelas e organização por recentes/favoritos.

### 7.3 Transações obrigatórias

Operações compostas devem usar transação.

Exemplos:

- Criar tabela por template.
- Criar tabela em branco com coluna e linha inicial.
- Duplicar tabela.
- Excluir tabela com seus dados.
- Restaurar backup.
- Importar arquivo `.gnt`.

Fluxo conceitual:

```text
begin transaction
↓
insert table
↓
insert columns
↓
insert rows/cells iniciais
↓
commit
```

Se algo falhar, a operação deve ser revertida.

Regra:

```text
Não pode existir tabela quebrada pela metade no banco.
```

---

# Fase 1 — Fundação do projeto Android

## Objetivo

Criar um app Android navegável, ainda sem banco real.

Nesta fase, o foco é montar a base visual e o fluxo principal usando dados mockados.

## Entregas

- Projeto Android criado.
- Git configurado.
- Tema base do Guild Grid.
- Navigation Compose.
- Home mockada.
- Tela de criação mockada.
- Tela de tabela mockada.
- Modo visualização e modo edição simulados em memória.
- Estado vazio inicial.
- Botão `+ Nova tabela`.

## Fluxo esperado

```text
Abrir app
↓
Home vazia
↓
Tocar em + Nova tabela
↓
Escolher template ou começar em branco
↓
Abrir tabela mockada
↓
Alternar entre visualização e edição
```

## Critério de conclusão

```text
O usuário consegue navegar entre Home, criação, visualização e edição, mesmo sem dados reais.
```

## Commits sugeridos

```text
chore: create android project
chore: configure gitignore and project structure
feat: add base guild theme
feat: add navigation graph
feat: add mock home screen
feat: add mock create table flow
feat: add mock table screen with view and edit modes
```

---

# Fase 2 — Design visual mínimo e componentes

## Objetivo

Criar uma identidade visual simples e reaproveitável antes de espalhar código de UI pelo projeto.

## Entregas

- Cores principais.
- Tipografia base.
- Botões reutilizáveis.
- Cards de template.
- Top bar.
- Empty state.
- Componente de tabela mockada.
- Componente de célula.
- Componente de ação flutuante.
- Dialog de confirmação.
- Mensagem de erro simples.

## Componentes sugeridos

```text
GuildTopBar
GuildPrimaryButton
GuildSecondaryButton
GuildEmptyState
GuildTemplateCard
GuildTableGrid
GuildTableCell
GuildFloatingActionButton
GuildConfirmDialog
GuildErrorMessage
GuildLoadingState
```

## Critério de conclusão

```text
As telas principais usam componentes reutilizáveis e não duplicam layout sem necessidade.
```

## Commits sugeridos

```text
feat: add shared ui components
feat: add empty state component
feat: add template card component
feat: add table grid component
style: polish base app theme
```

---

# Fase 3 — Banco local com Room

## Objetivo

Adicionar persistência local real.

A partir desta fase, o app começa a salvar dados no dispositivo.

## Entregas

- Room configurado.
- `TableEntity`.
- `ColumnEntity`.
- `RowEntity`.
- `CellEntity`.
- `templateKey` em `TableEntity`.
- Foreign Keys.
- Índices básicos.
- DAOs básicos.
- Database.
- Repository inicial.
- Migration inicial.
- Transações básicas para criação composta.

## Entidades principais

```text
tables
columns
rows
cells
```

Campos essenciais:

```text
Table: id, name, templateKey, createdAt, updatedAt, deletedAt, folderId, isFavorite
Column: id, tableId, name, position, type, createdAt, updatedAt
Row: id, tableId, position, createdAt, updatedAt
Cell: id, rowId, columnId, value, createdAt, updatedAt
```

## Critério de conclusão

```text
O app consegue inserir e consultar dados reais no Room.
```

## Commits sugeridos

```text
feat: add room database
feat: add table column row cell entities
feat: add room foreign keys and indexes
feat: add initial table dao
feat: add column row and cell daos
feat: add room table repository
feat: add database transaction helpers
```

---

# Fase 4 — Criação real de tabelas

## Objetivo

Criar tabelas reais salvas no banco local.

## Entregas

- Criar tabela em branco.
- Criar tabela por template.
- Validar nome de tabela.
- Criar colunas iniciais.
- Criar linha inicial para tabela em branco.
- Salvar `templateKey`.
- Listar tabelas reais na Home.
- Abrir tabela por ID.
- Usar transação na criação de estruturas compostas.

## Templates iniciais

```text
Nota rápida
Compras
Checklist
Inventário doméstico
Controle financeiro simples
Estoque simples
Personalizado
```

## Regras

Tabela em branco:

```text
1 coluna
1 linha
```

Template:

```text
Table + Columns iniciais + templateKey
```

Templates não criam entidades especiais.

## Critério de conclusão

```text
O usuário cria uma tabela, fecha o app, reabre e a tabela continua na Home.
```

## Commits sugeridos

```text
feat: add table name validation
feat: create blank table
feat: add table templates
feat: create table from template in transaction
feat: save table template key
feat: list saved tables on home
feat: open table detail by id
```

---

# Fase 5 — Tela de tabela com dados reais

## Objetivo

Renderizar a tabela real com colunas, linhas e células vindas do banco local.

## Entregas

- Buscar detalhes da tabela.
- Buscar colunas ordenadas por `position`.
- Buscar linhas ordenadas por `position`.
- Buscar células por linha e coluna.
- Montar `TableUiState`.
- Exibir tabela em modo visualização.
- Exibir tabela em modo edição.
- Tratar estados de loading e erro.

## Modelo de tela

```text
TableScreen
↓
TableViewModel
↓
GetTableDetailUseCase
↓
TableRepository
↓
Room DAOs
```

## Critério de conclusão

```text
Uma tabela criada aparece com estrutura real e dados vindos do SQLite.
```

## Commits sugeridos

```text
feat: add table detail domain model
feat: load table detail from repository
feat: render saved table columns and rows
feat: render table cells from database
feat: add table screen ui state
feat: add loading and error states to table screen
```

---

# Fase 6 — Editor funcional

## Objetivo

Permitir alteração real dos dados e da estrutura da tabela.

## Entregas

- Editar célula.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.
- Atualizar `updatedAt`.
- Manter ordenação por `position`.
- Usar transação quando a operação afetar múltiplas entidades.

## Regras importantes

Excluir coluna:

```text
Remove a coluna
↓
Remove células ligadas à coluna
```

Excluir linha:

```text
Remove a linha
↓
Remove células ligadas à linha
```

Regra de data:

```text
Toda alteração relevante deve atualizar Table.updatedAt.
```

## Critério de conclusão

```text
O usuário consegue modificar a tabela e os dados persistem após fechar e reabrir o app.
```

## Commits sugeridos

```text
feat: update table cell
feat: add table row
feat: add table column
feat: rename table column
feat: delete table row
feat: delete table column
fix: update table timestamp after edits
```

---

# Fase 7 — Modo visualização e modo edição

## Objetivo

Implementar a experiência central do produto: abrir para usar, editar apenas quando necessário.

Na Fase 1, essa alternância foi simulada com dados mockados. Aqui ela passa a funcionar com dados reais, navegação real e comportamento correto do botão voltar.

## Entregas

- Tabela abre em modo visualização.
- Botão de editar entra em modo edição.
- Botão `Feito` volta para visualização.
- Botão Android Voltar em edição volta para visualização.
- Botão Android Voltar em visualização volta para Home.
- Checklist pode marcar/desmarcar em visualização.
- Evitar edição acidental em modo visualização.

## Regra principal

```text
Abrir tabela → Visualização
Tocar lápis → Edição
Tocar Feito → Visualização
Voltar em edição → Visualização
Voltar em visualização → Home
```

## Critério de conclusão

```text
O usuário consegue usar uma tabela sem ficar preso em modo editor.
```

## Commits sugeridos

```text
feat: make table view mode default
feat: add edit and done table actions
feat: handle back press in edit mode
feat: prevent accidental cell edits in view mode
feat: support checkbox toggle in view mode
```

---

# Fase 8 — Visualizações específicas por template

## Objetivo

Manter o motor genérico de tabela, mas permitir apresentações melhores para alguns templates.

Regra central:

```text
A visualização pode ser específica.
O dado continua sendo Table + Column + Row + Cell.
```

Esta fase deve ser dividida para não crescer demais.

---

## Fase 8A — Checklist Renderer

### Entregas

- Checklist visualizado como lista com checkboxes.
- Marcar/desmarcar item em modo visualização.
- Texto do item mais legível.
- Itens concluídos visualmente diferenciados.

### Critério de conclusão

```text
Um checklist parece uma lista de uso real, não uma planilha crua.
```

### Commits sugeridos

```text
feat: add checklist view renderer
feat: toggle checklist item from view mode
style: improve completed checklist item state
```

---

## Fase 8B — Quick Note Renderer

### Entregas

- Nota rápida visualizada como texto ou blocos simples.
- Remover aparência de grade quando houver apenas uma coluna de conteúdo.
- Melhorar leitura em tela pequena.

### Critério de conclusão

```text
Uma nota rápida parece uma nota limpa, mas continua sendo tabela por baixo.
```

### Commits sugeridos

```text
feat: add quick note view renderer
style: improve quick note reading layout
```

---

## Fase 8C — Compact Table Renderer

### Entregas

- Compras visualizada como tabela compacta.
- Inventário visualizado como tabela compacta.
- Finanças simples visualizadas como tabela compacta.
- Fallback genérico para tabelas personalizadas.

### Critério de conclusão

```text
Tabelas comuns ficam legíveis no celular sem virar uma planilha pesada.
```

### Commits sugeridos

```text
feat: add compact table view renderer
refactor: select table renderer by template key
feat: add generic fallback table renderer
```

---

# Fase 9 — Exportação e compartilhamento

## Objetivo

Permitir que o usuário leve seus dados para fora do app.

## Entregas

- Exportar TXT.
- Exportar CSV.
- Exportar PDF.
- Configurar FileProvider.
- Gerar arquivos temporários em `cacheDir` ou `filesDir`.
- Compartilhar usando `content:// URI`.
- Usar `Intent.ACTION_SEND`.
- Conceder permissão temporária de leitura com `FLAG_GRANT_READ_URI_PERMISSION`.
- Mensagens simples de erro.
- Preview ou confirmação de arquivo gerado.

## Ordem recomendada

```text
TXT primeiro
CSV depois
PDF por último
```

TXT é o mais simples e já valida o fluxo de compartilhamento.

## Regras

Exportação deve respeitar:

```text
Column.position
Row.position
```

O app não deve expor caminho interno direto de arquivo.

Deve compartilhar via URI segura usando FileProvider.

## Critério de conclusão

```text
O usuário consegue compartilhar uma tabela por WhatsApp, e-mail, Drive ou app compatível.
```

## Commits sugeridos

```text
feat: export table to txt
feat: export table to csv
feat: export table to pdf
feat: configure file provider for exports
feat: share exported table with android intent
fix: handle export errors with user friendly messages
```

---

# Fase 10 — Organização básica

## Objetivo

Melhorar o uso quando o usuário tiver várias tabelas.

## Entregas negociáveis

- Busca simples.
- Recentes.
- Favoritos.
- Duplicar tabela.
- Lixeira.
- Pastas, se não atrasar o MVP.

## Ordem recomendada

```text
Recentes
↓
Busca
↓
Favoritos
↓
Duplicar
↓
Lixeira
↓
Pastas
```

## Regras

Recentes:

```text
Ordenar por Table.updatedAt DESC
```

Busca:

```text
Buscar por Table.name
```

Duplicar tabela:

```text
Duplicar Table
↓
Duplicar Columns
↓
Duplicar Rows
↓
Duplicar Cells
↓
Usar transação
```

Lixeira:

```text
Preencher deletedAt
Não apagar fisicamente no primeiro momento
```

## Critério de conclusão

```text
O usuário consegue encontrar e gerenciar tabelas sem se perder.
```

## Commits sugeridos

```text
feat: sort tables by recent updates
feat: search tables by name
feat: favorite tables
feat: duplicate table in transaction
feat: move table to trash
feat: restore table from trash
```

---

# Fase 11 — Backup manual

## Objetivo

Permitir que o usuário salve e restaure seus dados sem cloud.

Backup pode ficar depois do MVP, mas deve ser planejado cedo.

## Entregas

- Exportar backup `.gnt`.
- Importar backup `.gnt`.
- Validar versão do backup.
- Validar estrutura do arquivo.
- Usar Storage Access Framework.
- Usar `ACTION_CREATE_DOCUMENT` para salvar backup.
- Usar `ACTION_OPEN_DOCUMENT` para importar backup.
- Mensagens de sucesso e erro.

## Estrutura sugerida

```json
{
  "version": 1,
  "tables": [],
  "columns": [],
  "rows": [],
  "cells": [],
  "folders": []
}
```

## Regras

Importação deve usar transação.

O app deve validar a versão do arquivo antes de importar.

O app não deve sobrescrever dados sem confirmação clara.

## Critério de conclusão

```text
O usuário consegue exportar um arquivo de backup e restaurá-lo depois.
```

## Commits sugeridos

```text
feat: export local backup file
feat: create backup file with storage access framework
feat: validate backup file
feat: import backup data in transaction
fix: show backup restore errors clearly
```

---

# Fase 12 — MVP completo e estabilização

## Objetivo

Fechar o MVP antes de abrir novas funcionalidades.

Esta fase não é para adicionar recurso grande. É para garantir que o núcleo funciona bem.

## Entregas

- Fluxo completo revisado.
- Correções de bugs principais.
- Testes manuais obrigatórios.
- Revisão do README.
- Revisão do DEVELOPMENT.md.
- Revisão do ROADMAP.md.
- Prints ou evidências visuais das principais telas.
- Build de teste interno.

## Critério de conclusão

```text
O app cumpre o MVP de ponta a ponta sem quebrar fluxos principais.
```

## Commits sugeridos

```text
test: add manual mvp checklist
docs: update mvp status
fix: stabilize table creation flow
fix: stabilize table editing flow
fix: stabilize export and sharing flow
chore: prepare internal mvp build
```

---

# Fase 13 — Polimento pós-MVP

## Objetivo

Melhorar a experiência depois que o MVP já estiver funcionando.

Esta fase existe para impedir que o projeto fique preso em perfeccionismo antes de funcionar. Primeiro o app deve cumprir o fluxo principal. Depois vem o refinamento.

---

## 13.1 Polimento de UX

Verificar:

- O usuário entende o que fazer na Home vazia?
- O botão `+ Nova tabela` está óbvio?
- O fluxo de criação exige poucos toques?
- O usuário entende a diferença entre visualização e edição?
- O botão `Feito` aparece no momento certo?
- O botão voltar se comporta de forma previsível?
- Excluir linha/coluna pede confirmação quando pode apagar dados?
- Checklist é confortável de usar em pé, no mercado ou andando?
- Exportar e compartilhar está fácil de encontrar?

Melhorias possíveis:

- Microcopy mais clara.
- Confirmações melhores.
- Estados vazios mais úteis.
- Feedback visual depois de salvar, exportar ou excluir.
- Redução de botões em modo visualização.

---

## 13.2 Polimento visual

Verificar:

- Espaçamento entre células.
- Tamanho de toque adequado.
- Contraste em tema claro e escuro.
- Legibilidade de tabelas pequenas.
- Legibilidade de tabelas largas.
- Aparência dos cards na Home.
- Aparência dos cards de template.
- Aparência da tela de exportação.
- Ícones claros.
- Consistência de cores.

Melhorias possíveis:

- Refinar tipografia.
- Melhorar bordas e sombras.
- Ajustar densidade visual.
- Criar ícone do app.
- Criar tela de abertura simples.
- Criar identidade visual mínima da marca Guild.

---

## 13.3 Polimento de performance

Verificar:

- Tabelas com muitas linhas continuam utilizáveis?
- A Home carrega rápido?
- A tela de tabela demora para abrir?
- O app faz consultas desnecessárias?
- A tabela recompõe demais no Compose?
- Exportar PDF trava a interface?

Melhorias possíveis:

- Usar listas preguiçosas quando necessário.
- Evitar recomposições desnecessárias.
- Fazer exportação pesada fora da main thread.
- Melhorar queries.
- Revisar índices.
- Paginar ou virtualizar tabelas grandes se necessário.

---

## 13.4 Polimento de acessibilidade

Verificar:

- Botões têm tamanho confortável?
- Textos têm contraste suficiente?
- Ícones importantes têm descrição?
- O app funciona com fonte maior do Android?
- Checkboxes são fáceis de tocar?
- Mensagens de erro são compreensíveis?

Melhorias possíveis:

- Adicionar descrições semânticas.
- Melhorar suporte a fontes grandes.
- Evitar depender apenas de cor para indicar estado.
- Testar telas pequenas.
- Testar modo paisagem somente se fizer sentido.

---

## 13.5 Polimento de confiabilidade

Verificar:

- App não perde dados ao fechar.
- App não cria tabela duplicada por toque duplo.
- App não quebra ao excluir coluna com células preenchidas.
- App não quebra ao exportar tabela vazia.
- App não quebra ao compartilhar sem app compatível.
- Migrations funcionam.
- Erros de backup/importação são tratados.

Melhorias possíveis:

- Bloquear toque duplo em ações críticas.
- Mensagens de erro mais claras.
- Testes manuais com dados vazios.
- Testes manuais com dados grandes.
- Revisão das transações.

---

## 13.6 Polimento de exportação

Verificar:

- PDF está legível.
- CSV abre corretamente em planilhas.
- TXT fica bom no WhatsApp.
- Nome do arquivo é claro.
- Arquivo compartilhado não fica vazio.
- Exportação respeita ordem de linhas e colunas.

Melhorias possíveis:

- Melhorar layout do PDF.
- Adicionar título e data no PDF.
- Melhorar separadores do TXT.
- Escapar caracteres especiais no CSV.
- Ajustar nomes de arquivos exportados.

---

## 13.7 Polimento de loja

Verificar:

- Nome final definido.
- Ícone pronto.
- Screenshots reais.
- Descrição curta.
- Descrição longa.
- Política de privacidade.
- Versão inicial.
- Build release.
- Teste fechado.

Frases úteis para loja:

```text
Crie tabelas simples em segundos.
Mais simples que uma planilha. Mais organizado que um bloco de notas.
Sem login. Sem anúncios. Sem assinatura obrigatória.
Seus dados ficam no seu aparelho.
```

---

## 13.8 Polimento de documentação

Verificar:

- README explica o produto.
- DEVELOPMENT explica a arquitetura.
- ROADMAP explica as fases.
- Screenshots foram adicionadas.
- Status do MVP está atualizado.
- Decisões arquiteturais importantes estão documentadas.

Documentos recomendados:

```text
README.md
DEVELOPMENT.md
ROADMAP.md
PRIVACY.md
STORE_LISTING.md
```

---

# Fase 14 — Preparação para loja

## Objetivo

Preparar o aplicativo para teste fechado ou publicação inicial.

## Entregas

- Ícone.
- Nome final.
- Descrição curta.
- Descrição longa.
- Screenshots.
- Política de privacidade.
- Checklist manual de testes.
- Versão 1.0.
- Build release.
- Teste fechado.

## Critério de conclusão

```text
O app está pronto para teste fechado ou publicação inicial.
```

## Commits sugeridos

```text
chore: add app icon
docs: add privacy policy
docs: add store listing draft
test: add manual release checklist
chore: prepare version 1.0
chore: create release build
```

---

## Testes manuais obrigatórios

### Criação

```text
[ ] Criar tabela em branco
[ ] Criar Nota rápida
[ ] Criar Compras
[ ] Criar Checklist
[ ] Criar Inventário
```

### Persistência

```text
[ ] Criar tabela
[ ] Fechar app
[ ] Reabrir app
[ ] Confirmar que dados continuam salvos
```

### Edição

```text
[ ] Editar célula
[ ] Adicionar linha
[ ] Adicionar coluna
[ ] Renomear coluna
[ ] Excluir linha
[ ] Excluir coluna
```

### Visualização

```text
[ ] Abrir tabela em modo visualização
[ ] Entrar em edição pelo lápis
[ ] Sair com Feito
[ ] Sair com botão Voltar
[ ] Checklist marca/desmarca em visualização
```

### Exportação

```text
[ ] Exportar TXT
[ ] Exportar CSV
[ ] Exportar PDF
[ ] Compartilhar por Android Share Intent
```

### Compartilhamento seguro

```text
[ ] Compartilhar TXT via FileProvider
[ ] Compartilhar CSV via FileProvider
[ ] Compartilhar PDF via FileProvider
[ ] Confirmar que o arquivo abre fora do app
```

### Organização

```text
[ ] Ordenar por recentes
[ ] Buscar tabela por nome
[ ] Favoritar tabela
[ ] Duplicar tabela
[ ] Mover tabela para lixeira
[ ] Restaurar tabela da lixeira
```

### Backup futuro

```text
[ ] Exportar .gnt
[ ] Importar .gnt
[ ] Validar versão do backup
[ ] Tratar arquivo inválido
```

---

## Commits e disciplina de desenvolvimento

Padrão:

```text
feat: nova funcionalidade
fix: correção
docs: documentação
chore: configuração
refactor: melhoria interna
test: testes
style: visual
```

Exemplos bons:

```text
feat: add create table screen
feat: persist tables with room
feat: add checklist template
feat: export table to txt
fix: prevent empty table names
docs: add roadmap
```

Evitar:

```text
update
final
teste
arrumei
agora vai
```

---

## Documentação pública recomendada

Para manter o projeto apresentável:

```text
README.md
DEVELOPMENT.md
ROADMAP.md
```

O README explica:

```text
O que é o produto
Para quem é
Stack
Escopo do MVP
Como rodar
Status
```

O DEVELOPMENT explica:

```text
Como construir
Arquitetura
Camadas
Banco local
UseCases
ViewModels
Decisões técnicas
```

O ROADMAP explica:

```text
Como construir em fases
O que cada fase entrega
Critérios de conclusão
Commits sugeridos
```

Depois do MVP, podem ser adicionados:

```text
PRIVACY.md
STORE_LISTING.md
TESTING.md
```

---

## Definição de pronto

Uma tarefa está pronta quando:

```text
Compila
Funciona manualmente
Não quebra fluxo existente
Tem commit específico
Nome de classes e funções está claro
Não colocou regra de banco direto na UI
Não deixou operação composta sem transação
```

Uma fase está pronta quando:

```text
Todas as entregas principais funcionam
O critério de conclusão foi validado
Há prints ou evidência visual se necessário
O README/ROADMAP/DEVELOPMENT foi atualizado se o escopo mudou
```

---

## Primeiro bloco de execução recomendado

Para começar sem se perder:

```text
1. Criar projeto Android.
2. Configurar Git.
3. Criar README.md simples.
4. Criar DEVELOPMENT.md.
5. Criar ROADMAP.md.
6. Criar tema base.
7. Criar Navigation Compose.
8. Criar HomeScreen mockada.
9. Criar CreateTableScreen mockada.
10. Criar TableScreen mockada.
11. Implementar alternância visualização/edição em memória.
```

Quando isso estiver funcionando, o projeto já terá a primeira fatia visual.

---

## Critério de sucesso do projeto

O projeto terá sucesso se conseguir provar:

```text
Um app Android simples, offline, sem login e sem backend.
Um motor genérico de tabela.
Criação rápida por template ou em branco.
Visualização limpa.
Edição intencional.
Persistência local.
Exportação e compartilhamento.
Código organizado em camadas.
Operações compostas protegidas por transação.
Compartilhamento seguro usando FileProvider.
Backup manual planejado com Storage Access Framework.
```

Resumo para portfólio:

> Guild Grid é um app Android offline-first em Kotlin e Jetpack Compose para criar tabelas, listas e notas estruturadas. O projeto usa Room/SQLite, arquitetura em camadas e um motor genérico baseado em Table, Column, Row e Cell, com visualização limpa, edição intencional, exportação local e compartilhamento seguro via Android.
