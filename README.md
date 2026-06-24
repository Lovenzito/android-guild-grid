# Guild Grid

> Aplicativo Android offline-first para criar notas estruturadas, listas e tabelas simples no celular.

**Status:** conceito de produto + planejamento de MVP  
**Plataforma alvo:** Android  
**Modelo:** offline, sem login, sem anúncios, sem assinatura obrigatória  
**Nome provisório:** Guild Grid  
**Família de marca:** Guild

---

## 1. Visão do produto

Guild Grid é um aplicativo Android pensado para resolver um problema simples: registrar informações estruturadas no celular sem a complexidade de uma planilha tradicional.

O aplicativo fica no meio do caminho entre um bloco de notas e uma planilha.

Ele é mais organizado que um bloco de notas comum, porque permite colunas, linhas, listas, checklists e tabelas. Ao mesmo tempo, é mais simples que Excel, Google Sheets, Notion ou Airtable, porque não tenta ser uma ferramenta corporativa completa.

A proposta central é:

> Abrir o app, criar uma estrutura simples, preencher informações e compartilhar quando necessário.

O produto deve ser rápido, direto e previsível.

---

## 2. Problema que o app resolve

No celular, existem dois extremos comuns.

De um lado, o usuário tem blocos de notas simples. Eles são rápidos, mas não têm estrutura. Quando a informação cresce, vira um texto bagunçado.

Exemplo:

```text
Arroz 2
Feijão 1
Leite 3
Ovos 1
Café 1
```

Isso funciona por pouco tempo, mas fica ruim quando o usuário quer separar quantidade, categoria, local, status ou observações.

Do outro lado, existem planilhas completas. Elas são poderosas, mas no celular costumam ser mais lentas, cheias de botões, fórmulas, menus e funções que muitos usuários não precisam.

Guild Grid ocupa esse espaço intermediário:

```text
Mais estruturado que bloco de notas.
Mais simples que planilha.
Mais rápido que ferramentas corporativas.
```

---

## 3. Público-alvo

Guild Grid é voltado para usuários que precisam registrar informações simples, mas com alguma organização visual.

Exemplos de público:

- Pessoas que fazem listas de compras.
- Pessoas que controlam itens da casa.
- Pequenos vendedores que precisam de controle simples.
- Usuários que organizam checklists de viagem.
- Pessoas que controlam gastos de forma básica.
- Usuários que precisam de inventário pessoal.
- Pessoas que querem uma tabela rápida sem abrir uma planilha completa.
- Usuários que preferem apps offline e sem conta.

O foco inicial não é empresa grande. O foco é uso pessoal, doméstico, autônomo e pequeno controle operacional.

---

## 4. Posicionamento

Guild Grid não quer competir diretamente com Excel, Google Sheets, Notion ou Airtable.

Essas ferramentas são amplas e poderosas. Guild Grid deve ser pequeno, direto e confortável no celular.

O posicionamento correto é:

> Um app simples para criar tabelas rápidas, listas estruturadas e notas organizadas offline.

O diferencial não é ter mais recursos.

O diferencial é ter menos atrito.

---

## 5. Princípios do produto

Toda decisão de produto deve respeitar os princípios abaixo.

### 5.1 Offline First

O aplicativo deve funcionar sem internet.

Os dados principais ficam no aparelho do usuário usando banco local. Isso reduz custo, elimina dependência de servidor e melhora a privacidade.

Benefícios:

- Funciona sem rede.
- Não depende de login.
- Não exige backend.
- Não gera custo mensal de infraestrutura.
- Reduz complexidade de privacidade e autenticação.

### 5.2 Sem login

O fluxo ideal é:

```text
Instalar
↓
Abrir
↓
Criar tabela
↓
Usar
```

O usuário não deve precisar criar conta para usar o aplicativo.

### 5.3 Sem anúncios

O app deve transmitir sensação de limpeza e confiança.

Anúncios quebrariam a proposta de simplicidade, especialmente para um app de organização pessoal.

### 5.4 Sem assinatura obrigatória

O produto combina melhor com pagamento único ou versão gratuita limitada.

A proposta é utilitária. O usuário deve sentir que comprou uma ferramenta simples, não que entrou em mais uma mensalidade.

### 5.5 Sem complexidade desnecessária

Toda funcionalidade nova deve passar por uma pergunta:

> Isso torna o uso mais rápido ou mais claro?

Se a resposta for não, a funcionalidade não entra no MVP.

---

## 6. Conceito principal: tudo é uma tabela

O app possui apenas um motor principal de dados: tabela.

