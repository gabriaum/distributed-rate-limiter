package com.gabriaum.ratelimiter;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RateLimit {
    private String userId;
    private Integer limit;
    private Integer remaining;
}