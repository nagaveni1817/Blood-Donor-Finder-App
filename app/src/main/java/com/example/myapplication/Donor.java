package com.example.myapplication;

import java.io.Serializable;

public class Donor implements Serializable {

    public String name;
    public String mobile;
    public String bloodGroup;
    public String address;
    public String email;
    public String uid;
    // 🔥 EMPTY CONSTRUCTOR (REQUIRED FOR FIREBASE)
    public Donor() {
    }

    // 🔥 PARAMETERIZED CONSTRUCTOR
    public Donor(String name, String mobile, String bloodGroup, String location) {
        this.name = name;
        this.mobile = mobile;
        this.bloodGroup = bloodGroup;
        this.address = address;
    }
}