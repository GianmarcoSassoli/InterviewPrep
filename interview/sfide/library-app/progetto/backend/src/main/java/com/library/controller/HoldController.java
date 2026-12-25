package com.library.controller;

import com.library.dto.BookRequest;
import com.library.dto.HoldView;
import com.library.service.HoldService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/holds")
class HoldController {

    private final HoldService holds;

    HoldController(HoldService holds) {
        this.holds = holds;
    }

    @GetMapping
    List<HoldView> waitingList() {
        return holds.waitingList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    void place(@RequestBody BookRequest request) {
        holds.place(request.bookId(), request.memberId());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void cancel(@PathVariable Long id) {
        holds.cancel(id);
    }
}
