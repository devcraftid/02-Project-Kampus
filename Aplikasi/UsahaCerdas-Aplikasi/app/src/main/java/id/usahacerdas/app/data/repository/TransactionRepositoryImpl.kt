package id.usahacerdas.app.data.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Sale
import id.usahacerdas.app.domain.model.SaleItem
import id.usahacerdas.app.domain.repository.TransactionRepository
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

import io.github.jan.supabase.gotrue.Auth
import id.usahacerdas.app.domain.model.User

class TransactionRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) : TransactionRepository {

    private suspend fun getUserProfile(): User {
        val uid = auth.currentUserOrNull()?.id ?: throw Exception("User not logged in")
        return postgrest.from("users").select { filter { eq("id", uid) } }.decodeSingle<User>()
    }

    override fun getSales(): Flow<Resource<List<Sale>>> = flow {
        emit(Resource.Loading())
        try {
            val sales = postgrest.from("sales").select().decodeList<Sale>()
            emit(Resource.Success(sales))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat riwayat transaksi"))
        }
    }

    override fun createSale(sale: Sale, items: List<SaleItem>): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val userProfile = getUserProfile()
            val saleToInsert = sale.copy(
                businessId = userProfile.businessId,
                userId = userProfile.id
            )

            // 1. Insert Sale
            val saleResult = postgrest.from("sales").insert(saleToInsert) {
                select()
            }.decodeSingle<Sale>()

            // 2. Insert Items with the new Sale ID
            val itemsToInsert = items.map { it.copy(saleId = saleResult.id) }
            postgrest.from("sale_items").insert(itemsToInsert)

            // 3. Update Product Stock (Stok otomatis berkurang)
            items.forEach { item ->
                // Ambil data produk saat ini
                val product = postgrest.from("products").select {
                    filter { eq("id", item.productId) }
                }.decodeSingle<id.usahacerdas.app.domain.model.Product>()

                // Hitung stok baru
                val newStock = product.stock - item.quantity

                // Perbarui stok produk di database
                val updatedProduct = product.copy(stock = newStock)
                postgrest.from("products").update(updatedProduct) {
                    filter { eq("id", product.id) }
                }
            }

            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal membuat transaksi"))
        }
    }

    override fun getSaleItems(saleId: String): Flow<Resource<List<SaleItem>>> = flow {
        emit(Resource.Loading())
        try {
            val items = postgrest.from("sale_items").select {
                filter { eq("sale_id", saleId) }
            }.decodeList<SaleItem>()
            emit(Resource.Success(items))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat detail transaksi"))
        }
    }
}
