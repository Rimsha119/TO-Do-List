package task;

import java.io.*;
import java.util.*;

public class TaskManager {
    private Map<String, List<Task>> tasksMap = new HashMap<>();
    private final File file = new File("tasks.txt");

    public TaskManager() {
        tasksMap.put("Home", new ArrayList<>());
        tasksMap.put("Office", new ArrayList<>());
        tasksMap.put("Fun", new ArrayList<>());
    }

    public synchronized void addTask(Task t) {
        tasksMap.get(t.getCategory()).add(t);
        save();
    }

    public synchronized void deleteTask(String category, Task t) {
        tasksMap.get(category).removeIf(x -> x != null && x.getDescription().equals(t.getDescription()) && x.getCategory().equals(t.getCategory()));
        save();
    }

    public synchronized List<Task> getTasks(String category) {
        return new ArrayList<>(tasksMap.get(category));
    }

    public synchronized void replaceTask(String oldCategory, Task oldTask, Task newTask) {
        tasksMap.get(oldCategory).remove(oldTask);
        tasksMap.get(newTask.getCategory()).add(newTask);
        save();
    }

    public synchronized void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
            for (String cat : tasksMap.keySet()) {
                for (Task t : tasksMap.get(cat)) {
                    pw.println(cat + ";" + escape(t.getDescription()) + ";" + t.isCompleted() + ";" + t.isPriority());

                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public synchronized void load() {
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split(";", 4);
                if (p.length < 3) continue;
                String cat = p[0];
                String desc = unescape(p[1]);
                boolean completed = Boolean.parseBoolean(p[2]);
                Task t;
                switch (cat) {
                    case "Home": t = new HomeTask(desc); break;
                    case "Office": t = new OfficeTask(desc); break;
                    case "Fun": t = new FunTask(desc); break;
                    default: continue;
                }
                t.setCompleted(completed);
                if (p.length >= 4) {
                    boolean priority = Boolean.parseBoolean(p[3]);
                    t.setPriority(priority);
                }
                tasksMap.get(cat).add(t);
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private String escape(String s) { return s.replace("\\", "\\\\").replace(";", "\\;"); }
    private String unescape(String s) { return s.replace("\\;", ";").replace("\\\\", "\\"); }
}
