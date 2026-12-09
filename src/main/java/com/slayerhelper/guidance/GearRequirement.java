package com.slayerhelper.guidance;

import java.util.Set;
import lombok.Value;

@Value
public class GearRequirement {
    String label;
    Set<Integer> alternatives;

    public boolean satisfiedBy(Set<Integer> items) {
        return alternatives.stream().anyMatch(items::contains);
    }
}
