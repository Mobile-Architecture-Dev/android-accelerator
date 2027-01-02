package com.androidaccelerator.p22.ch05.pocket

import androidx.lifecycle.SavedStateHandle
import java.io.IOException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
class PocketTest {
    @get:Rule val main = MainDispatcherRule()

    private var answer: () -> List<TransactionDto> = { listOf(t("1", "Tea", "0.10"), t("2", "Bus", "0.10"), t("3", "Cake", "0.10")) }
    private val api = object : TransactionsApi { override suspend fun lastMonth() = answer() }
    private val saved = SavedStateHandle()
    private fun t(id: String, title: String, amount: String) = TransactionDto(id, title, amount)
    private fun check(block: suspend TestScope.(PocketViewModel) -> Unit) = runTest { PocketViewModel(api, saved).let { advanceUntilIdle(); block(it) } }

    @Test fun `it shows the transactions`() = check { model ->
        assertEquals(Status.READY to listOf("Tea", "Bus", "Cake"), model.state.value.run { status to rows.map { it.title } })
    }

    @Test fun `ten cents, three times`() = check { model -> assertEquals("0.30", model.state.value.balance) }

    @Test fun `no network isn't an empty account`() {
        answer = { throw IOException() }
        check { model ->
            assertEquals(Status.FAILED, model.state.value.status)
            answer = { listOf(t("1", "Tea", "-1.00")) }
            model.load(); advanceUntilIdle()
            assertEquals("-1.00", model.state.value.balance)
        }
    }

    @Test fun `people type in lowercase`() = check { model ->
        model.onQuery("tea"); advanceUntilIdle()
        assertEquals(listOf("Tea"), model.state.value.rows.map { it.title })
        assertEquals("the search doesn't change the balance", 3, model.state.value.balance.filter { it.isDigit() }.length)
    }

    @Test fun `the search survives the process`() = check { model ->
        model.onQuery("Tea"); advanceUntilIdle()
        val next = PocketViewModel(api, saved); advanceUntilIdle()
        assertEquals("Tea" to 1, next.state.value.run { query to rows.size })
    }
}
