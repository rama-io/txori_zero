package com.rama.txori_zero.pages;

import android.database.sqlite.SQLiteDatabase;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.rama.txori_zero.R;
import com.rama.txori_zero.activities.Main;
import com.rama.txori_zero.helpers.Countdown;
import com.rama.txori_zero.helpers.Hms;
import com.rama.txori_zero.managers.DatabaseHelper;
import com.rama.txori_zero.managers.NotifyManager;
import com.rama.txori_zero.managers.PrefsManager;
import com.rama.txori_zero.managers.ThemeManager;
import com.rama.txori_zero.objects.Task;
import com.rama.txori_zero.widgets.WdRadioGroup;
import com.rama.txori_zero.widgets.WdTextbox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RoulettePage extends Page {
    private final DatabaseHelper helper;
    private final SQLiteDatabase db;
    private final PrefsManager prefs;
    private final View chooseSection;
    private final View runningSection;
    private final WdTextbox timerInput;
    private final WdRadioGroup lists;
    private final Button counter;
    private final TextView taskName;
    private final Button startButton;
    private final Button nextButton;

    private final List<Long> sessionIds = new ArrayList<>();
    private List<Task> shuffled = new ArrayList<>();
    private int currentIndex;
    private boolean started;
    private boolean waiting;
    private long timerMs;

    private final Countdown countdown = new Countdown(new Countdown.Listener() {
        @Override
        public void onTick(long leftMs) {
            counter.setText(Hms.clockMs(leftMs));
        }

        @Override
        public void onFinish() {
            waiting = true;
            counter.setText(R.string.status_go);
            NotifyManager.finish(host, host.flashAction());
        }
    });

    public RoulettePage(Main host, View root, DatabaseHelper helper, SQLiteDatabase db) {
        super(host);
        this.helper = helper;
        this.db = db;
        prefs = PrefsManager.getInstance(host);
        chooseSection = root.findViewById(R.id.roulette_choose);
        runningSection = root.findViewById(R.id.roulette_running);
        timerInput = root.findViewById(R.id.roulette_timer);
        lists = root.findViewById(R.id.roulette_lists);
        counter = root.findViewById(R.id.roulette_counter);
        taskName = root.findViewById(R.id.roulette_task_name);
        startButton = root.findViewById(R.id.roulette_start);
        nextButton = root.findViewById(R.id.roulette_next);

        String saved = Hms.normalize(prefs.getRouletteTimer());
        timerMs = Hms.toMs(saved);
        timerInput.setText(saved.replaceFirst("^0+", ""));
        timerInput.setOnSaveListener(value -> saveTimer());

        startButton.setOnClickListener(v -> start());
        nextButton.setOnClickListener(v -> next());
        View.OnClickListener tap = v -> {
            if (waiting) next();
            else if (countdown.isRunning()) countdown.pause();
            else countdown.start();
        };
        counter.setOnClickListener(tap);
        runningSection.setOnClickListener(tap);
        populateLists();
    }

    private void saveTimer() {
        String digits = Hms.normalize(timerInput.getText().toString());
        timerMs = Hms.toMs(digits);
        prefs.setRouletteTimer(digits);
        timerInput.clearFocus();
        Toast.makeText(host, R.string.toast_timer_saved, Toast.LENGTH_SHORT).show();
    }

    private void populateLists() {
        List<DatabaseHelper.Session> sessions = helper.getSessions(db);
        sessionIds.clear();
        lists.removeAllOptions();
        long saved = prefs.getRouletteList();
        int pick = -1;
        for (int i = 0; i < sessions.size(); i++) {
            DatabaseHelper.Session s = sessions.get(i);
            sessionIds.add(s.id);
            lists.addOption(s.name);
            if (s.id == saved) pick = i;
            else if (pick == -1 && "Roulette".equals(s.name) && saved == -1) pick = i;
        }
        if (pick == -1 && !sessions.isEmpty()) pick = 0;
        if (pick >= 0) lists.checkIndex(pick);
        lists.setOnCheckedChangeListener((group, id) -> {
            int index = group.getCheckedIndex();
            if (index >= 0 && index < sessionIds.size()) prefs.setRouletteList(sessionIds.get(index));
        });
        ThemeManager.styleViews(host, lists);
    }

    private void start() {
        int index = lists.getCheckedIndex();
        if (index < 0 || index >= sessionIds.size()) return;
        List<Task> tasks = helper.getSessionTasks(db, sessionIds.get(index));
        if (tasks.isEmpty()) return;
        shuffled = new ArrayList<>(tasks);
        Collections.shuffle(shuffled);
        currentIndex = 0;
        started = true;
        showRunning();
        showCurrent();
    }

    private void showCurrent() {
        taskName.setText(shuffled.get(currentIndex).label);
        waiting = false;
        countdown.set(timerMs);
        counter.setText(Hms.clockMs(timerMs));
        countdown.start();
    }

    private void next() {
        countdown.stop();
        currentIndex++;
        if (currentIndex >= shuffled.size()) {
            finishRoulette();
            return;
        }
        showCurrent();
    }

    private void finishRoulette() {
        started = false;
        waiting = false;
        countdown.stop();
        runningSection.setVisibility(View.GONE);
        chooseSection.setVisibility(View.VISIBLE);
        nextButton.setVisibility(View.GONE);
        startButton.setVisibility(View.VISIBLE);
        syncTopBar();
    }

    private void showRunning() {
        chooseSection.setVisibility(View.GONE);
        runningSection.setVisibility(View.VISIBLE);
        startButton.setVisibility(View.GONE);
        nextButton.setVisibility(View.VISIBLE);
        syncTopBar();
    }

    @Override
    public void onShow() {
        if (!started) populateLists();
        syncTopBar();
    }

    @Override
    public void onClose() {
        finishRoulette();
    }

    @Override
    public void syncTopBar() {
        host.setTopBar(false, started);
    }

    @Override
    public void destroy() {
        countdown.stop();
    }
}
