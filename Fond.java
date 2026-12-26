package fr.perso.jauge;
import android.graphics.*;
import android.os.*;
import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

public class Fond extends WallpaperService {
  @Override public Engine onCreateEngine() { return new Jauge(); }

  class Jauge extends Engine {
    final Handler h = new Handler(Looper.getMainLooper());
    final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    final Runnable boucle = this::dessiner;

    @Override public void onVisibilityChanged(boolean v) { h.removeCallbacks(boucle); if (v) dessiner(); }
    @Override public void onSurfaceChanged(SurfaceHolder s, int f, int w, int ht) { h.removeCallbacks(boucle); dessiner(); }
    @Override public void onSurfaceDestroyed(SurfaceHolder s) { h.removeCallbacks(boucle); }

    void dessiner() {
      SurfaceHolder s = getSurfaceHolder();
      Canvas c = s.lockCanvas();
      if (c != null) {
        float w = c.getWidth(), ht = c.getHeight();
        p.setShader(new LinearGradient(0, 0, 0, ht, 0xFF101828, 0xFF05070C, Shader.TileMode.CLAMP));
        c.drawRect(0, 0, w, ht, p);
        p.setShader(null);
        long r = Temps.restant(Fond.this);
        float part = r / (float) Temps.BUDGET;
        float g = w * .83f, d = w * .90f, haut = ht * .25f, bas = ht * .75f, rond = (d - g) / 2;
        p.setColor(0x33FFFFFF);
        c.drawRoundRect(g, haut, d, bas, rond, rond, p);
        c.save();
        c.clipRect(g, bas - (bas - haut) * part, d, bas);
        p.setColor(part > .5f ? 0xFF5EE6A8 : part > .2f ? 0xFFFFB84D : 0xFFFF5C6C);
        c.drawRoundRect(g, haut, d, bas, rond, rond, p);
        c.restore();
        p.setColor(Color.WHITE);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(w * .038f);
        long min = (r + 59999) / 60000;
        c.drawText(String.format("%dh%02d", min / 60, min % 60), (g + d) / 2, bas + w * .07f, p);
        s.unlockCanvasAndPost(c);
      }
      if (isVisible()) h.postDelayed(boucle, 30000);
    }
  }
}
