package agritrack.model;

public class Viewer extends User {

    public Viewer(int id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canRecordYield() {
        return false;
    }

    @Override
    public boolean canDeleteRecords() {
        return false;
    }

    @Override
    public String getDashboardTitle() {
        return "Produce Reports";
    }
}