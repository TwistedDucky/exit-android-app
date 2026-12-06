package com.exitcreations.exit.core.model

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PaginatorTest {

    @Test
    fun loadInitial_populatesInitialItems() = runTest {
        val paginator = Paginator<String> { page ->
            Outcome.Success(
                PageEnvelope(
                    items = listOf("item1", "item2"),
                    total = 4,
                    page = page,
                    totalPages = 2,
                    pageSize = 2
                )
            )
        }

        paginator.loadInitial()

        val state = paginator.state.value
        assertEquals(2, state.items.size)
        assertEquals("item1", state.items[0])
        assertEquals(1, state.currentPage)
        assertEquals(2, state.totalPages)
        assertFalse(state.endOfPaginationReached)
    }

    @Test
    fun loadNextPage_appendsItems() = runTest {
        val paginator = Paginator<String> { page ->
            val items = if (page == 1) listOf("item1", "item2") else listOf("item3", "item4")
            Outcome.Success(
                PageEnvelope(
                    items = items,
                    total = 4,
                    page = page,
                    totalPages = 2,
                    pageSize = 2
                )
            )
        }

        paginator.loadInitial()
        paginator.loadNextPage()

        val state = paginator.state.value
        assertEquals(4, state.items.size)
        assertEquals(2, state.currentPage)
        assertTrue(state.endOfPaginationReached)
    }
}
