package com.example.currencyconverter.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.currencyconverter.R
import com.example.currencyconverter.data.db.ConversionEntity
import com.example.currencyconverter.databinding.ItemHistoryBinding
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.VH>() {

    private var items: List<ConversionEntity> = emptyList()
    private val fmt = DecimalFormat("#,##0.00")
    private val dateFmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    // ← ВОТ ЭТОТ МЕТОД НУЖЕН, ЕГО ВЫЗЫВАЕТ HistoryActivity
    fun submit(list: List<ConversionEntity>) {
        items = list
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemHistoryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val ctx = holder.itemView.context
        holder.b.conversionText.text = ctx.getString(
            R.string.history_format,
            fmt.format(item.amount), item.fromCode,
            fmt.format(item.result), item.toCode
        )
        holder.b.dateText.text = dateFmt.format(Date(item.timestamp))
    }

    override fun getItemCount() = items.size
}