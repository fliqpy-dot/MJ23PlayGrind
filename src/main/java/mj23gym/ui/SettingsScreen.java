package mj23gym.ui;

import javafx.animation.FadeTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import javafx.util.Duration;
import mj23gym.util.DatabaseConnection;

/**
 * MJ23 Playgrind Gym – Settings Screen
 * Tabs: Security | Reports | Help | About
 */
public class SettingsScreen extends Application {

    static final String BG_MAIN     = "#1a1a2e";
    static final String BG_SIDEBAR  = "#0d1b2a";
    static final String BG_CARD     = "#1e2a3a";
    static final String ACCENT      = "#e63946";
    static final String ACCENT_DARK = "#c0303b";
    static final String TEXT_WHITE  = "#ffffff";
    static final String TEXT_MUTED  = "#b0bec5";
    static final String TEXT_DIM    = "#607080";
    static final String BORDER      = "#253545";
    static final String SUCCESS     = "#4caf50";
    static final String WARNING     = "#ff9800";
    static final String INFO        = "#2196f3";

    @Override
    public void start(Stage stage) {
        stage.setTitle("MJ23 Playgrind Gym – Settings");
        BorderPane root = new BorderPane();
        root.setPrefSize(1200, 720);
        root.setStyle("-fx-background-color: " + BG_MAIN + ";");
        root.setLeft(buildSidebar());
        root.setCenter(buildContent());
        Scene scene = new Scene(root, 1200, 720);
        stage.setScene(scene);
        stage.setResizable(true);
        stage.setMinWidth(1000);
        stage.setMinHeight(650);
        stage.show();
    }

    private VBox buildSidebar() {
        VBox sidebar = new VBox();
        sidebar.setPrefWidth(230); sidebar.setMinWidth(230); sidebar.setMaxWidth(230);
        sidebar.setStyle("-fx-background-color: " + BG_SIDEBAR + ";");
        Rectangle topAccent = new Rectangle(230, 5); topAccent.setFill(Color.web(ACCENT));
        HBox logoArea = new HBox(12); logoArea.setAlignment(Pos.CENTER_LEFT); logoArea.setPadding(new Insets(22, 20, 22, 20));
        StackPane badge = new StackPane(); badge.setPrefSize(42, 42);
        Rectangle bb = new Rectangle(42, 42); bb.setArcWidth(10); bb.setArcHeight(10); bb.setFill(Color.web(ACCENT));
        Text bt = new Text("MJ"); bt.setFont(Font.font("Georgia", FontWeight.BOLD, 16)); bt.setFill(Color.WHITE);
        badge.getChildren().addAll(bb, bt);
        VBox lt = new VBox(1);
        Text l1 = new Text("MJ23 PLAYGRIND"); l1.setFont(Font.font("Georgia", FontWeight.BOLD, 11)); l1.setFill(Color.web(TEXT_WHITE));
        Text l2 = new Text("GYM"); l2.setFont(Font.font("Georgia", FontWeight.BOLD, 11)); l2.setFill(Color.web(ACCENT));
        lt.getChildren().addAll(l1, l2); logoArea.getChildren().addAll(badge, lt);
        String[][] items = {
            {"🏠","Dashboard"},{"👥","Member Management"},{"💳","Payment & Billing"},
            {"📦","Inventory"},{"🏋","Equipment"},{"🛒","Point of Sale"},{"📊","Reports"}
        };
        VBox menu = new VBox(2); menu.setPadding(new Insets(0, 10, 0, 10));
        for (String[] it : items) menu.getChildren().add(buildMenuItem(it[0], it[1], false));
        String[][] sys = {{"⚙","Settings"},{"❓","Help"},{"ℹ","About"}};
        VBox sysMenu = new VBox(2); sysMenu.setPadding(new Insets(0, 10, 0, 10));
        for (String[] it : sys) sysMenu.getChildren().add(buildMenuItem(it[0], it[1], it[1].equals("Settings")));
        Region sp = new Region(); VBox.setVgrow(sp, Priority.ALWAYS);
        Rectangle d1 = new Rectangle(230, 1); d1.setFill(Color.web(BORDER));
        Rectangle d2 = new Rectangle(230, 1); d2.setFill(Color.web(BORDER));
        sidebar.getChildren().addAll(topAccent, logoArea, d1, makeSecLbl("MAIN MENU"), menu, d2, makeSecLbl("SYSTEM"), sysMenu, sp);
        return sidebar;
    }

