package library;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class Dashboard {

    private User currentUser;
    private LibraryService service = new LibraryService();

    public Dashboard(User user) {
        this.currentUser = user;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle(currentUser.isAdmin() ? "Admin Dashboard" : "Student Dashboard");

        Button addBookBtn = new Button("Add Book");
        Button viewBooksBtn = new Button("View Books");
        Button logoutBtn = new Button("Logout");

        // Role-based access
        if (!currentUser.isAdmin()) {
            addBookBtn.setDisable(true);
            addBookBtn.setVisible(false);
        }

        addBookBtn.setOnAction(e -> {
            TextField title = new TextField();
            TextField author = new TextField();
            TextField category = new TextField();
            Button saveBtn = new Button("Save");

            VBox addBox = new VBox(10, new Label("Title"), title,
                    new Label("Author"), author,
                    new Label("Category"), category, saveBtn);
            addBox.setPadding(new Insets(10));
            addBox.setAlignment(Pos.CENTER);

            Stage addStage = new Stage();
            addStage.setScene(new Scene(addBox, 300, 250));
            addStage.setTitle("Add Book");
            addStage.show();

            saveBtn.setOnAction(ev -> {
                service.addBook(currentUser, title.getText(), author.getText(), category.getText());
                addStage.close();
            });
        });

        viewBooksBtn.setOnAction(e -> new BooksUI(currentUser).show());

        logoutBtn.setOnAction(e -> {
            stage.close();
            new LoginUI().start(new Stage());
        });

        VBox root = new VBox(10, addBookBtn, viewBooksBtn, logoutBtn);
        root.setPadding(new Insets(10));
        root.setAlignment(Pos.CENTER);
        stage.setScene(new Scene(root, 400, 300));
        stage.show();
    }
}