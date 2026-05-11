package com.collection_app.data.repository

import android.util.Log
import com.collection_app.graphql.GetClientsQuery
import com.collection_app.network.HasuraClient
import com.collection_app.ui.clients.ClientMock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClientRepository {

    private val TAG = "ClientRepository"

    suspend fun getClients(): List<ClientMock> = withContext(Dispatchers.IO) {
        try {
            val response = HasuraClient.instance
                .query(GetClientsQuery())
                .execute()

            if (response.hasErrors()) {
                Log.e(TAG, "Hasura retornó errores: ${response.errors}")
                throw Exception(response.errors?.firstOrNull()?.message ?: "Error en consulta Hasura")
            }

            response.data?.clientspayment
                ?.filterNotNull()
                ?.map { it.toClientMock() }
                ?: emptyList()

        } catch (e: Exception) {
            Log.e(TAG, "Error al consultar clientes en Hasura", e)
            throw e
        }
    }

    private fun GetClientsQuery.Clientspayment.toClientMock() = ClientMock(
        id         = id.toString(),
        name       = name,
        taxId      = tax_id,
        contact    = contact,
        phone      = phone,
        imageUrl   = image_url,
        currencies = currencies.split(",").map { it.trim() }.filter { it.isNotBlank() }
    )
}
