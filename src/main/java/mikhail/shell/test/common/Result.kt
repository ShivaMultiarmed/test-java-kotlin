package mikhail.shell.test.common

import mikhail.shell.test.common.Result.Failure
import mikhail.shell.test.common.Result.Success

sealed class Result <out D, out E: Error> {
    data class Success<out D>(val data: D): Result<D, Nothing>()
    data class Failure<out E: Error>(val error: E): Result<Nothing, E>()
}

fun <D, E: Error> Result<D, E>.onSuccess(action: (D) -> Unit): Result<D, E> {
    if (this is Success) {
        action(data)
    }
    return this
}
fun <D, E: Error> Result<D, E>.onFailure(action: (E) -> Unit): Result<D, E> {
    if (this is Failure) {
        action(error)
    }
    return this
}