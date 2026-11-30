package com.workconnect.app.ui.common;

import android.os.Bundle;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.workconnect.app.R;

public class RatingActivity extends AppCompatActivity {

    public static final String EXTRA_TARGET_NAME = "extra_target_name";
    public static final String EXTRA_IS_RATING_WORKER = "extra_is_rating_worker";

    private MaterialToolbar toolbar;
    private TextView tvTargetName, tvScoreLabel;
    private RatingBar ratingBar;
    private TextInputEditText etComment;
    private MaterialButton btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rating);

        String targetName = getIntent().getStringExtra(EXTRA_TARGET_NAME);
        if (targetName == null || targetName.isEmpty()) {
            targetName = "Worker";
        }

        toolbar = findViewById(R.id.toolbar_rating);
        tvTargetName = findViewById(R.id.tv_rating_target_name);
        tvScoreLabel = findViewById(R.id.tv_rating_score_label);
        ratingBar = findViewById(R.id.rating_bar_interactive);
        etComment = findViewById(R.id.et_rating_comment);
        btnSubmit = findViewById(R.id.btn_submit_rating);

        toolbar.setNavigationOnClickListener(v -> finish());
        tvTargetName.setText(targetName);

        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            int stars = (int) rating;
            switch (stars) {
                case 1:
                    tvScoreLabel.setText("1.0 - Poor experience");
                    break;
                case 2:
                    tvScoreLabel.setText("2.0 - Below average");
                    break;
                case 3:
                    tvScoreLabel.setText("3.0 - Satisfactory work");
                    break;
                case 4:
                    tvScoreLabel.setText("4.0 - Very good & reliable");
                    break;
                case 5:
                default:
                    tvScoreLabel.setText("5.0 - Excellent & punctual!");
                    break;
            }
        });

        btnSubmit.setOnClickListener(v -> {
            float rating = ratingBar.getRating();
            Toast.makeText(this, "Review submitted! Rating: " + rating + " ★", Toast.LENGTH_LONG).show();
            finish();
        });
    }
}
