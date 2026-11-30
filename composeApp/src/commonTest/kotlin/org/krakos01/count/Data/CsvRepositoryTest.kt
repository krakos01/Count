package org.krakos01.count.Data

import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.io.InputStream

class CsvRepositoryTest {

    private lateinit var csvRepository: CsvRepository

    // Sample data
    private val sampleCsvData = """
        Rodzaj;Ile;Info
        Group1;0;Description1
        Group1;2;Description2
        Group2;3;Description3
        Group2;0;Description4
        Group3;5;Description5
    """.trimIndent()

    private val csvDataWith2Columns = """
        Rodzaj;Ile
        Group1;0
        Group1;2
        Group2;3
        Group2;0
        Group3;5
    """.trimIndent()

    private val csvDataWith4Columns = """
        Rodzaj;Ile;Info;Description
        Group1;0;Description1;A
        Group1;2;Description2;A
        Group2;3;Description3;A
        Group2;0;Description4;A
        Group3;5;Description5;A
    """.trimIndent()

    @Before
    fun setUp() {
        csvRepository = CsvRepository()
    }

    @Test
    fun `readItemsFromCsv with valid CSV content and header`() {
        // Verify that items are correctly parsed when the CSV has a header row and valid data.
        val items = csvRepository.readItemsFromCsv(sampleCsvData.byteInputStream())
        assert(items.size == 5)
        assert(items[0].group == "Group1")
        assert(items[0].count == 0F)
        assert(items[0].name == "Description1")
    }

    @Test
    fun `readItemsFromCsv with valid CSV content and no header`() {
        // Verify that items are correctly parsed when the CSV does not have a header row and 'withHeader' is false in parseCsv.
        val items = csvRepository.readItemsFromCsv(
            inputStream = sampleCsvData.dropWhile { it != 'G' }.byteInputStream(),
            withHeader = false)
        assert(items.size == 5)
        assert(items[0].group == "Group1")
    }

    @Test
    fun `readItemsFromCsv with empty input stream`() {
        // Test the behavior when an empty InputStream is provided. Expect an empty list of items.
        val items = csvRepository.readItemsFromCsv("".byteInputStream())
        assert(items.isEmpty())
    }

    @Test
    fun `readItemsFromCsv with CSV containing only a header`() {
        // Test the behavior when the CSV file contains only a header row. Expect an empty list of items.
        val items = csvRepository.readItemsFromCsv("Rodzaj;Ile;Info\n".byteInputStream())
        assert(items.isEmpty())
    }

    @Test
    fun `readItemsFromCsv with CSV containing only data no header and withHeader is true`() {
        // Test the behavior when the CSV has no header but 'withHeader' is true. Expect the first data line to be skipped.
        val items = csvRepository.readItemsFromCsv(
            inputStream = sampleCsvData.dropWhile { it != 'G' }.byteInputStream(),
            withHeader = true)
        assert(items.size == 4)
    }

    @Test
    fun `readItemsFromCsv with CSV containing lines with missing columns`() {
        // Test how the function handles lines where some columns are missing.
        // Expect an empty list to be returned.
        val items = csvRepository.readItemsFromCsv(csvDataWith2Columns.byteInputStream())

        assert(items.isEmpty())
    }

    @Test
    fun `readItemsFromCsv with CSV containing lines with extra columns`() {
        // Test how the function handles lines with more columns than expected.
        // Expect items to be parsed based on the first three columns.
        val items = csvRepository.readItemsFromCsv(csvDataWith4Columns.byteInputStream())

        assert(items.size == 5)
        assert(items[0].group == "Group1")
        assert(items[0].count == 0F)
        assert(items[0].name == "Description1")
    }

    @Test
    fun `readItemsFromCsv with CSV containing non numeric count`() {
        // Test the behavior when the 'count' column contains non-numeric values.
        // Expect an empty list to be returned.
        val items = csvRepository.readItemsFromCsv(
            "Rodzaj;Ile;Info\nGroup1;text;Description1".byteInputStream())

        assert(items.isEmpty())
    }

