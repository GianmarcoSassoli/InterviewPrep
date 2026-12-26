package com.helpdesk.service;

import com.helpdesk.model.Colleague;
import com.helpdesk.model.Request;
import com.helpdesk.model.Request.State;
import com.helpdesk.repository.ColleagueRepository;
import com.helpdesk.repository.RequestRepository;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Decides who takes care of a request. */
@Service
@Transactional
public class Assignment {

    private final ColleagueRepository colleagues;
    private final RequestRepository requests;

    public Assignment(ColleagueRepository colleagues, RequestRepository requests) {
        this.colleagues = colleagues;
        this.requests = requests;
    }

    /** Gives a request to the colleague who has the fewest, among those who are here. */
    public void assign(Request request) {
        Colleague free = colleagues.findByAwayFalseOrderByName().stream()
                .min(Comparator.comparing(colleague -> requestsOf(colleague.getName()).size()))
                .orElseThrow(() -> new ConflictException("Nobody is here"));
        request.setColleague(free);
    }

    /** What a colleague has to do, the most pressing first. */
    public List<Request> requestsOf(String colleague) {
        return requests.findByColleagueNameAndStateNotOrderByDeadline(colleague, State.CLOSED);
    }

    /** A colleague goes on holiday, or comes back. */
    public void setAway(String name, boolean away) {
        colleagues.findById(name).orElseThrow().setAway(away);
        if (away) {
            requestsOf(name).forEach(this::assign);
        }
    }
}
