package com.collection_app.repository

import android.content.Context
import android.util.Log
import com.apollographql.apollo3.api.Optional
import com.apollographql.apollo3.exception.ApolloException
import com.collection_app.graphql.GetPendingPaymentsQuery
import com.collection_app.graphql.RegisterPaymentMutation
import com.collection_app.network.HasuraClient
import com.collection_app.security.SecureStorageManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

class PaymentRepository(private val context: Context) {

    private val secureStorage = SecureStorageManager(context.applicationContext)

    companion object {
        private const val TAG = "PaymentRepository"
    }

    /**
     * Obtiene los cobros pendientes del usuario autenticado.
     *
     * Filtros aplicados en la query:
     *   - userId = usuario autenticado (SecureStorageManager.getUserId())
     *   - status = "pending"
     *   - order_by: createdAt ASC
     *
     * @return Flow que emite Result.success con la lista, o Result.failure con el error.
     */
    fun getPendingPayments(): Flow<Result<List<GetPendingPaymentsQuery.Payment>>> = flow {
        val userId = secureStorage.getUserId()
        if (userId == null) {
            Log.w(TAG, "getPendingPayments() llamado sin userId — usuario no autenticado")
            emit(Result.failure(Exception("Usuario no autenticado. Inicia sesión para ver los cobros.")))
            return@flow
        }

        try {
            val response = HasuraClient.instance
                .query(GetPendingPaymentsQuery(userId = userId))
                .execute()

            if (response.hasErrors()) {
                val errorMsg = response.errors?.firstOrNull()?.message ?: "Error desconocido de GraphQL"
                Log.e(TAG, "GraphQL errors en getPendingPayments: $errorMsg")
                emit(Result.failure(Exception(errorMsg)))
            } else {
                val payments = response.data?.payments?.filterNotNull() ?: emptyList()
                Log.d(TAG, "getPendingPayments() → ${payments.size} cobros pendientes")
                emit(Result.success(payments))
            }
        } catch (e: ApolloException) {
            Log.e(TAG, "ApolloException en getPendingPayments", e)
            emit(Result.failure(e))
        } catch (e: Exception) {
            Log.e(TAG, "Exception en getPendingPayments", e)
            emit(Result.failure(e))
        }
    }

    /**
     * Registra el pago de un cobro pendiente.
     *
     * @param paymentId ID del cobro a actualizar (UUID de Hasura).
     * @param amount    Monto cobrado.
     * @param method    Método de pago (ej: "cash", "transfer", "check").
     * @return Result.success(true) si la mutación fue exitosa, Result.failure en caso contrario.
     */
    suspend fun registerPayment(
        paymentId: String,
        amount: Double,
        method: String
    ): Result<Boolean> {
        return try {
            val paidAt = ZonedDateTime.now().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)

            val response = HasuraClient.instance
                .mutation(
                    RegisterPaymentMutation(
                        paymentId = paymentId,
                        amount    = amount,
                        method    = method,
                        paidAt    = Optional.present(paidAt)
                    )
                )
                .execute()

            if (response.hasErrors()) {
                val errorMsg = response.errors?.firstOrNull()?.message ?: "Error en mutación RegisterPayment"
                Log.e(TAG, "GraphQL errors en registerPayment: $errorMsg")
                Result.failure(Exception(errorMsg))
            } else {
                Log.d(TAG, "registerPayment() exitoso — paymentId: $paymentId")
                Result.success(true)
            }
        } catch (e: ApolloException) {
            Log.e(TAG, "ApolloException en registerPayment", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e(TAG, "Exception en registerPayment", e)
            Result.failure(e)
        }
    }
}
