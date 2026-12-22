package com.example.onlinejobportal;

import android.content.Context;
import android.os.Bundle;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintManager;
import android.text.TextUtils;
import android.util.Patterns;
import android.view.View;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String KEY_RESULT_TEXT = "result_text";
    private static final String KEY_LAST_NAME = "last_name";
    private static final String KEY_LAST_EMAIL = "last_email";
    private static final String KEY_LAST_MOBILE = "last_mobile";
    private static final String KEY_LAST_QUALIFICATION = "last_qualification";
    private static final String KEY_LAST_SKILLS = "last_skills";
    private static final String KEY_LAST_EXPERIENCE = "last_experience";

    ScrollView mainScrollView;
    EditText etName, etEmail, etMobile, etSkills;
    Spinner spQualification, spExperience;
    Button btnSubmit, btnPrint, btnClear;
    TextView tvResult;
    View cardResult;

    private String lastName = "";
    private String lastEmail = "";
    private String lastMobile = "";
    private String lastQualification = "";
    private String lastSkills = "";
    private String lastExperience = "";
    private WebView printWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        // Connect XML components
        mainScrollView = findViewById(R.id.main);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        etSkills = findViewById(R.id.etSkills);

        spQualification = findViewById(R.id.spQualification);
        spExperience = findViewById(R.id.spExperience);

        btnSubmit = findViewById(R.id.btnSubmit);
        btnPrint = findViewById(R.id.btnPrint);
        btnClear = findViewById(R.id.btnClear);
        tvResult = findViewById(R.id.tvResult);
        cardResult = findViewById(R.id.cardResult);

        // Qualification options
        String[] qualifications = {
                "Select Qualification",
                "B.Sc",
                "B.Com",
                "B.E",
                "B.Tech",
                "M.Sc",
                "MCA",
                "MBA",
                "Other"
        };

        ArrayAdapter<String> qAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                qualifications
        );

        qAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spQualification.setAdapter(qAdapter);

        // Experience options
        String[] experiences = {
                "Select Experience",
                "Fresher",
                "Less than 1 Year",
                "1-3 Years",
                "3-5 Years",
                "Above 5 Years"
        };

        ArrayAdapter<String> eAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                experiences
        );

        eAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spExperience.setAdapter(eAdapter);

        if (savedInstanceState != null) {
            String savedResult = savedInstanceState.getString(KEY_RESULT_TEXT, "");
            if (!savedResult.isEmpty()) {
                lastName = savedInstanceState.getString(KEY_LAST_NAME, "");
                lastEmail = savedInstanceState.getString(KEY_LAST_EMAIL, "");
                lastMobile = savedInstanceState.getString(KEY_LAST_MOBILE, "");
                lastQualification = savedInstanceState.getString(KEY_LAST_QUALIFICATION, "");
                lastSkills = savedInstanceState.getString(KEY_LAST_SKILLS, "");
                lastExperience = savedInstanceState.getString(KEY_LAST_EXPERIENCE, "");
                tvResult.setText(savedResult);
                cardResult.setVisibility(View.VISIBLE);
            }
        }

        // Submit button event handling
        btnSubmit.setOnClickListener(v -> {

            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String skills = etSkills.getText().toString().trim();

            String qualification =
                    spQualification.getSelectedItem().toString();

            String experience =
                    spExperience.getSelectedItem().toString();

            if (name.isEmpty()) {
                etName.setError("Enter your name");
                etName.requestFocus();
                return;
            }

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                etEmail.setError("Enter a valid email");
                etEmail.requestFocus();
                return;
            }

            if (!mobile.matches("[0-9]{10}")) {
                etMobile.setError("Enter 10 digit mobile number");
                etMobile.requestFocus();
                return;
            }

            if (spQualification.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Select qualification",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            if (skills.isEmpty()) {
                etSkills.setError("Enter technical skills");
                etSkills.requestFocus();
                return;
            }

            if (spExperience.getSelectedItemPosition() == 0) {
                Toast.makeText(this, "Select experience",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            lastName = name;
            lastEmail = email;
            lastMobile = mobile;
            lastQualification = qualification;
            lastSkills = skills;
            lastExperience = experience;

            String result =
                    "Name: " + name + "\n" +
                            "Email: " + email + "\n" +
                            "Mobile: " + mobile + "\n" +
                            "Qualification: " + qualification + "\n" +
                            "Technical Skills: " + skills + "\n" +
                            "Experience: " + experience;

            tvResult.setText(result);
            cardResult.setVisibility(View.VISIBLE);

            mainScrollView.post(() ->
                    mainScrollView.smoothScrollTo(0, cardResult.getTop()));

            Toast.makeText(this,
                    "Application Submitted Successfully!",
                    Toast.LENGTH_LONG).show();
        });

        btnPrint.setOnClickListener(v -> printApplicationDetails());

        btnClear.setOnClickListener(v -> {
            etName.setText("");
            etEmail.setText("");
            etMobile.setText("");
            etSkills.setText("");
            etName.setError(null);
            etEmail.setError(null);
            etMobile.setError(null);
            etSkills.setError(null);
            spQualification.setSelection(0);
            spExperience.setSelection(0);
            tvResult.setText("");
            cardResult.setVisibility(View.GONE);
            lastName = "";
            lastEmail = "";
            lastMobile = "";
            lastQualification = "";
            lastSkills = "";
            lastExperience = "";
            etName.requestFocus();
            mainScrollView.smoothScrollTo(0, 0);
        });
    }

    private void printApplicationDetails() {
        if (lastName.isEmpty()) {
            Toast.makeText(this, "Submit the application first",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        WebView webView = new WebView(this);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                PrintManager printManager =
                        (PrintManager) getSystemService(Context.PRINT_SERVICE);
                if (printManager == null) {
                    Toast.makeText(MainActivity.this,
                            "Printing is not supported on this device",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                String jobName = getString(R.string.print_job_name, lastName);
                PrintDocumentAdapter adapter =
                        view.createPrintDocumentAdapter(jobName);
                printManager.print(jobName, adapter,
                        new PrintAttributes.Builder().build());
                printWebView = null;
            }
        });

        String html = "<html><body style=\"font-family:sans-serif;padding:24px;color:#1B2430;\">"
                + "<h2 style=\"color:#3F446D;margin-bottom:4px;\">Online Job Portal</h2>"
                + "<p style=\"color:#5A6577;margin-top:0;\">Job Seeker Application Details</p>"
                + "<hr style=\"border:none;border-top:1px solid #D8DFEA;margin:16px 0;\"/>"
                + "<table style=\"width:100%;border-collapse:collapse;font-size:14px;\">"
                + buildHtmlRow("Full Name", lastName)
                + buildHtmlRow("Email ID", lastEmail)
                + buildHtmlRow("Mobile Number", lastMobile)
                + buildHtmlRow("Qualification", lastQualification)
                + buildHtmlRow("Technical Skills", lastSkills)
                + buildHtmlRow("Experience", lastExperience)
                + "</table></body></html>";

        printWebView = webView;
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null);
    }

    private String buildHtmlRow(String label, String value) {
        return "<tr>"
                + "<td style=\"padding:8px 12px 8px 0;font-weight:bold;width:160px;vertical-align:top;\">"
                + TextUtils.htmlEncode(label)
                + "</td>"
                + "<td style=\"padding:8px 0;vertical-align:top;\">"
                + TextUtils.htmlEncode(value)
                + "</td>"
                + "</tr>";
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        if (cardResult.getVisibility() == View.VISIBLE) {
            outState.putString(KEY_RESULT_TEXT, tvResult.getText().toString());
            outState.putString(KEY_LAST_NAME, lastName);
            outState.putString(KEY_LAST_EMAIL, lastEmail);
            outState.putString(KEY_LAST_MOBILE, lastMobile);
            outState.putString(KEY_LAST_QUALIFICATION, lastQualification);
            outState.putString(KEY_LAST_SKILLS, lastSkills);
            outState.putString(KEY_LAST_EXPERIENCE, lastExperience);
        }
    }
}
