package com.pricewatchdog.backend.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserService {


    public Long getCurrentUserId(){
         Authentication token = SecurityContextHolder.getContext().getAuthentication();
         String name = token.getName();

         return Long.valueOf(name);
    }
}
