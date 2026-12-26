package com.newsletter.web;

import com.newsletter.model.Issue;
import com.newsletter.repository.DeliveryRepository;
import com.newsletter.repository.IssueRepository;
import com.newsletter.service.ConflictException;
import com.newsletter.service.SendingService;
import java.time.LocalDateTime;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/issues")
class IssueController {

    record IssueText(String subject, String text) {}

    /** @param readers how many people have received it */
    record IssueView(long id, String subject, LocalDateTime sentAt, long readers) {}

    private final IssueRepository issues;
    private final DeliveryRepository deliveries;
    private final SendingService sending;

    IssueController(IssueRepository issues, DeliveryRepository deliveries, SendingService sending) {
        this.issues = issues;
        this.deliveries = deliveries;
        this.sending = sending;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    IssueView write(@RequestBody IssueText request) {
        return view(issues.save(new Issue(request.subject(), request.text())));
    }

    @PutMapping("/{id}")
    IssueView change(@PathVariable long id, @RequestBody IssueText request) {
        Issue issue = issues.findById(id).orElseThrow();
        if (issue.isSent()) {
            throw new ConflictException("This issue has already been sent");
        }
        issue.setSubject(request.subject());
        issue.setText(request.text());
        return view(issues.save(issue));
    }

    @GetMapping("/{id}")
    IssueView get(@PathVariable long id) {
        return view(issues.findById(id).orElseThrow());
    }

    @PostMapping("/{id}/send")
    IssueView send(@PathVariable long id) {
        sending.send(id);
        return get(id);
    }

    private IssueView view(Issue issue) {
        return new IssueView(
                issue.getId(),
                issue.getSubject(),
                issue.getSentAt(),
                deliveries.countByIssueId(issue.getId()));
    }
}
