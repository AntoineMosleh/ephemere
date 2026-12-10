package fr.ephemere.identity.infrastructure;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.security.jackson.SecurityJacksonModules;
import tools.jackson.databind.json.JsonMapper;

/**
 * Sessions are written to Redis as JSON, not with Java serialization, whose deserialization
 * can run code if anyone manages to write to Redis. Spring Security's Jackson modules
 * accept only the types they know (allow list).
 */
@Configuration(proxyBeanMethods = false)
class SessionSerializationConfiguration {

    /** Spring Session picks up the serializer by this bean name. */
    @Bean
    RedisSerializer<Object> springSessionDefaultRedisSerializer() {
        ClassLoader loader = getClass().getClassLoader();
        return new GenericJacksonJsonRedisSerializer(
                JsonMapper.builder().addModules(SecurityJacksonModules.getModules(loader)).build());
    }
}