Notas, listas de compras, checklists, inventários e controles simples são variações de tabela.

Isso evita criar várias estruturas internas diferentes.

### 6.1 Nota rápida

Uma nota rápida pode ser representada como uma tabela de uma coluna.

```text
Tabela: Nota rápida
Colunas: Conteúdo
Linhas: várias entradas de texto
```

### 6.2 Lista de compras

Uma lista de compras pode ser uma tabela com duas ou três colunas.

```text
Tabela: Compras
Colunas: Item, Quantidade, Categoria
```

### 6.3 Checklist

Um checklist pode ser uma tabela com uma coluna booleana e uma coluna de texto.

```text
Tabela: Checklist
Colunas: Feito, Item
```

### 6.4 Inventário

Um inventário doméstico pode ser uma tabela com item, quantidade e local.

```text
Tabela: Inventário de Casa
Colunas: Item, Quantidade, Local
```

### 6.5 Controle financeiro simples

Um controle financeiro básico também pode ser uma tabela.

```text
Tabela: Controle Financeiro
Colunas: Data, Descrição, Tipo, Valor
```

---

## 7. Decisão arquitetural principal

### ADR-001 — Tudo é tabela

**Decisão:** o app não terá entidades separadas como `Note`, `ShoppingList`, `Checklist` e `Inventory` no núcleo do sistema.

O núcleo será composto por:

- Table
- Column
- Row
- Cell

Templates são apenas atalhos para criar tabelas com colunas iniciais.

**Motivo:** evitar duplicação de lógica.

Se cada tipo de conteúdo tivesse sua própria implementação, o app precisaria manter regras separadas para criar, editar, excluir, exportar, duplicar, buscar e compartilhar cada tipo.

Com o modelo único, o mesmo motor atende todos os casos.

**Consequência positiva:** manutenção mais simples.

**Consequência negativa:** algumas experiências específicas podem exigir adaptações visuais no futuro.

### ADR-002 — Separação entre visualização e edição

**Decisão:** cada tabela terá dois modos principais de interface:

- Modo Visualização
- Modo Edição

**Motivo:** o usuário nem sempre está alterando a estrutura da tabela. Muitas vezes ele apenas quer consultar uma lista, marcar itens, ler uma nota, acompanhar um inventário ou mostrar a informação de forma limpa para outra pessoa.

**Comportamento esperado:**

```text
Abrir tabela
↓
Modo Visualização
↓
Tocar em editar
↓
Modo Edição
↓
Tocar em Feito ou Voltar
↓
Modo Visualização
```

**Consequência positiva:** o app fica mais confortável para uso diário, reduz toques acidentais e deixa a interface menos poluída.

**Consequência técnica:** o motor de dados continua sendo tabela, coluna, linha e célula. O que muda é a forma como a interface apresenta esses dados.


---

## 8. Fluxo principal do usuário

O fluxo principal esperado é:

```text
Home
↓
Nova tabela
↓
Escolher template ou criar em branco
↓
Tabela criada
↓
Modo Visualização
↓
Editar quando necessário
↓
Modo Edição
↓
Feito ou Voltar
↓
Modo Visualização
↓
Exportar ou compartilhar
```

A experiência deve favorecer ações rápidas.

A regra principal é:

```text
Abrir tabela = visualizar e usar.
Editar = ação intencional.
```

O usuário não deve precisar entender banco de dados, planilhas ou fórmulas.

---

## 9. Tela inicial

A tela inicial apresenta as tabelas existentes.

Quando não houver nenhuma tabela, o app mostra um estado vazio com chamada para ação.

Exemplo:

```text
Nada por aqui ainda.
Crie sua primeira tabela ou lista.

[ + Nova tabela ]
```

A tela inicial também deve permitir acesso a ações globais.

Ações globais previstas:

- Configurações
- Backup / Restaurar
- Sobre
- Aparência
- Lixeira

---

## 10. Criação de tabela

O app deve oferecer duas formas de criação.

### 10.1 Criação por template

Fluxo indicado para quando o usuário já sabe o tipo de estrutura que quer usar.

Exemplos:

- Nota rápida
- Compras
- Checklist
- Inventário
- Finanças
- Estoque
- Treinos
- Personalizado

O usuário escolhe um template, define ou confirma o nome da tabela e começa com uma estrutura pronta.

Exemplo de template de compras:

```text
Nome: Lista de Compras
Colunas: Item, Qtd, Categoria
Linhas iniciais: 0 ou exemplos removíveis
```

### 10.2 Criação mínima e direta

