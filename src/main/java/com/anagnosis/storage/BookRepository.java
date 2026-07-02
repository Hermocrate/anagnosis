package com.anagnosis.storage;

import com.anagnosis.model.Book;
import com.anagnosis.model.BookStatus;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class BookRepository {
    private final Path dataFile;

    public BookRepository() {
        Path appDir = Path.of(System.getProperty("user.home"), ".anagnosis");
        this.dataFile = appDir.resolve("books.json");
    }

    public ObservableList<Book> loadBooks() {
        try {
            if (!Files.exists(dataFile)) {
                return FXCollections.observableArrayList(defaultBooks());
            }

            String json = Files.readString(dataFile, StandardCharsets.UTF_8);
            ObservableList<Book> books = FXCollections.observableArrayList();
            Matcher matcher = Pattern.compile("\\{(.*?)\\}", Pattern.DOTALL).matcher(json);

            while (matcher.find()) {
                String object = matcher.group(1);
                String rawStatus = getValue(object, "status");
                boolean oldOwnedStatus = "POSSEDE".equals(rawStatus);
                boolean owned = getBoolean(object, "owned", oldOwnedStatus);
                BookStatus status = parseStatus(rawStatus);

                books.add(new Book(
                        getValue(object, "id"),
                        getValue(object, "title"),
                        getValue(object, "author"),
                        getValue(object, "genre"),
                        getValue(object, "year"),
                        owned,
                        status,
                        getValue(object, "comment"),
                        parseDate(getValue(object, "addedDate"), LocalDate.now()),
                        parseDate(getValue(object, "readDate"), null),
                        getValue(object, "coverPath")
                ));
            }
            return books;
        } catch (Exception exception) {
            exception.printStackTrace();
            return FXCollections.observableArrayList(defaultBooks());
        }
    }

    public void saveBooks(ObservableList<Book> books) {
        try {
            Files.createDirectories(dataFile.getParent());
            StringBuilder builder = new StringBuilder();
            builder.append("[\n");
            for (int i = 0; i < books.size(); i++) {
                Book book = books.get(i);
                builder.append("  {\n");
                append(builder, "id", book.getId(), true);
                append(builder, "title", book.getTitle(), true);
                append(builder, "author", book.getAuthor(), true);
                append(builder, "genre", book.getGenre(), true);
                append(builder, "year", book.getYear(), true);
                appendBoolean(builder, "owned", book.isOwned(), true);
                append(builder, "status", book.getStatus().name(), true);
                append(builder, "comment", book.getComment(), true);
                append(builder, "addedDate", dateToString(book.getAddedDate()), true);
                append(builder, "readDate", dateToString(book.getReadDate()), true);
                append(builder, "coverPath", book.getCoverPath(), false);
                builder.append("  }");
                if (i < books.size() - 1) builder.append(",");
                builder.append("\n");
            }
            builder.append("]");
            Files.writeString(dataFile, builder.toString(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            exception.printStackTrace();
        }
    }

    private ObservableList<Book> defaultBooks() {
        return FXCollections.observableArrayList(
                new Book("L'Odyssée", "Homère", "Épopée", "-800", true, BookStatus.LU, "Un classique fondateur à relire calmement.", LocalDate.now().minusDays(30), ""),
                new Book("Méditations", "Marc Aurèle", "Philosophie", "180", false, BookStatus.A_LIRE, "À lire pour les réflexions stoïciennes.", null, ""),
                new Book("1984", "George Orwell", "Dystopie", "1949", true, BookStatus.EN_COURS, "Dans ma bibliothèque, lecture commencée.", null, "")
        );
    }

    private BookStatus parseStatus(String value) {
        if (value == null || value.isBlank() || value.equals("POSSEDE")) return BookStatus.A_LIRE;
        try {
            return BookStatus.valueOf(value);
        } catch (Exception exception) {
            return BookStatus.A_LIRE;
        }
    }

    private void append(StringBuilder builder, String key, String value, boolean comma) {
        builder.append("    ").append('"').append(key).append("\": ")
                .append('"').append(escape(value == null ? "" : value)).append('"');
        if (comma) builder.append(",");
        builder.append("\n");
    }

    private void appendBoolean(StringBuilder builder, String key, boolean value, boolean comma) {
        builder.append("    ").append('"').append(key).append("\": ").append(value);
        if (comma) builder.append(",");
        builder.append("\n");
    }

    private String getValue(String object, String key) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"(.*?)\\\"", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(object);
        if (matcher.find()) return unescape(matcher.group(1));
        return "";
    }

    private boolean getBoolean(String object, String key, boolean fallback) {
        Pattern pattern = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*(true|false)", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(object);
        if (matcher.find()) return Boolean.parseBoolean(matcher.group(1));
        return fallback;
    }

    private LocalDate parseDate(String value, LocalDate fallback) {
        if (value == null || value.isBlank()) return fallback;
        try {
            return LocalDate.parse(value);
        } catch (Exception exception) {
            return fallback;
        }
    }

    private String dateToString(LocalDate date) {
        return date == null ? "" : date.toString();
    }

    private String escape(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n");
    }

    private String unescape(String value) {
        return value.replace("\\n", "\n").replace("\\\"", "\"").replace("\\\\", "\\");
    }
}
