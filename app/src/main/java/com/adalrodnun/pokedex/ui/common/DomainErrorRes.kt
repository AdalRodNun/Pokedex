package com.adalrodnun.pokedex.ui.common

import androidx.annotation.StringRes
import com.adalrodnun.pokedex.R
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException

@StringRes
fun DomainError.toMessageRes(): Int = when (this) {
    DomainError.Network -> R.string.error_network
    DomainError.NotFound -> R.string.error_not_found
    DomainError.Server -> R.string.error_server
    DomainError.Unknown -> R.string.error_unknown
}

fun Throwable.toDomainErrorOrUnknown(): DomainError =
    (this as? DomainException)?.error ?: DomainError.Unknown
