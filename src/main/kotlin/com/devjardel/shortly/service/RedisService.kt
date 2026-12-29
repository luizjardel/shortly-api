
package com.devjardel.shortly.service

import com.devjardel.shortly.dto.CachedShortUrl
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper
import java.time.Duration

@Service
class RedisService(
    private val redisTemplate: StringRedisTemplate,
    private val objectMapper: ObjectMapper
) {

    fun save(key: String, value: CachedShortUrl, expiration: Duration) {
        val json = objectMapper.writeValueAsString(value)
        redisTemplate.opsForValue().set(key, json, expiration)
    }

    fun find(key: String): CachedShortUrl? {
        val json = redisTemplate.opsForValue().get(key) ?: return null
        return objectMapper.readValue(json, CachedShortUrl::class.java)
    }

    fun delete(key: String) {
        redisTemplate.delete(key)
    }

    fun getExpiration(key: String): Long? {
        return redisTemplate.getExpire(key)
    }
}
