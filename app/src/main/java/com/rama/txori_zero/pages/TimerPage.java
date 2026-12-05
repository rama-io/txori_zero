package com.rama.txori_zero.pages;

import android.content.Context;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.rama.txori_zero.R;
import com.rama.txori_zero.activities.Main;
import com.rama.txori_zero.helpers.Countdown;
import com.rama.txori_zero.helpers.Hms;
import com.rama.txori_zero.managers.NotifyManager;
import com.rama.txori_zero.managers.PrefsManager;
import com.rama.txori_zero.managers.TimerService;

public class TimerPage extends Page {
    private final PrefsManager prefs;
    private final Button timerButton;
    private final View editView;
    private final EditText input;
    private final Button saveButton;
    private final Button resetButton;
    private final Countdown countdown = new Countdown(new Countdown.Listener() {
        @Override
        public void onTick(long leftMs) {
            timerButton.setText(Hms.clockMs(leftMs));
        }

        @Override
        public void onFinish() {
            timerButton.setText(R.string.clock_zero_full);
            TimerService.setTimer(host, false, 0);
            NotifyManager.finish(host, host.flashAction());
        }
    });

    private boolean editing;
    private long initialMs;

    public TimerPage(Main host, View root) {
        super(host);
        prefs = PrefsManager.getInstance(host);
        timerButton = root.findViewById(R.id.timer_button);
        editView = root.findViewById(R.id.timer_edit_view);
        input = root.findViewById(R.id.timer_input);
        saveButton = root.findViewById(R.id.timer_save);
        resetButton = root.findViewById(R.id.timer_reset);

        String saved = Hms.normalize(prefs.getAppTimer());
        initialMs = Hms.toMs(saved);
        countdown.set(initialMs);
        timerButton.setText(Hms.display(saved));

        timerButton.setOnClickListener(v -> toggle());
        timerButton.setOnLongClickListener(v -> {
            reset();
            return true;
        });
        resetButton.setOnClickListener(v -> reset());
        saveButton.setOnClickListener(v -> save());
    }

    private void toggle() {
        if (initialMs <= 0) return;
        if (countdown.isRunning()) pause();
        else if (countdown.getRemainingMs() <= 0) reset();
        else start();
    }

    private void start() {
        if (countdown.getRemainingMs() <= 0) return;
        countdown.start();
        TimerService.setTimer(host, true, countdown.getRemainingMs());
    }

    private void pause() {
        countdown.pause();
        TimerService.setTimer(host, false, 0);
    }

    private void reset() {
        countdown.set(initialMs);
        timerButton.setText(Hms.clockMs(initialMs));
        start();
    }

    private void save() {
        String digits = Hms.normalize(input.getText().toString());
        countdown.stop();
        TimerService.setTimer(host, false, 0);
        initialMs = Hms.toMs(digits);
        countdown.set(initialMs);
        timerButton.setText(Hms.display(digits));
        prefs.setAppTimer(digits);
        Toast.makeText(host, R.string.toast_timer_saved, Toast.LENGTH_SHORT).show();
        setEditing(false);
    }

    private void setEditing(boolean value) {
        editing = value;
        InputMethodManager imm = (InputMethodManager) host.getSystemService(Context.INPUT_METHOD_SERVICE);
        if (editing) {
            timerButton.setVisibility(View.GONE);
            editView.setVisibility(View.VISIBLE);
            saveButton.setVisibility(View.VISIBLE);
            resetButton.setVisibility(View.GONE);
            String digits = Hms.digits(Hms.normalize(prefs.getAppTimer()));
            input.setText(digits.replaceFirst("^0+", ""));
            input.setSelection(input.getText().length());
            input.requestFocus();
            imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
        } else {
            editView.setVisibility(View.GONE);
            saveButton.setVisibility(View.GONE);
            resetButton.setVisibility(View.VISIBLE);
            timerButton.setVisibility(View.VISIBLE);
            imm.hideSoftInputFromWindow(input.getWindowToken(), 0);
        }
        syncTopBar();
    }

    @Override
    public void onEdit() {
        setEditing(true);
    }

    @Override
    public void onClose() {
        setEditing(false);
    }

    @Override
    public void syncTopBar() {
        host.setTopBar(!editing, editing);
    }

    @Override
    public void destroy() {
        countdown.stop();
        TimerService.setTimer(host, false, 0);
    }
}
