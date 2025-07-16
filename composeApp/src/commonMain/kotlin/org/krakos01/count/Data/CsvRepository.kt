package org.krakos01.count.Data

import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime
import java.io.BufferedReader
import java.io.InputStream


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

}