package org.togetherly.application.port.inbound.message

import org.togetherly.application.dto.message.MarkDeliveredCommand

/**
 * Inbound port for marking a message as delivered to a recipient.
 */
interface MarkMessageDeliveredUseCase {

    /**
     * Marks a message as delivered and publishes a delivery event.
     *
     * @param command the delivery details including message ID and recipient user ID
     * @throws org.togetherly.domain.exception.DomainException.MessageNotFoundException if the message does not exist
     */
    suspend fun execute(command: MarkDeliveredCommand)
}
