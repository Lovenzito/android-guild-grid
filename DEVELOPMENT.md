# Guild Grid — DEVELOPMENT.md

> Documento técnico de desenvolvimento do Guild Grid.  
> Este arquivo complementa o `README.md`, que descreve o produto. Aqui o foco é **como o aplicativo será implementado**.

**Produto:** Guild Grid  
**Família de marca:** Guild  
**Plataforma alvo:** Android  
**Modelo:** offline-first, sem login, sem anúncios, sem assinatura obrigatória  
**Status:** planejamento técnico para MVP

---

## 1. Objetivo deste documento

O objetivo deste documento é orientar a construção técnica do Guild Grid de forma organizada, evitando que o projeto cresça sem arquitetura.

O `README.md` responde:

```text
O que é o Guild Grid?
Para quem ele existe?
Qual problema ele resolve?
Qual é o escopo do MVP?
```

Este `DEVELOPMENT.md` responde:

```text
Como o Guild Grid será construído?
Quais tecnologias serão usadas?
Quais camadas o app terá?
Como os dados serão modelados?
Como a interface conversa com o banco?
Como as funcionalidades serão divididas em partes pequenas?
```

A meta é que o projeto possa ser implementado com commits pequenos, código rastreável e decisões técnicas claras.

---

## 2. Resumo técnico do produto

Guild Grid é um aplicativo Android offline-first para criação de tabelas simples, listas estruturadas, notas organizadas, checklists e pequenos controles pessoais.

O aplicativo não terá backend no MVP.

O núcleo técnico do produto é:

```text
Table
Column
Row
Cell
```

Notas, listas de compras, checklists, inventários e controles simples não serão entidades separadas no núcleo do sistema. Todos serão representados pelo mesmo motor de tabela.

Exemplo:

```text
Nota rápida      = tabela com 1 coluna
Lista de compras = tabela com colunas Item, Qtd, Categoria
Checklist        = tabela com colunas Feito, Item
Inventário       = tabela com colunas Item, Qtd, Local
Finanças simples = tabela com colunas Data, Descrição, Tipo, Valor
```

Essa decisão reduz duplicação de código e mantém o app simples.

---

## 3. Princípios técnicos

### 3.1 Offline-first real

O banco local é a fonte principal dos dados.

O aplicativo deve funcionar mesmo sem internet, sem login e sem servidor.

Regra:

```text
Se o usuário não tiver conexão, o app continua funcionando normalmente.
```

No MVP, não existe dependência de API remota.

---

### 3.2 Simplicidade antes de poder

O app não deve tentar reproduzir Excel, Google Sheets, Notion ou Airtable.

A engenharia deve proteger a proposta do produto:

```text
Criar rápido.
Editar rápido.
Visualizar limpo.
Exportar fácil.
Compartilhar fácil.
```

Funcionalidades que aumentam muito a complexidade devem ficar fora do MVP.

---

### 3.3 Um motor de dados

O app deve ter um único motor principal para dados estruturados:

```text
Table + Column + Row + Cell
```

Não criar entidades especiais como:

```text
NoteEntity
ShoppingListEntity
ChecklistEntity
InventoryEntity
FinanceEntity
```

Essas ideias existem na interface e nos templates, não no núcleo do banco.

---

### 3.4 Interface não acessa banco diretamente

A interface deve exibir estado e enviar eventos.

Ela não deve saber como o banco local funciona.

Fluxo correto:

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

Fluxo proibido:

```text
Compose Screen
↓
DAO diretamente
```

---

### 3.5 Separação entre visualização e edição

Ao abrir uma tabela, o usuário deve entrar primeiro em modo visualização.

Fluxo principal:

```text
Abrir tabela
↓
Modo Visualização
↓
Tocar no lápis
↓
Modo Edição
↓
Tocar em Feito ou pressionar Voltar
↓
Modo Visualização
```

Essa decisão melhora o uso real do app.

O usuário não está sempre editando a estrutura. Muitas vezes ele quer apenas consultar uma lista, marcar um checklist ou mostrar a tabela de forma limpa.

---

## 4. Stack técnica oficial

A stack recomendada para o MVP é:

```text
Linguagem: Kotlin
UI: Jetpack Compose
Navegação: Navigation Compose
Persistência: Room
Banco local: SQLite
Estado de tela: ViewModel + StateFlow
Assíncrono: Coroutines
Exportação PDF: Android PDFDocument
Exportação CSV/TXT: geração local de arquivo/texto
Compartilhamento: Android Share Intent
Build: Gradle
Controle de versão: Git
```

### 4.1 Por que Kotlin

Kotlin é a linguagem principal recomendada para desenvolvimento Android moderno.

Benefícios:

- Integração forte com Android.
- Sintaxe mais segura que Java em muitos casos.
- Bom suporte a coroutines.
- Excelente integração com Jetpack Compose.

---

### 4.2 Por que Jetpack Compose

Jetpack Compose permite construir a interface de forma declarativa.

Em vez de manipular visualmente cada elemento da tela de forma manual, a interface passa a ser uma função do estado.

Ideia central:

```text
Estado muda
↓
Tela recompõe
↓
Usuário vê o novo estado
```

