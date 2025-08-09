package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.io.InputStream;
import java.sql.Date;
import java.time.LocalDate;
import java.util.regex.Pattern;

public class Main extends Application {
    private static final Pattern NAME_P  = Pattern.compile("^[A-Za-z ]{1,50}$");
    private static final Pattern PHONE_P = Pattern.compile("^\\d{10}$");
    private static final Pattern SAL_P   = Pattern.compile("^\\d{1,8}(\\.\\d{2})?$");

    @Override public void start(Stage stage) {
        ImageView logoView = new ImageView();
        InputStream in = getClass().getResourceAsStream("/logo.png");
        if (in != null) {
            logoView.setImage(new Image(in));
            logoView.setPreserveRatio(true);
            logoView.setFitHeight(70);
        }
        BorderPane root = new BorderPane();
        BorderPane top = new BorderPane();
        top.setCenter(logoView);
        top.setPadding(new Insets(10));
        root.setTop(top);

        GridPane form = new GridPane();
        form.setHgap(12); form.setVgap(12);
        form.setPadding(new Insets(20));
        form.setAlignment(Pos.CENTER);

        TextField fullName = new TextField();
        TextField contact  = new TextField();
        ComboBox<String> education = new ComboBox<>();
        education.getItems().addAll("Masters","Bachelors","College Diploma");
        DatePicker applyDate = new DatePicker();
        TextField salary = new TextField();

        form.add(new Label("Full Name:"), 0,0); form.add(fullName, 1,0);
        form.add(new Label("Contact Number (10):"), 0,1); form.add(contact, 1,1);
        form.add(new Label("Highest Education:"), 0,2); form.add(education, 1,2);
        form.add(new Label("Application Date:"), 0,3); form.add(applyDate, 1,3);
        form.add(new Label("Salary (e.g. 12345678.50):"), 0,4); form.add(salary, 1,4);

        Button submit = new Button("Submit");
        submit.setDefaultButton(true);
        submit.setStyle("-fx-padding: 10 18; -fx-background-radius: 12; -fx-font-weight: bold;");
        GridPane.setColumnSpan(submit, 2);
        form.add(submit, 0,5);
        root.setCenter(form);

        submit.setOnAction(e -> {
            String nameVal = fullName.getText().trim();
            String phoneVal = contact.getText().trim();
            String eduVal = education.getValue();
            LocalDate dateVal = applyDate.getValue();
            String salVal = salary.getText().trim().replace("$","");

            if (!NAME_P.matcher(nameVal).matches()) { err("Full Name must be letters/spaces only (max 50)."); return; }
            if (!PHONE_P.matcher(phoneVal).matches()) { err("Contact Number must be exactly 10 digits."); return; }
            if (eduVal == null) { err("Please select Highest Education."); return; }
            if (dateVal == null) { err("Please select a date."); return; }
            if (!SAL_P.matcher(salVal).matches()) { err("Salary up to 8 digits with 2 decimals (e.g., 12345678.50)."); return; }

            try {
                long id = Database.insertApplicant(
                        nameVal, phoneVal, eduVal, Date.valueOf(dateVal), Double.parseDouble(salVal));
                Database.insertEmploymentApplication(id);
                info("Saved! Applicant ID: " + id);
                fullName.clear(); contact.clear(); education.setValue(null); applyDate.setValue(null); salary.clear();
            } catch (Exception ex) {
                ex.printStackTrace();
                err("Database error: " + ex.getMessage());
            }
        });

        stage.setScene(new Scene(root, 640, 420));
        stage.setTitle("Employment Application - Final (Summer 2025)");
        stage.show();
    }

    private void err(String m){ new Alert(Alert.AlertType.ERROR, m, ButtonType.OK){{
        setHeaderText("Validation Failed");}}.showAndWait(); }
    private void info(String m){ new Alert(Alert.AlertType.INFORMATION, m, ButtonType.OK){{
        setHeaderText("Success");}}.showAndWait(); }

    public static void main(String[] args){ launch(args); }
}
