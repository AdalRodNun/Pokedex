package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.apollographql.apollo.api.ApolloResponse
import com.apollographql.apollo.api.Operation
import timber.log.Timber

/**
 * Converts an Apollo response into a [DomainResult], logging failures with Timber.
 *
 * Checked in this order:
 * 1. Fetch error (network, HTTP…) → [DomainResult.Error] mapped with [toDomainError].
 * 2. GraphQL errors → [DomainError.Server], even if partial data is present.
 * 3. Otherwise [transformData] converts the data. A `null` from it, or a response
 *    without data, becomes [DomainError.Unknown].
 *
 * @param transformData maps the operation's data to the domain model. Return `null`
 *   when the data is incomplete (e.g. a missing count) to report it as an error
 *   instead of returning a misleading value.
 */
internal inline fun <D : Operation.Data, R> ApolloResponse<D>.toDomainResult(
    transformData: (D) -> R?,
): DomainResult<R> {
    val operationName = operation.name()
    val exception = exception
    return when {
        exception != null -> {
            Timber.w(exception, "$operationName failed")
            DomainResult.Error(exception.toDomainError())
        }
        hasErrors() -> {
            Timber.e("$operationName returned GraphQL errors: $errors")
            DomainResult.Error(DomainError.Server)
        }
        else -> data?.let(transformData)?.let { DomainResult.Success(it) } ?: run {
            Timber.e("$operationName returned incomplete data")
            DomainResult.Error(DomainError.Unknown)
        }
    }
}
