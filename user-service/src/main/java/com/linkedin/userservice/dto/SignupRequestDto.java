package com.linkedin.userservice.dto;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.userservice.dto
 * Created by: Ashish Kushwaha on 13-06-2026 18:50
 * File: SignupRequestDto
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class SignupRequestDto {

    @NotBlank(message = "Name cannot be null.")
    private String name;

    @NotBlank(message = "Email cannot be null.")
    @Email(message = "Enter a valid email.")
    private String email;

    @NotBlank(message = "Password cannot be null.")
    @Size(min = 6, max = 20, message = "Password must be between 6 and 20 characters.")
    private String password;
}
