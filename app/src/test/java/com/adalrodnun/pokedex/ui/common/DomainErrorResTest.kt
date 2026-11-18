package com.adalrodnun.pokedex.ui.common

import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException
import org.junit.Assert.assertEquals
import org.junit.Test

class DomainErrorResTest {

    @Test
    fun `GIVEN a domain exception, WHEN mapped, THEN returns the domain error it carries`() {
        // Given
        val throwable: Throwable = DomainException(DomainError.Network)

        // When
        val error = throwable.toDomainErrorOrUnknown()

        // Then
        assertEquals(DomainError.Network, error)
    }

    @Test
    fun `GIVEN any other throwable, WHEN mapped, THEN returns unknown`() {
        // Given
        val throwable: Throwable = IllegalStateException("unexpected")

        // When
        val error = throwable.toDomainErrorOrUnknown()

        // Then
        assertEquals(DomainError.Unknown, error)
    }
}
