package org.project

import org.project.abstractclass.EmailNotification
import org.project.abstractclass.SMSNotification
import org.project.dynamic.PremiumSubscription
import org.project.dynamic.Subscription
import org.project.dynamic.toPremium
import org.project.dynamic.toTrial
import org.project.multi.aspect.Course
import org.project.multi.aspect.availability.FreeCourse
import org.project.multi.aspect.availability.PaidCourse
import org.project.multi.aspect.place.LiveCourse
import org.project.multi.aspect.place.OnlineCourse
import org.project.multi.inheritance.QuizMaterial
import org.project.multi.inheritance.VideoMaterial
import org.project.multi.inheritance.VideoQuiz
import org.project.overlapping.InstructorRole
import org.project.overlapping.Person
import org.project.overlapping.StudentRole
import java.math.BigDecimal
import java.time.LocalDate
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

fun main() {
    separator("Abstract Class")
    showcaseAbstractClass()
    separator("Overlapping")
    showcaseOverlapping()
    separator("Multi-Inheritance")
    showcaseMultiInheritance()
    separator("Multi-Aspect")
    showcaseMultiAspect()
    separator("Dynamic")
    showcaseDynamic()
}

fun showcaseAbstractClass() {
    val email = EmailNotification("s29871@pjwstk.edu.pl", "This is rea-a-aly important message.")
    val sms = SMSNotification("123456789", "This message is just activation code.")

    val notifications = listOf(email, sms)
    notifications.forEach { println(it.send()) }
}

fun showcaseOverlapping() {
    val instructor = Person("Dmitriy", instructorRole = InstructorRole("Astrophysics"))
    val student = Person("Danyil", studentRole = StudentRole("Making money"))
    val instructorAndStudent = Person(
        "Filip",
        studentRole = StudentRole("Becoming better"),
        instructorRole = InstructorRole("Informatics")
    )

    println(instructor)
    println(student)
    println(instructorAndStudent)
}

fun showcaseMultiInheritance() {
    val videoMaterial = VideoMaterial("Programming", 20.minutes)
    println(videoMaterial)
    videoMaterial.info()
    videoMaterial.play()

    val quizMaterial = QuizMaterial("Programming", 67.0)
    println(quizMaterial)
    quizMaterial.info()
    println(quizMaterial.evaluate())

    val videoQuiz = VideoQuiz("Video Quiz", 15.minutes + 25.seconds, 69.0, true)
    println(videoQuiz)
    videoQuiz.info()
    videoQuiz.play()
    println(videoQuiz.evaluate())

}

fun showcaseMultiAspect() {
    val freeLiveCourse = Course(
        "Gardening for the Handyman",
        availability = FreeCourse("Polish Gardeners Association"),
        place = LiveCourse("Krakowskie Przedmieście 48/50, 00-071 Warszawa")
    )

    val freeOnlineCourse = Course(
        "Cryptocurrencies for still non-scammed",
        availability = FreeCourse("Binance"),
        place = OnlineCourse("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
    )

    val paidLiveCourse = Course(
        "F1 Racing Essentials with Hands-On Practice",
        availability = PaidCourse(BigDecimal(16000)),
        place = LiveCourse("Autodromo Nazionale Monza, Italy")
    )

    val paidOnlineCourse = Course(
        "AWS Bedrock in deep",
        availability = PaidCourse(BigDecimal(1200)),
        place = OnlineCourse("https://www.udemy.com/course/aws-bedrock-in-deep/")
    )

    println(freeLiveCourse)
    println(freeOnlineCourse)
    println(paidLiveCourse)
    println(paidOnlineCourse)
}

fun showcaseDynamic() {
    var subscription: Subscription = PremiumSubscription()
    println(subscription.describe())

    subscription = subscription.toTrial(LocalDate.now().plusDays(7))
    println(subscription.describe())

    subscription = subscription.toPremium(22)
    println(subscription.describe())
}

fun separator(title: String) {
    println()

    println("============== $title ==============")

    println()
}
