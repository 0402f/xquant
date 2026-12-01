package com.xquant.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "aliyun.oss")
public class OssProperties {

    private String accessKeyId;

    private String accessKeySecret;

    private String bucketName;

    private String endpoint = "oss-cn-hangzhou.aliyuncs.com";

    /** 可选：绑定 CDN/自定义域名后填写，不带协议前缀也可 */
    private String domain;
}
