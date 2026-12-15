package com.ub.sololearn;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

public final class MainActivity extends Activity {
    private static final String[] TABS = {"Work", "Learn", "Settings"};
    private static final int[] TAB_ICONS = {1, 2, 4};
    private static final String[] OTHER_MODULES = {
        "Mathematik I", "Formale Logik", "Robotik", "Data Science",
        "KI Part 1", "Rechnerarchitektur", "Computing Devices", "Datenbanken"
    };
    private static final int MODULES = 0;
    private static final int PROJECTS = 1;
    private static final int MAP = 2;
    private static final int PRACTICE = 3;
    private static final int BIG_PROJECT = 4;
    private static final int DEADLINES = 5;
    private String deadlineCategory = "Tests";
    // Nonnegative entries identify Learn projects. Negative entries identify Practice/Capstone.
    // Order matches the four exercise groups, without showing material references to the learner.
    private static final int[] PDP_PATH = {1,2,3,4,5,6,-2,7,8,9,10,-3,0,11,12,13,-4,14,15,16,17,-5,-1};
    private int selectedBigProject = 0;
    private Button bigRepositoryButton;
    private static final int PICK_PROFILE_PHOTO = 32;
    private static final String[] COMPANIES = {"adesso", "Capgemini", "Fraunhofer ISST"};
    private Typeface gamingFont;
    private Typeface codingFont;
    private boolean darkMode;
    private int settingsPage;
    private static final int SETTINGS_MAIN = 0, SETTINGS_CONNECTIONS = 1, SETTINGS_DISPLAY = 2, SETTINGS_QUICK_LINKS = 3;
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
    private final ExecutorService diagramWorker = Executors.newSingleThreadExecutor();
    private android.webkit.WebView theoryImage;
    private final Handler main = new Handler(Looper.getMainLooper());
    private SharedPreferences state;
    private GitHub github;
    private ProfilePhoto profilePhoto;
    private Bitmap avatarBitmap;
    private LinearLayout root;
    private ScrollView contentScroll;
    private LinearLayout screenShell;
    private TextView syncLabel;
    private LinearLayout learnLoginWarning;
    private TextView learnLoginTitle;
    private TextView learnLoginDetail;
    private TextView profileConnection;
    private TextView profileUsername;
    private Button connectionButton;
    private Button repositoryButton;
    private String tab = "Learn";
    private int learnPage = MODULES;
    private int selectedProject = 0;
    private int stage;
    private int stepIndex;
    private int exercise = -1;
    private Runnable backAction;
    private boolean syncing;
    private boolean syncAgain;
    private boolean progressSynced;
    private boolean signingIn;
    private String currentCode = "";
    private AlertDialog authorizationDialog;
    private boolean resumed;
    private String syncError = "";
    private final Runnable retry = this::sync;
    private TextView prepCountdown;
    private final Runnable countdownTick = this::updatePrepCountdown;
    private final java.util.ArrayList<TextView> eventClocks = new java.util.ArrayList<>();
    private final java.util.ArrayList<Long> eventDeadlines = new java.util.ArrayList<>();
    private final Runnable eventTick = this::updateEventClocks;
    private static final long PDP_PREP_DEADLINE = java.time.ZonedDateTime.of(2026, 12, 14, 14, 0, 0, 0, java.time.ZoneId.of("Europe/Berlin")).toInstant().toEpochMilli();

    @Override public void onCreate(Bundle saved) {
        state = getSharedPreferences("practice", MODE_PRIVATE);
        String display = state.getString("displayMode", "dark");
        darkMode = "system".equals(display)
            ? (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
            : !"light".equals(display);
        int themeId = getResources().getIdentifier(darkMode ? "AppTheme" : "AppThemeLight", "style", getPackageName());
        if (themeId != 0) setTheme(themeId);
        super.onCreate(saved);
        gamingFont = loadFont("oxanium", Typeface.create("sans-serif-condensed", Typeface.NORMAL));
        codingFont = loadFont("jetbrains_mono", Typeface.MONOSPACE);
        background = darkMode ? 0xff000000 : 0xfff7f9fc;
        panel = darkMode ? 0xff0e1725 : 0xffe6edf6;
        foreground = darkMode ? 0xfff5f5f5 : 0xff142237;
        muted = darkMode ? 0xffa0afc4 : 0xff475b73;
        blue = darkMode ? 0xff419eff : 0xff005cbd;
        green = darkMode ? 0xff84e34d : 0xff287916;
        errorColor = darkMode ? 0xffff9292 : 0xffad2828;
        buttonInk = darkMode ? 0xff021429 : 0xffffffff;
        routeColor = darkMode ? 0xff202f45 : 0xffc7d4e5;
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        int flags = getWindow().getDecorView().getSystemUiVisibility();
        int lightBars = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        getWindow().getDecorView().setSystemUiVisibility(darkMode ? flags & ~lightBars : flags | lightBars);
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
        String savedTab = saved == null ? "Learn" : saved.getString("tab", "Learn");
        openTab(savedTab);
        if (saved != null && tab.equals("Learn")) {
            int restoredPage = saved.getInt("learnPage", MODULES);
            selectedProject = Math.max(0, Math.min(Exercises.PROJECTS.length-1, saved.getInt("selectedProject", 0)));
            selectedBigProject = Math.max(0,Math.min(BigProjects.PROJECTS.length-1,saved.getInt("selectedBigProject",0)));
            if (restoredPage == BIG_PROJECT) showBigProject(selectedBigProject);
            else if (restoredPage == MAP) showMap();
            else if ("Practice".equals(savedTab) || restoredPage == PRACTICE) showPracticeHub();
            else if (restoredPage == PROJECTS) showProjects();
            else if (restoredPage == DEADLINES) {
                deadlineCategory = saved.getString("deadlineCategory", "Tests");
                showEvents();
            }
        }
        if (saved != null && tab.equals("Settings")) {
            int page = saved.getInt("settingsPage", SETTINGS_MAIN);
            if (page == SETTINGS_CONNECTIONS) showConnections();
            else if (page == SETTINGS_DISPLAY) showDisplay();
            else if (page == SETTINGS_QUICK_LINKS) showQuickLinks();
        }
        if (!connected() && state.contains("pendingAuth")) restoreSignIn();
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putString("tab", tab);
        out.putInt("learnPage", learnPage);
        out.putString("deadlineCategory", deadlineCategory);
        out.putInt("selectedProject", selectedProject);
        out.putInt("selectedBigProject", selectedBigProject);
        out.putInt("settingsPage", settingsPage);
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        updatePrepCountdown();
        updateEventClocks();
        sync();
    }

    @Override protected void onPause() {
        resumed = false;
        main.removeCallbacks(retry);
        main.removeCallbacks(countdownTick);
        main.removeCallbacks(eventTick);
        super.onPause();
    }

    @Override protected void onDestroy() {
        main.removeCallbacksAndMessages(null);
        worker.shutdownNow();
        diagramWorker.shutdownNow();
        clearTheoryImage();
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (backAction != null) backAction.run();
        else if (!tab.equals("Learn")) openTab("Learn");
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
        screen(null);
    }

    private void screen(Runnable navigateBack) {
        clearTheoryImage();
        main.removeCallbacks(countdownTick);
        main.removeCallbacks(eventTick);
        eventClocks.clear();
        eventDeadlines.clear();
        prepCountdown = null;
        backAction = navigateBack;
        ScrollView scroll = new ScrollView(this);
        contentScroll=scroll;
        scroll.setBackgroundColor(background);
        scroll.setFillViewport(true);
        root = column();
        root.setFocusableInTouchMode(true);
        root.setPadding(dp(20), dp(25), dp(20), dp(32));
        scroll.addView(root);
        LinearLayout shell = column();
        screenShell=shell;
        shell.setBackgroundColor(background);
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18), dp(10), dp(18), dp(10));
        if (navigateBack == null) {
            TextView logo = text("UB", 23, foreground, true);
            logo.setGravity(Gravity.CENTER);
            logo.setTypeface(Typeface.create("sans-serif-black", Typeface.NORMAL));
            logo.setLetterSpacing(-2f / 23f);
            logo.setIncludeFontPadding(false);
            GradientDrawable logoFrame = surface(background, 12);
            logoFrame.setStroke(dp(1), darkMode ? 0xff314967 : 0xffb4c6df);
            logo.setBackground(logoFrame);
            header.addView(logo, new LinearLayout.LayoutParams(dp(44), dp(44)));
        } else {
            FrameLayout back = new FrameLayout(this);
            NavigationIcon arrow = new NavigationIcon(this, 6, foreground);
            arrow.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            back.addView(arrow, new FrameLayout.LayoutParams(dp(25), dp(25), Gravity.CENTER));
            back.setContentDescription("Back");
            back.setFocusable(true);
            back.setOnClickListener(view -> navigateBack.run());
            header.addView(back, new LinearLayout.LayoutParams(dp(44), dp(44)));
        }
        TextView appTitle = text("UB Learn App", 21, foreground, true);
        appTitle.setGravity(Gravity.CENTER);
        appTitle.setSingleLine(true);
        appTitle.setTypeface(weightedFont(gamingFont, true));
        appTitle.setLetterSpacing(0.055f);
        header.addView(appTitle, new LinearLayout.LayoutParams(0, dp(44), 1));
        View headerBalance = new View(this);
        headerBalance.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        header.addView(headerBalance, new LinearLayout.LayoutParams(dp(44), dp(44)));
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
            LinearLayout item = column();
            item.setGravity(Gravity.CENTER);
            item.setMinimumHeight(dp(50));
            View icon = new NavigationIcon(this, TAB_ICONS[i], darkMode ? 0xffd0d6df : foreground);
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
        bigRepositoryButton = null;
        learnLoginWarning = null;
        learnLoginTitle = null;
        learnLoginDetail = null;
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

    private Typeface loadFont(String name, Typeface fallback) {
        try {
            int id = getResources().getIdentifier(name, "font", getPackageName());
            return id == 0 ? fallback : getResources().getFont(id);
        } catch (RuntimeException unavailable) {
            return fallback;
        }
    }

