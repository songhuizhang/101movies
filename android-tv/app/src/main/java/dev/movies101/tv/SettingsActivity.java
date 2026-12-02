package dev.movies101.tv;

import android.app.Activity;
import android.os.Bundle;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

public class SettingsActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        EditText input = findViewById(R.id.server_url);
        input.setText(ServerPrefs.getUrl(this));
        input.setSelection(input.getText().length());
        input.setOnEditorActionListener((view, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                save(input.getText().toString());
                return true;
            }
            return false;
        });

        findViewById(R.id.save).setOnClickListener(view -> save(input.getText().toString()));
        findViewById(R.id.reset_default).setOnClickListener(view -> {
            input.setText(ServerPrefs.defaultUrl());
            input.setSelection(input.getText().length());
        });
        findViewById(R.id.cancel).setOnClickListener(view -> finish());

        TextView version = findViewById(R.id.version);
        version.setText(getString(R.string.version_label, BuildConfig.VERSION_NAME));

        findViewById(R.id.save).requestFocus();
    }

    private void save(String raw) {
        String normalized = ServerPrefs.normalize(raw);
        if (normalized == null) {
            Toast.makeText(this, R.string.invalid_url, Toast.LENGTH_SHORT).show();
            return;
        }
        ServerPrefs.setUrl(this, normalized);
        setResult(RESULT_OK);
        finish();
    }
}
