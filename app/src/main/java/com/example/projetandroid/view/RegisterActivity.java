package com.example.projetandroid.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.example.projetandroid.R;
import com.example.projetandroid.controller.AuthController;
import com.example.projetandroid.model.User;

/** Inscription d'un étudiant (vue XML). */
public class RegisterActivity extends BaseActivity {

    @Override protected boolean hasMainMenu() { return false; }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        EditText name = findViewById(R.id.et_name);
        EditText email = findViewById(R.id.et_email);
        EditText phone = findViewById(R.id.et_phone);
        EditText password = findViewById(R.id.et_password);
        RadioGroup roleGroup = findViewById(R.id.rg_role);

        // Écouteur IMPLICITE (classe anonyme)
        findViewById(R.id.btn_register).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AuthController.Result r = new AuthController(RegisterActivity.this).register(
                        name.getText().toString(), email.getText().toString(),
                        phone.getText().toString(), password.getText().toString(),
                        roleGroup.getCheckedRadioButtonId() == R.id.rb_driver ? User.ROLE_DRIVER : User.ROLE_STUDENT);
                if (r.ok()) {
                    Toast.makeText(RegisterActivity.this, getString(R.string.welcome, r.user.getName()),
                            Toast.LENGTH_SHORT).show();
                    Intent i = new Intent(RegisterActivity.this, RideListActivity.class);
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                } else {
                    Toast.makeText(RegisterActivity.this, r.errorRes, Toast.LENGTH_LONG).show();
                }
            }
        });
    }
}
