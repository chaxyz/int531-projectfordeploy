package dev.ssi.two.backend.dtos.auth;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class AzureCallbackRequest {
    @NotBlank()
    private String code;
}