package dev.ssi.two.backend.dtos.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AuthRequest {
    @NotBlank()
    @Size(max = 50, message = "Username must be less than 50 characters")
    @JsonProperty("userName")
    private String username;

    @NotBlank()
    @Size(max = 14, message = "Password must be less than 14 characters")
    private String password;
}
