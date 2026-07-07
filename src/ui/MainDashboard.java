package ui;

import db.DBConnection;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.sql.*;
import java.time.LocalDate;

/**
 * MainDashboard — Sports Event Management System (UI)
 *
 * PL/SQL integration:
 *   - Individual registration → CALL register_student_event(?,?)
 *   - Team registration       → CALL register_team_event(?,?)
 *   - Student result          → CALL add_student_result(?,?,?)
 *   - Team result             → CALL add_team_result(?,?,?)
 *   - Functions used in Query Lab predefined queries
 */
public class MainDashboard {

    // ─── Colour tokens ────────────────────────────────────────────────────────
    private static final String BG         = "#0f1117";
    private static final String SIDEBAR_BG = "#161a24";
    private static final String CARD_BG    = "#1c2030";
    private static final String SURFACE    = "#232840";
    private static final String BORDER     = "#2e3450";
    private static final String ACCENT     = "#4d8cf5";
    private static final String ACCENT_DIM = "#4d8cf518";
    private static final String TEAL       = "#26c6b0";
    private static final String TEXT       = "#eceef5";
    private static final String MUTED      = "#6b7494";
    private static final String SUCCESS    = "#2ec87a";
    private static final String DANGER     = "#f05f5f";
    private static final String WARN       = "#f5a623";

    private static final String OUT_BG     = "#ffffff";
    private static final String OUT_TEXT   = "#1a1a2e";
    private static final String OUT_BORDER = "#d0d7f0";

    // ─── Style strings ────────────────────────────────────────────────────────
    private static final String S_LABEL =
        "-fx-text-fill:" + TEXT + "; -fx-font-size:13px; -fx-font-family:'Segoe UI';";
    private static final String S_LABEL_MUTED =
        "-fx-text-fill:" + MUTED + "; -fx-font-size:12px; -fx-font-family:'Segoe UI';";
    private static final String S_FIELD =
        "-fx-background-color:" + SURFACE + "; -fx-text-fill:" + TEXT + ";" +
        "-fx-border-color:" + BORDER + "; -fx-border-radius:7; -fx-background-radius:7;" +
        "-fx-font-size:13px; -fx-padding:9 13; -fx-font-family:'Segoe UI';";
    private static final String S_COMBO =
        "-fx-background-color:" + SURFACE + "; -fx-text-fill:" + TEXT + ";" +
        "-fx-border-color:" + BORDER + "; -fx-border-radius:7; -fx-background-radius:7;" +
        "-fx-font-size:13px; -fx-font-family:'Segoe UI';";
    private static final String S_BTN_PRIMARY =
        "-fx-background-color:" + ACCENT + "; -fx-text-fill:#ffffff;" +
        "-fx-font-size:13px; -fx-font-weight:bold; -fx-padding:10 24;" +
        "-fx-background-radius:8; -fx-cursor:hand; -fx-font-family:'Segoe UI';";
    private static final String S_BTN_SECONDARY =
        "-fx-background-color:" + CARD_BG + "; -fx-text-fill:" + ACCENT + ";" +
        "-fx-border-color:" + ACCENT + "; -fx-border-radius:8; -fx-background-radius:8;" +
        "-fx-font-size:12.5px; -fx-padding:7 18; -fx-cursor:hand; -fx-font-family:'Segoe UI';";
    private static final String S_OUTPUT =
        "-fx-background-color:" + OUT_BG + "; -fx-text-fill:" + OUT_TEXT + ";" +
        "-fx-border-color:" + OUT_BORDER + "; -fx-border-radius:8; -fx-background-radius:8;" +
        "-fx-font-family:'Consolas','Courier New',monospace;" +
        "-fx-font-size:13px; -fx-padding:14;";

    // ─── Shared state ─────────────────────────────────────────────────────────
    private BorderPane root;
    private Label      statusBar;
    private VBox       navBox;

    // ═════════════════════════════════════════════════════════════════════════
    //  WINDOW SETUP
    // ═════════════════════════════════════════════════════════════════════════
    public void show(Stage stage) {
        root = new BorderPane();
        root.setStyle("-fx-background-color:" + BG + ";");
        root.setLeft(buildSidebar());
        root.setCenter(buildHomePage());
        root.setBottom(buildStatusBar());

        Scene scene = new Scene(root, 1220, 740);
        stage.setTitle("Sports Event Management System");
        stage.setScene(scene);
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        stage.show();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  SIDEBAR
    // ═════════════════════════════════════════════════════════════════════════
    private VBox buildSidebar() {
        VBox sidebar = new VBox(0);
        sidebar.setPrefWidth(228);
        sidebar.setStyle(
            "-fx-background-color:" + SIDEBAR_BG + ";" +
            "-fx-border-color:transparent " + BORDER + " transparent transparent;" +
            "-fx-border-width:0 1 0 0;"
        );

        VBox logo = new VBox(5);
        logo.setPadding(new Insets(28, 20, 22, 20));
        logo.setStyle("-fx-border-color:transparent transparent " + BORDER + " transparent;" +
                      "-fx-border-width:0 0 1 0;");
        Label bolt    = new Label("⚡");
        bolt.setStyle("-fx-font-size:24px;");
        Label appName = new Label("SportSync");
        appName.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:19px;" +
                         "-fx-font-weight:bold; -fx-font-family:'Segoe UI';");
        Label tagline = new Label("Event Management");
        tagline.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11px; -fx-font-family:'Segoe UI';");
        logo.getChildren().addAll(bolt, appName, tagline);

        Label navLabel = new Label("NAVIGATION");
        navLabel.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:10px;" +
                          "-fx-font-family:'Segoe UI'; -fx-font-weight:bold;");
        navLabel.setPadding(new Insets(18, 20, 8, 20));

        navBox = new VBox(3);
        navBox.setPadding(new Insets(0, 10, 0, 10));

        String[][] items = {
            {"🏠", "Home"},
            {"🏆", "Events"},
            {"🎓", "Student Registration"},
            {"📋", "Event Registration"},
            {"🏅", "Results"},
            {"📊", "Reports"},
            {"🔬", "Query Lab"}
        };
        for (String[] it : items) navBox.getChildren().add(buildNavBtn(it[0], it[1]));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        Label footer = new Label("DBMS Mini Project · 2025");
        footer.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:10px; -fx-font-family:'Segoe UI';");
        footer.setPadding(new Insets(0, 0, 20, 20));

