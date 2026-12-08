
import enums.AcademicUnit;

public class User {

    // Attributes of the user submitting the reservation request.
    private String userId;
    private String name;
    private String role;
    private String department;
    private AcademicUnit unit;

    // Initializes the user's information.
    public User(
            String userId,
            String name,
            String role,
            String department,
            AcademicUnit unit) {

        this.userId = userId;
        this.name = name;
        this.role = role;
        this.department = department;
        this.unit = unit;
    }

    // Returns the user's ID.
    public String getUserId() {
        return userId;
    }

    // Returns the user's name.
    public String getName() {
        return name;
    }

    // Returns the user's role.
    public String getRole() {
        return role;
    }

    // Returns the user's department.
    public String getDepartment() {
        return department;
    }

    // Returns the user's academic unit.
    public AcademicUnit getUnit() {
        return unit;
    }

    // Displays the user's information.
    public void displayUser() {
        System.out.println("User ID: " + userId);
        System.out.println("Name: " + name);
        System.out.println("Role: " + role);
        System.out.println("Department: " + department);
        System.out.println("Unit: " + unit);
    }
}
