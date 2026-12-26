package com.photos.service;

import com.photos.model.Block;
import com.photos.model.Follow;
import com.photos.repository.BlockRepository;
import com.photos.repository.FollowRepository;
import com.photos.repository.PersonRepository;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Who follows whom, and who has blocked whom. */
@Service
@Transactional
public class Relations {

    private final PersonRepository people;
    private final FollowRepository follows;
    private final BlockRepository blocks;
    private final Set<String> paused = new java.util.HashSet<>();

    public Relations(PersonRepository people, FollowRepository follows, BlockRepository blocks) {
        this.people = people;
        this.follows = follows;
        this.blocks = blocks;
    }

    public void follow(long who, long whom) {
        people.findById(whom).orElseThrow();
        if (hiddenFrom(who).contains(whom)) {
            throw new ConflictException("You cannot follow this person");
        }
        if (!follows.existsByWhoAndWhom(who, whom)) {
            follows.save(new Follow(who, whom));
        }
    }

    public void unfollow(long who, long whom) {
        follows.deleteByWhoAndWhom(who, whom);
    }

    public void block(long who, long whom) {
        people.findById(whom).orElseThrow();
        if (!blocks.existsByWhoAndWhom(who, whom)) {
            blocks.save(new Block(who, whom));
        }
        follows.deleteByWhoAndWhom(who, whom);
        if (follows.existsByWhoAndWhom(whom, who)) {
            follows.deleteByWhoAndWhom(whom, who);
            paused.add(whom + " " + who);
        }
    }

    public void unblock(long who, long whom) {
        blocks.deleteByWhoAndWhom(who, whom);
        if (paused.remove(whom + " " + who)) {
            follows.save(new Follow(whom, who));
        }
    }

    /** The people that somebody must not see: a block works in both directions. */
    public Set<Long> hiddenFrom(long person) {
        return blocks.findByWhoOrWhom(person, person).stream()
                .map(block -> block.getWho() == person ? block.getWhom() : block.getWho())
                .collect(Collectors.toSet());
    }
}