    private HBox buildMenuItem(String icon, String label, boolean active) {
        HBox item = new HBox(12); item.setAlignment(Pos.CENTER_LEFT); item.setPadding(new Insets(11, 16, 11, 16)); item.setCursor(javafx.scene.Cursor.HAND);
        Rectangle bar = new Rectangle(3, 36); bar.setArcWidth(3); bar.setArcHeight(3); bar.setFill(active ? Color.web(ACCENT) : Color.TRANSPARENT);
        Text ico = new Text(icon); ico.setFont(Font.font(14));
        Text lbl = new Text(label); lbl.setFont(Font.font("Verdana", active ? FontWeight.BOLD : FontWeight.NORMAL, 12)); lbl.setFill(active ? Color.web(TEXT_WHITE) : Color.web(TEXT_MUTED));
        item.getChildren().addAll(bar, ico, lbl);
        item.setStyle(active ? "-fx-background-color: " + BG_CARD + "; -fx-background-radius: 8;" : "-fx-background-color: transparent; -fx-background-radius: 8;");
        if (!active) {
            item.setOnMouseEntered(e -> item.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 8;"));
            item.setOnMouseExited(e -> item.setStyle("-fx-background-color: transparent; -fx-background-radius: 8;"));
        }
        return item;
    }

    private Label makeSecLbl(String t) {
        Label l = new Label(t); l.setFont(Font.font("Verdana", FontWeight.BOLD, 9)); l.setTextFill(Color.web(TEXT_DIM)); l.setPadding(new Insets(8, 0, 6, 20)); return l;
    }

    private final boolean showAboutByDefault;

    public SettingsScreen() {
        this(false);
    }

    public SettingsScreen(boolean showAboutByDefault) {
        this.showAboutByDefault = showAboutByDefault;
    }

    public VBox buildContent() {
        VBox content = new VBox(0);
        content.setStyle("-fx-background-color: " + BG_MAIN + ";");

        HBox topBar = new HBox();
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(18, 28, 18, 28));
        topBar.setStyle("-fx-background-color: " + BG_CARD + "; -fx-border-color: transparent transparent " + BORDER + " transparent; -fx-border-width: 0 0 1 0;");
        VBox pg = new VBox(2);
        Text t1 = new Text(showAboutByDefault ? "About" : "Settings");
        t1.setFont(Font.font("Georgia", FontWeight.BOLD, 20));
        t1.setFill(Color.web(TEXT_WHITE));
        Text t2 = new Text(showAboutByDefault ? "Information about this application and its build details" : "Configure system preferences and security options");
        t2.setFont(Font.font("Verdana", 11));
        t2.setFill(Color.web(TEXT_MUTED));
        pg.getChildren().addAll(t1, t2);
        topBar.getChildren().add(pg);

        ScrollPane scroll = new ScrollPane();
        scroll.setFitToWidth(true);
        scroll.setStyle("-fx-background: " + BG_MAIN + "; -fx-background-color: " + BG_MAIN + ";");
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        VBox body = new VBox(0);
        body.setStyle("-fx-background-color: " + BG_MAIN + ";");

        // Settings tabs
        HBox tabRow = new HBox(0);
        tabRow.setStyle("-fx-background-color: " + BG_CARD + "; -fx-border-color: transparent transparent " + BORDER + " transparent; -fx-border-width: 0 0 1 0;");
        String[] tabs = {"🔒  Security", "📊  Reports", "❓  Help", "ℹ  About"};
        Button[] tabButtons = new Button[tabs.length];
        VBox tabContent = new VBox(24);
        tabContent.setPadding(new Insets(26, 28, 26, 28));
        tabContent.setStyle("-fx-background-color: " + BG_MAIN + ";");

        for (int i = 0; i < tabs.length; i++) {
            int idx = i;
            boolean active = (showAboutByDefault && i == 3) || (!showAboutByDefault && i == 0);
            Button tab = new Button(tabs[i]);
            tab.setFont(Font.font("Verdana", active ? FontWeight.BOLD : FontWeight.NORMAL, 12));
            tab.setPrefHeight(46);
            tab.setPadding(new Insets(0, 24, 0, 24));
            tab.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + (active ? TEXT_WHITE : TEXT_MUTED) + ";" +
                "-fx-border-color: transparent transparent " + (active ? ACCENT : "transparent") + " transparent;" +
                "-fx-border-width: 0 0 3 0;" +
                "-fx-cursor: hand;"
            );
            tab.setOnAction(e -> setActiveTab(tabButtons, idx, tabContent, t1, t2));
            tabButtons[i] = tab;
            tabRow.getChildren().add(tab);
        }

