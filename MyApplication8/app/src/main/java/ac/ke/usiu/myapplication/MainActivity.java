package ac.ke.usiu.myapplication;

import android.Manifest;

import android.content.Intent;

import android.content.pm.PackageManager;

import android.net.Uri;

import android.os.Build;

import android.os.Bundle;

import android.text.TextUtils;

import android.widget.Button;

import android.widget.CheckBox;

import android.widget.EditText;

import android.widget.RadioGroup;

import android.widget.Toast;


import androidx.appcompat.app.AlertDialog;

import androidx.appcompat.app.AppCompatActivity;

import androidx.core.app.ActivityCompat;

import androidx.core.content.ContextCompat;


public class MainActivity extends AppCompatActivity {


    private EditText etName;

    private EditText etPhone;

    private EditText etEmail; // reused as URL input per brief

    private RadioGroup rgWork;

    private CheckBox cbTerms;

    private Button btnSave;

    private Button btnDial;

    private Button btnOpen;


    private static final int REQ_CALL = 1;

    private static final String K_NAME = "K_NAME";

    private static final String K_PHONE = "K_PHONE";

    private static final String K_EMAIL = "K_EMAIL";
    private static final String K_WORKID = "K_WORKID";
    private static final String K_TERMS = "K_TERMS";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        rgWork = findViewById(R.id.rgWork);
        cbTerms = findViewById(R.id.cbTerms);
        btnSave = findViewById(R.id.btnSave);
        btnDial = findViewById(R.id.btnDial);
        btnOpen = findViewById(R.id.btnOpen);

        btnSave.setOnClickListener(v -> {
            // Mirror onSaveInstanceState logic and confirm to user
            snapshotState(); // not persisted here beyond config save
            Toast.makeText(this, getString(R.string.toast_saved), Toast.LENGTH_SHORT).show();
        });

        btnDial.setOnClickListener(v -> dialOrCall());
        btnOpen.setOnClickListener(v -> openWebLink());
    }


    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putAll(snapshotState());
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        etName.setText(savedInstanceState.getString(K_NAME, ""));
        etPhone.setText(savedInstanceState.getString(K_PHONE, ""));
        etEmail.setText(savedInstanceState.getString(K_EMAIL, ""));
        int id = savedInstanceState.getInt(K_WORKID, -1);
        if (id != -1) {
            rgWork.check(id);
        } else {
            rgWork.clearCheck();
        }
        cbTerms.setChecked(savedInstanceState.getBoolean(K_TERMS, false));
        Toast.makeText(
                this,
                "Restored: " + etName.getText() + ", " + etPhone.getText() + ", " + etEmail.getText(),
                Toast.LENGTH_LONG
        ).show();
    }

    private Bundle snapshotState() {
        Bundle b = new Bundle();
        b.putString(K_NAME, etName.getText().toString());
        b.putString(K_PHONE, etPhone.getText().toString());
        b.putString(K_EMAIL, etEmail.getText().toString());
        b.putInt(K_WORKID, rgWork.getCheckedRadioButtonId());
        b.putBoolean(K_TERMS, cbTerms.isChecked());
        return b;
    }


    private void dialOrCall() {
        String phone = etPhone.getText().toString().trim();
        if (TextUtils.isEmpty(phone)) {
            Toast.makeText(this, "Enter a phone number", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phone));
        Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
        boolean hasPermission = ContextCompat.checkSelfPermission(
                this, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;

        if (hasPermission) {
            startActivity(callIntent);
        } else {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                ActivityCompat.requestPermissions(
                        this, new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL
                );
            } else {
                // On very old devices just open the dialer
                startActivity(dialIntent);
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL) {
            String phone = etPhone.getText().toString().trim();
            Intent callIntent = new Intent(Intent.ACTION_CALL, Uri.parse("tel:" + phone));
            Intent dialIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone));
            boolean granted = grantResults != null
                    && grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED;

            if (granted) {
                startActivity(callIntent);
            } else {
                startActivity(dialIntent);
                Toast.makeText(this, "Permission denied. Opening dialer.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openWebLink() {
        // Reuses the Email field as a generic URL input to exercise implicit intents
        String raw = etEmail.getText().toString().trim();
        if (TextUtils.isEmpty(raw)) {
            Toast.makeText(this, "Enter a URL", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add a scheme if the user omitted it
        String url = raw.matches("^(?i)https?://.") ? raw : "http://" + raw;
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(intent);
        } catch (Exception e) {
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.dialog_error_title))
                    .setMessage("Details:\n" + e.getMessage())
                    .setNeutralButton(getString(R.string.dialog_back), null)
                    .show();
        }
    }
}