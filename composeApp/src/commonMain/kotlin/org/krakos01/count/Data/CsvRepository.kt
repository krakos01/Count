package org.krakos01.count.Data

import org.krakos01.count.Model.Item
import org.krakos01.count.Utils.nowDateTime
import java.io.BufferedReader
import java.io.InputStream


class CsvRepository {
    fun readItemsFromCsv(inputStream: InputStream): List<Item> {
        println("Reading CSV, input stream: $inputStream")
        return try {
            parseCsv(inputStream)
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
                    val (name, count, description) = line.split(delimiter)
                    println("$count, ${count.trim()}")
                    Item(
                        name = name.trim(),
                        count = count.trim().toFloat(),
                        description = description.trim(),
                        dateOfLastChange = now,
                        groupId = null
                    )
                }.toList()
        }
    }

}