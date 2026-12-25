package com.repairs.service;

import com.repairs.model.Job;
import com.repairs.model.JobStatus;
import com.repairs.repository.JobRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class QueueService {

    /** The most urgent first. With the same urgency, first come, first served. */
    private static final Comparator<Job> ORDER =
            Comparator.comparing(Job::getUrgency).thenComparing(Job::getId);

    private final JobRepository jobs;

    public QueueService(JobRepository jobs) {
        this.jobs = jobs;
    }

    /** The devices to repair, in the order in which they should be repaired. */
    public List<Job> waiting() {
        return jobs.findByStatusOrderByIdAsc(JobStatus.WAITING).stream().sorted(ORDER).toList();
    }
}
