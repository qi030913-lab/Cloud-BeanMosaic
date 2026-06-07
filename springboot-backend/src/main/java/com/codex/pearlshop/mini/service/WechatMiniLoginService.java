package com.codex.pearlshop.mini.service;

import com.codex.pearlshop.common.exception.BusinessException;
import com.codex.pearlshop.config.WechatMiniProperties;
import com.codex.pearlshop.mini.auth.MiniAuthTokenService;
import com.codex.pearlshop.mini.model.MiniModels;
import com.codex.pearlshop.persistence.entity.UserEntity;
import com.codex.pearlshop.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

@Service
public class WechatMiniLoginService {

    private static final String CODE_2_SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session";

    private final WechatMiniProperties wechatMiniProperties;
    private final UserMapper userMapper;
    private final MiniAuthTokenService miniAuthTokenService;
    private final RestClient restClient;

    public WechatMiniLoginService(WechatMiniProperties wechatMiniProperties,
                                  UserMapper userMapper,
                                  MiniAuthTokenService miniAuthTokenService) {
        this.wechatMiniProperties = wechatMiniProperties;
        this.userMapper = userMapper;
        this.miniAuthTokenService = miniAuthTokenService;
        this.restClient = RestClient.builder().build();
    }

    public MiniModels.LoginVO login(String code) {
        if (!StringUtils.hasText(wechatMiniProperties.getAppId()) || !StringUtils.hasText(wechatMiniProperties.getAppSecret())) {
            throw new BusinessException(500, "请先配置微信小程序 AppID 和 AppSecret");
        }

        Code2SessionResponse response = restClient.get()
                .uri(CODE_2_SESSION_URL + "?appid={appid}&secret={secret}&js_code={code}&grant_type=authorization_code",
                        wechatMiniProperties.getAppId(),
                        wechatMiniProperties.getAppSecret(),
                        code)
                .retrieve()
                .body(Code2SessionResponse.class);

        if (response == null || !StringUtils.hasText(response.openid())) {
            throw new BusinessException(500, "微信登录失败");
        }
        if (response.errcode() != null && response.errcode() != 0) {
            throw new BusinessException(500, "微信登录失败: " + response.errmsg());
        }

        UserEntity user = userMapper.findByOpenId(response.openid());
        if (user == null) {
            user = new UserEntity();
            user.setOpenid(response.openid());
            user.setUnionId(response.unionid());
            user.setNickname(buildDefaultNickname(response.openid()));
            user.setPhone("");
            user.setCity("");
            user.setOrderCount(0);
            user.setLevel("STANDARD");
            userMapper.insert(user);
        } else {
            user.setUnionId(response.unionid());
            if (!StringUtils.hasText(user.getNickname())) {
                user.setNickname(buildDefaultNickname(response.openid()));
            }
            userMapper.updateLoginProfile(user);
        }

        String token = miniAuthTokenService.generateToken(user.getId(), user.getOpenid());
        return new MiniModels.LoginVO(user.getId(), user.getOpenid(), token, user.getNickname());
    }

    private String buildDefaultNickname(String openId) {
        int suffixLength = Math.min(6, openId.length());
        return "微信用户" + openId.substring(openId.length() - suffixLength);
    }

    private record Code2SessionResponse(
            String openid,
            String session_key,
            String unionid,
            Integer errcode,
            String errmsg
    ) {
    }
}
