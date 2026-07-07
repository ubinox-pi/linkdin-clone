package com.linkedin.uploaderservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.uploaderservice.service
 * Created by: Ashish Kushwaha on 06-07-2026 20:48
 * File: UploaderServicce
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import org.springframework.web.multipart.MultipartFile;

public interface UploaderService {

    String uploadFile(MultipartFile file);
}
