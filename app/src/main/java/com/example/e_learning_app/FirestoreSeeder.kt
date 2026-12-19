package com.example.e_learning_app

import com.google.firebase.firestore.FirebaseFirestore

object FirestoreSeeder {

    fun seedDatabase(onComplete: (Boolean, String) -> Unit) {
        val db = FirebaseFirestore.getInstance()

        val courses = listOf(
            mapOf(
                "courseId" to "course_programming",
                "title" to "Programming Fundamentals",
                "description" to "Master essential programming principles, algorithms, variables, control flow, functions, and data structures.",
                "category" to "Software Engineering",
                "difficulty" to "Beginner",
                "totalTopics" to 5,
                "order" to 1
            ),
            mapOf(
                "courseId" to "course_db",
                "title" to "Database Management",
                "description" to "Learn relational database design, SQL querying, normalization, joins, and transaction security.",
                "category" to "Data Engineering",
                "difficulty" to "Intermediate",
                "totalTopics" to 5,
                "order" to 2
            ),
            mapOf(
                "courseId" to "course_networks",
                "title" to "Computer Networks & Administration",
                "description" to "Explore OSI layer architecture, TCP/IP networking, IP subnetting, routing protocols, and security.",
                "category" to "Infrastructure",
                "difficulty" to "Intermediate",
                "totalTopics" to 5,
                "order" to 3
            ),
            mapOf(
                "courseId" to "course_os",
                "title" to "Operating Systems",
                "description" to "Understand kernel architecture, process thread synchronization, CPU scheduling, virtual memory, and file systems.",
                "category" to "Systems Engineering",
                "difficulty" to "Advanced",
                "totalTopics" to 5,
                "order" to 4
            ),
            mapOf(
                "courseId" to "course_cybersecurity",
                "title" to "Cybersecurity Fundamentals",
                "description" to "Gain vital knowledge on cyber threats, vulnerability assessment, access control, cryptography, and network defense.",
                "category" to "Security",
                "difficulty" to "Beginner",
                "totalTopics" to 5,
                "order" to 5
            )
        )

        for (c in courses) {
            val id = c["courseId"].toString()
            db.collection("courses").document(id).set(c)
        }

        seedTopicsAndQuizzes(db, onComplete)
    }

