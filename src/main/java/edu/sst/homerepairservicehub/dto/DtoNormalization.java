package edu.sst.homerepairservicehub.dto;

import java.util.ArrayList;
import java.util.List;

final class DtoNormalization {

    private DtoNormalization() {
    }

    static String trimIfNotNull(String value) {
        return value == null ? null : value.trim();
    }

    static List<String> trimTagsIfNotNull(List<String> tags) {
        if (tags == null) {
            return null;
        }
        List<String> trimmed = new ArrayList<>(tags.size());
        for (String tag : tags) {
            trimmed.add(tag == null ? null : tag.trim());
        }
        return trimmed;
    }
}
