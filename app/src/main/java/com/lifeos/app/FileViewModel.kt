
package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FileViewModel(
    private val repository: FileRepository
) : ViewModel() {

    val allFiles = repository.allFiles.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val rootFiles = repository.rootFiles.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val favouriteFiles = repository.favouriteFiles.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun getFilesInFolder(folderId: Int) =
        repository.getFilesInFolder(folderId)

    fun searchFiles(query: String) =
        repository.searchFiles(query)

    fun addFile(
        name: String,
        uri: String,
        mimeType: String,
        size: Long,
        folderId: Int? = null
    ) {
        if (name.isBlank() || uri.isBlank()) return

        viewModelScope.launch {
            repository.insert(
                FileEntity(
                    name = name.trim(),
                    uri = uri,
                    mimeType = mimeType,
                    size = size,
                    folderId = folderId
                )
            )
        }
    }

    fun updateFile(file: FileEntity) {
        viewModelScope.launch {
            repository.update(file)
        }
    }

    fun moveFile(file: FileEntity, folderId: Int?) {
        viewModelScope.launch {
            repository.update(
                file.copy(folderId = folderId)
            )
        }
    }

    fun toggleFavourite(file: FileEntity) {
        viewModelScope.launch {
            repository.update(
                file.copy(isFavourite = !file.isFavourite)
            )
        }
    }

    fun deleteFile(file: FileEntity) {
        viewModelScope.launch {
            repository.delete(file)
        }
    }
}

class FileViewModelFactory(
    private val repository: FileRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {
        if (modelClass.isAssignableFrom(FileViewModel::class.java)) {
            return FileViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
