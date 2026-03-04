package com.example.daltutor.data;

public class Student {
    private String name;
    private String email;
    private String Id;

    public Student(String name, String email, String Id){
        this.name = name;
        this.email = email;
        this.Id = Id;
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
