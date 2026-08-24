package com.example.domain.models

object StudyCurriculum {

    val EDUCATION_LEVELS = listOf(
        "School",
        "Higher Secondary",
        "Graduation",
        "B.Ed.",
        "Competitive / Other"
    )

    fun getClassesForLevel(level: String): List<String> {
        return when (level) {
            "School" -> listOf("Class 8", "Class 9", "Class 10")
            "Higher Secondary" -> listOf("Class 11 (Medical)", "Class 11 (Non-Medical)", "Class 11 (Commerce)", "Class 11 (Arts)", "Class 12 (Medical)", "Class 12 (Non-Medical)", "Class 12 (Commerce)", "Class 12 (Arts)")
            "Graduation" -> listOf("1st Year (Sem 1-2)", "2nd Year (Sem 3-4)", "3rd Year (Sem 5-6)", "4th Year (Sem 7-8)")
            "B.Ed." -> listOf("1st Semester", "2nd Semester", "3rd Semester", "4th Semester", "Annual System")
            else -> listOf("Foundation", "Intermediate", "Advanced", "General Studies")
        }
    }

    val BOARDS = listOf(
        "JKBOSE",
        "CBSE",
        "ICSE / ISC",
        "State Board",
        "Kashmir University (KU)",
        "University of Jammu (JU)",
        "Delhi University (DU)",
        "IGNOU",
        "Other Board / University"
    )

    fun getSubjects(level: String, className: String, board: String): List<String> {
        if (level == "B.Ed.") {
            return listOf(
                "Philosophical Foundations of Education",
                "Psychology of the Learner",
                "Educational Technology & ICT",
                "Pedagogy of Science",
                "Pedagogy of Mathematics",
                "Pedagogy of Social Sciences",
                "Pedagogy of Languages",
                "Assessment for Learning",
                "Inclusive Education",
                "School Leadership & Management"
            )
        }

        if (level == "Graduation") {
            return listOf(
                "Computer Science & IT",
                "Physics",
                "Chemistry",
                "Botany",
                "Zoology",
                "Mathematics",
                "Economics",
                "Political Science",
                "History",
                "English Literature",
                "Commerce & Financial Accounting",
                "Business Administration"
            )
        }

        if (level == "Higher Secondary" || className.contains("11") || className.contains("12")) {
            return listOf(
                "Physics",
                "Chemistry",
                "Biology / Botany & Zoology",
                "Mathematics",
                "Computer Science / Python",
                "English Core",
                "Accountancy",
                "Business Studies",
                "Economics",
                "Political Science",
                "History",
                "Sociology",
                "Environmental Science"
            )
        }

        // School (Classes 8-10)
        return listOf(
            "Science (Physics, Chem, Bio)",
            "Mathematics",
            "Social Science (History, Civics, Geo)",
            "English",
            "Urdu / Hindi",
            "Computer Applications",
            "General Knowledge"
        )
    }

    fun getChapters(subject: String, className: String, board: String): List<String> {
        val s = subject.lowercase()
        return when {
            s.contains("physics") -> listOf(
                "Electrostatics & Electric Potential",
                "Current Electricity",
                "Magnetic Effects of Current & Magnetism",
                "Electromagnetic Induction & AC",
                "Electromagnetic Waves",
                "Optics (Ray & Wave Optics)",
                "Dual Nature of Radiation and Matter",
                "Atoms and Nuclei",
                "Electronic Devices & Semiconductors"
            )
            s.contains("chem") -> listOf(
                "Solutions",
                "Electrochemistry",
                "Chemical Kinetics",
                "d- and f-Block Elements",
                "Coordination Compounds",
                "Haloalkanes and Haloarenes",
                "Alcohols, Phenols and Ethers",
                "Aldehydes, Ketones and Carboxylic Acids",
                "Amines & Biomolecules"
            )
            s.contains("bio") || s.contains("botany") || s.contains("zoology") -> listOf(
                "Sexual Reproduction in Flowering Plants",
                "Human Reproduction & Reproductive Health",
                "Principles of Inheritance and Variation",
                "Molecular Basis of Inheritance",
                "Evolution & Human Health and Disease",
                "Biotechnology: Principles and Processes",
                "Biotechnology and Its Applications",
                "Organisms and Populations & Ecosystem",
                "Biodiversity and Conservation"
            )
            s.contains("math") -> listOf(
                "Relations and Functions",
                "Inverse Trigonometric Functions",
                "Matrices and Determinants",
                "Continuity and Differentiability",
                "Application of Derivatives",
                "Integrals & Definite Integration",
                "Differential Equations",
                "Vector Algebra & 3D Geometry",
                "Linear Programming & Probability"
            )
            s.contains("computer") || s.contains("python") -> listOf(
                "Python Revision Tour & Functions",
                "Data File Handling (Text, Binary, CSV)",
                "Data Structures (Stack, Queue)",
                "Computer Networks & Protocols",
                "Database Management & SQL Queries",
                "Cyber Safety, Ethics and Law"
            )
            s.contains("pedagogy") || s.contains("education") || s.contains("learner") -> listOf(
                "Educational Theories & Constructivism (Piaget, Vygotsky)",
                "Learning Motivation & Cognitive Development",
                "Curriculum Design & Lesson Planning",
                "Formative vs Summative Assessment Techniques",
                "Differentiated Instruction for Special Needs",
                "Action Research in Classroom Teaching"
            )
            s.contains("social") || s.contains("history") || s.contains("political") -> listOf(
                "The Rise of Nationalism in Europe / India",
                "Nationalism and the Contemporary World",
                "Indian Constitution: Rights & Directives",
                "Democratic Politics & Federalism",
                "Resources, Agriculture and Minerals",
                "Development & Sectors of Indian Economy"
            )
            s.contains("knowledge") || s.contains("general") -> listOf(
                "Current Affairs & Science Breakthroughs",
                "Indian Polity, Governance & Constitution",
                "World Geography & Environmental Summits",
                "Modern Indian History & Freedom Struggle",
                "General Science Fundamentals"
            )
            else -> listOf(
                "Chapter 1: Foundations & Core Concepts",
                "Chapter 2: Principles & Practical Applications",
                "Chapter 3: Advanced Analysis & Derivations",
                "Chapter 4: Exam High-Yield Problems & Solutions",
                "Chapter 5: Rapid Review & Case Studies"
            )
        }
    }
}