Fluxo indicado para uso rápido.

O usuário informa apenas o nome da tabela.

O app cria uma estrutura mínima:

```text
1 coluna
1 linha
```

Depois o usuário pode adicionar novas colunas e linhas conforme precisar.

Esse fluxo é importante porque reduz atrito. Ele permite criar uma tabela em poucos segundos.

---

## 11. Templates previstos

### 11.1 Nota rápida

Estrutura sugerida:

```text
Conteúdo
```

Uso:

- Ideias rápidas
- Lembretes
- Textos curtos
- Anotações livres

### 11.2 Compras

Estrutura sugerida:

```text
Item | Qtd | Categoria
```

Uso:

- Mercado
- Atacado
- Lista de cozinha
- Lista de reposição

### 11.3 Checklist

Estrutura sugerida:

```text
Feito | Item
```

Uso:

- Viagem
- Tarefas
- Rotinas
- Conferência de itens

### 11.4 Inventário doméstico

Estrutura sugerida:

```text
Item | Qtd | Local
```

Uso:

- Casa
- Ferramentas
- Estoque pessoal
- Organização de cômodos

### 11.5 Controle financeiro simples

Estrutura sugerida:

```text
Data | Descrição | Tipo | Valor
```

Uso:

- Entradas
- Saídas
- Gastos do mês
- Controle simples de caixa

### 11.6 Estoque simples

Estrutura sugerida:

```text
Produto | Qtd | Local | Status
```

Uso:

- Pequeno estoque
- Oficina
- Peças
- Produtos de venda

---

## 12. Modo visualização e modo edição

A tabela não deve funcionar apenas como uma tela de edição.

Depois que o usuário cria ou altera uma tabela, ele precisa conseguir usá-la de forma limpa, sem botões e controles ocupando espaço o tempo todo.

Por isso, cada tabela possui dois modos de uso.

---

### 12.1 Modo Visualização

O modo visualização é o modo padrão ao abrir uma tabela.

Ele serve para uso diário.

Funções principais:

- Ler uma nota com menos ruído visual.
- Consultar uma lista.
- Marcar e desmarcar itens de checklist.
- Visualizar uma tabela sem risco de editar sem querer.
- Mostrar uma lista para outra pessoa.
- Conferir informações antes de exportar ou compartilhar.

Exemplo de checklist em modo visualização:

```text
☐ Passaporte
☑ Carregador
☑ Remédios
☐ Documentos
```

Por baixo, esse checklist continua sendo uma tabela com colunas e linhas.

Exemplo interno:

```text
Tabela: Checklist Viagem
Colunas: Feito, Item
Linhas: Passaporte, Carregador, Remédios, Documentos
```

A diferença está apenas na apresentação visual.

---

### 12.2 Modo Edição

O modo edição é usado quando o usuário realmente quer modificar a tabela.

Funções principais:

- Editar células.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.
- Reordenar dados.
- Alterar estrutura da tabela.

O usuário entra nesse modo tocando no ícone de edição.

---

### 12.3 Saída do modo edição

O app deve oferecer duas formas naturais de sair da edição:

```text
Tocar em Feito
```

ou

```text
Pressionar Voltar
```

Nos dois casos, o comportamento esperado é:

```text
Salvar alterações
↓
Sair do modo edição
↓
Voltar para visualização limpa
```

Isso torna o uso mais natural no celular, principalmente para listas e checklists.

---

### 12.4 Regra de experiência

A regra recomendada é:

```text
Abrir tabela → Modo Visualização
Tocar no lápis → Modo Edição
Tocar em Feito ou Voltar → Modo Visualização
```

Essa separação evita que o app pareça uma planilha complexa o tempo inteiro.

O usuário edita quando precisa editar.

O usuário visualiza quando precisa usar.

---

### 12.5 Impacto nos templates

Cada template pode ter uma visualização mais adequada.

Exemplos:

```text
Nota rápida
→ Visualização como texto limpo
```

```text
Checklist
→ Visualização como lista de itens marcáveis
```

```text
Compras
→ Visualização como lista/tabela simples
```

```text
Inventário
→ Visualização como tabela compacta
```

A estrutura interna continua igual.

O que muda é o modo como os dados são exibidos para o usuário.

---

## 13. Editor de tabela

O editor é a tela usada quando o usuário decide alterar a tabela.

Ele não deve ser confundido com o modo visualização.

No fluxo ideal, a tabela abre primeiro em visualização limpa. O usuário toca no ícone de edição apenas quando quiser modificar algo.

O editor deve permitir:

