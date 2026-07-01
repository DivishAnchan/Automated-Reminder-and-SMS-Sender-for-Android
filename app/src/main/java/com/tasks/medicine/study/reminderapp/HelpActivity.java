package com.tasks.medicine.study.reminderapp;


import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.TextView;

public class HelpActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        getSupportActionBar().setElevation(0);
        getSupportActionBar().setTitle(R.string.help_activity_action_bar_title);

        TextView helpActivityTextView=findViewById(R.id.help_activity_text_view);


        helpActivityTextView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                sendHelpEmail();

            }
        });



    }

    private void sendHelpEmail() {
        // Embed address in the URI — using putExtra after setData clears extras
        Intent sendHelpEmailIntent = new Intent(Intent.ACTION_SENDTO);
        sendHelpEmailIntent.setData(Uri.parse("mailto:support@chanresti.com"));

        if (sendHelpEmailIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(sendHelpEmailIntent);
        }
    }






}
