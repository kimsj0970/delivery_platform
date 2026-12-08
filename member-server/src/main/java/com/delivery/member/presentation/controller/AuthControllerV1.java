package com.delivery.member.presentation.controller;

import com.delivery.member.application.service.AuthServiceV1;
import com.delivery.member.presentation.dto.request.LoginRequestV1;
import com.delivery.member.presentation.dto.request.ReissueTokenRequestV1;
import com.delivery.member.presentation.dto.request.SignupRequestV1;
import com.delivery.member.presentation.dto.response.SignupResponseV1;
import com.delivery.member.presentation.dto.response.TokenResponseV1;
import jakarta.validation.Valid;
import lib.entity.BaseStatus;
import lib.web.response.BaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/members")
@RequiredArgsConstructor
public class AuthControllerV1 {

    private final AuthServiceV1 authService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public BaseResponse<SignupResponseV1> signup(@Valid @RequestBody SignupRequestV1 request) {
        return BaseResponse.ok(
                SignupResponseV1.from(authService.signup(request.toCommand())),
                BaseStatus.CREATED
        );
    }

    @PostMapping("/login")
    public BaseResponse<TokenResponseV1> login(@Valid @RequestBody LoginRequestV1 request) {
        return BaseResponse.ok(
                TokenResponseV1.from(authService.login(request.toCommand())),
                BaseStatus.OK
        );
    }

    @PostMapping("/reissue-token")
    public BaseResponse<TokenResponseV1> reissueToken(@Valid @RequestBody ReissueTokenRequestV1 request) {
        return BaseResponse.ok(
                TokenResponseV1.from(authService.reissue(request.refreshToken())),
                BaseStatus.OK
        );
    }
}