- Ver linhas e colunas.
- Editar células.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.
- Reordenar coluna.
- Buscar ou filtrar dados.
- Ordenar dados.

O editor deve ser simples o suficiente para uso com o polegar no celular.

A tela não deve tentar reproduzir uma planilha completa. O foco é edição rápida e intencional.

Ao tocar em **Feito** ou pressionar **Voltar**, o app deve salvar as alterações e retornar para a visualização limpa.

---

## 14. Ações da tabela

Ações previstas para uma tabela:

- Renomear
- Duplicar
- Exportar
- Compartilhar
- Excluir
- Mover para pasta
- Adicionar aos favoritos

Essas ações operam sobre a tabela inteira.

Exemplo:

```text
Tabela: Compras
Ação: Duplicar
Resultado: Compras - Cópia
```

Duplicar tabela é especialmente útil para checklists recorrentes.

---

## 15. Organização

O app pode organizar tabelas por três visões principais.

### 15.1 Pastas

Pastas ajudam a separar contextos.

Exemplos:

- Casa
- Trabalho
- Estudos
- Finanças

### 15.2 Favoritos

Favoritos ajudam o usuário a acessar rapidamente tabelas importantes.

Exemplos:

- Compras
- Controle Financeiro
- Checklist Viagem

### 15.3 Recentes

Recentes ajudam o usuário a voltar rapidamente ao que estava usando.

A ordenação pode usar o campo `updated_at` da tabela.

---

## 16. Lixeira

A exclusão inicial deve ser uma exclusão lógica.

Quando o usuário exclui uma tabela, ela vai para a lixeira.

Na lixeira, o usuário pode:

- Restaurar tabela.
- Excluir definitivamente.

Regra sugerida:

```text
Itens na lixeira podem ser removidos definitivamente após 30 dias.
```

Para o MVP, a lixeira pode ser simplificada ou deixada para uma fase posterior, desde que a exclusão definitiva seja confirmada com clareza.

---

## 17. Exportação e compartilhamento

Exportação é uma das partes mais importantes do produto.

O usuário deve conseguir transformar uma tabela em arquivo ou texto compartilhável.

Formatos previstos:

- PDF
- CSV
- TXT
- Compartilhamento via Android Share Intent

### 17.1 PDF

O PDF deve gerar um documento formatado e legível.

Uso esperado:

- Enviar lista para alguém.
- Imprimir.
- Salvar em Drive.
- Mandar por WhatsApp ou e-mail.

### 17.2 CSV

O CSV deve permitir abertura em Excel, Google Sheets e LibreOffice.

Uso esperado:

- Exportar dados para planilha.
- Enviar para outra pessoa editar.
- Fazer backup manual em formato aberto.

### 17.3 TXT

O TXT deve gerar uma versão simples em texto puro.

Uso esperado:

- Copiar e colar em conversa.
- Enviar uma lista simples.
- Compartilhar sem formatação pesada.

### 17.4 Compartilhar

O compartilhamento deve usar os recursos nativos do Android.

Destinos comuns:

- WhatsApp
- Telegram
- E-mail
- Google Drive
- Bluetooth
- Apps de impressão

---

## 18. Camada de dados offline

O app deve usar armazenamento local.

Stack prevista:

- Room
- SQLite

O Room fornece uma camada mais segura e produtiva sobre o SQLite.

O SQLite é o banco local embutido no dispositivo.

---

## 19. Modelo de dados conceitual

### 19.1 Table

Representa uma tabela criada pelo usuário.

Campos sugeridos:

```text
id
name
created_at
updated_at
deleted_at
folder_id
is_favorite
```

### 19.2 Column

Representa uma coluna de uma tabela.

Campos sugeridos:

```text
id
table_id
name
position
type
created_at
updated_at
```

Tipos iniciais possíveis:

```text
text
number
boolean
date
money
```

Para o MVP, é aceitável começar com tudo como texto e evoluir depois.

### 19.3 Row

Representa uma linha da tabela.

Campos sugeridos:

```text
id
table_id
position
created_at
updated_at
```

### 19.4 Cell

Representa o valor de uma célula, sempre ligada a uma linha e a uma coluna.

Campos sugeridos:

```text
id
row_id
column_id
value
created_at
updated_at
```

### 19.5 Folder

Representa uma pasta de organização.

Campos sugeridos:

```text
id
name
created_at
updated_at
```

Pastas podem entrar depois do MVP se atrasarem a entrega.

---

## 20. Regras de negócio

### 20.1 Criação mínima

Uma tabela criada sem template deve iniciar com:

