package org.togetherly.domain.model.user

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

class UserIdTest {

    @Test
    fun `generate produces a valid UserId with a non-null UUID`() {
        val userId = UserId.generate()

        assertNotNull(userId.value)
    }

    @Test
    fun `generate produces unique IDs on successive calls`() {
        val id1 = UserId.generate()
        val id2 = UserId.generate()

        assertNotEquals(id1, id2)
    }

    @Test
    fun `from parses a valid UUID string`() {
        val uuid = UUID.randomUUID()
        val userId = UserId.from(uuid.toString())

        assertEquals(uuid, userId.value)
    }

    @Test
    fun `from throws IllegalArgumentException on invalid string`() {
        assertFailsWith<IllegalArgumentException> {
            UserId.from("not-a-valid-uuid")
        }
    }

    @Test
    fun `from throws IllegalArgumentException on empty string`() {
        assertFailsWith<IllegalArgumentException> {
            UserId.from("")
        }
    }
}
