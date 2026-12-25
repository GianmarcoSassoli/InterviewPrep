package com.rooms;

import static org.assertj.core.api.Assertions.assertThat;

import com.rooms.model.Priority;
import com.rooms.model.Request;
import com.rooms.service.WaitingList;
import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class WaitingListTest {

    private final WaitingList list = new WaitingList();

    @Test
    void theMostImportantRequestGoesFirst() {
        ask(1, "Chat", 3, Priority.LOW);
        ask(2, "Interview", 3, Priority.NORMAL);

        assertThat(next(8)).contains("Interview");
        assertThat(next(8)).contains("Chat");
        assertThat(next(8)).isEmpty();
    }

    @Test
    void withTheSamePriorityWhoAskedFirstGoesFirst() {
        ask(1, "Budget", 3, Priority.NORMAL);
        ask(2, "Interview", 3, Priority.NORMAL);
        ask(3, "Demo", 3, Priority.NORMAL);

        assertThat(next(8)).contains("Budget");
        assertThat(next(8)).contains("Interview");
    }

    @Test
    void aRaisedRequestGoesFirst() {
        ask(1, "Budget", 3, Priority.NORMAL);
        ask(2, "Interview", 3, Priority.NORMAL);
        ask(3, "Chat", 3, Priority.LOW);

        list.raise(3);

        assertThat(list.all().getFirst().getTitle()).isEqualTo("Chat");
        assertThat(next(8)).contains("Chat");
    }

    @Test
    void aRequestThatDoesNotFitKeepsWaiting() {
        ask(1, "All hands", 30, Priority.HIGH);
        ask(2, "Interview", 3, Priority.NORMAL);

        assertThat(next(8)).contains("Interview");
        assertThat(list.all()).extracting(Request::getTitle).containsExactly("All hands");
    }

    private void ask(long id, String title, int people, Priority priority) {
        Instant start = Instant.parse("2027-03-15T09:00:00Z");
        list.add(new Request(id, title, "Leo", people, start, start.plusSeconds(3600), priority));
    }

    private Optional<String> next(int seats) {
        return list.takeFirst(request -> request.getPeople() <= seats).map(Request::getTitle);
    }
}
