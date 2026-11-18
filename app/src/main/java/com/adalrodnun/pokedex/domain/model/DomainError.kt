package com.adalrodnun.pokedex.domain.model

/**
 * What went wrong, from the app's point of view. Each data source translates its own
 * failures into these cases; the UI decides how to present them.
 */
sealed interface DomainError {
    /** No connection, timeout or the device is offline. */
    data object Network : DomainError

    /** The requested item does not exist (e.g. a Pokémon name with no match). */
    data object NotFound : DomainError

    /** The server answered with an error (HTTP non-2xx or GraphQL errors). */
    data object Server : DomainError

    /** Anything else, e.g. an unexpected or incomplete response. */
    data object Unknown : DomainError
}

class DomainException(val error: DomainError) : Exception(error.toString())