Isso combina bem com:

```text
ViewModel + StateFlow
```

---

### 4.3 Por que Room + SQLite

SQLite é o banco local embutido no dispositivo.

Room é uma camada de abstração sobre SQLite que oferece:

- DAOs.
- Entities.
- Queries tipadas.
- Migrations.
- Menos SQL solto espalhado pelo app.

O app continua tendo SQLite por baixo, mas com uma interface mais segura e organizada.

---

## 5. Arquitetura em camadas

O projeto deve ser organizado em camadas simples.

Estrutura sugerida:

```text
app/
├── core/
│   ├── navigation/
│   ├── theme/
│   ├── util/
│   ├── sharing/
│   └── export/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   ├── entity/
│   │   └── database/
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

---

## 6. Responsabilidade de cada camada

### 6.1 `presentation/`

Camada de interface.

Contém:

- Screens.
- Components.
- ViewModels.
- UI State.
- UI Events.

Exemplos:

```text
HomeScreen
HomeViewModel
HomeUiState
CreateTableScreen
CreateTableViewModel
TableScreen
TableViewModel
TableUiState
ExportScreen
SettingsScreen
```

A camada de apresentação deve se preocupar com:

- O que mostrar.
- Qual estado está carregando.
- Qual erro exibir.
- Qual ação o usuário executou.

Ela não deve conter regra de banco.

---

### 6.2 `domain/`

Camada de regras de negócio.

Contém a lógica que não depende diretamente de Compose, Room ou Android UI.

Exemplos:

```text
CreateTableUseCase
CreateTableFromTemplateUseCase
AddColumnUseCase
AddRowUseCase
UpdateCellUseCase
DuplicateTableUseCase
ExportTableUseCase
MoveTableToTrashUseCase
RestoreTableUseCase
```

A camada de domínio responde:

```text
O que deve acontecer quando o usuário faz uma ação?
```

---

### 6.3 `data/`

Camada de persistência.

Contém:

- Entities do Room.
- DAOs.
- Database.
- Implementações de Repository.
- Migrations.

Essa camada conversa com SQLite por meio do Room.

---

### 6.4 `core/`

Camada de suporte geral.

Contém utilitários compartilhados, como:

- Tema.
- Navegação.
- Exportadores.
- Compartilhamento.
- Formatadores.
- Helpers de data.
- Constantes.

---

## 7. Regra de dependência

A direção das dependências deve ser previsível.

```text
presentation → domain → data
core pode ser usado pelas demais camadas quando fizer sentido
```

A tela pode chamar um use case.

O use case pode chamar um repository.

O repository pode chamar um DAO.

O DAO acessa o banco.

A tela não acessa DAO.

O domínio não deve depender de Compose.

---

## 8. Modelo de dados local

### 8.1 `TableEntity`

Representa uma tabela criada pelo usuário.

Campos sugeridos:

```kotlin
@Entity(tableName = "tables")
data class TableEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long,
    val deletedAt: Long?,
    val folderId: String?,
    val isFavorite: Boolean
)
```

Observações:

- `deletedAt` permite lixeira.
- `folderId` pode ser nulo no MVP.
- `isFavorite` permite favoritos.
- `updatedAt` permite recentes.

---

### 8.2 `ColumnEntity`

Representa uma coluna de uma tabela.

```kotlin
@Entity(tableName = "columns")
data class ColumnEntity(
    @PrimaryKey val id: String,
    val tableId: String,
    val name: String,
    val position: Int,
    val type: String,
    val createdAt: Long,
    val updatedAt: Long
)
```

Tipos iniciais possíveis:

```text
text
number
boolean
date
money
```

Para o MVP, é aceitável implementar tudo como texto e preparar o campo `type` para evolução.

O tipo `boolean` é importante para checklists.

---

### 8.3 `RowEntity`

Representa uma linha dentro da tabela.

```kotlin
@Entity(tableName = "rows")
data class RowEntity(
    @PrimaryKey val id: String,
    val tableId: String,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long
)
```

A posição define a ordem visual.

Não depender do `id` para ordenar linhas.

---

### 8.4 `CellEntity`

Representa o valor de uma célula.

```kotlin
@Entity(tableName = "cells")
data class CellEntity(
    @PrimaryKey val id: String,
    val rowId: String,
    val columnId: String,
    val value: String,
    val createdAt: Long,
    val updatedAt: Long
)
```

Mesmo valores booleanos podem ser armazenados inicialmente como texto:

```text
true
false
```

Isso simplifica o MVP.

Depois, a interface interpreta o tipo da coluna.

---

### 8.5 `FolderEntity`

Representa uma pasta de organização.

```kotlin
@Entity(tableName = "folders")
data class FolderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val createdAt: Long,
    val updatedAt: Long
)
```

Pastas podem ficar fora da primeira versão se atrasarem o MVP.

---

## 9. Relações entre entidades

Relação conceitual:

```text
Table 1 ─── N Column
Table 1 ─── N Row
Row   1 ─── N Cell
Column 1 ─ N Cell
Folder 1 ─ N Table
```

Uma célula pertence ao cruzamento entre uma linha e uma coluna.

Para montar a tabela completa, o app precisa buscar:

```text
Table
Columns ordenadas por position
Rows ordenadas por position
Cells relacionadas às rows e columns
```

---

## 10. DAOs previstos

### 10.1 `TableDao`

Responsável por operações de tabela.

Funções previstas:

```kotlin
@Dao
interface TableDao {
    @Query("SELECT * FROM tables WHERE deletedAt IS NULL ORDER BY updatedAt DESC")
    fun observeActiveTables(): Flow<List<TableEntity>>

