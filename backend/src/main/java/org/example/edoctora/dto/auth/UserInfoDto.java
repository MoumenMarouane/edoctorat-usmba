package org.example.edoctora.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class UserInfoDto {
    private String nom;
    private String prenom;
    private String email;
    private List<String> groups;
}
