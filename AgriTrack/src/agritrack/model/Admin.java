package agritrack.model;

public class Admin extends User {

    public Admin(int id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    public boolean canManageUsers() {
        return true;
    }

    @Override
    public boolean canRecordYield() {
        return true;
    }

    @Override
    public boolean canDeleteRecords() {
        return true;
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Control Panel";
    }
}