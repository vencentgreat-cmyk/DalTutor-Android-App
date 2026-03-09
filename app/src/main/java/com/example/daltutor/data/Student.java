package com.example.daltutor.data;

import java.io.Serializable;

public class Student implements Serializable {
    private String name;
    private String email;
    private String Id;

    public Student(String name, String email, String Id){
        this.name = name;
        this.email = email;
        this.Id = Id;
    }

    @Override
    public String toString() {
        return name;
    }
    public String getName(){
        return this.name;
    }
    public String getEmail(){
        return this.email;
    }
    public String getId(){
        return this.Id;
    }

}
