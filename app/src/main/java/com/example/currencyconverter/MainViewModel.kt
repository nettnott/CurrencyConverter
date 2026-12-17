package com.example.currencyconverter

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.currencyconverter.data.Currency
import com.example.currencyconverter.data.CurrencyRepository
import com.example.currencyconverter.data.db.AppDatabase
import com.example.currencyconverter.data.db.ConversionEntity
import com.example.currencyconverter.data.datastore.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val settings = SettingsRepository(app)
    private val dao = AppDatabase.get(app).conversionDao()
    private val formatter = DecimalFormat("#,##0.00")

    private val _from = MutableStateFlow(CurrencyRepository.findByCode("RUB")!!)
    val from: StateFlow<Currency> = _from.asStateFlow()

    private val _to = MutableStateFlow(CurrencyRepository.findByCode("USD")!!)
    val to: StateFlow<Currency> = _to.asStateFlow()

    init {
        viewModelScope.launch {
            settings.fromCurrencyCode.collect { code ->
                CurrencyRepository.findByCode(code)?.let { _from.value = it }
            }
        }
        viewModelScope.launch {
            settings.toCurrencyCode.collect { code ->
                CurrencyRepository.findByCode(code)?.let { _to.value = it }
            }
        }
    }

    fun calculate(amountText: String): String {
        val amount = amountText.toDoubleOrNull()
        if (amount == null || amount <= 0.0) return "0.00"
        val result = CurrencyRepository.convert(amount, _from.value, _to.value)
        return formatter.format(result)
    }

    fun setFrom(currency: Currency) {
        _from.value = currency
        viewModelScope.launch { settings.setFrom(currency.code) }
    }

    fun setTo(currency: Currency) {
        _to.value = currency
        viewModelScope.launch { settings.setTo(currency.code) }
    }

    fun saveToHistory(amount: Double, result: Double) {
        viewModelScope.launch {
            dao.insert(
                ConversionEntity(
                    fromCode = _from.value.code,
                    toCode = _to.value.code,
                    amount = amount,
                    result = result
                )
            )
        }
    }

    fun formatAmount(value: Double): String = formatter.format(value)

    fun currentDate(): String =
        SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(Date())
}