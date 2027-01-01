package com.mohit.mylocker.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mohit.mylocker.domain.model.Link
import com.mohit.mylocker.domain.repository.LinkRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LinkViewModel @Inject constructor(
    private val repository: LinkRepository
) : ViewModel() {

    val links: StateFlow<List<Link>> = repository.getAllLinks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertLink(title: String, url: String, category: String, isPinned: Boolean = false) {
        viewModelScope.launch {
            repository.insertLink(Link(title = title, url = url, category = category, isPinned = isPinned))
        }
    }

    fun updateLink(link: Link) {
        viewModelScope.launch { repository.updateLink(link) }
    }

    fun deleteLink(link: Link) {
        viewModelScope.launch { repository.deleteLink(link) }
    }

    fun togglePin(link: Link) {
        viewModelScope.launch {
            repository.updateLink(link.copy(isPinned = !link.isPinned))
        }
    }
}