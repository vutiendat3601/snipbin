package vn.io.vutiendat3601.snipbin.paste;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class PasteSweeperScheduler {
  private final PasteSweeper pasteSweeper;

  @Scheduled(cron = "0 * * * * *")
  public void executeDeletePasteEveryMinute() {
    pasteSweeper.sweep();
  }

  @Scheduled(cron = "0 0 * * * *")
  public void executeDeletePasteEveryHour() {
    pasteSweeper.sweep();
  }

  @Scheduled(cron = "0 0 0 * * *")
  public void executeDeletePasteEveryDay() {
    pasteSweeper.sweep();
  }

  @Scheduled(cron = "0 0 0 1 * *")
  public void executeDeletePasteEveryMonth() {
    pasteSweeper.sweep();
  }

  @Scheduled(cron = "0 0 0 1 */3 *")
  public void executeDeletePasteEveryQuater() {
    pasteSweeper.sweep();
  }

  @Scheduled(cron = "0 0 0 1 1 *")
  public void executeDeletePasteEveryYear() {
    pasteSweeper.sweep();
  }
}