        int initialIndex = showAboutByDefault ? 3 : 0;
        setActiveTab(tabButtons, initialIndex, tabContent, t1, t2);

        body.getChildren().addAll(tabRow, tabContent);
        scroll.setContent(body);
        content.getChildren().addAll(topBar, scroll);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        FadeTransition ft = new FadeTransition(Duration.millis(350), body);
        ft.setFromValue(0); ft.setToValue(1); ft.play();
        return content;
    }

    private void setActiveTab(Button[] buttons, int activeIndex, VBox tabContent, Text titleText, Text subtitleText) {
        for (int i = 0; i < buttons.length; i++) {
            Button tab = buttons[i];
            boolean active = i == activeIndex;
            tab.setFont(Font.font("Verdana", active ? FontWeight.BOLD : FontWeight.NORMAL, 12));
            tab.setStyle(
                "-fx-background-color: transparent;" +
                "-fx-text-fill: " + (active ? TEXT_WHITE : TEXT_MUTED) + ";" +
                "-fx-border-color: transparent transparent " + (active ? ACCENT : "transparent") + " transparent;" +
                "-fx-border-width: 0 0 3 0;" +
                "-fx-cursor: hand;"
            );
        }
        tabContent.getChildren().setAll(switch (activeIndex) {
            case 1 -> buildReportsTabContent();
            case 2 -> buildHelpTabContent();
            case 3 -> buildAboutTabContent();
            default -> buildSecurityTabContent();
        });

        switch (activeIndex) {
            case 1 -> {
                titleText.setText("Reports");
                subtitleText.setText("Export and review key system reports.");
            }
            case 2 -> {
                titleText.setText("Help");
                subtitleText.setText("Guides and troubleshooting for the MJ23 Management System.");
            }
            case 3 -> {
                titleText.setText("About");
                subtitleText.setText("Information about this application and its build details.");
            }
            default -> {
                titleText.setText("Settings");
                subtitleText.setText("Configure system preferences and security options.");
            }
        }
    }

    private VBox buildSecurityTabContent() {
        VBox content = new VBox(24);

        VBox dbCard = buildSectionCard("🗄️  Database Status", "View and refresh the current database connection");
        Label dbStatusLabel = new Label();
        dbStatusLabel.setFont(Font.font("Verdana", 12));
        dbStatusLabel.setTextFill(Color.web(TEXT_WHITE));
        dbStatusLabel.setWrapText(true);
        dbStatusLabel.setMaxWidth(Double.MAX_VALUE);
        dbStatusLabel.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10; -fx-padding: 16;");
        updateDatabaseStatus(dbStatusLabel);
        Button refreshDbBtn = makeAccentBtn("Refresh Connection");
        refreshDbBtn.setOnAction(e -> updateDatabaseStatus(dbStatusLabel));
        HBox dbActions = new HBox(refreshDbBtn);
        dbActions.setAlignment(Pos.CENTER_RIGHT);
        dbActions.setPadding(new Insets(0, 8, 0, 0));
        dbCard.getChildren().addAll(dbStatusLabel, dbActions);

        VBox pwCard = buildSectionCard("🔒  Change Password", "Update your account password");
        GridPane pwForm = new GridPane(); pwForm.setHgap(16); pwForm.setVgap(14);
        ColumnConstraints cc1 = new ColumnConstraints(); cc1.setPercentWidth(50);
        ColumnConstraints cc2 = new ColumnConstraints(); cc2.setPercentWidth(50);
        pwForm.getColumnConstraints().addAll(cc1, cc2);
        pwForm.add(buildFG("CURRENT PASSWORD", "Enter current password", true), 0, 0, 2, 1);
        pwForm.add(buildFG("NEW PASSWORD", "Enter new password", true), 0, 1);
        pwForm.add(buildFG("CONFIRM NEW PASSWORD", "Re-enter new password", true), 1, 1);
        HBox pwBtn = new HBox(); pwBtn.setAlignment(Pos.CENTER_RIGHT);
        pwBtn.getChildren().add(makeAccentBtn("Update Password"));
        pwCard.getChildren().addAll(pwForm, pwBtn);

        VBox accessCard = buildSectionCard("👤  Access Control", "Manage user roles and permissions");
        String[][] users = {{"admin", "Administrator", "Full Access", "Active"}, {"staff01", "Front Desk", "Limited Access", "Active"}, {"staff02", "Front Desk", "Limited Access", "Inactive"}};
        VBox userList = new VBox(0);
        userList.setStyle("-fx-background-color: " + BG_MAIN + "; -fx-background-radius: 8; -fx-border-color: " + BORDER + "; -fx-border-radius: 8; -fx-border-width: 1;");
        for (int i = 0; i < users.length; i++) {
            String bg = (i % 2 == 0) ? BG_MAIN : BG_CARD;
            HBox uRow = new HBox(14); uRow.setPadding(new Insets(12, 16, 12, 16)); uRow.setAlignment(Pos.CENTER_LEFT);
            uRow.setStyle("-fx-background-color: " + bg + ";");
            Label uName = new Label(users[i][0]); uName.setFont(Font.font("Verdana", FontWeight.BOLD, 12)); uName.setTextFill(Color.web(TEXT_WHITE));
            Label uRole = new Label(users[i][1]); uRole.setFont(Font.font("Verdana", 11)); uRole.setTextFill(Color.web(TEXT_MUTED));
            Label uPerm = new Label(users[i][2]); uPerm.setFont(Font.font("Verdana", 10)); uPerm.setTextFill(Color.web(INFO));
            uPerm.setStyle("-fx-background-color: rgba(33,150,243,0.12); -fx-background-radius: 8; -fx-padding: 2 8 2 8;");
            Region uSp = new Region(); HBox.setHgrow(uSp, Priority.ALWAYS);
            Label uStatus = new Label(users[i][3]);
            uStatus.setFont(Font.font("Verdana", FontWeight.BOLD, 10));
            boolean active = users[i][3].equals("Active");
            uStatus.setTextFill(Color.web(active ? SUCCESS : ACCENT));
            uStatus.setStyle("-fx-background-color: " + (active ? "rgba(76,175,80,0.15)" : "rgba(230,57,70,0.15)") + "; -fx-background-radius: 10; -fx-padding: 3 10 3 10;");
            Button editU = makeIconBtn("✏", WARNING);
            uRow.getChildren().addAll(uName, uRole, uPerm, uSp, uStatus, editU);
            userList.getChildren().add(uRow);
        }
        HBox addUserBtn = new HBox(); addUserBtn.setAlignment(Pos.CENTER_RIGHT);
        addUserBtn.getChildren().add(makeAccentBtn("＋  Add Staff Account"));
        accessCard.getChildren().addAll(userList, addUserBtn);

        VBox sysCard = buildSectionCard("⚙  System Preferences", "General system configuration");
        String[][] prefs = {{"Gym Name", "MJ23 Playgrind Gym"}, {"Location", "Taguig City, Philippines"}, {"Currency", "PHP (₱)"}, {"Default Membership", "Monthly"}};
        GridPane prefGrid = new GridPane(); prefGrid.setHgap(16); prefGrid.setVgap(14);
        ColumnConstraints pc1 = new ColumnConstraints(); pc1.setPercentWidth(50);
        ColumnConstraints pc2 = new ColumnConstraints(); pc2.setPercentWidth(50);
        prefGrid.getColumnConstraints().addAll(pc1, pc2);
        for (int i = 0; i < prefs.length; i++) {
            VBox fg = new VBox(6);
            Label lbl = new Label(prefs[i][0].toUpperCase()); lbl.setFont(Font.font("Verdana", FontWeight.BOLD, 9)); lbl.setTextFill(Color.web(TEXT_MUTED));
            TextField tf = new TextField(prefs[i][1]); tf.setPrefHeight(40); applyFieldStyle(tf);
            fg.getChildren().addAll(lbl, tf);
            prefGrid.add(fg, i % 2, i / 2);
        }
        HBox savePrefBtn = new HBox(); savePrefBtn.setAlignment(Pos.CENTER_RIGHT);
        savePrefBtn.getChildren().add(makeAccentBtn("Save Preferences"));
        sysCard.getChildren().addAll(prefGrid, savePrefBtn);

        content.getChildren().addAll(dbCard, pwCard, accessCard, sysCard);
        return content;
    }

    private VBox buildReportsTabContent() {
        VBox content = new VBox(24);
        VBox reportCard = buildSectionCard("📈  Report Center", "Generate and export key system reports.");
        Label reportInfo = new Label("Create summaries for membership, payments, inventory, and daily activity.");
        reportInfo.setFont(Font.font("Verdana", 12));
        reportInfo.setTextFill(Color.web(TEXT_WHITE));
        reportInfo.setWrapText(true);
        reportInfo.setMaxWidth(Double.MAX_VALUE);
        reportInfo.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10; -fx-padding: 16;");

        HBox reportButtons = new HBox(12);
        reportButtons.getChildren().addAll(
            makeAccentBtn("Daily Report"),
            makeAccentBtn("Monthly Report"),
            makeAccentBtn("Member Activity")
        );
        reportButtons.setAlignment(Pos.CENTER_LEFT);

        reportCard.getChildren().addAll(reportInfo, reportButtons);
        content.getChildren().add(reportCard);
        return content;
    }

    private VBox buildHelpTabContent() {
        VBox content = new VBox(24);
        VBox helpCard = buildSectionCard("❓  Help & Support", "Find answers, documentation, and support resources.");
        Label helpText = new Label(
            "If you need assistance, use the support options below or consult the user guide. " +
            "For technical issues, verify your database connection and application configuration."
        );
        helpText.setFont(Font.font("Verdana", 12));
        helpText.setTextFill(Color.web(TEXT_WHITE));
        helpText.setWrapText(true);
        helpText.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10; -fx-padding: 16;");

        VBox contactBox = new VBox(12);
        contactBox.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; -fx-padding: 18; -fx-border-color: " + BORDER + "; -fx-border-width: 1; -fx-border-radius: 12;");
        Label contactTitle = new Label("Support Contact");
        contactTitle.setFont(Font.font("Verdana", FontWeight.BOLD, 13));
        contactTitle.setTextFill(Color.web(TEXT_WHITE));
        Label contactDetails = new Label("Email: support@playgrindgym.com\nPhone: +63 915 123 4567\nWorking hours: Mon-Fri 9:00 AM – 6:00 PM");
        contactDetails.setFont(Font.font("Verdana", 11));
        contactDetails.setTextFill(Color.web(TEXT_MUTED));
        contactBox.getChildren().addAll(contactTitle, contactDetails);

        helpCard.getChildren().addAll(helpText, contactBox);
        content.getChildren().add(helpCard);
        return content;
    }

    private VBox buildAboutTabContent() {
        VBox content = new VBox(24);
        VBox aboutCard = buildSectionCard("ℹ  About MJ23 Playgrind Gym", "Application details, authors, and runtime information.");

        Label aboutText = new Label(
            "MJ23 Playgrind Gym is a desktop management system built to help gym owners " +
            "manage members, payments, inventory, and reports in a single unified interface."
        );
        aboutText.setFont(Font.font("Verdana", 12));
        aboutText.setTextFill(Color.web(TEXT_WHITE));
        aboutText.setWrapText(true);
        aboutText.setStyle("-fx-background-color: rgba(255,255,255,0.04); -fx-background-radius: 10; -fx-padding: 16;");

        VBox infoRows = new VBox(14);
        infoRows.getChildren().addAll(
            makeInfoRow("Version", "1.0.0"),
            makeInfoRow("Build Date", "May 14, 2026"),
            makeInfoRow("Developed by", "MJ23 Development Team"),
            makeInfoRow("License", "Proprietary - for internal gym administration use only")
        );

        aboutCard.getChildren().addAll(aboutText, infoRows);
        content.getChildren().add(aboutCard);
        return content;
    }

    private HBox makeInfoRow(String label, String value) {
        HBox row = new HBox(12);
        row.setAlignment(Pos.CENTER_LEFT);
        Label lbl = new Label(label + ":");
        lbl.setFont(Font.font("Verdana", FontWeight.BOLD, 11));
        lbl.setTextFill(Color.web(TEXT_MUTED));
        Label val = new Label(value);
        val.setFont(Font.font("Verdana", 11));
        val.setTextFill(Color.web(TEXT_WHITE));
        row.getChildren().addAll(lbl, val);
        return row;
    }

    private VBox buildSectionCard(String title, String sub) {
        VBox card = new VBox(16); card.setPadding(new Insets(24));
        card.setStyle("-fx-background-color: " + BG_CARD + "; -fx-background-radius: 12; -fx-border-color: " + BORDER + "; -fx-border-radius: 12; -fx-border-width: 1;");
        DropShadow ds = new DropShadow(); ds.setColor(Color.web("#000", 0.25)); ds.setRadius(10); ds.setOffsetY(4); card.setEffect(ds);
        VBox hdr = new VBox(3);
        Text t = new Text(title); t.setFont(Font.font("Verdana", FontWeight.BOLD, 14)); t.setFill(Color.web(TEXT_WHITE));
        Text s = new Text(sub); s.setFont(Font.font("Verdana", 11)); s.setFill(Color.web(TEXT_MUTED));
        Rectangle ul = new Rectangle(40, 2); ul.setFill(Color.web(ACCENT)); ul.setArcWidth(2); ul.setArcHeight(2);
        hdr.getChildren().addAll(t, s, ul);
        card.getChildren().add(hdr);
        return card;
    }

    private VBox buildFG(String label, String prompt, boolean isPass) {
        VBox g = new VBox(6);
        Label lbl = new Label(label); lbl.setFont(Font.font("Verdana", FontWeight.BOLD, 9)); lbl.setTextFill(Color.web(TEXT_MUTED));
        TextField tf = isPass ? new PasswordField() : new TextField();
        tf.setPromptText(prompt); tf.setPrefHeight(40); applyFieldStyle(tf);
        g.getChildren().addAll(lbl, tf);
        return g;
    }

    private void applyFieldStyle(TextField f) {
        f.setStyle("-fx-background-color: " + BG_MAIN + "; -fx-border-color: " + BORDER + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: " + TEXT_WHITE + "; -fx-prompt-text-fill: " + TEXT_DIM + "; -fx-padding: 0 12 0 12; -fx-font-family: Verdana; -fx-font-size: 12;");
        f.focusedProperty().addListener((o, old, foc) -> f.setStyle("-fx-background-color: " + BG_MAIN + "; -fx-border-color: " + (foc ? ACCENT : BORDER) + "; -fx-border-radius: 8; -fx-background-radius: 8; -fx-text-fill: " + TEXT_WHITE + "; -fx-prompt-text-fill: " + TEXT_DIM + "; -fx-padding: 0 12 0 12; -fx-font-family: Verdana; -fx-font-size: 12;"));
    }

    private Button makeAccentBtn(String text) {
        Button b = new Button(text); b.setPrefHeight(38); b.setPadding(new Insets(0, 18, 0, 18));
        b.setFont(Font.font("Verdana", FontWeight.BOLD, 12));
        b.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: " + ACCENT_DARK + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: " + ACCENT + "; -fx-text-fill: white; -fx-background-radius: 8; -fx-cursor: hand;"));
        return b;
    }

    private Button makeIconBtn(String icon, String color) {
        Button b = new Button(icon);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: " + color + "; -fx-font-size: 13; -fx-cursor: hand; -fx-padding: 3 6 3 6; -fx-background-radius: 6;");
        return b;
    }

    private void updateDatabaseStatus(Label statusLabel) {
        boolean connected = DatabaseConnection.testConnection();
        statusLabel.setText(connected
            ? "Connected to " + DatabaseConnection.getConnectionInfo()
            : "Database connection unavailable. Verify your MySQL server and update db.properties or environment variables.");
        statusLabel.setTextFill(Color.web(connected ? SUCCESS : ACCENT));
    }

    public static void main(String[] args) { launch(args); }
}
