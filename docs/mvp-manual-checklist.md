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

- [ ] `.\gradlew.bat testDebugUnitTest --no-configuration-cache "-Dorg.gradle.java.home=$env:JAVA_HOME"` passa.
- [ ] `.\gradlew.bat assembleDebug --no-configuration-cache "-Dorg.gradle.java.home=$env:JAVA_HOME"` passa.
- [ ] APK debug instala no emulador ou celular.
- [ ] App abre sem crash.
- [ ] Home aparece sem sobreposicao visual obvia.

## Dados iniciais do teste

Use uma base simples, criada durante o proprio teste:

- [ ] Uma tabela em branco chamada `MVP Blank`.
- [ ] Uma nota rapida chamada `MVP Nota`.
- [ ] Um checklist chamado `MVP Checklist`.
- [ ] Uma lista de compras chamada `MVP Compras`.
- [ ] Uma tabela com nome longo para validar layout e exportacao.

## Home e organizacao

- [ ] Home vazia mostra estado vazio claro.
- [ ] `+ Nova tabela` abre a tela de criacao.
- [ ] Tabelas criadas aparecem na Home.
- [ ] Buscar por nome filtra resultados corretamente.
- [ ] Buscar por texto inexistente mostra estado sem resultados.
- [ ] Favoritar tabela move ou destaca a tabela em Favoritos.
- [ ] Desfavoritar tabela remove a tabela de Favoritos.
- [ ] Duplicar tabela cria uma nova tabela com conteudo equivalente.
- [ ] Duplicar uma tabela favorita nao quebra a Home.
- [ ] Nome longo de tabela nao quebra o card.
- [ ] Lixeira abre pelo icone da Home.
- [ ] Voltar da lixeira retorna para Home.

## Criacao de tabelas

- [ ] Criacao em branco exige nome.
- [ ] Criacao em branco abre a nova tabela.
- [ ] Nota rapida cria uma tabela com estrutura correta.
- [ ] Checklist cria uma tabela com coluna de checkbox.
- [ ] Compras cria colunas esperadas.
- [ ] Inventario cria colunas esperadas.
- [ ] Financas cria colunas esperadas.
- [ ] Estoque cria colunas esperadas.
- [ ] Voltar da tela de criacao nao cria tabela acidentalmente.

## Visualizacao e edicao

- [ ] Abrir tabela inicia em modo visualizacao.
- [ ] `Editar` entra no modo de edicao.
- [ ] `Feito` sai do modo de edicao.
- [ ] Botao voltar em edicao retorna para visualizacao.
- [ ] Botao voltar em visualizacao retorna para Home.
- [ ] Renomear tabela salva o novo nome.
- [ ] Editar celula de texto salva o valor.
- [ ] Editar celula e sair da tela nao perde o texto recente.
- [ ] Adicionar linha cria nova linha persistente.
- [ ] Adicionar coluna de texto cria coluna persistente.
- [ ] Adicionar coluna checkbox cria coluna persistente.
- [ ] Renomear coluna salva o novo nome.
- [ ] Apagar linha remove tambem as celulas da linha.
- [ ] Apagar coluna remove tambem as celulas da coluna.
- [ ] Reabrir a tabela mantem todas as alteracoes esperadas.

## Renderizacoes por template

- [ ] Nota rapida abre com visualizacao de nota.
- [ ] Checklist abre com visualizacao de checklist.
- [ ] Checkbox do checklist alterna em visualizacao.
- [ ] Estado do checkbox permanece ao reabrir a tabela.
- [ ] Compras abre como tabela compacta.
- [ ] Inventario abre como tabela compacta.
- [ ] Financas abre como tabela compacta.
- [ ] Estoque abre como tabela compacta.
- [ ] Tabela larga permite rolagem horizontal.
- [ ] Tabela alta permite rolagem vertical.

## Compartilhamento e exportacao por tabela

