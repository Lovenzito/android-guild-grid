# Checklist manual do MVP - Guild Grid

## Objetivo

Validar o MVP de ponta a ponta antes de entrar em polimento ou preparar build interno.

Esta checklist deve ser executada manualmente em um ambiente realista, de preferencia no Genymotion ou em um aparelho Android fisico. A meta nao e provar que cada detalhe esta perfeito; e descobrir rapidamente qualquer quebra nos fluxos principais.

## Ambiente recomendado

- Windows + VS Code.
- Genymotion ou celular Android.
- `JAVA_HOME` apontando para um JDK valido.
- App instalado em build debug limpo quando possivel.

## Validacao tecnica antes do teste manual

- [x] `.\gradlew.bat testDebugUnitTest --no-configuration-cache "-Dorg.gradle.java.home=$env:JAVA_HOME"` passa.
- [x] `.\gradlew.bat assembleDebug --no-configuration-cache "-Dorg.gradle.java.home=$env:JAVA_HOME"` passa.
- [x] APK debug instala no emulador ou celular.
- [x] App abre sem crash.
- [x] Home aparece sem sobreposicao visual obvia.

## Dados iniciais do teste

Use uma base simples, criada durante o proprio teste:

- [x] Uma tabela em branco chamada `MVP Blank`.
- [x] Uma nota rapida chamada `MVP Nota`.
- [x] Um checklist chamado `MVP Checklist`.
- [x] Uma lista de compras chamada `MVP Compras`.
- [x] Uma tabela com nome longo para validar layout e exportacao.

## Home e organizacao

- [x] Home vazia mostra estado vazio claro.
- [x] `+ Nova tabela` abre a tela de criacao.
- [x] Tabelas criadas aparecem na Home.
- [x] Buscar por nome filtra resultados corretamente.
- [x] Buscar por texto inexistente mostra estado sem resultados.
- [x] Favoritar tabela move ou destaca a tabela em Favoritos.
- [x] Desfavoritar tabela remove a tabela de Favoritos.
- [x] Duplicar tabela cria uma nova tabela com conteudo equivalente.
- [x] Duplicar uma tabela favorita nao quebra a Home.
- [x] Nome longo de tabela nao quebra o card.
- [x] Lixeira abre pelo icone da Home.
- [x] Voltar da lixeira retorna para Home.

## Criacao de tabelas

- [x] Criacao em branco exige nome.
- [x] Criacao em branco abre a nova tabela.
- [x] Nota rapida cria uma tabela com estrutura correta.
- [x] Checklist cria uma tabela com coluna de checkbox.
- [x] Compras cria colunas esperadas.
- [x] Inventario cria colunas esperadas.
- [x] Financas cria colunas esperadas.
- [x] Estoque cria colunas esperadas.
- [x] Voltar da tela de criacao nao cria tabela acidentalmente.

## Visualizacao e edicao

- [x] Abrir tabela inicia em modo visualizacao.
- [x] `Editar` entra no modo de edicao.
- [x] `Feito` sai do modo de edicao.
- [x] Botao voltar em edicao retorna para visualizacao.
- [x] Botao voltar em visualizacao retorna para Home.
- [x] Renomear tabela salva o novo nome.
- [x] Editar celula de texto salva o valor.
- [x] Editar celula e sair da tela nao perde o texto recente.
- [x] Adicionar linha cria nova linha persistente.
- [x] Adicionar coluna de texto cria coluna persistente.
- [x] Adicionar coluna checkbox cria coluna persistente.
- [x] Renomear coluna salva o novo nome.
- [x] Apagar linha remove tambem as celulas da linha.
- [x] Apagar coluna remove tambem as celulas da coluna.
- [x] Reabrir a tabela mantem todas as alteracoes esperadas.

## Renderizacoes por template

- [x] Nota rapida abre com visualizacao de nota.
- [x] Checklist abre com visualizacao de checklist.
- [x] Checkbox do checklist alterna em visualizacao.
- [x] Estado do checkbox permanece ao reabrir a tabela.
- [x] Compras abre como tabela compacta.
- [x] Inventario abre como tabela compacta.
- [x] Financas abre como tabela compacta.
- [x] Estoque abre como tabela compacta.
- [x] Tabela larga permite rolagem horizontal.
- [x] Tabela alta permite rolagem vertical.

## Compartilhamento e exportacao por tabela