    private Typeface weightedFont(Typeface face, boolean bold) {
        if (android.os.Build.VERSION.SDK_INT >= 28)
            return Typeface.create(face, bold ? 700 : 400, false);
        return Typeface.create(face, bold ? Typeface.BOLD : Typeface.NORMAL);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setTypeface(weightedFont(size >= 20 ? gamingFont : codingFont, bold));
        return view;
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(15);
        button.setTypeface(weightedFont(gamingFont, true));
        button.setAllCaps(false);
        button.setMinHeight(dp(52));
        button.setTextColor(primary ? buttonInk : foreground);
        button.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec),
            surface(primary ? blue : panel, 14), null));
        button.setOnClickListener(view -> action.run());
        return button;
    }

    private void openTab(String destination) {
        if ("Profile".equals(destination)) destination = "Settings"; // restore older saved navigation state
        if ("Home".equals(destination) || "Practice".equals(destination) || "Events".equals(destination) || "Deadlines".equals(destination)) destination = "Learn";
        tab = destination;
        exercise = -1;
        switch (destination) {
            case "Learn":
                showModules();
                return;
            case "Work":
                screen();
                add(root, text("Work", 29, foreground, true), 0);
                add(root, text("Career opportunities · Dortmund", 15, muted, false), 8);
                add(root, text("From the web app’s 14 Dec 2026 listings.", 13, muted, false), 12);
                addCompany(COMPANIES[0], "Software development",
                    "https://jobs.adesso-group.com/adesso-insurance-solutions/job/Dortmund-Werkstudent-in-Softwareentwicklung-%28all-genders%29-NW-44269/984017155/");
                addCompany(COMPANIES[1], "Software engineering",
                    "https://jobs.meinestadt.de/dortmund/standard?id=261010695");
                addCompany(COMPANIES[2], "Software development",
                    "https://jobs.fraunhofer.de/job/Dortmund-Werkstudent-Softwareentwicklung-%26amp%3B-Machine-Learning-%28all-genders%29-44147/1465429033/");
                break;
            case "Settings":
                showSettings();
                return;
            default:
                showModules();
                return;
        }
        renderSync();
    }

    private static final java.time.ZoneId EVENT_ZONE = java.time.ZoneId.of("Europe/Berlin");
    private static final java.time.format.DateTimeFormatter EVENT_INPUT =
        java.time.format.DateTimeFormatter.ofPattern("uuuu-MM-dd HH:mm").withResolverStyle(java.time.format.ResolverStyle.STRICT);
    private static final java.time.format.DateTimeFormatter EVENT_DATE =
        java.time.format.DateTimeFormatter.ofPattern("EEE, dd MMM uuuu", java.util.Locale.ENGLISH);
    private static final java.time.format.DateTimeFormatter EVENT_TIME =
        java.time.format.DateTimeFormatter.ofPattern("HH:mm");
    private static long eventMillis(String value) {
        return java.time.LocalDateTime.parse(value.trim(), EVENT_INPUT).atZone(EVENT_ZONE).toInstant().toEpochMilli();
    }
    private static String eventInput(long millis) {
        return EVENT_INPUT.format(java.time.Instant.ofEpochMilli(millis).atZone(EVENT_ZONE));
    }
    private org.json.JSONArray events() {
        try {
            if (state.contains("study_events")) {
                org.json.JSONArray saved = new org.json.JSONArray(state.getString("study_events","[]"));
                if (!state.getBoolean("pdp_prep_1400_migrated",false)) {
                    for (int i=0;i<saved.length();i++) {
                        JSONObject event=saved.optJSONObject(i);
                        if (event!=null && "pdp-fp-test-20261214".equals(event.optString("id"))
                                && event.optLong("prep")==PDP_PREP_DEADLINE-30L*60000L)
                            event.put("prep",PDP_PREP_DEADLINE);
                    }
                    state.edit().putString("study_events",saved.toString()).putBoolean("pdp_prep_1400_migrated",true).commit();
                }
                return saved;
            }
            JSONObject test = new JSONObject().put("id","pdp-fp-test-20261214")
                .put("title","PdP · Functional programming test").put("type","Test")
                .put("location","Universität Bielefeld · Hörsaal Y-0-111")
                .put("start",eventMillis("2026-12-14 16:00"))
                .put("end",eventMillis("2026-12-14 17:15"))
                .put("prep",PDP_PREP_DEADLINE).put("estimatedEnd",true);
            org.json.JSONArray list = new org.json.JSONArray().put(test);
            state.edit().putString("study_events",list.toString()).putBoolean("pdp_prep_1400_migrated",true).commit();
            return list;
        } catch (Exception invalid) { return new org.json.JSONArray(); }
    }
    private boolean saveEventList(org.json.JSONArray list) {
        if (state.edit().putString("study_events",list.toString()).commit()) return true;
        Toast.makeText(this,"Could not save event.",Toast.LENGTH_SHORT).show();
        return false;
    }
    private void updateEventClocks() {
        main.removeCallbacks(eventTick);
        long now = System.currentTimeMillis();
        for (int i=0;i<eventClocks.size();i++) {
            long left = eventDeadlines.get(i)-now;
            eventClocks.get(i).setText(left<=0 ? "0 min · Time to prepare" : ((left+59999L)/60000L)+" min remaining");
        }
        if (resumed && !eventClocks.isEmpty()) main.postDelayed(eventTick,1000L);
    }
    private String eventCategory(JSONObject event) {
        String type = event.optString("type","").trim().toLowerCase(java.util.Locale.ROOT);
        if (type.contains("exam") || type.contains("klausur") || type.contains("prüfung")) return "Exams";
        if (type.contains("test")) return "Tests";
        return "Submissions";
    }

    private void addDeadlineOverview() {
        add(root,text("Deadlines",24,foreground,true),0);
        org.json.JSONArray list=events();
        long now=System.currentTimeMillis();
        for(String category:new String[]{"Submissions","Tests","Exams"}) {
            int upcoming=0;
            for(int i=0;i<list.length();i++) {
                JSONObject event=list.optJSONObject(i);
                if(event!=null && event.optLong("end")>=now && category.equals(eventCategory(event))) upcoming++;
            }
            final String selected=category;
            settingsRow(category,upcoming+" upcoming",() -> {
                deadlineCategory=selected;
                showEvents();
            });
        }
    }

    private void showEvents() {
        tab="Learn";
        learnPage=DEADLINES;
        exercise=-1;
        screen(this::showModules);
        add(root,text(deadlineCategory,29,foreground,true),0);
        add(root,text("Deadlines",15,muted,false),6);
        add(root,button("+ Add "+("Submissions".equals(deadlineCategory)?"submission":"Tests".equals(deadlineCategory)?"test":"exam"),true,() -> editEvent(null)),14);
        org.json.JSONArray list=events();
        java.util.ArrayList<JSONObject> ordered=new java.util.ArrayList<>();
        for(int i=0;i<list.length();i++) { JSONObject e=list.optJSONObject(i); if(e!=null && deadlineCategory.equals(eventCategory(e))) ordered.add(e); }
        ordered.sort((a,b) -> Long.compare(a.optLong("start"),b.optLong("start")));
        long now=System.currentTimeMillis();
        boolean upcoming=false, past=false;
        for(JSONObject e:ordered) if(e.optLong("end")>=now) {
            if(!upcoming) {add(root,text("Upcoming",20,foreground,true),20);upcoming=true;}
            addEventCard(e,now);
        }
        if(!upcoming) add(root,text("No upcoming "+deadlineCategory.toLowerCase(java.util.Locale.ROOT)+".",15,muted,false),18);
        for(int i=ordered.size()-1;i>=0;i--) {
            JSONObject e=ordered.get(i);
            if(e.optLong("end")>=now) continue;
            if(!past) {add(root,text("Past events",20,foreground,true),20);past=true;}
            addEventCard(e,now);
        }
        updateEventClocks();
        renderSync();
    }
    private void addEventCard(JSONObject e,long now) {
        LinearLayout tile=column();
        tile.setBackground(surface(panel,16));
        tile.setPadding(dp(16),dp(14),dp(16),dp(14));
        long start=e.optLong("start"), end=e.optLong("end"), prep=e.optLong("prep");
        java.time.ZonedDateTime from=java.time.Instant.ofEpochMilli(start).atZone(EVENT_ZONE);
        java.time.ZonedDateTime to=java.time.Instant.ofEpochMilli(end).atZone(EVENT_ZONE);
        add(tile,text(e.optString("type","Event").toUpperCase(java.util.Locale.ROOT),12,blue,true),0);
        add(tile,text(e.optString("title"),20,foreground,true),5);
        String endLabel=from.toLocalDate().equals(to.toLocalDate())?EVENT_TIME.format(to):EVENT_DATE.format(to)+" "+EVENT_TIME.format(to);
        add(tile,text(EVENT_DATE.format(from)+" · "+EVENT_TIME.format(from)+"–"+endLabel+(e.optBoolean("estimatedEnd")?" (expected end)":""),15,foreground,false),6);
        if(!e.optString("location").isEmpty()) add(tile,text(e.optString("location"),14,muted,false),4);
        if(prep>0 && end>=now) {
            TextView counter=text("",26,darkMode?0xffff4545:0xffc90000,true);
            eventClocks.add(counter);eventDeadlines.add(prep);
            add(tile,counter,8);
            add(tile,text("Prepare at "+EVENT_INPUT.format(java.time.Instant.ofEpochMilli(prep).atZone(EVENT_ZONE)),13,muted,false),2);
        } else if(end<now) add(tile,text("Past",13,muted,false),6);
        else if(start<=now) add(tile,text("In progress",13,green,true),6);
        add(tile,button("Edit event",false,() -> editEvent(e)),8);
        add(root,tile,10);
    }
    private android.widget.EditText eventField(LinearLayout form,String label,String initial,String hint) {
        add(form,text(label,13,foreground,true),9);
        android.widget.EditText field=new android.widget.EditText(this);
        field.setSingleLine(true);field.setTextColor(foreground);field.setHintTextColor(muted);
        field.setTextSize(15);field.setHint(hint);field.setText(initial);
        add(form,field,2);return field;
    }
    private void editEvent(JSONObject existing) {
        final boolean editing=existing!=null;
        ScrollView scroll=new ScrollView(this);
        LinearLayout form=column();form.setPadding(dp(20),dp(8),dp(20),dp(16));scroll.addView(form);
        android.widget.EditText title=eventField(form,"Title",editing?existing.optString("title"):"","e.g. Mathematics exam");
        String eventType = "Submissions".equals(deadlineCategory)?"Submission":"Tests".equals(deadlineCategory)?"Test":"Exam";
        add(form,text("Category: "+deadlineCategory,14,muted,false),6);
        android.widget.EditText location=eventField(form,"Location",editing?existing.optString("location"):"","Campus / room");
        final boolean submission = "Submissions".equals(deadlineCategory);
        android.widget.EditText start=eventField(form,submission?"Due (German time)":"Start (German time)",editing?eventInput(existing.optLong("start")):"","YYYY-MM-DD HH:mm");
        android.widget.EditText end=eventField(form,submission?"End (optional)":"End (German time)",editing?eventInput(existing.optLong("end")):"","YYYY-MM-DD HH:mm");
        android.widget.EditText prep=eventField(form,"Prepare at (optional)",editing&&existing.optLong("prep")>0?eventInput(existing.optLong("prep")):"","YYYY-MM-DD HH:mm");
        CheckBox estimated=new CheckBox(this);estimated.setText("End time is estimated");estimated.setTextColor(foreground);estimated.setChecked(editing&&existing.optBoolean("estimatedEnd"));add(form,estimated,6);
        AlertDialog.Builder builder=new AlertDialog.Builder(this).setTitle(editing?"Edit event":"Add event").setView(scroll).setPositiveButton("Save",null).setNegativeButton("Cancel",null);
        if(editing) builder.setNeutralButton("Delete",(dialog,which)->new AlertDialog.Builder(this).setTitle("Delete event?").setMessage(existing.optString("title")).setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,w)->{
            org.json.JSONArray old=events(), next=new org.json.JSONArray();
            for(int i=0;i<old.length();i++) {JSONObject e=old.optJSONObject(i);if(e!=null&&!existing.optString("id").equals(e.optString("id")))next.put(e);}
            if(saveEventList(next))showEvents();
        }).show());
        AlertDialog dialog=builder.create();dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v->{
            try {
                String name=title.getText().toString().trim();if(name.isEmpty()){title.setError("Enter a title");return;}
                long from=eventMillis(start.getText().toString());
                String ending=end.getText().toString().trim();
                long to=submission && ending.isEmpty()?from:eventMillis(ending);
                if(to<from){end.setError("End must be after start");return;}
                String pre=prep.getText().toString().trim();long ready=pre.isEmpty()?0:eventMillis(pre);
                if(ready>from){prep.setError("Preparation must be before start");return;}
                String id=editing?existing.optString("id"):UUID.randomUUID().toString();
                JSONObject record=new JSONObject().put("id",id).put("title",name).put("type",eventType)
                    .put("location",location.getText().toString().trim()).put("start",from).put("end",to).put("prep",ready).put("estimatedEnd",estimated.isChecked());
                org.json.JSONArray old=events(),next=new org.json.JSONArray();
                for(int i=0;i<old.length();i++){JSONObject e=old.optJSONObject(i);if(e!=null&&!id.equals(e.optString("id")))next.put(e);}
                next.put(record);if(saveEventList(next)){dialog.dismiss();showEvents();}
            } catch(Exception invalid){Toast.makeText(this,"Use valid dates: YYYY-MM-DD HH:mm",Toast.LENGTH_LONG).show();}
        });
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
        applied.setTypeface(weightedFont(codingFont, false));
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
        addDeadlineOverview();
        add(root, text("Learn", 24, foreground, true), 24);
        addLearnLoginWarning();
        addProgressSyncControls();
        LinearLayout pdp = column();
        pdp.setPadding(dp(16), dp(14), dp(16), dp(14));
        pdp.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec), surface(panel, 16), null));
        LinearLayout pdpRow = new LinearLayout(this);
        pdpRow.setGravity(Gravity.CENTER_VERTICAL);
        int pdpDone = pdpPathCompleted();
        int pdpStatus = moduleStatusColor(pdpDone, PDP_PATH.length);
        TextView pdpTitle = text("Prinzipien der Programmierung", 17, pdpStatus, true);
        pdpRow.addView(pdpTitle, new LinearLayout.LayoutParams(0, -2, 1));
        pdpRow.addView(text(pdpDone + "/" + PDP_PATH.length, 16, pdpStatus, true));
        pdpRow.addView(text("  ›", 24, pdpStatus, false));
        add(pdp, pdpRow, 0);
        add(pdp, text("Projects completed", 12, muted, false), 4);
        pdp.setContentDescription("Prinzipien der Programmierung, " + pdpPathCompleted() + " of " + PDP_PATH.length + " projects completed");
        pdp.setFocusable(true);
        pdp.setOnClickListener(v -> showProjects());
        add(root, pdp, 18);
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
            int moduleDone = 0;
            int moduleTotal = 0; // No projects implemented in these modules yet.
            int statusColor = moduleStatusColor(moduleDone, moduleTotal);
            TextView title = text(OTHER_MODULES[i], 16, statusColor, true);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(0, -2, 1);
            titleParams.rightMargin = dp(8);
            row.addView(title, titleParams);
            TextView count = text(moduleDone + "/" + moduleTotal, 16, statusColor, true);
            count.setContentDescription(moduleDone + " of " + moduleTotal + " projects currently available in the app");
            row.addView(count);
            if (moduleTotal == 0) row.setAlpha(0.65f);
            add(catalog, row, 0);
        }
        add(root, catalog, 10);
        add(root, text("Counts reflect projects available in UB Learn App.", 12, muted, false), 8);
        renderSync();
    }

    private void addLearnLoginWarning() {
        learnLoginWarning = column();
        learnLoginWarning.setPadding(dp(16), dp(12), dp(16), dp(12));
        int warning = darkMode ? 0xffffc66b : 0xff8a4c00;
        GradientDrawable tile = surface(darkMode ? 0xff302415 : 0xfffff1d8, 14);
        tile.setStroke(dp(1), warning);
        learnLoginWarning.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffb74d), tile, null));
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        learnLoginTitle = text("GitHub not connected", 17, warning, true);
        row.addView(learnLoginTitle, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(text("›", 24, warning, true));
        add(learnLoginWarning, row, 0);
        learnLoginDetail = text("Connect to sync your study progress.", 13, warning, false);
        add(learnLoginWarning, learnLoginDetail, 4);
        learnLoginWarning.setFocusable(true);
        learnLoginWarning.setOnClickListener(v -> connect());
        add(root, learnLoginWarning, 0);
        // Spacing belongs to the warning so it disappears together with the warning.
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) learnLoginWarning.getLayoutParams();
        params.bottomMargin = dp(14);
        learnLoginWarning.setLayoutParams(params);
        updateLearnLoginWarning();
    }

    private void updateLearnLoginWarning() {
        if (learnLoginWarning == null) return;
        boolean loggedIn = connected();
        learnLoginWarning.setVisibility(loggedIn ? View.GONE : View.VISIBLE);
        if (loggedIn) return;
        String title = signingIn ? "GitHub authorization pending" : "GitHub not connected";
        String detail = signingIn
            ? (currentCode.isEmpty() ? "Starting sign-in…" : "Tap to view your authorization code.")
            : (!syncError.isEmpty() ? syncError + " Tap to retry." : "Tap to connect and sync your study progress.");
        learnLoginTitle.setText(title);
        learnLoginDetail.setText(detail);
        learnLoginWarning.setContentDescription(title + ". " + detail);
        learnLoginWarning.setEnabled(!signingIn || !currentCode.isEmpty());
    }

    private void showPracticeHub() {
        showProjects();
    }

    private boolean pathComplete(int entry) {
        if (entry>=0) return projectCompletedFeatures(entry)==Exercises.PROJECTS[entry].features.length;
        BigProjects.Project data=BigProjects.PROJECTS[-entry-1];
        return bigCount(data)==data.blocks.length;
    }

    private boolean practiceSkipped(BigProjects.Project data) {
        return data.skippable() && state.getBoolean(data.skipKey(),false);
    }

    private boolean pathPassable(int entry) {
        return pathComplete(entry) || (entry<0 && practiceSkipped(BigProjects.PROJECTS[-entry-1]));
    }

    private void skipPractice(int p) {
        BigProjects.Project data=BigProjects.PROJECTS[p];
        if (!data.skippable() || !bigUnlocked(p)) return;
        if (!state.edit().putBoolean(data.skipKey(),true).commit()) {
            Toast.makeText(this,"Could not save skip status.",Toast.LENGTH_SHORT).show();
            return;
        }
        showProjects();
        Toast.makeText(this,"Practice skipped. You can return later.",Toast.LENGTH_SHORT).show();
        sync();
    }

    private int pdpPathCompleted() {
        int count=0;
        for (int entry:PDP_PATH) if (pathComplete(entry)) count++;
        return count;
    }

    private boolean pathUnlocked(int entry) {
        for (int previous:PDP_PATH) {
            if (previous==entry) return true;
            if (!pathPassable(previous)) return false;
        }
        return false;
    }

    private boolean bigUnlocked(int p) { return pathUnlocked(-p-1); }

    private void addBigProjectCard(int p) {
        BigProjects.Project data=BigProjects.PROJECTS[p];
        int done=bigCount(data), total=data.blocks.length;
        boolean unlocked=bigUnlocked(p);
        LinearLayout tile=column();
        tile.setPadding(dp(16),dp(14),dp(16),dp(14));
        GradientDrawable frame=surface(panel,16);
        frame.setStroke(dp(1),unlocked?blue:routeColor);
        tile.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec),frame,null));
        tile.setFocusable(unlocked);
        tile.setEnabled(unlocked);
        if (unlocked) tile.setOnClickListener(v -> startBigProject(p));
        else tile.setAlpha(.46f);
        add(tile,text(p==0?"CAPSTONE":"PRACTICE",12,unlocked?blue:muted,true),0);
        add(tile,text(data.title+(unlocked?"  ›":"  🔒"),21,foreground,true),5);
        add(tile,text(data.goal,14,muted,false),5);
        add(tile,text(data.lines(done)+"/"+data.lines(total)+" lines · "+done+"/"+total+" steps",13,done==total?green:muted,false),8);
        add(tile,progressBar(done,total),5);
        if (unlocked && data.skippable() && done<total) {
            if (practiceSkipped(data)) add(tile,text("Skipped · resume whenever you like",13,muted,true),8);
            else add(tile,button("Skip practice for now",false,() -> skipPractice(p)),8);
        }
        add(root,tile,14);
    }

    private void addNextPathButton(int entry) {
        if (!pathPassable(entry)) return;
        for (int i=0;i<PDP_PATH.length-1;i++) {
            if (PDP_PATH[i]!=entry) continue;
            final int next=PDP_PATH[i+1];
            if (pathUnlocked(next)) add(root,button("Next project →",true,() -> {
                if (next>=0) startProject(next); else startBigProject(-next-1);
            }),14);
            return;
        }
    }

    private int bigCount(BigProjects.Project data) {
        return Math.max(0,Math.min(data.blocks.length,state.getInt(data.countKey(),0)));
    }

    private void startBigProject(int p) {
        if (!bigUnlocked(p)) { Toast.makeText(this,"Finish the previous project first.",Toast.LENGTH_SHORT).show(); return; }
        BigProjects.Project data=BigProjects.PROJECTS[p];
        if (!state.edit().putBoolean(data.startKey(),true).commit()) {
            Toast.makeText(this,"Could not save your project.",Toast.LENGTH_SHORT).show();
            return;
        }
        showBigProject(p);
        sync();
    }

    private void scrollToBlank(TextView editor,int offset) {
        final ScrollView scroll=contentScroll;
        editor.post(() -> {
            if (editor.getLayout()==null) return;
            int line=editor.getLayout().getLineForOffset(offset);
            scroll.smoothScrollTo(0,Math.max(0,editor.getTop()+editor.getTotalPaddingTop()
                +editor.getLayout().getLineTop(line)-dp(72)));
        });
    }

    private void showBigProject(int p) {
        if (!bigUnlocked(p)) { showProjects(); return; }
        selectedBigProject=p;
        tab="Learn";
        learnPage=BIG_PROJECT;
        exercise=-1;
        screen(this::showProjects);
        BigProjects.Project data=BigProjects.PROJECTS[p];
        int done=bigCount(data), total=data.blocks.length;
        add(root,text(data.title,23,foreground,true),0);
        add(root,text(data.goal,15,muted,false),6);
        add(root,text(done+"/"+total+" blanks · "+data.lines(done)+"/"+data.lines(total)+" lines",13,muted,false),6);
        add(root,progressBar(done,total),5);
        if (done==total) {
            add(root,text("✓ Project complete",17,green,true),10);
            addNextPathButton(-p-1);
        } else if (data.skippable()) {
            if (practiceSkipped(data)) {
                add(root,text("Skipped · progress preserved",14,muted,true),8);
                addNextPathButton(-p-1);
            } else add(root,button("Skip practice for now",false,() -> skipPractice(p)),8);
        }
        bigRepositoryButton=button("Open project repository",false,() -> open("https://github.com/"+Uri.encode(state.getString("login",""))+"/"+Uri.encode(data.repoName())));
        add(root,bigRepositoryButton,8);
        add(root,syncLabel,6);
        connectionButton=button("Retry sync",false,this::sync);
        add(root,connectionButton,6);
        add(root,text(data.filename,12,muted,true),12);

        // A single continuous source file. Future blanks stay visible but locked.
        android.text.SpannableStringBuilder document=new android.text.SpannableStringBuilder();
        int activeStart=-1, activeEnd=-1;
        for (int i=0;i<total;i++) {
            BigProjects.Block block=data.blocks[i];
            int marker=block.template.indexOf("{{}}");
            document.append(block.template.substring(0,marker));
            int from=document.length();
            document.append(i<done?block.right:"____");
            int to=document.length();
            if (i<done) {
                document.setSpan(new android.text.style.ForegroundColorSpan(green),from,to,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            } else {
                document.setSpan(new android.text.style.ForegroundColorSpan(i==done?buttonInk:muted),from,to,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                if (i==done) {
                    activeStart=from; activeEnd=to;
                    document.setSpan(new android.text.style.BackgroundColorSpan(blue),from,to,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                    document.setSpan(new android.text.style.StyleSpan(Typeface.BOLD),from,to,android.text.Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                }
            }
            document.append(block.template.substring(marker+4)).append("\n");
        }
        TextView editor=code("");
        editor.setTextSize(13);
        editor.setPadding(dp(9),dp(12),dp(9),dp(12));
        editor.setText(document,TextView.BufferType.SPANNABLE);
        editor.setTextIsSelectable(false);
        add(root,editor,4);
        if (done<total) {
            final int blankStart=activeStart,blankEnd=activeEnd;
            final BigProjects.Block block=data.blocks[done];
            LinearLayout dock=column();
            dock.setPadding(dp(12),dp(8),dp(12),dp(8));
            GradientDrawable dockBackground=surface(panel,0);
            dockBackground.setStroke(dp(1),routeColor);
            dock.setBackground(dockBackground);
            // Put choices below the scroll area so they remain visible while dragging.
            screenShell.addView(dock,screenShell.indexOfChild(contentScroll)+1,new LinearLayout.LayoutParams(-1,-2));
            LinearLayout heading=new LinearLayout(this);
            heading.setGravity(Gravity.CENTER_VERTICAL);
            heading.addView(text("Blank "+(done+1)+"/"+total,13,blue,true),new LinearLayout.LayoutParams(0,-2,1));
            TextView jump=text("Find blank ↑",12,blue,true);
            jump.setPadding(dp(8),dp(5),dp(4),dp(5));
            jump.setOnClickListener(v -> scrollToBlank(editor,blankStart));
            heading.addView(jump);
            add(dock,heading,0);
            add(dock,text(block.prompt,13,foreground,false),3);
            TextView feedback=text("Drag to the blue blank, or tap a choice.",11,muted,false);
            final boolean[] accepted={false};
            java.util.function.Consumer<String> choose=value -> {
                if (accepted[0] || bigCount(data)!=done) return;
                if (!block.right.equals(value)) {
                    feedback.setTextColor(errorColor);
                    feedback.setText("Try again.");
                    return;
                }
                if (!state.edit().putInt(data.countKey(),done+1).putBoolean(data.startKey(),true).commit()) {
                    feedback.setTextColor(errorColor);
                    feedback.setText("Could not save. Try again.");
                    return;
                }
                accepted[0]=true;
                // The next blank becomes active in the same full-file editor.
                showBigProject(p);
                Toast.makeText(this,"Correct — saved for GitHub",Toast.LENGTH_SHORT).show();
                sync();
            };
            editor.setOnDragListener((v,event) -> {
                switch (event.getAction()) {
                    case android.view.DragEvent.ACTION_DRAG_STARTED:
                        return event.getClipDescription()!=null && event.getClipDescription().hasMimeType("text/plain");
                    case android.view.DragEvent.ACTION_DROP:
                        android.text.Layout layout=editor.getLayout();
                        if (layout==null) return false;
                        int y=(int)event.getY()-editor.getTotalPaddingTop();
                        int line=layout.getLineForVertical(y);
                        int first=layout.getLineForOffset(blankStart),last=layout.getLineForOffset(blankEnd);
                        if (line<first || line>last) {
                            feedback.setText("Drop on the blue blank.");
                            scrollToBlank(editor,blankStart);
                            return true;
                        }
                        if (event.getClipData()!=null && event.getClipData().getItemCount()>0) {
                            CharSequence value=event.getClipData().getItemAt(0).getText();
                            if (value!=null) choose.accept(value.toString());
                        }
                        return true;
                    default: return true;
                }
            });
            String[] options=done%2==0?new String[]{block.right,block.wrong}:new String[]{block.wrong,block.right};
            for (String option:options) {
                TextView choice=code(option);
                choice.setTextSize(13);
                choice.setPadding(dp(10),dp(8),dp(10),dp(8));
                GradientDrawable optionFrame=surface(background,8);
                optionFrame.setStroke(dp(1),routeColor);
                choice.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec),optionFrame,null));
                choice.setFocusable(true);
                choice.setOnClickListener(v -> choose.accept(option));
                choice.setOnLongClickListener(v -> {
                    if (accepted[0]) return false;
                    return v.startDragAndDrop(ClipData.newPlainText("Code choice",option),new View.DragShadowBuilder(v),null,0);
                });
                add(dock,choice,5);
            }
            add(dock,feedback,4);
            scrollToBlank(editor,blankStart);
        }
        renderSync();
    }

    private int moduleStatusColor(int completed, int total) {
        if (total <= 0) return muted;
        return completed >= total ? green : errorColor;
    }

    private int projectCompletedFeatures(int project) {
        int count=0;
        for (int i : Exercises.PROJECTS[project].features) if (complete(i)) count++;
        return count;
    }

    private boolean projectHasStarted(int project) {
        if (project == 0 && projectStarted()) return true;
        if (state.getBoolean("pdp_project_started:" + Exercises.PROJECTS[project].id, false)) return true;
        for (int i : Exercises.PROJECTS[project].features) if (stepComplete(i, 0)) return true;
        return false;
    }

    private int startedProjects() {
        int count=0;
        for (int entry:PDP_PATH) {
            if (entry>=0 && projectHasStarted(entry)) count++;
            if (entry<0 && state.getBoolean(BigProjects.PROJECTS[-entry-1].startKey(),false)) count++;
        }
        return count;
    }

    private int pdpCompletedProjects() {
        int count=0;
        for (int entry:PDP_PATH)
            if (entry>=0 && pathComplete(entry)) count++;
        return count;
    }

    private boolean projectUnlocked(int p) { return pathUnlocked(p); }

    private void startProject(int p) {
        if (!projectUnlocked(p)) {
            Toast.makeText(this, "Finish the previous projects first.", Toast.LENGTH_SHORT).show();
            return;
        }
        SharedPreferences.Editor editor=state.edit().putBoolean("pdp_project_started:" + Exercises.PROJECTS[p].id, true);
        if (p==0) editor.putBoolean("library_started", true);
        if (!editor.commit()) {
            Toast.makeText(this, "Could not save your project. Try again.", Toast.LENGTH_SHORT).show();
            return;
        }
        selectedProject=p;
        showMap();
        sync();
    }

    private void updatePrepCountdown() {
        main.removeCallbacks(countdownTick);
        if (prepCountdown == null) return;
        long remaining = PDP_PREP_DEADLINE - System.currentTimeMillis();
        if (remaining <= 0) {
            prepCountdown.setText("0 min · Time to prepare");
            return;
        }
        long minutes = (remaining + 59999L) / 60000L;
        prepCountdown.setText(minutes + " min remaining");
        if (resumed) main.postDelayed(countdownTick, Math.max(100L, remaining % 60000L + 50L));
    }

    private void addPrepCountdown() {
        // This is a one-off test appointment, not a daily repeating deadline.
        if (System.currentTimeMillis() >= eventMillis("2026-12-14 17:15")) return;
        LinearLayout notice = column();
        notice.setPadding(dp(16), dp(12), dp(16), dp(12));
        notice.setBackground(surface(panel, 14));
        add(notice, text("FP test · Monday, 14 December", 14, foreground, true), 0);
        prepCountdown = text("", 30, darkMode ? 0xffff4545 : 0xffc90000, true);
        prepCountdown.setGravity(Gravity.CENTER_HORIZONTAL);
        add(notice, prepCountdown, 6);
        add(notice, text("Start preparing at 14:00 · +30 min", 14, muted, false), 2);
        add(notice, text("Universität Bielefeld · Hörsaal Y-0-111", 15, foreground, true), 8);
        add(notice, text("16:00–17:15 (expected end) · 75 min", 14, foreground, false), 4);
        add(root, notice, 10);
        updatePrepCountdown();
    }

    private void addProgressSyncControls() {
        add(root, syncLabel, 6);
        connectionButton = button("Sync study progress", false, this::connect);
        add(root, connectionButton, 6);
    }

    private void showProjects() {
        tab = "Learn";
        learnPage = PROJECTS;
        exercise = -1;
        screen(this::showModules);
        int totalProjects = PDP_PATH.length;
        int completedProjects = pdpPathCompleted();
        add(root, text("Prinzipien der Programmierung", 29, foreground, true), 0);
        add(root, text(completedProjects + "/" + totalProjects + " projects completed", 16, muted, false), 8);
        add(root, progressBar(completedProjects, totalProjects), 8);
        addPrepCountdown();
        addProgressSyncControls();
        for (int entry:PDP_PATH) {
            if (entry>=0) addProjectCard(entry);
            else addBigProjectCard(-entry-1);
        }
        renderSync();
    }

    private String projectDescription(Exercises.Project project) {
        switch (project.id) {
            case "FP03A01": return "Build a mini library catalogue: give books identities, model media, and find the titles worth your time.";
            case "FP01A01": return "Roll virtual dice, generate number combinations, and investigate the hidden rules behind mathematical relations.";
            case "FP01A02": return "Unlock the power of anonymous functions: combine inputs and build flexible formulas with lambdas.";
            case "FP01A03": return "Become a human expression engine: simplify nested lambdas, compute results, and avoid variable-capture traps.";
            case "FP01A04": return "Build a type-safe toolbox of small functions that transform numbers, lists, and pairs.";
            case "FP01A05": return "Turn coordinates into decisions: classify points using conditions, patterns, and guards.";
            case "FP01A06": return "Engineer a tiny digital logic switch with XOR truth tables and pattern matching.";
            case "FP02A01": return "Unravel factorials one recursive call at a time and see how a complex calculation breaks into simple steps.";
            case "FP02A02": return "Clean messy lists and compare them position by position with recursive algorithms.";
            case "FP02A03": return "Debug a broken filter, trace its failure, and make it safe even when the data runs out.";
            case "FP02A04": return "Create a list analytics toolkit that totals, validates, and filters data using recursion and folds.";
            case "FP03A02": return "Explore a branching search tree, walk its nodes in different orders, and verify its ordering.";
            case "FP03A03": return "Generate squares, products, and clever number pairs with powerful list comprehensions.";
            case "FP03A04": return "Extract meaningful patterns from lists: find positions, transform values, and select matching pairs.";
            case "FP04A01": return "Take on the Countdown numbers puzzle: model expressions, extend the rules with powers, and verify valid solutions.";
            case "FP04A02": return "See sorting algorithms in action, follow their partitions and insertions, and discover their best and worst inputs.";
            case "FP04A03": return "Build your own descending sorting algorithms and experiment with a last-element pivot.";
            case "FP04A04": return "Grow a binary search tree, traverse its branches, and turn it into a sorting engine.";
            case "FP01A07": return "Build a number-processing toolkit from core Haskell concepts.";
            case "FP02A05": return "Create reusable utilities for cleaning and processing data.";
            case "FP03A05": return "Explore the foundations of indexing and retrieving catalogue data.";
            case "FP04A05": return "Explore expression trees and the rules behind a puzzle-solving engine.";
            default: return project.title;
        }
    }

    private void addProjectCard(int p) {
        Exercises.Project data=Exercises.PROJECTS[p];
        int done=projectCompletedFeatures(p), total=data.features.length;
        LinearLayout project = column();
        project.setPadding(dp(18), dp(15), dp(18), dp(15));
        GradientDrawable tile = surface(panel, 16);
        tile.setStroke(dp(1), routeColor);
        project.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec), tile, null));
        boolean unlocked = projectUnlocked(p);
        project.setContentDescription(data.title + ", " + done + " of " + total + " features completed" + (unlocked ? "" : ", locked"));
        project.setFocusable(unlocked);
        project.setEnabled(unlocked);
        if (unlocked) project.setOnClickListener(v -> startProject(p));
        else project.setAlpha(.46f);
        LinearLayout titleRow=new LinearLayout(this);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        titleRow.addView(text(data.title, 20, foreground, true),new LinearLayout.LayoutParams(0,-2,1));
        titleRow.addView(text(done + "/" + total + (unlocked ? " ›" : " 🔒"),16,unlocked ? moduleStatusColor(done,total) : muted,true));
        add(project,titleRow,0);
        add(project,text(projectDescription(data),14,muted,false),6);
        if (!unlocked) add(project,text("Locked",12,muted,false),3);
        add(project,progressBar(done,total),8);
        add(root,project,10);
    }

    private ProgressBar progressBar(int completed, int total) {
        ProgressBar progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setMax(total);
        progress.setProgress(completed);
        progress.setProgressTintList(ColorStateList.valueOf(completed == total ? green : blue));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(routeColor));
        progress.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        return progress;
    }

    private void showMap() {
        if (!projectUnlocked(selectedProject)) { showProjects(); return; }
        tab = "Learn";
        learnPage = MAP;
        exercise = -1;
        screen(this::showProjects);
        Exercises.Project data = Exercises.PROJECTS[selectedProject];
        add(root, text(data.title, 29, foreground, true), 0);
        add(root, text(projectDescription(data), 15, muted, false), 8);
        boolean[] completed = new boolean[data.features.length];
        String[] names = new String[data.features.length];
        int count = 0;
        for (int index = 0; index < data.features.length; index++) {
            names[index] = Exercises.TITLES[data.features[index]];
            completed[index] = complete(data.features[index]);
            if (completed[index]) count++;
        }
        ProgressBar progress = progressBar(count, completed.length);
        add(root, progress, 10);
        LinearLayout progressDetails = new LinearLayout(this);
        TextView status = text(count + "/" + completed.length + " features complete", 12, muted, false);
        progressDetails.addView(status, new LinearLayout.LayoutParams(0, -2, 1));
        progressDetails.addView(text(count * 100 / completed.length + "%", 12, muted, false));
        add(root, progressDetails, 4);
        PracticeMap map = new PracticeMap(this, names, completed, green, foreground, muted, background, darkMode, i -> showExercise(data.features[i]));
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(-1, -2);
        mapParams.gravity = Gravity.CENTER_HORIZONTAL;
        mapParams.topMargin = dp(16);
        root.addView(map, mapParams);
        addNextPathButton(selectedProject);
        add(root, syncLabel, 8);
        repositoryButton = button("Open project repository", false, () -> open(
            "https://github.com/" + Uri.encode(state.getString("login", ""))
                + "/" + Uri.encode(projectRepositoryName(selectedProject))));
        add(root, repositoryButton, 8);
        connectionButton = button("Retry sync", false, this::sync);
        add(root, connectionButton, 8);
        renderSync();
    }

    private void showSettings() {
        settingsPage = SETTINGS_MAIN;
        screen();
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
        root.addView(identity, identityParams);
        TextView universityHeading = text("University Information", 20, foreground, true);
        universityHeading.setGravity(Gravity.CENTER);
        add(root, universityHeading, 18);
        TextView affiliation = text("Universität Bielefeld\nInformatik Major & Wirtschaftswissenschaften Minor", 15, muted, false);
        affiliation.setGravity(Gravity.CENTER);
        add(root, affiliation, 12);

        int features = 0;
        for (int i = 0; i < Exercises.TITLES.length; i++) if (complete(i)) features++;
        int applications = 0;
        for (String company : COMPANIES) if (state.getBoolean("applied:" + company, false)) applications++;
        LinearLayout counts = new LinearLayout(this);
        addProfileMetric(counts, features, "Features implemented");
        addProfileMetric(counts, startedProjects(), "Projects\nstarted");
        addProfileMetric(counts, applications, "Companies applied to");
        add(root, counts, 16);
        add(root, text("Settings", 24, foreground, true), 24);
        settingsRow("Connections", connected() ? "GitHub connected · Gmail" : "GitHub · Gmail", this::showConnections);
        settingsRow("Display", displayName(), this::showDisplay);
        settingsRow("Quick links", "Artifacts and useful links", this::showQuickLinks);
        add(root, text("App development", 20, foreground, true), 24);
        LinearLayout development = column();
        development.setPadding(dp(16), dp(12), dp(16), dp(12));
        development.setBackground(surface(panel, 14));
        java.time.LocalDate began = java.time.LocalDate.of(2026, 12, 14);
        java.time.LocalDate today = java.time.LocalDate.now(java.time.ZoneId.of("Europe/Berlin"));
        long day = Math.max(1L, java.time.temporal.ChronoUnit.DAYS.between(began, today) + 1L);
        add(development, text("Development day " + day, 24, blue, true), 0);
        add(development, text("Since 14 December 2026 · Calendar days", 13, muted, false), 5);
        add(root, development, 8);
        renderSync();
    }

    private void settingsRow(String label, String detail, Runnable action) {
        LinearLayout row = new LinearLayout(this);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(16), dp(12), dp(16), dp(12));
        row.setMinimumHeight(dp(66));
        row.setBackground(new RippleDrawable(ColorStateList.valueOf(0x334885ec), surface(panel, 14), null));
        LinearLayout labels = column();
        add(labels, text(label, 18, foreground, true), 0);
        add(labels, text(detail, 12, muted, false), 3);
        row.addView(labels, new LinearLayout.LayoutParams(0, -2, 1));
        row.addView(text("›", 28, blue, false));
        row.setFocusable(true);
        row.setContentDescription(label + ", " + detail);
        row.setOnClickListener(v -> action.run());
        add(root, row, 8);
    }

    private String displayName() {
        String mode = state.getString("displayMode", "dark");
        return "system".equals(mode) ? "Follow phone" : "light".equals(mode) ? "Light" : "Dark";
    }

    private void showDisplay() {
        settingsPage = SETTINGS_DISPLAY;
        screen(this::showSettings);
        add(root, text("Display", 29, foreground, true), 0);
        add(root, text("Appearance", 20, foreground, true), 18);
        RadioGroup choices = new RadioGroup(this);
        choices.setOrientation(RadioGroup.VERTICAL);
        choices.setPadding(dp(10), dp(8), dp(10), dp(8));
        choices.setBackground(surface(panel, 16));
        String[] names = {"Follow phone", "Light", "Dark"};
        String[] values = {"system", "light", "dark"};
        int selected = -1;
        String current = state.getString("displayMode", "dark");
        for (int i = 0; i < names.length; i++) {
            RadioButton radio = new RadioButton(this);
            radio.setId(View.generateViewId());
            radio.setTag(values[i]);
            radio.setText(names[i]);
            radio.setTextColor(foreground);
            radio.setTextSize(16);
            radio.setTypeface(weightedFont(gamingFont, false));
            radio.setButtonTintList(ColorStateList.valueOf(blue));
            radio.setMinHeight(dp(54));
            choices.addView(radio, new RadioGroup.LayoutParams(-1, -2));
            if (values[i].equals(current)) selected = radio.getId();
        }
        choices.check(selected);
        choices.setOnCheckedChangeListener((group, id) -> {
            View selectedView = group.findViewById(id);
            if (selectedView == null) return;
            String value = (String) selectedView.getTag();
            if (!value.equals(state.getString("displayMode", "dark"))) {
                if (state.edit().putString("displayMode", value).commit()) recreate();
                else Toast.makeText(this, "Could not save display setting.", Toast.LENGTH_SHORT).show();
            }
        });
        add(root, choices, 12);
        add(root, text("Follow phone automatically uses Android’s current light or dark appearance.", 13, muted, false), 12);
        renderSync();
    }

    private void showQuickLinks() {
        settingsPage = SETTINGS_QUICK_LINKS;
        screen(this::showSettings);
        add(root, text("Quick links", 29, foreground, true), 0);
        settingsRow("Artifacts", "Download APK builds", this::openApkArtifacts);
        settingsRow("Client ID", "GitHub OAuth applications", () -> open("https://github.com/settings/developers"));
        renderSync();
    }

    private void refreshSettings() {
        if (settingsPage == SETTINGS_CONNECTIONS) showConnections();
        else if (settingsPage == SETTINGS_MAIN) showSettings();
    }

    private void showConnections() {
        settingsPage = SETTINGS_CONNECTIONS;
        screen(this::showSettings);
        add(root, text("Connections", 29, foreground, true), 0);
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
        new AlertDialog.Builder(this).setTitle("Choose profile picture")
            .setItems(new String[]{"Samsung Gallery", "Other photo apps", "Files"}, (dialog, which) -> {
                if (which == 0) {
                    Intent gallery = new Intent(Intent.ACTION_PICK);
                    gallery.setDataAndType(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*");
                    gallery.setPackage("com.sec.android.gallery3d");
                    gallery.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    try {
                        startActivityForResult(gallery, PICK_PROFILE_PHOTO);
                    } catch (ActivityNotFoundException | SecurityException unavailable) {
                        Toast.makeText(this, "Samsung Gallery unavailable. Choose another photo app.", Toast.LENGTH_SHORT).show();
                        openPhotoApps();
                    }
                } else if (which == 1) {
                    openPhotoApps();
                } else {
                    openPhotoFiles();
                }
            }).show();
    }

    private void openPhotoApps() {
        Intent pick = new Intent(Intent.ACTION_GET_CONTENT);
        pick.setType("image/*");
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(Intent.createChooser(pick, "Select a photo"), PICK_PROFILE_PHOTO);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            openPhotoFiles();
        }
    }

    private void openPhotoFiles() {
        Intent pick = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        pick.addCategory(Intent.CATEGORY_OPENABLE);
        pick.setType("image/*");
        pick.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivityForResult(pick, PICK_PROFILE_PHOTO);
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            Toast.makeText(this, "Image picker is unavailable.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_PROFILE_PHOTO || resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri selectedPhoto = data.getData();
        worker.execute(() -> {
            try {
                if (!state.edit().putBoolean("profilePhotoDirty", true).commit())
                    throw new IOException("Could not save photo sync state.");
                profilePhoto.save(getContentResolver(), selectedPhoto);
                Bitmap updated = profilePhoto.load();
                main.post(() -> {
                    if (isDestroyed()) return;
                    avatarBitmap = updated;
                    if (tab.equals("Settings")) refreshSettings();
                    sync();
                });
            } catch (IOException | RuntimeException ex) {
                main.post(() -> {
                    if (!isDestroyed()) Toast.makeText(this, "Could not save the picture.", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void showExercise(int index) {
        if (!projectUnlocked(Exercises.projectOf(index))) {
            Toast.makeText(this, "Finish the previous projects first.", Toast.LENGTH_SHORT).show();
            return;
        }
        selectedProject = Exercises.projectOf(index);
        exercise = index;
        screen(learnPage == PRACTICE ? this::showPracticeHub : this::showMap);
        add(root, text(Exercises.TITLES[index], 29, foreground, true), 0);
        Exercises.Step[] steps = Exercises.STEPS[index];
        int completed = 0;
        for (int i = 0; i < steps.length; i++) if (stepComplete(index, i)) completed++;
        add(root, text(completed + " of " + steps.length + " steps completed", 15, muted, false), 12);
        add(root, progressBar(completed, steps.length), 8);
        for (int i = 0; i < steps.length; i++) {
            final int selected = i;
            boolean finished = stepComplete(index, i);
            boolean available = i == 0 || stepComplete(index, i - 1);
            Button button = button((i + 1) + ". " + steps[i].title + (finished ? "  ✓" : ""),
                available && !finished, () -> openStep(selected));
            button.setEnabled(available);
            if (!available) button.setAlpha(.5f);
            if (finished) button.setTextColor(green);
            add(root, button, 10);
        }
        if (completed == steps.length) {
            add(root, button(nextFeatureLabel(index), true, () -> advanceFeature(index)), 16);
        }
        renderSync();
    }

    private int nextFeature(int index) {
        int[] features = Exercises.PROJECTS[Exercises.projectOf(index)].features;
        for (int i=0; i<features.length-1; i++) {
            if (features[i] == index) return features[i+1];
        }
        return -1;
    }

    private String nextFeatureLabel(int index) {
        return nextFeature(index) >= 0 ? "Next feature →" : "Back to project →";
    }

    private void advanceFeature(int index) {
        int next = nextFeature(index);
        if (next < 0) {
            if (learnPage == PRACTICE) showPracticeHub();
            else showMap();
            return;
        }
        showExercise(next);
        for (int step=0; step<Exercises.STEPS[next].length; step++) {
            if (!stepComplete(next,step)) {
                openStep(step);
                return;
            }
        }
        // If the next feature was already completed, show its steps for review.
    }

    private boolean stepComplete(int index, int step) {
        return complete(index) || state.getBoolean(stepKey(index, step), false);
    }

    private String stepKey(int index, int step) {
        return "pdp_step:" + index + ":" + step;
    }

    private void openStep(int selected) {
        stepIndex = selected;
        stage = 0;
        renderStep();
    }

    private void renderStep() {
        int index = exercise;
        Exercises.Step step = Exercises.STEPS[index][stepIndex];
        screen(() -> {
            if (stage == 0) showExercise(index);
            else {
                stage--;
                renderStep();
            }
        });
        String[] titles = {"Theory", "Quiz", "Practice"};
        add(root, text(titles[stage] + " · Step " + (stepIndex + 1) + " of " + Exercises.STEPS[index].length,
            13, blue, true), 0);
        add(root, text(step.title, 28, foreground, true), 6);
        if (stage == 0) showTheory(step);
        else if (stage == 1) showQuiz(step);
        else showPractice(step);
        renderSync();
    }

    private void showTheory(Exercises.Step step) {
        String[] notes = TheoryNotes.forTitle(step.title);
        add(root, text(step.theory, 17, foreground, false), 12);
        add(root, text("Code", 20, foreground, true), 18);
        TheoryCode.Files snippets = TheoryCode.files(exercise, step, notes[2]);
        add(root, text(snippets.definitionName.endsWith(".hs") || snippets.definitionName.contains(".hs —") ? "Definition · " + snippets.definitionName : snippets.definitionName, 13, blue, true), 8);
        if (!snippets.notice.isEmpty()) add(root,text(snippets.notice,13,muted,false),4);
        add(root, code(snippets.definition), 4);
        if (!snippets.usage.isEmpty()) {
            add(root, text("Main.hs".equals(snippets.usageName) ? "Usage · Main.hs" : snippets.usageName, 13, blue, true), 12);
            add(root, code(snippets.usage), 4);
        }
        if (!snippets.output.isEmpty()) {
            add(root, text("Expected output", 13, muted, true), 8);
            TextView output = text(snippets.output, 15, green, false);
            output.setTypeface(weightedFont(codingFont,false));
            add(root,output,4);
        }
        addRemoteTheoryVisual(exercise,stepIndex);
        boolean hasMain = "Main.hs".equals(snippets.usageName);
        String[] mainNotes = TheoryCode.usageBreakdown(step,snippets);
        addTheorySection(hasMain ? "Syntax · Definition" : "Syntax", TheoryCode.definitionSyntax(snippets,notes[0]));
        if (hasMain) addTheorySection("Syntax · Main.hs", mainNotes[0]);
        addTheorySection(hasMain ? "Variables · Definition" : "Variables", TheoryCode.definitionVariables(snippets,notes[1]));
        if (hasMain) addTheorySection("Variables · Main.hs", mainNotes[1]);
        add(root, button("Take quiz", true, () -> {
            stage = 1;
            renderStep();
        }), 14);
    }

    private void addTheorySection(String heading, String content) {
        if (content.isEmpty()) return;
        add(root, text(heading, 20, foreground, true), 18);
        LinearLayout section = column();
        section.setPadding(dp(13), dp(10), dp(13), dp(10));
        section.setBackground(surface(panel, 12));
        for (String line : content.split("\\n")) {
            int divider = line.indexOf(" — ");
            if (divider < 0) {
                add(section, text(line, 15, foreground, false), 4);
                continue;
            }
            TextView token = text(line.substring(0, divider), 15, blue, true);
            token.setTypeface(weightedFont(codingFont, true));
            add(section, token, 8);
            add(section, text(line.substring(divider + 3), 15, foreground, false), 2);
        }
        add(root, section, 6);
    }

    private void clearTheoryImage() {
        if (theoryImage != null) {
            android.view.ViewParent parent=theoryImage.getParent();
            if(parent instanceof android.view.ViewGroup) ((android.view.ViewGroup)parent).removeView(theoryImage);
            theoryImage.destroy();
            theoryImage=null;
        }
    }

    private void addRemoteTheoryVisual(int feature,int step) {
        if (feature<0 || feature>=72) return;
        final LinearLayout target=root;
        final LinearLayout holder=column();
        add(holder,text("Diagram",20,foreground,true),0);
        final TextView message=text("Loading diagram…",13,muted,false);
        add(holder,message,5);
        add(root,holder,12);
        diagramWorker.execute(() -> {
            try {
                String svg=TheoryImages.load(getCacheDir(),feature,step);
                int height=TheoryImages.height(svg);
                String html=TheoryImages.imageHtml(svg);
                main.post(() -> {
                    if(isDestroyed() || root!=target || holder.getParent()!=target) return;
                    holder.removeView(message);
                    android.webkit.WebView image=new android.webkit.WebView(this);
                    theoryImage=image;
                    image.setBackgroundColor(android.graphics.Color.TRANSPARENT);
                    android.webkit.WebSettings web=image.getSettings();
                    web.setJavaScriptEnabled(false);
                    web.setAllowFileAccess(false);
                    web.setAllowContentAccess(false);
                    web.setBlockNetworkLoads(true);
                    image.setVerticalScrollBarEnabled(false);
                    image.setHorizontalScrollBarEnabled(false);
                    image.setContentDescription("Diagram explaining the theory example");
                    int width=Math.max(dp(160),getResources().getDisplayMetrics().widthPixels-dp(40));
                    holder.addView(image,new LinearLayout.LayoutParams(-1,Math.round(width*height/360f)));
                    image.loadDataWithBaseURL(null,html,"text/html","UTF-8",null);
                });
            } catch(Exception unavailable) {
                main.post(() -> {
                    if(!isDestroyed() && root==target && holder.getParent()==target)
                        message.setText("Diagram unavailable offline. The text example is still available.");
                });
            }
        });
    }

    private void showQuiz(Exercises.Step step) {
        add(root, text(step.question, 18, foreground, true), 14);
        TextView feedback = text("", 15, muted, false);
        Button next = button("Start practice", true, () -> {
            stage = 2;
            renderStep();
        });
        next.setEnabled(stepComplete(exercise, stepIndex));
        for (int i = 0; i < step.answers.length; i++) {
            boolean correct = i == step.correctAnswer;
            add(root, button(step.answers[i], false, () -> {
                feedback.setText(correct ? "Correct." : "Try again.");
                feedback.setTextColor(correct ? green : errorColor);
                next.setEnabled(correct || stepComplete(exercise, stepIndex));
            }), 8);
        }
        add(root, feedback, 8);
        add(root, next, 10);
    }

    private TextView code(String value) {
        TextView snippet = text(value, 15, darkMode ? 0xffb5d8ff : 0xff194d86, false);
        snippet.setTypeface(weightedFont(codingFont, false));
        snippet.setPadding(dp(13), dp(12), dp(13), dp(12));
        snippet.setBackground(surface(panel, 12));
        return snippet;
    }

    private void showPractice(Exercises.Step step) {
        int index = exercise;
        int currentStep = stepIndex;
        boolean last = currentStep + 1 == Exercises.STEPS[index].length;
        add(root, text(step.prompt, 17, foreground, false), 12);
        if (stepComplete(index, currentStep)) {
            add(root, code(step.starter.replace("___", step.answer)), 10);
            add(root, text(last ? "✓ Feature completed" : "✓ Step completed", 16, green, true), 12);
            add(root, button(last ? nextFeatureLabel(index) : "Next step →", true, () -> {
                if (last) advanceFeature(index);
                else openStep(currentStep + 1);
            }), 10);
            if (last) {
                add(root, button("View steps", false, () -> showExercise(index)), 8);
                add(root, syncLabel, 8);
            }
            return;
        }

        add(root, code(step.starter), 10);
        TextView feedback = text("", 15, errorColor, false);
        Runnable pass = () -> {
            int project = Exercises.projectOf(index);
            SharedPreferences.Editor progress = state.edit().putBoolean(stepKey(index, currentStep), true)
                .putBoolean("pdp_project_started:" + Exercises.PROJECTS[project].id, true);
            if (project == 0) progress.putBoolean("library_started", true);
            if (last) progress.putString("pdp_solution" + index, Exercises.source(index));
            if (!progress.commit()) {
                feedback.setText("Could not save your step. Try again.");
                return;
            }
            renderStep();
            sync();
        };
        Button right = button(step.answer, false, pass);
        Button wrong = button(step.distractor, false, () -> feedback.setText("Try again."));
        if ((index + currentStep) % 2 == 0) {
            add(root, right, 10);
            add(root, wrong, 8);
        } else {
            add(root, wrong, 10);
            add(root, right, 8);
        }
        add(root, feedback, 8);
    }

    private String projectRepositoryName(int project) {
        return project == 0 ? state.getString("repo", "") : Exercises.PROJECTS[project].repositoryName;
    }

    private String repositoryReadyKey(String name) {
        return "pdp_repo_ready:" + name;
    }

    private String uploadedKey(String name, int feature) {
        return "pdp_repo_uploaded:" + name + ":" + Exercises.FILES[feature];
    }

    private String practiceUploadedKey(String name, int feature, int step) {
        return "pdp_practice_uploaded:" + name + ":" + Exercises.FILES[feature] + ":" + step;
    }

    private boolean pending(int index) {
        String name = projectRepositoryName(Exercises.projectOf(index));
        for (int step=0; step<Exercises.STEPS[index].length; step++) {
            if (stepComplete(index,step) && !state.getBoolean(practiceUploadedKey(name,index,step),false)) return true;
        }
        return !state.getString("pdp_solution" + index, "").equals(state.getString(uploadedKey(name, index), ""));
    }

    private boolean connected() {
        return state.contains("token");
    }

    private void renderSync() {
        updateLearnLoginWarning();
        String githubAccount = state.getString("login", "");
        boolean inProfile = profileConnection != null;
        if (inProfile) {
            profileConnection.setVisibility(connected() ? View.VISIBLE : View.GONE);
            profileUsername.setText("@" + githubAccount);
            profileUsername.setVisibility(connected() ? View.VISIBLE : View.GONE);
        }
        int pendingCount = 0;
        for (int i = 0; i < Exercises.TITLES.length; i++) if (pending(i)) pendingCount++;
        for (BigProjects.Project data:BigProjects.PROJECTS)
            pendingCount += Math.max(0,bigCount(data)-state.getInt(data.uploadedKey(),0));
        if (signingIn) syncLabel.setText("Waiting for GitHub authorization…");
        else if (syncing) syncLabel.setText(progressSynced ? "Study progress synced · uploading solutions…" : "Syncing with GitHub…");
        else if (!syncError.isEmpty()) syncLabel.setText(syncError
            + (pendingCount > 0 ? " " + pendingCount + " saved for upload." : ""));
        else if (!connected()) syncLabel.setText(pendingCount == 0
            ? "Connect GitHub in Settings → Connections to create the project repo and upload code."
            : pendingCount + " saved for upload. Connect GitHub in Settings → Connections.");
        else if (progressSynced) syncLabel.setText("Study progress synced · @" + githubAccount);
        else if (startedProjects() == 0) syncLabel.setText("Start a PdP project in Learn to create its repository.");
        else if (pendingCount > 0) syncLabel.setText(pendingCount + " saved for upload.");
        else syncLabel.setText("");
        syncLabel.setVisibility(syncLabel.length() == 0 ? View.GONE : View.VISIBLE);
        if (connectionButton != null) {
            boolean retryAvailable = connected() && !syncing && !syncError.isEmpty();
            if (inProfile) {
                connectionButton.setText(connected() ? "Sync study progress" : signingIn ? "View GitHub code" : "Connect GitHub");
                connectionButton.setVisibility(View.VISIBLE);
                connectionButton.setEnabled(!syncing && (!signingIn || !currentCode.isEmpty()));
            } else {
                connectionButton.setText(connected() ? (syncing ? "Syncing…" : "Sync study progress") : "Connect GitHub");
                connectionButton.setVisibility(View.VISIBLE);
                connectionButton.setEnabled(!syncing && (!signingIn || !currentCode.isEmpty()));
            }
        }
        if (bigRepositoryButton != null) {
            BigProjects.Project data=BigProjects.PROJECTS[selectedBigProject];
            boolean ready=connected() && state.getBoolean(repositoryReadyKey(data.repoName()),false);
            bigRepositoryButton.setVisibility(ready?View.VISIBLE:View.GONE);
            if (!ready && connected() && !syncing && syncError.isEmpty()) {
                syncLabel.setText("Project repository not created yet. Sync to retry.");
                syncLabel.setVisibility(View.VISIBLE);
                if (connectionButton!=null) connectionButton.setVisibility(View.VISIBLE);
            }
        }
        if (repositoryButton != null) {
            String name = projectRepositoryName(selectedProject);
            boolean ready = connected() && state.getBoolean(repositoryReadyKey(name), false);
            repositoryButton.setVisibility(ready ? View.VISIBLE : View.GONE);
            if (!ready && connected() && !syncing && syncError.isEmpty()) {
                syncLabel.setText("Project repository not created yet. Sync to retry.");
                syncLabel.setVisibility(View.VISIBLE);
                if (connectionButton != null) connectionButton.setVisibility(View.VISIBLE);
            }
        }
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
        startSignIn(AppConfig.CLIENT_ID);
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
                + "\n\nApprove access as AG5, then switch back to UB Learn App.")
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

    private void refreshStudyProgress() {
        if (tab.equals("Settings")) refreshSettings();
        else if (exercise < 0 && tab.equals("Learn") && learnPage == MAP) showMap();
        else if (exercise < 0 && tab.equals("Learn") && learnPage == PROJECTS) showProjects();
        else if (exercise < 0 && tab.equals("Learn") && learnPage == MODULES) showModules();
        else if (exercise < 0 && tab.equals("Learn") && learnPage == PRACTICE) showPracticeHub();
        else if (exercise < 0 && tab.equals("Learn") && learnPage == BIG_PROJECT) showBigProject(selectedBigProject);
    }

    private void sync() {
        if (isDestroyed() || signingIn || !connected()) {
            if (!isDestroyed()) renderSync();
            return;
        }
        if (syncing) {
            syncAgain = true;
            return;
        }
        syncAgain = false;
        main.removeCallbacks(retry);
        syncing = true;
        progressSynced = false;
        syncError = "";
        renderSync();
        worker.execute(() -> {
            String failure = "";
            boolean transientFailure = false;
            boolean restored = false;
            boolean backedUp = false;
            Bitmap restoredPhoto = null;
            try {
                String token = github.token();
                String login = state.getString("login", "");
                restored = github.syncProgress(login, token);
                backedUp = true;
                // Restore the visible progress immediately; repository uploads can take much longer.
                final boolean downloaded = restored;
                main.post(() -> {
                    if (isDestroyed()) return;
                    progressSynced = true;
                    if (downloaded) refreshStudyProgress();
                    renderSync();
                });
                restored = false;
                Exception firstProjectFailure = null;
                // Create one private repository for each started project, even before its first feature.
                // Keep old repositories untouched. Per-repository upload keys migrate already completed
                // features from the former shared repository without treating them as uploaded here.
                for (int p = 0; p < Exercises.PROJECTS.length; p++) {
                    if (!projectHasStarted(p)) continue;
                    String name = projectRepositoryName(p);
                    try {
                        state.edit().putBoolean(repositoryReadyKey(name), false).apply();
                        String repo = github.ensureRepo(login, name, token, p);
                        state.edit().putBoolean(repositoryReadyKey(name), true).apply();
                        for (int i : Exercises.PROJECTS[p].features) {
                            String solution = state.getString("pdp_solution" + i, "");
                            String uploaded = uploadedKey(name, i);
                            for (int step=0; step<Exercises.STEPS[i].length; step++) {
                                if (!stepComplete(i,step)) continue;
                                String key=practiceUploadedKey(name,i,step);
                                if (state.getBoolean(key,false)) continue;
                                // A separate immutable record for each completed practice, including
                                // partial features and practices completed before this upgrade.
                                github.uploadPractice(repo,token,i,step);
                                if (!state.edit().putBoolean(key,true).commit())
                                    throw new IOException("Could not save practice upload state.");
                            }
                            if (solution.isEmpty() || solution.equals(state.getString(uploaded, ""))) continue;
                            github.upload(repo, token, i, solution);
                            if (!state.edit().putString(uploaded, solution).commit())
                                throw new IOException("Could not save project upload state.");
                        }
                    } catch (GitHub.HttpError error) {
                        if (error.status == 401 || error.status == 403 || error.status == 429) throw error;
                        if (firstProjectFailure == null) firstProjectFailure = error;
                    } catch (Exception error) {
                        if (firstProjectFailure == null) firstProjectFailure = error;
                    }
                }
                for (BigProjects.Project data:BigProjects.PROJECTS) {
                    if (!state.getBoolean(data.startKey(),false) && bigCount(data)==0) continue;
                    try {
                        String repo=github.ensureBigRepo(login,token,data);
                        state.edit().putBoolean(repositoryReadyKey(data.repoName()),true).apply();
                        int remote=github.bigRemoteCount(repo,token,data);
                        int count=bigCount(data);
                        if (remote>count) {
                            if (!state.edit().putInt(data.countKey(),remote).commit())
                                throw new IOException("Could not save restored project.");
                            count=remote;
                            restored=true;
                        }
                        for (int i=remote+1;i<=count;i++) {
                            github.uploadBigStep(repo,token,data,i);
                            if (!state.edit().putInt(data.uploadedKey(),i).commit())
                                throw new IOException("Could not save project upload state.");
                        }
                        state.edit().putInt(data.uploadedKey(),count).apply();
                    } catch (GitHub.HttpError error) {
                        if (error.status==401||error.status==403||error.status==429) throw error;
                        if (firstProjectFailure==null) firstProjectFailure=error;
                    } catch (Exception error) {
                        if (firstProjectFailure==null) firstProjectFailure=error;
                    }
                }
                if (github.syncPhoto(login, token, profilePhoto)) restoredPhoto = profilePhoto.load();
                if (firstProjectFailure != null) throw firstProjectFailure;
            } catch (GitHub.HttpError error) {
                if (error.status == 401) {
                    state.edit().remove("token").remove("iv").apply();
                    failure = "GitHub authorization expired. Connect again.";
                } else {
                    failure = "GitHub sync failed (HTTP " + error.status + ").";
                    transientFailure = error.status >= 500 || error.status == 409 || error.status == 422 || error.status == 429;
                }
            } catch (IOException error) {
                failure = error.getMessage() != null && (error.getMessage().startsWith("The practice repository")
                    || error.getMessage().startsWith("The progress repository"))
                    ? error.getMessage() : "Could not reach GitHub. Sync will retry while the app is open.";
                transientFailure = !failure.startsWith("The practice repository") && !failure.startsWith("The progress repository");
            } catch (Exception error) {
                failure = "Could not sync with GitHub. Try again.";
            }
            final String message = failure;
            final boolean retryLater = transientFailure;
            final boolean refresh = restored;
            final boolean backupOK = backedUp;
            final Bitmap cloudPhoto = restoredPhoto;
            main.post(() -> {
                if (isDestroyed()) return;
                syncing = false;
                syncError = message;
                progressSynced = backupOK;
                if (cloudPhoto != null) {
                    avatarBitmap = cloudPhoto;
                    if (tab.equals("Settings") && !refresh) refreshSettings();
                }
                if (refresh) {
                    refreshStudyProgress();
                    Toast.makeText(this, "Study progress restored", Toast.LENGTH_SHORT).show();
                }
                renderSync();
                if (syncAgain) sync();
                else if (retryLater && resumed) main.postDelayed(retry, 30000);
            });
        });
    }

    private void openApkArtifacts() {
        Toast.makeText(this, "Checking available APK builds…", Toast.LENGTH_SHORT).show();
        worker.execute(() -> {
            try {
                String url = github.latestApkBuild();
                main.post(() -> {
                    if (!isDestroyed()) open(url);
                });
            } catch (Exception unavailable) {
                main.post(() -> {
                    if (isDestroyed()) return;
                    new AlertDialog.Builder(this).setTitle("APK downloads")
                        .setMessage("Could not find an available APK automatically. Open GitHub Actions and select a successful build, then Artifacts.")
                        .setPositiveButton("Open builds", (dialog, which) -> open(
                            "https://github.com/atchoglogilbert5/ub-sololearn-android/actions?query=is%3Asuccess"))
                        .setNegativeButton("Cancel", null).show();
                });
            }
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
