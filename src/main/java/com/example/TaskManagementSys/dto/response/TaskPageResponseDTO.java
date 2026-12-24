package com.example.TaskManagementSys.dto.response;

import java.util.List;

public record TaskPageResponseDTO(List<TaskResponseDTO> items, String nextCursor) {
}
