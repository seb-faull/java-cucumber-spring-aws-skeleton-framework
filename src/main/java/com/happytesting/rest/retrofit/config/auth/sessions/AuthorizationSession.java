package com.happytesting.rest.retrofit.config.auth.sessions;

import static org.apache.commons.lang3.StringUtils.EMPTY;

import com.happytesting.core.HappyTestingTestException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AuthorizationSession {

    public static final String REMOVE_AUTHORIZATION = "removeAuthorization";

    private static AuthorizationSession INSTANCE;

    public static AuthorizationSession getInstance() {
        if (INSTANCE == null) {INSTANCE = new AuthorizationSession();}
        return INSTANCE;
    }

    private static final ThreadLocal<String> token = new ThreadLocal<>();

    public boolean isLoggedIn() {
        return StringUtils.isNotBlank(token.get());
    }

    public void setToken(String tokenValue) {
        token.set("Bearer " + tokenValue);
    }

    public String getToken() {
        if (isLoggedIn()) {
            return isRemoveAuthPlaceholder() ? EMPTY : token.get();
        }
        throw new HappyTestingTestException("Authorization wasn't performed");
    }

    public boolean isRemoveAuthPlaceholder() {
        return token.get().contains(REMOVE_AUTHORIZATION);
    }
}
