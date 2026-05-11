package com.collection_app.data.repository

import com.collection_app.data.model.JMCCobro
import com.collection_app.data.model.JMCCobro_
import com.collection_app.data.objectbox.ObjectBoxManager
import io.objectbox.Box
import io.objectbox.kotlin.flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class JMCCobroRepository {

    private val box: Box<JMCCobro> = ObjectBoxManager.getStore().boxFor(JMCCobro::class.java)

    suspend fun insert(jmcCobro: JMCCobro): Long = withContext(Dispatchers.IO) {
        box.put(jmcCobro)
    }

    suspend fun insertAll(jmcCobros: List<JMCCobro>) = withContext(Dispatchers.IO) {
        box.put(jmcCobros)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun getAll(): Flow<List<JMCCobro>> {
        val query = box.query()
            .orderDesc(JMCCobro_.timestamp)
            .build()
        return query.flow()
    }

    suspend fun getById(id: Long): JMCCobro? = withContext(Dispatchers.IO) {
        box.get(id)
    }

    suspend fun delete(id: Long): Boolean = withContext(Dispatchers.IO) {
        box.remove(id)
    }

    suspend fun countAll(): Long = withContext(Dispatchers.IO) {
        box.count()
    }
}
