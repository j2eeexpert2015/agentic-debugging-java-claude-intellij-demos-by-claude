package org.learningfromexperience.shopflow.demo;

/** A reset was requested before the start-up load of the demo data had committed. */
public class DemoDataNotReadyException extends RuntimeException {

    public DemoDataNotReadyException() {
        super("ShopFlow is still initializing its demo data. Wait until GET /api/demo/ready returns READY.");
    }
}
