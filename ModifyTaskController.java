package task;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextField;

public class ModifyTaskController {
    @FXML private TextField descriptionField;
    @FXML private ChoiceBox<String> categoryChoice;
    @FXML private CheckBox completedBox;
    @FXML private CheckBox priorityBox;   // NEW
    @FXML private Button saveBtn, cancelBtn;

    private Task original;
    private Task modified;

    @FXML
    public void initialize() {
        categoryChoice.getItems().addAll("Home", "Office", "Fun");
    }

    public void setTask(Task t) {
        original = t;
        descriptionField.setText(t.getDescription());
        categoryChoice.setValue(t.getCategory());
        completedBox.setSelected(t.isCompleted());
        // set priority checkbox based on the task (NEW)
        if (priorityBox != null) priorityBox.setSelected(t.isPriority());
    }

    @FXML
    private void onSave() {
        String d = descriptionField.getText();
        String c = categoryChoice.getValue();
        if (d == null || d.trim().isEmpty()) return;
        switch (c) {
            case "Home": modified = new HomeTask(d.trim()); break;
            case "Office": modified = new OfficeTask(d.trim()); break;
            default: modified = new FunTask(d.trim()); break;
        }
        modified.setCompleted(completedBox.isSelected());
        // apply priority from checkbox (NEW)
        modified.setPriority(priorityBox != null && priorityBox.isSelected());
        descriptionField.getScene().getWindow().hide();
    }

    @FXML
    private void onCancel() { modified = null; descriptionField.getScene().getWindow().hide(); }

    public Task getModified() { return modified; }
    public Task getOriginal() { return original; }
}