    private fun seedTopicsAndQuizzes(db: FirebaseFirestore, onComplete: (Boolean, String) -> Unit) {
        val topics = listOf(
            // Course 1 Topics
            createTopicData(
                "course_programming_topic_1", "course_programming", 1,
                "Introduction to Programming",
                "Learn how computers execute code and software applications are built.",
                listOf("Understand machine instructions", "Identify high-level languages", "Explain execution flow"),
                "1. OVERVIEW\nProgramming is the process of creating instructions that tell computers how to perform tasks.\n\n2. KEY CONCEPTS\n• Source Code: Human-readable text written in languages like Kotlin, Python, or Java.\n• Compiler/Interpreter: Translates code into executable machine instructions.\n\n3. PRACTICAL EXAMPLE\nWriting a Simple Hello World:\nfun main() {\n  println(\"Hello, E-Learner!\")\n}",
                "q_prog_1",
                listOf(
                    createQuestion("q1", "What translates high-level source code into machine binary?", listOf("Compiler / Interpreter", "Hard Drive", "RAM", "GPU"), 0, "Compilers and interpreters translate human code into machine instructions."),
                    createQuestion("q2", "Which language is officially recommended for modern Android development?", listOf("Assembly", "Kotlin", "COBOL", "Pascal"), 1, "Kotlin is Google's preferred language for Android apps.")
                )
            ),
            createTopicData(
                "course_programming_topic_2", "course_programming", 2,
                "Variables, Data Types, and Operators",
                "Store, manipulate, and calculate data using core data structures.",
                listOf("Declare variables", "Use primitive data types", "Apply arithmetic & logical operators"),
                "1. OVERVIEW\nVariables act as memory containers for holding application data during execution.\n\n2. DATA TYPES\n• Int: Integer numbers\n• String: Text characters\n• Boolean: True/False values\n• Double: Floating-point decimals",
                "q_prog_2",
                listOf(
                    createQuestion("q1", "Which keyword in Kotlin declares an immutable variable?", listOf("var", "val", "const", "def"), 1, "In Kotlin, 'val' is used for read-only immutable references."),
                    createQuestion("q2", "What is the result of 10 % 3 in arithmetic operations?", listOf("3", "1", "0", "3.33"), 1, "The modulo operator % returns the remainder after integer division (10 divided by 3 has remainder 1).")
                )
            ),
            // Course 2 Topics
            createTopicData(
                "course_db_topic_1", "course_db", 1,
                "Introduction to Database Management",
                "Learn foundational principles of DBMS and structured data storage.",
                listOf("Explain DBMS role", "Distinguish Relational vs NoSQL", "Understand data persistence"),
                "1. OVERVIEW\nA Database Management System (DBMS) controls creating, querying, and updating digital records efficiently.\n\n2. KEY ARCHITECTURE\n• Relational (RDBMS): Uses tables with fixed columns (e.g. MySQL, PostgreSQL).\n• Document (NoSQL): Uses JSON/BSON structures (e.g. Cloud Firestore).",
                "q_db_1",
                listOf(
                    createQuestion("q1", "Which model organizes data into tables with rows and columns?", listOf("Hierarchical", "Relational", "Graph", "Network"), 1, "Relational databases use tables consisting of rows and columns."),
                    createQuestion("q2", "Cloud Firestore is an example of what type of database?", listOf("Relational SQL", "NoSQL Document Store", "Flat File", "Assembly Table"), 1, "Firestore is a scalable NoSQL document database.")
                )
            ),
            createTopicData(
                "course_db_topic_3", "course_db", 3,
                "SQL Fundamentals",
                "Write standard SQL queries to manipulate database records.",
                listOf("SELECT data from tables", "Filter using WHERE clause", "Insert & Update rows"),
                "1. OVERVIEW\nSQL (Structured Query Language) is the standard language for relational database interaction.\n\n2. COMMON CLAUSES\n• SELECT: Retrieve columns\n• FROM: Target table\n• WHERE: Filter conditions\n• ORDER BY: Sort results",
                "q_db_3",
                listOf(
                    createQuestion("q1", "Which SQL command is used to retrieve records from a table?", listOf("FETCH", "SELECT", "GET", "EXTRACT"), 1, "SELECT is used to query and fetch data from a database."),
                    createQuestion("q2", "How do you filter SQL query results based on a condition?", listOf("GROUP BY", "ORDER BY", "WHERE", "LIMIT"), 2, "The WHERE clause filters query records that fulfill a specified condition.")
                )
            ),
            // Course 3 Topics
            createTopicData(
                "course_net_topic_1", "course_networks", 1,
                "Introduction to Computer Networks",
                "Discover network topologies, nodes, transmission media, and protocols.",
                listOf("Define LAN and WAN", "Understand network nodes", "Identify protocol roles"),
                "1. OVERVIEW\nA computer network connects interconnected computing devices to share resources, files, and communications.\n\n2. NETWORK TYPES\n• LAN: Local Area Network (office/home)\n• WAN: Wide Area Network (Internet spanning global geographies).",
                "q_net_1",
                listOf(
                    createQuestion("q1", "Which network type spans a localized geographic area like a home or school?", listOf("WAN", "MAN", "LAN", "SAN"), 2, "LAN (Local Area Network) connects computers in a close geographical area."),
                    createQuestion("q2", "What device connects multiple networks and routes packets between them?", listOf("Hub", "Router", "Repeater", "Modem"), 1, "Routers route network traffic between distinct IP subnetworks.")
                )
            )
        )

        var completedCount = 0
        val totalToSeed = topics.size

        for (t in topics) {
            val topicMap = t["topic"] as Map<String, Any>
            val quizMap = t["quiz"] as Map<String, Any>

            val topicId = topicMap["topicId"].toString()
            val quizId = quizMap["quizId"].toString()

            db.collection("topics").document(topicId).set(topicMap).addOnSuccessListener {
                db.collection("quizzes").document(quizId).set(quizMap).addOnSuccessListener {
                    completedCount++
                    if (completedCount == totalToSeed) {
                        onComplete(true, "Successfully seeded $totalToSeed topics and quizzes into Firestore!")
                    }
                }
            }
        }
    }

    private fun createTopicData(
        topicId: String, courseId: String, order: Int,
        title: String, desc: String, objectives: List<String>, lessonText: String,
        quizId: String, questions: List<Map<String, Any>>
    ): Map<String, Any> {
        return mapOf(
            "topic" to mapOf(
                "topicId" to topicId,
                "courseId" to courseId,
                "order" to order,
                "title" to title,
                "description" to desc,
                "learningObjectives" to objectives,
                "lessonText" to lessonText
            ),
            "quiz" to mapOf(
                "quizId" to quizId,
                "topicId" to topicId,
                "title" to "$title Quiz",
                "passingScore" to 70,
                "questions" to questions
            )
        )
    }

    private fun createQuestion(
        id: String, text: String, options: List<String>, correctIdx: Int, explanation: String
    ): Map<String, Any> {
        return mapOf(
            "questionId" to id,
            "questionText" to text,
            "options" to options,
            "correctAnswerIndex" to correctIdx,
            "explanation" to explanation
        )
    }
}