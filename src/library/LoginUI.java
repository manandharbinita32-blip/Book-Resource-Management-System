package library;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginUI extends Application {

    LibraryService service = new LibraryService();

    @Override
    public void start(Stage stage) {
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginBtn = new Button("Login");
        loginBtn.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            User user = service.login(username, password);
            if (user != null) {
                Dashboard dashboard = new Dashboard(user);
                dashboard.show();
                stage.close();
            } else {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setHeaderText("Login Failed");
                alert.setContentText("Invalid username or password.");
                alert.showAndWait();
            }
        });

        VBox root = new VBox(10, usernameField, passwordField, loginBtn);
        root.setAlignment(Pos.CENTER);
        root.setMinWidth(300);

        stage.setScene(new Scene(root));
        stage.setTitle("Library Login");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}