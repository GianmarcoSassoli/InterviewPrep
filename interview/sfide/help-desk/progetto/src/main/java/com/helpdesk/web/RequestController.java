package com.helpdesk.web;

import com.helpdesk.model.Message;
import com.helpdesk.repository.MessageRepository;
import com.helpdesk.repository.RequestRepository;
import com.helpdesk.service.RequestService;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/requests")
class RequestController {

    record NewRequest(String customer, String subject, boolean urgent, String text) {}

    record MessageView(String author, String text, LocalDateTime writtenAt) {

        static MessageView of(Message message) {
            return new MessageView(message.getAuthor(), message.getText(), message.getWrittenAt());
        }
    }

    private final RequestService service;
    private final RequestRepository requests;
    private final MessageRepository messages;

    RequestController(
            RequestService service, RequestRepository requests, MessageRepository messages) {
        this.service = service;
        this.requests = requests;
        this.messages = messages;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RequestView create(@RequestBody NewRequest request) {
        return RequestView.of(service.create(
                request.customer(), request.subject(), request.urgent(), request.text()));
    }

    @GetMapping("/{id}")
    RequestView get(@PathVariable long id) {
        return RequestView.of(requests.findById(id).orElseThrow());
    }

    @GetMapping("/{id}/messages")
    List<MessageView> messages(@PathVariable long id) {
        return messages.findByRequestIdOrderById(id).stream().map(MessageView::of).toList();
    }

    @GetMapping("/late")
    List<RequestView> late() {
        return service.late().stream().map(RequestView::of).toList();
    }

    /** One of us asks something to the customer. */
    @PostMapping("/{id}/ask")
    RequestView ask(@PathVariable long id, @RequestBody String text) {
        return RequestView.of(service.ask(id, text));
    }

    /** The customer writes. */
    @PostMapping("/{id}/answer")
    RequestView answer(@PathVariable long id, @RequestBody String text) {
        return RequestView.of(service.customerWrites(id, text));
    }

    @PostMapping("/{id}/close")
    RequestView close(@PathVariable long id) {
        return RequestView.of(service.close(id));
    }
}
