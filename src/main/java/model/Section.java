package model;

public class Section {
    private int id;
    private String name;
    private String description;
    private int moderatorId;
    private String accessLevel = "public";  // public, moderator_only, admin_only

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getModeratorId() { return moderatorId; }
    public void setModeratorId(int moderatorId) { this.moderatorId = moderatorId; }
    public String getAccessLevel() { return accessLevel; }
    public void setAccessLevel(String accessLevel) { this.accessLevel = accessLevel; }

    @Override
    public String toString() {
        return name;
    }
}