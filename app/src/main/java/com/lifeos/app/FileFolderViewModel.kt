package com.lifeos.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FileFolderViewModel(
    private val repository: FileFolderRepository
) : ViewModel() {

    val allFolders = repository.allFolders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val rootFolders = repository.rootFolders.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun getSubFolders(parentId: Int) =
        repository.getSubFolders(parentId)

    fun createFolder(name: String, parentFolderId: Int? = null) {
        if (name.isBlank()) return

        viewModelScope.launch {
            repository.createFolder(name, parentFolderId)
        }
    }

    fun updateFolder(folder: FileFolderEntity) {
        viewModelScope.launch {
            repository.updateFolder(folder)
        }
    }

    fun deleteFolder(folder: FileFolderEntity) {
        viewModelScope.launch {
            repository.deleteFolder(folder)
        }
    }
}

class FileFolderViewModelFactory(
    private val repository: FileFolderRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FileFolderViewModel::class.java)) {
            return FileFolderViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}