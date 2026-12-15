package az.miyav.desktop.user;

import az.miyav.desktop.WindowFrame;
import az.miyav.desktop.admin.Components;
import az.miyav.domain.location.Districts;
import az.miyav.domain.pet.Pet;
import az.miyav.domain.user.User;
import az.miyav.domain.user.PublicProfile;
import az.miyav.domain.walk.MemberStats;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** The member's own profile: name, city, phone and who may see it, bio, photo and password. */
public final class ProfilePage extends UserPage {
    private static final String SUPPORT_WHATSAPP = "994503477306";
    private static final double AVATAR = 128;
    private final Label earnings = Components.label("—", "stat-value");
    private final Label completed = Components.label("0", "stat-value");
    private final Label rating = Components.label("—", "stat-value");
    private final Label ratingCaption = Components.label("", "stat-label");
    private HBox statsRow;
    private final StackPane avatar = new StackPane();
    private final Label email = Components.label("", "muted");
    private final TextField fullName = new TextField();
    private final ComboBox<String> city = new ComboBox<>();
    private final ComboBox<String> district = new ComboBox<>();
    private final TextField phone = new TextField();
    private final CheckBox phonePublic = new CheckBox();
    private final TextArea bio = new TextArea();
    private final Label profileStatus = Components.wrapped("", "muted");
    private final PasswordField currentPassword = new PasswordField();
    private final PasswordField newPassword = new PasswordField();
    private final Label passwordStatus = Components.wrapped("", "muted");
    private VBox passwordCard;
    private User user;

    public ProfilePage(UserContext context) {
        super(context);
    }

    @Override
    public String id() {
        return "profile";
    }

    @Override
    public String titleKey() {
        return "user.nav.profile";
    }

    @Override
    public String icon() {
        return "👤";
    }

    @Override
    protected Node build() {
        avatar.setMinSize(AVATAR, AVATAR);
        avatar.setMaxSize(AVATAR, AVATAR);
        Button changePhoto = new Button(text("user.profile.avatar"));
        changePhoto.getStyleClass().add("ghost");
        changePhoto.setOnAction(event -> changeAvatar());
        VBox identity = new VBox(8, avatar, email, changePhoto);
        identity.setAlignment(Pos.TOP_CENTER);

        city.getItems().setAll(new ArrayList<>(az.miyav.domain.location.Cities.ALL));
        city.setOnAction(event -> fillDistricts(city.getValue(), ""));
        fullName.setPromptText(text("auth.full_name"));
        phone.setPromptText("+994 50 123 45 67");
        phonePublic.setText(text("user.profile.phone_public"));
        bio.setPromptText(text("user.profile.bio"));
        bio.setPrefRowCount(3);
        bio.setWrapText(true);
        bio.setTextFormatter(new javafx.scene.control.TextFormatter<String>(change ->
                change.getControlNewText().length() <= 200 ? change : null));

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.getColumnConstraints().setAll(labelColumn(), new javafx.scene.layout.ColumnConstraints());
        form.addRow(0, Components.label(text("auth.full_name"), "caption"), fullName);
        form.addRow(1, Components.label(text("discover.city"), "caption"), city);
        form.addRow(2, Components.label(text("profile.district"), "caption"), district);
        form.addRow(3, Components.label(text("profile.phone"), "caption"), phone);
        form.add(phonePublic, 1, 4);
        form.addRow(5, Components.label(text("user.profile.bio"), "caption"), bio);
        fullName.setPrefWidth(360);
        city.setPrefWidth(360);
        district.setPrefWidth(360);
        Button save = new Button(text("profile.save"));
        save.getStyleClass().add("primary");
        save.setOnAction(event -> save());
        VBox details = Components.card(text("profile.title"), form, Components.row(12, save, profileStatus));

        currentPassword.setPromptText(text("user.profile.password_current"));
        newPassword.setPromptText(text("user.profile.password_new"));
        Button changePassword = new Button(text("user.profile.password"));
        changePassword.getStyleClass().add("ghost");
        changePassword.setOnAction(event -> changePassword());
        passwordCard = Components.card(text("user.profile.security"), currentPassword, newPassword,
                Components.row(12, changePassword, passwordStatus));
        currentPassword.setMaxWidth(360);
        newPassword.setMaxWidth(360);

        Button support = new Button("💬  " + text("user.profile.support"));
        support.getStyleClass().add("ghost");
        support.setOnAction(event -> context.openUrl("https://wa.me/" + SUPPORT_WHATSAPP + "?text="
                + java.net.URLEncoder.encode(text("user.profile.support_message"), java.nio.charset.StandardCharsets.UTF_8)
                .replace("+", "%20")));
        Button wallet = new Button("₼  " + text("user.nav.wallet"));
        wallet.getStyleClass().add("ghost");
        wallet.setOnAction(event -> context.open("wallet", null));
        Button jobs = new Button(text("user.nav.jobs"));
        jobs.getStyleClass().add("ghost");
        jobs.setOnAction(event -> context.open("jobs", null));
        Button listings = new Button(text("user.nav.listings"));
        listings.getStyleClass().add("ghost");
        listings.setOnAction(event -> context.open("listings", null));
        Button applications = new Button(text("user.nav.applications"));
        applications.getStyleClass().add("ghost");
        applications.setOnAction(event -> context.open("applications", null));
        Button notices = new Button(text("user.nav.notifications"));
        notices.getStyleClass().add("ghost");
        notices.setOnAction(event -> context.open("notifications", null));
        statsRow = ProfileStatTiles.row(
                ProfileStatTiles.tile(text("user.profile.tile_earnings"), earnings, null),
                ProfileStatTiles.tile(text("user.profile.tile_completed"), completed, null),
                ProfileStatTiles.tile(text("user.profile.tile_rating"), rating, ratingCaption));
        VBox walletCard = Components.card(text("user.profile.wallet_title"),
                Components.wrapped(text("user.profile.wallet_body"), "muted"), wallet);
        Button privacy = new Button(text("legal.privacy"));
        privacy.getStyleClass().add("ghost");
        privacy.setOnAction(event -> showText("legal.privacy", "legal.privacy_body"));
        Button blocked = new Button(text("user.profile.blocked"));
        blocked.getStyleClass().add("ghost");
        blocked.setOnAction(event -> showBlocked());
        VBox privacyCard = Components.card(text("user.profile.privacy"),
                Components.wrapped(text("user.profile.privacy_body"), "muted"),
                Components.row(12, privacy, blocked));
        VBox shortcuts = Components.card(text("user.member.activity"),
                Components.row(12, support), Components.row(12, jobs, listings, applications, notices));
        VBox column = new VBox(16, Components.card(identity), statsRow, walletCard, details, passwordCard, privacyCard, shortcuts);
        column.setMaxWidth(760);
        ScrollPane scroll = new ScrollPane(column);
        scroll.setFitToWidth(true);
        scroll.getStyleClass().add("detail-scroll");
        return scroll;
    }

