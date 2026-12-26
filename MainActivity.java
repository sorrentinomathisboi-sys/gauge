package fr.perso.jauge;
import android.app.*;
import android.app.WallpaperManager;
import android.content.*;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
  LinearLayout l;

  void bouton(String texte, Runnable action) {
    Button b = new Button(this);
    b.setText(texte);
    b.setOnClickListener(v -> action.run());
    l.addView(b);
  }

  @Override protected void onCreate(Bundle s) {
    super.onCreate(s);
    l = new LinearLayout(this);
    l.setOrientation(LinearLayout.VERTICAL);
    l.setPadding(48, 200, 48, 48);
    bouton("1. Accès aux données d'utilisation", () -> startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
    bouton("2. Accessibilité (blocage)", () -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
    bouton("3. Appliquer le fond d'écran", () -> startActivity(
      new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(
        WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, new ComponentName(this, Fond.class))));
    bouton("Joker 5 min (1 par jour)", this::joker);
    setContentView(l);
  }

  void joker() {
    SharedPreferences p = getSharedPreferences("j", 0);
    long now = System.currentTimeMillis();
    boolean dejaPris = p.getLong("joker", 0) > Temps.debut();
    if (!dejaPris) p.edit().putLong("joker", now + 5 * 60000).apply();
    Toast.makeText(this, dejaPris ? "Déjà utilisé aujourd'hui" : "5 minutes accordées", Toast.LENGTH_SHORT).show();
  }
}
