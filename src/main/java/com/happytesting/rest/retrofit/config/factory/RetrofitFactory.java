package com.happytesting.rest.retrofit.config.factory;

import java.lang.annotation.Annotation;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.qameta.allure.okhttp3.AllureOkHttp3;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Headers;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.ResponseBody;
import okhttp3.logging.HttpLoggingInterceptor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import retrofit2.Converter;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;
import retrofit2.converter.scalars.ScalarsConverterFactory;
import retrofit2.internal.EverythingIsNonNull;

@Slf4j
@AllArgsConstructor
public abstract class RetrofitFactory {

    private final ObjectMapper objectMapper;

    private static final int DEFAULT_TIMEOUT = 30;

    protected class Builder {

        private final Map<String, String> headers;

        private final String url;

        private OkHttpClient client;

        private int timeout;

        private JacksonConverterFactory jacksonConverterFactory = JacksonConverterFactory.create(objectMapper);

        public Builder(final String url) {
            this.url = url;
            headers = new HashMap<>();
            client = new OkHttpClient().newBuilder().build();
        }

        public Builder headers(final Map<String, String> headers) {
            this.headers.putAll(headers);
            return this;
        }

        public Builder timeout(int timeout) {
            this.timeout = timeout;
            return this;
        }

        public Builder addInterceptor(Interceptor interceptor) {
            client = client.newBuilder()
                    .addInterceptor(interceptor)
                    .build();
            return this;
        }

        public Builder withSessionBearer() {
            this.client = this.client.newBuilder()
                    .addInterceptor(BearerInterceptor.create())
                    .build();
            return this;
        }

        public Builder defaultJsonApplication() {
            this.headers.put(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
            this.headers.put(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE);
            return this;
        }

        public Builder jacksonMapper(ObjectMapper objectMapper) {
            this.jacksonConverterFactory = JacksonConverterFactory.create(objectMapper);
            return this;
        }

        public Retrofit build() {
            timeout = timeout > 0
                    ? timeout
                    : DEFAULT_TIMEOUT;

            var logInterceptor = new HttpLoggingInterceptor(log::info)
                    .setLevel(HttpLoggingInterceptor.Level.BODY);

            client = client.newBuilder()
                    .addInterceptor(chain -> chain.proceed(
                            chain.request().newBuilder()
                                    .headers(chain.request().headers().newBuilder().addAll(Headers.of(headers)).build())
                                    .build()
                    ))
                    .addInterceptor(logInterceptor)
                    .addInterceptor(new AllureOkHttp3())
                    .readTimeout(timeout, TimeUnit.SECONDS)
                    .writeTimeout(timeout, TimeUnit.SECONDS)
                    .connectTimeout(timeout, TimeUnit.SECONDS)
                    .build();

            return new Retrofit.Builder()
                    .client(client)
                    .baseUrl(url)
                    .addConverterFactory(NullOnEmptyConverterFactory.create())
                    .addConverterFactory(ScalarsConverterFactory.create())
                    .addConverterFactory(jacksonConverterFactory)
                    .build();
        }
    }

    @NoArgsConstructor(access = AccessLevel.PRIVATE)
    private static class NullOnEmptyConverterFactory extends Converter.Factory {

        public static Converter.Factory create() {
            return new NullOnEmptyConverterFactory();
        }

        @Override
        @EverythingIsNonNull
        public Converter<ResponseBody, ?> responseBodyConverter(Type type, Annotation[] annotations, Retrofit retrofit) {
            return body -> (body.contentLength() != 0)
                    ? retrofit.nextResponseBodyConverter(this, type, annotations).convert(body)
                    : null;
        }
    }
}
