package io.github.santiagosantofimio.grimoria.item;

public enum RelicType {
    QUILL("archivist_quill"),
    LENS("lens_of_truth"),
    BOOKMARK("silver_bookmark"),
    INKWELL("bottomless_inkwell");

    private final String itemId;

    RelicType(String itemId) {
        this.itemId = itemId;
    }

    public String itemId() {
        return itemId;
    }
}
