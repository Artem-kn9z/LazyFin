package ru.chernjakov.configuration;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.support.converter.MessageConversionException;
import org.springframework.amqp.support.converter.MessageConverter;

/**
 * JSON converter for Telegram DTOs using Jackson 2 ({@code com.fasterxml.jackson}),
 * same stack as telegrambots-meta {@code PartialBotApiMethod. OBJECT_MAPPER}.
 * Spring AMQP 4 {@code JacksonJsonMessageConverter} uses Jackson 3 and cannot deserialize {@code Update}.
 */
public class TelegramRabbitMessageConverter implements MessageConverter {

    public static final String TYPE_ID_HEADER = "__TypeId__";

    private final ObjectMapper objectMapper;

    public TelegramRabbitMessageConverter() {
        objectMapper = new ObjectMapper()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        objectMapper.findAndRegisterModules();
    }

    @Override
    public Message toMessage(Object object, MessageProperties messageProperties) throws MessageConversionException {
        if (object == null) {
            return new Message(new byte[0], messageProperties);
        }
        try {
            byte[] bytes = objectMapper.writeValueAsBytes(object);
            messageProperties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
            messageProperties.setContentEncoding("UTF-8");
            messageProperties.getHeaders().put(TYPE_ID_HEADER, object.getClass().getName());
            return new Message(bytes, messageProperties);
        } catch (Exception e) {
            throw new MessageConversionException("Cannot serialize " + object.getClass().getName(), e);
        }
    }

    @Override
    public Object fromMessage(Message message) throws MessageConversionException {
        byte[] body = message.getBody();
        if (body == null || body.length == 0) {
            return null;
        }
        try {
            Object typeId = message.getMessageProperties().getHeaders().get(TYPE_ID_HEADER);
            if (typeId == null) {
                throw new MessageConversionException("Missing header: " + TYPE_ID_HEADER);
            }
            Class<?> targetClass = Class.forName(typeId.toString());
            return objectMapper.readValue(body, targetClass);
        } catch (MessageConversionException e) {
            throw e;
        } catch (Exception e) {
            throw new MessageConversionException("Cannot deserialize Telegram message", e);
        }
    }
}
