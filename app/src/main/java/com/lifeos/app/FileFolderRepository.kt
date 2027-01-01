package com.lifeos.app

import kotlinx.coroutines.flow.Flow

class FileFolderRepository(
    private val folderDao: FileFolderDao
) {
    val allFolders: Flow<List<FileFolderEntity>> =
        folderDao.getAllFolders()

    val rootFolders: Flow<List<FileFolderEntity>> =
        folderDao.getRootFolders()

    fun getSubFolders(parentId: Int): Flow<List<FileFolderEntity>> =
        folderDao.getSubFolders(parentId)

    suspend fun createFolder(
        name: String,
        parentFolderId: Int? = null
    ): Long {
        return folderDao.insertFolder(
            FileFolderEntity(
                name = name.trim(),
                parentFolderId = parentFolderId
            )
        )
    }

    suspend fun updateFolder(folder: FileFolderEntity) {
        folderDao.updateFolder(
            folder.copy(updatedAt = System.currentTimeMillis())
        )
    }

    suspend fun deleteFolder(folder: FileFolderEntity) {
        folderDao.deleteFolder(folder)
    }
}