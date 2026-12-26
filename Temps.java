package fr.perso.jauge;
import android.app.usage.*;
import android.content.Context;
import java.util.Calendar;

final class Temps {
  static final long BUDGET = 150 * 60000L; // 2h30

  static long debut() { // aujourd'hui 8h
    Calendar c = Calendar.getInstance();
    c.set(Calendar.HOUR_OF_DAY, 8); c.set(Calendar.MINUTE, 0);
    c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
    return c.getTimeInMillis();
  }

  // Temps écran déverrouillé depuis 8h
  static long restant(Context ctx) {
    long debut = debut(), now = System.currentTimeMillis();
    if (now < debut) return BUDGET;
    UsageStatsManager m = ctx.getSystemService(UsageStatsManager.class);
    UsageEvents ev = m.queryEvents(debut - 4 * 3600000L, now);
    UsageEvents.Event e = new UsageEvents.Event();
    long depuis = -1, total = 0;
    while (ev.getNextEvent(e)) {
      int t = e.getEventType();
      if (t == UsageEvents.Event.KEYGUARD_HIDDEN) {
        if (depuis < 0) depuis = e.getTimeStamp();
      } else if ((t == UsageEvents.Event.KEYGUARD_SHOWN || t == UsageEvents.Event.SCREEN_NON_INTERACTIVE) && depuis >= 0) {
        total += Math.max(0, e.getTimeStamp() - Math.max(depuis, debut));
        depuis = -1;
      }
    }
    if (depuis >= 0) total += now - Math.max(depuis, debut);
    return Math.max(0, BUDGET - total);
  }
}
