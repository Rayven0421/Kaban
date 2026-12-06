package com.aetherbyte.kaban.core.common

import android.database.sqlite.SQLiteException
import android.util.Log
import kotlinx.coroutines.CancellationException
import java.io.IOException

suspend fun <T> safeCall(block: suspend () -> T): AppResult<T> {
    return try {
        AppResult.Success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Log.e("Kaban", e.message ?: "IOException in safeCall", e)
        AppResult.Failure(AppError.Storage)
    } catch (e: SQLiteException) {
        Log.e("Kaban", e.message ?: "SQLiteException in safeCall", e)
        AppResult.Failure(AppError.Storage)
    } catch (e: Exception) {
        Log.e("Kaban", e.message ?: "Exception in safeCall", e)
        AppResult.Failure(AppError.Unknown)
    }
}
