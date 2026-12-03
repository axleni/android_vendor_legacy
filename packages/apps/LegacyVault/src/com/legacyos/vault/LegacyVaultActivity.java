package com.legacyos.vault;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

public class LegacyVaultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_legacy_vault);

        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.vault_fragment_container, new LegacyVaultFragment())
                    .commit();
        }
    }
}
