package com.gabriaum.ratelimiter.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gabriaum.ratelimiter.RateLimit;
import io.quarkus.redis.datasource.RedisDataSource;
import io.quarkus.redis.datasource.value.SetArgs;
import io.quarkus.redis.datasource.value.ValueCommands;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@ApplicationScoped
public class RateLimitService {
    @Inject
    ObjectMapper mapper;

    private final ValueCommands<String, String> countCommands;

    @ConfigProperty(name = "rate_limiter.amount")
    Integer rateLimitAmount;

    @ConfigProperty(name = "rate_limiter.limit_duration")
    Integer rateLimitDuration;

    public RateLimitService(RedisDataSource dataSource) {
        countCommands = dataSource.value(String.class);
    }

    public RateLimit getRateLimit(String userId) {
        String key = "rate_limit:" + userId;
        String json = countCommands.get(key);

        try {
            return json != null ? mapper.readValue(json, RateLimit.class) : null;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public Boolean isAllowed(String userId) {
        String key = "rate_limit:" + userId;
        RateLimit count = getRateLimit(userId);

        try {
            if (count == null) {
                RateLimit rateLimit = new RateLimit(userId, rateLimitAmount, rateLimitAmount - 1);

                countCommands.setex(
                        key,
                        rateLimitDuration,
                        mapper.writeValueAsString(rateLimit)
                );

                return true;
            }

            if (count.getRemaining() > 0) {
                count.setRemaining(count.getRemaining() - 1);

                countCommands.set(
                        key,
                        mapper.writeValueAsString(count),
                        new SetArgs().keepttl()
                );

                return true;
            }

            return false;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}