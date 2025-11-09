package task;

public class HomeTask extends Task {
    public HomeTask(String description) { super(description); }
    @Override public String getCategory() { return "Home"; }
}
