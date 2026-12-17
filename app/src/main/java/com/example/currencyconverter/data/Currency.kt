package com.example.currencyconverter.data
data class Currency(
    val code: String,
    val name: String,
    val rateToRub: Double
)

object CurrencyRepository {
    val currencies = listOf(
        Currency("RUB", "Российский рубль", 1.0),
        Currency("USD", "Доллар США", 92.5),
        Currency("EUR", "Евро", 100.3),
        Currency("GBP", "Фунт стерлингов", 117.2),
        Currency("CNY", "Китайский юань", 12.8),
        Currency("JPY", "Японская иена", 0.62),
        Currency("TRY", "Турецкая лира", 3.1),
        Currency("KZT", "Казахстанский тенге", 0.20)
    )

    fun convert(amount: Double, from: Currency, to: Currency): Double {
        val inRub = amount * from.rateToRub
        return inRub / to.rateToRub
    }

    fun findByCode(code: String): Currency? =
        currencies.find { it.code == code }
}