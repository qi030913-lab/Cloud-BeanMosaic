package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.config.WechatMiniProperties;
import com.codex.pearlshop.mini.auth.MiniAuthTokenService;
import com.codex.pearlshop.mini.model.MiniAuthModels;
import com.codex.pearlshop.persistence.entity.UserEntity;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class WechatMiniLoginService {

    private static final String CODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final WechatMiniProperties wechatMiniProperties;
    private final UserMapper userMapper;
    private final MiniAuthTokenService miniAuthTokenService;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    public WechatMiniLoginService(WechatMiniProperties wechatMiniProperties,
                                  UserMapper userMapper,
                                  MiniAuthTokenService miniAuthTokenService,
                                  ObjectMapper objectMapper) {
        this.wechatMiniProperties = wechatMiniProperties;
        this.userMapper = userMapper;
        this.miniAuthTokenService = miniAuthTokenService;
        this.objectMapper = objectMapper;
        this.restClient = RestClient.builder().build();
    }

    public MiniAuthModels.LoginVO login(String code) {
        if (!StringUtils.hasText(wechatMiniProperties.getAppId()) || !StringUtils.hasText(wechatMiniProperties.getAppSecret())) {
            throw new BusinessException(500, "请先配置微信小程序 AppID 和 AppSecret");
        }

        String responseBody;
        try {
            responseBody = restClient.get()
                    .uri(CODE_2_SESSION_URL + "?appid={appid}&secret={secret}&js_code={code}&grant_type=authorization_code",
                            wechatMiniProperties.getAppId(),
                            wechatMiniProperties.getAppSecret(),
                            code)
                    .retrieve()
                    .body(String.class);
        } catch (RestClientException exception) {
            throw new BusinessException(500, "微信登录请求失败");
        }

        if (!StringUtils.hasText(responseBody)) {
            throw new BusinessException(500, "微信登录失败");
        }

        JsonNode response = parseResponse(responseBody);
        int errcode = response.path("errcode").asInt(0);
        if (errcode != 0) {
            String errmsg = response.path("errmsg").asText("unknown error");
            throw new BusinessException(500, "微信登录失败: " + errmsg);
        }

        String openId = textOrNull(response, "openid");
        if (!StringUtils.hasText(openId)) {
            throw new BusinessException(500, "微信登录失败");
        }

        String unionId = textOrNull(response, "unionid");
        UserEntity user = userMapper.findByOpenId(openId);
        if (user == null) {
            user = new UserEntity();
            user.setOpenid(openId);
            user.setUnionId(unionId);
            user.setNickname(buildDefaultNickname(openId));
            user.setPhone("");
            user.setCity("");
            user.setOrderCount(0);
            user.setLevel("STANDARD");
            userMapper.insert(user);
        } else {
            user.setUnionId(unionId);
            if (!StringUtils.hasText(user.getNickname())) {
                user.setNickname(buildDefaultNickname(openId));
            }
            userMapper.updateLoginProfile(user);
        }

        String token = miniAuthTokenService.generateToken(user.getId(), user.getOpenid());
        return new MiniAuthModels.LoginVO(user.getId(), user.getOpenid(), token, user.getNickname());
    }

    private JsonNode parseResponse(String responseBody) {
        try {
            return objectMapper.readTree(responseBody);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(500, "微信登录响应解析失败");
        }
    }

    private String textOrNull(JsonNode node, String fieldName) {
        String value = node.path(fieldName).asText("");
        return StringUtils.hasText(value) ? value : null;
    }

    private String buildDefaultNickname(String openId) {
        int suffixLength = Math.min(6, openId.length());
        return "微信用户" + openId.substring(openId.length() - suffixLength);
    }
}
