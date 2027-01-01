package com.yapp.geulk.global.auth;

import io.swagger.v3.oas.annotations.Parameter;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.PARAMETER;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Parameter(hidden = true)
@Target(PARAMETER)
@Retention(RUNTIME)
public @interface LoginMember {}
