package com.nis.portal.model;

public class ExpenditureHead {
    private int id;
    private String groupName;
    private String headName;

    public ExpenditureHead(int id, String groupName, String headName) {
        this.id = id;
        this.groupName = groupName;
        this.headName = headName;
    }

    // Getters
    public int getId() { return id; }
    public String getGroupName() { return groupName; }
    public String getHeadName() { return headName; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    public void setHeadName(String headName) { this.headName = headName; }
    
    // For displaying properly in Dropdowns/Comboboxes later
    @Override
    public String toString() {
        return groupName + " - " + headName;
    }
}