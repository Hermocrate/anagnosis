package com.anagnosis.ui;

import com.anagnosis.model.Book;
import com.anagnosis.model.BookStatus;
import com.anagnosis.storage.BookRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;

public class AnagnosisView {
    private final BookRepository repository = new BookRepository();
    private final ObservableList<Book> books = repository.loadBooks();
    private final ObservableList<Book> visibleBooks = FXCollections.observableArrayList();

    private final BorderPane root = new BorderPane();
    private final FlowPane bookGrid = new FlowPane();
    private final TextField searchField = new TextField();
    private final ComboBox<String> ownedFilter = new ComboBox<>();
    private final ComboBox<String> readingFilter = new ComboBox<>();
    private final ComboBox<String> sortBox = new ComboBox<>();

    private final TextField titleField = new TextField();
    private final TextField authorField = new TextField();
    private final TextField genreField = new TextField();
    private final TextField yearField = new TextField();
    private final CheckBox ownedField = new CheckBox("Livre possédé");
    private final ComboBox<BookStatus> statusField = new ComboBox<>();
    private final TextArea commentField = new TextArea();
    private final DatePicker readDateField = new DatePicker();
    private final TextField coverPathField = new TextField();
    private final Label formTitle = new Label();
    private final Button saveButton = primaryButton("Ajouter le livre");
    private final Button cancelEditButton = secondaryButton("Annuler la modification");

    private final Label detailTitle = new Label("Sélectionne un livre");
    private final Label detailMeta = new Label("Les détails apparaîtront ici.");
    private final TextArea detailComment = new TextArea();
    private final ImageView detailCover = new ImageView();
    private final ToggleGroup detailStatusGroup = new ToggleGroup();
    private final RadioButton detailToRead = new RadioButton("À lire");
    private final RadioButton detailInProgress = new RadioButton("En cours");
    private final RadioButton detailRead = new RadioButton("Lu");
    private final CheckBox detailOwnedSwitch = new CheckBox("Possédé");

    private Book selectedBook;
    private Book editingBook;
    private boolean updatingDetails;

    public AnagnosisView() {
        configureRoot();
        refreshBooks();
    }

    public Parent getRoot() {
        return root;
    }

    private void configureRoot() {
        root.setTop(createHeader());
        root.setLeft(createFormPanel());
        root.setCenter(createLibraryPanel());
        root.setRight(createDetailPanel());
        root.setBottom(createFooter());
        root.setStyle("-fx-background-color: #f5f1ea;");
    }

    private Parent createHeader() {
        VBox wrapper = new VBox(10);
        wrapper.setPadding(new Insets(22, 28, 16, 28));
        wrapper.setStyle("-fx-background-color: linear-gradient(to right, #251c35, #5b3f8f); -fx-border-color: transparent transparent #d9cdec transparent;");

        Label appName = new Label("Anagnosis");
        appName.setTextFill(Color.WHITE);
        appName.setFont(Font.font("Georgia", FontWeight.BOLD, 34));

        Label subtitle = new Label("Bibliothèque personnelle");
        subtitle.setTextFill(Color.web("#efe8ff"));
        subtitle.setFont(Font.font(14));

        HBox stats = new HBox(12);
        stats.getChildren().addAll(
                statBadge("Total", books.size()),
                statBadge("Possédés", books.stream().filter(Book::isOwned).count()),
                statBadge("Non possédés", books.stream().filter(book -> !book.isOwned()).count()),
                statBadge("À lire", count(BookStatus.A_LIRE)),
                statBadge("En cours", count(BookStatus.EN_COURS)),
                statBadge("Lus", count(BookStatus.LU))
        );

        wrapper.getChildren().addAll(appName, subtitle, stats);
        return wrapper;
    }

    private Parent createFooter() {
        HBox footer = new HBox();
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.setPadding(new Insets(7, 14, 7, 14));
        footer.setStyle("-fx-background-color: #251c35;");
        Label copyright = new Label("© Hermocrate");
        copyright.setTextFill(Color.web("#efe8ff"));
        copyright.setFont(Font.font(12));
        footer.getChildren().add(copyright);
        return footer;
    }