- [x] Compartilhar mensagem abre o seletor do Android.
- [x] Mensagem compartilhada usa formato legivel.
- [x] Mensagem preserva ordem das colunas.
- [x] Mensagem preserva ordem das linhas.
- [x] CSV abre o seletor do Android.
- [x] CSV tem cabecalho.
- [x] CSV preserva ordem de colunas e linhas.
- [x] CSV trata virgula, aspas e quebra de linha sem corromper arquivo.
- [x] PDF abre o seletor do Android.
- [x] PDF abre em visualizador de PDF.
- [x] PDF inclui titulo da tabela.
- [x] PDF continua legivel com nome longo.
- [x] Exportar tabela vazia ou com celulas vazias nao causa crash.

## Lixeira

- [x] Mover tabela para lixeira pede confirmacao.
- [x] Cancelar mantem a tabela na Home.
- [x] Confirmar remove a tabela da Home.
- [x] Snackbar de desfazer restaura a tabela.
- [x] Tabela movida aparece na lixeira.
- [x] Restaurar pela lixeira devolve a tabela para Home.
- [x] Excluir definitivamente pede confirmacao.
- [x] Excluir definitivamente remove a tabela da lixeira.
- [x] Esvaziar lixeira pede confirmacao.
- [x] Esvaziar lixeira remove todos os itens da lixeira.
- [x] Home e lixeira continuam sem crash apos esvaziar.

## Backup manual

- [x] `Salvar backup` abre o seletor de arquivo do Android.
- [x] Salvar gera arquivo `guild-grid-backup.gnt`.
- [x] Arquivo salvo nao fica vazio.
- [x] Arquivo contem `version`, `tables`, `columns`, `rows`, `cells` e `folders`.
- [x] Restaurar abre o seletor de arquivo do Android.
- [x] Escolher backup valido mostra confirmacao antes de substituir dados.
- [x] Cancelar confirmacao nao altera os dados atuais.
- [x] Confirmar backup valido restaura tabelas, colunas, linhas e celulas.
- [x] Backup restaurado preserva favoritos.
- [x] Backup restaurado preserva itens na lixeira quando existirem no arquivo.
- [x] Backup de versao incompativel mostra mensagem clara.
- [x] Arquivo invalido mostra mensagem clara.
- [x] Falha de restauracao informa que os dados nao foram alterados.

## Persistencia e reinicio

- [x] Fechar e reabrir o app preserva tabelas criadas.
- [x] Fechar e reabrir preserva edicoes de celulas.
- [x] Fechar e reabrir preserva favoritos.
- [x] Fechar e reabrir preserva lixeira.
- [x] Fechar e reabrir preserva restauracao de backup.
- [x] Reiniciar processo do app nao perde dados salvos.

## Estabilidade visual

- [x] Home nao tem botoes sobrepostos em tela pequena.
- [x] Cards da Home mantem textos dentro dos limites.
- [x] Tela de criacao nao corta cards de template.
- [x] Tela de tabela nao sobrepoe cabecalho e conteudo.
- [x] Teclado aberto nao impede editar celulas essenciais.
- [x] Dialogos de confirmacao cabem na tela.
- [x] Snackbars nao cobrem permanentemente a acao principal.
- [x] Tema claro continua legivel.
- [x] Tema escuro continua legivel.

## Criterio de aprovacao

O MVP pode seguir para documentacao/status quando:

- [x] Todos os fluxos principais acima passam.
- [x] Nao houve bugs bloqueadores na rodada manual.
- [x] Nao houve bugs nao bloqueadores aparentes na rodada manual.
- [x] Pelo menos um backup foi salvo e restaurado com sucesso.
- [x] Pelo menos um fluxo de lixeira foi testado ate exclusao definitiva.
- [x] Pelo menos uma exportacao foi testada em cada formato disponivel.

## Registro de achados

Use esta area durante a rodada de testes:

```text
Data: 2026-06-28
Ambiente: VS Code + Genymotion
Build: MVP 1.0 debug

Achado: Nenhum bug aparente encontrado. Houve dificuldades de UX, mas elas cabem na fase de polimento.
Passos: Checklist manual do MVP executado de ponta a ponta.
Esperado: Nenhum bug aparente nos fluxos principais.
Obtido: Resultado esperado. Os mesmos fluxos tambem foram repetidos durante o desenvolvimento.
Severidade: Nula
Status: Passou
```

## Observacoes

- Nao adicionar novos recursos durante esta fase sem necessidade real.
- Cada bug encontrado deve virar um commit pequeno e verificavel.
- A checklist deve ser atualizada quando o comportamento esperado mudar.
