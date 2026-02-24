package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MarkReadCommand

/**
 * Inbound port for marking a message as read by a recipient.
 */
interface MarkMessageReadUseCase {

    /**
     * Records a read receipt for a message and publishes a read event.
     * If the user has already read the message, this operation is a no-op.
     *
     * @param command the read receipt details including message ID and reader user ID
     * @throws org.togetherly.domain.exception.DomainException.MessageNotFoundException if the message does not exist
     */
    suspend fun execute(command: MarkReadCommand)
}
