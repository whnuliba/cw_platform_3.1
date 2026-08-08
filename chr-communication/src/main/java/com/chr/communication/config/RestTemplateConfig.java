package com.chr.communication.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/**
 * @author wanghao
 * @date 2021/6/20 18:45
 * VERSION 1.0
 */

@Configuration
public class RestTemplateConfig {
    @Bean
    public RestTemplate restTemplate(ClientHttpRequestFactory factory) {
        return new RestTemplate(factory);
    }

    @Bean
    public ClientHttpRequestFactory simpleClientHttpRequestFactory() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setReadTimeout(1000*60);//单位为ms
        factory.setConnectTimeout(1000*60);//单位为ms
        return factory;
    }
}
/*
private RestTemplate getRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        ExtendMappingJackson2HttpMessageConverter convert
            = new ExtendMappingJackson2HttpMessageConverter();
        convert.setObjectMapper(new ObjectMapper());
        restTemplate.getMessageConverters().add(convert);
        return restTemplate;
    }

    private String post(String url, LinkedMultiValueMap<String, Object> params) {
        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Type", "application/x-www-form-urlencoded");
        HttpEntity<LinkedMultiValueMap<String, Object>> request = new HttpEntity<>(params, headers);
        ResponseEntity<String> result = getRestTemplate().postForEntity(url,
            request, String.class);
        return result.getBody();
    }



--------------------------------------------------------------

public class ExtendMappingJackson2HttpMessageConverter extends MappingJackson2HttpMessageConverter {
    public ExtendMappingJackson2HttpMessageConverter() {
        List<MediaType> mediaTypes = new ArrayList<>();
        mediaTypes.add(MediaType.ALL);
        //List<MediaType> mediaTypes = getSupportedMediaTypes();
        //mediaTypes.add(MediaType.TEXT_HTML);
        setSupportedMediaTypes(mediaTypes);
    }
}
* */