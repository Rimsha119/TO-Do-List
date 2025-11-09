package task;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

public class MainController {

    // buttons
    @FXML private Button createBtn;
    @FXML private Button updateBtn;
    @FXML private Button deleteBtn;

    // category buttons
    @FXML private Button homeButton;
    @FXML private Button officeButton;
    @FXML private Button funButton;

    // category panes
    @FXML private Pane paneHome;
    @FXML private Pane paneOffice;
    @FXML private Pane paneFun;

    private VBox vboxHome = new VBox(6);
    private VBox vboxOffice = new VBox(6);
    private VBox vboxFun = new VBox(6);

    private TaskManager manager = new TaskManager();
    private String currentCategory = "Home";
    private CheckBox lastSelected = null;

    @FXML
    public void initialize() {
        // position boxes
        vboxHome.setLayoutX(14); vboxHome.setLayoutY(47);
        vboxOffice.setLayoutX(14); vboxOffice.setLayoutY(47);
        vboxFun.setLayoutX(14); vboxFun.setLayoutY(47);

        removeSampleChecks(paneHome);
        removeSampleChecks(paneOffice);
        removeSampleChecks(paneFun);

        paneHome.getChildren().add(vboxHome);
        paneOffice.getChildren().add(vboxOffice);
        paneFun.getChildren().add(vboxFun);

        // load tasks
        manager.load();
        refreshAllPanes();
        switchTo("Home");

        // wire category buttons
        homeButton.setOnAction(e -> switchTo("Home"));
        officeButton.setOnAction(e -> switchTo("Office"));
        funButton.setOnAction(e -> switchTo("Fun"));

        // wire CRUD
        createBtn.setOnAction(e -> onCreate());
        updateBtn.setOnAction(e -> onUpdate());
        deleteBtn.setOnAction(e -> onDelete());
    }

    private void removeSampleChecks(Pane p) {
        p.getChildren().removeIf(n -> n instanceof CheckBox);
    }

    private void switchTo(String cat) {
        currentCategory = cat;
        paneHome.setVisible("Home".equals(cat));
        paneOffice.setVisible("Office".equals(cat));
        paneFun.setVisible("Fun".equals(cat));
    }

    // ✅ Simplified refresh for a single category
    private void refreshCategory(String cat) {
        VBox box = vboxFor(cat);
        box.getChildren().clear();
        List<Task> list = manager.getTasks(cat);
        for (Task t : list) addTaskToPane(t);
    }

    private void refreshAllPanes() {
        vboxHome.getChildren().clear();
        vboxOffice.getChildren().clear();
        vboxFun.getChildren().clear();
        refreshCategory("Home");
        refreshCategory("Office");
        refreshCategory("Fun");
    }

    private void addTaskToPane(Task t) {
        VBox box = vboxFor(t.getCategory());
        String label = t.isPriority() ? "⭐ " + t.getDescription() : t.getDescription();
        CheckBox cb = new CheckBox(label);
        cb.setSelected(t.isCompleted());
        cb.setUserData(t);

        // Toggle completion on click
        cb.setOnAction(e -> {
            Task task = (Task) cb.getUserData();
            task.setCompleted(cb.isSelected());
            manager.save();
        });

        // Track which checkbox is selected for update/delete
        cb.setOnMouseClicked(me -> {
            if (me.getButton() == MouseButton.SECONDARY) {
                ContextMenu cm = new ContextMenu();
                MenuItem edit = new MenuItem("Edit");
                MenuItem del = new MenuItem("Delete");
                edit.setOnAction(ae -> {
                    lastSelected = cb;
                    onUpdate();
                });
                del.setOnAction(ae -> {
                    lastSelected = cb;
                    onDelete();
                });
                cm.getItems().addAll(edit, del);
                cm.show(cb, me.getScreenX(), me.getScreenY());
            } else {
                // left-click selects for later operations
                lastSelected = cb;
            }
        });

        box.getChildren().add(cb);
    }

    private VBox vboxFor(String cat) {
        switch (cat) {
            case "Office": return vboxOffice;
            case "Fun": return vboxFun;
            default: return vboxHome;
        }
    }

    // ✅ Create - unchanged
    private void onCreate() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("create_task.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Create Task");
            dialog.setScene(new javafx.scene.Scene(loader.load()));
            CreateTaskController ctrl = loader.getController();
            dialog.showAndWait();
            Task created = ctrl.getCreated();
            if (created != null) {
                manager.addTask(created);
                refreshCategory(created.getCategory()); // ✅ only refresh that category
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ✅ Update only selected task
    private void onUpdate() {
        CheckBox cb = lastSelected;
        if (cb == null) {
            showInfo("Left-click a task to select it, or right-click → Edit.");
            return;
        }

        Task t = (Task) cb.getUserData();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("modify_task.fxml"));
            Stage dialog = new Stage();
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setTitle("Modify Task");
            dialog.setScene(new javafx.scene.Scene(loader.load()));
            ModifyTaskController ctrl = loader.getController();

            // ✅ pass the selected task to modify
            ctrl.setTask(t);

            dialog.showAndWait();

            Task modified = ctrl.getModified();
            if (modified != null) {
                // replace old with modified
                manager.replaceTask(t.getCategory(), t, modified);
                // ✅ refresh only relevant categories (old & new)
                refreshCategory(t.getCategory());
                if (!t.getCategory().equals(modified.getCategory())) {
                    refreshCategory(modified.getCategory());
                }
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    // ✅ Delete only selected task (fixed)
    private void onDelete() {
        CheckBox cb = lastSelected;
        if (cb == null) {
            showInfo("Left-click a task to select it, or right-click → Delete.");
            return;
        }

        Task t = (Task) cb.getUserData();

        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Delete Confirmation");
        a.setHeaderText("Delete task");
        a.setContentText("Are you sure you want to delete:\n\n" + t.getDescription() + "?");

        Optional<ButtonType> res = a.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            manager.deleteTask(t.getCategory(), t);
            refreshCategory(t.getCategory()); // ✅ only refresh that category
            lastSelected = null;
        }
    }

    private void showInfo(String txt) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(txt);
        a.showAndWait();
    }
}
