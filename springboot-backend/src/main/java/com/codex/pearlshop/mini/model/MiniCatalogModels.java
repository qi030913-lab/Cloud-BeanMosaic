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
            String detailImageUrl,
            String detailContent,
            String price,
            int stock,
            int sales,
            String tag,
            String status
    ) {
    }

    public record ProductDetailVO(
            String id,
            String categoryId,
            String categoryName,
            String name,
            String desc,
            String detailImageUrl,
            String detailContent,
            String price,
            int stock,
            int sales,
            String tag,
            String status
    ) {
    }
}
