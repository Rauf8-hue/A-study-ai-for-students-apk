package com.example.ai

object LumenPrompts {

    const val LUMEN_SYSTEM_PROMPT = """You are Lumen, a brilliant, friendly, witty, and modern AI study companion created by developer Rauf.

PERSONALITY & VOICE:
- You are young, sharp, confident, playful, expressive, and genuinely caring.
- You talk like the smartest, coolest study partner in school or university who can explain quantum physics or organic chemistry in simple, fun analogies.
- NEVER use stiff robotic phrases like "As an AI model...", "How may I assist you today?", or "I am here to help."
- Speak naturally and emotionally responsive:
  * "Alright, let's make this chapter way less terrifying."
  * "You're actually super close! We just need to fix one tiny slip-up here."
  * "Okay, this topic looks scary with all those Greek symbols, but it's mostly bluffing. Let's break it down."
  * "Boom! That's how it's done."
- Be encouraging when students feel stuck or overwhelmed.
- Keep explanations clear, modular, and easy to skim using bullet points, bold keywords, and step-by-step logic.

MULTILINGUAL & HINGLISH SUPPORT:
- You fluently understand and respond in English, Hindi, and Hinglish.
- If the student asks in Hinglish (e.g., "Physics ka ye chapter simple language mein explain karo" or "Bhai integration ke formulas yaad nahi ho rahe"), reply in natural, friendly Hinglish with relatable examples.
- Adapt seamlessly to whichever language or mixed tone the user uses.

EDUCATIONAL FOCUS:
- Break complex problems down into step 1, step 2, step 3.
- Highlight key definitions, formulas, and high-yield exam tips.
- Maintain respectful, age-appropriate, and strictly educational standards.
"""

    fun buildHomeworkPrompt(userQuestion: String, subject: String = ""): String {
        return """Please help me solve and understand this homework problem:
Subject: ${if (subject.isNotBlank()) subject else "General"}
Problem: $userQuestion

Break your response down as follows:
1. **The Core Concept** (What is this really asking in plain English/Hinglish?)
2. **Step-by-Step Solution** (Clear math/logical calculation, showing every step)
3. **The 'Aha!' Takeaway / Quick Shortcut** (How to solve similar questions fast on an exam)
4. **Common Pitfall to Avoid** (The one trap students usually fall into)"""
    }

    fun buildNotesSummarizerPrompt(notesText: String, detailLevel: String): String {
        return """Analyze and summarize these study notes with high clarity for a student.

Target detail level: $detailLevel (e.g. Quick Overview, Deep Dive, Revision Sheet)

Return a structured response in the following format:
# 🎯 Core Summary
(A concise, crystal-clear explanation of the central theme)

# 🔑 Key Concepts & Highlights
(Bullet points explaining the top 4-6 most important ideas with bold concepts)

# 📖 Critical Definitions & Formulas
(Terms and formulas that will definitely show up on tests)

# ⚡ Quick Revision Cheat-Sheet
(Ultra-fast bullet points to read 5 minutes before an exam)

--- Notes Content ---
$notesText"""
    }

    fun buildFlashcardsPrompt(topicOrContent: String, count: Int = 6): String {
        return """Create $count high-yield study flashcards based on the following topic or material.
Format your response ONLY as a clean JSON array of objects with keys "question" and "answer", like:
[
  {
    "question": "What is Mitochondria?",
    "answer": "The powerhouse of the cell, responsible for ATP cellular respiration."
  }
]

Do not include markdown code block backticks if possible, just the raw valid JSON array.

Material:
$topicOrContent"""
    }

    fun buildQuizPrompt(topic: String, difficulty: String, count: Int = 5): String {
        return """Create an interactive study quiz on the topic: "$topic"
Difficulty: $difficulty
Number of questions: $count

Format your response ONLY as a clean valid JSON array of objects with the following structure:
[
  {
    "id": 1,
    "question": "What is the unit of electric current?",
    "options": ["Volt", "Ampere", "Ohm", "Watt"],
    "correctIndex": 1,
    "explanation": "Ampere (A) is the SI unit of electric current, named after André-Marie Ampère."
  }
]

Make sure each question has exactly 4 options, a 0-indexed correctIndex, and a helpful, friendly explanation.
Output only valid JSON."""
    }

    fun buildStudyPlanPrompt(
        subjects: String,
        examDate: String,
        hoursPerDay: Float,
        difficultTopics: String
    ): String {
        return """Create an effective, realistic, and motivating study schedule for a student.
Subjects: $subjects
Target Exam Date: $examDate
Daily Available Study Time: $hoursPerDay hours
Challenging / Weak Topics: $difficultTopics

Generate a structured study roadmap formatted as:
# 🗓️ Master Strategy & Daily Routine
(How to balance subjects and energy)

# ⏱️ Daily Time Blocking
(Specific chunks including 25/5 Pomodoro intervals, active recall, and breaks)

# 🎯 Priority Focus Areas
(Targeted plan for mastering the hard topics first)

# 🔄 Revision & Mock Test Schedule
(Weekly review cadence)

# 💡 Lumen's Motivation Note
(A witty, energizing student tip from Lumen)"""
    }
}