```text
1 coluna
1 linha
```

### 20.2 Templates

Templates apenas criam colunas iniciais.

Eles não criam tipos especiais de tabela.

Exemplo:

```text
Template Compras = Table + Columns(Item, Qtd, Categoria)
```

### 20.3 Ordenação

Linhas e colunas devem possuir campo `position`.

Isso permite reordenar sem depender do `id`.

### 20.4 Exclusão de coluna

Antes de excluir uma coluna, o app deve avisar que os dados daquela coluna serão removidos.

### 20.5 Exclusão de tabela

Antes de excluir uma tabela, o app deve pedir confirmação.

Idealmente, a tabela vai para a lixeira antes da exclusão definitiva.

### 20.6 Edição de célula

A edição deve ser rápida.

O usuário toca na célula, edita e confirma.

No MVP, a célula pode armazenar tudo como texto.

### 20.7 Exportação

A exportação deve respeitar a ordem visual das colunas e linhas.

Ou seja:

```text
Column.position
Row.position
```

são os campos que controlam a saída do PDF, CSV e TXT.

---

## 21. Arquitetura técnica prevista

Stack recomendada:

- Kotlin
- Jetpack Compose
- Navigation Compose
- Room
- SQLite
- ViewModel
- Coroutines
- Android PDFDocument
- Android Share Intent

---

## 22. Camadas do app

Uma organização simples e profissional pode seguir este modelo:

```text
app/
├── data/
│   ├── local/
│   │   ├── dao/
│   │   ├── entity/
│   │   └── database/
│   └── repository/
├── domain/
│   ├── model/
│   ├── usecase/
│   └── rules/
├── presentation/
│   ├── home/
│   ├── create/
│   ├── tableview/
│   ├── editor/
│   ├── export/
│   ├── settings/
│   └── components/
└── core/
    ├── theme/
    ├── navigation/
    ├── util/
    └── sharing/
```

Essa estrutura separa responsabilidades.

A interface não deve conversar diretamente com o banco.

Fluxo ideal:

```text
Compose Screen
↓
ViewModel
↓
Use Case
↓
Repository
↓
Room DAO
↓
SQLite
```

---

## 23. Responsabilidades por camada

### 23.1 Presentation

Contém as telas e componentes visuais.

Exemplos:

- HomeScreen
- CreateTableScreen
- TemplatePickerScreen
- TableViewScreen
- TableEditorScreen
- ExportScreen
- SettingsScreen

### 23.2 ViewModel

Controla estado de tela e eventos do usuário.

Exemplos:

- Carregar tabelas.
- Criar tabela.
- Editar célula.
- Excluir linha.
- Adicionar coluna.

### 23.3 Domain

Contém regras de negócio independentes da interface.

Exemplos:

- Criar tabela a partir de template.
- Validar nome de tabela.
- Duplicar tabela.
- Preparar dados para visualização.
- Preparar dados para exportação.

### 23.4 Data

Contém persistência local.

Exemplos:

- Entities do Room.
- DAOs.
- Migrations.
- Repositories.

### 23.5 Core

Contém utilitários globais.

Exemplos:

- Tema.
- Navegação.
- Formatadores.
- Exportadores.
- Componentes compartilhados.

---

## 24. Telas principais

### 24.1 Home

Funções:

- Listar tabelas.
- Mostrar estado vazio.
- Criar nova tabela.
- Acessar favoritos.
- Acessar recentes.
- Acessar configurações.

### 24.2 Nova tabela

Funções:

- Escolher template.
- Começar do zero.
- Informar nome.
- Confirmar estrutura inicial.

### 24.3 Pré-visualização

Funções:

- Mostrar como a tabela será criada.
- Confirmar criação.
- Evitar surpresa no usuário.

Essa tela pode ser opcional no MVP para reduzir escopo.

### 24.4 Visualização da tabela

Funções:

- Mostrar a tabela de forma limpa.
- Ler notas sem controles de edição na tela.
- Consultar listas.
- Marcar e desmarcar checkboxes.
- Conferir dados antes de compartilhar.
- Entrar no modo edição pelo ícone de lápis.

### 24.5 Editor

Funções:

- Editar células.
- Adicionar linhas.
- Adicionar colunas.
- Renomear colunas.
- Excluir linhas e colunas.
- Acessar menu da tabela.
- Sair pelo botão **Feito**.
- Sair pelo botão **Voltar** retornando para visualização.

### 24.6 Exportação

Funções:

- Escolher PDF, CSV ou TXT.
- Compartilhar arquivo.
- Compartilhar texto simples.

