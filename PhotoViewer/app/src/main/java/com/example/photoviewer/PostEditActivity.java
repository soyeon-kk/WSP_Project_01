package com.example.photoviewer;

import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;

import okhttp3.MultipartBody;
import okhttp3.MultipartBody.Builder;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Call;
import okhttp3.Callback;

import java.io.IOException;

public class PostEditActivity extends AppCompatActivity {

    private EditText etTitle, etText;
    private ImageView ivPreview;
    private Button btnPick, btnSave;

    private Uri selectedImageUri;        // 사용자가 새로 고른 이미지 (없으면 null)
    private int postId;                  // 수정할 게시글 ID
    private String existingImageUrl;     // 서버에서 받은 기존 이미지 경로
    private final OkHttpClient client = new OkHttpClient();

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    ivPreview.setImageURI(uri); // 새로 고른 것 미리보기
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post_edit);

        etTitle = findViewById(R.id.editTitle);
        etText  = findViewById(R.id.editText);
        ivPreview = findViewById(R.id.imagePreview);
        btnPick = findViewById(R.id.btnPickImage);
        btnSave = findViewById(R.id.btnSave);

        // 인텐트로부터 postId, title, text, image 등을 받아왔다고 가정
        postId = getIntent().getIntExtra("post_id", -1);
        etTitle.setText(getIntent().getStringExtra("post_title"));
        etText.setText(getIntent().getStringExtra("post_text"));
        existingImageUrl = getIntent().getStringExtra("post_image"); // "/media/..." 또는 "http://127..."

        // 기존 이미지 프리뷰
        String normalized = FileUtils.normalizeImageUrl(existingImageUrl);
        if (normalized != null) {
            Glide.with(this).load(normalized).into(ivPreview);
        } else {
            ivPreview.setImageResource(R.drawable.placeholder);
        }

        btnPick.setOnClickListener(v -> pickImage.launch("image/*"));
        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String title = etTitle.getText().toString();
        String text  = etText.getText().toString();

        Builder mb = new MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("title", null, FileUtils.textBody(title))
                .addFormDataPart("text",  null, FileUtils.textBody(text));

        if (selectedImageUri != null) {
            mb.addPart(FileUtils.imagePartFromUri(this, selectedImageUri));
        }
        // (선택) selectedImageUri == null 이면 이미지 유지. 서버는 안 보낸 필드는 그대로 둡니다.

        Request req = new Request.Builder()
                .url(FileUtils.BASE + "/api_root/Post/" + postId + "/")
                .put(mb.build()) // ← 수정은 반드시 PUT/PATCH + /{id}/
                .build();

        client.newCall(req).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { e.printStackTrace(); }
            @Override public void onResponse(Call call, Response resp) throws IOException {
                // 200/204 기대. 201이면 잘못 POST를 호출한 것.
            }
        });
    }
}
