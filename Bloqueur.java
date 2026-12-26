package fr.perso.jauge;
import android.accessibilityservice.AccessibilityService;
import android.os.*;
import android.view.accessibility.*;
import android.widget.Toast;
import java.util.Calendar;

public class Bloqueur extends AccessibilityService {
  final Handler h = new Handler(Looper.getMainLooper());
  final Runnable boucle = new Runnable() {
    public void run() { verifier(); h.postDelayed(this, 10000); }
  };

  @Override protected void onServiceConnected() { h.removeCallbacks(boucle); h.post(boucle); }
  @Override public void onAccessibilityEvent(AccessibilityEvent e) { verifier(); }
  @Override public void onInterrupt() {}
  @Override public void onDestroy() { h.removeCallbacks(boucle); super.onDestroy(); }

  void verifier() {
    AccessibilityNodeInfo n = getRootInActiveWindow();
    if (n == null || n.getPackageName() == null) return;
    String app = n.getPackageName().toString();
    if (!app.equals("com.instagram.android") && !app.equals("org.mozilla.firefox")) return;
    if (Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 8) return;
    if (System.currentTimeMillis() < getSharedPreferences("j", 0).getLong("joker", 0)) return;
    if (Temps.restant(this) > 0) return;
    performGlobalAction(GLOBAL_ACTION_HOME);
    Toast.makeText(this, "Budget du jour épuisé", Toast.LENGTH_SHORT).show();
  }
}
