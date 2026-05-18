package com.ai.myaiapp.model;

public record OtaUpdateResponse(
        boolean updateRequired,
        String currentVersion,
        String targetVersion,
        String ecu,
        String riskLevel,
        String recommendation
) {}