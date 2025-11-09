package task;

public class OfficeTask extends Task {
    public OfficeTask(String description) { super(description); }
    @Override public String getCategory() { return "Office"; }
}
