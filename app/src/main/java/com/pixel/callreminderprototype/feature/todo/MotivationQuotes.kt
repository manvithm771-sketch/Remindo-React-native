package com.pixel.callreminderprototype.feature.todo

import com.pixel.callreminderprototype.domain.model.MotivationQuote
import kotlin.random.Random

object MotivationQuotes {
    val quotes: List<MotivationQuote> = listOf(
        MotivationQuote("Taking action is essential for success.", "Pablo Picasso"),
        MotivationQuote("You only need to take the first step.", "Martin Luther King Jr."),
        MotivationQuote("Choose long-term goals over temporary comfort.", "Abraham Lincoln"),
        MotivationQuote("Small improvements compound into big results.", "Robin Sharma"),
        MotivationQuote("Actions matter more than promises.", "Benjamin Franklin"),
        MotivationQuote("Stop waiting and keep working.", "Sam Levenson"),
        MotivationQuote("Get started instead of waiting for inspiration.", "Stephen King"),
        MotivationQuote("Use your limited time meaningfully.", "Steve Jobs"),
        MotivationQuote("Believe in your ability to make progress.", "Theodore Roosevelt"),
        MotivationQuote("The best time to begin is now.", "Chinese Proverb"),
        MotivationQuote("Hard work turns ideas into results.", "Thomas Edison"),
        MotivationQuote("Treat challenges as opportunities to improve.", "George Lorimer"),
        MotivationQuote("Knowledge becomes useful when applied.", "Bruce Lee"),
        MotivationQuote("Spend less time debating values and more time practicing them.", "Marcus Aurelius"),
        MotivationQuote("Obstacles can become part of the path forward.", "Marcus Aurelius"),
        MotivationQuote("Self-control is an important form of freedom.", "Epictetus"),
        MotivationQuote("Challenges can strengthen your thinking.", "Seneca"),
        MotivationQuote("The way you spend each day shapes your life.", "Annie Dillard"),
        MotivationQuote("Take action instead of waiting for perfect conditions.", "William Butler Yeats"),
        MotivationQuote("Self-mastery is greater than controlling others.", "Lao Tzu"),
        MotivationQuote("Use setbacks as opportunities to learn.", "Dale Carnegie"),
        MotivationQuote("Never stop questioning. Curiosity keeps your mind growing.", "Albert Einstein"),
        MotivationQuote("Take thoughtful risks and have the courage to try.", "Ratan Tata"),
        MotivationQuote("Failure can teach you what success never could.", "J.K. Rowling"),
        MotivationQuote("Invest in yourself; your knowledge keeps paying you back.", "Warren Buffett"),
        MotivationQuote("When something matters enough, keep working through the obstacles.", "Elon Musk"),
        MotivationQuote("Stay curious and keep learning in a changing world.", "Sundar Pichai"),
        MotivationQuote("Talent needs discipline and hard work to reach its potential.", "Cristiano Ronaldo"),
        MotivationQuote("Stay focused on improving rather than seeking attention.", "Lionel Messi"),
        MotivationQuote("Respect the process and let consistent practice shape your performance.", "Sachin Tendulkar"),
        MotivationQuote("An investment in knowledge brings lasting value.", "Benjamin Franklin"),
        MotivationQuote("Great discoveries are built on the work of others.", "Isaac Newton"),
        MotivationQuote("Stay curious about the enormous possibilities of the universe.", "Carl Sagan"),
        MotivationQuote("Absorb useful knowledge, adapt it and make it your own.", "Bruce Lee"),
        MotivationQuote("Strength begins when you trust your ability to rise above difficulties.", "Swami Vivekananda"),
        MotivationQuote("Your actions should reflect the values you want the world to follow.", "Mahatma Gandhi"),
        MotivationQuote("Do what is right, even when nobody is watching.", "Marcus Aurelius"),
        MotivationQuote("Wonder about the universe, and never let your curiosity become small.", "Carl Sagan"),
        MotivationQuote("Time is valuable; spend it on things that make your life meaningful.", "Seneca"),
        MotivationQuote("Don't count the days; make every day count toward your dream.", "Muhammad Ali"),
        MotivationQuote("Your limits are often further away than you imagine.", "Usain Bolt"),
        MotivationQuote("Let your discipline speak louder than your talent.", "Cristiano Ronaldo"),
        MotivationQuote("Your time is limited; make your work meaningful.", "Steve Jobs"),
        MotivationQuote("Arise, awaken your strength, and refuse to give up before your goal.", "Swami Vivekananda"),
        MotivationQuote("It always seems impossible until determined people make it happen.", "Nelson Mandela"),
        MotivationQuote("Keep trying; every failed attempt can teach you a better way.", "Thomas Edison"),
        MotivationQuote("Your setbacks do not decide your future; your response does.", "J.K. Rowling"),
        MotivationQuote("Don't wait for perfect conditions; begin with what you have.", "Henry Ford"),
        MotivationQuote("Your past does not have to limit the person you become.", "Maya Angelou"),
        MotivationQuote("Take the chance, do the work, and have the courage to stand by your decisions.", "Ratan Tata")
    )

    @Volatile
    private var lastQuoteIndex = -1

    fun pickNextQuoteIndex(excludeIndex: Int = -1): Int {
        val total = quotes.size
        if (total <= 1) return 0
        val prev = if (excludeIndex >= 0) excludeIndex else lastQuoteIndex
        var next = Random.nextInt(total - if (prev >= 0) 1 else 0)
        if (prev >= 0 && next >= prev) {
            next = (next + 1) % total
        }
        lastQuoteIndex = next
        return next
    }
}
