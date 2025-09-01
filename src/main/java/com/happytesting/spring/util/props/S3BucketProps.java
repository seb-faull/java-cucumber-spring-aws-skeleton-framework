package com.happytesting.spring.util.props;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Setter
@Getter
@Component
@ConfigurationProperties(prefix = "happytesting.s3.bucket")
public class S3BucketProps {

    private String fileService;
}
