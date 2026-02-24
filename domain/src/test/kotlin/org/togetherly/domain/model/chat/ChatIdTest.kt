package org.togetherly.domain.model.chat

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class ChatIdTest {

    @Test
    fun `generate produces a valid ChatId with a non-null UUID`() {
        val chatId = ChatId.generate()

        assertNotNull(chatId.value)
    }

    @Test
    fun `generate produces unique IDs on successive calls`() {
        val id1 = ChatId.generate()
        val id2 = ChatId.generate()

        assertNotEquals(id1, id2)
    }

    @Test
    fun `from parses a valid UUID string`() {
        val uuid = UUID.randomUUID()
        val chatId = ChatId.from(uuid.toString())

        assertEquals(uuid, chatId.value)
    }

    @Test
    fun `from throws IllegalArgumentException on invalid string`() {
        assertFailsWith<IllegalArgumentException> {
            ChatId.from("not-a-valid-uuid")
        }
    }

    @Test
    fun `from throws IllegalArgumentException on empty string`() {
        assertFailsWith<IllegalArgumentException> {
            ChatId.from("")
        }
    }
}