    @Query("SELECT * FROM tables WHERE id = :id LIMIT 1")
    suspend fun getTableById(id: String): TableEntity?

    @Insert
    suspend fun insertTable(table: TableEntity)

    @Update
    suspend fun updateTable(table: TableEntity)

    @Query("UPDATE tables SET deletedAt = :deletedAt WHERE id = :tableId")
    suspend fun moveToTrash(tableId: String, deletedAt: Long)

    @Query("UPDATE tables SET deletedAt = NULL WHERE id = :tableId")
    suspend fun restore(tableId: String)
}
```

---

### 10.2 `ColumnDao`

Responsável por colunas.

```kotlin
@Dao
interface ColumnDao {
    @Query("SELECT * FROM columns WHERE tableId = :tableId ORDER BY position ASC")
    fun observeColumns(tableId: String): Flow<List<ColumnEntity>>

    @Insert
    suspend fun insertColumn(column: ColumnEntity)

    @Update
    suspend fun updateColumn(column: ColumnEntity)

    @Query("DELETE FROM columns WHERE id = :columnId")
    suspend fun deleteColumn(columnId: String)
}
```

---

### 10.3 `RowDao`

Responsável por linhas.

```kotlin
@Dao
interface RowDao {
    @Query("SELECT * FROM rows WHERE tableId = :tableId ORDER BY position ASC")
    fun observeRows(tableId: String): Flow<List<RowEntity>>

    @Insert
    suspend fun insertRow(row: RowEntity)

    @Update
    suspend fun updateRow(row: RowEntity)

    @Query("DELETE FROM rows WHERE id = :rowId")
    suspend fun deleteRow(rowId: String)
}
```

---

### 10.4 `CellDao`

Responsável por células.

```kotlin
@Dao
interface CellDao {
    @Query("SELECT * FROM cells WHERE rowId IN (:rowIds)")
    suspend fun getCellsByRows(rowIds: List<String>): List<CellEntity>

    @Query("SELECT * FROM cells WHERE rowId = :rowId AND columnId = :columnId LIMIT 1")
    suspend fun getCell(rowId: String, columnId: String): CellEntity?

    @Insert
    suspend fun insertCell(cell: CellEntity)

    @Update
    suspend fun updateCell(cell: CellEntity)

    @Query("DELETE FROM cells WHERE rowId = :rowId")
    suspend fun deleteCellsByRow(rowId: String)

    @Query("DELETE FROM cells WHERE columnId = :columnId")
    suspend fun deleteCellsByColumn(columnId: String)
}
```

---

## 11. Banco de dados

Arquivo principal:

```text
GuildGridDatabase.kt
```

Exemplo conceitual:

```kotlin
@Database(
    entities = [
        TableEntity::class,
        ColumnEntity::class,
        RowEntity::class,
        CellEntity::class,
        FolderEntity::class
    ],
    version = 1
)
abstract class GuildGridDatabase : RoomDatabase() {
    abstract fun tableDao(): TableDao
    abstract fun columnDao(): ColumnDao
    abstract fun rowDao(): RowDao
    abstract fun cellDao(): CellDao
    abstract fun folderDao(): FolderDao
}
```

### 11.1 Migrations

Mesmo no MVP, o banco deve ser pensado para evoluir.

Regra:

```text
Mudou estrutura de tabela do banco?
Criar migration.
Não apagar dados do usuário sem necessidade.
```

Durante protótipo inicial, pode ser aceitável recriar o banco. Mas antes de versão pública, migrations precisam ser tratadas com cuidado.

---

## 12. Repositories

Repositories escondem detalhes do Room.

A interface e os use cases não precisam saber se os dados vêm de DAO, arquivo, cache ou outra origem.

### 12.1 Interface de domínio

```kotlin
interface TableRepository {
    fun observeTables(): Flow<List<Table>>
    suspend fun getTableDetail(tableId: String): TableDetail?
    suspend fun createTable(input: CreateTableInput): String
    suspend fun updateCell(rowId: String, columnId: String, value: String)
    suspend fun addRow(tableId: String)
    suspend fun addColumn(tableId: String, name: String, type: ColumnType)
    suspend fun moveToTrash(tableId: String)
    suspend fun restore(tableId: String)
}
```

### 12.2 Implementação na camada `data`

```text
data/repository/RoomTableRepository.kt
```

Essa classe usa DAOs internamente.

---

## 13. Modelos de domínio

As entidades do Room não precisam ser iguais aos modelos usados pela interface.

Entidade é como o dado fica salvo.

Modelo de domínio é como o app pensa o dado.

Exemplo:

```kotlin
data class Table(
    val id: String,
    val name: String,
    val updatedAt: Long,
    val isFavorite: Boolean
)
```

```kotlin
data class TableDetail(
    val table: Table,
    val columns: List<TableColumn>,
    val rows: List<TableRow>,
    val cells: Map<CellCoordinate, TableCell>
)
```

```kotlin
data class CellCoordinate(
    val rowId: String,
    val columnId: String
)
```

Essa separação evita que a UI fique presa ao formato exato do banco.

---

## 14. Templates

Templates são atalhos para criação de tabelas.

Eles não criam entidades especiais.

Representação sugerida:

```kotlin
data class TableTemplate(
    val id: String,
    val title: String,
    val description: String,
    val columns: List<TemplateColumn>
)

