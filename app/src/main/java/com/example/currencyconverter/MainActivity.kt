package com.example.currencyconverter

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.currencyconverter.data.Currency
import com.example.currencyconverter.databinding.ActivityMainBinding
import kotlinx.coroutines.launch
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val vm: MainViewModel by lazy {
        androidx.lifecycle.ViewModelProvider(this)[MainViewModel::class.java]
    }

    private val fmt = DecimalFormat("#,##0.00")

    private var selectingFor: String = "from"

    private val pickCurrency = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result: ActivityResult ->
        if (result.resultCode == RESULT_OK) {
            val code = result.data?.getStringExtra(CurrencySelectActivity.EXTRA_CODE) ?: return@registerForActivityResult
            val currency = com.example.currencyconverter.data.CurrencyRepository.findByCode(code)
                ?: return@registerForActivityResult
            if (selectingFor == "from") vm.setFrom(currency) else vm.setTo(currency)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        setupWatchers()
        setupClicks()
        observeCurrencies()
    }

    private fun setupWatchers() {
        b.amountInput.doAfterTextChanged { editable ->
            val text = editable?.toString().orEmpty()
            b.resultText.text = vm.calculate(text)
            validateAmount(text)
        }

       b.amountInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                updateSaveButtonState(s?.toString().orEmpty())
            }
        })
    }

    private fun validateAmount(text: String) {
        val value = text.toDoubleOrNull()
        b.amountLayout.error = when {
            text.isEmpty() -> null // не ругаемся, пока пользователь не начал вводить
            value == null -> getString(R.string.error_empty_amount)
            value <= 0.0 -> getString(R.string.error_zero_amount)
            else -> null
        }
    }

    private fun updateSaveButtonState(text: String) {
        val value = text.toDoubleOrNull()
        val same = vm.from.value.code == vm.to.value.code
        b.saveButton.isEnabled = (value != null && value > 0.0 && !same)
    }

    private fun setupClicks() {
        b.selectFromButton.setOnClickListener {
            selectingFor = "from"
            pickCurrency.launch(makeIntent())
        }
        b.selectToButton.setOnClickListener {
            selectingFor = "to"
            pickCurrency.launch(makeIntent())
        }
        b.saveButton.setOnClickListener { saveCurrent() }
        b.copyButton.setOnClickListener { copyResult() }
        b.historyButton.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun makeIntent(): Intent =
        Intent(this, CurrencySelectActivity::class.java)

    private fun observeCurrencies() {
        lifecycleScope.launch {
            vm.from.collect { b.fromCurrencyText.text = it.code }
        }
        lifecycleScope.launch {
            vm.to.collect {
                b.toCurrencyText.text = it.code
                // пересчитать при смене валюты
                b.resultText.text = vm.calculate(b.amountInput.text?.toString().orEmpty())
            }
        }
    }

    private fun saveCurrent() {
        val amount = b.amountInput.text?.toString()?.toDoubleOrNull() ?: return
        val result = vm.calculate(b.amountInput.text?.toString().orEmpty()).toDoubleOrNull() ?: return
        vm.saveToHistory(amount, result)
        Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show()
    }

    private fun copyResult() {
        val result = b.resultText.text.toString()
        val amount = b.amountInput.text?.toString().orEmpty()
        val text = "$amount ${vm.from.value.code} = $result ${vm.to.value.code}"

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("conversion", text))
        Toast.makeText(this, R.string.copied, Toast.LENGTH_SHORT).show()
    }
}