    private Label statBadge(String label, long value) {
        Label badge = new Label(label + " : " + value);
        badge.setTextFill(Color.WHITE);
        badge.setPadding(new Insets(6, 12, 6, 12));
        badge.setStyle("-fx-background-color: rgba(255,255,255,0.16); -fx-background-radius: 20;");
        return badge;
    }

    private Parent createFormPanel() {
        VBox panel = new VBox(12);
        panel.setPadding(new Insets(22));
        panel.setPrefWidth(310);
        panel.setStyle("-fx-background-color: #fffaf2; -fx-border-color: transparent #e1d5c5 transparent transparent;");

        formTitle.setText("Ajouter un livre");
        formTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        formTitle.setTextFill(Color.web("#2d2438"));
        setupTextField(titleField, "Titre");
        setupTextField(authorField, "Auteur");
        setupTextField(genreField, "Genre");
        setupTextField(yearField, "Année");

        ownedField.setSelected(true);
        ownedField.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d2438;");

        statusField.getItems().setAll(BookStatus.values());
        statusField.setValue(BookStatus.A_LIRE);
        statusField.setMaxWidth(Double.MAX_VALUE);

        commentField.setPromptText("Commentaire personnel");
        commentField.setPrefRowCount(4);
        commentField.setWrapText(true);

        readDateField.setPromptText("Date de lecture");
        readDateField.setMaxWidth(Double.MAX_VALUE);

        coverPathField.setPromptText("Couverture copiée dans le dossier covers");
        coverPathField.setEditable(false);
        Button chooseCover = secondaryButton("Choisir une couverture");
        chooseCover.setOnAction(event -> chooseCoverFile());

        saveButton.setOnAction(event -> saveBookFromForm());
        cancelEditButton.setVisible(false);
        cancelEditButton.setManaged(false);
        cancelEditButton.setOnAction(event -> clearForm());

        panel.getChildren().addAll(formTitle, titleField, authorField, genreField, yearField, ownedField, statusField, commentField, readDateField, coverPathField, chooseCover, saveButton, cancelEditButton);
        return panel;
    }

