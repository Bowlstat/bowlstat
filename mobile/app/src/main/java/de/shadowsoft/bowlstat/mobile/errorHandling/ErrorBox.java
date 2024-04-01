package de.shadowsoft.bowlstat.mobile.errorHandling;

import android.app.AlertDialog;
import android.content.Context;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;

public class ErrorBox {

    private String title;
    private String description;
    private Context context;

    public ErrorBox(String title, String description, Context context) {
        this.title = title;
        this.description = description;
        this.context = context;
    }

    public void show() {
        AlertDialog.Builder alert = new AlertDialog.Builder(context);
        alert.setTitle(title);
        alert.setMessage(description);
        alert.setNeutralButton(android.R.string.ok, (dialog, whichButton) -> {
        });
        alert.show();
    }
}
