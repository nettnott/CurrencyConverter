package com.example.currencyconverter.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.currencyconverter.data.Currency
import com.example.currencyconverter.databinding.ItemCurrencyBinding

class CurrencyAdapter(
    private val onClick: (Currency) -> Unit
) : RecyclerView.Adapter<CurrencyAdapter.VH>() {

    private var items: List<Currency> = emptyList()

    fun submit(list: List<Currency>) {
        items = list
        notifyDataSetChanged()
    }

    inner class VH(val b: ItemCurrencyBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemCurrencyBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val c = items[position]
        holder.b.currencyCode.text = c.code
        holder.b.currencyName.text = c.name
        holder.itemView.setOnClickListener { onClick(c) }
    }

    override fun getItemCount() = items.size
}