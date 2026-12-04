package id.usahacerdas.app.domain.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Customer
import id.usahacerdas.app.domain.model.Supplier
import kotlinx.coroutines.flow.Flow

interface ContactRepository {
    fun getCustomers(): Flow<Resource<List<Customer>>>
    fun addCustomer(customer: Customer): Flow<Resource<Unit>>
    fun updateCustomer(customer: Customer): Flow<Resource<Unit>>
    fun deleteCustomer(id: String): Flow<Resource<Unit>>

    fun getSuppliers(): Flow<Resource<List<Supplier>>>
    fun addSupplier(supplier: Supplier): Flow<Resource<Unit>>
    fun updateSupplier(supplier: Supplier): Flow<Resource<Unit>>
    fun deleteSupplier(id: String): Flow<Resource<Unit>>
}
