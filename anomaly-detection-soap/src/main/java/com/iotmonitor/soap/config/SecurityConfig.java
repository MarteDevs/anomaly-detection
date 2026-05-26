package com.iotmonitor.soap.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.ws.config.annotation.WsConfigurerAdapter;
import org.springframework.ws.server.EndpointInterceptor;
import org.springframework.ws.soap.security.wss4j2.Wss4jSecurityInterceptor;
import org.springframework.ws.soap.security.wss4j2.callback.SimplePasswordValidationCallbackHandler;

import javax.security.auth.callback.CallbackHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Configuration
public class SecurityConfig extends WsConfigurerAdapter {

    @Value("${ws.security.enabled:false}")
    private boolean securityEnabled;

    @Override
    public void addInterceptors(List<EndpointInterceptor> interceptors) {
        if (!securityEnabled) return;

        Wss4jSecurityInterceptor security = new Wss4jSecurityInterceptor();
        security.setValidationActions("UsernameToken");
        security.setValidationCallbackHandler(securityCallbackHandler());
        interceptors.add(security);
    }

    @Bean
    public CallbackHandler securityCallbackHandler() {
        SimplePasswordValidationCallbackHandler handler =
            new SimplePasswordValidationCallbackHandler();
        Map<String, String> users = new HashMap<>();
        users.put("SENSOR-MIRAFLORES-01", "token-miraflores-2024");
        users.put("SENSOR-SURCO-01", "token-surco-2024");
        users.put("SENSOR-CALLAO-01", "token-callao-2024");
        users.put("SENSOR-BARRANCO-01", "token-barranco-2024");
        users.put("frontend-vue", "token-frontend-2024");
        handler.setUsersMap(users);
        return handler;
    }
}
