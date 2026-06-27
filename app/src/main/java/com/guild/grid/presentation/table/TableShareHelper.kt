package com.guild.grid.presentation.table

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Helper para compartilhar uma tabela como arquivo de texto via Android Share Intent.
 */
object TableShareHelper {

    /**
     * Gera o texto da tabela, salva em um arquivo temporário e dispara o compartilhamento.
     *
     * @param context Contexto da aplicação
     * @param tableName Nome da tabela (usado no título e no nome do arquivo)
     * @param columns Lista de colunas (MockTableColumn)
     * @param rows Lista de linhas (MockTableRow)
     */
    fun shareTableAsText(
        context: Context,
        tableName: String,
        columns: List<MockTableColumn>,
        rows: List<MockTableRow>
    ) {
        // 1. Formata o texto usando o TableTextFormatter que já criamos
        val text = formatTableAsPlainText(tableName, columns, rows)

        // 2. Cria o diretório cache/shared/ se não existir
        val sharedDir = File(context.cacheDir, "shared")
        if (!sharedDir.exists()) {
            sharedDir.mkdirs()
        }

        // 3. Gera um nome de arquivo com timestamp
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val safeName = tableName.take(20).replace(Regex("[^a-zA-Z0-9_]"), "_")
        val fileName = "${safeName}_$timestamp.txt"
        val file = File(sharedDir, fileName)

        // 4. Salva o texto no arquivo
        file.writeText(text)

        // 5. Obtém a URI via FileProvider
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        // 6. Cria o Intent de compartilhamento
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // 7. Mostra o seletor de apps
        context.startActivity(Intent.createChooser(intent, "Compartilhar tabela"))
    }
}