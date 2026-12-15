package com.pricewatchdog.backend.exception;

import lombok.Getter;

// Thrown by SafeHttpFetcher when a site answers with a status other than 200 or a redirect.
// Carrying the status lets callers react to it (SerpApi: 401 = bad key, 429 = out of searches).
@Getter
public class HttpStatusException extends RuntimeException {

    private final int status;

    public HttpStatusException(int status, String host) {
        super("Unexpected HTTP status " + status + " from " + host);
        this.status = status;
    }
}
