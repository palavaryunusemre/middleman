package com.middleman.api.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.middleman.business.abstracts.AuthService;
import com.middleman.config.RestApis;
import com.middleman.dto.AuthDto.*;
import com.middleman.utilities.result.DataResult;
import com.middleman.utilities.result.Result;

import jakarta.validation.Valid;

@RestController
@RequestMapping(RestApis.AUTH)
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping(RestApis.REGISTER)
    @ResponseStatus(HttpStatus.CREATED)
    public DataResult<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        return DataResult.success(authService.register(request));
    }

    @PostMapping(RestApis.LOGIN)
    public DataResult<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return DataResult.success(authService.login(request));
    }

    @PostMapping(RestApis.REFRESH)
    public DataResult<TokenResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return DataResult.success(authService.refresh(request));
    }

    @PostMapping(RestApis.LOGOUT)
    public Result logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request);
        return Result.ok();
    }

    @GetMapping(RestApis.ME)
    public DataResult<UserResponse> me(@AuthenticationPrincipal Jwt jwt) {
        return DataResult.success(authService.me(Long.valueOf(jwt.getSubject())));
    }
}