- [ ] Compartilhar mensagem abre o seletor do Android.
- [ ] Mensagem compartilhada usa formato legivel.
- [ ] Mensagem preserva ordem das colunas.
- [ ] Mensagem preserva ordem das linhas.
- [ ] CSV abre o seletor do Android.
- [ ] CSV tem cabecalho.
- [ ] CSV preserva ordem de colunas e linhas.
- [ ] CSV trata virgula, aspas e quebra de linha sem corromper arquivo.
- [ ] PDF abre o seletor do Android.
- [ ] PDF abre em visualizador de PDF.
- [ ] PDF inclui titulo da tabela.
- [ ] PDF continua legivel com nome longo.
- [ ] Exportar tabela vazia ou com celulas vazias nao causa crash.

## Lixeira

- [ ] Mover tabela para lixeira pede confirmacao.
- [ ] Cancelar mantem a tabela na Home.
- [ ] Confirmar remove a tabela da Home.
- [ ] Snackbar de desfazer restaura a tabela.
- [ ] Tabela movida aparece na lixeira.
- [ ] Restaurar pela lixeira devolve a tabela para Home.
- [ ] Excluir definitivamente pede confirmacao.
- [ ] Excluir definitivamente remove a tabela da lixeira.
- [ ] Esvaziar lixeira pede confirmacao.
- [ ] Esvaziar lixeira remove todos os itens da lixeira.
- [ ] Home e lixeira continuam sem crash apos esvaziar.

## Backup manual

- [ ] `Salvar backup` abre o seletor de arquivo do Android.
- [ ] Salvar gera arquivo `guild-grid-backup.gnt`.
- [ ] Arquivo salvo nao fica vazio.
- [ ] Arquivo contem `version`, `tables`, `columns`, `rows`, `cells` e `folders`.
- [ ] Restaurar abre o seletor de arquivo do Android.
- [ ] Escolher backup valido mostra confirmacao antes de substituir dados.
- [ ] Cancelar confirmacao nao altera os dados atuais.
- [ ] Confirmar backup valido restaura tabelas, colunas, linhas e celulas.
- [ ] Backup restaurado preserva favoritos.
- [ ] Backup restaurado preserva itens na lixeira quando existirem no arquivo.
- [ ] Backup de versao incompativel mostra mensagem clara.
- [ ] Arquivo invalido mostra mensagem clara.
- [ ] Falha de restauracao informa que os dados nao foram alterados.

## Persistencia e reinicio

- [ ] Fechar e reabrir o app preserva tabelas criadas.
- [ ] Fechar e reabrir preserva edicoes de celulas.
- [ ] Fechar e reabrir preserva favoritos.
- [ ] Fechar e reabrir preserva lixeira.
- [ ] Fechar e reabrir preserva restauracao de backup.
- [ ] Reiniciar processo do app nao perde dados salvos.

## Estabilidade visual

- [ ] Home nao tem botoes sobrepostos em tela pequena.
- [ ] Cards da Home mantem textos dentro dos limites.
- [ ] Tela de criacao nao corta cards de template.
- [ ] Tela de tabela nao sobrepoe cabecalho e conteudo.
- [ ] Teclado aberto nao impede editar celulas essenciais.
- [ ] Dialogos de confirmacao cabem na tela.
- [ ] Snackbars nao cobrem permanentemente a acao principal.
- [ ] Tema claro continua legivel.
- [ ] Tema escuro continua legivel.

## Criterio de aprovacao

O MVP pode seguir para documentacao/status quando:

- [ ] Todos os fluxos principais acima passam.
- [ ] Bugs bloqueadores foram corrigidos.
- [ ] Bugs nao bloqueadores foram registrados.
- [ ] Pelo menos um backup foi salvo e restaurado com sucesso.
- [ ] Pelo menos um fluxo de lixeira foi testado ate exclusao definitiva.
- [ ] Pelo menos uma exportacao foi testada em cada formato disponivel.

## Registro de achados

Use esta area durante a rodada de testes:

```text
Data:
Ambiente:
Build:

Achado:
Passos:
Esperado:
Obtido:
Severidade:
Status:
```

## Observacoes

- Nao adicionar novos recursos durante esta fase sem necessidade real.
- Cada bug encontrado deve virar um commit pequeno e verificavel.
- A checklist deve ser atualizada quando o comportamento esperado mudar.
