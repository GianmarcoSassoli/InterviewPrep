package com.jobs;

import static org.assertj.core.api.Assertions.assertThat;

import com.jobs.dto.AdView;
import com.jobs.dto.AdsPage;
import com.jobs.dto.NewAd;
import org.junit.jupiter.api.Test;

class AdServiceTest extends JobsTest {

    @Test
    void theFirstPageHasTheNewestAds() {
        ad("Cook", 3);
        ad("Nurse", 0);

        AdsPage page = ads.search("", 0, 1);

        assertThat(page.ads()).extracting(AdView::title).containsExactly("Nurse", "Cook");
        assertThat(page.pages()).isEqualTo(1);
    }

    @Test
    void theSecondPageGoesOnFromTheFirst() {
        for (int day = 0; day < 7; day++) {
            ad("Job " + day, day);
        }

        assertThat(ads.search("", 0, 2).ads()).extracting(AdView::title).containsExactly("Job 5", "Job 6");
    }

    @Test
    void theSearchFindsWhoCanPayTheSalary() {
        ads.publish(new NewAd("Nurse", "Villa Serena", 28000, 34000));
        ads.publish(new NewAd("Cook", "Hotel Aurora", 24000, 30000));

        assertThat(ads.search("", 32000, 1).pages()).isEqualTo(1);
        assertThat(ads.search("", 36000, 1).pages()).isZero();
    }

    @Test
    void theSuggestionsAreTheWordsOfTheOpenAds() {
        ad("Java developer", 0);
        applications.close(ad("Janitor", 1).getId());

        assertThat(ads.suggest("ja")).containsExactly("java");
    }
}
