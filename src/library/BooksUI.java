package library;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class BooksUI {

    private User currentUser;
    private LibraryService service = new LibraryService();

    public BooksUI(User user) {
        this.currentUser = user;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Books");

        List<Book> books = service.getBooks();
        ObservableList<Book> data = FXCollections.observableArrayList(books);

        ListView<Book> listView = new ListView<>(data);
        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Book b, boolean empty) {
                super.updateItem(b, empty);
                if (empty || b == null) setText(null);
                else setText(b.getTitle() + " | " + (b.isAvailable() ? "Available" : "Borrowed"));
            }
        });

        Button borrowBtn = new Button("Borrow");
        Button returnBtn = new Button("Return");

        borrowBtn.setOnAction(e -> {
            Book selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null && selected.isAvailable()) {
                service.borrowBook(selected.getId());
                listView.refresh();
            }
        });

        returnBtn.setOnAction(e -> {
            Book selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null && !selected.isAvailable()) {
                String msg = service.returnBook(selected.getId());
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setContentText(msg);
                alert.showAndWait();
                listView.refresh();
            }
        });

        VBox root = new VBox(10, listView, borrowBtn, returnBtn);
        root.setPadding(new Insets(10));
        stage.setScene(new Scene(root, 400, 400));
        stage.show();
    }
}