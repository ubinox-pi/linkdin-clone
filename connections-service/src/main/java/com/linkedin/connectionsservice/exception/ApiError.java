package com.linkedin.connectionsservice.exception;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.connection-servce.exception
 * Created by: Ashish Kushwaha on 13-06-2026 14:14
 * File: ApiError
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ApiError {
    private LocalDateTime timestamp;
    private String message;
    private String error;

    public ApiError(String message, String error) {
        this.timestamp = LocalDateTime.now();
        this.message = message;
        this.error = error;
    }

    public ApiError() {
        this.timestamp = LocalDateTime.now();
    }
}
