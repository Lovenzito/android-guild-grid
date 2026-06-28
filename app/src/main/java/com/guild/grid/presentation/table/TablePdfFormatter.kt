package com.guild.grid.presentation.table

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import androidx.annotation.RequiresApi
import java.io.File
import java.io.FileOutputStream

/**
 * Gera um arquivo PDF a partir dos dados da tabela.
 * Usa android.graphics.pdf.PdfDocument (API 19+).
 */
object TablePdfFormatter {

    /**
     * Gera um arquivo PDF no local especificado.
     * @param file Arquivo de destino (ex: File(cacheDir, "tabela.pdf"))
     * @param tableName Nome da tabela (usado como título)
     * @param columns Lista de colunas na ordem correta
     * @param rows Lista de linhas na ordem correta
     * @return true se o PDF foi gerado com sucesso
     */
    @RequiresApi(Build.VERSION_CODES.KITKAT)
    fun generatePdf(
        file: File,
        tableName: String,
        columns: List<MockTableColumn>,
        rows: List<MockTableRow>
    ): Boolean {
        if (columns.isEmpty()) {
            return false
        }

        val pageWidth = 595 // A4 em pontos (72 dpi)
        val pageHeight = 842
        val margin = 40f
        val tableWidth = pageWidth - margin * 2
        val columnWidth = tableWidth / columns.size

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        // Configurar paints
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val headerPaint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }

        val cellPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            textAlign = Paint.Align.CENTER
        }

        val borderPaint = Paint().apply {
            color = Color.GRAY
            style = Paint.Style.STROKE
            strokeWidth = 0.5f
        }

        var y = margin

        // Título
        val titleLines = wrapText(
            text = tableName.ifBlank { "Tabela" },
            paint = titlePaint,
            maxWidth = tableWidth
        )
        titleLines.forEach { titleLine ->
            canvas.drawText(titleLine, pageWidth / 2f, y, titlePaint)
            y += titlePaint.fontSpacing + 4f
        }
        y += 6f

        // Linha separadora após título
        canvas.drawLine(margin, y, pageWidth - margin, y, borderPaint)
        y += 20f

        // Cabeçalho
        var x = margin
        columns.forEach { column ->
            val cellX = x
            val cellY = y
            val cellWidth = columnWidth
            val cellHeight = 30f

            // Fundo do cabeçalho (cinza claro)
            val bgPaint = Paint().apply {
                color = Color.LTGRAY
                style = Paint.Style.FILL
            }
            canvas.drawRect(cellX, cellY, cellX + cellWidth, cellY + cellHeight, bgPaint)

            // Borda
            canvas.drawRect(cellX, cellY, cellX + cellWidth, cellY + cellHeight, borderPaint)

            // Texto
            canvas.drawText(
                column.name.ifBlank { "Coluna" },
                cellX + cellWidth / 2,
                cellY + 20f,
                headerPaint
            )

            x += cellWidth
        }

        y += 30f

        // Linhas
        rows.forEach { row ->
            x = margin
            val rowHeight = 25f

            columns.forEach { column ->
                val value = row.values[column.id].orEmpty()
                val displayValue = when {
                    column.type == "boolean" -> {
                        if (value.equals("true", ignoreCase = true)) "☑" else "☐"
                    }
                    value.isBlank() -> "—"
                    else -> value
                }

                val cellX = x
                val cellY = y

                // Borda
                canvas.drawRect(cellX, cellY, cellX + columnWidth, cellY + rowHeight, borderPaint)

                // Texto
                canvas.drawText(
                    displayValue,
                    cellX + columnWidth / 2,
                    cellY + 17f,
                    cellPaint
                )

                x += columnWidth
            }

            y += rowHeight

            // Quebra de página se necessário (simplificado, não implementado)
        }

        document.finishPage(page)

        // Salvar arquivo
        return try {
            FileOutputStream(file).use { outputStream ->
                document.writeTo(outputStream)
            }
            document.close()
            true
        } catch (e: Exception) {
            e.printStackTrace()
            document.close()
            false
        }
    }

    private fun wrapText(
        text: String,
        paint: Paint,
        maxWidth: Float,
    ): List<String> {
        val words = text.trim()
            .split(Regex("\\s+"))
            .filter { word -> word.isNotBlank() }

        if (words.isEmpty()) {
            return listOf("Tabela")
        }

        val lines = mutableListOf<String>()
        var currentLine = ""

        words.forEach { word ->
            val candidate = if (currentLine.isBlank()) {
                word
            } else {
                "$currentLine $word"
            }

            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
                return@forEach
            }

            if (currentLine.isNotBlank()) {
                lines.add(currentLine)
                currentLine = ""
            }

            if (paint.measureText(word) <= maxWidth) {
                currentLine = word
            } else {
                val chunks = splitLongWord(
                    word = word,
                    paint = paint,
                    maxWidth = maxWidth
                )
                lines.addAll(chunks.dropLast(1))
                currentLine = chunks.last()
            }
        }

        if (currentLine.isNotBlank()) {
            lines.add(currentLine)
        }

        return lines
    }

    private fun splitLongWord(
        word: String,
        paint: Paint,
        maxWidth: Float,
    ): List<String> {
        val chunks = mutableListOf<String>()
        var remaining = word

        while (remaining.isNotEmpty()) {
            val count = paint
                .breakText(remaining, true, maxWidth, null)
                .coerceAtLeast(1)

            chunks.add(remaining.take(count))
            remaining = remaining.drop(count)
        }

        return chunks
    }
}
