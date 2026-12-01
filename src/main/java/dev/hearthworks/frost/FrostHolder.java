package dev.hearthworks.frost;

/**
 * Implemented at runtime by Create's {@code KineticBlockEntity} through a mixin. Frost is a fraction from 0 (clear)
 * to 1 (frozen solid).
 */
public interface FrostHolder {

    float hearthworks$getFrost();

    void hearthworks$setFrost(float frost);
}
