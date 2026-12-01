package com.adalrodnun.pokedex.data.paging

import androidx.paging.PagingConfig
import androidx.paging.PagingSource.LoadResult
import androidx.paging.testing.TestPager
import com.adalrodnun.pokedex.domain.model.DomainError
import com.adalrodnun.pokedex.domain.model.DomainException
import com.adalrodnun.pokedex.domain.model.DomainResult
import com.adalrodnun.pokedex.domain.model.PokemonListItem
import com.adalrodnun.pokedex.domain.model.PokemonListResult
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonPagingSourceTest {

    private val config = PagingConfig(pageSize = PAGE_SIZE, enablePlaceholders = false)

    private val requests = mutableListOf<Request>()

    @Test
    fun `GIVEN no key, WHEN refreshed, THEN requests the initial load size from offset zero`() = runTest {
        // Given
        val pager = TestPager(config, pagingSource(totalCount = 100))

        // When
        pager.refresh()

        // Then
        assertEquals(listOf(Request(limit = config.initialLoadSize, offset = 0)), requests)
    }

    @Test
    fun `GIVEN more pokemon than the first page, WHEN refreshed, THEN the next key is the offset after the loaded items`() = runTest {
        // Given
        val pager = TestPager(config, pagingSource(totalCount = 100))

        // When
        val result = pager.refresh()

        // Then
        assertEquals(
            LoadResult.Page(
                data = pokemonList(from = 0, count = config.initialLoadSize),
                prevKey = null,
                nextKey = config.initialLoadSize,
            ),
            result,
        )
    }

    @Test
    fun `GIVEN a loaded first page, WHEN appended, THEN requests the page size from the next offset`() = runTest {
        // Given
        val pager = TestPager(config, pagingSource(totalCount = 100))
        pager.refresh()

        // When
        pager.append()

        // Then
        assertEquals(Request(limit = PAGE_SIZE, offset = config.initialLoadSize), requests.last())
    }

    @Test
    fun `GIVEN a page that reaches the total count, WHEN loaded, THEN the next key is null`() = runTest {
        // Given: the first page brings the initial load size and the second the last 10
        val pager = TestPager(config, pagingSource(totalCount = config.initialLoadSize + 10))
        pager.refresh()

        // When
        val result = pager.append()

        // Then
        assertEquals(
            LoadResult.Page(
                data = pokemonList(from = config.initialLoadSize, count = 10),
                prevKey = null,
                nextKey = null,
            ),
            result,
        )
    }

    @Test
    fun `GIVEN an empty page before the total count, WHEN refreshed, THEN the next key is null`() = runTest {
        // Given: the API reports 100 pokemon but returns none, so paging must stop instead of looping
        val pagingSource = PokemonPagingSource { _, _ ->
            DomainResult.Success(PokemonListResult(pokemonList = emptyList(), totalCount = 100))
        }
        val pager = TestPager(config, pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertEquals(LoadResult.Page(data = emptyList<PokemonListItem>(), prevKey = null, nextKey = null), result)
    }

    @Test
    fun `GIVEN no total count and a full page, WHEN refreshed, THEN the next key is the next offset`() = runTest {
        // Given
        val pager = TestPager(config, pagingSource(totalCount = 100, reportTotal = false))

        // When
        val result = pager.refresh()

        // Then
        assertEquals(
            LoadResult.Page(
                data = pokemonList(from = 0, count = config.initialLoadSize),
                prevKey = null,
                nextKey = config.initialLoadSize,
            ),
            result,
        )
    }

    @Test
    fun `GIVEN no total count and an incomplete page, WHEN appended, THEN the next key is null`() = runTest {
        // Given: the second page brings only 10 of the 20 requested
        val pager = TestPager(config, pagingSource(totalCount = config.initialLoadSize + 10, reportTotal = false))
        pager.refresh()

        // When
        val result = pager.append()

        // Then
        assertEquals(
            LoadResult.Page(
                data = pokemonList(from = config.initialLoadSize, count = 10),
                prevKey = null,
                nextKey = null,
            ),
            result,
        )
    }

    @Test
    fun `GIVEN the request fails, WHEN refreshed, THEN returns an error carrying the domain error`() = runTest {
        // Given
        val pagingSource = PokemonPagingSource { _, _ -> DomainResult.Error(DomainError.Network) }
        val pager = TestPager(config, pagingSource)

        // When
        val result = pager.refresh()

        // Then
        assertTrue(result is LoadResult.Error)
        val throwable = (result as LoadResult.Error).throwable
        assertTrue(throwable is DomainException)
        assertEquals(DomainError.Network, (throwable as DomainException).error)
    }

    private data class Request(val limit: Int, val offset: Int)

    private fun pagingSource(totalCount: Int, reportTotal: Boolean = true) = PokemonPagingSource { limit, offset ->
        requests += Request(limit, offset)
        val count = minOf(limit, totalCount - offset).coerceAtLeast(0)
        val reportedTotal = if (reportTotal) totalCount else null
        DomainResult.Success(PokemonListResult(pokemonList(from = offset, count = count), reportedTotal))
    }

    private fun pokemonList(from: Int, count: Int) = List(count) { index ->
        val id = from + index + 1
        PokemonListItem(id = id, pokedexNumber = id, name = "pokemon$id", imageUrl = "", types = emptyList(), generation = null)
    }

    private companion object {
        const val PAGE_SIZE = 20
    }
}
