package com.auction.controller;

import com.auction.dto.Activity;
import com.auction.dto.MemberView;
import com.auction.service.ActivityService;
import com.auction.service.MemberService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
class MemberController {

    private final MemberService members;
    private final ActivityService activity;

    MemberController(MemberService members, ActivityService activity) {
        this.members = members;
        this.activity = activity;
    }

    @GetMapping("/members")
    List<MemberView> all() {
        return members.all();
    }

    @GetMapping("/activity")
    List<Activity> activity() {
        return activity.latest();
    }
}
