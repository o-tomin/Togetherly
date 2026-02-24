package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MessageResult
import org.togetherly.application.dto.message.SendMessageCommand

/**
 * Inbound port for sending a message to a chat.
 */
interface SendMessageUseCase {

    /**
     * Sends a new message (text or media) to a chat.
     *
     * @param command the message details including chat ID, sender, and content
     * @return the sent message's details
     * @throws org.togetherly.domain.exception.DomainException.ChatNotFoundException if the chat does not exist
     * @throws org.togetherly.domain.exception.DomainException.NotChatMemberException if the sender is not a chat member
     * @throws org.togetherly.domain.exception.DomainException.InvalidMessageContentException if the content is invalid
     */
    suspend fun execute(command: SendMessageCommand): MessageResult
}
