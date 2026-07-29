package com.exp.uml;

public class UserServiceUml {
    /*                           +----------------------+
                           |        User          |
                           +----------------------+
                           | - id : Long          |
                           | - name : String      |
                           | - email : String     |
                           | - password : String  |
                           | - role : Role        |
                           | - enabled : Boolean  |
                           | - createdAt : Date   |
                           +----------------------+
                                     |
                                     |
                                     | uses
                                     ▼
                           +----------------------+
                           |        Role          |
                           +----------------------+
                           | STUDENT             |
                           | INSTRUCTOR          |
                           | ADMIN               |
                           +----------------------+*/
}
