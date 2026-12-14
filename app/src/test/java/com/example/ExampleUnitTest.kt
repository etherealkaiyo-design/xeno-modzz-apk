package com.example

import com.example.network.NetworkClient
import com.example.viewmodel.AccountUiModel
import com.example.viewmodel.XenoUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun https_url_validation_works() {
        assertTrue(NetworkClient.isValidHttpsUrl("https://api.xenomodzz.example.com/"))
        assertFalse(NetworkClient.isValidHttpsUrl("http://api.xenomodzz.example.com/"))
    }

    @Test
    fun ui_state_filters_accounts_and_formats_timer() {
        val state = XenoUiState(
            elapsedSeconds = 258,
            searchQuery = "KAIYO",
            accounts = listOf(
                AccountUiModel("8492702874", "KAIYO FF", "IND", avatarIndex = 0),
                AccountUiModel("7548392012", "RDX_ARMY", "ME", avatarIndex = 1)
            )
        )
        assertEquals("04m 18s", state.formattedElapsedTime)
        assertEquals(1, state.filteredAccounts.size)
        assertEquals("8492702874", state.filteredAccounts.first().uid)
    }
}
