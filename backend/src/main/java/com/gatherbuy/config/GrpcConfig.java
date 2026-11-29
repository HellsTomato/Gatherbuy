package com.gatherbuy.config;

import com.gatherbuy.grpc.interceptor.AuthenticationInterceptor;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.interceptor.GrpcGlobalServerInterceptor;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class GrpcConfig {

    @GrpcGlobalServerInterceptor
    AuthenticationInterceptor authenticationInterceptor(AuthenticationInterceptor interceptor) {
        return interceptor;
    }
}
