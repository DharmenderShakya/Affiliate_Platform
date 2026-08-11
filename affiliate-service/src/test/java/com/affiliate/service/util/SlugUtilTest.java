package com.affiliate.service.util;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SlugUtilTest {

    @Test
    void toSlug_lowercasesAndHyphenatesSpaces() {
        assertThat(SlugUtil.toSlug("Home & Garden")).isEqualTo("home-garden");
    }

    @Test
    void toSlug_stripsDiacritics() {
        assertThat(SlugUtil.toSlug("Café Déjà Vu")).isEqualTo("cafe-deja-vu");
    }

    @Test
    void toSlug_collapsesRepeatedSeparators() {
        assertThat(SlugUtil.toSlug("Men's   Shoes!!")).isEqualTo("men-s-shoes");
    }

    @Test
    void toSlug_trimsLeadingAndTrailingHyphens() {
        assertThat(SlugUtil.toSlug("  -Electronics-  ")).isEqualTo("electronics");
    }

    @Test
    void toSlug_returnsEmptyString_whenInputIsNull() {
        assertThat(SlugUtil.toSlug(null)).isEmpty();
    }
}
