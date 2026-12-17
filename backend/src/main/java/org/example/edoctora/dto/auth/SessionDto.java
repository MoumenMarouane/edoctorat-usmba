package org.example.edoctora.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SessionDto {
    private String access;
    private String refresh;
}
