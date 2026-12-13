package net.satisfy.hearth_and_timber.core.block;

import net.minecraft.util.StringRepresentable;
import org.jetbrains.annotations.NotNull;

public enum WindowCasingFrame implements StringRepresentable {
    OPEN("open", 0),
    TOP("top", 1),
    BOTTOM("bottom", 2),
    TOP_BOTTOM("top_bottom", 3),
    LEFT("left", 4),
    TOP_LEFT("top_left", 5),
    BOTTOM_LEFT("bottom_left", 6),
    TOP_BOTTOM_LEFT("top_bottom_left", 7),
    RIGHT("right", 8),
    TOP_RIGHT("top_right", 9),
    BOTTOM_RIGHT("bottom_right", 10),
    TOP_BOTTOM_RIGHT("top_bottom_right", 11),
    LEFT_RIGHT("left_right", 12),
    TOP_LEFT_RIGHT("top_left_right", 13),
    BOTTOM_LEFT_RIGHT("bottom_left_right", 14),
    TOP_BOTTOM_LEFT_RIGHT("top_bottom_left_right", 15),
    OPEN_INNER_TL("open_inner_tl", 16),
    BOTTOM_INNER_TL("bottom_inner_tl", 18),
    RIGHT_INNER_TL("right_inner_tl", 24),
    BOTTOM_RIGHT_INNER_TL("bottom_right_inner_tl", 26),
    OPEN_INNER_TR("open_inner_tr", 32),
    BOTTOM_INNER_TR("bottom_inner_tr", 34),
    LEFT_INNER_TR("left_inner_tr", 36),
    BOTTOM_LEFT_INNER_TR("bottom_left_inner_tr", 38),
    OPEN_INNER_TL_TR("open_inner_tl_tr", 48),
    BOTTOM_INNER_TL_TR("bottom_inner_tl_tr", 50),
    OPEN_INNER_BL("open_inner_bl", 64),
    TOP_INNER_BL("top_inner_bl", 65),
    RIGHT_INNER_BL("right_inner_bl", 72),
    TOP_RIGHT_INNER_BL("top_right_inner_bl", 73),
    OPEN_INNER_TL_BL("open_inner_tl_bl", 80),
    RIGHT_INNER_TL_BL("right_inner_tl_bl", 88),
    OPEN_INNER_TR_BL("open_inner_tr_bl", 96),
    OPEN_INNER_TL_TR_BL("open_inner_tl_tr_bl", 112),
    OPEN_INNER_BR("open_inner_br", 128),
    TOP_INNER_BR("top_inner_br", 129),
    LEFT_INNER_BR("left_inner_br", 132),
    TOP_LEFT_INNER_BR("top_left_inner_br", 133),
    OPEN_INNER_TL_BR("open_inner_tl_br", 144),
    OPEN_INNER_TR_BR("open_inner_tr_br", 160),
    LEFT_INNER_TR_BR("left_inner_tr_br", 164),
    OPEN_INNER_TL_TR_BR("open_inner_tl_tr_br", 176),
    OPEN_INNER_BL_BR("open_inner_bl_br", 192),
    TOP_INNER_BL_BR("top_inner_bl_br", 193),
    OPEN_INNER_TL_BL_BR("open_inner_tl_bl_br", 208),
    OPEN_INNER_TR_BL_BR("open_inner_tr_bl_br", 224),
    OPEN_INNER_TL_TR_BL_BR("open_inner_tl_tr_bl_br", 240);

    private static final int MASK_TOP = 1;
    private static final int MASK_BOTTOM = 2;
    private static final int MASK_LEFT = 4;
    private static final int MASK_RIGHT = 8;
    private static final int MASK_INNER_TOP_LEFT = 16;
    private static final int MASK_INNER_TOP_RIGHT = 32;
    private static final int MASK_INNER_BOTTOM_LEFT = 64;
    private static final int MASK_INNER_BOTTOM_RIGHT = 128;
    private static final WindowCasingFrame[] BY_MASK = new WindowCasingFrame[256];

    static {
        for (WindowCasingFrame frame : values()) {
            BY_MASK[frame.mask] = frame;
        }
    }

    private final String name;
    private final int mask;

    WindowCasingFrame(String name, int mask) {
        this.name = name;
        this.mask = mask;
    }

    public static WindowCasingFrame of(boolean top, boolean bottom, boolean left, boolean right, boolean innerTopLeft, boolean innerTopRight, boolean innerBottomLeft, boolean innerBottomRight) {
        int mask = 0;
        if (top) mask |= MASK_TOP;
        if (bottom) mask |= MASK_BOTTOM;
        if (left) mask |= MASK_LEFT;
        if (right) mask |= MASK_RIGHT;
        if (innerTopLeft && !top && !left) mask |= MASK_INNER_TOP_LEFT;
        if (innerTopRight && !top && !right) mask |= MASK_INNER_TOP_RIGHT;
        if (innerBottomLeft && !bottom && !left) mask |= MASK_INNER_BOTTOM_LEFT;
        if (innerBottomRight && !bottom && !right) mask |= MASK_INNER_BOTTOM_RIGHT;
        return BY_MASK[mask];
    }

    public boolean top() {
        return (mask & MASK_TOP) != 0;
    }

    public boolean bottom() {
        return (mask & MASK_BOTTOM) != 0;
    }

    public boolean left() {
        return (mask & MASK_LEFT) != 0;
    }

    public boolean right() {
        return (mask & MASK_RIGHT) != 0;
    }

    public boolean innerTopLeft() {
        return (mask & MASK_INNER_TOP_LEFT) != 0;
    }

    public boolean innerTopRight() {
        return (mask & MASK_INNER_TOP_RIGHT) != 0;
    }

    public boolean innerBottomLeft() {
        return (mask & MASK_INNER_BOTTOM_LEFT) != 0;
    }

    public boolean innerBottomRight() {
        return (mask & MASK_INNER_BOTTOM_RIGHT) != 0;
    }

    public WindowCasingFrame withBottom(boolean bottom) {
        return of(top(), bottom, left(), right(), innerTopLeft(), innerTopRight(), innerBottomLeft(), innerBottomRight());
    }

    @Override
    public @NotNull String getSerializedName() {
        return name;
    }
}