    @Test
    fun `readItemsFromCsv with CSV containing empty lines`() {
        // Test how the function handles empty lines within the CSV.
        // Expect these lines to be skipped.
        val data = """
            Rodzaj;Ile;Info
            Group1;0;Description1
            Group1;2;Description2
            
            Group2;3;Description3
            Group2;0;Description4
            Group3;5;Description5
        """.trimIndent()

        val items = csvRepository.readItemsFromCsv(data.byteInputStream())

        assert(items.size == 5)
    }

    @Test
    fun `readItemsFromCsv with different delimiter`() {
        // Test parsing when a delimiter other than ';' is used in the CSV and specified in `parseCsv`.
        val data = """
            Rodzaj.Ile.Info
            Group1.0.Description1
        """.trimIndent()
        val items = csvRepository.readItemsFromCsv(data.byteInputStream(), delimiter = '.')

        assert(items.size == 1)
    }

    @Test
    fun `readItemsFromCsv when InputStream throws IOException during read`() {
        // Simulate an IOException during the reading of the InputStream. Expect an empty list.
        val faultyInputStream = object : InputStream() {
            override fun read(): Int {
                throw IOException("Simulated read error")
            }
        }
        val items = csvRepository.readItemsFromCsv(faultyInputStream)
        assert(items.isEmpty())
    }

    @Test
    fun `readItemsFromCsv dateOfLastChange consistency`() {
        // Verify that all items parsed in a single call to `readItemsFromCsv` have the same `dateOfLastChange`.
        val items = csvRepository.readItemsFromCsv(sampleCsvData.byteInputStream())
        val firstDate = items.first().dateOfLastChange
        assert(items.all { it.dateOfLastChange == firstDate })
    }


    @Test
    fun `readItemsFromCsv with empty string for groupName or description`() {
        // Test parsing when groupName or description fields are empty strings in the CSV.
        val data = """
            Rodzaj;Ile;Info
            ;0;Description1
            Group1;;Description2
            ;3;Description3
            Group2;0;
            Group3;5;
        """.trimIndent()

        val items = csvRepository.readItemsFromCsv(data.byteInputStream())

        assert(items.isEmpty())
    }

    @Test
    fun `writeItemsToCsvString with valid items and header`() {
        val originalItems = csvRepository.readItemsFromCsv(sampleCsvData.byteInputStream())
        val csvString = csvRepository.writeItemsToCsvString(originalItems)

        assert(csvString.contains("Rodzaj;Ile;Info"))
        assert(csvString.contains("Group1;0;Description1"))
        assert(csvString.contains("Group1;2;Description2"))
        assert(csvString.contains("Group2;3;Description3"))
        assert(csvString.contains("Group2;0;Description4"))
        assert(csvString.contains("Group3;5;Description5"))
    }

    @Test
    fun `export and import CSV roundtrip`() {
        val originalItems = csvRepository.readItemsFromCsv(sampleCsvData.byteInputStream())
        val outputStream = java.io.ByteArrayOutputStream()
        csvRepository.writeItemsToCsv(outputStream, originalItems)

        val exportedBytes = outputStream.toByteArray()
        val reImportedItems = csvRepository.readItemsFromCsv(exportedBytes.inputStream())

        assert(reImportedItems.size == originalItems.size)
        for (i in originalItems.indices) {
            assert(reImportedItems[i].group == originalItems[i].group)
            assert(reImportedItems[i].count == originalItems[i].count)
            assert(reImportedItems[i].name == originalItems[i].name)
        }
    }

    @Test
    fun `writeItemsToCsvString without header`() {
        val originalItems = csvRepository.readItemsFromCsv(sampleCsvData.byteInputStream())
        val csvString = csvRepository.writeItemsToCsvString(originalItems, withHeader = false)

        assert(!csvString.startsWith("Rodzaj;Ile;Info"))
        assert(csvString.startsWith("Group1;0;Description1"))
    }
}