package com.exp.uml;

public class EduPortal {
    /*                                        +--------------------+
                                        |      Client        |
                                        | React / Angular    |
                                        +---------+----------+
                                                  |
                                                  |
                                         HTTPS / REST APIs
                                                  |
                                                  ▼
                                    +---------------------------+
                                    |        API Gateway        |
                                    | Spring Cloud Gateway      |
                                    +-------------+-------------+
                                                  |
                                  ----------------+-----------------
                                 |                |                |
                                 |                |                |
                                 ▼                ▼                ▼
                     +----------------+  +----------------+  +------------------+
                     |  User Service  |  | Course Service |  | Enrollment Svc   |
                     +----------------+  +----------------+  +------------------+
                     | Authentication |  | Categories     |  | Enroll Course    |
                     | JWT            |  | Courses        |  | Lesson Progress  |
                     | Users          |  | Modules        |  | Completion       |
                     | Roles          |  | Lessons        |  | Kafka Producer   |
                     +-------+--------+  +-------+--------+  +--------+---------+
                             |                   ^                     |
                             |                   |                     |
                             |      Feign Client |                     |
                             +-------------------+                     |
                                                                         |
                                                                         ▼
                                                            +----------------------+
                                                            | Notification Service |
                                                            +----------------------+
                                                            | Kafka Consumer       |
                                                            | Email                |
                                                            | SMS                  |
                                                            +----------------------+
*/
}
