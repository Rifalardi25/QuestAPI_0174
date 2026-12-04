package com.example.prak11_pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prak11_pam.modeldata.UIStateSiswa
import com.example.prak11_pam.modeldata.toUiStateSiswa
import com.example.prak11_pam.repositori.RepositoryDataSiswa
import com.example.prak11_pam.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repositoryDataSiswa: RepositoryDataSiswa
) : ViewModel() {

    var uiStateSiswa by mutableStateOf(UIStateSiswa())
        private set

    private val idSiswa: Int = checkNotNull(savedStateHandle[DestinasiEdit.itemIdArg])

    init {
        viewModelScope.launch {
            try {
                uiStateSiswa = repositoryDataSiswa.getSatuSiswa(idSiswa)
                    .toUiStateSiswa(true)
            } catch (e: IOException) {
                println("Gagal memuat data edit: ${e.message}")
            } catch (e: HttpException) {
                println("Error HTTP memuat data edit: ${e.message}")
            }
        }
    }
}