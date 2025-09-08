package com.example.manga.core

/**
 * A generic wrapper for handling success/failure states in a type-safe way.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Failure(val exception: Exception) : Result<Nothing>()
    
    inline fun <R> map(transform: (T) -> R): Result<R> {
        return when (this) {
            is Success -> Success(transform(data))
            is Failure -> this
        }
    }
    
    inline fun onSuccess(action: (T) -> Unit): Result<T> {
        if (this is Success) action(data)
        return this
    }
    
    inline fun onFailure(action: (Exception) -> Unit): Result<T> {
        if (this is Failure) action(exception)
        return this
    }
    
    fun getOrNull(): T? = if (this is Success) data else null
    
    fun getOrThrow(): T = when (this) {
        is Success -> data
        is Failure -> throw exception
    }
}

/**
 * Executes a suspending block and wraps the result in a Result.
 */
suspend inline fun <T> safeCall(crossinline block: suspend () -> T): Result<T> {
    return try {
        Result.Success(block())
    } catch (e: Exception) {
        Result.Failure(e)
    }
}
