package com.example.currencyconverter

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.currencyconverter.data.CurrencyRepository
import com.example.currencyconverter.databinding.ActivityCurrencySelectBinding
import com.example.currencyconverter.ui.CurrencyAdapter

class CurrencySelectActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_CODE = "extra_currency_code"
    }

    private lateinit var b: ActivityCurrencySelectBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityCurrencySelectBinding.inflate(layoutInflater)
        setContentView(b.root)

        val adapter = CurrencyAdapter { currency ->
            val data = Intent().putExtra(EXTRA_CODE, currency.code)
            setResult(RESULT_OK, data)
            finish()
        }

        b.currencyList.layoutManager = LinearLayoutManager(this)
        b.currencyList.adapter = adapter
        adapter.submit(CurrencyRepository.currencies)
    }
}