### 24.7 Configurações

Funções:

- Backup e restauração.
- Aparência.
- Idioma.
- Sobre o app.
- Avaliar app.

---

## 25. Backup e restauração

O backup deve ser manual.

Formato sugerido:

```text
.gnt
```

O arquivo `.gnt` pode ser internamente um JSON compactado ou um arquivo estruturado contendo tabelas, colunas, linhas e células.

Para o MVP, backup pode ser adiado.

Para versão 1.0, backup manual é importante porque o app não terá cloud.

Fluxo esperado:

```text
Configurações
↓
Backup / Restaurar
↓
Exportar arquivo .gnt
```

Restauração:

```text
Selecionar arquivo .gnt
↓
Validar estrutura
↓
Importar dados
```

---

## 26. Privacidade

Como o app é offline-first e sem login, a política de privacidade pode ser simples.

Pontos principais:

- O app não exige cadastro.
- O app não envia dados para servidor próprio.
- Os dados ficam armazenados localmente no dispositivo.
- Arquivos exportados são compartilhados somente quando o usuário escolhe compartilhar.
- O app não deve coletar dados pessoais desnecessários.

Mesmo assim, para publicar na Play Store, será necessário criar uma política de privacidade clara.

---

## 27. MVP

O MVP deve ser pequeno e entregável.

### 27.1 Funcionalidades obrigatórias

O MVP está pronto quando o usuário consegue:

1. Abrir o app.
2. Criar uma tabela.
3. Escolher um template básico.
4. Criar uma tabela em branco.
5. Abrir uma tabela em modo visualização.
6. Entrar no modo edição.
7. Adicionar linha.
8. Adicionar coluna.
9. Editar célula.
10. Sair da edição tocando em **Feito**.
11. Sair da edição pressionando **Voltar**.
12. Marcar e desmarcar itens em um checklist.
13. Fechar o app.
14. Reabrir o app e manter os dados.
15. Exportar PDF.
16. Compartilhar pelo Android Share Intent.

### 27.2 Funcionalidades importantes, mas negociáveis

Podem entrar se não atrasarem demais:

- CSV
- TXT
- Favoritos
- Duplicar tabela
- Busca simples
- Lixeira

### 27.3 Fora do MVP

Não entram no MVP:

- Login
- Cloud
- Sincronização
- IA
- Colaboração em tempo real
- Fórmulas
- Gráficos
- Widgets
- Automação
- Marketplace de templates
- Backend

---

## 28. Roadmap de desenvolvimento

### Fase 1 — Fundação visual e navegação

Objetivo: ter um app navegável.

Entregas:

- Projeto Android configurado.
- Tema escuro inicial.
- Navigation Compose.
- Home.
- Tela de nova tabela.
- Tela de visualização falsa com dados mockados.
- Tela de editor falsa com dados mockados.

Critério de conclusão:

```text
O usuário consegue navegar entre Home, criação, visualização e editor.
```

### Fase 2 — Banco local

Objetivo: salvar dados reais no dispositivo.

Entregas:

- Room configurado.
- Entities.
- DAOs.
- Database.
- Repository.
- Migrations iniciais.

Critério de conclusão:

```text
Criar tabela, fechar app e reabrir mantendo dados.
```

### Fase 3 — Criação de tabelas

Objetivo: criar estruturas reais.

Entregas:

- Criar tabela em branco.
- Criar tabela por template.
- Criar colunas iniciais.
- Criar linha inicial quando necessário.
- Abrir a tabela criada em modo visualização.

Critério de conclusão:

```text
O usuário consegue criar uma tabela e vê-la pronta para uso.
```

### Fase 4 — Templates

Objetivo: acelerar criação.

Entregas:

- Nota rápida.
- Compras.
- Checklist.
- Inventário.
- Controle financeiro.
- Estoque simples.

Critério de conclusão:

```text
O usuário consegue criar tabelas úteis em poucos toques.
```

### Fase 5 — Visualização e edição

Objetivo: separar uso limpo de edição estrutural.

Entregas:

- Modo visualização como padrão ao abrir tabela.
- Botão de edição para entrar no editor.
- Botão **Feito** para sair da edição.
- Comportamento do botão **Voltar** saindo da edição.
- Edição de célula.
- Adicionar linha.
- Adicionar coluna.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.
- Marcar e desmarcar checkboxes no modo visualização.

Critério de conclusão:

```text
O usuário consegue usar a tabela de forma limpa e editar apenas quando quiser.
```

### Fase 6 — Exportação e compartilhamento

