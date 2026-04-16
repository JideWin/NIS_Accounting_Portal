package com.nis.portal.model;

public class IncomeHead {
    private int id;
    private String groupName;
    private String headName;

    public IncomeHead(int id, String groupName, String headName) {
        this.id = id;
        this.groupName = groupName;
        this.headName = headName;
    }

    public int getId() { return id; }
    public String getGroupName() { return groupName; }
    public String getHeadName() { return headName; }

    @Override
    public String toString() {
        return headName; // This ensures dropdowns display the name nicely!
    }
}