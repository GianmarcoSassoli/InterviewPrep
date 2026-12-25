package com.auction.service;

import com.auction.dto.MemberView;
import com.auction.error.NotFoundException;
import com.auction.model.Member;
import com.auction.repository.MemberRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MemberService {

    private final MemberRepository members;

    MemberService(MemberRepository members) {
        this.members = members;
    }

    public List<MemberView> all() {
        return members.findAllByOrderByNameAsc().stream()
                .map(member -> new MemberView(member.getId(), member.getName(), member.getMoney()))
                .toList();
    }

    public Member find(long memberId) {
        return members.findById(memberId).orElseThrow(() -> new NotFoundException("Member", memberId));
    }
}
