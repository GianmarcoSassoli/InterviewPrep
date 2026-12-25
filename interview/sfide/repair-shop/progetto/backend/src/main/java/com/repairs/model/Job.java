package com.repairs.model;

import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/** A device left by a customer. */
@Entity
@Table(name = "jobs")
public class Job {

    /** Grows with every device, so it also tells which one arrived first. */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customer;

    @Enumerated(EnumType.STRING)
    private DeviceKind device;

    private String problem;

    @Enumerated(EnumType.STRING)
    private Urgency urgency;

    @Enumerated(EnumType.STRING)
    private JobStatus status = JobStatus.WAITING;

    @ManyToOne(optional = false)
    private Part part;

    private int quantity;

    @ElementCollection(fetch = FetchType.EAGER)
    @OrderColumn
    private List<Check> checks = new ArrayList<>();

    protected Job() {
    }

    public Job(
            String customer,
            DeviceKind device,
            String problem,
            Urgency urgency,
            Part part,
            int quantity,
            List<String> checks) {
        this.customer = customer;
        this.device = device;
        this.problem = problem;
        this.urgency = urgency;
        this.part = part;
        this.quantity = quantity;
        checks.forEach(title -> this.checks.add(new Check(title)));
    }

    /** All the checks have to be done again after every repair. */
    public void restartChecks() {
        checks.forEach(check -> check.setResult(CheckResult.TO_DO));
    }

    public boolean passedAllChecks() {
        return checks.stream().noneMatch(check -> check.getResult() == CheckResult.FAILED);
    }

    public Long getId() {
        return id;
    }

    public String getCustomer() {
        return customer;
    }

    public DeviceKind getDevice() {
        return device;
    }

    public String getProblem() {
        return problem;
    }

    public Urgency getUrgency() {
        return urgency;
    }

    public JobStatus getStatus() {
        return status;
    }

    public void setStatus(JobStatus status) {
        this.status = status;
    }

    public Part getPart() {
        return part;
    }

    public int getQuantity() {
        return quantity;
    }

    public List<Check> getChecks() {
        return checks;
    }
}
