package com.example.e_learning_app

import com.google.firebase.firestore.FirebaseFirestore
import java.util.Locale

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
                "totalTopics" to 15,
                "order" to 1
            ),
            mapOf(
                "courseId" to "course_db",
                "title" to "Database Management",
                "description" to "Learn relational database design, SQL querying, normalization, joins, and transaction security.",
                "category" to "Data Engineering",
                "difficulty" to "Intermediate",
                "totalTopics" to 15,
                "order" to 2
            ),
            mapOf(
                "courseId" to "course_networks",
                "title" to "Computer Networks & Administration",
                "description" to "Explore OSI layer architecture, TCP/IP networking, IP subnetting, routing protocols, and security.",
                "category" to "Infrastructure",
                "difficulty" to "Intermediate",
                "totalTopics" to 15,
                "order" to 3
            ),
            mapOf(
                "courseId" to "course_os",
                "title" to "Operating Systems",
                "description" to "Understand kernel architecture, process thread synchronization, CPU scheduling, virtual memory, and file systems.",
                "category" to "Systems Engineering",
                "difficulty" to "Advanced",
                "totalTopics" to 15,
                "order" to 4
            ),
            mapOf(
                "courseId" to "course_cybersecurity",
                "title" to "Cybersecurity Fundamentals",
                "description" to "Gain vital knowledge on cyber threats, vulnerability assessment, access control, cryptography, and network defense.",
                "category" to "Security",
                "difficulty" to "Beginner",
                "totalTopics" to 15,
                "order" to 5
            )
        )

        for (c in courses) {
            val id = c["courseId"].toString()
            db.collection("courses").document(id).set(c)
        }

        seedModulesTopicsAndQuizzes(db, onComplete)
    }

    private fun seedModulesTopicsAndQuizzes(db: FirebaseFirestore, onComplete: (Boolean, String) -> Unit) {
        val modulesList = generate75Modules()
        val batch = db.batch()
        val totalModules = modulesList.size

        for (item in modulesList) {
            val lessonId = item["lesson_id"].toString()
            val topicId = item["topicId"].toString()
            val quizId = item["quizId"].toString()

            // 1. Seed into tbl_modules (Mandated by PDF Specs - 75 default records)
            val moduleRef = db.collection("tbl_modules").document(lessonId)
            batch.set(moduleRef, item)

            // 2. Seed into topics collection for backward compatibility
            val topicRef = db.collection("topics").document(topicId)
            val topicMap = mapOf(
                "topicId" to topicId,
                "courseId" to item["courseId"],
                "order" to item["order"],
                "title" to item["title"],
                "description" to item["description"],
                "learningObjectives" to item["learningObjectives"],
                "lessonText" to item["lessonText"],
                "category" to item["category"],
                "difficulty_level" to item["difficulty_level"],
                "estimated_duration" to item["estimated_duration"],
                "content_type" to item["content_type"],
                "media_url" to item["media_url"]
            )
            batch.set(topicRef, topicMap)

            // 3. Seed into quizzes collection
            val quizRef = db.collection("quizzes").document(quizId)
            val quizMap = mapOf(
                "quizId" to quizId,
                "topicId" to topicId,
                "title" to "${item["title"]} Quiz",
                "passingScore" to 70,
                "questions" to item["questions"]
            )
            batch.set(quizRef, quizMap)
        }

        batch.commit()
            .addOnSuccessListener {
                onComplete(true, "Successfully seeded $totalModules default records into tbl_modules, topics, and quizzes in Firestore!")
            }
            .addOnFailureListener { e ->
                onComplete(false, "Seeding failed: ${e.message}")
            }
    }

    private fun generate75Modules(): List<Map<String, Any>> {
        val list = mutableListOf<Map<String, Any>>()

        val categories = listOf(
            "Software Engineering" to ("course_programming" to "Programming Fundamentals"),
            "Data Engineering" to ("course_db" to "Database Management"),
            "Infrastructure" to ("course_networks" to "Computer Networks & Administration"),
            "Systems Engineering" to ("course_os" to "Operating Systems"),
            "Security" to ("course_cybersecurity" to "Cybersecurity Fundamentals")
        )

        var globalIndex = 1

        for ((catName, coursePair) in categories) {
            val (cId, cTitle) = coursePair
            val topicsForCategory = getTopicsForCategory(catName)

            for ((localIdx, topic) in topicsForCategory.withIndex()) {
                val lessonId = "mod_${String.format(Locale.US, "%03d", globalIndex)}"
                val topicId = "${cId}_topic_${localIdx + 1}"
                val quizId = "q_${cId}_${localIdx + 1}"

                val modMap = mapOf(
                    "lesson_id" to lessonId,
                    "title" to topic.title,
                    "description" to topic.desc,
                    "category" to catName,
                    "content_type" to topic.contentType,
                    "media_url" to topic.mediaUrl,
                    "difficulty_level" to topic.difficulty,
                    "estimated_duration" to topic.durationMinutes,
                    "courseId" to cId,
                    "courseTitle" to cTitle,
                    "topicId" to topicId,
                    "quizId" to quizId,
                    "order" to (localIdx + 1),
                    "learningObjectives" to topic.objectives,
                    "lessonText" to topic.lessonText,
                    "questions" to topic.questions
                )

                list.add(modMap)
                globalIndex++
            }
        }

        return list
    }

    private data class SeedTopicData(
        val title: String,
        val desc: String,
        val contentType: String,
        val mediaUrl: String,
        val difficulty: String,
        val durationMinutes: Int,
        val objectives: List<String>,
        val lessonText: String,
        val questions: List<Map<String, Any>>
    )

    private fun getTopicsForCategory(category: String): List<SeedTopicData> {
        return when (category) {
            "Software Engineering" -> listOf(
                SeedTopicData("Introduction to Programming", "Understand machine execution, high-level code, and execution flow.", "text", "https://www.youtube.com/embed/zOjov-2OZ0E", "Easy", 10, listOf("Understand machine instructions", "Identify high-level languages"), "Programming translates human problem solving into binary instructions.", listOf(createQuestion("q1", "What translates source code?", listOf("Compiler", "RAM", "Disk"), 0, "Compilers compile code."))),
                SeedTopicData("Variables & Primitive Types", "Store and manipulate numbers, text, and booleans.", "text", "", "Easy", 8, listOf("Declare variables", "Use primitives"), "Variables allocate temporary stack or heap memory for data storage.", listOf(createQuestion("q1", "Which Kotlin keyword is immutable?", listOf("val", "var", "const"), 0, "val is immutable."))),
                SeedTopicData("Conditional Logic & Branching", "Control program execution using if-else and when statements.", "interactive game", "", "Easy", 12, listOf("Branch execution", "Use boolean expressions"), "Conditionals select code paths based on evaluated boolean expressions.", listOf(createQuestion("q1", "What evaluates true/false?", listOf("Boolean", "Float", "Char"), 0, "Boolean evaluates true/false."))),
                SeedTopicData("Loops & Iteration", "Repeat code blocks efficiently using for and while loops.", "text", "", "Easy", 10, listOf("Write for loops", "Avoid infinite loops"), "Loops automate repetitive task iteration until termination conditions meet.", listOf(createQuestion("q1", "Which loop runs while condition is true?", listOf("while", "if", "switch"), 0, "While loop runs continuously."))),
                SeedTopicData("Functions & Return Values", "Encapsulate reusable logic with modular functions.", "video", "https://www.youtube.com/embed/dQw4w9WgXcQ", "Easy", 15, listOf("Define functions", "Pass arguments"), "Functions isolate logic blocks to reduce code duplication and enhance readability.", listOf(createQuestion("q1", "What keyword declares a function in Kotlin?", listOf("fun", "def", "function"), 0, "fun is used."))),
                SeedTopicData("Arrays & Fixed Lists", "Store ordered collections of elements in memory.", "text", "", "Easy", 10, listOf("Index arrays", "Access elements"), "Arrays organize items sequentially under zero-based numeric indices.", listOf(createQuestion("q1", "What is the first index of an array?", listOf("0", "1", "-1"), 0, "0 is the first index."))),
                SeedTopicData("Object-Oriented Programming (OOP)", "Understand classes, objects, and encapsulation.", "video", "", "Medium", 15, listOf("Define classes", "Instantiate objects"), "OOP models domain entities through state properties and behavior methods.", listOf(createQuestion("q1", "What is a blueprint for objects?", listOf("Class", "Variable", "Loop"), 0, "A Class is a blueprint."))),
                SeedTopicData("Inheritance & Polymorphism", "Reuse class code and override method behaviors.", "text", "", "Medium", 14, listOf("Extend classes", "Override methods"), "Inheritance enables subclasses to inherit parent class members and specialize behavior.", listOf(createQuestion("q1", "Which keyword enables class extension in Kotlin?", listOf("open", "final", "static"), 0, "open enables inheritance in Kotlin."))),
                SeedTopicData("Abstraction & Interfaces", "Define standard behavioral contracts across classes.", "text", "", "Medium", 12, listOf("Declare interfaces", "Implement methods"), "Interfaces mandate method signatures without enforcing specific internal implementations.", listOf(createQuestion("q1", "Can an interface hold state directly?", listOf("No", "Yes", "Depends"), 0, "Interfaces declare properties without direct backing fields."))),
                SeedTopicData("Exception & Error Handling", "Prevent app crashes using try-catch-finally blocks.", "interactive game", "", "Medium", 10, listOf("Catch exceptions", "Throw custom errors"), "Exceptions capture runtime anomalies gracefully without terminating application execution.", listOf(createQuestion("q1", "Which block handles caught exceptions?", listOf("catch", "try", "finally"), 0, "catch handles exceptions."))),
                SeedTopicData("Collections & Data Structures", "Use Lists, Sets, and Maps for complex data.", "text", "", "Medium", 15, listOf("Choose collection types", "Map key-values"), "Kotlin Collections provide flexible mutable and read-only data structure operations.", listOf(createQuestion("q1", "Which collection holds unique items only?", listOf("Set", "List", "Array"), 0, "Set enforces uniqueness."))),
                SeedTopicData("Recursion Fundamentals", "Solve sub-problems by calling functions recursively.", "text", "", "Hard", 18, listOf("Define base cases", "Prevent stack overflow"), "Recursion divides complex algorithms into simpler self-referential sub-tasks.", listOf(createQuestion("q1", "What stops a recursive loop?", listOf("Base case", "Compiler", "Stack"), 0, "Base case terminates recursion."))),
                SeedTopicData("Sorting & Searching Algorithms", "Analyze Binary Search, QuickSort, and MergeSort.", "video", "", "Hard", 20, listOf("Implement binary search", "Calculate Big-O"), "Algorithmic efficiency balances time complexity and memory overhead.", listOf(createQuestion("q1", "What is Binary Search time complexity?", listOf("O(log n)", "O(n)", "O(n²)"), 0, "Binary search is O(log n)."))),
                SeedTopicData("Asynchronous Programming & Coroutines", "Perform non-blocking background network calls.", "text", "", "Hard", 20, listOf("Launch coroutines", "Suspend functions"), "Coroutines perform asynchronous concurrency without blocking the main UI thread.", listOf(createQuestion("q1", "Which modifier marks coroutine functions?", listOf("suspend", "async", "thread"), 0, "suspend modifier is required."))),
                SeedTopicData("Clean Code & Architecture Patterns", "Apply MVVM, Repository pattern, and SOLID rules.", "text", "", "Hard", 15, listOf("Separate UI from business logic", "Apply SOLID"), "MVVM decouples user interface rendering from underlying reactive data sources.", listOf(createQuestion("q1", "What does MVVM stand for?", listOf("Model-View-ViewModel", "Main-Var-Vector-Method"), 0, "Model-View-ViewModel.")))
            )
            "Data Engineering" -> listOf(
                SeedTopicData("DBMS & Storage Architectures", "Learn relational DBMS vs NoSQL document stores.", "text", "", "Easy", 10, listOf("Explain DBMS roles", "Compare SQL vs NoSQL"), "DBMS manages atomic data persistence, query indexing, and concurrent transactions.", listOf(createQuestion("q1", "What is Cloud Firestore?", listOf("NoSQL Document Database", "Relational SQL", "Flat File"), 0, "Firestore is NoSQL."))),
                SeedTopicData("Relational Database Concepts", "Master tables, rows, columns, and data integrity.", "text", "", "Easy", 10, listOf("Define primary keys", "Understand relationships"), "Relational databases enforce schema constraints and entity relationships.", listOf(createQuestion("q1", "What uniquely identifies a table row?", listOf("Primary Key", "Foreign Key", "Index"), 0, "Primary Key is unique."))),
                SeedTopicData("SQL SELECT Queries", "Retrieve specific records using standard SQL queries.", "text", "", "Easy", 12, listOf("Filter data", "Use WHERE clause"), "SELECT queries retrieve matching record columns from relational database tables.", listOf(createQuestion("q1", "Which clause filters SQL rows?", listOf("WHERE", "GROUP BY", "ORDER BY"), 0, "WHERE filters rows."))),
                SeedTopicData("Data Insertion & Updates", "Insert, update, and delete rows safely.", "interactive game", "", "Easy", 10, listOf("INSERT INTO", "UPDATE records"), "DML statements modify table record content securely.", listOf(createQuestion("q1", "Which command adds new records?", listOf("INSERT INTO", "ADD ROW", "PUSH"), 0, "INSERT INTO adds records."))),
                SeedTopicData("Database Keys & Constraints", "Enforce Foreign Keys, UNIQUE, and NOT NULL rules.", "text", "", "Medium", 12, listOf("Set foreign keys", "Maintain integrity"), "Constraints prevent invalid data insertion into related database tables.", listOf(createQuestion("q1", "What links two related tables?", listOf("Foreign Key", "Primary Key", "Index"), 0, "Foreign Key links tables."))),
                SeedTopicData("SQL JOIN Operations", "Combine data across multiple tables using INNER & LEFT JOIN.", "video", "", "Medium", 16, listOf("Execute INNER JOIN", "Execute LEFT JOIN"), "Joins correlate relational rows across foreign key mappings.", listOf(createQuestion("q1", "Which JOIN requires matching records in both tables?", listOf("INNER JOIN", "LEFT JOIN", "CROSS JOIN"), 0, "INNER JOIN requires matches."))),
                SeedTopicData("Aggregation & Grouping", "Calculate SUM, AVG, COUNT with GROUP BY.", "text", "", "Medium", 14, listOf("Use COUNT and SUM", "Filter with HAVING"), "Aggregate functions group dataset rows to summarize numeric metrics.", listOf(createQuestion("q1", "Which clause filters grouped aggregations?", listOf("HAVING", "WHERE", "ORDER BY"), 0, "HAVING filters aggregations."))),
                SeedTopicData("Database Normalization (1NF to 3NF)", "Eliminate data duplication and redundancy anomalies.", "text", "", "Medium", 18, listOf("Achieve 1NF, 2NF, 3NF", "Remove partial dependencies"), "Normalization eliminates data duplication and prevents insertion/deletion anomalies.", listOf(createQuestion("q1", "What is 1NF requirement?", listOf("Atomic column values", "No foreign keys", "No primary key"), 0, "1NF requires atomic values."))),
                SeedTopicData("Indexes & Query Optimization", "Speed up database searches using B-Tree indexing.", "text", "", "Medium", 15, listOf("Create indexes", "Analyze execution plans"), "Indexes accelerate search queries by building binary search tree lookup tables.", listOf(createQuestion("q1", "What is a downside of excessive indexing?", listOf("Slower INSERT/UPDATE operations", "Faster queries", "Smaller disk footprint"), 0, "Excessive indexes slow writes."))),
                SeedTopicData("ACID Transactions & Security", "Ensure Atomicity, Consistency, Isolation, and Durability.", "text", "", "Hard", 15, listOf("Understand ACID", "Manage database locks"), "ACID properties guarantee reliability during system failures and concurrent transactions.", listOf(createQuestion("q1", "What does 'A' in ACID stand for?", listOf("Atomicity", "Availability", "Authentication"), 0, "Atomicity ensures all-or-nothing execution."))),
                SeedTopicData("NoSQL Document Modeling", "Structure JSON collections and sub-documents.", "video", "", "Medium", 14, listOf("Design Firestore schemas", "Avoid deep nesting"), "NoSQL document stores scale horizontally by storing denormalized JSON payloads.", listOf(createQuestion("q1", "How are Firestore records structured?", listOf("Collections and Documents", "Tables and Columns", "Flat text"), 0, "Firestore uses collections & documents."))),
                SeedTopicData("Database Security & SQL Injection", "Prevent malicious SQL injection attacks.", "text", "", "Hard", 15, listOf("Use parameterized queries", "Sanitize user inputs"), "SQL injection occurs when untrusted user input alters SQL query logic.", listOf(createQuestion("q1", "How do you prevent SQL injection?", listOf("Use parameterized queries", "Disable database", "Use GET method"), 0, "Parameterized queries prevent injection."))),
                SeedTopicData("Stored Procedures & Triggers", "Automate database server logic with triggers.", "text", "", "Hard", 15, listOf("Create triggers", "Automate audit logs"), "Triggers execute custom database functions automatically when table events fire.", listOf(createQuestion("q1", "When does a BEFORE INSERT trigger run?", listOf("Before row insertion", "After table deletion", "During query execution"), 0, "It runs before insertion."))),
                SeedTopicData("Database Backup & Replication", "Implement master-slave replication and disaster recovery.", "text", "", "Hard", 15, listOf("Configure backups", "Understand replication"), "Replication copies data across servers to ensure high availability and disaster recovery.", listOf(createQuestion("q1", "What does database replication provide?", listOf("High availability & redundancy", "Faster coding", "Smaller files"), 0, "Replication provides high availability."))),
                SeedTopicData("Data Warehousing & ETL Pipelines", "Extract, Transform, and Load big data for analytics.", "text", "", "Hard", 18, listOf("Understand ETL", "Query analytics data"), "ETL pipelines consolidate operational data into centralized data warehouses for BI reporting.", listOf(createQuestion("q1", "What does ETL stand for?", listOf("Extract, Transform, Load", "Execute, Test, Log"), 0, "Extract, Transform, Load.")))
            )
            "Infrastructure" -> listOf(
                SeedTopicData("Introduction to Computer Networks", "Learn LAN, WAN, MAN, and networking hardware.", "text", "", "Easy", 10, listOf("Differentiate LAN vs WAN", "Identify network nodes"), "Networks connect computing devices to exchange resources and digital packets.", listOf(createQuestion("q1", "What network spans a single building?", listOf("LAN", "WAN", "MAN"), 0, "LAN is Local Area Network."))),
                SeedTopicData("The 7-Layer OSI Reference Model", "Master physical to application network abstraction layers.", "video", "", "Easy", 15, listOf("List 7 OSI layers", "Understand packet encapsulation"), "The OSI model standardizes network communication into seven functional layers.", listOf(createQuestion("q1", "How many layers exist in the OSI model?", listOf("7", "4", "5"), 0, "7 layers exist."))),
                SeedTopicData("The TCP/IP Protocol Suite", "Analyze Network Interface, Internet, Transport, and Application layers.", "text", "", "Easy", 12, listOf("Compare OSI vs TCP/IP", "Map protocols"), "TCP/IP is the core suite governing modern internet routing and communication.", listOf(createQuestion("q1", "Which protocol works at the Transport layer?", listOf("TCP", "IP", "HTTP"), 0, "TCP operates at Transport layer."))),
                SeedTopicData("IPv4 Addressing & Subnetting", "Calculate IP addresses, subnet masks, and network IDs.", "interactive game", "", "Medium", 18, listOf("Calculate subnets", "Determine host ranges"), "IPv4 addresses use 32 bits separated into 4 octets to identify network hosts.", listOf(createQuestion("q1", "How many bits are in an IPv4 address?", listOf("32", "64", "128"), 0, "IPv4 addresses use 32 bits."))),
                SeedTopicData("IPv6 & Modern Internet Protocols", "Explore 128-bit IPv6 addressing and hexadecimal notation.", "text", "", "Medium", 12, listOf("Understand IPv6 format", "Compare IPv4 vs IPv6"), "IPv6 expands network address space using 128-bit hexadecimal addressing.", listOf(createQuestion("q1", "How many bits are in an IPv6 address?", listOf("128", "32", "64"), 0, "IPv6 uses 128 bits."))),
                SeedTopicData("Ethernet Switching & MAC Address", "Understand Layer 2 switching and MAC table lookup.", "text", "", "Medium", 14, listOf("Explain switch operations", "Lookup MAC addresses"), "Switches forward frames within a LAN based on hardware MAC addresses.", listOf(createQuestion("q1", "What layer do Ethernet switches operate at?", listOf("Layer 2 (Data Link)", "Layer 3 (Network)", "Layer 1 (Physical)"), 0, "Switches operate at Layer 2."))),
                SeedTopicData("IP Routing & Routing Tables", "Understand Layer 3 packet routing across networks.", "video", "", "Medium", 16, listOf("Explain router functions", "Consult routing tables"), "Routers inspect destination IP headers to route packets across distinct subnetworks.", listOf(createQuestion("q1", "What device connects separate networks?", listOf("Router", "Switch", "Hub"), 0, "Routers connect separate networks."))),
                SeedTopicData("TCP vs UDP Transport Protocols", "Compare reliable TCP handshake with fast UDP streaming.", "text", "", "Medium", 14, listOf("Compare TCP vs UDP", "Explain 3-way handshake"), "TCP provides reliable connection-oriented delivery; UDP provides fast connectionless transmission.", listOf(createQuestion("q1", "Which protocol guarantees packet delivery?", listOf("TCP", "UDP", "IP"), 0, "TCP guarantees delivery."))),
                SeedTopicData("DNS (Domain Name System)", "Learn domain resolution, A records, CNAME, and root servers.", "video", "", "Easy", 12, listOf("Explain DNS lookup", "Identify DNS records"), "DNS translates human domain names into machine IP addresses.", listOf(createQuestion("q1", "What does DNS translate?", listOf("Domain names to IP addresses", "MAC to IP", "HTTP to HTTPS"), 0, "DNS translates names to IPs."))),
                SeedTopicData("DHCP & IP Auto-Configuration", "Understand automatic dynamic IP address allocation.", "text", "", "Easy", 10, listOf("Explain DORA process", "Configure DHCP scopes"), "DHCP automatically assigns dynamic IP addresses, gateways, and DNS servers to client devices.", listOf(createQuestion("q1", "What does DHCP assign?", listOf("IP addresses automatically", "MAC addresses", "Passwords"), 0, "DHCP assigns IP addresses."))),
                SeedTopicData("HTTP & HTTPS Web Protocols", "Analyze GET/POST methods, SSL/TLS encryption, and status codes.", "text", "", "Medium", 15, listOf("Understand HTTP status codes", "Explain TLS handshake"), "HTTPS encrypts HTTP web traffic using TLS certificate encryption.", listOf(createQuestion("q1", "Which HTTP port is used for secure HTTPS traffic?", listOf("443", "80", "21"), 0, "Port 443 is used for HTTPS."))),
                SeedTopicData("Network Firewalls & Packet Filtering", "Configure stateful firewalls and access control lists (ACLs).", "text", "", "Hard", 15, listOf("Configure firewall rules", "Block ports"), "Firewalls inspect incoming and outgoing traffic based on defined security policies.", listOf(createQuestion("q1", "What does a firewall filter?", listOf("Network traffic", "RAM memory", "CPU speed"), 0, "Firewalls filter network traffic."))),
                SeedTopicData("Virtual Private Networks (VPN)", "Secure communications using IPSec and WireGuard tunnels.", "text", "", "Hard", 15, listOf("Understand VPN tunnels", "Encrypt remote traffic"), "VPNs create encrypted tunnels across public networks to shield sensitive communications.", listOf(createQuestion("q1", "What does VPN provide over public internet?", listOf("Encrypted tunnel", "Faster hardware", "Free Wi-Fi"), 0, "VPN provides encrypted tunnels."))),
                SeedTopicData("Wireless Networks (Wi-Fi & WPA3)", "Master 802.11 standards, WPA2/WPA3 security, and channels.", "text", "", "Medium", 12, listOf("Understand WPA3 security", "Manage Wi-Fi channels"), "Wi-Fi uses radio frequency signals to transmit data wirelessly under 802.11 standards.", listOf(createQuestion("q1", "Which security protocol is standard for modern Wi-Fi?", listOf("WPA3", "WEP", "HTTP"), 0, "WPA3 is the latest standard."))),
                SeedTopicData("Network Troubleshooting & Tools", "Use ping, traceroute, nslookup, and Wireshark for diagnosis.", "text", "", "Hard", 18, listOf("Use ping and traceroute", "Analyze Wireshark captures"), "Command-line diagnostic utilities pinpoint connectivity stalls and packet losses.", listOf(createQuestion("q1", "Which command tests network host reachability?", listOf("ping", "dir", "cd"), 0, "ping tests reachability.")))
            )
            "Systems Engineering" -> listOf(
                SeedTopicData("Introduction to Operating Systems", "Understand kernel roles, system calls, and user vs kernel modes.", "text", "", "Easy", 10, listOf("Define OS kernel", "Explain system calls"), "The Operating System manages hardware resources and provides execution environments for software.", listOf(createQuestion("q1", "What is the core of an OS?", listOf("Kernel", "Shell", "Compiler"), 0, "Kernel is the OS core."))),
                SeedTopicData("Process Management & PCB", "Study process states, process control blocks, and context switches.", "text", "", "Easy", 12, listOf("Understand process states", "Explain PCB role"), "A process is a program in execution containing dedicated memory segments and PCB state.", listOf(createQuestion("q1", "What structure stores process state?", listOf("Process Control Block (PCB)", "Page Table", "Inode"), 0, "PCB stores process state."))),
                SeedTopicData("Thread Concurrency & Multithreading", "Differentiate processes vs threads and shared memory space.", "video", "", "Medium", 15, listOf("Compare processes vs threads", "Manage concurrency"), "Threads are lightweight execution units within a process sharing heap memory.", listOf(createQuestion("q1", "What do threads in the same process share?", listOf("Memory space", "Process ID", "CPU cores exclusively"), 0, "Threads share memory space."))),
                SeedTopicData("CPU Scheduling Algorithms", "Analyze FCFS, SJF, Priority, and Round Robin scheduling.", "interactive game", "", "Medium", 18, listOf("Calculate turnaround time", "Compare Round Robin"), "CPU schedulers allocate processor time to ready processes to optimize throughput.", listOf(createQuestion("q1", "Which scheduler uses fixed time slices?", listOf("Round Robin", "FCFS", "SJF"), 0, "Round Robin uses time slices."))),
                SeedTopicData("Process Synchronization & Race Conditions", "Prevent race conditions using mutexes and semaphores.", "text", "", "Hard", 18, listOf("Solve race conditions", "Use Mutexes & Semaphores"), "Synchronization mechanisms protect critical section code from concurrent modification.", listOf(createQuestion("q1", "What protects a critical section from race conditions?", listOf("Mutex / Lock", "Loop", "Interrupt"), 0, "Mutex protects critical section."))),
                SeedTopicData("Deadlocks & Coffman Conditions", "Understand Mutual Exclusion, Hold & Wait, No Preemption, Circular Wait.", "video", "", "Hard", 18, listOf("Identify 4 deadlock conditions", "Prevent deadlocks"), "Deadlock occurs when processes block indefinitely waiting for resources held by each other.", listOf(createQuestion("q1", "How many Coffman conditions must hold for deadlock?", listOf("4", "2", "7"), 0, "4 conditions must hold."))),
                SeedTopicData("Memory Management & Paging", "Understand physical RAM allocation, virtual memory, and page tables.", "text", "", "Medium", 15, listOf("Explain paging", "Map page tables"), "Paging divides memory into fixed-size frames to eliminate external fragmentation.", listOf(createQuestion("q1", "What maps virtual memory to RAM?", listOf("Page Table", "Inode", "PCB"), 0, "Page Table maps addresses."))),
                SeedTopicData("Virtual Memory & Page Faults", "Study demand paging, page replacement (FIFO, LRU), and thrashing.", "text", "", "Hard", 18, listOf("Handle page faults", "Apply LRU replacement"), "Virtual memory allows running programs larger than physical RAM via demand paging.", listOf(createQuestion("q1", "What happens when a page is missing from RAM?", listOf("Page Fault", "Kernel Crash", "Interrupt"), 0, "A Page Fault is raised."))),
                SeedTopicData("File System Architecture & Inodes", "Understand directory structures, inodes, and file allocation tables.", "text", "", "Medium", 14, listOf("Explain file allocation", "Understand Unix inodes"), "File systems organize files, directories, and metadata on storage drives.", listOf(createQuestion("q1", "What stores file metadata in Unix?", listOf("Inode", "Page Table", "Mutex"), 0, "Inode stores metadata."))),
                SeedTopicData("Storage Device Management & I/O", "Study disk scheduling (SCAN, C-LOOK) and I/O buffering.", "text", "", "Medium", 12, listOf("Understand disk scheduling", "Manage I/O queues"), "Disk scheduling algorithms optimize hard drive read/write head movement.", listOf(createQuestion("q1", "What reduces disk seek times?", listOf("Disk scheduling algorithms", "More RAM", "CPU overclocking"), 0, "Disk scheduling optimizes seek time."))),
                SeedTopicData("Device Drivers & Hardware Abstraction", "Learn HAL, interrupt handlers, and kernel modules.", "text", "", "Hard", 15, listOf("Understand device drivers", "Handle hardware interrupts"), "Device drivers translate kernel requests into hardware control commands.", listOf(createQuestion("q1", "What interfaces the kernel with hardware?", listOf("Device Driver", "Compiler", "Browser"), 0, "Device Driver interfaces hardware."))),
                SeedTopicData("System Calls & Kernel API", "Trace user-to-kernel mode transitions via system calls.", "text", "", "Hard", 15, listOf("Trace system calls", "Manage kernel interrupts"), "System calls provide controlled gates for applications to access kernel hardware services.", listOf(createQuestion("q1", "How do apps request kernel services?", listOf("System Calls", "Direct RAM access", "Global vars"), 0, "System Calls request services."))),
                SeedTopicData("Linux Kernel Architecture", "Explore monolithic kernels, modular drivers, and bash shell.", "video", "", "Medium", 16, listOf("Explore Linux kernel", "Run bash commands"), "Linux uses a monolithic kernel with dynamically loadable kernel modules.", listOf(createQuestion("q1", "What type of kernel does Linux use?", listOf("Monolithic", "Microkernel", "Hybrid"), 0, "Linux uses a monolithic kernel."))),
                SeedTopicData("OS Security & User Permissions", "Manage Unix file permissions (chmod, chown) and sandboxing.", "text", "", "Medium", 12, listOf("Set chmod permissions", "Understand user IDs"), "Access control lists restrict file read, write, and execute permissions by user roles.", listOf(createQuestion("q1", "Which command alters Unix file permissions?", listOf("chmod", "chown", "ls"), 0, "chmod alters permissions."))),
                SeedTopicData("Virtualization & Hypervisors", "Learn Type 1 vs Type 2 hypervisors and containerization.", "text", "", "Hard", 18, listOf("Compare Type 1 vs Type 2", "Understand containers"), "Hypervisors virtualize physical hardware to run multiple guest operating systems.", listOf(createQuestion("q1", "What runs directly on bare metal hardware?", listOf("Type 1 Hypervisor", "Type 2 Hypervisor", "Browser"), 0, "Type 1 runs on bare metal.")))
            )
            else -> listOf( // Security
                SeedTopicData("Introduction to Cybersecurity", "Master the CIA Triad (Confidentiality, Integrity, Availability).", "text", "", "Easy", 10, listOf("Explain CIA Triad", "Identify security vectors"), "Cybersecurity protects data, networks, and applications from malicious attacks.", listOf(createQuestion("q1", "What does 'I' in CIA triad stand for?", listOf("Integrity", "Identity", "Inspection"), 0, "Integrity ensures data accuracy."))),
                SeedTopicData("Cyber Threats & Malware Types", "Recognize viruses, worms, Trojans, ransomware, and spyware.", "video", "", "Easy", 12, listOf("Identify malware types", "Mitigate infection"), "Malware includes malicious software engineered to compromise computing systems.", listOf(createQuestion("q1", "What malware encrypts files demanding payment?", listOf("Ransomware", "Trojan", "Adware"), 0, "Ransomware demands ransom."))),
                SeedTopicData("Social Engineering & Phishing", "Identify phishing emails, spear phishing, and pretexting attacks.", "interactive game", "", "Easy", 12, listOf("Spot phishing emails", "Verify URLs"), "Social engineering manipulates human trust to steal credentials or sensitive data.", listOf(createQuestion("q1", "What attack tricks users via fake emails?", listOf("Phishing", "DDoS", "Buffer Overflow"), 0, "Phishing uses fake communications."))),
                SeedTopicData("Authentication & Password Security", "Implement Multi-Factor Authentication (MFA) and hashing.", "text", "", "Easy", 10, listOf("Enforce strong passwords", "Configure MFA"), "MFA verifies identity using passwords, biometric factors, or security tokens.", listOf(createQuestion("q1", "What does MFA require?", listOf("Two or more factors", "Password only", "Username only"), 0, "MFA requires multiple factors."))),
                SeedTopicData("Principle of Least Privilege & RBAC", "Enforce Role-Based Access Control in enterprise systems.", "text", "", "Medium", 12, listOf("Apply Least Privilege", "Configure RBAC"), "Least Privilege restricts account access rights strictly to required job duties.", listOf(createQuestion("q1", "What does Least Privilege minimize?", listOf("Unauthorized access risk", "Network speed", "Disk space"), 0, "It minimizes security risks."))),
                SeedTopicData("Symmetric vs Asymmetric Encryption", "Compare AES secret-key encryption with RSA public-key crypto.", "video", "", "Medium", 16, listOf("Compare AES vs RSA", "Understand public keys"), "Symmetric encryption uses one secret key; asymmetric encryption uses public/private pairs.", listOf(createQuestion("q1", "Which encryption uses a single shared key?", listOf("Symmetric", "Asymmetric", "Hashing"), 0, "Symmetric uses a shared key."))),
                SeedTopicData("Cryptographic Hash Functions", "Learn MD5, SHA-256, salting, and one-way hashing integrity.", "text", "", "Medium", 14, listOf("Understand hash functions", "Salt passwords"), "Cryptographic hash functions generate unique fixed-length signatures from input data.", listOf(createQuestion("q1", "Is cryptographic hashing reversible?", listOf("No (one-way)", "Yes", "Depends"), 0, "Hashing is strictly one-way."))),
                SeedTopicData("Network Security & Firewalls", "Deploy intrusion detection systems (IDS) and packet filters.", "text", "", "Medium", 14, listOf("Configure IDS/IPS", "Filter network traffic"), "Intrusion Detection Systems monitor network traffic for malicious signatures.", listOf(createQuestion("q1", "What does IDS stand for?", listOf("Intrusion Detection System", "Internet Data Security"), 0, "Intrusion Detection System."))),
                SeedTopicData("Web Security & OWASP Top 10", "Understand SQL Injection, XSS, and CSRF vulnerabilities.", "video", "", "Hard", 18, listOf("Identify OWASP Top 10", "Prevent XSS attacks"), "OWASP documents the top critical security risks facing web applications.", listOf(createQuestion("q1", "What does XSS stand for?", listOf("Cross-Site Scripting", "Xml System Security"), 0, "Cross-Site Scripting."))),
                SeedTopicData("Secure Sockets Layer (SSL) & TLS", "Understand public key infrastructure (PKI) and SSL certificates.", "text", "", "Medium", 15, listOf("Explain SSL certificate authority", "Trace TLS handshake"), "SSL/TLS encrypts browser communication channels to protect transmitted data.", listOf(createQuestion("q1", "What validates server identity in HTTPS?", listOf("SSL/TLS Certificate", "Cookie", "Router"), 0, "SSL Certificates validate identity."))),
                SeedTopicData("Vulnerability Assessment & Scanning", "Run Nmap and Nessus security audit scanners.", "text", "", "Hard", 16, listOf("Run port scans", "Identify open ports"), "Vulnerability scanners detect unpatched software versions and open network ports.", listOf(createQuestion("q1", "Which tool is standard for network port scanning?", listOf("Nmap", "Notepad", "Excel"), 0, "Nmap is standard."))),
                SeedTopicData("Penetration Testing & Ethical Hacking", "Follow Reconnaissance, Scanning, Exploitation, and Reporting phases.", "text", "", "Hard", 20, listOf("Understand pentest phases", "Document findings"), "Ethical hackers simulate attacks to discover and remediate security vulnerabilities.", listOf(createQuestion("q1", "What is the first phase of penetration testing?", listOf("Reconnaissance", "Exploitation", "Reporting"), 0, "Reconnaissance gathers info."))),
                SeedTopicData("Wireless Security (WPA2 vs WPA3)", "Prevent rogue access points and Wi-Fi eavesdropping.", "text", "", "Medium", 12, listOf("Secure Wi-Fi networks", "Prevent ARP spoofing"), "WPA3 safeguards wireless communications against dictionary attacks.", listOf(createQuestion("q1", "Which Wi-Fi protocol replaces WPA2?", listOf("WPA3", "WEP", "WPA1"), 0, "WPA3 replaces WPA2."))),
                SeedTopicData("Incident Response & Forensics", "Follow Preparation, Detection, Containment, Eradication, Recovery.", "text", "", "Hard", 18, listOf("Contain security breaches", "Preserve digital evidence"), "Incident response plans minimize damage when security breaches occur.", listOf(createQuestion("q1", "What is the first step when a breach is detected?", listOf("Containment", "Format hard drive", "Ignore"), 0, "Containment prevents spread."))),
                SeedTopicData("Zero Trust Architecture & Security Policies", "Implement continuous verification and micro-segmentation.", "text", "", "Hard", 15, listOf("Implement Zero Trust", "Enforce security policies"), "Zero Trust assumes no implicit trust inside or outside the network perimeter.", listOf(createQuestion("q1", "What is the core principle of Zero Trust?", listOf("Never trust, always verify", "Trust internal network", "Allow all traffic"), 0, "Never trust, always verify.")))
            )
        }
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