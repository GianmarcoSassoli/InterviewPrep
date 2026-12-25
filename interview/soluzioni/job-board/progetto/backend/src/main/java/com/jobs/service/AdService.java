package com.jobs.service;

import com.jobs.dto.AdView;
import com.jobs.dto.AdsPage;
import com.jobs.dto.NewAd;
import com.jobs.error.NotFoundException;
import com.jobs.model.JobAd;
import com.jobs.repository.JobAdRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AdService {

    private static final int PAGE_SIZE = 5;
    private static final Sort NEWEST_FIRST = Sort.by("publishedOn", "id").descending();

    private final JobAdRepository ads;

    AdService(JobAdRepository ads) {
        this.ads = ads;
    }

    /** The open ads with the text in the title that can pay at least the given salary. */
    public AdsPage search(String text, int salary, int page) {
        if (page < 1) {
            throw new IllegalArgumentException("The first page is number 1");
        }
        Page<JobAd> found = ads.findByClosedFalseAndTitleContainingIgnoreCaseAndMaxSalaryGreaterThanEqual(
                text.strip(), salary, PageRequest.of(page - 1, PAGE_SIZE, NEWEST_FIRST));
        return new AdsPage(found.map(this::view).getContent(), page, found.getTotalPages());
    }

    /** Words of the open ads that start like the text. */
    public List<String> suggest(String text) {
        WordTree words = new WordTree();
        for (JobAd ad : ads.findByClosedFalse()) {
            for (String word : ad.getTitle().split(" ")) {
                words.add(word);
            }
        }
        return words.startingWith(text.strip());
    }

    @Transactional
    public AdView publish(NewAd request) {
        if (request.minSalary() > request.maxSalary()) {
            throw new IllegalArgumentException("The highest salary is less than the lowest");
        }
        return view(ads.save(new JobAd(
                request.title().strip(),
                request.company().strip(),
                request.minSalary(),
                request.maxSalary(),
                LocalDate.now())));
    }

    public JobAd find(long adId) {
        return ads.findById(adId).orElseThrow(() -> new NotFoundException("Ad", adId));
    }

    private AdView view(JobAd ad) {
        return new AdView(
                ad.getId(),
                ad.getTitle(),
                ad.getCompany(),
                ad.getMinSalary(),
                ad.getMaxSalary(),
                ad.getPublishedOn());
    }
}
