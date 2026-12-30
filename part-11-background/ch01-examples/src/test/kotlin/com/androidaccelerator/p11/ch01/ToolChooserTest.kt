package com.androidaccelerator.p11.ch01

import org.junit.Assert.assertEquals
import org.junit.Test

class ToolChooserTest {
    @Test fun `search results on one screen need a coroutine`() =
        assertEquals(Tool.COROUTINE, chooseTool(Need(onlyWhileVisible = true)))

    @Test fun `a chat message starts on the server`() =
        assertEquals(Tool.PUSH_MESSAGE, chooseTool(Need(serverKnowsFirst = true)))

    @Test fun `an alarm clock needs an exact alarm`() =
        assertEquals(Tool.EXACT_ALARM, chooseTool(Need(atExactMinute = true)))

    @Test fun `music needs a foreground service`() =
        assertEquals(Tool.FOREGROUND_SERVICE, chooseTool(Need(userNoticesItNonStop = true)))

    @Test fun `a big video that the user sends is a transfer job`() =
        assertEquals(Tool.TRANSFER_JOB, chooseTool(Need(userStartedTransfer = true)))

    @Test fun `everything that can wait goes to WorkManager`() =
        assertEquals(Tool.WORK_MANAGER, chooseTool(Need()))
}
