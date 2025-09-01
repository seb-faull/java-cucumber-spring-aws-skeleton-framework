package com.happytesting.spring.util.props;

import java.util.Map;

import com.happytesting.rest.retrofit.config.auth.user.UserDetails;
import com.happytesting.rest.retrofit.config.auth.user.UserRole;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "happytesting.rest.sales-force")
public class UserManager {

    private Map<String, UserDetails> users;

    public UserDetails getUser(UserRole userRole) {
        return users.get(userRole.getRoleName());
    }

    public UserDetails getDefaultUser() {
        return this.getUser(UserRole.OPERATION);
    }
}
