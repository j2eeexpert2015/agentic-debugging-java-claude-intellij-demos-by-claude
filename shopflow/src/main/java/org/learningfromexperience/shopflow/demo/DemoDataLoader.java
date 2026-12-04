package org.learningfromexperience.shopflow.demo;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Loads the demo data at start-up. The web server already accepts requests while this runs, so
 * GET /api/demo/ready tells callers when the data is there.
 */
@Component
public class DemoDataLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataLoader.class);

    private final DemoDataService demoDataService;

    public DemoDataLoader(DemoDataService demoDataService) {
        this.demoDataService = demoDataService;
    }

    @Override
    public void run(ApplicationArguments args) {
        log.info("Initializing demo data: ShopFlow is not ready yet");
        try {
            demoDataService.initialize();
        } catch (RuntimeException e) {
            log.error("Demo data initialization failed: ShopFlow is not ready");
            throw e;
        }
        log.info("Demo data initialization committed: ShopFlow is READY");
    }
}
