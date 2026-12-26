package com.helpdesk.service;

import com.helpdesk.model.Message;
import com.helpdesk.model.Request;
import com.helpdesk.model.Request.State;
import com.helpdesk.repository.MessageRepository;
import com.helpdesk.repository.RequestRepository;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The life of a request, from the first message to the last. */
@Service
@Transactional
public class RequestService {

    private static final Duration URGENT = Duration.ofHours(4);
    private static final Duration NORMAL = Duration.ofHours(16);
    private static final int DAYS_TO_REOPEN = 14;

    private final RequestRepository requests;
    private final MessageRepository messages;
    private final Assignment assignment;
    private final WorkingTime workingTime;
    private final Clock clock;

    public RequestService(
            RequestRepository requests,
            MessageRepository messages,
            Assignment assignment,
            WorkingTime workingTime,
            Clock clock) {
        this.requests = requests;
        this.messages = messages;
        this.assignment = assignment;
        this.workingTime = workingTime;
        this.clock = clock;
    }

    public Request create(String customer, String subject, boolean urgent, String text) {
        Request request = new Request(customer, subject, urgent);
        request.open(newDeadline(urgent));
        assignment.assign(request);
        requests.save(request);
        write(request, customer, text);
        return request;
    }

    /** We need to know something more from the customer. */
    public Request ask(long requestId, String text) {
        Request request = notClosed(requestId);
        if (request.getState() == State.OPEN) {
            request.ask(now());
        }
        write(request, request.getColleague().getName(), text);
        return request;
    }

    /** The customer writes about a request. Returns the request where the message has gone. */
    public Request customerWrites(long requestId, String text) {
        Request request = requests.findById(requestId).orElseThrow();
        if (request.getState() == State.CLOSED) {
            if (request.getClosedAt().plusDays(DAYS_TO_REOPEN).isBefore(now())) {
                return create(request.getCustomer(), request.getSubject(), request.isUrgent(), text);
            }
            request.open(newDeadline(request.isUrgent()));
            if (request.getColleague().isAway()) {
                assignment.assign(request);
            }
        } else if (request.getState() == State.ASKED) {
            Duration left = workingTime.between(request.getAskedAt(), request.getDeadline());
            request.open(left.isZero() ? now() : request.getDeadline());
        }
        write(request, request.getCustomer(), text);
        return request;
    }

    public Request close(long requestId) {
        Request request = notClosed(requestId);
        request.close(now());
        return request;
    }

    /** The requests that we should have finished already. */
    public List<Request> late() {
        return requests.findByStateAndDeadlineBeforeOrderByDeadline(State.OPEN, now());
    }

    private Request notClosed(long requestId) {
        Request request = requests.findById(requestId).orElseThrow();
        if (request.getState() == State.CLOSED) {
            throw new ConflictException("This request is closed");
        }
        return request;
    }

    private LocalDateTime newDeadline(boolean urgent) {
        return workingTime.after(now(), urgent ? URGENT : NORMAL);
    }

    private void write(Request request, String author, String text) {
        messages.save(new Message(request.getId(), author, text, now()));
    }

    private LocalDateTime now() {
        return LocalDateTime.now(clock);
    }
}
