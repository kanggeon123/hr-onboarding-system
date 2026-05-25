package com.beaconfire.hiring.dto;

import java.time.LocalDateTime;

public record ApplicationDocumentResponse(
        String id,
        String title,
        String path,
        Boolean required,
        String hrComment,
        LocalDateTime createdAt
) {}
