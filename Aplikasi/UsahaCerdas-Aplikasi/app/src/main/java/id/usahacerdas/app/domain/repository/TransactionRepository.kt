package id.usahacerdas.app.domain.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Sale
import id.usahacerdas.app.domain.model.SaleItem
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {
    fun getSales(): Flow<Resource<List<Sale>>>
    fun createSale(sale: Sale, items: List<SaleItem>): Flow<Resource<Unit>>
    fun getSaleItems(saleId: String): Flow<Resource<List<SaleItem>>>
}
