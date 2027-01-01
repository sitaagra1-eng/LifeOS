package com.lifeos.app

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FileDao {

    @Query("SELECT * FROM files ORDER BY createdAt DESC")
    fun getAllFiles(): Flow<List<FileEntity>>

    @Query("SELECT * FROM files WHERE folderId IS NULL ORDER BY createdAt DESC")
    fun getRootFiles(): Flow<List<FileEntity>>

    @Query("SELECT * FROM files WHERE folderId = :folderId ORDER BY createdAt DESC")
    fun getFilesInFolder(folderId: Int): Flow<List<FileEntity>>

    @Query("SELECT * FROM files WHERE isFavourite = 1 ORDER BY updatedAt DESC")
    fun getFavouriteFiles(): Flow<List<FileEntity>>

    @Query("""
        SELECT * FROM files
        WHERE name LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchFiles(query: String): Flow<List<FileEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFile(file: FileEntity)

    @Update
    suspend fun updateFile(file: FileEntity)

    @Delete
    suspend fun deleteFile(file: FileEntity)

    @Query("DELETE FROM files")
    suspend fun deleteAllFiles()
}