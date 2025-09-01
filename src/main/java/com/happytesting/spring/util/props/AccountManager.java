package com.happytesting.spring.util.props;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "happytesting.data.source")
public class AccountManager {

    private String defaultId;
    private String prefix;
}
