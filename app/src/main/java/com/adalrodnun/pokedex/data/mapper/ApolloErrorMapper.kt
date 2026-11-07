package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.DomainError
import com.apollographql.apollo.exception.ApolloException
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.ApolloOfflineException

/** Translates Apollo fetch errors (`ApolloResponse.exception`) into domain errors. */
internal fun ApolloException.toDomainError(): DomainError = when (this) {
    is ApolloNetworkException, is ApolloOfflineException -> DomainError.Network
    is ApolloHttpException -> DomainError.Server
    else -> DomainError.Unknown
}
