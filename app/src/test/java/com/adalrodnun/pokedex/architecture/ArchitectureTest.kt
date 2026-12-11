package com.adalrodnun.pokedex.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

internal const val APP_PACKAGE = "com.adalrodnun.pokedex"

/**
 * Enforces the dependency rule (`ui -> domain <- data`) and keeps `domain` pure
 * Kotlin, so a violation fails `testDebugUnitTest` instead of depending on a code review.
 */
class ArchitectureTest {

    @Test
    fun `GIVEN the app layers, WHEN checking their dependencies, THEN ui and data depend only on domain`() {
        // Given
        val domain = Layer("Domain", "$APP_PACKAGE.domain..")
        val data = Layer("Data", "$APP_PACKAGE.data..")
        val ui = Layer("UI", "$APP_PACKAGE.ui..")

        // When
        val scope = Konsist.scopeFromProduction()

        // Then
        scope.assertArchitecture {
            domain.dependsOnNothing()
            data.dependsOn(domain)
            ui.dependsOn(domain)
        }
    }

    @Test
    fun `GIVEN the domain layer, WHEN reading its imports, THEN none is Android or Apollo`() {
        // Given
        val scope = Konsist.scopeFromPackage("$APP_PACKAGE.domain..", sourceSetName = "main")

        // When
        val imports = scope.imports

        // Then: androidx.paging is the documented exception (paging-common is pure Kotlin)
        imports.assertFalse(
            additionalMessage = "domain must stay pure Kotlin: no Android or Apollo imports",
        ) { it.name.isForbiddenInDomain() }
    }

    @Test
    fun `GIVEN the ui layer, WHEN reading its imports, THEN none is Apollo`() {
        // Given
        val scope = Konsist.scopeFromPackage("$APP_PACKAGE.ui..", sourceSetName = "main")

        // When
        val imports = scope.imports

        // Then
        imports.assertFalse(
            additionalMessage = "Apollo models never leave data: map them to domain models",
        ) { it.name.startsWith("com.apollographql.") }
    }

    @Test
    fun `GIVEN the ViewModels, WHEN reading their constructor parameters, THEN none is a repository`() {
        // Given
        val viewModels = Konsist.scopeFromProduction().classes().withNameEndingWith("ViewModel")

        // When
        val parameters = viewModels.mapNotNull { it.primaryConstructor }.flatMap { it.parameters }

        // Then
        parameters.assertFalse(
            additionalMessage = "ViewModels depend on use cases (GetXUseCase), not on repositories",
        ) { it.type.name.endsWith("Repository") || it.type.name.endsWith("RepositoryImpl") }
    }

    @Test
    fun `GIVEN the repository interfaces, WHEN checking their location, THEN all live in domain repository`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val interfaces = scope.interfaces().withNameEndingWith("Repository")

        // Then
        interfaces.assertTrue { it.resideInPackage("$APP_PACKAGE.domain.repository..") }
    }

    @Test
    fun `GIVEN the repository implementations, WHEN checking them, THEN each lives in data repository and implements its interface`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val implementations = scope.classes().withNameEndingWith("RepositoryImpl")

        // Then
        implementations.assertTrue {
            it.resideInPackage("$APP_PACKAGE.data.repository..") &&
                it.hasParentWithName(it.name.removeSuffix("Impl"))
        }
    }

    private fun String.isForbiddenInDomain(): Boolean =
        startsWith("android.") ||
            (startsWith("androidx.") && !startsWith("androidx.paging.")) ||
            startsWith("com.apollographql.")
}
