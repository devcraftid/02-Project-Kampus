package id.usahacerdas.app.domain.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Product
import id.usahacerdas.app.domain.model.ProductCategory
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(): Flow<Resource<List<Product>>>
    fun getProduct(id: String): Flow<Resource<Product>>
    fun addProduct(product: Product): Flow<Resource<Unit>>
    fun updateProduct(product: Product): Flow<Resource<Unit>>
    fun deleteProduct(id: String): Flow<Resource<Unit>>
    
    fun getCategories(): Flow<Resource<List<ProductCategory>>>
    fun addCategory(category: ProductCategory): Flow<Resource<Unit>>
    fun deleteCategory(id: String): Flow<Resource<Unit>>
}
