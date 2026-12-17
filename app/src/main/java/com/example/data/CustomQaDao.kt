package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomQaDao {
    @Query("SELECT * FROM custom_qa_rules ORDER BY createdAt DESC")
    fun observeAllRules(): Flow<List<CustomQaRule>>

    @Query("SELECT * FROM custom_qa_rules ORDER BY createdAt DESC")
    suspend fun getAllRulesOnce(): List<CustomQaRule>

    @Query("SELECT COUNT(*) FROM custom_qa_rules")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertRule(rule: CustomQaRule)

    @Query("DELETE FROM custom_qa_rules WHERE id = :id")
    suspend fun deleteRuleById(id: Long)
}
