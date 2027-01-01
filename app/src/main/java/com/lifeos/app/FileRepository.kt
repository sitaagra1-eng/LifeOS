package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class FileRepository(
    private val fileDao: FileDao
) {

    val allFiles: Flow<List<FileEntity>> =
        fileDao.getAllFiles()

    val rootFiles: Flow<List<FileEntity>> =
        fileDao.getRootFiles()

    val favouriteFiles: Flow<List<FileEntity>> =
        fileDao.getFavouriteFiles()

    fun getFilesInFolder(folderId: Int): Flow<List<FileEntity>> =
        fileDao.getFilesInFolder(folderId)

    fun searchFiles(query: String): Flow<List<FileEntity>> =
        fileDao.searchFiles(query)

    suspend fun insert(file: FileEntity) {
        fileDao.insertFile(file)
    }

    suspend fun update(file: FileEntity) {
        fileDao.updateFile(
            file.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun delete(file: FileEntity) {
        fileDao.deleteFile(file)
    }

    suspend fun deleteAll() {
        fileDao.deleteAllFiles()
    }
}