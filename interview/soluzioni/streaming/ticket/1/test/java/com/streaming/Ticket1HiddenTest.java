package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import com.streaming.model.Video;
import org.junit.jupiter.api.Test;

class Ticket1HiddenTest extends StreamingTest {

    private void expectPayments(Account account, Integer... cents) throws Exception {
        read(account, "/payments").andExpect(jsonPath("$[*].cents", contains(cents)));
    }

    @Test
    void aBiggerPlanCostsOnlyTheDaysThatAreLeft() throws Exception {
        Account lastDay = account(Plan.BASIC, 1);
        changePlan(lastDay, Plan.FAMILY).andExpect(jsonPath("$.plan").value("FAMILY"));
        expectPayments(lastDay, 40);
        Account half = account(Plan.STANDARD, 20);
        waitDays(5);
        changePlan(half, Plan.FAMILY);
        expectPayments(half, 300);
    }

    @Test
    void untilTheMonthEndsTheOldPlanWorks() throws Exception {
        Account account = account(Plan.STANDARD, 3);
        Video film = film("Snow", 90);
        changePlan(account, Plan.BASIC);
        start(account, "tv", film).andExpect(status().isOk());
        start(account, "phone", film).andExpect(status().isOk());
        stop(account, "tv");
        stop(account, "phone");
        waitDays(3);
        plans.renewAccounts();
        start(account, "tv", film).andExpect(status().isOk());
        start(account, "phone", film).andExpect(status().isConflict());
        expectPayments(account, 600);
    }

    @Test
    void whoGoesToABiggerPlanForgetsTheSmallerOne() throws Exception {
        Account account = account(Plan.STANDARD, 10);
        changePlan(account, Plan.BASIC);
        changePlan(account, Plan.FAMILY);
        waitDays(10);
        plans.renewAccounts();
        read(account, "").andExpect(jsonPath("$.plan").value("FAMILY"));
        expectPayments(account, 200, 1800);
    }

    @Test
    void whoChoosesTheirOwnPlanAgainKeepsIt() throws Exception {
        Account account = account(Plan.STANDARD, 10);
        changePlan(account, Plan.BASIC);
        changePlan(account, Plan.STANDARD);
        waitDays(10);
        plans.renewAccounts();
        read(account, "").andExpect(jsonPath("$.plan").value("STANDARD"));
        expectPayments(account, 1200);
    }
}
