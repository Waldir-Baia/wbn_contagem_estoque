package com.wbn.wbn_contagem_estoque.data.importer

import android.content.Context
import com.wbn.wbn_contagem_estoque.data.local.dao.ProductDao
import com.wbn.wbn_contagem_estoque.data.local.entity.ProductEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductCsvImporter @Inject constructor(
    @ApplicationContext private val context: Context,
    private val productDao: ProductDao
) {

    suspend fun importIfNeeded(): Int = withContext(Dispatchers.IO) {
        if (productDao.count() > 0) return@withContext 0

        val fileName = resolveCsvName() ?: return@withContext 0
        val rows = context.assets.open(fileName).bufferedReader().use { reader ->
            val allLines = reader.readLines()
            if (allLines.isEmpty()) return@use emptyList()

            val header = splitCsvLine(allLines.first())
            val headerIndex = header
                .mapIndexed { index, value -> normalizeHeader(value) to index }
                .toMap()

            val barcodeIndex = headerIndex["COD_BARRAS"] ?: return@use emptyList()
            val productIdIndex = headerIndex["PRODUTO_ID"] ?: return@use emptyList()
            val nameIndex = headerIndex["NOMEORDER"] ?: return@use emptyList()

            allLines
                .drop(1)
                .mapNotNull { line ->
                    mapCsvLine(
                        rawLine = line,
                        barcodeIndex = barcodeIndex,
                        productIdIndex = productIdIndex,
                        nameIndex = nameIndex
                    )
                }
        }

        if (rows.isNotEmpty()) {
            productDao.insertAll(rows)
        }
        rows.size
    }

    private fun mapCsvLine(
        rawLine: String,
        barcodeIndex: Int,
        productIdIndex: Int,
        nameIndex: Int
    ): ProductEntity? {
        if (rawLine.isBlank()) return null
        val values = splitCsvLine(rawLine)
        if (values.size <= maxOf(barcodeIndex, productIdIndex, nameIndex)) return null

        val barcode = values[barcodeIndex].trim()
        if (barcode.isBlank()) return null

        val sku = values[productIdIndex].trim()
        val name = values[nameIndex].trim()

        return ProductEntity(
            barcode = barcode,
            sku = sku,
            name = name
        )
    }

    private fun splitCsvLine(line: String): List<String> {
        val delimiter = if (line.count { it == ';' } >= line.count { it == ',' }) ';' else ','
        val result = mutableListOf<String>()
        val buffer = StringBuilder()
        var inQuotes = false

        line.forEach { char ->
            when {
                char == '"' -> inQuotes = !inQuotes
                char == delimiter && !inQuotes -> {
                    result.add(buffer.toString())
                    buffer.clear()
                }
                else -> buffer.append(char)
            }
        }

        result.add(buffer.toString())
        return result
    }

    private fun normalizeHeader(value: String): String {
        return value.trim().removePrefix("\uFEFF").uppercase()
    }

    private fun resolveCsvName(): String? {
        val available = context.assets.list("")?.toSet().orEmpty()
        val candidates = listOf("Estoque.csv", "estoque.csv", "products.csv")
        return candidates.firstOrNull { it in available }
    }
}
