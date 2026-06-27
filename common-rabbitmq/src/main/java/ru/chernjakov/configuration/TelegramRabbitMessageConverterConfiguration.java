package ru.chernjakov.configuration;

import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;

/**
 * Shared Rabbit converter for {@code Update} and {@code SendMessage}.
 * Registered via AutoConfiguration so dispatcher and node always use the same bean.
 */
@AutoConfiguration
public class TelegramRabbitMessageConverterConfiguration {

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new TelegramRabbitMessageConverter();
    }
}
