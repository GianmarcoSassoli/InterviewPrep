package com.helpdesk.web;

import com.helpdesk.model.Request;
import java.time.LocalDateTime;

record RequestView(
        long id,
        String customer,
        String subject,
        Request.State state,
        String colleague,
        LocalDateTime deadline) {

    static RequestView of(Request request) {
        return new RequestView(
                request.getId(),
                request.getCustomer(),
                request.getSubject(),
                request.getState(),
                request.getColleague().getName(),
                request.getDeadline());
    }
}
