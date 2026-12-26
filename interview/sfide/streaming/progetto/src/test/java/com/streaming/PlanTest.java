package com.streaming;

import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.streaming.model.Account;
import com.streaming.model.Plan;
import org.junit.jupiter.api.Test;

class PlanTest extends StreamingTest {

    @Test
    void everyThirtyDaysTheAccountPaysAgain() throws Exception {
        Account account = account(Plan.STANDARD, 1);
        plans.renewAccounts();
        read(account, "/payments").andExpect(jsonPath("$.length()").value(0));

        waitDays(1);
        plans.renewAccounts();
        plans.renewAccounts();
        read(account, "/payments").andExpect(jsonPath("$[*].cents", contains(1200)));
        read(account, "").andExpect(jsonPath("$.renewal").value("2026-04-10"));
    }

    @Test
    void aBiggerPlanStartsAtOnce() throws Exception {
        Account account = account(Plan.BASIC, 30);
        changePlan(account, Plan.STANDARD)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.plan").value("STANDARD"));

        read(account, "/payments").andExpect(jsonPath("$[*].cents", contains(600)));
    }

    @Test
    void aSmallerPlanStartsFromTheNextMonth() throws Exception {
        Account account = account(Plan.FAMILY, 10);
        changePlan(account, Plan.BASIC).andExpect(jsonPath("$.plan").value("FAMILY"));

        waitDays(10);
        plans.renewAccounts();
        read(account, "").andExpect(jsonPath("$.plan").value("BASIC"));
        read(account, "/payments").andExpect(jsonPath("$[*].cents", contains(600)));
    }

    @Test
    void onlyKnownAccountsHaveAPlan() throws Exception {
        Account account = account(Plan.BASIC, 10);
        accounts.delete(account);
        changePlan(account, Plan.FAMILY).andExpect(status().isNotFound());
    }
}
