package com.library.controller;

import com.library.dto.BookView;
import com.library.model.Member;
import com.library.service.CatalogueService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
class CatalogueController {

    private final CatalogueService catalogue;

    CatalogueController(CatalogueService catalogue) {
        this.catalogue = catalogue;
    }

    @GetMapping("/api/books")
    List<BookView> books() {
        return catalogue.books();
    }

    @GetMapping("/api/members")
    List<Member> members() {
        return catalogue.members();
    }
}
