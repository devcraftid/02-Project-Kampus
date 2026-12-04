package id.usahacerdas.app.data.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.model.ProductCategory
import id.usahacerdas.app.domain.repository.ProductRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

import io.github.jan.supabase.gotrue.Auth
import id.usahacerdas.app.domain.model.User

class ProductRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) : ProductRepository {

    private suspend fun getBusinessId(): String {
        val uid = auth.currentUserOrNull()?.id ?: throw Exception("User not logged in")
        val user = postgrest.from("users").select { filter { eq("id", uid) } }.decodeSingle<User>()
        return user.businessId ?: throw Exception("Business ID not found")
    }

    override fun getProducts(): Flow<Resource<List<Product>>> = flow {
        emit(Resource.Loading())
        try {
            val products = postgrest.from("products").select().decodeList<Product>()
            emit(Resource.Success(products))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat produk"))
        }
    }

    override fun getProduct(id: String): Flow<Resource<Product>> = flow {
        emit(Resource.Loading())
        try {
            val product = postgrest.from("products").select {
                filter { eq("id", id) }
            }.decodeSingle<Product>()
            emit(Resource.Success(product))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat detail produk"))
        }
    }

    override fun addProduct(product: Product): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val businessId = getBusinessId()
            val productToInsert = product.copy(businessId = businessId)
            postgrest.from("products").insert(productToInsert)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menambah produk"))
        }
    }

    override fun updateProduct(product: Product): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("products").update(product) {
                filter { eq("id", product.id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal mengubah produk"))
        }
    }

    override fun deleteProduct(id: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("products").delete {
                filter { eq("id", id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menghapus produk"))
        }
    }

    override fun getCategories(): Flow<Resource<List<ProductCategory>>> = flow {
        emit(Resource.Loading())
        try {
            val categories = postgrest.from("product_categories").select().decodeList<ProductCategory>()
            emit(Resource.Success(categories))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat kategori"))
        }
    }

    override fun addCategory(category: ProductCategory): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("product_categories").insert(category)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menambah kategori"))
        }
    }

    override fun deleteCategory(id: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("product_categories").delete {
                filter { eq("id", id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menghapus kategori"))
        }
    }
}