Objetivo: permitir saída dos dados.

Entregas:

- Exportar PDF.
- Exportar CSV.
- Exportar TXT.
- Compartilhar por WhatsApp, Telegram, e-mail e Drive via Share Intent.

Critério de conclusão:

```text
O usuário consegue enviar uma tabela para outra pessoa.
```

### Fase 7 — Organização

Objetivo: melhorar uso contínuo.

Entregas:

- Favoritos.
- Recentes.
- Pastas.
- Lixeira.
- Busca simples.

Critério de conclusão:

```text
O usuário consegue gerenciar várias tabelas sem se perder.
```

### Fase 8 — Polimento para loja

Objetivo: preparar publicação.

Entregas:

- Ícone.
- Nome final.
- Screenshots.
- Descrição curta.
- Descrição longa.
- Política de privacidade.
- Testes manuais.
- Versão 1.0.

Critério de conclusão:

```text
O app está pronto para publicação ou teste fechado.
```

---

## 29. Sugestões de nomes com Guild

O nome atual, Guild Grid, é bom, mas pode passar a impressão de um app focado apenas em texto.

Como o produto é mais próximo de tabelas rápidas e listas estruturadas, os nomes abaixo podem comunicar melhor a proposta.

### 29.1 Guild Grid

Nome recomendado.

Motivos:

- Curto.
- Fácil de lembrar.
- Remete a grade, tabela e organização.
- Funciona bem em inglês.
- Combina com app mobile.
- Permite identidade visual forte com ícone de grade.

Mensagem transmitida:

```text
Organização rápida em formato de grade.
```

### 29.2 Guild Tables

Nome mais direto.

Motivos:

- Explica imediatamente o que o app faz.
- Bom para busca na loja.
- Menos abstrato.

Risco:

- Pode soar genérico.

### 29.3 Guild List

Nome simples e amigável.

Motivos:

- Fácil para usuários comuns.
- Comunica listas rapidamente.

Risco:

- Reduz a percepção de tabela.

### 29.4 Guild Pocket

Nome com foco em mobilidade.

Motivos:

- Passa ideia de ferramenta de bolso.
- Bom para app Android.

Risco:

- Não explica claramente que o app cria tabelas.

### 29.5 Guild Keeper

Nome com foco em guardar e organizar.

Motivos:

- Bom para inventários, listas e controles.
- Tem tom de organização pessoal.

Risco:

- Menos direto para tabelas.

### 29.6 Guild Base

Nome com foco em mini banco de dados pessoal.

Motivos:

- Combina com estrutura de dados.
- Passa ideia de base pessoal.

Risco:

- Pode lembrar ferramentas mais complexas.

### 29.7 Guild Pad

Nome com foco em bloco de notas melhorado.

Motivos:

- Simples.
- Amigável.
- Remete a anotação rápida.

Risco:

- Pode parecer app de texto puro.

### 29.8 Guild Ledger

Nome com foco em registro.

Motivos:

- Bom para controle, inventário e finanças.
- Passa seriedade.

Risco:

- Pode soar financeiro demais.

### 29.9 Guild Sheet

Nome próximo de planilha.

Motivos:

- Comunica tabela.
- Fácil de entender.

Risco:

- Pode ficar próximo demais de Google Sheets.

### 29.10 GuildFlow

Nome com foco em fluxo de organização.

Motivos:

- Moderno.
- Bom para uma linha de apps futura.

Risco:

- Menos específico para tabelas.

---

## 30. Recomendação de nome

A melhor opção para este produto é:

```text
Guild Grid
```

Motivo principal:

> O app não é apenas nota. Ele é uma grade simples para organizar informação.

Guild Grid comunica melhor a mecânica central do produto: linhas, colunas e células.

Se a intenção for manter um nome mais amigável para público leigo, a segunda melhor opção é:

```text
Guild List
```

Se a intenção for maximizar clareza na loja, a terceira melhor opção é:

```text
Guild Tables
```

Uma estratégia possível:

```text
Empresa / marca guarda-chuva: Guild
Produto: Guild Grid
Descrição de loja: Tabelas, listas e notas offline
```

---

## 31. Possível família de produtos Guild

Se Guild virar uma marca maior, este app pode ser o primeiro produto de uma família.

Exemplo:

```text
Guild Grid    → tabelas e listas offline
Guild Stock   → controle de estoque simples
Guild Finance → controle financeiro pessoal
Guild Tasks   → tarefas e checklists
Guild Forms   → formulários simples
```

Nesse cenário, Guild Grid seria o app base para organização estruturada.

---

