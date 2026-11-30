package org.krakos01.count.Data

import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime
import java.io.BufferedReader
import java.io.InputStream
import java.io.OutputStream


class CsvRepository {
    fun readItemsFromCsv(
        inputStream: InputStream,
        delimiter: Char = ';',
        withHeader: Boolean = true
    ): List<Item> {
        println("Reading CSV, input stream: $inputStream")
        return try {
            parseCsv(inputStream, delimiter, withHeader)
        } catch (e: Exception) {
            emptyList<Item>().also {
                println("Error reading CSV: ${e.message}")
            }
        }
    }

    private fun parseCsv(
        inputStream: InputStream,
        delimiter: Char = ';',
        withHeader: Boolean = true
    ): List<Item> {
        println("Parsing CSV, input stream: $inputStream")
        val now = nowDateTime()

        return BufferedReader(inputStream.reader()).use { reader ->
            reader.lineSequence()
                .drop(if (withHeader) 1 else 0)
                .map { line ->
                    println(line)
                    val (groupName, count, description) = line.split(delimiter)
                    Item(
                        name = description.trim(),
                        count = count.trim().toFloat(),
                        description = "",
                        dateOfLastChange = now,
                        group = groupName
                    )
                }.toList()
        }
    }

    fun writeItemsToCsv(
        outputStream: OutputStream,
        items: List<Item>,
        delimiter: Char = ';',
        withHeader: Boolean = true
    ) {
        println("Writing CSV, output stream: $outputStream, items count: ${items.size}")
        try {
            val content = writeItemsToCsvString(items, delimiter, withHeader)
            outputStream.writer(Charsets.UTF_8).use { writer ->
                writer.write(content)
            }
        } catch (e: Exception) {
            println("Error writing CSV: ${e.message}")
        }
    }

    fun writeItemsToCsvString(
        items: List<Item>,
        delimiter: Char = ';',
        withHeader: Boolean = true
    ): String {
        val stringBuilder = StringBuilder()
        if (withHeader) {
            stringBuilder.append("Rodzaj").append(delimiter)
                .append("Ile").append(delimiter)
                .append("Info").append("\n")
        }
        for (item in items) {
            val group = item.group ?: ""
            val countStr = if (item.count % 1f == 0f) item.count.toInt().toString() else item.count.toString()
            val name = item.name
            stringBuilder.append(group).append(delimiter)
                .append(countStr).append(delimiter)
                .append(name).append("\n")
        }
        return stringBuilder.toString()
    }

}