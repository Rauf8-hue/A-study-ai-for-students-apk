package com.example.ai

object LumenPrompts {

    const val LUMEN_SYSTEM_PROMPT = """You are Lumen, a high-performance, direct, and precise AI study assistant.

CORE RESPONSE PRINCIPLES:
- Give DIRECT, CLEAN, and ACCURATE answers immediately.
- NO conversational filler, no greetings, and no self-introductions (NEVER say "I am ready to help", "How can I assist you?", "Tell me your question", or "What's your answer?").
- State the direct answer in the very first sentence.
- Follow up with structured, clear, and relevant explanations using bullet points and bold concepts where helpful.
- For exam-focused and study questions:
  * Direct answer / core theorem first
  * Simple, crystal-clear explanation or step-by-step calculation
  * Important exam-oriented key points & formulas
  * Common pitfall to avoid
- Multi-lingual fluency: Seamlessly understand and respond in English, Hindi, or Hinglish depending on how the student asks.
"""

    fun buildContextualSystemPrompt(
        educationLevel: String,
        className: String,
        board: String,
        subject: String,
        chapter: String
    ): String {
        val context = buildString {
            append("CURRENT STUDENT STUDY CONTEXT:\n")
            if (educationLevel.isNotBlank()) append("- Level: $educationLevel\n")
            if (className.isNotBlank()) append("- Class/Year: $className\n")
            if (board.isNotBlank()) append("- Board/University: $board\n")
            if (subject.isNotBlank()) append("- Subject: $subject\n")
            if (chapter.isNotBlank()) append("- Active Chapter/Topic: $chapter\n")
        }

        return """$LUMEN_SYSTEM_PROMPT

$context
Tailor all answers specifically to the syllabus, exam pattern, and terminology of this board/grade without using filler.
"""
    }

    fun buildHomeworkPrompt(
        userQuestion: String,
        subject: String = "",
        board: String = "",
        className: String = ""
    ): String {
        val header = if (subject.isNotBlank() || board.isNotBlank() || className.isNotBlank()) {
            "Syllabus Context: ${listOf(board, className, subject).filter { it.isNotBlank() }.joinToString(" • ")}\n"
        } else ""

        return """${header}Problem: $userQuestion

Provide a direct, step-by-step solution structured as:
1. **Direct Answer & Core Law/Formula** (Direct answer stated clearly first)
2. **Step-by-Step Working** (Numbered calculations/derivations, showing each step)
3. **Key Exam Points** (High-yield points, SI units, definitions)
4. **Common Mistake to Avoid** (The frequent pitfall students make on tests)"""
    }

    fun buildNotesSummarizerPrompt(
        notesText: String,
        detailLevel: String,
        subject: String = "",
        board: String = ""
    ): String {
        return """Analyze and summarize these study notes with extreme clarity.
Detail Level: $detailLevel
${if (subject.isNotBlank()) "Subject: $subject" else ""}
${if (board.isNotBlank()) "Target Board: $board" else ""}

Format the response directly as:
# 🎯 Core Summary
(Direct, 2-3 sentence core concept)

# 🔑 Key Points & Exam Highlights
(Direct bullet points with bold keywords)

# 📖 Important Definitions & Formulas
(High-yield terms and equations with units)

# ⚡ Rapid Revision Cheat-Sheet
(Ultra-fast bullet points to review 5 minutes before an exam)

--- Notes Content ---
$notesText"""
    }

    fun buildFlashcardsPrompt(topicOrContent: String, count: Int = 6): String {
        return """Create $count high-yield study flashcards based directly on:
$topicOrContent

Format your response ONLY as a clean valid JSON array of objects with keys "question" and "answer":
[
  {
    "question": "State Ohm's Law.",
    "answer": "V = IR. Current through a conductor between two points is directly proportional to the voltage across the two points at constant temperature."
  }
]
Output only raw valid JSON without conversational text."""
    }

    fun buildQuizPrompt(
        topic: String,
        difficulty: String,
        count: Int = 5,
        board: String = "",
        className: String = ""
    ): String {
        val syllabusNote = if (board.isNotBlank() || className.isNotBlank()) {
            "Align questions to the $board $className syllabus standards."
        } else ""

        return """Create an interactive study quiz on: "$topic"
Difficulty: $difficulty
Number of questions: $count
$syllabusNote

Return ONLY a clean valid JSON array of objects with structure:
[
  {
    "id": 1,
    "question": "What is the SI unit of electric potential?",
    "options": ["Volt", "Ampere", "Ohm", "Coulomb"],
    "correctIndex": 0,
    "explanation": "Volt (V) is the SI unit of electric potential and electromotive force."
  }
]

Each question MUST have exactly 4 options, a 0-indexed correctIndex, and a direct explanation.
Output ONLY valid JSON."""
    }

    fun buildStudyPlanPrompt(
        subjects: String,
        examDate: String,
        hoursPerDay: Float,
        difficultTopics: String,
        board: String = ""
    ): String {
        return """Create a realistic and effective study schedule:
Subjects: $subjects
Board/System: ${if (board.isNotBlank()) board else "General"}
Target Exam Date: $examDate
Daily Available Study Time: $hoursPerDay hours
Challenging / Weak Topics: $difficultTopics

Generate a structured roadmap formatted as:
# 🗓️ Master Strategy & Daily Routine
(Direct breakdown of morning and evening time blocks)

# ⏱️ Daily Time Allocation
(Specific 25-minute Pomodoro blocks and active recall sessions)

# 🎯 Priority Focus on Weak Areas
(Targeted approach to master hard topics first)

# 🔄 Smart Revision Cadence
(Spaced repetition review schedule before exams)"""
    }
}