## 32. Monetização

Modelos possíveis:

### 32.1 Pago direto

O usuário paga antes de instalar.

Vantagem:

- Simples.
- Sem anúncios.
- Sem assinatura.

Desvantagem:

- Mais difícil convencer sem teste.

### 32.2 Gratuito com limite + pagamento único

Modelo recomendado.

Exemplo:

```text
Grátis: até 10 ou 20 tabelas
Completo: pagamento único
```

Vantagem:

- Usuário testa antes.
- Mais fácil ganhar confiança.
- Mantém a filosofia sem assinatura.

### 32.3 Pagamento único barato

Preço inicial sugerido:

```text
R$ 4,99 a R$ 14,99
```

ou internacionalmente:

```text
US$ 0,99 a US$ 2,99
```

A proposta deve ser:

> Compre uma vez. Use offline. Sem anúncios.

---

## 33. Diferenciais para loja

Frases úteis para posicionamento:

```text
Crie tabelas simples em segundos.
```

```text
Organize listas, compras, inventários e checklists sem internet.
```

```text
Mais simples que uma planilha. Mais organizado que um bloco de notas.
```

```text
Sem login. Sem anúncios. Sem assinatura obrigatória.
```

```text
Seus dados ficam no seu aparelho.
```

---

## 34. Testes manuais do MVP

Antes de considerar o MVP pronto, testar os cenários abaixo.

### 34.1 Criação

- Criar tabela em branco.
- Criar tabela de compras.
- Criar checklist.
- Criar inventário.

### 34.2 Visualização

- Abrir tabela em modo visualização.
- Conferir se a tela aparece limpa.
- Marcar item de checklist.
- Desmarcar item de checklist.
- Entrar no modo edição pelo ícone de lápis.
- Sair pelo botão **Feito**.
- Sair pelo botão **Voltar**.

### 34.3 Edição

- Adicionar linha.
- Adicionar coluna.
- Editar célula.
- Renomear coluna.
- Excluir linha.
- Excluir coluna.

### 34.4 Persistência

- Criar dados.
- Fechar o app.
- Reabrir o app.
- Confirmar que os dados continuam salvos.

### 34.5 Exportação

- Exportar PDF.
- Abrir PDF.
- Compartilhar PDF no WhatsApp.
- Exportar CSV.
- Abrir CSV em planilha.
- Exportar TXT.

### 34.6 Organização

- Favoritar tabela.
- Ver recentes.
- Mover para pasta.
- Excluir tabela.
- Restaurar tabela da lixeira.

---

## 35. Critério de sucesso do produto

O produto tem sucesso se o usuário entender rapidamente que pode criar uma tabela simples sem estudar o app.

Indicadores práticos:

- O usuário cria a primeira tabela em menos de 1 minuto.
- O usuário abre uma tabela e entende que pode usá-la sem editar.
- O usuário consegue entrar e sair do modo edição sem tutorial.
- O usuário consegue marcar checklists de forma natural.
- O usuário consegue compartilhar uma tabela sem procurar muito.
- O app continua útil mesmo sem internet.
- O usuário entende a diferença entre Guild Grid e uma planilha completa.

---

## 36. O que não fazer

Evitar transformar o app em uma planilha completa.

Não adicionar no início:

- Fórmulas avançadas.
- Gráficos.
- Macros.
- Login.
- Cloud.
- IA.
- Marketplace.
- Integrações externas.
- Colaboração.

Essas funções podem parecer interessantes, mas aumentam muito o escopo.

O valor do produto está na simplicidade.

---

## 37. Resumo executivo

Guild Grid é um aplicativo Android offline para criação rápida de tabelas, listas e notas estruturadas.

A arquitetura do produto se apoia em uma decisão central:

> Tudo é tabela.

Isso permite que o mesmo motor de dados atenda notas, compras, checklists, inventários, finanças simples e pequenos controles.

O MVP deve focar em criação, visualização limpa, edição intencional, persistência local, exportação e compartilhamento.

A melhor evolução de nome para o produto é provavelmente:

```text
Guild Grid
```

porque comunica melhor a ideia de linhas, colunas e organização visual.

O produto deve permanecer pequeno, rápido e offline.

---

## 38. Licença

A definir.

Sugestões:

- Proprietária, se o objetivo for publicar como produto pago.
- MIT, se o objetivo for portfólio open source.
- Código fechado + documentação pública, se o objetivo for vender o app e ainda demonstrar processo profissional.

---

## 39. Autor

Projeto idealizado como parte de uma linha de produtos simples sob a marca Guild.
