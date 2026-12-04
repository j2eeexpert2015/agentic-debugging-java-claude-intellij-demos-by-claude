package org.learningfromexperience.shopflow.pricing;

import java.util.Objects;

public final class PriceKey {

    private final String productId;
    private final Region region;

    public PriceKey(String productId, Region region) {
        this.productId = productId;
        this.region = region;
    }

    public String getProductId() {
        return productId;
    }

    public Region getRegion() {
        return region;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof PriceKey that)) {
            return false;
        }
        return productId.equals(that.productId) && region == that.region;
    }

    @Override
    public int hashCode() {
        return Objects.hash(productId, region);
    }

    @Override
    public String toString() {
        return "PriceKey[" + productId + ", " + region + "]";
    }
}
