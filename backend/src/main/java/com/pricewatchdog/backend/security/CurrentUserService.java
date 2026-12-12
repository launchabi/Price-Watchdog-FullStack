package com.pricewatchdog.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {

    @Value("${app.dev-user-id}")
    private Long userId;

    public Long getCurrentUserId(){
        return userId;
    }
}
