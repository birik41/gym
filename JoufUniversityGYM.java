package joufuniversitygym;

import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.net.URL;
import java.util.List;

public class JoufUniversityGYM extends Application {

    @Override
    public void start(Stage primaryStage) {
        // Logo
        ImageView logo = new ImageView();
        try {
            Image logoImage = new Image("https://saudipedia.com/en/saudipediaen/uploads/images/2024/05/29/thumbs/400x400/67089.jpg");
            logo.setImage(logoImage);
            logo.setFitWidth(100);
            logo.setFitHeight(100);
            logo.setPreserveRatio(true);
            logo.setOpacity(0);
        } catch (IllegalArgumentException e) {
            System.err.println("Invalid image URL: " + e.getMessage());
        } catch (NullPointerException e) {
            System.err.println("Image not found: " + e.getMessage());
        }
        
        // Header
        Label titleLabel = new Label("جامعة الجوف - النادي الرياضي");
        titleLabel.getStyleClass().add("header-title");
        titleLabel.setOpacity(0);
        
        Label subTitleLabel = new Label("نظام إدارة اشتراكات الطلاب");
        subTitleLabel.getStyleClass().add("header-subtitle");
        subTitleLabel.setOpacity(0);
        
        VBox headerText = new VBox(5, titleLabel, subTitleLabel);
        headerText.setAlignment(Pos.CENTER_RIGHT);
        
        HBox header = new HBox(20, logo, headerText);
        header.getStyleClass().add("header-panel");
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(20));
        HBox.setHgrow(headerText, Priority.ALWAYS);
        
        // Animate header elements
        animateFadeIn(titleLabel, 0.5);
        animateFadeIn(subTitleLabel, 1.0);
        animateFadeIn(logo, 0.3);

        // Form Grid
        GridPane grid = new GridPane();
        grid.setHgap(20);
        grid.setVgap(15);
        grid.setAlignment(Pos.CENTER);

        Label idLabel = new Label("الرقم الجامعي:");
        TextField idField = new TextField();
        idField.setPromptText("مثال: 441200...");
        grid.add(idLabel, 1, 0);
        grid.add(idField, 0, 0);

