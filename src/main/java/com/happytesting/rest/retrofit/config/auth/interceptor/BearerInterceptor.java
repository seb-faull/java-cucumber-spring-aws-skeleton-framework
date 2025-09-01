package com.happytesting.rest.retrofit.config.auth.interceptor;

import java.io.IOException;

import com.happytesting.rest.retrofit.config.auth.sessions.AuthorizationSession;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;
import org.springframework.http.HttpHeaders;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BearerInterceptor implements Interceptor {

    public static Interceptor create() {
        return new BearerInterceptor();
    }

    @NotNull
    @Override
    public Response intercept(@NotNull Chain chain) throws IOException {
        Request.Builder builder = chain.request().newBuilder()
                .addHeader(HttpHeaders.AUTHORIZATION, AuthorizationSession.getInstance().getToken());
        return chain.proceed(builder.build());
    }
}
