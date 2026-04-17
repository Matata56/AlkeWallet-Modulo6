package com.alkewallet.util

// Sealed class para estados de una operación asíncrona (éxito/error/cargando)
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