        Label nameLabel = new Label("الاسم الكامل:");
        TextField nameField = new TextField();
        nameField.setPromptText("الاسم الثلاثي");
        nameField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[\\u0600-\\u06FFa-zA-Z\\s]*")) {
                nameField.setText(oldValue);
            }
        });
        grid.add(nameLabel, 1, 1);
        grid.add(nameField, 0, 1);

        Label yearLabel = new Label("السنة الدراسية:");
        TextField yearField = new TextField();
        yearField.setPromptText("مثال: 2025");
        grid.add(yearLabel, 1, 2);
        grid.add(yearField, 0, 2);

        Label majorLabel = new Label("التخصص الأكاديمي:");
        TextField majorField = new TextField();
        majorField.setPromptText("مثال: علوم حاسب");
        majorField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("[\\u0600-\\u06FFa-zA-Z\\s]*")) {
                majorField.setText(oldValue);
            }
        });
        grid.add(majorLabel, 1, 3);
        grid.add(majorField, 0, 3);

        Label clubLabel = new Label("النادي المطلوب:");
        ChoiceBox<String> clubChoice = new ChoiceBox<>();
        clubChoice.getItems().addAll("كرة سلة 🏀", "كرة قدم ⚽", "صالة أثقال 🏋️", "ألعاب إلكترونية 🎮");
        clubChoice.setValue("اختر النادي...");
        clubChoice.setMaxWidth(Double.MAX_VALUE);
        grid.add(clubLabel, 1, 4);
        grid.add(clubChoice, 0, 4);

        VBox formContainer = new VBox(grid);
        formContainer.getStyleClass().add("form-card");
        formContainer.setMaxWidth(600);

        // Buttons
        Button addBtn = new Button("💾 تسجيل جديد");
        addBtn.getStyleClass().addAll("button", "btn-add");

        Button updateBtn = new Button("✏️ تحديث بيانات");
        updateBtn.getStyleClass().addAll("button", "btn-update");

        Button deleteBtn = new Button("🗑️ حذف طالب");
        deleteBtn.getStyleClass().addAll("button", "btn-delete");

        Button viewUsersBtn = new Button("📋 عرض الكل");
        viewUsersBtn.getStyleClass().addAll("button", "btn-view");

        Button exitBtn = new Button("🚪 خروج");
        exitBtn.getStyleClass().addAll("button", "btn-exit");
        exitBtn.setOnAction(e -> primaryStage.close());

        HBox actionBtns = new HBox(15, addBtn, updateBtn, deleteBtn, viewUsersBtn);
        actionBtns.setAlignment(Pos.CENTER);

        Label messageLabel = new Label();
        messageLabel.setMaxWidth(600);
        messageLabel.setAlignment(Pos.CENTER);

        // Add Button Action
        addBtn.setOnAction(e -> {
            if (validateInputs(idField, nameField, yearField, majorField, clubChoice, messageLabel)) {
                try {
                    FileManager.saveStudent(
                        idField.getText().trim(),
                        nameField.getText().trim(),
                        yearField.getText().trim(),
                        majorField.getText().trim(),
                        clubChoice.getValue()
                    );
                    showSuccess(messageLabel, "تم تسجيل الطالب بنجاح!");
                    clearFields(idField, nameField, yearField, majorField, clubChoice);
                } catch (IOException ex) {
                    showError(messageLabel, "خطأ: " + ex.getMessage());
                }
            }
        });

        // Update Button Action
        updateBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                showError(messageLabel, "أدخل الرقم الجامعي للتحديث");
                return;
            }
            if (validateInputs(idField, nameField, yearField, majorField, clubChoice, messageLabel)) {
                try {
                    if (FileManager.updateStudent(id, nameField.getText().trim(), 
                        yearField.getText().trim(), majorField.getText().trim(), clubChoice.getValue())) {
                        showSuccess(messageLabel, "تم التحديث بنجاح");
                        clearFields(idField, nameField, yearField, majorField, clubChoice);
                    } else {
                        showError(messageLabel, "رقم جامعي غير موجود");
                    }
                } catch (IOException ex) {
                    showError(messageLabel, "خطأ: " + ex.getMessage());
                }
            }
        });

        // Delete Button Action
        deleteBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            if (id.isEmpty()) {
                showError(messageLabel, "أدخل الرقم الجامعي للحذف");
                return;
            }
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "هل أنت متأكد من الحذف?", ButtonType.YES, ButtonType.NO);
            alert.showAndWait();
            if (alert.getResult() == ButtonType.YES) {
                try {
                    if (FileManager.deleteStudent(id)) {
                        showSuccess(messageLabel, "تم الحذف بنجاح");
                        clearFields(idField, nameField, yearField, majorField, clubChoice);
                    } else {
                        showError(messageLabel, "رقم جامعي غير موجود");
                    }
                } catch (IOException ex) {
                    showError(messageLabel, "خطأ: " + ex.getMessage());
                }
            }
        });

        // View Users Button Action
        viewUsersBtn.setOnAction(e -> {
            try {
                showUsersWindow(FileManager.readAllStudents());
            } catch (IOException ex) {
                showError(messageLabel, "خطأ: " + ex.getMessage());
            }
        });

        // Layout
        VBox centerContent = new VBox(20, formContainer, actionBtns, messageLabel, exitBtn);
        centerContent.setPadding(new Insets(30));
        centerContent.setAlignment(Pos.TOP_CENTER);
        centerContent.setStyle("-fx-background-color: rgba(0, 0, 0, 0.6);");

        BorderPane mainLayout = new BorderPane();
        mainLayout.setTop(header);
        mainLayout.setCenter(centerContent);
        mainLayout.getStyleClass().add("border-pane");

        Scene scene = new Scene(mainLayout, 800, 700);
        
        URL cssUrl = getClass().getResource("styles.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        primaryStage.setTitle("Jouf University Gym System");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private boolean validateInputs(TextField id, TextField name, TextField year, 
                                   TextField major, ChoiceBox<String> club, Label msg) {
        try {
            if (id.getText().isEmpty() || name.getText().isEmpty() || 
                year.getText().isEmpty() || major.getText().isEmpty() || 
                club.getValue().equals("اختر النادي...")) {
                throw new IllegalArgumentException("جميع الحقول مطلوبة");
            }
            if (!id.getText().matches("\\d+")) {
                throw new IllegalArgumentException("الرقم الجامعي يجب أن يكون أرقاماً");
            }
            return true;
        } catch (IllegalArgumentException e) {
            showError(msg, e.getMessage());
            return false;
        } catch (NullPointerException e) {
            showError(msg, "خطأ في البيانات المدخلة");
            return false;
        }
    }

    private void showSuccess(Label l, String t) {
        l.setText("✓ " + t);
        l.getStyleClass().setAll("success-message");
    }

    private void showError(Label l, String t) {
        l.setText("⚠ " + t);
        l.getStyleClass().setAll("error-message");
    }

    private void clearFields(TextField id, TextField name, TextField year, 
                            TextField major, ChoiceBox<String> club) {
        id.clear();
        name.clear();
        year.clear();
        major.clear();
        club.setValue("اختر النادي...");
    }

    private void showUsersWindow(List<String> users) {
        Stage window = new Stage();
        window.initModality(Modality.APPLICATION_MODAL);
        
        TextArea ta = new TextArea();
        StringBuilder sb = new StringBuilder();
        for (String u : users) {
            sb.append(u.replace(",", " | ")).append("\n");
        }
        ta.setText(sb.toString());
        
        window.setScene(new Scene(new StackPane(ta), 500, 400));
        window.show();
    }
    
    private void animateFadeIn(Label label, double delaySeconds) {
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), label);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setDelay(Duration.seconds(delaySeconds));
        
        TranslateTransition slide = new TranslateTransition(Duration.seconds(1.5), label);
        slide.setFromX(-50);
        slide.setToX(0);
        slide.setDelay(Duration.seconds(delaySeconds));
        
        fade.play();
        slide.play();
    }
    
    private void animateFadeIn(ImageView imageView, double delaySeconds) {
        FadeTransition fade = new FadeTransition(Duration.seconds(1.5), imageView);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.setDelay(Duration.seconds(delaySeconds));
        
        TranslateTransition slide = new TranslateTransition(Duration.seconds(1.5), imageView);
        slide.setFromX(50);
        slide.setToX(0);
        slide.setDelay(Duration.seconds(delaySeconds));
        
        fade.play();
        slide.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
