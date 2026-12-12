package com.example.transportcostcomparator;

import android.content.Intent;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.appcompat.app.ActionBar;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ContextThemeWrapper;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

/**
 * Parent of every screen. It puts a blue Toolbar (Home, Details, Reports, Help)
 * ABOVE the screen's content, below the status bar, and handles the navigation.
 */
public abstract class BaseActivity extends AppCompatActivity {

    @Override
    public void setContentView(int layoutResID) {
        // Toolbar with white text/icons
        Toolbar toolbar = new Toolbar(new ContextThemeWrapper(this, R.style.ThemeOverlay_App_ActionBar));
        toolbar.setBackgroundColor(getResources().getColor(R.color.brand_blue, getTheme()));

        TypedValue tv = new TypedValue();
        getTheme().resolveAttribute(androidx.appcompat.R.attr.actionBarSize, tv, true);
        final int barHeight = TypedValue.complexToDimensionPixelSize(
                tv.data, getResources().getDisplayMetrics());

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(toolbar, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, barHeight));

        View content = LayoutInflater.from(this).inflate(layoutResID, root, false);
        root.addView(content, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        super.setContentView(root);

        setSupportActionBar(toolbar);
        ActionBar bar = getSupportActionBar();
        if (bar != null) {
            bar.setDisplayShowTitleEnabled(false);
        }

        // Edge-to-edge (Android 15+): push the toolbar below the status bar
        // and keep the bottom of the content above the navigation bar.
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            toolbar.setPadding(0, bars.top, 0, 0);
            LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) toolbar.getLayoutParams();
            lp.height = barHeight + bars.top;
            toolbar.setLayoutParams(lp);
            root.setPadding(0, 0, 0, bars.bottom);
            return insets;
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_home) {
            if (!(this instanceof MainActivity)) {
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(intent);
            }
            return true;
        } else if (id == R.id.action_details) {
            if (!(this instanceof DetailsActivity)) {
                startActivity(new Intent(this, DetailsActivity.class));
            }
            return true;
        } else if (id == R.id.action_reports) {
            if (!(this instanceof ReportsActivity)) {
                startActivity(new Intent(this, ReportsActivity.class));
            }
            return true;
        } else if (id == R.id.action_help) {
            if (!(this instanceof HelpActivity)) {
                startActivity(new Intent(this, HelpActivity.class));
            }
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
