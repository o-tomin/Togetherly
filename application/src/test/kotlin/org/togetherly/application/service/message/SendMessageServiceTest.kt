package org.togetherly.application.service.message

import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.togetherly.application.dto.message.SendMessageCommand
import org.togetherly.application.port.outbound.EventPublisherPort
import org.togetherly.domain.event.DomainEvent
import org.togetherly.domain.event.MessageSentEvent
import org.togetherly.domain.exception.DomainException
import org.togetherly.domain.model.chat.Chat
import org.togetherly.domain.model.chat.ChatId
import org.togetherly.domain.model.chat.ChatMember
import org.togetherly.domain.model.chat.ChatType
import org.togetherly.domain.model.chat.MemberRole
import org.togetherly.domain.model.message.Message
import org.togetherly.domain.model.message.MessageContent
import org.togetherly.domain.model.message.MessageStatus
import org.togetherly.domain.model.user.UserId
import org.togetherly.domain.port.outbound.ChatRepository
import org.togetherly.domain.port.outbound.MessageRepository
import org.togetherly.domain.service.MessageDomainService
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class SendMessageServiceTest {

    private val messageRepository: MessageRepository = mockk()
    private val chatRepository: ChatRepository = mockk()
    private val messageDomainService: MessageDomainService = mockk()
    private val eventPublisher: EventPublisherPort = mockk(relaxed = true)
    private val service = SendMessageService(messageRepository, chatRepository, messageDomainService, eventPublisher)

    private fun createChat(chatId: ChatId, memberIds: List<UserId>): Chat {
        val now = Instant.now()
        val members = memberIds.mapIndexed { index, userId ->
            ChatMember(userId, chatId, if (index == 0) MemberRole.OWNER else MemberRole.MEMBER, now)
        }
        return Chat(
            id = chatId,
            type = ChatType.GROUP,
            name = "Test Chat",
            avatarUrl = null,
            members = members,
            createdBy = memberIds.first(),
            createdAt = now
        )
    }

    @Test
    fun `should send text message and publish MessageSentEvent`() = runTest {
        // given
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val chat = createChat(chatId, listOf(senderId))

        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = senderId.value.toString(),
            textBody = "Hello, world!",
            mediaUrl = null,
            mediaType = null,
            fileName = null,
            fileSizeBytes = null,
            caption = null
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { messageDomainService.validateContent(any()) } returns true

        val messageSlot = slot<Message>()
        coEvery { messageRepository.save(capture(messageSlot)) } answers { messageSlot.captured }

        val eventSlot = slot<DomainEvent>()
        coEvery { eventPublisher.publish(capture(eventSlot)) } returns Unit

        // when
        val result = service.execute(command)

        // then
        assertEquals(chatId.value.toString(), result.chatId)
        assertEquals(senderId.value.toString(), result.senderId)
        assertEquals("TEXT", result.contentType)
        assertEquals("Hello, world!", result.textBody)
        assertNull(result.mediaType)
        assertNull(result.mediaUrl)
        assertEquals(MessageStatus.SENT, result.status)
        assertNull(result.deliveredAt)
        assertEquals(0, result.readByCount)

        val event = eventSlot.captured
        assertIs<MessageSentEvent>(event)
        assertEquals(chatId, event.chatId)
        assertEquals(senderId, event.senderId)

        coVerify { messageRepository.save(any()) }
        coVerify { eventPublisher.publish(any()) }
    }

    @Test
    fun `should send media message and return correct result`() = runTest {
        // given
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val chat = createChat(chatId, listOf(senderId))

        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = senderId.value.toString(),
            textBody = null,
            mediaUrl = "https://cdn.example.com/photo.jpg",
            mediaType = "IMAGE",
            fileName = "photo.jpg",
            fileSizeBytes = 1024L,
            caption = "A nice photo"
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { messageDomainService.validateContent(any()) } returns true

        val messageSlot = slot<Message>()
        coEvery { messageRepository.save(capture(messageSlot)) } answers { messageSlot.captured }
        coEvery { eventPublisher.publish(any()) } returns Unit

        // when
        val result = service.execute(command)

        // then
        assertEquals("MEDIA", result.contentType)
        assertNull(result.textBody)
        assertEquals("IMAGE", result.mediaType)
        assertEquals("https://cdn.example.com/photo.jpg", result.mediaUrl)
        assertEquals("photo.jpg", result.fileName)
        assertEquals("A nice photo", result.caption)
        assertEquals(MessageStatus.SENT, result.status)
    }

    @Test
    fun `should throw ChatNotFoundException when chat does not exist`() = runTest {
        // given
        val chatId = ChatId.generate()
        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = UserId.generate().value.toString(),
            textBody = "Hello",
            mediaUrl = null,
            mediaType = null,
            fileName = null,
            fileSizeBytes = null,
            caption = null
        )

        coEvery { chatRepository.findById(chatId) } returns null

        // when / then
        assertFailsWith<DomainException.ChatNotFoundException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { messageRepository.save(any()) }
    }

    @Test
    fun `should throw NotChatMemberException when sender is not a member`() = runTest {
        // given
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val otherId = UserId.generate()
        val chat = createChat(chatId, listOf(otherId))

        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = senderId.value.toString(),
            textBody = "Hello",
            mediaUrl = null,
            mediaType = null,
            fileName = null,
            fileSizeBytes = null,
            caption = null
        )

        coEvery { chatRepository.findById(chatId) } returns chat

        // when / then
        assertFailsWith<DomainException.NotChatMemberException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { messageRepository.save(any()) }
    }

    @Test
    fun `should throw InvalidMessageContentException when content fails validation`() = runTest {
        // given
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val chat = createChat(chatId, listOf(senderId))

        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = senderId.value.toString(),
            textBody = "Some text",
            mediaUrl = null,
            mediaType = null,
            fileName = null,
            fileSizeBytes = null,
            caption = null
        )

        coEvery { chatRepository.findById(chatId) } returns chat
        coEvery { messageDomainService.validateContent(any()) } returns false

        // when / then
        assertFailsWith<DomainException.InvalidMessageContentException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { messageRepository.save(any()) }
    }

    @Test
    fun `should throw InvalidMessageContentException when neither text nor media provided`() = runTest {
        // given
        val chatId = ChatId.generate()
        val senderId = UserId.generate()
        val chat = createChat(chatId, listOf(senderId))

        val command = SendMessageCommand(
            chatId = chatId.value.toString(),
            senderId = senderId.value.toString(),
            textBody = null,
            mediaUrl = null,
            mediaType = null,
            fileName = null,
            fileSizeBytes = null,
            caption = null
        )

        coEvery { chatRepository.findById(chatId) } returns chat

        // when / then
        assertFailsWith<DomainException.InvalidMessageContentException> {
            service.execute(command)
        }

        coVerify(exactly = 0) { messageRepository.save(any()) }
    }
}
