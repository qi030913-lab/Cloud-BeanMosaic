package com.codex.pearlshop.mini.model;

public final class MiniCatalogModels {

    private MiniCatalogModels() {
    }

    public record CategoryVO(
            String id,
            String name,
            String desc
    ) {
    }

    public record ProductVO(
            String id,
            String categoryId,
            String categoryName,
            String name,
            String desc,
            String price,
            int stock,
            int sales,
            String tag,
            String status
    ) {
    }
}
