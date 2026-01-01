import javafx.application.Application;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class Main extends Application {

    private ObservableList<Student> students = FXCollections.observableArrayList();
    private ObservableList<Course> courses = FXCollections.observableArrayList();
    private ObservableList<Enrollment> enrollments = FXCollections.observableArrayList();

    @Override
    public void start(Stage stage) {

        courses.addAll(
                new Course("Mathematics"),
                new Course("Computer Science"),
                new Course("Physics")
        );

        TabPane tabPane = new TabPane();
        tabPane.getTabs().addAll(
                studentTab(),
                enrollmentTab(),
                gradeTab()
        );

        stage.setScene(new Scene(tabPane, 800, 500));
        stage.setTitle("Student Management System");
        stage.show();
    }

    // ---------------- STUDENT TAB ----------------
    private Tab studentTab() {
        Tab tab = new Tab("Students");
        tab.setClosable(false);

        TextField nameField = new TextField();
        TextField emailField = new TextField();

        Button addBtn = new Button("Add Student");

        TableView<Student> table = new TableView<>(students);

        TableColumn<Student, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

        TableColumn<Student, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(new PropertyValueFactory<>("email"));

        table.getColumns().setAll(
                java.util.List.of(idCol, nameCol, emailCol)
        );

        addBtn.setOnAction(e -> {
            if (nameField.getText().isEmpty()) {
                showError("Name is required");
                return;
            }

            Student student = new Student(
                    students.size() + 1,
                    nameField.getText(),
                    emailField.getText()
            );

            students.add(student);

            showSuccess(
                    "Student added successfully!\n\n" +
                    "Name: " + student.getName()
            );

            nameField.clear();
            emailField.clear();
        });

        VBox form = new VBox(10,
                new Label("Name"), nameField,
                new Label("Email"), emailField,
                addBtn
        );

        form.setPadding(new Insets(10));

        HBox layout = new HBox(20, form, table);
        tab.setContent(layout);

        return tab;
    }

    // ---------------- ENROLLMENT TAB ----------------
    private Tab enrollmentTab() {
        Tab tab = new Tab("Enrollment");
        tab.setClosable(false);

        ComboBox<Student> studentBox = new ComboBox<>(students);
        ComboBox<Course> courseBox = new ComboBox<>(courses);
        Button enrollBtn = new Button("Enroll");

        enrollBtn.setOnAction(e -> {
            Student student = studentBox.getValue();
            Course course = courseBox.getValue();

            if (student == null || course == null) {
                showError("Select student and course");
                return;
            }

            enrollments.add(new Enrollment(student, course, "N/A"));

            showSuccess(
                    "Enrollment successful!\n\n" +
                    "Student: " + student.getName() + "\n" +
                    "Course: " + course.getCourseName()
            );

            studentBox.setValue(null);
            courseBox.setValue(null);
        });

        VBox layout = new VBox(15,
                new Label("Student"), studentBox,
                new Label("Course"), courseBox,
                enrollBtn
        );

        layout.setPadding(new Insets(20));
        tab.setContent(layout);

        return tab;
    }

    // ---------------- GRADES TAB ----------------
    private Tab gradeTab() {
        Tab tab = new Tab("Grades");
        tab.setClosable(false);

        TableView<Enrollment> table = new TableView<>(enrollments);

        TableColumn<Enrollment, String> studentCol = new TableColumn<>("Student");
        studentCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getStudent().getName())
        );

        TableColumn<Enrollment, String> courseCol = new TableColumn<>("Course");
        courseCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getCourse().getCourseName())
        );

        TableColumn<Enrollment, String> gradeCol = new TableColumn<>("Grade");
        gradeCol.setCellValueFactory(
                data -> new javafx.beans.property.SimpleStringProperty(
                        data.getValue().getGrade())
        );

        table.getColumns().setAll(
                java.util.List.of(studentCol, courseCol, gradeCol)
        );

        TextField gradeField = new TextField();
        Button assignBtn = new Button("Assign Grade");

        assignBtn.setOnAction(e -> {
            Enrollment selected = table.getSelectionModel().getSelectedItem();

            if (selected == null || gradeField.getText().isEmpty()) {
                showError("Select record and enter grade");
                return;
            }

            selected.setGrade(gradeField.getText());
            table.refresh();

            showSuccess(
                    "Grade assigned successfully!\n\n" +
                    "Student: " + selected.getStudent().getName() + "\n" +
                    "Course: " + selected.getCourse().getCourseName() + "\n" +
                    "Grade: " + selected.getGrade()
            );

            gradeField.clear();
        });

        VBox layout = new VBox(10, table, gradeField, assignBtn);
        layout.setPadding(new Insets(10));

        tab.setContent(layout);
        return tab;
    }

    // ---------------- ALERTS ----------------
    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void showSuccess(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch();
    }
}
