package com.ub.sololearn;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.text.InputType;
import android.view.View;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final String[] TABS = {"Home", "Money", "Learn", "Practice", "Profile"};
    private static final String[] OTHER_MODULES = {
        "Mathematik I", "Formale Logik", "Robotik", "Data Science",
        "KI Part 1", "Rechnerarchitektur", "Computing Devices", "Datenbanken"
    };
    private static final int MODULES = 0;
    private static final int PROJECTS = 1;
    private static final int MAP = 2;
    private static final int PICK_PROFILE_PHOTO = 32;
    private static final String[] COMPANIES = {"adesso", "Capgemini", "Fraunhofer ISST"};
    private int background;
    private int panel;
    private int foreground;
    private int muted;
    private int blue;
    private int green;
    private int errorColor;
    private int buttonInk;
    private int routeColor;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private SharedPreferences state;
    private GitHub github;
    private ProfilePhoto profilePhoto;
    private Bitmap avatarBitmap;
    private LinearLayout root;
    private TextView syncLabel;
    private TextView profileConnection;
    private TextView profileUsername;
    private Button connectionButton;
    private Button repositoryButton;
    private String tab = "Home";
    private int learnPage = MODULES;
    private int stage;
    private int concept;
    private final List<Integer> blockOrder = new ArrayList<>();
    private final List<Integer> placed = new ArrayList<>();
    private int exercise = -1;
    private boolean syncing;
    private boolean signingIn;
    private String currentCode = "";
    private AlertDialog authorizationDialog;
    private boolean resumed;
    private String syncError = "";
    private final Runnable retry = this::sync;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        background = 0xff000000;
        panel = 0xff0e1725;
        foreground = 0xfff5f5f5;
        muted = 0xffa0afc4;
        blue = 0xff419eff;
        green = 0xff84e34d;
        errorColor = 0xffff9292;
        buttonInk = 0xff021429;
        routeColor = 0xff202f45;
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        state = getSharedPreferences("practice", MODE_PRIVATE);
        github = new GitHub(state);
        profilePhoto = new ProfilePhoto(getFilesDir());
        avatarBitmap = profilePhoto.load();
        if (!state.contains("repo")) {
            state.edit().putString("repo", "library-management-"
                + UUID.randomUUID().toString().substring(0, 8)).commit();
        }
        if (!projectStarted() && (complete(0) || complete(1))) {
            state.edit().putBoolean("library_started", true).apply();
        }
        openTab(saved == null ? "Home" : saved.getString("tab", "Home"));
        if (saved != null && tab.equals("Learn")) {
            int restoredPage = saved.getInt("learnPage", MODULES);
            if (restoredPage == MAP && projectStarted()) showMap();
            else if (restoredPage == PROJECTS) showProjects();
        }
        if (!connected() && state.contains("pendingAuth")) restoreSignIn();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("tab", tab);
        out.putInt("learnPage", learnPage);
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        sync();
    }

    @Override protected void onPause() {
        resumed = false;
        main.removeCallbacks(retry);
        super.onPause();
    }

    @Override protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        worker.shutdownNow();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (exercise >= 0) showMap();
        else if (tab.equals("Learn") && learnPage == MAP) showProjects();
        else if (tab.equals("Learn") && learnPage == PROJECTS) showModules();
        else if (!tab.equals("Home")) openTab("Home");
        else super.onBackPressed();
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable surface(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    private void screen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(background);
        scroll.setFillViewport(true);
        root = column();
        root.setFocusableInTouchMode(true);
        root.setPadding(dp(20), dp(25), dp(20), dp(32));
        scroll.addView(root);
        LinearLayout shell = column();
        shell.setBackgroundColor(background);
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(10), dp(18), dp(10));
        TextView logo = text("UB", 23, foreground, true);
        logo.setGravity(Gravity.CENTER);
        logo.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
        logo.setLetterSpacing(-2f / 23f);
        logo.setIncludeFontPadding(false);
        GradientDrawable logoFrame = surface(background, 12);
        logoFrame.setStroke(dp(1), 0xff314967);
        logo.setBackground(logoFrame);
        header.addView(logo, new LinearLayout.LayoutParams(dp(44), dp(44)));
        add(shell, header, 0);
        View divider = new View(this);
        divider.setBackgroundColor(routeColor);
        shell.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
        shell.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        View navDivider = new View(this);
        navDivider.setBackgroundColor(routeColor);
        shell.addView(navDivider, new LinearLayout.LayoutParams(-1, dp(1)));
        LinearLayout nav = new LinearLayout(this);
        nav.setPadding(dp(4), dp(3), dp(4), dp(4));
        for (int i = 0; i < TABS.length; i++) {
            String destination = TABS[i];
            boolean active = destination.equals(tab);
            int color = active ? blue : muted;
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(50));
            View icon = destination.equals("Profile") && avatarBitmap != null
                ? avatar(28, active ? blue : routeColor) : new NavigationIcon(this, i, color);
            icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            item.addView(icon, new LinearLayout.LayoutParams(dp(28), dp(28)));
            item.setContentDescription(destination);
            item.setSelected(active);
            item.setFocusable(true);
            item.setOnClickListener(view -> openTab(destination));
            nav.addView(item, new LinearLayout.LayoutParams(0, -2, 1));
        }
        add(shell, nav, 0);
        setContentView(shell);
        connectionButton = null;
        repositoryButton = null;
        profileConnection = null;
        profileUsername = null;
        syncLabel = text("", 15, muted, false);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private void add(LinearLayout parent, View view, int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(top);
        parent.addView(view, params);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setMinHeight(dp(52));
        button.setTextColor(primary ? buttonInk : foreground);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec),
            surface(primary ? blue : panel, 14), null));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void openTab(String destination) {
        tab = destination;
        exercise = -1;
        switch (destination) {
            case "Learn":
                showModules();
                return;
            case "Practice":
                screen();
                add(root, text("Practice", 29, foreground, true), 0);
                if (!projectStarted()) {
                    add(root, button("Find a project in Learn →", true, this::showModules), 12);
                    break;
                }
                for (int i = 0; i < Exercises.TITLES.length; i++) {
                    final int index = i;
                    add(root, button(Exercises.TITLES[i], !complete(i), () -> showExercise(index)), 12);
                }
                break;
            case "Money":
                screen();
                add(root, text("Money", 29, foreground, true), 0);
                add(root, text("Career opportunities · Dortmund", 15, muted, false), 8);
                add(root, text("From the web app’s 14 Dec 2026 listings.", 13, muted, false), 12);
                addCompany(COMPANIES[0], "Software development",
                    "https://jobs.adesso-group.com/adesso-insurance-solutions/job/Dortmund-Werkstudent-in-Softwareentwicklung-%28all-genders%29-NW-44269/984017155/");
                addCompany(COMPANIES[1], "Software engineering",
                    "https://jobs.meinestadt.de/dortmund/standard?id=261010695");
                addCompany(COMPANIES[2], "Software development",
                    "https://jobs.fraunhofer.de/job/Dortmund-Werkstudent-Softwareentwicklung-%26amp%3B-Machine-Learning-%28all-genders%29-44147/1465429033/");
                break;
            case "Profile":
                showProfile();
                return;
            default:
                screen();
                break;
        }
        renderSync();
    }

    private boolean complete(int index) {
        return state.contains("pdp_solution" + index);
    }

    private void addCompany(String company, String role, String link) {
        LinearLayout listing = column();
        listing.setBackground(surface(panel, 16));
        listing.setPadding(dp(12), dp(6), dp(12), dp(8));
        add(root, listing, 12);
        add(listing, button(company + " · " + role, false, () -> open(link)), 0);
        CheckBox applied = new CheckBox(this);
        applied.setText("Application submitted");
        applied.setTextColor(foreground);
        applied.setContentDescription(company + ", application submitted");
        String key = "applied:" + company;
        applied.setChecked(state.getBoolean(key, false));
        applied.setOnCheckedChangeListener((view, checked) -> state.edit().putBoolean(key, checked).apply());
        add(listing, applied, 0);
    }

    private boolean projectStarted() {
        return state.getBoolean("library_started", false);
    }

    private void showModules() {
        tab = "Learn";
        learnPage = MODULES;
        exercise = -1;
        screen();
        add(root, text("Modules", 29, foreground, true), 0);
        add(root, button("Prinzipien der Programmierung →", true, this::showProjects), 18);
        add(root, text("Other modules", 20, foreground, true), 22);
        LinearLayout catalog = column();
        GradientDrawable catalogFrame = surface(panel, 18);
        catalogFrame.setStroke(dp(1), routeColor);
        catalog.setBackground(catalogFrame);
        catalog.setPadding(dp(16), 0, dp(16), 0);
        for (int i = 0; i < OTHER_MODULES.length; i++) {
            if (i > 0) {
                View divider = new View(this);
                divider.setBackgroundColor(routeColor);
                catalog.addView(divider, new LinearLayout.LayoutParams(-1, dp(1)));
            }
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(12), 0, dp(12));
            row.setMinimumHeight(dp(52));
            TextView title = text(OTHER_MODULES[i], 16, foreground, true);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
            titleParams.rightMargin = dp(8);
            row.addView(title, titleParams);
            row.addView(text("Coming later", 12, muted, false));
            add(catalog, row, 0);
        }
        add(root, catalog, 10);
        renderSync();
    }

    private void showProjects() {
        tab = "Learn";
        learnPage = PROJECTS;
        exercise = -1;
        screen();
        add(root, button("← Modules", false, this::showModules), 0);
        add(root, text("PdP projects", 29, foreground, true), 16);
        add(root, text("Library Management", 20, foreground, true), 20);
        add(root, text("Build a typed media catalogue in Haskell · 2 features", 15, muted, false), 6);
        add(root, button(projectStarted() ? "Open feature map →" : "Start project →", true, () -> {
            if (!projectStarted() && !state.edit().putBoolean("library_started", true).commit()) {
                syncLabel.setText("Could not save your project. Try again.");
                return;
            }
            showMap();
            sync();
        }), 12);
        add(root, syncLabel, 10);
        renderSync();
    }

    private void showMap() {
        tab = "Learn";
        learnPage = MAP;
        exercise = -1;
        screen();
        add(root, button("← Projects", false, this::showProjects), 0);
        TextView section = text("PDP · SHEET 3", 11, blue, true);
        section.setLetterSpacing(.10f);
        add(root, section, 12);
        add(root, text("Library Management", 29, foreground, true), 7);
        add(root, text("Build a typed media catalogue, one feature at a time.", 15, muted, false), 6);
        boolean[] completed = new boolean[Exercises.TITLES.length];
        int count = 0;
        for (int index = 0; index < Exercises.TITLES.length; index++) {
            completed[index] = complete(index);
            if (completed[index]) count++;
        }
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(completed.length);
        progress.setProgress(count);
        progress.setProgressTintList(ColorStateList.valueOf(count == completed.length ? green : blue));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(routeColor));
        progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        add(root, progress, 10);
        LinearLayout progressDetails = new LinearLayout(this);
        TextView status = text(count + "/" + completed.length + " features complete", 12, muted, false);
        progressDetails.addView(status, new LinearLayout.LayoutParams(0, -2, 1));
        progressDetails.addView(text(count * 100 / completed.length + "%", 12, muted, false));
        add(root, progressDetails, 4);
        PracticeMap map = new PracticeMap(this, completed, green, foreground, muted, this::showExercise);
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(-1, -2);
        mapParams.gravity = Gravity.CENTER_HORIZONTAL;
        mapParams.topMargin = dp(16);
        root.addView(map, mapParams);
        add(root, syncLabel, 8);
        repositoryButton = button("Open repository", false, () -> open(
            "https://github.com/" + Uri.encode(state.getString("login", ""))
                + "/" + Uri.encode(state.getString("repo", ""))));
        add(root, repositoryButton, 8);
        connectionButton = button("Retry sync", false, this::sync);
        add(root, connectionButton, 8);
        renderSync();
    }

    private void showProfile() {
        screen();
        add(root, text("Profile", 29, foreground, true), 0);
        add(root, text("Universität Bielefeld · Informatik", 15, muted, false), 8);
        FrameLayout identity = avatar(112, routeColor);
        identity.setContentDescription(avatarBitmap == null ? "Upload profile picture" : "Change profile picture");
        identity.setFocusable(true);
        identity.setOnClickListener(view -> pickProfilePhoto());
        NavigationIcon camera = new NavigationIcon(this, 5, buttonInk);
        camera.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        FrameLayout cameraBadge = new FrameLayout(this);
        cameraBadge.setBackground(surface(blue, 16));
        cameraBadge.addView(camera, new FrameLayout.LayoutParams(dp(19), dp(19), Gravity.CENTER));
        identity.addView(cameraBadge, new FrameLayout.LayoutParams(dp(32), dp(32),
            Gravity.BOTTOM | Gravity.END));
        LinearLayout.LayoutParams identityParams = new LinearLayout.LayoutParams(dp(112), dp(112));
        identityParams.gravity = Gravity.CENTER_HORIZONTAL;
        identityParams.topMargin = dp(20);
        root.addView(identity, identityParams);

        int features = 0;
        for (int i = 0; i < Exercises.TITLES.length; i++) if (complete(i)) features++;
        int applications = 0;
        for (String company : COMPANIES) if (state.getBoolean("applied:" + company, false)) applications++;
        LinearLayout counts = new LinearLayout(this);
        addProfileMetric(counts, features, "Features implemented");
        addProfileMetric(counts, projectStarted() ? 1 : 0, "Projects started");
        addProfileMetric(counts, applications, "Companies applied to");
        add(root, counts, 16);
        LinearLayout githubCard = column();
        githubCard.setBackground(surface(panel, 18));
        githubCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        add(root, githubCard, 24);
        add(githubCard, text("GitHub", 20, foreground, true), 0);
        profileConnection = text("Connected", 16, green, true);
        profileConnection.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        add(githubCard, profileConnection, 8);
        profileUsername = text("", 16, foreground, false);
        add(githubCard, profileUsername, 4);
        syncLabel = text("", 15, muted, false);
        add(githubCard, syncLabel, 6);
        connectionButton = button("Connect GitHub", true, this::connect);
        add(githubCard, connectionButton, 12);
        LinearLayout gmailCard = column();
        gmailCard.setBackground(surface(panel, 18));
        gmailCard.setPadding(dp(18), dp(16), dp(18), dp(16));
        add(root, gmailCard, 14);
        add(gmailCard, text("Gmail", 20, foreground, true), 0);
        add(gmailCard, text("Not connected · Gmail authorization isn’t configured for this build.",
            15, muted, false), 6);
        add(gmailCard, button("Open Gmail", false, () -> open("https://mail.google.com/")), 10);
        renderSync();
    }

    private FrameLayout avatar(int size, int ringColor) {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(surface(ringColor, size / 2));
        View picture;
        if (avatarBitmap != null) {
            ImageView image = new ImageView(this);
            image.setImageBitmap(avatarBitmap);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);
            image.setClipToOutline(true);
            picture = image;
        } else {
            TextView placeholder = text("UB", 32, foreground, true);
            placeholder.setGravity(Gravity.CENTER);
            picture = placeholder;
        }
        picture.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        picture.setBackground(surface(panel, size / 2));
        int inset = dp(size >= 100 ? 3 : 2);
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -1);
        params.setMargins(inset, inset, inset, inset);
        frame.addView(picture, params);
        return frame;
    }

    private void addProfileMetric(LinearLayout row, int value, String label) {
        LinearLayout metric = column();
        metric.setMinimumHeight(dp(82));
        metric.setPadding(dp(9), dp(9), dp(9), dp(9));
        metric.setBackground(surface(panel, 12));
        add(metric, text(String.valueOf(value), 24, foreground, true), 0);
        add(metric, text(label, 12, muted, false), 3);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, -1, 1);
        if (row.getChildCount() != 0) params.leftMargin = dp(8);
        row.addView(metric, params);
    }

    private void pickProfilePhoto() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("image/*");
        try {
            startActivityForResult(pick, PICK_PROFILE_PHOTO);
        } catch (ActivityNotFoundException ex) {
            Toast.makeText(this, "Image picker is unavailable.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_PROFILE_PHOTO || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri selectedPhoto = data.getData();
        worker.execute(() -> {
            try {
                profilePhoto.save(getContentResolver(), selectedPhoto);
                Bitmap updated = profilePhoto.load();
                main.post(() -> {
                    if (isDestroyed()) return;
                    avatarBitmap = updated;
                    if (tab.equals("Profile")) showProfile();
                });
            } catch (IOException | RuntimeException ex) {
                main.post(() -> {
                    if (!isDestroyed()) Toast.makeText(this, "Could not save the picture.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showExercise(int index) {
        exercise = index;
        stage = complete(index) ? 2 : 0;
        concept = 0;
        placed.clear();
        blockOrder.clear();
        for (int i = 0; i < Exercises.BLOCKS[index].length; i++) blockOrder.add(i);
        Collections.shuffle(blockOrder);
        renderExercise();
    }

    private void renderExercise() {
        int index = exercise;
        screen();
        add(root, button("←  Feature map", false, this::showMap), 0);
        add(root, text("Library Management · Sheet 3 · Exercise 1." + (index + 1),
            13, blue, true), 16);
        add(root, text(Exercises.TITLES[index], 29, foreground, true), 6);
        LinearLayout steps = new LinearLayout(this);
        String[] labels = {"Theory", "Theory quiz", "Practice"};
        for (int i = 0; i < labels.length; i++) {
            final int screenStage = i;
            Button step = button(labels[i], i == stage, () -> {
                stage = screenStage;
                renderExercise();
            });
            step.setEnabled(i <= stage || complete(index));
            steps.addView(step, new LinearLayout.LayoutParams(0, -2, 1));
        }
        add(root, steps, 14);
        if (stage == 0) showTheory(index);
        else if (stage == 1) showQuiz(index);
        else showFeature(index);
        add(root, syncLabel, 12);
        renderSync();
    }

    private void showTheory(int index) {
        String[][] cards = Exercises.THEORY[index];
        String[] card = cards[concept];
        add(root, text("Concept " + (concept + 1) + " of " + cards.length, 13, blue, true), 16);
        add(root, text(card[0], 20, foreground, true), 10);
        add(root, text(card[1], 16, muted, false), 6);
        add(root, code(card[2]), 10);
        add(root, button(concept + 1 == cards.length ? "Take theory quiz →" : "Next concept →", true, () -> {
            if (concept + 1 == cards.length) stage = 1;
            else concept++;
            renderExercise();
        }), 14);
        if (concept > 0) add(root, button("← Previous concept", false, () -> {
            concept--;
            renderExercise();
        }), 8);
    }

    private void showQuiz(int index) {
        add(root, text(Exercises.QUESTIONS[index], 19, foreground, true), 16);
        TextView feedback = text("", 15, muted, false);
        Button next = button("Start practice →", true, () -> {
            stage = 2;
            renderExercise();
        });
        next.setEnabled(complete(index));
        for (int i = 0; i < Exercises.OPTIONS[index].length; i++) {
            final boolean correct = i == Exercises.ANSWERS[index];
            add(root, button(Exercises.OPTIONS[index][i], false, () -> {
                feedback.setText(correct ? "Correct. Continue to the feature." : "Try another answer.");
                feedback.setTextColor(correct ? green : errorColor);
                next.setEnabled(correct || complete(index));
            }), 8);
        }
        add(root, feedback, 12);
        add(root, next, 10);
    }

    private TextView code(String value) {
        TextView snippet = text(value, 15, 0xffb5d8ff, false);
        snippet.setTypeface(Typeface.MONOSPACE);
        snippet.setPadding(dp(13), dp(12), dp(13), dp(12));
        snippet.setBackground(surface(panel, 12));
        return snippet;
    }

    private void showFeature(int index) {
        add(root, text(Exercises.PROMPTS[index], 16, foreground, false), 16);
        String[] blocks = Exercises.BLOCKS[index];
        List<String> selected = new ArrayList<>();
        for (int block : placed) selected.add(blocks[block]);
        String prefix = Exercises.PREFIXES[index];
        String assembled = (prefix + " " + String.join(" ", selected)).trim();
        if (complete(index)) {
            add(root, code(Exercises.source(index).trim()), 12);
            add(root, text("✓ Feature completed", 16, green, true), 10);
            return;
        }
        add(root, code(assembled.isEmpty() ? "Your Haskell code" : assembled), 12);
        add(root, text("Tap the blocks in order.", 15, muted, false), 10);
        for (int block : blockOrder) {
            if (placed.contains(block)) continue;
            add(root, button(blocks[block], false, () -> {
                placed.add(block);
                renderExercise();
            }), 6);
        }
        TextView result = text("", 15, errorColor, false);
        add(root, button("Check code", true, () -> {
            if (!placed.equals(java.util.Arrays.asList(0, 1, 2, 3))) {
                result.setText("Try again. Check the order and remove unnecessary blocks.");
                return;
            }
            if (!state.edit().putString("pdp_solution" + index, Exercises.source(index)).commit()) {
                result.setText("Could not save your feature. Try again.");
                return;
            }
            renderExercise();
            sync();
        }), 12);
        if (!placed.isEmpty()) add(root, button("Remove last block", false, () -> {
            placed.remove(placed.size() - 1);
            renderExercise();
        }), 8);
        add(root, result, 10);
    }

    private boolean pending(int index) {
        return !state.getString("pdp_solution" + index, "").equals(state.getString("pdp_uploaded" + index, ""));
    }

    private boolean connected() {
        return state.contains("token");
    }

    private void renderSync() {
        String githubAccount = state.getString("login", "");
        boolean inProfile = profileConnection != null;
        if (inProfile) {
            profileConnection.setVisibility(connected() ? View.VISIBLE : View.GONE);
            profileUsername.setText("@" + githubAccount);
            profileUsername.setVisibility(connected() ? View.VISIBLE : View.GONE);
            syncLabel.setVisibility(connected() ? View.GONE : View.VISIBLE);
        }
        int pendingCount = 0;
        for (int i = 0; i < Exercises.TITLES.length; i++) if (pending(i)) pendingCount++;
        if (signingIn) syncLabel.setText("Waiting for GitHub authorization…");
        else if (syncing) syncLabel.setText("Syncing with GitHub…");
        else if (!syncError.isEmpty()) syncLabel.setText(syncError
            + (pendingCount > 0 ? " " + pendingCount + " saved for upload." : ""));
        else if (!connected()) syncLabel.setText(pendingCount == 0
            ? "Connect GitHub in Profile to create the project repo and upload code."
            : pendingCount + " saved for upload. Connect GitHub in Profile.");
        else if (!projectStarted()) syncLabel.setText("Start Library Management in Learn to create its repo.");
        else if (pendingCount > 0) syncLabel.setText(pendingCount + " saved for upload.");
        else syncLabel.setText("Connected as " + state.getString("login", "") + " · Up to date");
        if (connectionButton != null) {
            boolean retryAvailable = connected() && !syncing && !syncError.isEmpty();
            if (inProfile) {
                connectionButton.setText(signingIn ? "View GitHub code" : "Connect GitHub");
                connectionButton.setVisibility(connected() ? View.GONE : View.VISIBLE);
                connectionButton.setEnabled(!signingIn || !currentCode.isEmpty());
            } else connectionButton.setVisibility(retryAvailable ? View.VISIBLE : View.GONE);
        }
        if (repositoryButton != null) repositoryButton.setVisibility(
            state.getBoolean("repoReady", false) ? View.VISIBLE : View.GONE);
    }

    private void connect() {
        if (signingIn) {
            showAuthorization();
            return;
        }
        if (connected()) {
            sync();
            return;
        }
        String clientId = state.getString("client", AppConfig.CLIENT_ID);
        if (!clientId.isEmpty()) {
            startSignIn(clientId);
            return;
        }
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setHint("Public Client ID");
        input.setContentDescription("Public GitHub OAuth Client ID");
        new AlertDialog.Builder(this).setTitle("Connect GitHub")
            .setMessage("Enter the public Client ID of your GitHub OAuth app with Device Flow enabled.")
            .setView(input)
            .setNeutralButton("GitHub setup", (dialog, which) -> open(
                "https://github.com/settings/applications/new"))
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", (dialog, which) -> startSignIn(input.getText().toString().trim()))
            .show();
    }

    private void startSignIn(String clientId) {
        if (!clientId.matches("[A-Za-z0-9_]{10,100}")) {
            syncError = "Enter a valid public GitHub OAuth Client ID.";
            renderSync();
            return;
        }
        signingIn = true;
        syncError = "";
        renderSync();
        worker.execute(() -> {
            try {
                JSONObject grant = github.start(clientId);
                if (grant.has("error")) {
                    String message = grant.optString("error").equals("device_flow_disabled")
                        ? "GitHub Device Flow is off. Enable it in the OAuth app’s settings, then try again."
                        : "GitHub rejected the sign-in request. Check the OAuth app’s settings.";
                    main.post(() -> endSignIn(message));
                    return;
                }
                grant.put("client_id", clientId);
                grant.put("deadline", System.currentTimeMillis() + grant.getLong("expires_in") * 1000L);
                github.savePending(grant);
                main.post(() -> {
                    if (isDestroyed()) return;
                    resumeGrant(grant);
                    showAuthorization();
                });
            } catch (GitHub.HttpError failure) {
                main.post(() -> endSignIn(failure.status == 404
                    ? "GitHub could not find this OAuth Client ID."
                    : "GitHub could not start sign-in (HTTP " + failure.status + ")."));
            } catch (Exception failure) {
                main.post(() -> endSignIn("Could not reach GitHub to start sign-in. Check your connection."));
            }
        });
    }

    private void restoreSignIn() {
        signingIn = true;
        renderSync();
        worker.execute(() -> {
            try {
                JSONObject grant = github.pending();
                main.post(() -> {
                    if (isDestroyed()) return;
                    if (grant == null) endSignIn("");
                    else resumeGrant(grant);
                });
            } catch (Exception failure) {
                main.post(() -> endSignIn("Could not restore the pending approval. Connect again."));
            }
        });
    }

    private void resumeGrant(JSONObject grant) {
        currentCode = grant.optString("user_code");
        renderSync();
        poll(grant.optString("client_id"), grant.optString("device_code"),
            Math.max(5, grant.optInt("interval", 5)), grant.optLong("deadline"));
    }

    private void showAuthorization() {
        if (currentCode.isEmpty() || (authorizationDialog != null && authorizationDialog.isShowing())) return;
        String code = currentCode;
        authorizationDialog = new AlertDialog.Builder(this).setTitle("Authorize on GitHub")
            .setMessage("Enter this code on GitHub: " + code
                + "\n\nApprove access as AG5, then switch back to UB Sololearn.")
            .setPositiveButton("Copy code and open GitHub", (dialog, which) -> {
                ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                    .setPrimaryClip(ClipData.newPlainText("GitHub device code", code));
                open("https://github.com/login/device");
            })
            .setNegativeButton("Close", null)
            .setNeutralButton("Cancel sign-in", (dialog, which) -> endSignIn("")).show();
    }

    private void poll(String clientId, String deviceCode, int interval, long deadline) {
        main.postDelayed(() -> {
            if (!signingIn || isDestroyed()) return;
            worker.execute(() -> {
            try {
                JSONObject grant = github.pending();
                if (grant == null) return;
                JSONObject response = grant.optJSONObject("approved");
                if (response == null && System.currentTimeMillis() >= deadline) {
                    main.post(() -> endSignIn("GitHub sign-in expired. Connect again for a new code."));
                    return;
                }
                if (response == null) {
                    response = github.poll(clientId, deviceCode);
                    if (response.has("access_token")) {
                        grant.put("approved", response);
                        github.savePending(grant);
                    }
                }
                if (response.has("access_token")) {
                    String token = response.getString("access_token");
                    String login = github.login(token);
                    String previous = state.getString("login", "");
                    if (!previous.isEmpty() && !previous.equalsIgnoreCase(login)) {
                        main.post(() -> endSignIn("Sign in to " + previous + " to restore your connection."));
                        return;
                    }
                    github.saveConnection(response, login, clientId);
                    main.post(() -> {
                        endSignIn("");
                        sync();
                    });
                    return;
                }
                String error = response.optString("error");
                if (error.equals("authorization_pending")) pollAgain(clientId, deviceCode, interval, deadline);
                else if (error.equals("slow_down")) {
                    pollAgain(clientId, deviceCode, Math.max(interval + 5, response.optInt("interval")), deadline);
                } else {
                    main.post(() -> endSignIn(error.equals("access_denied")
                        ? "GitHub authorization was declined." : "GitHub sign-in ended. Try connecting again."));
                }
            } catch (IOException ex) {
                if (System.currentTimeMillis() < deadline) pollAgain(clientId, deviceCode, interval + 5, deadline);
                else main.post(() -> endSignIn("Could not finish GitHub sign-in before the code expired."));
            } catch (Exception ex) {
                main.post(() -> endSignIn("Could not save GitHub sign-in on this phone. Connect again."));
            }
            });
        }, interval * 1000L);
    }

    private void pollAgain(String clientId, String deviceCode, int interval, long deadline) {
        main.post(() -> {
            if (!isDestroyed()) poll(clientId, deviceCode, interval, deadline);
        });
    }

    private void endSignIn(String message) {
        if (isDestroyed()) return;
        signingIn = false;
        currentCode = "";
        state.edit().remove("pendingAuth").remove("pendingAuthIv").apply();
        if (authorizationDialog != null) {
            authorizationDialog.dismiss();
            authorizationDialog = null;
        }
        syncError = message;
        renderSync();
    }

    private void sync() {
        if (isDestroyed() || syncing || signingIn || !connected() || !projectStarted()) {
            if (!isDestroyed()) renderSync();
            return;
        }
        boolean needsWork = !state.getBoolean("repoReady", false);
        for (int i = 0; i < Exercises.TITLES.length; i++) needsWork |= pending(i);
        if (!needsWork) {
            renderSync();
            return;
        }
        main.removeCallbacks(retry);
        syncing = true;
        syncError = "";
        renderSync();
        worker.execute(() -> {
            String failure = "";
            boolean transientFailure = false;
            try {
                String token = github.token();
                String repo = github.ensureRepo(state.getString("login", ""), state.getString("repo", ""), token);
                state.edit().putBoolean("repoReady", true).apply();
                for (int i = 0; i < Exercises.TITLES.length; i++) {
                    String solution = state.getString("pdp_solution" + i, "");
                    if (solution.isEmpty() || solution.equals(state.getString("pdp_uploaded" + i, ""))) continue;
                    github.upload(repo, token, i, solution);
                    state.edit().putString("pdp_uploaded" + i, solution).commit();
                }
            } catch (GitHub.HttpError error) {
                if (error.status == 401) {
                    state.edit().remove("token").remove("iv").apply();
                    failure = "GitHub authorization expired. Connect again.";
                } else {
                    failure = "GitHub sync failed (HTTP " + error.status + ").";
                    transientFailure = error.status >= 500 || error.status == 409 || error.status == 429;
                }
            } catch (IOException error) {
                failure = error.getMessage() != null && error.getMessage().startsWith("The practice repository")
                    ? error.getMessage() : "Could not reach GitHub. Sync will retry while the app is open.";
                transientFailure = !failure.startsWith("The practice repository");
            } catch (Exception error) {
                failure = "Could not sync with GitHub. Try again.";
            }
            final String message = failure;
            final boolean retryLater = transientFailure;
            main.post(() -> {
                if (isDestroyed()) return;
                syncing = false;
                syncError = message;
                renderSync();
                if (message.isEmpty()) {
                    for (int i = 0; i < Exercises.TITLES.length; i++) {
                        if (pending(i)) { sync(); break; }
                    }
                } else if (retryLater && resumed) main.postDelayed(retry, 30000);
            });
        });
    }

    private void open(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (android.content.ActivityNotFoundException ex) {
            new AlertDialog.Builder(this).setMessage("Open this address in a browser: " + url)
                .setPositiveButton("OK", null).show();
        }
    }
}

