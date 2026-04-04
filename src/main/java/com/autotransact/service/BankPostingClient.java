package com.autotransact.service;

import com.autotransact.domain.Posting;
import java.time.OffsetDateTime;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class BankPostingClient {

    public String createPosting(Posting posting) {
        return "POST-" + OffsetDateTime.now().toEpochSecond() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
