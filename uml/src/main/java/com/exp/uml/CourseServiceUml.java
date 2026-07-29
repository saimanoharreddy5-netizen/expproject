package com.exp.uml;

public class CourseServiceUml {
    /*                         +----------------------+
                         |      Category        |
                         +----------------------+
                         | - id : Long          |
                         | - name : String      |
                         | - description:String |
                         +----------------------+
                                   |
                              1    |    *
                                   |
                                   ▼
                         +----------------------+
                         |       Course         |
                         +----------------------+
                         | - id : Long          |
                         | - title : String     |
                         | - description:String |
                         | - price : Double     |
                         | - instructorId:Long  |
                         | - category :Category |
                         +----------------------+
                                   |
                              1    |    *
                                   |
                                   ▼
                         +----------------------+
                         |       Module         |
                         +----------------------+
                         | - id : Long          |
                         | - title : String     |
                         | - description:String |
                         | - course : Course    |
                         +----------------------+
                                   |
                              1    |    *
                                   |
                                   ▼
                         +----------------------+
                         |       Lesson         |
                         +----------------------+
                         | - id : Long          |
                         | - title : String     |
                         | - content : String   |
                         | - duration : Integer |
                         | - type : LessonType  |
                         | - module : Module    |
                         +----------------------+*/
}
