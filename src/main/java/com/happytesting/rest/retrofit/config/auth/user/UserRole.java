package com.happytesting.rest.retrofit.config.auth.user;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum UserRole {
    OPERATION("operation"),
    ANALYTIC("analytic");

    @Getter
    private final String roleName;
}