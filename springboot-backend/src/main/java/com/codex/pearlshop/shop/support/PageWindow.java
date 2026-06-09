package com.codex.pearlshop.shop.support;

public record PageWindow(
        int pageNum,
        int pageSize,
        int offset
) {

    public static PageWindow of(int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.max(pageSize, 1);
        return new PageWindow(safePageNum, safePageSize, (safePageNum - 1) * safePageSize);
    }
}
