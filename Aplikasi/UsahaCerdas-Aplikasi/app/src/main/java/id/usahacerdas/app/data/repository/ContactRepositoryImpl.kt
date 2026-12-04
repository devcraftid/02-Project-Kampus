package id.usahacerdas.app.data.repository

import id.usahacerdas.app.core.utils.Resource
import id.usahacerdas.app.domain.model.Customer
import id.usahacerdas.app.domain.model.Supplier
import id.usahacerdas.app.domain.repository.ContactRepository
import io.github.jan.supabase.postgrest.Postgrest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

import io.github.jan.supabase.gotrue.Auth
import id.usahacerdas.app.domain.model.User

class ContactRepositoryImpl @Inject constructor(
    private val postgrest: Postgrest,
    private val auth: Auth
) : ContactRepository {

    private suspend fun getBusinessId(): String {
        val uid = auth.currentUserOrNull()?.id ?: throw Exception("User not logged in")
        val user = postgrest.from("users").select { filter { eq("id", uid) } }.decodeSingle<User>()
        return user.businessId ?: throw Exception("Business ID not found")
    }

    override fun getCustomers(): Flow<Resource<List<Customer>>> = flow {
        emit(Resource.Loading())
        try {
            val customers = postgrest.from("customers").select().decodeList<Customer>()
            emit(Resource.Success(customers))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat data pelanggan"))
        }
    }

    override fun addCustomer(customer: Customer): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            val businessId = getBusinessId()
            val customerToInsert = customer.copy(businessId = businessId)
            postgrest.from("customers").insert(customerToInsert)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menambah pelanggan"))
        }
    }

    override fun updateCustomer(customer: Customer): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("customers").update(customer) {
                filter { eq("id", customer.id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal mengubah pelanggan"))
        }
    }

    override fun deleteCustomer(id: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("customers").delete {
                filter { eq("id", id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menghapus pelanggan"))
        }
    }

    override fun getSuppliers(): Flow<Resource<List<Supplier>>> = flow {
        emit(Resource.Loading())
        try {
            val suppliers = postgrest.from("suppliers").select().decodeList<Supplier>()
            emit(Resource.Success(suppliers))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal memuat data supplier"))
        }
    }

    override fun addSupplier(supplier: Supplier): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("suppliers").insert(supplier)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menambah supplier"))
        }
    }

    override fun updateSupplier(supplier: Supplier): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("suppliers").update(supplier) {
                filter { eq("id", supplier.id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal mengubah supplier"))
        }
    }

    override fun deleteSupplier(id: String): Flow<Resource<Unit>> = flow {
        emit(Resource.Loading())
        try {
            postgrest.from("suppliers").delete {
                filter { eq("id", id) }
            }
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Gagal menghapus supplier"))
        }
    }
}
