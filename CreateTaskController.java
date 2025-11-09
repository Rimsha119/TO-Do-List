package task;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TextField;

public class CreateTaskController {
    @FXML private TextField descriptionField;
    @FXML private ChoiceBox<String> categoryChoice;
    @FXML private Button saveBtn, cancelBtn;
    @FXML private CheckBox priorityBox;    // NEW

    private Task created = null;

    @FXML
    public void initialize() {
        categoryChoice.getItems().addAll("Home", "Office", "Fun");
        categoryChoice.setValue("Home");
    }

    @FXML
    private void onSave() {
        String d = descriptionField.getText();
        if (d == null || d.trim().isEmpty()) return;
        String c = categoryChoice.getValue();
        switch (c) {
            case "Home": created = new HomeTask(d.trim()); break;
            case "Office": created = new OfficeTask(d.trim()); break;
            case "Fun": created = new FunTask(d.trim()); break;
            default: created = new HomeTask(d.trim()); break;
        }
        // set priority from the checkbox (NEW)
        created.setPriority(priorityBox != null && priorityBox.isSelected());

        descriptionField.getScene().getWindow().hide();
    }

    @FXML
    private void onCancel() { created = null; descriptionField.getScene().getWindow().hide(); }

    public Task getCreated() { return created; }
}
