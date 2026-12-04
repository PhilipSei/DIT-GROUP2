package agritrack.model;

public class FieldOfficer extends User {

    public FieldOfficer(int id, String username, String fullName) {
        super(id, username, fullName);
    }

    @Override
    public boolean canManageUsers() {
        return false;
    }

    @Override
    public boolean canRecordYield() {
        return true;
    }

    @Override
    public boolean canDeleteRecords() {
        return false;
    }

    @Override
    public String getDashboardTitle() {
        return "Field Data Entry";
    }
}