    private Parent createLibraryPanel() {
        VBox panel = new VBox(16);
        panel.setPadding(new Insets(22));

        Label title = sectionTitle("Bibliothèque");
        searchField.setPromptText("Rechercher par titre ou auteur...");
        searchField.textProperty().addListener((obs, oldValue, newValue) -> refreshBooks());

        ownedFilter.getItems().setAll("Tous", "Possédés", "Non possédés");
        ownedFilter.setValue("Tous");
        ownedFilter.setOnAction(event -> refreshBooks());

        readingFilter.getItems().setAll("Tous", "À lire", "En cours", "Lu");
        readingFilter.setValue("Tous");
        readingFilter.setOnAction(event -> refreshBooks());

        sortBox.getItems().setAll("Titre", "Auteur", "Date d'ajout", "Année");
        sortBox.setValue("Titre");
        sortBox.setOnAction(event -> refreshBooks());

        HBox filters = new HBox(10, searchField, ownedFilter, readingFilter, sortBox);
        filters.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(searchField, Priority.ALWAYS);

        bookGrid.setHgap(14);
        bookGrid.setVgap(14);
        bookGrid.setPadding(new Insets(4));

        ScrollPane scrollPane = new ScrollPane(bookGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        panel.getChildren().addAll(title, filters, scrollPane);
        return panel;
    }

    private Parent createDetailPanel() {
        VBox panel = new VBox(14);
        panel.setPadding(new Insets(22));
        panel.setPrefWidth(330);
        panel.setStyle("-fx-background-color: #fffaf2; -fx-border-color: transparent transparent transparent #e1d5c5;");

        Label title = sectionTitle("Détails");

        detailCover.setFitWidth(140);
        detailCover.setFitHeight(200);
        detailCover.setPreserveRatio(true);
        StackPane coverBox = new StackPane(detailCover);
        coverBox.setMinHeight(210);
        coverBox.setStyle("-fx-background-color: #eadfce; -fx-background-radius: 14;");

        detailTitle.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        detailTitle.setWrapText(true);
        detailMeta.setWrapText(true);

        detailOwnedSwitch.setStyle("-fx-font-weight: bold; -fx-text-fill: #2d2438;");
        detailOwnedSwitch.selectedProperty().addListener((obs, oldValue, newValue) -> updateSelectedOwned(newValue));

        detailToRead.setToggleGroup(detailStatusGroup);
        detailInProgress.setToggleGroup(detailStatusGroup);
        detailRead.setToggleGroup(detailStatusGroup);
        detailToRead.setUserData(BookStatus.A_LIRE);
        detailInProgress.setUserData(BookStatus.EN_COURS);
        detailRead.setUserData(BookStatus.LU);
        detailStatusGroup.selectedToggleProperty().addListener((obs, oldValue, newValue) -> updateSelectedStatus(newValue));
        HBox statusChoices = new HBox(12, detailToRead, detailInProgress, detailRead);
        statusChoices.setAlignment(Pos.CENTER_LEFT);

        detailComment.setEditable(false);
        detailComment.setWrapText(true);
        detailComment.setPrefRowCount(8);

        Button editButton = primaryButton("Modifier ce livre");
        editButton.setOnAction(event -> startEditSelectedBook());

        Button deleteButton = dangerButton("Supprimer");
        deleteButton.setOnAction(event -> deleteSelectedBook());

        panel.getChildren().addAll(title, coverBox, detailTitle, detailMeta, detailOwnedSwitch, statusChoices, detailComment, editButton, deleteButton);
        return panel;
    }

    private void saveBookFromForm() {
        if (titleField.getText().isBlank()) {
            showAlert("Titre obligatoire", "Ajoute au minimum un titre pour créer ou modifier un livre.");
            return;
        }

        if (editingBook == null) {
            Book book = new Book(
                    titleField.getText().trim(),
                    authorField.getText().trim(),
                    genreField.getText().trim(),
                    yearField.getText().trim(),
                    ownedField.isSelected(),
                    statusField.getValue(),
                    commentField.getText().trim(),
                    readDateField.getValue(),
                    coverPathField.getText().trim()
            );
            books.add(book);
            selectedBook = book;
        } else {
            editingBook.setTitle(titleField.getText().trim());
            editingBook.setAuthor(authorField.getText().trim());
            editingBook.setGenre(genreField.getText().trim());
            editingBook.setYear(yearField.getText().trim());
            editingBook.setOwned(ownedField.isSelected());
            editingBook.setStatus(statusField.getValue());
            editingBook.setComment(commentField.getText().trim());
            editingBook.setReadDate(readDateField.getValue());
            editingBook.setCoverPath(coverPathField.getText().trim());
            selectedBook = editingBook;
        }

        repository.saveBooks(books);
        clearForm();
        refreshAll();
        showDetails(selectedBook);
    }

    private void refreshAll() {
        root.setTop(createHeader());
        refreshBooks();
    }

    private void refreshBooks() {
        visibleBooks.setAll(books.stream()
                .filter(this::matchesSearch)
                .filter(this::matchesOwnedFilter)
                .filter(this::matchesReadingFilter)
                .sorted(currentComparator())
                .toList());

        bookGrid.getChildren().clear();
        for (Book book : visibleBooks) {
            bookGrid.getChildren().add(createBookCard(book));
        }
    }

    private boolean matchesSearch(Book book) {
        String query = searchField.getText() == null ? "" : searchField.getText().trim().toLowerCase(Locale.ROOT);
        if (query.isBlank()) return true;
        return book.getTitle().toLowerCase(Locale.ROOT).contains(query) || book.getAuthor().toLowerCase(Locale.ROOT).contains(query);
    }

    private boolean matchesOwnedFilter(Book book) {
        String selected = ownedFilter.getValue();
        if (selected == null || selected.equals("Tous")) return true;
        return selected.equals("Possédés") ? book.isOwned() : !book.isOwned();
    }

    private boolean matchesReadingFilter(Book book) {
        String selected = readingFilter.getValue();
        return selected == null || selected.equals("Tous") || book.getStatus().getLabel().equals(selected);
    }

    private Comparator<Book> currentComparator() {
        return switch (sortBox.getValue()) {
            case "Auteur" -> Comparator.comparing(Book::getAuthor, String.CASE_INSENSITIVE_ORDER);
            case "Date d'ajout" -> Comparator.comparing(Book::getAddedDate).reversed();
            case "Année" -> Comparator.comparing(Book::getYear, String.CASE_INSENSITIVE_ORDER);
            default -> Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER);
        };
    }