data class TemplateColumn(
    val name: String,
    val type: ColumnType
)
```

Templates iniciais:

```text
Nota rápida
Compras
Checklist
Inventário doméstico
Controle financeiro simples
Estoque simples
Personalizado
```

Exemplo:

```kotlin
val checklistTemplate = TableTemplate(
    id = "checklist",
    title = "Checklist",
    description = "Lista simples com itens marcáveis.",
    columns = listOf(
        TemplateColumn("Feito", ColumnType.Boolean),
        TemplateColumn("Item", ColumnType.Text)
    )
)
```

---

## 15. Use cases previstos

Use cases representam ações de negócio.

Eles são úteis porque deixam cada operação explícita e testável.

### 15.1 Criação

```text
CreateBlankTableUseCase
CreateTableFromTemplateUseCase
ValidateTableNameUseCase
```

### 15.2 Estrutura

```text
AddColumnUseCase
RenameColumnUseCase
DeleteColumnUseCase
ReorderColumnsUseCase
AddRowUseCase
DeleteRowUseCase
ReorderRowsUseCase
```

### 15.3 Células

```text
UpdateCellUseCase
ToggleBooleanCellUseCase
ClearCellUseCase
```

### 15.4 Organização

```text
RenameTableUseCase
DuplicateTableUseCase
FavoriteTableUseCase
MoveTableToFolderUseCase
MoveTableToTrashUseCase
RestoreTableUseCase
DeleteTablePermanentlyUseCase
```

### 15.5 Exportação

```text
ExportTableToPdfUseCase
ExportTableToCsvUseCase
ExportTableToTxtUseCase
ShareTableUseCase
```

### 15.6 Backup futuro

```text
ExportBackupUseCase
ImportBackupUseCase
ValidateBackupFileUseCase
```

---

## 16. Estados de tela

### 16.1 Home

`HomeUiState` sugerido:

```kotlin
data class HomeUiState(
    val isLoading: Boolean = false,
    val tables: List<TableListItem> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val errorMessage: String? = null
)
```

Eventos possíveis:

```kotlin
sealed interface HomeEvent {
    data object OnCreateTableClick : HomeEvent
    data class OnTableClick(val tableId: String) : HomeEvent
    data class OnSearchChange(val value: String) : HomeEvent
    data class OnFavoriteClick(val tableId: String) : HomeEvent
    data class OnDeleteClick(val tableId: String) : HomeEvent
}
```

---

### 16.2 Criação de tabela

`CreateTableUiState` sugerido:

```kotlin
data class CreateTableUiState(
    val name: String = "",
    val selectedTemplateId: String? = null,
    val templates: List<TableTemplate> = emptyList(),
    val isCreating: Boolean = false,
    val errorMessage: String? = null
)
```

---

### 16.3 Tela de tabela

A tela de tabela precisa suportar dois modos:

```kotlin
enum class TableScreenMode {
    VIEW,
    EDIT
}
```

`TableUiState` sugerido:

```kotlin
data class TableUiState(
    val isLoading: Boolean = false,
    val tableId: String = "",
    val tableName: String = "",
    val mode: TableScreenMode = TableScreenMode.VIEW,
    val columns: List<TableColumn> = emptyList(),
    val rows: List<TableRow> = emptyList(),
    val cells: Map<CellCoordinate, TableCell> = emptyMap(),
    val errorMessage: String? = null
)
```

Eventos possíveis:

```kotlin
sealed interface TableEvent {
    data object OnEditClick : TableEvent
    data object OnDoneClick : TableEvent
    data object OnBackPressed : TableEvent
    data class OnCellClick(val rowId: String, val columnId: String) : TableEvent
    data class OnCellValueChange(val rowId: String, val columnId: String, val value: String) : TableEvent
    data class OnBooleanCellToggle(val rowId: String, val columnId: String) : TableEvent
    data object OnAddRowClick : TableEvent
    data object OnAddColumnClick : TableEvent
    data class OnRenameColumn(val columnId: String, val name: String) : TableEvent
    data class OnDeleteColumn(val columnId: String) : TableEvent
    data class OnDeleteRow(val rowId: String) : TableEvent
    data object OnExportClick : TableEvent
}
```

---

## 17. Modo Visualização e Modo Edição

Essa é uma decisão central da experiência do Guild Grid.

### 17.1 Modo Visualização

Modo padrão ao abrir uma tabela.

Usado para:

- Ler notas.
- Consultar listas.
- Marcar checklists.
- Ver inventários.
- Mostrar uma tabela para outra pessoa.
- Evitar edição acidental.

Interface esperada:

```text
Título da tabela
Conteúdo limpo
Botão Editar
Botão Exportar/Compartilhar
```

Não deve mostrar o tempo todo:

- Botões de adicionar coluna.
- Botões de excluir linha.
- Alças de reordenação.
- Campos de edição de nome de coluna.

### 17.2 Modo Edição

Usado quando o usuário quer alterar estrutura ou conteúdo.

Permite:

- Editar células.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.
- Reordenar linhas ou colunas, se implementado.

Interface esperada:

```text
Título da tabela
Botão Feito
Controles de edição
Células editáveis
Adicionar linha
Adicionar coluna
Menu de ações
```

### 17.3 Comportamento do botão Voltar

Regra:

```text
Se estiver em modo EDIT:
    Voltar muda para modo VIEW.