        sidebar.getChildren().addAll(logo, navLabel, navBox, spacer, footer);
        return sidebar;
    }

    private Button buildNavBtn(String emoji, String label) {
        Button btn = new Button(emoji + "  " + label);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setAlignment(Pos.CENTER_LEFT);
        btn.setPadding(new Insets(11, 16, 11, 16));
        btn.setStyle(navStyle(false));
        btn.setOnAction(e -> {
            resetNavStyles();
            btn.setStyle(navStyle(true));
            switchPage(label);
        });
        return btn;
    }

    private String navStyle(boolean active) {
        if (active) return
            "-fx-background-color:" + ACCENT_DIM + "; -fx-text-fill:" + ACCENT + ";" +
            "-fx-font-size:13px; -fx-font-family:'Segoe UI'; -fx-font-weight:bold;" +
            "-fx-background-radius:8; -fx-border-color:" + ACCENT + ";" +
            "-fx-border-radius:8; -fx-border-width:0 0 0 3; -fx-cursor:hand;";
        return
            "-fx-background-color:transparent; -fx-text-fill:" + TEXT + ";" +
            "-fx-font-size:13px; -fx-font-family:'Segoe UI'; -fx-background-radius:8; -fx-cursor:hand;";
    }

    private void resetNavStyles() {
        for (var n : navBox.getChildren())
            if (n instanceof Button b) b.setStyle(navStyle(false));
    }

    private void switchPage(String module) {
        root.setCenter(switch (module) {
            case "Events"               -> buildEventsPage();
            case "Student Registration" -> buildStudentPage();
            case "Event Registration"   -> buildEventRegPage();
            case "Results"              -> buildResultsPage();
            case "Reports"              -> buildReportsPage();
            case "Query Lab"            -> buildQueryLabPage();
            default                     -> buildHomePage();
        });
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  STATUS BAR
    // ═════════════════════════════════════════════════════════════════════════
    private HBox buildStatusBar() {
        HBox bar = new HBox(12);
        bar.setPadding(new Insets(9, 22, 9, 22));
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setStyle("-fx-background-color:" + SIDEBAR_BG + ";" +
                     "-fx-border-color:" + BORDER + " transparent transparent transparent;" +
                     "-fx-border-width:1 0 0 0;");

        Label dot = new Label("●");
        dot.setStyle("-fx-text-fill:" + SUCCESS + "; -fx-font-size:11px;");

        statusBar = new Label("Connected to Oracle XEPDB1");
        statusBar.setStyle(S_LABEL_MUTED);

        Region sp = new Region();
        HBox.setHgrow(sp, Priority.ALWAYS);

        Label ver = new Label("JavaFX 17  ·  Oracle JDBC  ·  PL/SQL Integrated");
        ver.setStyle(S_LABEL_MUTED);

        bar.getChildren().addAll(dot, statusBar, sp, ver);
        return bar;
    }

    private void setStatus(String msg) {
        Platform.runLater(() -> statusBar.setText(msg));
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  HOME PAGE
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildHomePage() {
        VBox page = new VBox(30);
        page.setPadding(new Insets(44, 52, 44, 52));

        Label h = new Label("Sports Event Management");
        h.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:30px;" +
                   "-fx-font-weight:bold; -fx-font-family:'Segoe UI';");

        Label sub = new Label(
            "A DBMS mini project for managing college-level sports events, " +
            "student & team registrations, and performance tracking. " +
            "All registration operations use PL/SQL stored procedures.");
        sub.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:13.5px;" +
                     "-fx-font-family:'Segoe UI'; -fx-wrap-text:true;");
        sub.setMaxWidth(720);

        HBox stats = new HBox(16);
        stats.getChildren().addAll(
            statCard("🎓", "Students",      "STUDENT",      ACCENT),
            statCard("🏆", "Events",        "EVENT",        TEAL),
            statCard("👥", "Teams",         "TEAM",         WARN),
            statCard("📋", "Registrations", "REGISTRATION", SUCCESS)
        );

        Label mh = new Label("Modules");
        mh.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:17px;" +
                    "-fx-font-weight:bold; -fx-font-family:'Segoe UI';");

        GridPane grid = new GridPane();
        grid.setHgap(16);
        grid.setVgap(16);
        String[][] mods = {
            {"🏆", "Events",               ACCENT,   "Add and browse scheduled sports events."},
            {"🎓", "Student Registration",  TEAL,    "Register students with auto-generated IDs."},
            {"📋", "Event Registration",    WARN,    "Register students/teams via PL/SQL procedure."},
            {"🏅", "Results",              DANGER,   "Record WIN/LOSS via PL/SQL stored procedures."},
            {"📊", "Reports",              SUCCESS,  "JOIN-based reports and performance analytics."},
            {"🔬", "Query Lab",            "#9c7af5","Run live SELECT queries and PL/SQL function calls."},
        };
        int c = 0, r = 0;
        for (String[] m : mods) {
            grid.add(moduleCard(m[0], m[1], m[2], m[3]), c++, r);
            if (c == 3) { c = 0; r++; }
        }

        page.getChildren().addAll(h, sub, stats, mh, grid);
        return scrollWrap(page);
    }

    private VBox statCard(String icon, String label, String table, String color) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(22, 26, 22, 26));
        card.setStyle(cardStyle());
        card.setMinWidth(158);

        Label ico = new Label(icon);
        ico.setStyle("-fx-font-size:22px;");
        Label num = new Label("—");
        num.setStyle("-fx-text-fill:" + color + "; -fx-font-size:30px; -fx-font-weight:bold; -fx-font-family:'Segoe UI';");
        Label lbl = new Label(label);
        lbl.setStyle(S_LABEL_MUTED);
        card.getChildren().addAll(ico, num, lbl);

        new Thread(() -> {
            try (Statement st = DBConnection.getConnection().createStatement();
                 ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + table)) {
                if (rs.next()) {
                    String v = rs.getString(1);
                    Platform.runLater(() -> num.setText(v));
                }
            } catch (Exception ignored) {}
        }).start();
        return card;
    }

    private VBox moduleCard(String icon, String title, String color, String desc) {
        VBox card = new VBox(10);
        card.setPadding(new Insets(20, 22, 20, 22));
        card.setPrefWidth(270);
        card.setStyle(cardStyle());
        Label ico  = new Label(icon);
        ico.setStyle("-fx-font-size:20px;");
        Label chip = new Label(title);
        chip.setStyle("-fx-text-fill:" + color + "; -fx-font-size:13.5px; -fx-font-weight:bold; -fx-font-family:'Segoe UI';");
        Label dsc  = new Label(desc);
        dsc.setStyle(S_LABEL_MUTED);
        dsc.setWrapText(true);
        card.getChildren().addAll(ico, chip, dsc);
        return card;
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  EVENTS PAGE
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildEventsPage() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "🏆", "Events", "Add new events or browse all scheduled events.");

        TabPane tabs = tabPane();
        TextArea output = outputArea(20);

        Button refresh = primaryBtn("↻   Refresh");
        refresh.setOnAction(e -> output.setText(runQuery(
            "SELECT EVENT_ID, EVENT_NAME, CATEGORY, EVENT_TYPE, " +
            "TO_CHAR(EVENT_DATE,'DD-Mon-YYYY'), COACH_ID FROM EVENT ORDER BY EVENT_DATE",
            new String[]{"ID", "Name", "Category", "Type", "Date", "Coach"}
        )));
        Platform.runLater(refresh::fire);

        VBox t1 = padded(new VBox(14, refresh, output));

        TextField        fName  = field("Event Name  *");
        TextField        fCat   = field("Category  (e.g. Athletics)");
        ComboBox<String> fType  = combo("INDIVIDUAL", "TEAM");
        DatePicker       fDate  = datePicker();
        TextField        fCoach = field("Coach ID  (e.g. C005)");
        Label            status = statusLabel();

        Button add = primaryBtn("＋   Add Event");
        add.setOnAction(e -> {
            String name  = fName.getText().trim();
            String cat   = fCat.getText().trim();
            String type  = fType.getValue();
            LocalDate dt = fDate.getValue();
            String coach = fCoach.getText().trim();

            if (name.isEmpty()) {
                showStatus(status, "⚠  Event Name is required.", false); return;
            }
            if (type == null) {
                showStatus(status, "⚠  Event Type is required.", false); return;
            }
            if (dt == null) {
                showStatus(status, "⚠  Event Date is required.", false); return;
            }
            if (!coach.isEmpty() && !coach.matches("C\\d+")) {
                showStatus(status, "⚠  Coach ID must be in format C001, C002, etc.", false); return;
            }

            try {
                // Validate coach exists if provided
                if (!coach.isEmpty()) {
                    try (PreparedStatement chk = DBConnection.getConnection().prepareStatement(
                            "SELECT COUNT(*) FROM COACH WHERE COACH_ID = ?")) {
                        chk.setString(1, coach);
                        ResultSet rs = chk.executeQuery();
                        rs.next();
                        if (rs.getInt(1) == 0) {
                            showStatus(status, "⚠  Coach ID '" + coach + "' does not exist.", false);
                            return;
                        }
                    }
                }

                String id = nextId("event_seq", "E");
                PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                    "INSERT INTO EVENT VALUES(?,?,?,?,?,?)");
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, cat.isEmpty() ? null : cat);
                ps.setString(4, type);
                ps.setDate(5, Date.valueOf(dt));
                ps.setString(6, coach.isEmpty() ? null : coach);

                if (ps.executeUpdate() > 0) {
                    showStatus(status, "✓  Event added — ID: " + id, true);
                    fName.clear(); fCat.clear(); fDate.setValue(null); fCoach.clear();
                    setStatus("Event " + id + " added.");
                } else {
                    showStatus(status, "✗  Could not add event.", false);
                }
            } catch (SQLException ex) {
                showStatus(status, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox t2 = new VBox(16,
            row("Event Name", fName), row("Category", fCat),
            row("Event Type", fType), row("Event Date", fDate),
            row("Coach ID",   fCoach), add, status);
        t2.setPadding(new Insets(20, 0, 0, 0));
        t2.setMaxWidth(540);

        tabs.getTabs().addAll(tab("Available Events", t1), tab("Add Event", t2));
        page.getChildren().add(tabs);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  STUDENT REGISTRATION PAGE
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildStudentPage() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "🎓", "Student Registration", "Register new students into the system.");

        TextField fName   = field("Full Name  *");
        TextField fBranch = field("Branch  (e.g. Computer Science)  *");
        TextField fYear   = field("Year  (1 – 5)  *");
        TextField fPhone  = field("Phone Number — 10 digits (optional)");
        Label     status  = statusLabel();

        Button add = primaryBtn("＋   Register Student");
        add.setOnAction(e -> {
            String name   = fName.getText().trim();
            String branch = fBranch.getText().trim();
            String yearTx = fYear.getText().trim();
            String phone  = fPhone.getText().trim();

            // ─── Input validation ─────────────────────────────
            if (name.isEmpty()) {
                showStatus(status, "⚠  Full Name is required.", false); return;
            }
            if (branch.isEmpty()) {
                showStatus(status, "⚠  Branch is required.", false); return;
            }
            if (yearTx.isEmpty()) {
                showStatus(status, "⚠  Year is required.", false); return;
            }

            int yr;
            try {
                yr = Integer.parseInt(yearTx);
            } catch (NumberFormatException ex) {
                showStatus(status, "⚠  Year must be a number (1–5).", false); return;
            }
            if (yr < 1 || yr > 5) {
                showStatus(status, "⚠  Year must be between 1 and 5.", false); return;
            }

            if (!phone.isEmpty()) {
                if (!phone.matches("\\d{10}")) {
                    showStatus(status, "⚠  Phone must be exactly 10 digits.", false); return;
                }
            }

            try {
                String id = nextId("student_seq", "S");
                PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                    "INSERT INTO STUDENT VALUES(?,?,?,?,?)");
                ps.setString(1, id);
                ps.setString(2, name);
                ps.setString(3, branch);
                ps.setInt(4, yr);
                ps.setString(5, phone.isEmpty() ? null : phone);

                if (ps.executeUpdate() > 0) {
                    showStatus(status, "✓  Student registered — ID: " + id, true);
                    fName.clear(); fBranch.clear(); fYear.clear(); fPhone.clear();
                    setStatus("Student " + id + " registered.");
                } else {
                    showStatus(status, "✗  Could not register student.", false);
                }
            } catch (SQLException ex) {
                String msg = ex.getMessage();
                if (msg != null && msg.contains("UQ_") || msg.contains("UNIQUE")) {
                    showStatus(status, "✗  Phone number already in use.", false);
                } else {
                    showStatus(status, "✗  " + cleanOraMsg(msg), false);
                }
            }
        });

        VBox form = new VBox(16,
            row("Full Name", fName), row("Branch", fBranch),
            row("Year",      fYear), row("Phone",  fPhone),
            add, status);
        form.setMaxWidth(540);
        page.getChildren().add(form);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  EVENT REGISTRATION PAGE  — uses PL/SQL procedures via CallableStatement
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildEventRegPage() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "📋", "Event Registration",
                  "Register students or teams for events. Uses PL/SQL stored procedures.");

        TabPane tabs = tabPane();

        // ── Individual Registration ──────────────────────────────────────────
        ComboBox<String> cbStu = new ComboBox<>(); styleCombo(cbStu); cbStu.setPromptText("Select Student");
        ComboBox<String> cbEvt = new ComboBox<>(); styleCombo(cbEvt); cbEvt.setPromptText("Select Individual Event");
        Label sa = statusLabel();
        loadStudents(cbStu);
        loadEvents(cbEvt, "INDIVIDUAL");

        Label plsqlHintA = new Label(
            "ℹ  Uses PL/SQL procedure: register_student_event(student_id, event_id)");
        plsqlHintA.setStyle("-fx-text-fill:" + TEAL + "; -fx-font-size:11.5px;" +
                            "-fx-font-style:italic; -fx-font-family:'Segoe UI';");

        Button regA = primaryBtn("✓   Register via PL/SQL");
        regA.setOnAction(e -> {
            if (cbStu.getValue() == null) {
                showStatus(sa, "⚠  Please select a student.", false); return;
            }
            if (cbEvt.getValue() == null) {
                showStatus(sa, "⚠  Please select an event.", false); return;
            }
            String sid = cbStu.getValue().split(" \\| ")[0];
            String eid = cbEvt.getValue().split(" \\| ")[0];

            // ── PLSQL INTEGRATION: CallableStatement ──────────────────────
            try (CallableStatement cs = DBConnection.getConnection().prepareCall(
                     "{call register_student_event(?,?)}")) {
                cs.setString(1, sid);
                cs.setString(2, eid);
                cs.execute();
                showStatus(sa, "✓  Student registered successfully via PL/SQL.", true);
                setStatus("PL/SQL: Student " + sid + " registered for " + eid + ".");
            } catch (SQLException ex) {
                showStatus(sa, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox tA = new VBox(16,
            row("Student", cbStu), row("Individual Event", cbEvt),
            plsqlHintA, regA, sa);
        tA.setPadding(new Insets(20, 0, 0, 0));
        tA.setMaxWidth(540);

        // ── Team Registration ────────────────────────────────────────────────
        TabPane teamTabs = tabPane();

        // Create Team sub-tab
        TextField        tfName = field("Team Name  *");
        ListView<String> lvStu  = new ListView<>();
        lvStu.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        lvStu.setStyle(S_FIELD + "-fx-pref-height:170;");
        loadStudents(lvStu);
        Label sb1 = statusLabel();
        Label selHint = new Label("Hold Ctrl / Shift for multi-select");
        selHint.setStyle(S_LABEL_MUTED);

        Button createTeam = primaryBtn("＋   Create Team");
        createTeam.setOnAction(e -> {
            String tname = tfName.getText().trim();
            var sel = lvStu.getSelectionModel().getSelectedItems();

            if (tname.isEmpty()) {
                showStatus(sb1, "⚠  Team name is required.", false); return;
            }
            if (sel.isEmpty()) {
                showStatus(sb1, "⚠  Select at least one student.", false); return;
            }

            try {
                String tid = nextId("team_seq", "T");
                PreparedStatement p1 = DBConnection.getConnection().prepareStatement(
                    "INSERT INTO TEAM(TEAM_ID,TEAM_NAME) VALUES(?,?)");
                p1.setString(1, tid);
                p1.setString(2, tname);

                if (p1.executeUpdate() > 0) {
                    PreparedStatement p2 = DBConnection.getConnection().prepareStatement(
                        "INSERT INTO TEAM_MEMBER VALUES(?,?)");
                    for (String s : sel) {
                        p2.setString(1, tid);
                        p2.setString(2, s.split(" \\| ")[0]);
                        p2.executeUpdate();
                    }
                    showStatus(sb1, "✓  Team created — ID: " + tid + " (" + sel.size() + " members)", true);
                    tfName.clear();
                    setStatus("Team " + tid + " created.");
                } else {
                    showStatus(sb1, "✗  Could not create team.", false);
                }
            } catch (SQLException ex) {
                showStatus(sb1, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox tB1 = new VBox(14, row("Team Name", tfName), selHint, lvStu, createTeam, sb1);
        tB1.setPadding(new Insets(16, 0, 0, 0));
        tB1.setMaxWidth(540);

        // Register Team for Event sub-tab
        ComboBox<String> cbTeam = new ComboBox<>(); styleCombo(cbTeam); cbTeam.setPromptText("Select Team");
        ComboBox<String> cbTEvt = new ComboBox<>(); styleCombo(cbTEvt); cbTEvt.setPromptText("Select Team Event");
        Label sb2 = statusLabel();
        loadTeams(cbTeam);
        loadEvents(cbTEvt, "TEAM");

        Label plsqlHintB = new Label(
            "ℹ  Uses PL/SQL procedure: register_team_event(team_id, event_id)");
        plsqlHintB.setStyle("-fx-text-fill:" + TEAL + "; -fx-font-size:11.5px;" +
                            "-fx-font-style:italic; -fx-font-family:'Segoe UI';");

        Button regTeam = primaryBtn("✓   Register via PL/SQL");
        regTeam.setOnAction(e -> {
            if (cbTeam.getValue() == null) {
                showStatus(sb2, "⚠  Please select a team.", false); return;
            }
            if (cbTEvt.getValue() == null) {
                showStatus(sb2, "⚠  Please select an event.", false); return;
            }
            String tid = cbTeam.getValue().split(" \\| ")[0];
            String eid = cbTEvt.getValue().split(" \\| ")[0];

            // ── PLSQL INTEGRATION: CallableStatement ──────────────────────
            try (CallableStatement cs = DBConnection.getConnection().prepareCall(
                     "{call register_team_event(?,?)}")) {
                cs.setString(1, tid);
                cs.setString(2, eid);
                cs.execute();
                showStatus(sb2, "✓  Team registered successfully via PL/SQL.", true);
                setStatus("PL/SQL: Team " + tid + " registered for " + eid + ".");
            } catch (SQLException ex) {
                showStatus(sb2, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox tB2 = new VBox(16,
            row("Team", cbTeam), row("Team Event", cbTEvt),
            plsqlHintB, regTeam, sb2);
        tB2.setPadding(new Insets(16, 0, 0, 0));
        tB2.setMaxWidth(540);

        teamTabs.getTabs().addAll(tab("Create Team", tB1), tab("Register Team for Event", tB2));
        tabs.getTabs().addAll(tab("Individual Registration", tA), tab("Team Registration", teamTabs));
        page.getChildren().add(tabs);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  RESULTS PAGE  — uses PL/SQL procedures via CallableStatement
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildResultsPage() {
        VBox page = new VBox(24);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "🏅", "Results",
                  "Record student and team results (WIN/LOSS). Uses PL/SQL stored procedures.");

        TabPane tabs = tabPane();

        // ── Individual Result ─────────────────────────────────────────────────
        ComboBox<String> cbStu = new ComboBox<>(); styleCombo(cbStu); cbStu.setPromptText("Select Student");
        ComboBox<String> cbEvt = new ComboBox<>(); styleCombo(cbEvt); cbEvt.setPromptText("Select Individual Event");
        ComboBox<String> cbRes = combo("WIN", "LOSS");
        cbRes.setPromptText("Result");
        Label sa = statusLabel();
        loadStudents(cbStu);
        loadEvents(cbEvt, "INDIVIDUAL");

        Label hint1 = new Label("ℹ  Uses PL/SQL procedure: add_student_result(student_id, event_id, result)");
        hint1.setStyle("-fx-text-fill:" + TEAL + "; -fx-font-size:11.5px;" +
                       "-fx-font-style:italic; -fx-font-family:'Segoe UI';");

        Button addRes = primaryBtn("✓   Add Result via PL/SQL");
        addRes.setOnAction(e -> {
            if (cbStu.getValue() == null) {
                showStatus(sa, "⚠  Please select a student.", false); return;
            }
            if (cbEvt.getValue() == null) {
                showStatus(sa, "⚠  Please select an event.", false); return;
            }
            if (cbRes.getValue() == null) {
                showStatus(sa, "⚠  Please select a result (WIN / LOSS).", false); return;
            }
            String sid    = cbStu.getValue().split(" \\| ")[0];
            String eid    = cbEvt.getValue().split(" \\| ")[0];
            String result = cbRes.getValue();

            // ── PLSQL INTEGRATION: CallableStatement ──────────────────────
            try (CallableStatement cs = DBConnection.getConnection().prepareCall(
                     "{call add_student_result(?,?,?)}")) {
                cs.setString(1, sid);
                cs.setString(2, eid);
                cs.setString(3, result);
                cs.execute();
                showStatus(sa, "✓  Result recorded via PL/SQL — " + result + " for " + sid, true);
                setStatus("PL/SQL: Result " + result + " added for student " + sid + ".");
            } catch (SQLException ex) {
                showStatus(sa, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox tA = new VBox(16,
            row("Student", cbStu), row("Individual Event", cbEvt),
            row("Result", cbRes), hint1, addRes, sa);
        tA.setPadding(new Insets(20, 0, 0, 0));
        tA.setMaxWidth(540);

        // ── Team Result ────────────────────────────────────────────────────────
        ComboBox<String> cbTeam   = new ComboBox<>(); styleCombo(cbTeam); cbTeam.setPromptText("Select Team");
        ComboBox<String> cbTEvt   = new ComboBox<>(); styleCombo(cbTEvt); cbTEvt.setPromptText("Select Team Event");
        ComboBox<String> cbTRes   = combo("WIN", "LOSS");
        cbTRes.setPromptText("Result");
        Label sb = statusLabel();
        loadTeams(cbTeam);
        loadEvents(cbTEvt, "TEAM");

        Label hint2 = new Label("ℹ  Uses PL/SQL procedure: add_team_result(team_id, event_id, result)");
        hint2.setStyle("-fx-text-fill:" + TEAL + "; -fx-font-size:11.5px;" +
                       "-fx-font-style:italic; -fx-font-family:'Segoe UI';");

        Button addTRes = primaryBtn("✓   Add Result via PL/SQL");
        addTRes.setOnAction(e -> {
            if (cbTeam.getValue() == null) {
                showStatus(sb, "⚠  Please select a team.", false); return;
            }
            if (cbTEvt.getValue() == null) {
                showStatus(sb, "⚠  Please select an event.", false); return;
            }
            if (cbTRes.getValue() == null) {
                showStatus(sb, "⚠  Please select a result (WIN / LOSS).", false); return;
            }
            String tid    = cbTeam.getValue().split(" \\| ")[0];
            String eid    = cbTEvt.getValue().split(" \\| ")[0];
            String result = cbTRes.getValue();

            // ── PLSQL INTEGRATION: CallableStatement ──────────────────────
            try (CallableStatement cs = DBConnection.getConnection().prepareCall(
                     "{call add_team_result(?,?,?)}")) {
                cs.setString(1, tid);
                cs.setString(2, eid);
                cs.setString(3, result);
                cs.execute();
                showStatus(sb, "✓  Team result recorded via PL/SQL — " + result + " for " + tid, true);
                setStatus("PL/SQL: Result " + result + " added for team " + tid + ".");
            } catch (SQLException ex) {
                showStatus(sb, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        VBox tB = new VBox(16,
            row("Team", cbTeam), row("Team Event", cbTEvt),
            row("Result", cbTRes), hint2, addTRes, sb);
        tB.setPadding(new Insets(20, 0, 0, 0));
        tB.setMaxWidth(540);

        tabs.getTabs().addAll(tab("Individual Result", tA), tab("Team Result", tB));
        page.getChildren().add(tabs);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  REPORTS PAGE
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildReportsPage() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "📊", "Reports", "View reports using JOINs, aggregates, and PL/SQL functions.");

        TextArea output = outputArea(22);

        String[][] reports = {
            {"👤  Students",
             "SELECT STUDENT_ID,NAME,BRANCH,YEAR_NO,PHONE FROM STUDENT ORDER BY STUDENT_ID",
             "ID|Name|Branch|Year|Phone"},

            {"🏆  Events",
             "SELECT EVENT_ID,EVENT_NAME,CATEGORY,EVENT_TYPE,TO_CHAR(EVENT_DATE,'DD-Mon-YYYY'),COACH_ID FROM EVENT ORDER BY EVENT_DATE",
             "ID|Name|Category|Type|Date|Coach"},

            {"👥  Team Members",
             "SELECT TM.TEAM_ID,T.TEAM_NAME,TM.STUDENT_ID,S.NAME," +
             "get_team_size(TM.TEAM_ID) AS TEAM_SIZE " +
             "FROM TEAM_MEMBER TM JOIN TEAM T ON TM.TEAM_ID=T.TEAM_ID " +
             "JOIN STUDENT S ON TM.STUDENT_ID=S.STUDENT_ID ORDER BY TM.TEAM_ID",
             "Team ID|Team|Student ID|Student|Team Size"},

            {"📋  Individual Registrations",
             "SELECT R.REGISTRATION_ID,S.NAME,E.EVENT_NAME,E.EVENT_TYPE," +
             "TO_CHAR(R.REGISTRATION_DATE,'DD-Mon-YYYY')," +
             "get_student_event_count(R.STUDENT_ID) AS TOTAL_REGS " +
             "FROM REGISTRATION R JOIN STUDENT S ON R.STUDENT_ID=S.STUDENT_ID " +
             "JOIN EVENT E ON R.EVENT_ID=E.EVENT_ID ORDER BY R.REGISTRATION_ID",
             "Reg ID|Student|Event|Type|Date|Total Regs"},

            {"📋  Team Registrations",
             "SELECT TR.TEAM_REG_ID,T.TEAM_NAME,E.EVENT_NAME," +
             "TO_CHAR(TR.REGISTRATION_DATE,'DD-Mon-YYYY') " +
             "FROM TEAM_REGISTRATION TR JOIN TEAM T ON TR.TEAM_ID=T.TEAM_ID " +
             "JOIN EVENT E ON TR.EVENT_ID=E.EVENT_ID ORDER BY TR.TEAM_REG_ID",
             "Reg ID|Team|Event|Date"},

            {"🥇  Student Performance (WIN/LOSS)",
             "SELECT S.STUDENT_ID,S.NAME," +
             "COUNT(CASE WHEN IR.RESULT='WIN' THEN 1 END) AS WINS," +
             "COUNT(CASE WHEN IR.RESULT='LOSS' THEN 1 END) AS LOSSES " +
             "FROM STUDENT S LEFT JOIN INDIVIDUAL_RESULT IR ON S.STUDENT_ID=IR.STUDENT_ID " +
             "GROUP BY S.STUDENT_ID,S.NAME ORDER BY WINS DESC",
             "Student ID|Name|Wins|Losses"},

            {"🏅  Team Performance (WIN/LOSS)",
             "SELECT T.TEAM_ID,T.TEAM_NAME," +
             "COUNT(CASE WHEN TR.RESULT='WIN' THEN 1 END) AS WINS," +
             "COUNT(CASE WHEN TR.RESULT='LOSS' THEN 1 END) AS LOSSES " +
             "FROM TEAM T LEFT JOIN TEAM_RESULT TR ON T.TEAM_ID=TR.TEAM_ID " +
             "GROUP BY T.TEAM_ID,T.TEAM_NAME ORDER BY WINS DESC",
             "Team ID|Team|Wins|Losses"},

            {"🏁  Top Performers",
             "SELECT S.NAME,E.EVENT_NAME,P.POSITION,P.SCORE " +
             "FROM PERFORMANCE P JOIN STUDENT S ON P.STUDENT_ID=S.STUDENT_ID " +
             "JOIN EVENT E ON P.EVENT_ID=E.EVENT_ID ORDER BY E.EVENT_NAME,P.POSITION",
             "Student|Event|Position|Score"},
        };

        FlowPane btnRow = new FlowPane(10, 10);
        for (String[] r : reports) {
            Button btn = secondaryBtn(r[0]);
            String sql = r[1]; String[] hdrs = r[2].split("\\|");
            btn.setOnAction(e -> {
                output.setText(runQuery(sql, hdrs));
                setStatus("Report: " + r[0].replaceAll("^[^a-zA-Z]+", ""));
            });
            btnRow.getChildren().add(btn);
        }

        page.getChildren().addAll(btnRow, output);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  QUERY LAB PAGE
    // ═════════════════════════════════════════════════════════════════════════
    private ScrollPane buildQueryLabPage() {
        VBox page = new VBox(22);
        page.setPadding(new Insets(38, 52, 38, 52));
        addHeader(page, "🔬", "Query Lab",
                  "Run live SELECT queries. Includes PL/SQL function demos. DML is disabled.");

        TextArea input  = new TextArea();
        input.setStyle(S_FIELD + "-fx-pref-height:90; -fx-font-family:'Consolas','Courier New',monospace;");
        input.setPromptText("Type a SELECT query here and press Run Query...");
        input.setWrapText(true);

        TextArea output = outputArea(18);
        Label    status = statusLabel();

        String[][] predef = {
            {"All Students",
             "SELECT STUDENT_ID,NAME,BRANCH,YEAR_NO FROM STUDENT ORDER BY STUDENT_ID",
             "ID|Name|Branch|Year"},
            {"All Events",
             "SELECT EVENT_ID,EVENT_NAME,EVENT_TYPE,TO_CHAR(EVENT_DATE,'DD-Mon-YYYY') FROM EVENT ORDER BY EVENT_ID",
             "ID|Name|Type|Date"},
            {"Student Registrations",
             "SELECT R.REGISTRATION_ID,S.NAME,E.EVENT_NAME " +
             "FROM REGISTRATION R JOIN STUDENT S ON R.STUDENT_ID=S.STUDENT_ID " +
             "JOIN EVENT E ON R.EVENT_ID=E.EVENT_ID",
             "Reg ID|Student|Event"},
            {"Teams & Members",
             "SELECT T.TEAM_NAME,S.NAME FROM TEAM_MEMBER TM " +
             "JOIN TEAM T ON TM.TEAM_ID=T.TEAM_ID " +
             "JOIN STUDENT S ON TM.STUDENT_ID=S.STUDENT_ID ORDER BY T.TEAM_NAME",
             "Team|Student"},
            {"Team Registrations",
             "SELECT T.TEAM_NAME,E.EVENT_NAME FROM TEAM_REGISTRATION TR " +
             "JOIN TEAM T ON TR.TEAM_ID=T.TEAM_ID " +
             "JOIN EVENT E ON TR.EVENT_ID=E.EVENT_ID",
             "Team|Event"},
            {"Student Count / Event",
             "SELECT E.EVENT_NAME,COUNT(R.STUDENT_ID) AS CNT FROM EVENT E " +
             "LEFT JOIN REGISTRATION R ON E.EVENT_ID=R.EVENT_ID " +
             "GROUP BY E.EVENT_NAME ORDER BY CNT DESC",
             "Event|Student Count"},
            {"Team Count / Event",
             "SELECT E.EVENT_NAME,COUNT(TR.TEAM_ID) AS CNT FROM EVENT E " +
             "LEFT JOIN TEAM_REGISTRATION TR ON E.EVENT_ID=TR.EVENT_ID " +
             "GROUP BY E.EVENT_NAME ORDER BY CNT DESC",
             "Event|Team Count"},
            // PL/SQL Function demos
            {"🔧 FUNCTION: Event Count / Student",
             "SELECT STUDENT_ID,NAME,get_student_event_count(STUDENT_ID) AS EVENT_COUNT " +
             "FROM STUDENT ORDER BY EVENT_COUNT DESC",
             "Student ID|Name|Events Registered"},
            {"🔧 FUNCTION: Team Size",
             "SELECT TEAM_ID,TEAM_NAME,get_team_size(TEAM_ID) AS MEMBER_COUNT " +
             "FROM TEAM ORDER BY MEMBER_COUNT DESC",
             "Team ID|Team Name|Member Count"},
        };

        Label ph1 = sectionLabel("Predefined Queries (including PL/SQL Function Calls)");
        Label ph2 = sectionLabel("Custom Query");

        FlowPane btnRow = new FlowPane(10, 10);
        for (String[] p : predef) {
            Button b = secondaryBtn(p[0]);
            String sql = p[1]; String[] hdrs = p[2].split("\\|");
            b.setOnAction(e -> { output.setText(runQuery(sql, hdrs)); input.setText(sql); });
            btnRow.getChildren().add(b);
        }

        Button runBtn = primaryBtn("▶   Run Query");
        runBtn.setOnAction(e -> {
            String q = input.getText().trim();
            if (q.isEmpty()) {
                showStatus(status, "⚠  Enter a query.", false); return;
            }
            if (!q.toUpperCase().replaceAll("\\s+", " ").startsWith("SELECT")) {
                showStatus(status, "✗  Only SELECT statements are allowed in Query Lab.", false); return;
            }
            try {
                output.setText(rawQuery(q));
                showStatus(status, "✓  Query executed successfully.", true);
            } catch (Exception ex) {
                showStatus(status, "✗  " + cleanOraMsg(ex.getMessage()), false);
            }
        });

        Label hint = new Label(
            "ℹ  Only SELECT statements are permitted.  " +
            "Use the predefined buttons above to see PL/SQL functions in action.");
        hint.setStyle("-fx-text-fill:" + MUTED + "; -fx-font-size:11.5px;" +
                      "-fx-font-style:italic; -fx-font-family:'Segoe UI';");

        page.getChildren().addAll(ph1, btnRow, ph2, input, hint, runBtn, status, output);
        return scrollWrap(page);
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  DB HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    /** Generates next ID using the named Oracle sequence, e.g. "S1001", "E1", etc. */
    private String nextId(String seq, String prefix) throws SQLException {
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT " + seq + ".NEXTVAL FROM DUAL")) {
            rs.next();
            return prefix + rs.getString(1);
        }
    }

    /** Runs a SELECT and formats result as ASCII table with fixed column headers. */
    private String runQuery(String sql, String[] headers) {
        StringBuilder sb = new StringBuilder();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int c = headers.length;
            int[] w = new int[c];
            for (int i = 0; i < c; i++) w[i] = headers[i].length();
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                String[] row = new String[c];
                for (int i = 0; i < c; i++) {
                    String v = rs.getString(i + 1);
                    row[i] = v == null ? "NULL" : v;
                    if (row[i].length() > w[i]) w[i] = row[i].length();
                }
                rows.add(row);
            }
            String sep = sep(w);
            sb.append(sep).append("\n");
            for (int i = 0; i < c; i++) sb.append("| ").append(pad(headers[i], w[i])).append(" ");
            sb.append("|\n").append(sep).append("\n");
            for (String[] row : rows) {
                for (int i = 0; i < c; i++) sb.append("| ").append(pad(row[i], w[i])).append(" ");
                sb.append("|\n");
            }
            sb.append(sep).append("\n").append(rows.size()).append(" row(s) returned.");
        } catch (SQLException ex) {
            sb.append("Error: ").append(cleanOraMsg(ex.getMessage()));
        }
        return sb.toString();
    }

    /** Runs a raw SELECT, using ResultSetMetaData for dynamic headers. */
    private String rawQuery(String sql) throws SQLException {
        StringBuilder sb = new StringBuilder();
        try (Statement st = DBConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            ResultSetMetaData meta = rs.getMetaData();
            int c = meta.getColumnCount();
            String[] headers = new String[c];
            for (int i = 0; i < c; i++) headers[i] = meta.getColumnName(i + 1);
            int[] w = new int[c];
            for (int i = 0; i < c; i++) w[i] = headers[i].length();
            java.util.List<String[]> rows = new java.util.ArrayList<>();
            while (rs.next()) {
                String[] row = new String[c];
                for (int i = 0; i < c; i++) {
                    String v = rs.getString(i + 1);
                    row[i] = v == null ? "NULL" : v;
                    if (row[i].length() > w[i]) w[i] = row[i].length();
                }
                rows.add(row);
            }
            String sep = sep(w);
            sb.append(sep).append("\n");
            for (int i = 0; i < c; i++) sb.append("| ").append(pad(headers[i], w[i])).append(" ");
            sb.append("|\n").append(sep).append("\n");
            for (String[] row : rows) {
                for (int i = 0; i < c; i++) sb.append("| ").append(pad(row[i], w[i])).append(" ");
                sb.append("|\n");
            }
            sb.append(sep).append("\n").append(rows.size()).append(" row(s) returned.");
        }
        return sb.toString();
    }

    private String sep(int[] widths) {
        StringBuilder sb = new StringBuilder("+");
        for (int w : widths) sb.append("-".repeat(w + 2)).append("+");
        return sb.toString();
    }

    private String pad(String s, int w) {
        return s.length() >= w ? s : s + " ".repeat(w - s.length());
    }

    /** Strips verbose Oracle ORA- prefix for cleaner UI messages. */
    private String cleanOraMsg(String raw) {
        if (raw == null) return "Unknown error.";
        // Keep the user-friendly part after "ORA-2XXXX: "
        int idx = raw.indexOf("ORA-2");
        if (idx >= 0) {
            int colon = raw.indexOf(':', idx);
            if (colon >= 0 && colon < raw.length() - 1)
                return raw.substring(colon + 2).split("\n")[0].trim();
        }
        return raw.split("\n")[0].trim();
    }

    private void loadStudents(ComboBox<String> cb) {
        new Thread(() -> {
            try (Statement st = DBConnection.getConnection().createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT STUDENT_ID,NAME FROM STUDENT ORDER BY STUDENT_ID")) {
                ObservableList<String> list = FXCollections.observableArrayList();
                while (rs.next()) list.add(rs.getString(1) + " | " + rs.getString(2));
                Platform.runLater(() -> cb.setItems(list));
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadStudents(ListView<String> lv) {
        new Thread(() -> {
            try (Statement st = DBConnection.getConnection().createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT STUDENT_ID,NAME FROM STUDENT ORDER BY STUDENT_ID")) {
                ObservableList<String> list = FXCollections.observableArrayList();
                while (rs.next()) list.add(rs.getString(1) + " | " + rs.getString(2));
                Platform.runLater(() -> lv.setItems(list));
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadEvents(ComboBox<String> cb, String type) {
        new Thread(() -> {
            try (PreparedStatement ps = DBConnection.getConnection().prepareStatement(
                     "SELECT EVENT_ID,EVENT_NAME FROM EVENT WHERE EVENT_TYPE=? ORDER BY EVENT_ID")) {
                ps.setString(1, type);
                ResultSet rs = ps.executeQuery();
                ObservableList<String> list = FXCollections.observableArrayList();
                while (rs.next()) list.add(rs.getString(1) + " | " + rs.getString(2));
                Platform.runLater(() -> cb.setItems(list));
            } catch (Exception ignored) {}
        }).start();
    }

    private void loadTeams(ComboBox<String> cb) {
        new Thread(() -> {
            try (Statement st = DBConnection.getConnection().createStatement();
                 ResultSet rs = st.executeQuery(
                     "SELECT TEAM_ID,TEAM_NAME FROM TEAM ORDER BY TEAM_ID")) {
                ObservableList<String> list = FXCollections.observableArrayList();
                while (rs.next()) list.add(rs.getString(1) + " | " + rs.getString(2));
                Platform.runLater(() -> cb.setItems(list));
            } catch (Exception ignored) {}
        }).start();
    }

    // ═════════════════════════════════════════════════════════════════════════
    //  UI FACTORY HELPERS
    // ═════════════════════════════════════════════════════════════════════════

    private void addHeader(VBox page, String emoji, String title, String sub) {
        HBox hrow = new HBox(14);
        hrow.setAlignment(Pos.CENTER_LEFT);
        Label ico = new Label(emoji);
        ico.setStyle("-fx-font-size:28px;");
        VBox txt = new VBox(3);
        Label t = new Label(title);
        t.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:26px;" +
                   "-fx-font-weight:bold; -fx-font-family:'Segoe UI';");
        Label s = new Label(sub);
        s.setStyle(S_LABEL_MUTED);
        txt.getChildren().addAll(t, s);
        hrow.getChildren().addAll(ico, txt);
        Separator sep = new Separator();
        sep.setStyle("-fx-background-color:" + BORDER + ";");
        page.getChildren().addAll(hrow, sep);
    }

    private HBox row(String labelTxt, javafx.scene.Node ctrl) {
        HBox h = new HBox(16);
        h.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(labelTxt);
        lbl.setStyle(S_LABEL);
        lbl.setMinWidth(165);
        HBox.setHgrow(ctrl, Priority.ALWAYS);
        if (ctrl instanceof Region r) r.setMaxWidth(Double.MAX_VALUE);
        h.getChildren().addAll(lbl, ctrl);
        return h;
    }

    private TextField field(String prompt) {
        TextField tf = new TextField();
        tf.setPromptText(prompt);
        tf.setStyle(S_FIELD);
        return tf;
    }

    @SafeVarargs
    private <T> ComboBox<T> combo(T... items) {
        ComboBox<T> cb = new ComboBox<>(FXCollections.observableArrayList(items));
        styleCombo(cb);
        return cb;
    }

    private void styleCombo(ComboBox<?> cb) {
        cb.setStyle(S_COMBO);
        cb.setMaxWidth(Double.MAX_VALUE);
    }

    private DatePicker datePicker() {
        DatePicker dp = new DatePicker();
        dp.setStyle(S_FIELD);
        dp.setMaxWidth(Double.MAX_VALUE);
        return dp;
    }

    private TextArea outputArea(int rows) {
        TextArea ta = new TextArea();
        ta.setStyle(S_OUTPUT);
        ta.setEditable(false);
        ta.setPrefRowCount(rows);
        ta.setWrapText(false);
        return ta;
    }

    private Button primaryBtn(String t)   { Button b = new Button(t); b.setStyle(S_BTN_PRIMARY);   return b; }
    private Button secondaryBtn(String t) { Button b = new Button(t); b.setStyle(S_BTN_SECONDARY); return b; }

    private Label statusLabel() {
        Label l = new Label("");
        l.setStyle("-fx-font-size:12.5px; -fx-font-family:'Segoe UI';");
        return l;
    }

    private void showStatus(Label l, String msg, boolean ok) {
        l.setText(msg);
        l.setStyle("-fx-text-fill:" + (ok ? SUCCESS : DANGER) + ";" +
                   "-fx-font-size:12.5px; -fx-font-family:'Segoe UI';");
    }

    private Label sectionLabel(String t) {
        Label l = new Label(t);
        l.setStyle("-fx-text-fill:" + TEXT + "; -fx-font-size:14px;" +
                   "-fx-font-weight:bold; -fx-font-family:'Segoe UI';");
        return l;
    }

    private TabPane tabPane() {
        TabPane tp = new TabPane();
        tp.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tp.setStyle("-fx-background-color:" + BG + "; -fx-tab-min-height:38px;");
        return tp;
    }

    private Tab tab(String title, javafx.scene.Node content) {
        Tab t = new Tab(title);
        t.setContent(content instanceof ScrollPane ? content : new VBox(content));
        return t;
    }

    private VBox padded(VBox v) { v.setPadding(new Insets(20, 0, 0, 0)); return v; }

    private ScrollPane scrollWrap(javafx.scene.Node content) {
        ScrollPane sp = new ScrollPane(content);
        sp.setFitToWidth(true);
        sp.setStyle("-fx-background-color:" + BG + "; -fx-background:" + BG + ";");
        return sp;
    }

    private String cardStyle() {
        return "-fx-background-color:" + CARD_BG + ";" +
               "-fx-border-color:" + BORDER + ";" +
               "-fx-border-radius:10; -fx-background-radius:10;";
    }
}