    static javafx.scene.layout.ColumnConstraints labelColumn() {
        javafx.scene.layout.ColumnConstraints column = new javafx.scene.layout.ColumnConstraints();
        column.setMinWidth(130);
        return column;
    }

    @Override
    public void refresh() {
        passwordCard.setVisible(context.graph().session().usesPassword());
        passwordCard.setManaged(context.graph().session().usesPassword());
        context.load(() -> context.graph().users().current(context.session()), this::fill);
        context.load(this::loadFigures, this::showFigures, code -> showFigures(Figures.empty()));
    }

    private void fill(User loaded) {
        user = loaded;
        email.setText(loaded.email());
        fullName.setText(loaded.fullName());
        city.setValue(Pet.SUPPORTED_CITIES.contains(loaded.city()) ? loaded.city() : null);
        fillDistricts(city.getValue(), loaded.district());
        phone.setText(loaded.phone());
        phonePublic.setSelected(loaded.phonePublic());
        bio.setText(loaded.bio());
        profileStatus.setText("");
        renderAvatar(null);
        if (loaded.avatarPath() != null) {
            context.load(() -> context.graph().users().avatar(loaded), bytes -> renderAvatar(Components.image(bytes, 384, 384)),
                    code -> {
                    });
        }
    }

    private void fillDistricts(String selectedCity, String selected) {
        List<String> options = new ArrayList<>();
        options.add("");
        options.addAll(Districts.of(selectedCity));
        district.getItems().setAll(options);
        district.setValue(options.contains(selected) ? selected : "");
    }

    private void renderAvatar(Image image) {
        if (image == null) {
            String name = user == null ? "" : user.fullName().trim();
            avatar.getChildren().setAll(Components.avatar(name.isEmpty() ? "🐾" : name.substring(0, 1).toUpperCase(context.locale()), AVATAR));
            return;
        }
        javafx.scene.image.ImageView view = Components.cover(image, AVATAR, AVATAR);
        view.setClip(new Circle(AVATAR / 2, AVATAR / 2, AVATAR / 2));
        avatar.getChildren().setAll(view);
    }

    private void save() {
        String name = fullName.getText();
        String chosenCity = city.getValue();
        String chosenDistrict = district.getValue() == null ? "" : district.getValue();
        String number = phone.getText();
        String about = bio.getText();
        boolean visible = phonePublic.isSelected();
        profileStatus.setText("…");
        context.load(() -> context.graph().users().updateProfile(context.session(), name, chosenCity, chosenDistrict,
                number, about, visible), saved -> {
            fill(saved);
            profileStatus.setText(text("user.profile.saved"));
        }, code -> profileStatus.setText(text(code)));
    }