    private Parent createBookCard(Book book) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(12));
        card.setPrefWidth(190);
        card.setMinHeight(285);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-border-radius: 16; -fx-border-color: #eadfce; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 3);");

        StackPane coverBox = new StackPane();
        coverBox.setPrefSize(166, 150);
        coverBox.setStyle("-fx-background-color: #eadfce; -fx-background-radius: 12;");
        ImageView cover = new ImageView();
        cover.setFitWidth(120);
        cover.setFitHeight(145);
        cover.setPreserveRatio(true);
        Image image = createImage(book.getCoverPath());
        if (image != null) {
            cover.setImage(image);
            coverBox.getChildren().add(cover);
        } else {
            Label placeholder = new Label("Anagnosis");
            placeholder.setTextFill(Color.web("#5b3f8f"));
            placeholder.setFont(Font.font("Georgia", FontWeight.BOLD, 16));
            coverBox.getChildren().add(placeholder);
        }

        Label title = new Label(book.getTitle());
        title.setFont(Font.font("Georgia", FontWeight.BOLD, 17));
        title.setWrapText(true);
        title.setMaxHeight(48);

        Label author = new Label(book.getAuthor().isBlank() ? "Auteur inconnu" : book.getAuthor());
        author.setTextFill(Color.web("#6d6255"));
        author.setWrapText(true);

        Label genre = new Label((book.getGenre().isBlank() ? "Genre non précisé" : book.getGenre()) + (book.getYear().isBlank() ? "" : " • " + book.getYear()));
        genre.setTextFill(Color.web("#8a7c6b"));
        genre.setWrapText(true);

        HBox tags = new HBox(6, tag(book.isOwned() ? "Possédé" : "Non possédé", "#eadfce", "#2d2438"), tag(book.getStatus().getLabel(), "#efe8ff", "#4c3478"));
        tags.setAlignment(Pos.CENTER_LEFT);

        card.getChildren().addAll(coverBox, title, author, genre, tags);
        card.setOnMouseClicked(event -> showDetails(book));
        return card;
    }

    private Label tag(String text, String background, String foreground) {
        Label label = new Label(text);
        label.setPadding(new Insets(4, 8, 4, 8));
        label.setStyle("-fx-background-radius: 14; -fx-background-color: " + background + "; -fx-text-fill: " + foreground + "; -fx-font-size: 11px;");
        return label;
    }

    private void showDetails(Book book) {
        if (book == null) return;
        selectedBook = book;
        updatingDetails = true;
        detailTitle.setText(book.getTitle());
        detailMeta.setText((book.getAuthor().isBlank() ? "Auteur inconnu" : book.getAuthor())
                + "\nGenre : " + valueOrDefault(book.getGenre())
                + "\nAnnée : " + valueOrDefault(book.getYear())
                + "\nAjouté le : " + book.getAddedDate()
                + "\nLu le : " + (book.getReadDate() == null ? "Non renseigné" : book.getReadDate()));
        detailComment.setText(book.getComment().isBlank() ? "Aucun commentaire." : book.getComment());
        detailCover.setImage(createImage(book.getCoverPath()));
        detailOwnedSwitch.setSelected(book.isOwned());
        selectDetailStatus(book.getStatus());
        updatingDetails = false;
    }

    private void selectDetailStatus(BookStatus status) {
        RadioButton target = switch (status) {
            case EN_COURS -> detailInProgress;
            case LU -> detailRead;
            default -> detailToRead;
        };
        detailStatusGroup.selectToggle(target);
    }

    private void updateSelectedOwned(boolean owned) {
        if (updatingDetails || selectedBook == null) return;
        selectedBook.setOwned(owned);
        repository.saveBooks(books);
        refreshAll();
        showDetails(selectedBook);
    }

    private void updateSelectedStatus(Toggle toggle) {
        if (updatingDetails || selectedBook == null || toggle == null) return;
        BookStatus status = (BookStatus) toggle.getUserData();
        selectedBook.setStatus(status);
        if (status == BookStatus.LU && selectedBook.getReadDate() == null) {
            selectedBook.setReadDate(LocalDate.now());
        }
        if (status != BookStatus.LU) {
            selectedBook.setReadDate(null);
        }
        repository.saveBooks(books);
        refreshAll();
        showDetails(selectedBook);
    }

    private void startEditSelectedBook() {
        if (selectedBook == null) return;
        editingBook = selectedBook;
        formTitle.setText("Modifier un livre");
        saveButton.setText("Enregistrer les modifications");
        cancelEditButton.setVisible(true);
        cancelEditButton.setManaged(true);

        titleField.setText(editingBook.getTitle());
        authorField.setText(editingBook.getAuthor());
        genreField.setText(editingBook.getGenre());
        yearField.setText(editingBook.getYear());
        ownedField.setSelected(editingBook.isOwned());
        statusField.setValue(editingBook.getStatus());
        commentField.setText(editingBook.getComment());
        readDateField.setValue(editingBook.getReadDate());
        coverPathField.setText(editingBook.getCoverPath());
    }

    private void deleteSelectedBook() {
        if (selectedBook == null) return;
        books.remove(selectedBook);
        selectedBook = null;
        editingBook = null;
        repository.saveBooks(books);
        refreshAll();
        detailTitle.setText("Sélectionne un livre");
        detailMeta.setText("Les détails apparaîtront ici.");
        detailComment.clear();
        detailCover.setImage(null);
        updatingDetails = true;
        detailOwnedSwitch.setSelected(false);
        detailStatusGroup.selectToggle(null);
        updatingDetails = false;
        clearForm();
    }

    private void chooseCoverFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir une couverture");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.webp"));
        File file = chooser.showOpenDialog(root.getScene() == null ? null : root.getScene().getWindow());
        if (file == null) return;

        try {
            coverPathField.setText(copyCoverIntoProject(file.toPath()));
        } catch (IOException exception) {
            showAlert("Import impossible", "La couverture n'a pas pu être copiée dans le dossier covers.");
        }
    }

    private String copyCoverIntoProject(Path source) throws IOException {
        Path coverDirectory = Path.of(System.getProperty("user.dir"), "covers");
        Files.createDirectories(coverDirectory);
        String fileName = source.getFileName().toString();
        String extension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex >= 0) extension = fileName.substring(dotIndex);
        String copiedName = UUID.randomUUID() + extension.toLowerCase(Locale.ROOT);
        Path destination = coverDirectory.resolve(copiedName);
        Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
        return Path.of("covers", copiedName).toString();
    }

    private Image createImage(String path) {
        if (path == null || path.isBlank()) return null;
        try {
            Path imagePath = Path.of(path);
            if (!imagePath.isAbsolute()) {
                imagePath = Path.of(System.getProperty("user.dir")).resolve(path);
            }
            if (!Files.exists(imagePath)) return null;
            return new Image(imagePath.toUri().toString(), true);
        } catch (Exception ignored) {
            return null;
        }
    }

    private void clearForm() {
        editingBook = null;
        formTitle.setText("Ajouter un livre");
        saveButton.setText("Ajouter le livre");
        cancelEditButton.setVisible(false);
        cancelEditButton.setManaged(false);
        titleField.clear();
        authorField.clear();
        genreField.clear();
        yearField.clear();
        ownedField.setSelected(true);
        statusField.setValue(BookStatus.A_LIRE);
        commentField.clear();
        readDateField.setValue(null);
        coverPathField.clear();
    }

    private long count(BookStatus status) {
        return books.stream().filter(book -> book.getStatus() == status).count();
    }

    private String valueOrDefault(String value) {
        return value == null || value.isBlank() ? "Non renseigné" : value;
    }

    private void setupTextField(TextField field, String prompt) {
        field.setPromptText(prompt);
        field.setMaxWidth(Double.MAX_VALUE);
    }

    private Label sectionTitle(String text) {
        Label label = new Label(text);
        label.setFont(Font.font("Georgia", FontWeight.BOLD, 22));
        label.setTextFill(Color.web("#2d2438"));
        return label;
    }

    private Button primaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #5b3f8f; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 14;");
        return button;
    }

    private Button secondaryButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #eadfce; -fx-text-fill: #2d2438; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 9 14;");
        return button;
    }

    private Button dangerButton(String text) {
        Button button = new Button(text);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setStyle("-fx-background-color: #b94040; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 10 14;");
        return button;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
