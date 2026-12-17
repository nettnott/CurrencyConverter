package com.example.currencyconverter

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.currencyconverter.databinding.ActivityHistoryBinding
import com.example.currencyconverter.ui.HistoryAdapter
import kotlinx.coroutines.launch

class HistoryActivity : AppCompatActivity() {

    private lateinit var b: ActivityHistoryBinding
    private lateinit var vm: HistoryViewModel
    private val adapter = HistoryAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityHistoryBinding.inflate(layoutInflater)
        setContentView(b.root)

        vm = ViewModelProvider(this)[HistoryViewModel::class.java]

        b.historyList.layoutManager = LinearLayoutManager(this)
        b.historyList.adapter = adapter

        lifecycleScope.launch {
            vm.history.collect { list ->
                adapter.submit(list)
                b.emptyText.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                b.historyList.visibility = if (list.isEmpty()) View.GONE else View.VISIBLE
            }
        }

        b.backButton.setOnClickListener {
            finish()
        }

        b.clearButton.setOnClickListener {
            vm.clear()
            Toast.makeText(this, R.string.history_cleared, Toast.LENGTH_SHORT).show()
        }
    }
}