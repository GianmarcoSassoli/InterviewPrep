package com.repairs.service;

import com.repairs.dto.BoardView;
import com.repairs.dto.JobView;
import com.repairs.dto.NewJob;
import com.repairs.error.ConflictException;
import com.repairs.error.NotFoundException;
import com.repairs.model.Check;
import com.repairs.model.CheckResult;
import com.repairs.model.Job;
import com.repairs.model.JobStatus;
import com.repairs.model.Part;
import com.repairs.repository.JobRepository;
import com.repairs.repository.PartRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class JobService {

    private static final Logger log = LoggerFactory.getLogger(JobService.class);

    private final JobRepository jobs;
    private final PartRepository parts;
    private final QueueService queue;
    private final CheckLists checkLists;
    private final PriceService prices;

    public JobService(
            JobRepository jobs,
            PartRepository parts,
            QueueService queue,
            CheckLists checkLists,
            PriceService prices) {
        this.jobs = jobs;
        this.parts = parts;
        this.queue = queue;
        this.checkLists = checkLists;
        this.prices = prices;
    }

    public BoardView board() {
        return new BoardView(
                views(queue.waiting()),
                views(jobs.findByStatusOrderByIdAsc(JobStatus.REPAIRING)),
                views(jobs.findByStatusOrderByIdAsc(JobStatus.CHECKING)),
                views(jobs.findByStatusOrderByIdAsc(JobStatus.READY)));
    }

    /** A device enters the queue and its spare parts are put aside. */
    public JobView receive(NewJob request) {
        Part part = parts.findById(request.partId())
                .orElseThrow(() -> new NotFoundException("Part", request.partId()));
        part.take(request.quantity());

        Job job = jobs.save(new Job(
                request.customer(),
                request.device(),
                request.problem(),
                request.urgency(),
                part,
                request.quantity(),
                checkLists.forDevice(request.device(), request.extraCheck())));
        log.info("Job {}: {} of {}, {}", job.getId(), job.getDevice(), job.getCustomer(), job.getUrgency());
        return view(job);
    }

    public JobView start(Long jobId) {
        Job job = find(jobId, JobStatus.WAITING);
        move(job, JobStatus.REPAIRING);
        return view(job);
    }

    public JobView repaired(Long jobId) {
        Job job = find(jobId, JobStatus.REPAIRING);
        job.restartChecks();
        move(job, JobStatus.CHECKING);
        return view(job);
    }

    /** Writes the result of a check. A device that fails one goes back to the bench. */
    public JobView check(Long jobId, int position, boolean passed) {
        Job job = find(jobId, JobStatus.CHECKING);
        Check check = job.getChecks().get(position);
        check.setResult(passed ? CheckResult.PASSED : CheckResult.FAILED);

        if (!passed) {
            move(job, JobStatus.REPAIRING);
        } else if (job.passedAllChecks()) {
            move(job, JobStatus.READY);
        }
        return view(job);
    }

    /** The customer changed their mind: the spare parts go back to the shelf. */
    public JobView cancel(Long jobId) {
        Job job = find(jobId);
        if (job.getStatus() == JobStatus.READY || job.getStatus() == JobStatus.CANCELLED) {
            throw new ConflictException("The job is already closed");
        }
        job.getPart().putBack(job.getQuantity());
        move(job, JobStatus.CANCELLED);
        return view(job);
    }

    private void move(Job job, JobStatus status) {
        log.info("Job {}: from {} to {}", job.getId(), job.getStatus(), status);
        job.setStatus(status);
    }

    private Job find(Long jobId) {
        return jobs.findById(jobId).orElseThrow(() -> new NotFoundException("Job", jobId));
    }

    private Job find(Long jobId, JobStatus expected) {
        Job job = find(jobId);
        if (job.getStatus() != expected) {
            throw new ConflictException("The job is " + job.getStatus() + ", not " + expected);
        }
        return job;
    }

    private List<JobView> views(List<Job> list) {
        return list.stream().map(this::view).toList();
    }

    private JobView view(Job job) {
        return JobView.of(job, prices.priceOf(job));
    }
}
