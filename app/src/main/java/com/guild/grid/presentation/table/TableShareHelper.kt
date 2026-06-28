package com.guild.grid.presentation.table

import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

/**
 * Helper para compartilhar uma tabela em diferentes formatos via Android Share Intent.
 */
object TableShareHelper {

    /**
     * Compartilha a tabela como mensagem de texto direta.
     */
    fun shareTableAsMessage(
        context: Context,
        tableName: String,
        columns: List<TableColumnUiModel>,
        rows: List<TableRowUiModel>
    ) {
        val content = formatTableAsPlainText(tableName, columns, rows)
        shareText(
            context = context,
            content = content
        )
    }

    /**
     * Compartilha a tabela como arquivo CSV (.csv)
     */
    fun shareTableAsCsv(
        context: Context,
        tableName: String,
        columns: List<TableColumnUiModel>,
        rows: List<TableRowUiModel>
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
     * Compartilha a tabela como arquivo PDF (.pdf)
     * Requer API 19+ (KitKat) – que é suportada pelo seu minSdk 26, então OK.
     */
    @RequiresApi(Build.VERSION_CODES.KITKAT)
    fun shareTableAsPdf(
        context: Context,
        tableName: String,
        columns: List<TableColumnUiModel>,
        rows: List<TableRowUiModel>
    ) {
        // Cria o diretório cache/shared/ se não existir
        val sharedDir = File(context.cacheDir, "shared")
        if (!sharedDir.exists()) {
            sharedDir.mkdirs()
        }

        // Gera um nome de arquivo com timestamp
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val safeName = tableName.take(20).replace(Regex("[^a-zA-Z0-9_]"), "_")
        val fileName = "${safeName}_$timestamp.pdf"
        val file = File(sharedDir, fileName)

        // Gera o PDF
        val success = TablePdfFormatter.generatePdf(
            file = file,
            tableName = tableName,
            columns = columns,
            rows = rows
        )

        if (!success) {
            // Se falhar, mostra uma mensagem (pode ser melhorado com Toast ou Snackbar)
            return
        }

        // Obtém a URI via FileProvider
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)

        // Cria o Intent de compartilhamento
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Mostra o seletor de apps
        context.startActivity(Intent.createChooser(intent, "Compartilhar tabela"))
    }

    /**
     * Função privada que salva o conteúdo em um arquivo temporário e dispara o compartilhamento.
     */
    private fun shareContent(
        context: Context,
        content: String,
        tableName: String,
        extension: String,
        mimeType: String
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

    private fun shareText(
        context: Context,
        content: String
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, content)
        }

        context.startActivity(Intent.createChooser(intent, "Compartilhar mensagem"))
    }
}
