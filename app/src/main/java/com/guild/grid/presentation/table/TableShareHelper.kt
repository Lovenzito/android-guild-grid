package com.guild.grid.presentation.table

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Helper para compartilhar uma tabela em diferentes formatos via Android Share Intent.
 */
object TableShareHelper {

    /**
     * Compartilha a tabela como arquivo de texto (.txt)
     */
    fun shareTableAsTxt(
        context: Context,
        tableName: String,
        columns: List<MockTableColumn>,
        rows: List<MockTableRow>,
    ) {
        val content = formatTableAsPlainText(tableName, columns, rows)
        shareContent(
            context = context,
            content = content,
            tableName = tableName,
            extension = "txt",
            mimeType = "text/plain"
        )
    }

    /**
     * Compartilha a tabela como arquivo CSV (.csv)
     */
    fun shareTableAsCsv(
        context: Context,
        tableName: String,
        columns: List<MockTableColumn>,
        rows: List<MockTableRow>,
    ) {
        val content = TableCsvFormatter.formatTableAsCsv(tableName, columns, rows)
        shareContent(
            context = context,
            content = content,
            tableName = tableName,
            extension = "csv",
            mimeType = "text/csv"
        )
    }

    /**
     * Função privada que salva o conteúdo em um arquivo temporário e dispara o compartilhamento.
     */
    private fun shareContent(
        context: Context,
        content: String,
        tableName: String,
        extension: String,
        mimeType: String,
    ) {
        // Cria o diretório cache/shared/ se não existir
        val sharedDir = File(context.cacheDir, "shared")
        if (!sharedDir.exists()) {
            sharedDir.mkdirs()
        }

        // Gera um nome de arquivo com timestamp
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val safeName = tableName.take(20).replace(Regex("[^a-zA-Z0-9_]"), "_")
        val fileName = "${safeName}_$timestamp.$extension"
        val file = File(sharedDir, fileName)

        // Salva o conteúdo no arquivo
        file.writeText(content)

        // Obtém a URI via FileProvider
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        // Cria o Intent de compartilhamento
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Mostra o seletor de apps
        context.startActivity(Intent.createChooser(intent, "Compartilhar tabela"))
    }
}