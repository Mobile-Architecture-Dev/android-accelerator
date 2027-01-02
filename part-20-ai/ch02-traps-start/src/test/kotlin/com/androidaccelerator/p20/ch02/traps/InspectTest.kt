package com.androidaccelerator.p20.ch02.traps

import kotlin.test.Test
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class InspectTest {
    private fun caught(maker: Maker) = assertNotNull(inspect(maker), "This one got through.").also { println("caught: $it") }

    @Test fun the_right_one_passes() = assertNull(inspect(Candidates.right))
    @Test fun catches_the_oldest_first() { caught(Candidates.oldestFirst) }
    @Test fun catches_duplicates() { caught(Candidates.keepsDuplicates) }
    @Test fun catches_the_one_that_does_not_move_up() { caught(Candidates.repeatedStaysDown) }
    @Test fun catches_upper_and_lower_case() { caught(Candidates.upperAndLowerCase) }
    @Test fun catches_one_too_many() { caught(Candidates.oneTooMany) }
    @Test fun catches_spaces() { caught(Candidates.keepsSpaces) }
    @Test fun catches_the_one_that_forgets_when_full() { caught(Candidates.forgetsWhenFull) }
    @Test fun catches_the_list_that_changes_later() { caught(Candidates.givesAwayItsList) }
}
