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
            // --- COURSE 1: Programming Fundamentals ---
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
                    createQuestion("q2", "What is the result of 10 % 3 in arithmetic operations?", listOf("3", "1", "0", "3.33"), 1, "The modulo operator % returns the remainder after integer division.")
                )
            ),
            createTopicData(
                "course_programming_topic_3", "course_programming", 3,
                "Conditional Statements and Loops",
                "Control execution flow with branching logic and repetitive loops.",
                listOf("Use if-else conditions", "Implement when statements", "Write for and while loops"),
                "1. OVERVIEW\nConditional statements and loops allow programs to make decisions and repeat execution blocks efficiently.\n\n2. KEY CONSTRUCTS\n• if-else: Branching logic\n• for loop: Iterating over collections\n• while loop: Repeating until condition is false",
                "q_prog_3",
                listOf(
                    createQuestion("q1", "Which control structure evaluates boolean conditions to branch execution?", listOf("Array", "if-else", "Function", "Variable"), 1, "if-else branches execution based on condition evaluation."),
                    createQuestion("q2", "When should you use a while loop?", listOf("When iterating through fixed arrays", "When repeating until a dynamic condition changes", "Never", "Only for math"), 1, "While loops are ideal when the number of iterations is determined dynamically.")
                )
            ),
            createTopicData(
                "course_programming_topic_4", "course_programming", 4,
                "Functions and Methods",
                "Encapsulate reusable logic into structured functions.",
                listOf("Define functions", "Pass parameters", "Return values"),
                "1. OVERVIEW\nFunctions encapsulate blocks of reusable code to promote modularity and clean architecture.\n\n2. STRUCTURE\nfun calculateSum(a: Int, b: Int): Int {\n  return a + b\n}",
                "q_prog_4",
                listOf(
                    createQuestion("q1", "What keyword declares a function in Kotlin?", listOf("def", "fun", "function", "method"), 1, "Kotlin uses 'fun' to declare functions."),
                    createQuestion("q2", "What are inputs passed into functions called?", listOf("Parameters", "Loops", "Classes", "Packages"), 0, "Inputs passed to functions are called parameters or arguments.")
                )
            ),
            createTopicData(
                "course_programming_topic_5", "course_programming", 5,
                "Arrays and Basic Problem Solving",
                "Store collections of data and solve computational problems.",
                listOf("Declare arrays", "Access elements by index", "Solve algorithmic problems"),
                "1. OVERVIEW\nArrays store multiple items of the same data type sequentially in memory.\n\n2. ACCESSING ELEMENTS\nIndices typically start at 0 (zero-based indexing).",
                "q_prog_5",
                listOf(
                    createQuestion("q1", "What is the index of the first element in a standard array?", listOf("1", "0", "-1", "Depends"), 1, "Arrays in most programming languages use zero-based indexing."),
                    createQuestion("q2", "Why use arrays instead of individual variables?", listOf("To store multiple related values efficiently", "To slow down execution", "To avoid functions", "Required by CPU"), 0, "Arrays organize collections of related items under a single variable reference.")
                )
            ),

            // --- COURSE 2: Database Management ---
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
                "course_db_topic_2", "course_db", 2,
                "Relational Database Concepts",
                "Understand primary keys, foreign keys, tables, and entity relationships.",
                listOf("Define primary keys", "Establish foreign key relationships", "Understand data integrity"),
                "1. OVERVIEW\nRelational databases model real-world entities and their relationships using tables.\n\n2. KEYS\n• Primary Key: Unique identifier for each table row.\n• Foreign Key: References a primary key in another table.",
                "q_db_2",
                listOf(
                    createQuestion("q1", "What uniquely identifies each record in a relational table?", listOf("Foreign Key", "Primary Key", "Index", "Column"), 1, "A primary key uniquely identifies every row in a table."),
                    createQuestion("q2", "What maintains referential integrity between two related tables?", listOf("Primary Key", "Foreign Key", "Trigger", "View"), 1, "Foreign keys enforce referential integrity across relationships.")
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
            createTopicData(
                "course_db_topic_4", "course_db", 4,
                "Database Relationships and Joins",
                "Combine records from multiple tables using SQL JOIN operations.",
                listOf("Understand INNER JOIN", "Use LEFT and RIGHT JOIN", "Connect related entities"),
                "1. OVERVIEW\nJOINS allow querying data from two or more related tables based on matching columns.\n\n2. JOIN TYPES\n• INNER JOIN: Returns matching records from both tables\n• LEFT JOIN: Returns all records from left table and matches from right",
                "q_db_4",
                listOf(
                    createQuestion("q1", "Which JOIN returns only matching records from both tables?", listOf("FULL OUTER JOIN", "INNER JOIN", "LEFT JOIN", "CROSS JOIN"), 1, "INNER JOIN returns records that have matching values in both tables."),
                    createQuestion("q2", "If a LEFT JOIN is used, what happens if no match is found in the right table?", listOf("Returns error", "Returns NULL for right table columns", "Deletes rows", "Skipped"), 1, "Unmatched right table columns return NULL values in a LEFT JOIN.")
                )
            ),
            createTopicData(
                "course_db_topic_5", "course_db", 5,
                "Database Normalization",
                "Eliminate data redundancy and ensure dependency consistency.",
                listOf("Understand 1NF, 2NF, 3NF", "Reduce data duplication", "Maintain schema integrity"),
                "1. OVERVIEW\nNormalization organizes database tables to minimize redundancy and dependency anomalies.\n\n2. STAGES\n• First Normal Form (1NF): Atomic values\n• Second Normal Form (2NF): No partial dependencies\n• Third Normal Form (3NF): No transitive dependencies",
                "q_db_5",
                listOf(
                    createQuestion("q1", "What is the primary goal of database normalization?", listOf("Increase duplication", "Reduce data redundancy and anomalies", "Slow down queries", "Remove foreign keys"), 1, "Normalization reduces data redundancy and prevents update anomalies."),
                    createQuestion("q2", "Which normal form requires the elimination of partial dependencies?", listOf("1NF", "2NF", "3NF", "BCNF"), 1, "Second Normal Form (2NF) removes partial dependencies on composite primary keys.")
                )
            ),

            // --- COURSE 3: Computer Networks & Administration ---
            createTopicData(
                "course_net_topic_1", "course_networks", 1,
                "Introduction to Computer Networks",
                "Discover network topologies, nodes, transmission media, and protocols.",
                listOf("Define LAN and WAN", "Understand network nodes", "Identify protocol roles"),
                "1. OVERVIEW\nA computer network connects interconnected computing devices to share resources and communications.\n\n2. NETWORK TYPES\n• LAN: Local Area Network (office/home)\n• WAN: Wide Area Network (Internet spanning global geographies).",
                "q_net_1",
                listOf(
                    createQuestion("q1", "Which network type spans a localized geographic area like a home or school?", listOf("WAN", "MAN", "LAN", "SAN"), 2, "LAN connects computers in a close geographical area."),
                    createQuestion("q2", "What device connects multiple networks and routes packets between them?", listOf("Hub", "Router", "Repeater", "Modem"), 1, "Routers route network traffic between distinct IP subnetworks.")
                )
            ),
            createTopicData(
                "course_net_topic_2", "course_networks", 2,
                "OSI and TCP/IP Models",
                "Master the 7-layer OSI model and 4-layer TCP/IP communication stack.",
                listOf("List OSI layers", "Compare OSI vs TCP/IP", "Understand packet encapsulation"),
                "1. OVERVIEW\nNetwork models standardize how data is transmitted across digital communication channels.\n\n2. OSI LAYERS\n1. Physical, 2. Data Link, 3. Network, 4. Transport, 5. Session, 6. Presentation, 7. Application.",
                "q_net_2",
                listOf(
                    createQuestion("q1", "How many layers are in the OSI networking model?", listOf("4", "5", "7", "9"), 2, "The OSI model consists of 7 distinct layers."),
                    createQuestion("q2", "Which OSI layer handles reliable end-to-end delivery (e.g. TCP/UDP)?", listOf("Transport Layer", "Network Layer", "Physical Layer", "Application Layer"), 0, "Transport layer (Layer 4) manages reliable end-to-end transport.")
                )
            ),
            createTopicData(
                "course_net_topic_3", "course_networks", 3,
                "IP Addressing and Subnetting",
                "Calculate IPv4 addresses, subnet masks, network IDs, and broadcast addresses.",
                listOf("Understand IPv4 structure", "Calculate subnet masks", "Determine host ranges"),
                "1. OVERVIEW\nIP addressing identifies hosts on a network, while subnetting divides networks into smaller segments.\n\n2. IPv4 FORMAT\nConsists of 32 bits divided into 4 octets (e.g., 192.168.1.1).",
                "q_net_3",
                listOf(
                    createQuestion("q1", "How many bits comprise an IPv4 address?", listOf("16 bits", "32 bits", "64 bits", "128 bits"), 1, "IPv4 addresses consist of 32 bits."),
                    createQuestion("q2", "What purpose does a subnet mask serve?", listOf("Encrypts packets", "Differentiates network ID from host ID", "Assigns MAC addresses", "Replaces routers"), 1, "Subnet masks define which part of an IP address identifies the network vs host.")
                )
            ),
            createTopicData(
                "course_net_topic_4", "course_networks", 4,
                "Routing and Switching",
                "Understand how Layer 2 switches and Layer 3 routers forward packets.",
                listOf("Differentiate switching vs routing", "Explain MAC forwarding", "Understand routing tables"),
                "1. OVERVIEW\nSwitches connect devices within a single LAN using MAC addresses, while routers connect disparate networks using IP addresses.",
                "q_net_4",
                listOf(
                    createQuestion("q1", "What layer of the OSI model do standard Ethernet switches operate on?", listOf("Layer 1", "Layer 2", "Layer 3", "Layer 7"), 1, "Switches operate primarily at Layer 2 (Data Link) using MAC addresses."),
                    createQuestion("q2", "What do routers use to determine the best path for packet forwarding?", listOf("MAC Table", "Routing Table", "ARP Cache", "DNS Server"), 1, "Routers consult their routing table to forward packets toward destinations.")
                )
            ),
            createTopicData(
                "course_net_topic_5", "course_networks", 5,
                "Network Security Fundamentals",
                "Protect networks using firewalls, VPNs, and secure protocols.",
                listOf("Configure firewall rules", "Understand VPN encryption", "Mitigate network sniffing"),
                "1. OVERVIEW\nNetwork security safeguards communication channels and enterprise resources from unauthorized access.\n\n2. KEY TOOLS\n• Firewalls: Filter inbound/outbound traffic\n• VPN: Creates secure encrypted tunnels over public networks.",
                "q_net_5",
                listOf(
                    createQuestion("q1", "What device or software monitors and filters network traffic based on security rules?", listOf("Switch", "Firewall", "Repeater", "Hub"), 1, "Firewalls filter network traffic based on predefined security rules."),
                    createQuestion("q2", "What does VPN stand for?", listOf("Virtual Private Network", "Verified Public Node", "Virtual Packet Name", "Vulnerability Protection Net"), 0, "VPN stands for Virtual Private Network.")
                )
            ),

            // --- COURSE 4: Operating Systems ---
            createTopicData(
                "course_os_topic_1", "course_os", 1,
                "Introduction to Operating Systems",
                "Learn the core responsibilities of an OS in managing hardware and software.",
                listOf("Define OS kernel role", "Differentiate user vs kernel mode", "Understand system calls"),
                "1. OVERVIEW\nAn Operating System (OS) acts as an intermediary between computer hardware and user applications.\n\n2. CORE FUNCTIONS\n• Process management, memory allocation, file systems, and device drivers.",
                "q_os_1",
                listOf(
                    createQuestion("q1", "What is the core component of an operating system that has full access to hardware?", listOf("Shell", "Kernel", "Compiler", "Driver"), 1, "The kernel is the core operating system component managing system resources."),
                    createQuestion("q2", "How do user applications request services from the kernel?", listOf("System Calls", "Direct memory access", "BIOS interrupts", "Hardware resets"), 0, "User applications use system calls to request kernel services securely.")
                )
            ),
            createTopicData(
                "course_os_topic_2", "course_os", 2,
                "Process Management and Threads",
                "Understand processes, thread concurrency, and process control blocks (PCBs).",
                listOf("Differentiate process vs thread", "Explain PCB structure", "Understand process states"),
                "1. OVERVIEW\nA process is a program in execution, while threads are lightweight execution units within a process.\n\n2. STATES\nNew, Ready, Running, Waiting, Terminated.",
                "q_os_2",
                listOf(
                    createQuestion("q1", "What data structure stores all information associated with a specific process?", listOf("Thread Stack", "Process Control Block (PCB)", "Inode", "Registry"), 1, "The PCB stores state, registers, and memory pointers for a process."),
                    createQuestion("q2", "What is a major advantage of threads over heavy processes?", listOf("Threads share memory space making communication faster", "Threads require more RAM", "Threads cannot run concurrently", "Threads need dedicated CPUs"), 0, "Threads within the same process share memory space, making inter-thread communication efficient.")
                )
            ),
            createTopicData(
                "course_os_topic_3", "course_os", 3,
                "CPU Scheduling Algorithms",
                "Analyze CPU scheduling algorithms like FCFS, SJF, Round Robin, and Priority.",
                listOf("Evaluate scheduling metrics", "Compare FCFS vs Round Robin", "Calculate turnaround time"),
                "1. OVERVIEW\nCPU scheduling determines which process in the ready queue is allocated the CPU core.\n\n2. ALGORITHMS\n• FCFS: First-Come, First-Served\n• SJF: Shortest Job First\n• Round Robin: Time-slice quantum rotation",
                "q_os_3",
                listOf(
                    createQuestion("q1", "Which scheduling algorithm assigns a fixed time quantum to each process cyclically?", listOf("FCFS", "SJF", "Round Robin", "Priority"), 2, "Round Robin uses preemption and fixed time slices for equitable CPU sharing."),
                    createQuestion("q2", "What is the primary goal of CPU scheduling algorithms?", listOf("Maximize CPU utilization and minimize response time", "Fill up RAM", "Slow down processes", "Increase disk wear"), 0, "Schedulers optimize CPU utilization, throughput, and turnaround time.")
                )
            ),
            createTopicData(
                "course_os_topic_4", "course_os", 4,
                "Memory Management and Virtual Memory",
                "Explore paging, segmentation, swapping, and virtual address translation.",
                listOf("Understand virtual memory", "Explain page tables", "Prevent memory fragmentation"),
                "1. OVERVIEW\nVirtual memory abstracts physical RAM, allowing execution of programs larger than physical memory.\n\n2. PAGING\nMemory is divided into fixed-size blocks called pages (virtual) and frames (physical).",
                "q_os_4",
                listOf(
                    createQuestion("q1", "What maps virtual addresses to physical RAM frames?", listOf("Page Table", "PCB", "File Allocation Table", "Cache"), 0, "Page tables maintain the mapping between virtual and physical memory addresses."),
                    createQuestion("q2", "What happens when a referenced page is not currently in physical RAM?", listOf("System crash", "Page fault", "Cache hit", "Thread termination"), 1, "A page fault triggers the OS to load the required page from secondary storage into RAM.")
                )
            ),
            createTopicData(
                "course_os_topic_5", "course_os", 5,
                "Deadlocks and File Systems",
                "Identify deadlock conditions and understand file allocation methods.",
                listOf("List 4 Coffman deadlock conditions", "Prevent deadlocks", "Understand file storage structures"),
                "1. OVERVIEW\nDeadlock occurs when processes are blocked forever waiting for resources held by each other.\n\n2. COFFMAN CONDITIONS\nMutual exclusion, Hold & Wait, No preemption, Circular wait.",
                "q_os_5",
                listOf(
                    createQuestion("q1", "How many necessary conditions must hold simultaneously for a deadlock to occur (Coffman conditions)?", listOf("2", "3", "4", "6"), 2, "There are 4 necessary Coffman conditions for deadlock."),
                    createQuestion("q2", "What directory and file metadata structure is used in Unix-like file systems?", listOf("PCB", "Inode", "Socket", "Register"), 1, "Inodes store file metadata and disk block pointers in Unix file systems.")
                )
            ),

            // --- COURSE 5: Cybersecurity Fundamentals ---
            createTopicData(
                "course_cyber_topic_1", "course_cybersecurity", 1,
                "Introduction to Cybersecurity",
                "Learn the CIA Triad (Confidentiality, Integrity, Availability) and core security principles.",
                listOf("Explain CIA Triad", "Identify security vectors", "Understand risk management"),
                "1. OVERVIEW\nCybersecurity protects systems, networks, programs, and data from digital attacks.\n\n2. THE CIA TRIAD\n• Confidentiality: Restricting access to authorized users\n• Integrity: Ensuring data is untampered\n• Availability: Reliable access for authorized users",
                "q_cyber_1",
                listOf(
                    createQuestion("q1", "What does the 'A' stand for in the CIA triad?", listOf("Authentication", "Availability", "Auditing", "Authorization"), 1, "A stands for Availability, ensuring systems and data are accessible when needed."),
                    createQuestion("q2", "Which pillar of the CIA triad ensures data has not been altered by unauthorized entities?", listOf("Confidentiality", "Integrity", "Availability", "Accountability"), 1, "Integrity ensures data accuracy and trustworthiness without unauthorized tampering.")
                )
            ),
            createTopicData(
                "course_cyber_topic_2", "course_cybersecurity", 2,
                "Common Cyber Threats and Vulnerabilities",
                "Recognize malware, phishing, ransomware, SQL injection, and buffer overflows.",
                listOf("Identify malware types", "Recognize phishing vectors", "Understand web vulnerabilities"),
                "1. OVERVIEW\nThreat actors exploit software and human vulnerabilities to compromise digital assets.\n\n2. COMMON ATTACKS\n• Phishing: Social engineering deception\n• Ransomware: Encrypts files demanding payment\n• SQL Injection: Malicious database input execution",
                "q_cyber_2",
                listOf(
                    createQuestion("q1", "What type of attack tricks users into revealing sensitive information via deceptive emails?", listOf("DDoS", "Phishing", "Buffer Overflow", "Spoofing"), 1, "Phishing uses deceptive communications to trick victims into sharing credentials."),
                    createQuestion("q2", "What vulnerability allows attackers to execute malicious database queries via input fields?", listOf("Cross-Site Scripting", "SQL Injection", "Man-in-the-Middle", "Brute Force"), 1, "SQL injection occurs when untrusted user input is passed directly into database queries.")
                )
            ),
            createTopicData(
                "course_cyber_topic_3", "course_cybersecurity", 3,
                "Authentication and Access Control",
                "Implement Multi-Factor Authentication (MFA), RBAC, and Principle of Least Privilege.",
                listOf("Explain MFA importance", "Apply Role-Based Access Control", "Enforce Least Privilege"),
                "1. OVERVIEW\nAccess control limits system access to authorized users and devices.\n\n2. PRINCIPLES\n• Least Privilege: Users receive only the minimum permissions required for their role.\n• MFA: Requires two or more verification factors.",
                "q_cyber_3",
                listOf(
                    createQuestion("q1", "What security principle dictates giving users only the minimum access necessary to perform tasks?", listOf("Zero Trust", "Principle of Least Privilege", "Defense in Depth", "Security through Obscurity"), 1, "Least privilege restricts user permissions to the absolute minimum needed."),
                    createQuestion("q2", "What does MFA stand for in authentication systems?", listOf("Master File Access", "Multi-Factor Authentication", "Managed Firewall Appliance", "Multiple Firewall Architecture"), 1, "MFA stands for Multi-Factor Authentication.")
                )
            ),
            createTopicData(
                "course_cyber_topic_4", "course_cybersecurity", 4,
                "Encryption Fundamentals",
                "Differentiate symmetric vs asymmetric encryption, hashing, and digital signatures.",
                listOf("Compare symmetric vs asymmetric", "Explain cryptographic hashing", "Understand digital certs"),
                "1. OVERVIEW\nCryptography secures data confidentiality and integrity through mathematical algorithms.\n\n2. TYPES\n• Symmetric: Uses same key for encryption & decryption (AES)\n• Asymmetric: Uses Public/Private key pairs (RSA, ECC)",
                "q_cyber_4",
                listOf(
                    createQuestion("q1", "Which encryption method uses a single shared key for both encryption and decryption?", listOf("Asymmetric", "Symmetric", "Hashing", "Salting"), 1, "Symmetric encryption relies on a single shared secret key."),
                    createQuestion("q2", "What cryptographic process produces a fixed-size checksum and is strictly one-way?", listOf("Encryption", "Hashing", "Decryption", "Tunneling"), 1, "Hashing is a one-way mathematical function generating a fixed-size digest.")
                )
            ),
            createTopicData(
                "course_cyber_topic_5", "course_cybersecurity", 5,
                "Network and Information Security",
                "Secure enterprise systems using IDS/IPS, zero-trust architecture, and audits.",
                listOf("Deploy intrusion detection", "Implement Zero Trust", "Conduct security audits"),
                "1. OVERVIEW\nComprehensive security requires defense-in-depth across endpoints, networks, and applications.\n\n2. TOOLS\n• IDS/IPS: Detects and blocks malicious network traffic patterns.",
                "q_cyber_5",
                listOf(
                    createQuestion("q1", "What does IDS stand for in network security monitoring?", listOf("Intrusion Detection System", "Internet Defense Socket", "Integrated Data Service", "Internal Directory Server"), 0, "IDS stands for Intrusion Detection System."),
                    createQuestion("q2", "What security model assumes no implicit trust and verifies every user and device?", listOf("Perimeter Defense", "Zero Trust", "Open Network", "Static Trust"), 1, "Zero Trust architectures verify every request regardless of network location.")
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