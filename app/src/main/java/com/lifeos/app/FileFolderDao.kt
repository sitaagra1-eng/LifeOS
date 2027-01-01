package com.lifeos.app

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FileFolderDao {

    @Query("SELECT * FROM file_folders ORDER BY createdAt DESC")
    fun getAllFolders(): Flow<List<FileFolderEntity>>

    @Query("""
        SELECT * FROM file_folders
        WHERE parentFolderId IS NULL
        ORDER BY createdAt DESC
    """)
    fun getRootFolders(): Flow<List<FileFolderEntity>>

    @Query("""
        SELECT * FROM file_folders
        WHERE parentFolderId = :parentId
        ORDER BY createdAt DESC
    """)
    fun getSubFolders(parentId: Int): Flow<List<FileFolderEntity>>

    @Insert
    suspend fun insertFolder(folder: FileFolderEntity): Long

    @Update
    suspend fun updateFolder(folder: FileFolderEntity)

    @Delete
    suspend fun deleteFolder(folder: FileFolderEntity)

    @Query("DELETE FROM file_folders")
    suspend fun deleteAllFolders()
}