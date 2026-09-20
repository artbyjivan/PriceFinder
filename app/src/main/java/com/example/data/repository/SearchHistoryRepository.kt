package com.example.data.repository

import com.example.data.local.SearchHistoryDao
import com.example.data.local.SearchHistoryEntity
import kotlinx.coroutines.flow.Flow

class SearchHistoryRepository(private val dao: SearchHistoryDao) {
    val recentSearches: Flow<List<SearchHistoryEntity>> = dao.getRecentSearches(10)

    suspend fun recordSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.isNotBlank()) {
            dao.insertSearch(SearchHistoryEntity(query = trimmed, timestamp = System.currentTimeMillis()))
        }
    }

    suspend fun removeSearch(query: String) {
        dao.deleteSearch(query)
    }

    suspend fun clearAll() {
        dao.clearAll()
    }
}