    private void changeAvatar() {
        File file = Jpeg.pick(context.window(), text("image.files"));
        if (file == null) {
            return;
        }
        profileStatus.setText("…");
        context.load(() -> context.graph().users().updateAvatar(context.session(), Jpeg.encode(file, 1024, Jpeg.LISTING_BYTES)),
                saved -> {
                    fill(saved);
                    profileStatus.setText(text("user.profile.saved"));
                }, code -> profileStatus.setText(text(code)));
    }

    private Figures loadFigures() {
        MemberStats stats = context.graph().walkListings().memberStats(context.session(), context.session().userId()).orElse(null);
        BigDecimal earned = null;
        int done = stats == null ? 0 : stats.completed();
        if (context.graph().wallets() != null) {
            try {
                var wallet = context.graph().wallets().wallet(context.session());
                earned = wallet.earned();
                if (stats == null) {
                    done = wallet.completedWalks();
                }
            } catch (RuntimeException ignored) {
                earned = null;
            }
        }
        return new Figures(stats, earned, done);
    }

    /** Three tiles under the profile. Missing earnings stay as a dash; a member with no reviews has no caption. */
    private void showFigures(Figures figures) {
        earnings.setText(figures.earned == null ? text("user.profile.tile_none") : text("user.profile.tile_money", money(figures.earned)));
        completed.setText(Integer.toString(figures.completed));
        if (figures.stats != null && figures.stats.showRating()) {
            rating.setText(text("user.profile.tile_stars", figures.stats.average().orElseThrow().toPlainString()));
            ratingCaption.setText(text("user.profile.tile_reviews", figures.stats.ratings()));
        } else {
            rating.setText(text("user.profile.tile_none"));
            ratingCaption.setText(" ");
        }
    }

    private static String money(BigDecimal amount) {
        BigDecimal plain = amount.stripTrailingZeros();
        return (plain.scale() < 0 ? plain.setScale(0) : plain).toPlainString();
    }

    private record Figures(MemberStats stats, BigDecimal earned, int completed) {
        static Figures empty() {
            return new Figures(null, null, 0);
        }
    }

    private void showText(String titleKey, String bodyKey) {
        Stage stage = new Stage();
        if (context.window() != null) {
            stage.initOwner(context.window());
        }
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle(text(titleKey));
        Label body = Components.wrapped(text(bodyKey));
        body.setMaxWidth(560);
        ScrollPane scroll = new ScrollPane(body);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportHeight(360);
        Button close = new Button("OK");
        close.getStyleClass().add("primary");
        close.setOnAction(event -> stage.close());
        VBox box = new VBox(16, Components.label(text(titleKey), "sheet-title"), scroll, close);
        box.setPadding(new javafx.geometry.Insets(22));
        stage.setScene(new javafx.scene.Scene(box, 620, 480));
        stage.setOnShown(event -> WindowFrame.keepInside(stage));
        stage.show();
    }

    private void showBlocked() {
        if (context.graph().safety() == null) {
            return;
        }
        context.load(() -> {
            var session = context.session();
            List<Blocked> people = new ArrayList<>();
            for (UUID id : context.graph().safety().blocked(session)) {
                String name = context.graph().discovery().publisher(session, id).map(PublicProfile::fullName).orElse("");
                people.add(new Blocked(id, name.isBlank() ? text("user.member.missing") : name));
            }
            return people;
        }, people -> {
            if (people.isEmpty()) {
                showText("user.profile.blocked", "user.profile.blocked_empty");
                return;
            }
            Dialog<Blocked> dialog = new Dialog<>();
            if (context.window() != null) {
                dialog.initOwner(context.window());
            }
            dialog.setTitle(text("user.profile.blocked"));
            ListView<Blocked> list = new ListView<>();
            list.getItems().setAll(people);
            list.setPrefHeight(280);
            dialog.getDialogPane().setContent(list);
            ButtonType unblock = new ButtonType(text("user.profile.unblock"));
            dialog.getDialogPane().getButtonTypes().addAll(unblock, ButtonType.CLOSE);
            dialog.setResultConverter(button -> button == unblock ? list.getSelectionModel().getSelectedItem() : null);
            dialog.showAndWait().ifPresent(person -> context.load(() -> {
                context.graph().safety().unblock(context.session(), person.id);
                return Boolean.TRUE;
            }, done -> {
                context.status(text("user.profile.unblocked"));
                showBlocked();
            }));
        });
    }

    private void changePassword() {
        String current = currentPassword.getText();
        String next = newPassword.getText();
        passwordStatus.setText("…");
        context.load(() -> context.graph().auth().changePassword(current, next), session -> {
            currentPassword.clear();
            newPassword.clear();
            passwordStatus.setText(text("user.profile.password_changed"));
        }, code -> passwordStatus.setText(text(code)));
    }

    private record Blocked(UUID id, String name) {
        @Override
        public String toString() {
            return name;
        }
    }
}
