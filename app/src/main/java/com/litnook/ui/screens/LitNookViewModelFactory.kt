package com.litnook.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.litnook.data.LitNookGestor
import com.litnook.data.PreferenciasManager


class LitNookViewModelFactory (
    private val gestor: LitNookGestor,
    private val preferenciasManager: PreferenciasManager
): ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(BuscarPantallaViewModel::class.java) -> {
                BuscarPantallaViewModel(gestor, preferenciasManager) as T
            }
            modelClass.isAssignableFrom(BibliotecaViewModel::class.java) -> {
                BibliotecaViewModel(gestor) as T
            }
            modelClass.isAssignableFrom(DetalleLibroViewModel::class.java) -> {
                DetalleLibroViewModel(gestor) as T
            }

            modelClass.isAssignableFrom(EstanteriaViewModel::class.java) -> {
                EstanteriaViewModel(gestor) as T
            }

            modelClass.isAssignableFrom(InicioViewModel::class.java) -> {
                InicioViewModel(gestor, preferenciasManager) as T
            }

            modelClass.isAssignableFrom(HabitosViewModel::class.java) -> {
                HabitosViewModel(gestor) as T
            }

            modelClass.isAssignableFrom(PerfilViewModel::class.java) -> {
                PerfilViewModel(gestor, preferenciasManager) as T
            }

            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}