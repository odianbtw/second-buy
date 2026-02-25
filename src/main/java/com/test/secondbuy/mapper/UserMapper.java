package com.test.secondbuy.mapper;

import com.test.secondbuy.dto.CreateUserAccountRequestV1;
import com.test.secondbuy.dto.GetUserMeResponseV1;
import com.test.secondbuy.dto.LoginRequestV1;
import com.test.secondbuy.entity.UserAccount;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserAccount toUserAccountFromCreateUserAccountRequestV1(CreateUserAccountRequestV1 createUserAccountRequestV1);
    UserAccount toUserAccountFromLoginRequestV1(LoginRequestV1 loginRequestV1);
    @Mapping(target = "status", source = "userStatus")
    GetUserMeResponseV1 toGetUserMeResponseV1(UserAccount userAccount);
    default UserAccount githubOAuthToUserAccount(OAuth2User oAuth2User) {
        return UserAccount.builder()
                .email(oAuth2User.getAttribute("email"))
                .username(oAuth2User.getAttribute("login"))
                .avatarUrl(oAuth2User.getAttribute("avatar_url"))
                .build();
    }

    default OffsetDateTime toOffsetDateTime(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }
}
