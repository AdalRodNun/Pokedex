package com.adalrodnun.pokedex.data.mapper

import com.adalrodnun.pokedex.domain.model.DomainError
import com.apollographql.apollo.exception.ApolloHttpException
import com.apollographql.apollo.exception.ApolloNetworkException
import com.apollographql.apollo.exception.ApolloOfflineException
import com.apollographql.apollo.exception.ApolloParseException
import com.apollographql.apollo.exception.DefaultApolloException
import org.junit.Assert.assertEquals
import org.junit.Test

class ApolloErrorMapperTest {

    @Test
    fun `GIVEN a network exception, WHEN mapped, THEN returns Network`() {
        // Given
        val exception = ApolloNetworkException("Failed to connect")

        // When
        val error = exception.toDomainError()

        // Then
        assertEquals(DomainError.Network, error)
    }

    @Test
    fun `GIVEN an offline exception, WHEN mapped, THEN returns Network`() {
        // Given
        val exception = ApolloOfflineException()

        // When
        val error = exception.toDomainError()

        // Then
        assertEquals(DomainError.Network, error)
    }

    @Test
    fun `GIVEN an http exception, WHEN mapped, THEN returns Server`() {
        // Given
        val exception = ApolloHttpException(
            statusCode = 500,
            headers = emptyList(),
            body = null,
            message = "Internal Server Error",
        )

        // When
        val error = exception.toDomainError()

        // Then
        assertEquals(DomainError.Server, error)
    }

    @Test
    fun `GIVEN any other apollo exception, WHEN mapped, THEN returns Unknown`() {
        // Given
        val exceptions = listOf(
            ApolloParseException("Malformed JSON"),
            DefaultApolloException("Something else"),
        )

        // When
        val errors = exceptions.map { it.toDomainError() }

        // Then
        errors.forEach { assertEquals(DomainError.Unknown, it) }
    }
}
