package org.learningfromexperience.shopflow.pricing;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

@RestController
public class RegionController {

    @GetMapping("/api/regions")
    public List<RegionView> regions() {
        return Arrays.stream(Region.values())
                .map(r -> new RegionView(r.name(), r.getDisplayName(), r.getSurchargePercent()))
                .toList();
    }

    public record RegionView(String id, String name, BigDecimal surchargePercent) {
    }
}
