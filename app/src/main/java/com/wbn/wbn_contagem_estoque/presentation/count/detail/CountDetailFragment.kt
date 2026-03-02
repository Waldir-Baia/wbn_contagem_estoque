package com.wbn.wbn_contagem_estoque.presentation.count.detail

import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.zxing.client.android.Intents
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import com.wbn.wbn_contagem_estoque.R
import com.wbn.wbn_contagem_estoque.data.importer.ProductCsvImporter
import com.wbn.wbn_contagem_estoque.data.local.dao.ProductDao
import com.wbn.wbn_contagem_estoque.data.local.dao.SubContagemDao
import com.wbn.wbn_contagem_estoque.data.local.entity.ProductEntity
import com.wbn.wbn_contagem_estoque.data.local.entity.SubContagemEntity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class CountDetailFragment : Fragment(R.layout.fragment_count_detail) {

    @Inject
    lateinit var productDao: ProductDao

    @Inject
    lateinit var productCsvImporter: ProductCsvImporter

    @Inject
    lateinit var subContagemDao: SubContagemDao

    private val subContagemAdapter = SubContagemAdapter(mutableListOf()) { item ->
        val root = view ?: return@SubContagemAdapter
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_item_title))
            .setMessage(getString(R.string.delete_item_message, item.nomeProduto))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm) { _, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    subContagemDao.deleteById(item.id)
                    Snackbar.make(root, getString(R.string.item_deleted), Snackbar.LENGTH_SHORT).show()
                }
            }
            .show()
    }
    private var countId: Long = 0

    private val scanLauncher = registerForActivityResult(ScanContract()) { result ->
        val barcode = result.contents ?: return@registerForActivityResult
        val view = view ?: return@registerForActivityResult

        viewLifecycleOwner.lifecycleScope.launch {
            val importedRows = productCsvImporter.importIfNeeded()
            if (importedRows > 0) {
                Snackbar.make(view, getString(R.string.products_imported, importedRows), Snackbar.LENGTH_SHORT).show()
            }

            val product = productDao.findByBarcode(barcode)
            if (product == null) {
                renderResult(view, barcode, null, null)
            } else {
                val alreadyCounted = subContagemDao.existsByCountAndBarcode(countId, barcode)
                if (alreadyCounted) {
                    renderResult(view, barcode, product.name, product.sku)
                    Snackbar.make(view, getString(R.string.product_already_counted), Snackbar.LENGTH_SHORT).show()
                } else {
                    showQuantityDialog(view, barcode, product)
                }
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        countId = requireArguments().getLong(ARG_COUNT_ID)
        val title: TextView = view.findViewById(R.id.tvDetailTitle)
        val scanButton: Button = view.findViewById(R.id.btnScanBarcode)
        val subContagemRecycler: RecyclerView = view.findViewById(R.id.rvSubContagem)

        title.text = getString(R.string.count_detail_title, countId)
        subContagemRecycler.layoutManager = LinearLayoutManager(requireContext())
        subContagemRecycler.adapter = subContagemAdapter

        viewLifecycleOwner.lifecycleScope.launch {
            subContagemDao.observeByCount(countId).collect { items ->
                subContagemAdapter.replaceAll(items)
            }
        }

        scanButton.setOnClickListener {
            val options = ScanOptions().apply {
                setPrompt(getString(R.string.scan_prompt))
                setBeepEnabled(false)
                setOrientationLocked(false)
                setDesiredBarcodeFormats(ScanOptions.ONE_D_CODE_TYPES)
                addExtra(Intents.Scan.CAMERA_ID, 0)
            }
            scanLauncher.launch(options)
        }
    }

    private fun showQuantityDialog(view: View, barcode: String, product: ProductEntity) {
        val quantityInput = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = getString(R.string.quantity_hint)
        }

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.quantity_dialog_title))
            .setMessage(getString(R.string.quantity_dialog_message, product.name))
            .setView(quantityInput)
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.confirm, null)
            .show()
            .also { dialog ->
                dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                    val quantity = quantityInput.text.toString().trim().toIntOrNull()
                    if (quantity == null || quantity <= 0) {
                        quantityInput.error = getString(R.string.invalid_quantity)
                        return@setOnClickListener
                    }

                    viewLifecycleOwner.lifecycleScope.launch {
                        subContagemDao.insert(
                            SubContagemEntity(
                                countHeaderId = countId,
                                codigoBarrasProduto = barcode,
                                nomeProduto = product.name,
                                quantidadeContada = quantity
                            )
                        )
                        renderResult(view, barcode, product.name, product.sku)
                        Snackbar.make(view, getString(R.string.count_saved), Snackbar.LENGTH_SHORT).show()
                        dialog.dismiss()
                    }
                }
            }
    }

    private fun renderResult(view: View, barcode: String, name: String?, sku: String?) {
        val barcodeView: TextView = view.findViewById(R.id.tvLastBarcode)
        val productView: TextView = view.findViewById(R.id.tvProductResult)

        barcodeView.text = getString(R.string.barcode_read, barcode)

        productView.text = if (name != null && sku != null) {
            getString(R.string.product_found, sku, name)
        } else {
            getString(R.string.product_not_found)
        }
    }

    companion object {
        private const val ARG_COUNT_ID = "arg_count_id"

        fun newInstance(countId: Long): CountDetailFragment {
            return CountDetailFragment().apply {
                arguments = Bundle().apply {
                    putLong(ARG_COUNT_ID, countId)
                }
            }
        }
    }
}