Se estiver em modo VIEW:
    Voltar retorna para Home.
```

Isso evita que o usuário saia da tabela sem querer enquanto está editando.

### 17.4 Checklists em modo visualização

Para checklists, a visualização deve ser limpa.

Por baixo:

```text
Tabela com coluna Feito e coluna Item
```

Na interface:

```text
☐ Comprar arroz
☑ Comprar café
☐ Comprar leite
```

A célula booleana pode ser alternada mesmo em modo visualização.

Essa é uma exceção aceitável porque marcar checkbox não é editar a estrutura da tabela. É usar a lista.

---

## 18. Navegação

Rotas sugeridas:

```text
home
create_table
table/{tableId}
export/{tableId}
settings
trash
folders
```

Fluxo principal:

```text
home
↓
create_table
↓
table/{tableId}
↓
export/{tableId}
```

Ao abrir `table/{tableId}`, o modo inicial deve ser `VIEW`.

---

## 19. Componentes visuais reutilizáveis

Componentes sugeridos:

```text
GuildTopBar
GuildEmptyState
GuildPrimaryButton
GuildSecondaryButton
GuildTableGrid
GuildTableView
GuildTableEditor
GuildCellView
GuildCellEditor
GuildCheckboxCell
GuildTemplateCard
GuildTableListItem
GuildConfirmDialog
GuildErrorMessage
```

Separar componentes evita que as telas fiquem gigantes.

---

## 20. Renderização da tabela

A tabela pode ter duas renderizações principais:

```text
TableViewContent
TableEditContent
```

Ambas recebem os mesmos dados:

```text
columns
rows
cells
```

Mas renderizam de maneiras diferentes.

### 20.1 Visualização genérica

Usada para tabelas comuns.

Mostra dados de forma limpa, sem controles agressivos.

### 20.2 Visualização específica por template

Alguns templates podem ter uma leitura mais amigável.

Exemplo:

```text
Checklist → lista com checkboxes
Nota rápida → blocos de texto
Compras → lista agrupada simples
```

Importante:

```text
A visualização pode ser específica.
O dado continua sendo tabela genérica.
```

---

## 21. Exportação

A exportação deve respeitar sempre a ordem visual.

Regra:

```text
columns ordenadas por position
rows ordenadas por position
cells mapeadas por rowId + columnId
```

### 21.1 Exportação PDF

Responsável por gerar documento legível.

Uso esperado:

- Enviar lista pelo WhatsApp.
- Imprimir.
- Salvar em Drive.
- Compartilhar por e-mail.

Classe sugerida:

```text
PdfTableExporter
```

### 21.2 Exportação CSV

Responsável por gerar arquivo compatível com planilhas.

Classe sugerida:

```text
CsvTableExporter
```

Atenção:

- Escapar vírgulas.
- Escapar aspas.
- Preservar quebras de linha.

### 21.3 Exportação TXT

Responsável por gerar texto simples.

Classe sugerida:

```text
TxtTableExporter
```

Bom para copiar e colar em conversas.

### 21.4 Compartilhamento

O compartilhamento deve usar Android Share Intent.

Classe sugerida:

```text
AndroidShareService
```

O usuário escolhe o destino:

```text
WhatsApp
Telegram
E-mail
Google Drive
Impressão
Outros apps
```

---

## 22. Regras de negócio obrigatórias

### 22.1 Criação mínima

Tabela em branco deve iniciar com:

```text
1 coluna
1 linha
```

### 22.2 Templates

Template cria apenas colunas iniciais.

Exemplo:

```text
Template Checklist
↓
Table + Column(Feito) + Column(Item)
```

### 22.3 Ordenação

Linhas e colunas devem usar `position`.

Exportação e renderização devem respeitar `position`.

### 22.4 Exclusão de coluna

Excluir uma coluna remove as células ligadas a ela.

O app deve pedir confirmação.

### 22.5 Exclusão de linha

Excluir uma linha remove as células ligadas a ela.

O app deve pedir confirmação se houver dados preenchidos.

### 22.6 Exclusão de tabela

Tabela deve ir para lixeira antes de exclusão definitiva, se a lixeira já existir.

Se lixeira ficar fora do MVP, a exclusão definitiva precisa de confirmação clara.

### 22.7 Edição de célula

No MVP, valor pode ser salvo como texto.

O tipo da coluna pode orientar a interface.

Exemplo:

```text
Column.type = boolean
↓
UI mostra checkbox
↓
Cell.value = true/false
```

### 22.8 Voltar durante edição

Se o usuário apertar voltar enquanto está editando:

```text
Salvar alterações já confirmadas
Sair do modo edição
Voltar para visualização
```

---

## 23. Validações

Validações iniciais:

```text
Nome da tabela não pode ser vazio.
Nome da coluna não pode ser vazio.
Tabela precisa ter pelo menos 1 coluna.
Tabela precisa ter pelo menos 1 linha.
Column.position não deve repetir dentro da mesma tabela.
Row.position não deve repetir dentro da mesma tabela.
```

Validações futuras:

```text
number aceita apenas número.
date aceita data válida.
money aceita valor monetário.
boolean aceita true/false.
```

---

## 24. Tratamento de erros

O app deve evitar mensagens técnicas para o usuário.

Ruim:

```text
SQLiteConstraintException
```

Bom:

```text
Não foi possível salvar esta alteração.
Tente novamente.
```

Logs internos podem ser técnicos, mas mensagens visíveis precisam ser simples.

Erros comuns:

```text
Falha ao criar tabela.
Falha ao salvar célula.
Falha ao exportar PDF.
Falha ao compartilhar arquivo.
Falha ao restaurar backup.
```

---

## 25. Privacidade e segurança local

O Guild Grid não deve coletar dados desnecessários.

Para o MVP:

```text
Sem login.
Sem servidor próprio.
Sem envio automático de dados.
Sem analytics obrigatórios.
Dados salvos localmente no dispositivo.
Compartilhamento somente por ação explícita do usuário.
```

Se futuramente houver analytics ou crash reporting, isso deverá ser documentado na política de privacidade e configurado de forma transparente.

---

## 26. Backup e restauração

Backup pode ficar fora do MVP, mas a arquitetura deve permitir evolução.

Formato sugerido:

```text
.gnt
```

Esse arquivo pode conter JSON estruturado:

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

Fluxo futuro:

```text
Exportar backup
↓
Gerar arquivo .gnt
↓
Usuário escolhe onde salvar
```

Restauração:

```text
Selecionar arquivo .gnt
↓
Validar versão
↓
Validar estrutura
↓
Importar dados
```

---

## 27. Estratégia de implementação do MVP

O MVP deve ser implementado em fases técnicas pequenas.

### Fase 1 — Projeto base

Objetivo:

```text
Criar app Android navegável, ainda sem banco real.
```

Entregas:

- Projeto Android criado.
- Tema inicial.
- Navigation Compose.
- Home mockada.
- Tela de criação mockada.
- Tela de tabela mockada.
- Modo visualização e edição simulados em memória.

Commits sugeridos:

```text
chore: create android project
feat: add base theme
feat: add navigation graph
feat: add mock home screen
feat: add mock table screen with view and edit modes
```

---

### Fase 2 — Banco local

Objetivo:

```text
Adicionar Room e entidades principais.
```

Entregas:

- Room configurado.
- Entities criadas.
- DAOs básicos.
- Database.
- Repository inicial.

Commits sugeridos:

```text
feat: add room database
feat: add table column row cell entities
feat: add initial daos
feat: add table repository
```

---

### Fase 3 — Criação real de tabela

Objetivo:

```text
Criar e listar tabelas reais salvas no dispositivo.
```

Entregas:

- Criar tabela em branco.
- Criar tabela por template.
- Listar tabelas na Home.
- Abrir tabela por ID.

Commits sugeridos:

```text
feat: create blank table
feat: create table from template
feat: list saved tables on home
feat: open table detail by id
```

---

### Fase 4 — Editor funcional

Objetivo:

```text
Permitir edição real da estrutura e dos dados.
```

Entregas:

- Editar célula.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.

Commits sugeridos:

```text
feat: update table cell
feat: add table row
feat: add table column
feat: rename table column
feat: delete table row
feat: delete table column
```

---

### Fase 5 — Visualização limpa

Objetivo:

```text
Melhorar a experiência de uso fora do modo edição.
```

Entregas:

- Modo visualização como padrão.
- Botão Editar.
- Botão Feito.
- Back behavior correto.
- Checklist com checkbox marcável em visualização.

Commits sugeridos:

```text
feat: make view mode default for table screen
feat: add edit and done table actions
feat: handle back press in edit mode
feat: add checklist view mode interactions
```

---

### Fase 6 — Exportação e compartilhamento

Objetivo:

```text
Permitir que o usuário envie seus dados para fora do app.
```

Entregas:

- Exportar PDF.
- Exportar TXT.
- Exportar CSV, se não atrasar.
- Compartilhar via Android Share Intent.

Commits sugeridos:

```text
feat: export table to txt
feat: export table to csv
feat: export table to pdf
feat: share exported table
```

---

### Fase 7 — Organização básica

Objetivo:

```text
Melhorar uso com várias tabelas.
```

Entregas negociáveis:

- Favoritos.
- Recentes.
- Busca simples.
- Duplicar tabela.
- Lixeira.

Commits sugeridos:

```text
feat: favorite tables
feat: search tables
feat: duplicate table
feat: move table to trash
feat: restore table from trash
```

---

### Fase 8 — Preparação para loja

Objetivo:

```text
Preparar versão testável/publicável.
```

Entregas:

- Ícone.
- Nome final.
- Descrição curta.
- Descrição longa.
- Screenshots.
- Política de privacidade.
- Testes manuais.
- Versão 1.0.

Commits sugeridos:

```text
chore: add app icon
chore: prepare store assets
docs: add privacy policy
test: add manual test checklist
chore: prepare version 1.0
```

---

## 28. Padrão de commits

Usar commits pequenos e claros.

Padrão sugerido:

```text
feat: nova funcionalidade
fix: correção de bug
docs: documentação
chore: configuração, build, dependências
refactor: alteração interna sem mudar comportamento
test: testes
style: ajuste visual sem mudança de regra
```

Exemplos bons:

```text
feat: add table creation screen
feat: persist tables with room
feat: add table view and edit modes
fix: prevent empty table name
refactor: move export logic to core module
docs: add development guide
```

Exemplos ruins:

```text
update
arrumei coisas
mudanças
final
agora vai
```

---

## 29. Definição de pronto

Uma tarefa só deve ser considerada pronta quando:

```text
Compila sem erro.
Funciona manualmente no emulador ou aparelho.
Não quebra fluxo existente.
Nome de classes e funções está claro.
Não adiciona regra de negócio dentro da UI sem necessidade.
Foi feito commit específico.
Documentação foi atualizada se a decisão mudou.
```

Para funcionalidades de banco:

```text
Dados persistem ao fechar e reabrir o app.
```

Para funcionalidades de exportação:

```text
Arquivo gerado abre corretamente fora do app.
Compartilhamento funciona pelo Share Intent.
```

---

## 30. Testes manuais do MVP

### 30.1 Navegação

- Abrir app.
- Ir para nova tabela.
- Criar tabela.
- Abrir tabela.
- Voltar para Home.

### 30.2 Criação

- Criar tabela em branco.
- Criar checklist.
- Criar lista de compras.
- Criar inventário.

### 30.3 Visualização e edição

- Abrir tabela e confirmar que entra em modo visualização.
- Tocar no lápis e entrar em edição.
- Editar célula.
- Tocar em Feito e voltar para visualização.
- Entrar em edição novamente.
- Pressionar Voltar e confirmar retorno para visualização.
- Pressionar Voltar em visualização e retornar para Home.

### 30.4 Checklist

- Criar checklist.
- Adicionar itens.
- Sair do modo edição.
- Marcar e desmarcar checkboxes em modo visualização.
- Fechar app.
- Reabrir e confirmar que os estados continuam salvos.

### 30.5 Persistência

- Criar tabela.
- Adicionar colunas.
- Adicionar linhas.
- Preencher células.
- Fechar app.
- Reabrir app.
- Confirmar dados.

### 30.6 Exportação

- Exportar PDF.
- Abrir PDF fora do app.
- Compartilhar PDF no WhatsApp.
- Exportar TXT.
- Compartilhar TXT.
- Exportar CSV, se implementado.
- Abrir CSV em planilha.

### 30.7 Organização

- Favoritar tabela.
- Pesquisar tabela.
- Duplicar tabela.
- Excluir tabela.
- Restaurar da lixeira, se implementado.

---

## 31. Testes automatizados futuros

O MVP pode começar com testes manuais, mas o projeto deve evoluir para alguns testes automatizados.

### 31.1 Testes de domínio

Bons candidatos:

```text
CreateTableFromTemplateUseCase
ValidateTableNameUseCase
DuplicateTableUseCase
ExportTableToCsvUseCase
ToggleBooleanCellUseCase
```

### 31.2 Testes de repository

Bons candidatos:

```text
Criar tabela e buscar por ID.
Adicionar linha e confirmar ordenação.
Adicionar coluna e confirmar position.
Atualizar célula e confirmar valor.
Mover tabela para lixeira.
```

### 31.3 Testes de UI futuros

Bons candidatos:

```text
Criar tabela pelo fluxo visual.
Alternar entre modo visualização e edição.
Marcar checkbox em checklist.
Exportar tabela.
```

---

## 32. Riscos técnicos

### 32.1 Tabela grande no celular

Risco:

```text
Muitas linhas e colunas podem prejudicar performance.
```

Mitigação:

```text
Começar com foco em tabelas pequenas.
Usar LazyColumn/LazyRow quando necessário.
Evitar renderizar controles pesados em modo visualização.
```

### 32.2 Escopo virar planilha completa

Risco:

```text
Adicionar fórmulas, gráficos e recursos avançados cedo demais.
```

Mitigação:

```text
Manter MVP focado.
Registrar ideias futuras sem implementar agora.
```

### 32.3 Misturar regra de negócio com UI

Risco:

```text
Screens Compose ficarem gigantes e difíceis de manter.
```

Mitigação:

```text
Usar ViewModel, UseCases e componentes menores.
```

### 32.4 Exportação PDF trabalhosa

Risco:

```text
PDF pode consumir mais tempo que o esperado.
```

Mitigação:

```text
Começar com layout simples.
Garantir legibilidade antes de beleza.
TXT pode entrar antes como exportação mais simples.
```

### 32.5 Backup sem cloud

Risco:

```text
Usuário perde dados se trocar de aparelho.
```

Mitigação:

```text
Adicionar backup manual em versão posterior.
Documentar que no MVP os dados ficam locais.
```

---

## 33. Decisões arquiteturais registradas

### ADR-001 — Tudo é tabela

O app usa `Table`, `Column`, `Row` e `Cell` como núcleo.

Notas, listas, checklists e inventários são variações de tabela.

---

### ADR-002 — Offline-first

O app funciona sem internet e salva dados localmente com Room/SQLite.

---

### ADR-003 — Sem login no MVP

O usuário instala, abre e usa.

Não há autenticação no MVP.

---

### ADR-004 — Templates são atalhos

Templates apenas criam colunas iniciais.

Eles não criam entidades especiais no banco.

---

### ADR-005 — Separação entre visualização e edição

Abrir tabela leva ao modo visualização.

Editar é uma ação explícita.

Feito ou Voltar retorna para visualização.

---

### ADR-006 — UI não acessa DAO diretamente

A interface conversa com ViewModel.

ViewModel chama UseCase.

UseCase chama Repository.

Repository usa DAO.

---

### ADR-007 — Exportação respeita ordem visual

PDF, CSV e TXT devem respeitar `Column.position` e `Row.position`.

---

## 34. O que não implementar agora

Fora do MVP:

```text
Login
Cloud
Sincronização
IA
Colaboração em tempo real
Fórmulas avançadas
Gráficos
Macros
Widgets
Marketplace de templates
Backend
Multiusuário
Permissões por usuário
Assinatura obrigatória
```

Essas funções podem ser registradas como ideias futuras, mas não devem bloquear a versão inicial.

---

## 35. Ordem recomendada para começar o código

A ordem prática mais segura é:

```text
1. Criar projeto Android.
2. Configurar Git.
3. Criar tema e navegação.
4. Criar telas mockadas.
5. Implementar modo visualização/edição em memória.
6. Adicionar Room.
7. Criar entidades.
8. Criar DAOs.
9. Criar repository.
10. Criar use cases de criação.
11. Conectar Home ao banco.
12. Conectar TableScreen ao banco.
13. Implementar edição real de célula.
14. Implementar linha/coluna.
15. Implementar templates.
16. Implementar exportação simples.
17. Implementar compartilhamento.
18. Polir interface.
19. Testar manualmente.
20. Preparar versão de teste.
```

Essa ordem evita começar pela parte mais difícil antes de ter a base funcionando.

---

## 36. Critério técnico de MVP concluído

O MVP técnico estará concluído quando:

```text
O app abre sem login.
O usuário cria uma tabela em branco.
O usuário cria uma tabela por template.
A tabela abre primeiro em modo visualização.
O usuário entra em modo edição pelo botão de editar.
O usuário edita células.
O usuário adiciona linhas.
O usuário adiciona colunas.
O usuário toca em Feito e volta para visualização.
O usuário pressiona Voltar em edição e volta para visualização.
Os dados persistem após fechar e abrir o app.
O usuário exporta PDF ou TXT.
O usuário compartilha pelo Share Intent.
```

Sem:

```text
Login
Internet obrigatória
Backend
Cloud
Assinatura obrigatória
Anúncios
```

---

## 37. Resumo para portfólio

Descrição técnica curta:

> Guild Grid é um aplicativo Android offline-first construído com Kotlin, Jetpack Compose, Room e SQLite. O projeto usa arquitetura em camadas, separação entre apresentação, domínio e dados, e um motor genérico baseado em Table, Column, Row e Cell para representar notas, listas, checklists, inventários e tabelas simples. O app prioriza uso local, privacidade, visualização limpa e exportação/compartilhamento de dados.

Pontos fortes para destacar:

```text
Arquitetura offline-first.
Persistência local com Room/SQLite.
Modelo genérico de tabela.
Templates como atalhos, não entidades duplicadas.
Separação entre modo visualização e modo edição.
Exportação PDF/CSV/TXT.
Compartilhamento nativo Android.
Sem login e sem backend no MVP.
Documentação de produto e desenvolvimento.
```

---

## 38. Próximo documento recomendado

Depois deste arquivo, o próximo documento útil será:

```text
TASKS.md
```

Objetivo do `TASKS.md`:

```text
Transformar o DEVELOPMENT.md em tarefas pequenas de implementação.
Cada tarefa deve virar um commit ou uma issue.
```

Exemplo:

```text
[ ] Criar projeto Android
[ ] Configurar tema base
[ ] Criar Navigation Graph
[ ] Criar HomeScreen mockada
[ ] Criar TableScreen mockada
[ ] Criar enum TableScreenMode
[ ] Implementar botão Editar
[ ] Implementar botão Feito
```

Isso ajuda a manter o desenvolvimento guiado e reduz a sensação de projeto infinito.
