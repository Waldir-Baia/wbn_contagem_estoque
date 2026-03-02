package com.wbn.wbn_contagem_estoque.presentation.count.list

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.wbn.wbn_contagem_estoque.R
import com.wbn.wbn_contagem_estoque.data.local.dao.CountHeaderDao
import com.wbn.wbn_contagem_estoque.data.local.entity.CountHeaderEntity
import com.wbn.wbn_contagem_estoque.presentation.count.detail.CountDetailFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class CountHeaderListFragment : Fragment(R.layout.fragment_count_header_list) {

    @Inject
    lateinit var countHeaderDao: CountHeaderDao

    private val adapter = CountHeaderAdapter(mutableListOf()) { count ->
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, CountDetailFragment.newInstance(count.id))
            .addToBackStack(null)
            .commit()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvCountHeaders: RecyclerView = view.findViewById(R.id.rvCountHeaders)
        val fabCreateCount: FloatingActionButton = view.findViewById(R.id.fabCreateCount)

        rvCountHeaders.layoutManager = LinearLayoutManager(requireContext())
        rvCountHeaders.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            countHeaderDao.observeAll().collect { countHeaders ->
                adapter.replaceAll(
                    countHeaders.map { header ->
                        CountHeaderUiModel(
                            id = header.id,
                            createdAt = formatDate(header.createdAtMillis),
                            status = header.status
                        )
                    }
                )
            }
        }

        fabCreateCount.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                countHeaderDao.insert(
                    CountHeaderEntity(
                        createdAtMillis = System.currentTimeMillis(),
                        status = getString(R.string.count_status_open)
                    )
                )
                rvCountHeaders.smoothScrollToPosition(0)
            }
        }
    }

    private fun formatDate(millis: Long): String {
        val formatter = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formatter.format(Date(millis))
    }
}
