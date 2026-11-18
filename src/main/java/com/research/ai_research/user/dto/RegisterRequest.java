package com.research.ai_research.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.io.Serializable;

public record RegisterRequest (
        @NotBlank @Email String
        email,

        @NotBlank @Size(min = 10, max = 22, message = "Password must be at least 10")
        String password,

        @NotBlank
        String fullName)  {

}
