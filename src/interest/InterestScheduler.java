package interest;

import com.coreoz.wisp.Scheduler;
import com.coreoz.wisp.schedule.Schedules;
import com.google.inject.Inject;
import com.google.inject.Singleton;

import java.time.Duration;

@Singleton
public class InterestScheduler {

    private final InterestService interestService;
    private Scheduler scheduler;

    @Inject
    public InterestScheduler(InterestService interestService) {
        this.interestService = interestService;
    }

    public void start(Duration interval) {
        if (scheduler == null) {
            scheduler = new Scheduler();
        }

        scheduler.schedule(
                "interest",
                interestService::applyInterestToSavingAccounts,
                Schedules.fixedDelaySchedule(interval)
        );
    }
}
