package com.nusapay.feature.transaction.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProcessDepositRequest(
    @SerialName("p_amount") val amount: Double,
    @SerialName("p_currency_code") val currencyCode: String
)

@Serializable
data class ProcessTransferRequest(
    @SerialName("p_target_phone") val targetPhone: String,
    @SerialName("p_amount") val amount: Double,
    @SerialName("p_currency_code") val currencyCode: String
)

@Serializable
data class ProcessExchangeRequest(
    @SerialName("p_from_currency") val fromCurrency: String,
    @SerialName("p_to_currency") val toCurrency: String,
    @SerialName("p_amount") val amount: Double
)

@Serializable
data class GetUserByPhoneRequest(
    @SerialName("p_phone") val phone: String
)

@Serializable
data class GetUserByPhoneResponse(
    val id: String,
    @SerialName("full_name") val fullName: String,
    @SerialName("phone_number") val phoneNumber: String
)
