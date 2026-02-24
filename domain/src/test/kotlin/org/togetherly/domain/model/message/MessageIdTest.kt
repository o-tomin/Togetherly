package org.togetherly.domain.model.message

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class MessageIdTest {

    @Test
    fun `generate produces a valid MessageId with a non-null UUID`() {
        val messageId = MessageId.generate()

        assertNotNull(messageId.value)
    }

    @Test
    fun `generate produces unique IDs on successive calls`() {
        val id1 = MessageId.generate()
        val id2 = MessageId.generate()

        assertNotEquals(id1, id2)
    }

    @Test
    fun `from parses a valid UUID string`() {
        val uuid = UUID.randomUUID()
        val messageId = MessageId.from(uuid.toString())

        assertEquals(uuid, messageId.value)
    }

    @Test
    fun `from throws IllegalArgumentException on invalid string`() {
        assertFailsWith<IllegalArgumentException> {
            MessageId.from("not-a-valid-uuid")
        }
    }

    @Test
    fun `from throws IllegalArgumentException on empty string`() {
        assertFailsWith<IllegalArgumentException> {
            MessageId.from("")
        }
    }
}
