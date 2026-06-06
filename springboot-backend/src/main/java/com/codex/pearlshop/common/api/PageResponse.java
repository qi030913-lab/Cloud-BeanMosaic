package com.codex.pearlshop.common.api;

import java.util.List;

public record PageResponse<T>(
        long total,
        long pageNum,
        long pageSize,
        List<T> list
) {
}
