package com.example.prak11_pam.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.prak11_pam.modeldata.DetailSiswa
import com.example.prak11_pam.modeldata.UIStateSiswa
import com.example.prak11_pam.modeldata.toDataSiswa
import com.example.prak11_pam.modeldata.toUiStateSiswa
import com.example.prak11_pam.repositori.RepositoryDataSiswa
import com.example.prak11_pam.uicontroller.route.DestinasiEdit
import kotlinx.coroutines.launch
import retrofit2.HttpException
import retrofit2.Response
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

    fun updateUiState(detailSiswa: DetailSiswa) {
        uiStateSiswa = UIStateSiswa(
            detailSiswa = detailSiswa,
            isEntryValid = validasiInput(detailSiswa)
        )
    }

    private fun validasiInput(uiState: DetailSiswa = uiStateSiswa.detailSiswa): Boolean {
        return with(uiState) {
            nama.isNotBlank() && alamat.isNotBlank() && telpon.isNotBlank()
        }
    }

    suspend fun editSatuSiswa() {
        if (validasiInput(uiStateSiswa.detailSiswa)) {
            try {
                val call: Response<Void> = repositoryDataSiswa.editSatuSiswa(
                    idSiswa,
                    uiStateSiswa.detailSiswa.toDataSiswa()
                )
                if (call.isSuccessful) {
                    println("Update Sukses: ${call.message()}")
                } else {
                    println("Update Error: ${call.errorBody()}")
                }
            } catch (e: IOException) {
                println("Error Jaringan Update: ${e.message}")
            } catch (e: HttpException) {
                println("Error HTTP Update: ${e.message}")
            }
        }
    }
}