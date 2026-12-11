package com.adalrodnun.pokedex.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/**
 * Enforces the project conventions (screen pattern, use cases, previews, tests), so breaking one
 * fails `testDebugUnitTest` with the exact declaration.
 */
class ConventionsTest {

    @Test
    fun `GIVEN the use cases, WHEN checking their shape, THEN each lives in domain usecase with a single operator invoke`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val useCases = scope.classes().withNameEndingWith("UseCase")

        // Then
        useCases.assertTrue(additionalMessage = "One use case per action: a single `operator fun invoke`") {
            val publicFunctions = it.functions().filter { function -> function.hasPublicOrDefaultModifier }
            it.resideInPackage("$APP_PACKAGE.domain.usecase..") &&
                publicFunctions.size == 1 &&
                publicFunctions.single().name == "invoke" &&
                publicFunctions.single().hasOperatorModifier
        }
    }

    @Test
    fun `GIVEN the ViewModels, WHEN checking their shape, THEN each is a HiltViewModel in ui`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val viewModels = scope.classes().withNameEndingWith("ViewModel")

        // Then
        viewModels.assertTrue {
            it.resideInPackage("$APP_PACKAGE.ui..") &&
                it.hasParentWithName("ViewModel") &&
                it.hasAnnotationWithName("HiltViewModel")
        }
    }

    @Test
    fun `GIVEN the Screen composables, WHEN reading their parameters, THEN none receives a NavController`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val screenParameters = scope.functions()
            .withNameEndingWith("Screen")
            .flatMap { it.parameters }

        // Then
        screenParameters.assertFalse(
            additionalMessage = "XScreen exposes navigation callbacks; only AppNavigation knows the NavController",
        ) { it.type.name.endsWith("NavController") || it.type.name.endsWith("NavHostController") }
    }

    @Test
    fun `GIVEN the preview functions, WHEN checking their visibility, THEN all are private`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val previews = scope.functions().filter { function ->
            function.annotations.any { it.name.startsWith("Preview") }
        }

        // Then
        previews.assertTrue(additionalMessage = "Previews are only used by the IDE: make them private") {
            it.hasPrivateModifier
        }
    }

    @Test
    fun `GIVEN the mappers, ViewModels and use cases, WHEN looking for their tests, THEN each has a test file`() {
        // Given: helpers used by mappers (e.g. pokemonImageUrl) are covered through the mapper tests,
        // and the repository is excluded on purpose (it only delegates to tested mappers)
        val production = Konsist.scopeFromProduction()
        val testFileNames = Konsist.scopeFromTest().files.map { it.name }.toSet()

        // When
        val logicFiles = production.files.filter { file ->
            LOGIC_FILE_SUFFIXES.any { file.name.endsWith(it) }
        }

        // Then
        logicFiles.assertTrue(additionalMessage = "New logic ships with unit tests: add <File>Test.kt") {
            "${it.name}Test" in testFileNames
        }
    }

    @Test
    fun `GIVEN the unit tests, WHEN reading their names, THEN all follow GIVEN WHEN THEN`() {
        // Given
        val scope = Konsist.scopeFromTest()

        // When
        val tests = scope.functions().filter { function -> function.annotations.any { it.name == "Test" } }

        // Then
        tests.assertTrue(additionalMessage = "Test names: `GIVEN …, WHEN …, THEN …`") {
            it.name.removeSurrounding("`").matches(TEST_NAME_PATTERN)
        }
    }

    @Test
    fun `GIVEN the production files, WHEN looking for a global constants holder, THEN there is none`() {
        // Given
        val scope = Konsist.scopeFromProduction()

        // When
        val files = scope.files

        // Then
        files.assertFalse(
            additionalMessage = "Constants live next to their user (private/internal), not in a global Constants",
        ) { file -> file.name == "Constants" || file.objects().any { it.name == "Constants" } }
    }

    private companion object {
        val TEST_NAME_PATTERN = Regex("GIVEN .+, WHEN .+, THEN .+")
        val LOGIC_FILE_SUFFIXES = listOf("Mapper", "ViewModel", "UseCase")
    }
}
