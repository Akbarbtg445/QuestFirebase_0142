package com.example.pam14.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pam14.modeldata.DetailSiswa
import com.example.pam14.modeldata.toDetailSiswa
import com.example.pam14.repositori.RepositorySiswa
import com.example.pam14.view.route.DestinasiDetail
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data class Success(val detailSiswa: DetailSiswa) : DetailUiState
    object Error : DetailUiState
    object Loading : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositorySiswa: RepositorySiswa
) : ViewModel() {

    private val idSiswa: Long = checkNotNull(savedStateHandle[DestinasiDetail.itemIdArg]).toString().toLong()

    var detailUiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    init {
        getDetailSiswa()
    }

    fun getDetailSiswa() {
        viewModelScope.launch {
            detailUiState = DetailUiState.Loading
            detailUiState = try {
                val siswa = repositorySiswa.getSatuSiswa(idSiswa)
                if (siswa != null) {
                    DetailUiState.Success(siswa.toDetailSiswa())
                } else {
                    DetailUiState.Error
                }
            } catch (e: Exception) {
                DetailUiState.Error
            }
        }
    }

    suspend fun deleteSiswa() {
        repositorySiswa.hapusSatuSiswa(idSiswa)
    }
}
