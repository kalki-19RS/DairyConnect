package com.example.dairyconnect;

public class CustomerModel {

    private String uid;
    private String name;
    private String email;

    public CustomerModel() {
        // Required empty constructor for Firestore
    }

    public CustomerModel(String uid, String name, String email) {
        this.uid = uid;
        this.name = name;
        this.email = email;
    }

    public String getUid() {
        return uid;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }
}
