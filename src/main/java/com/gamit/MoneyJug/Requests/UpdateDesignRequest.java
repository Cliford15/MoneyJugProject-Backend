package com.gamit.MoneyJug.Requests;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateDesignRequest {

    @Size(max = 255, message = "Fix file name must be at most 255 characters")
    @Pattern(regexp = "^[A-Za-z0-9._\\-]+$", message = "Fix file name contains invalid characters")
    private String fix;

    @Size(max = 255, message = "Broken file name must be at most 255 characters")
    @Pattern(regexp = "^[A-Za-z0-9._\\-]+$", message = "Broken file name contains invalid characters")
    private String broken;
}