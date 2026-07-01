package com.sfjbs.sfj_card_generator.model;

public class Employee {

    private String name;
    private String role;
    private String phone;
    private String photoPath;

    public Employee() {
    }

    public Employee(
            String name,
            String role,
            String phone,
            String photoPath
    ) {
        this.name = name;
        this.role = role;
        this.phone = phone;
        this.photoPath = photoPath;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }
}