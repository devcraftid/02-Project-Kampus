package com.smartlife.app.ui.finance

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.smartlife.app.data.model.Transaction
import com.smartlife.app.databinding.FragmentFinanceBinding
import com.smartlife.app.util.gone
import com.smartlife.app.util.toRupiah
import com.smartlife.app.util.visible

class FinanceFragment : Fragment() {

    private var _binding: FragmentFinanceBinding? = null
    private val binding get() = _binding!!
    private val viewModel: FinanceViewModel by viewModels()
    private lateinit var adapter: TransactionAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFinanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = TransactionAdapter(
            onEdit = { showAddEditSheet(it) },
            onDelete = { showDeleteDialog(it) }
        )
        binding.rvTransactions.adapter = adapter
        binding.fabAdd.setOnClickListener { showAddEditSheet(null) }
        setupChart()
        observeViewModel()
        viewModel.loadData()
    }

    private fun setupChart() {
        binding.lineChart.apply {
            description.isEnabled = false
            legend.isEnabled = true
            legend.textColor = requireContext().getColor(com.smartlife.app.R.color.on_surface)
            setDrawGridBackground(false)
            setPinchZoom(false)
            isDoubleTapToZoomEnabled = false
            xAxis.setDrawGridLines(false)
            xAxis.textColor = requireContext().getColor(com.smartlife.app.R.color.on_surface_variant)
            axisLeft.textColor = requireContext().getColor(com.smartlife.app.R.color.on_surface_variant)
            axisRight.isEnabled = false
        }
    }

    private fun observeViewModel() {
        viewModel.isLoading.observe(viewLifecycleOwner) { if (it) binding.progressBar.visible() else binding.progressBar.gone() }

        viewModel.balance.observe(viewLifecycleOwner) { binding.tvBalance.text = it.toRupiah() }
        viewModel.monthlyIncome.observe(viewLifecycleOwner) { binding.tvIncome.text = it.toRupiah() }
        viewModel.monthlyExpense.observe(viewLifecycleOwner) { binding.tvExpense.text = it.toRupiah() }

        viewModel.transactions.observe(viewLifecycleOwner) { transactions ->
            adapter.submitList(transactions)
            if (transactions.isEmpty()) { binding.tvEmpty.visible(); binding.rvTransactions.gone() }
            else { binding.tvEmpty.gone(); binding.rvTransactions.visible() }
            updateChart(transactions)
        }
    }

    private fun updateChart(transactions: List<Transaction>) {
        if (transactions.isEmpty()) {
            binding.lineChart.clear()
            return
        }

        val incomeEntries = mutableListOf<com.github.mikephil.charting.data.Entry>()
        val expenseEntries = mutableListOf<com.github.mikephil.charting.data.Entry>()
        val grouped = transactions.groupBy { java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(it.date.toDate()) }
        
        grouped.entries.sortedBy { it.key }.forEachIndexed { idx, (_, txns) ->
            val income = txns.filter { it.type == "Pemasukan" }.sumOf { it.amount }.toFloat()
            val expense = txns.filter { it.type == "Pengeluaran" }.sumOf { it.amount }.toFloat()
            incomeEntries.add(com.github.mikephil.charting.data.Entry(idx.toFloat(), income))
            expenseEntries.add(com.github.mikephil.charting.data.Entry(idx.toFloat(), expense))
        }

        // If there's only 1 entry, duplicate it slightly to draw a horizontal line segment so it's clearly visible
        if (incomeEntries.size == 1) {
            incomeEntries.add(com.github.mikephil.charting.data.Entry(1f, incomeEntries[0].y))
            expenseEntries.add(com.github.mikephil.charting.data.Entry(1f, expenseEntries[0].y))
        }

        val incomeSet = com.github.mikephil.charting.data.LineDataSet(incomeEntries, "Pemasukan").apply {
            color = requireContext().getColor(com.smartlife.app.R.color.secondary)
            setCircleColor(requireContext().getColor(com.smartlife.app.R.color.secondary))
            setDrawCircles(true)
            lineWidth = 3f
            circleRadius = 5f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.LINEAR
        }
        val expenseSet = com.github.mikephil.charting.data.LineDataSet(expenseEntries, "Pengeluaran").apply {
            color = requireContext().getColor(com.smartlife.app.R.color.expense_red)
            setCircleColor(requireContext().getColor(com.smartlife.app.R.color.expense_red))
            setDrawCircles(true)
            lineWidth = 3f
            circleRadius = 5f
            setDrawValues(false)
            mode = com.github.mikephil.charting.data.LineDataSet.Mode.LINEAR
        }

        val lineData = com.github.mikephil.charting.data.LineData(incomeSet, expenseSet)
        binding.lineChart.data = lineData
        binding.lineChart.invalidate()
    }

    private fun showAddEditSheet(transaction: Transaction?) {
        AddEditTransactionBottomSheet(transaction) { saved ->
            if (transaction == null) viewModel.addTransaction(saved)
            else viewModel.updateTransaction(saved)
        }.show(childFragmentManager, "AddEditTransaction")
    }

    private fun showDeleteDialog(transaction: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle(getString(com.smartlife.app.R.string.confirm_delete))
            .setMessage(getString(com.smartlife.app.R.string.confirm_delete_msg))
            .setPositiveButton(getString(com.smartlife.app.R.string.yes)) { _, _ -> viewModel.deleteTransaction(transaction.id) }
            .setNegativeButton(getString(com.smartlife.app.R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
