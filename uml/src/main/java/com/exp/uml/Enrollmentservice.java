package com.exp.uml;

public class Enrollmentservice {
    /*                      +---------------------------+
                      |        Enrollment         |
                      +---------------------------+
                      | - id : Long               |
                      | - studentId : Long        |
                      | - courseId : Long         |
                      | - status : Status         |
                      | - enrolledAt : LocalDate  |
                      | - completedAt : LocalDate |
                      +---------------------------+
                                  |
                              1   |   *
                                  |
                                  ▼
                    +-----------------------------+
                    |      LessonProgress         |
                    +-----------------------------+
                    | - id : Long                 |
                    | - lessonId : Long           |
                    | - completed : Boolean       |
                    | - completedAt : LocalDate   |
                    | - enrollment : Enrollment   |
                    +-----------------------------+*/
}
