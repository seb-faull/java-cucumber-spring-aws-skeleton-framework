package com.happytesting.rest.retrofit.config.auth.interceptor;

import java.io.IOException;

import com.happytesting.core.HappyTestingTestException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import org.jetbrains.annotations.NotNull;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class AuthSessionInterceptor implements Interceptor {

    public static Interceptor create() {
        return new AuthSessionInterceptor();
    }

    @NotNull
    @Override
    public Response intercept(Chain chain) throws IOException {
        Request request = chain.request();
        Response mainResponse = chain.proceed(request);

        if (request.url().pathSegments().contains("token") && !mainResponse.isSuccessful()) {
            throw new HappyTestingTestException(String.format("Authorization failed with status code [%s] and error message [%s]"
                    , mainResponse.code()
                    , mainResponse.message()));
        }
        return mainResponse;
    }
}
