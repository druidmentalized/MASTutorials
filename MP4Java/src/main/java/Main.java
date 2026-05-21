import enitties.*;
import providers.SessionProvider;

import static java.lang.IO.println;

void main() {
    separator("Whatever Class");
    testWhateverClass();
    separator("Basic Relationship");
    testBasicRelationship();
    separator("Inheritance");
    testInheritance();
}

void testWhateverClass() {
    try (var session = SessionProvider.getSession()) {
        session.beginTransaction();

        session.persist(new Material("https://www.jetbrains.com/help/exposed"));

        session
            .createSelectionQuery("from Material b", Material.class)
            .getResultStream()
            .forEach(Material::study);

        session.getTransaction().commit();
    }
}

void testBasicRelationship() {
    try (var session = SessionProvider.getSession()) {
        session.beginTransaction();

        var course = new Course("Kotlin for Beginners");
        session.persist(course);
        session.persist(new CourseModule("Introduction", course));
        session.persist(new CourseModule("Kotlin DSL", course));

        session
            .createSelectionQuery("from Course c", Course.class)
            .getResultStream()
            .forEach(c -> {
               c.summarize();
               c.getModules().forEach(CourseModule::describe);
            });

            session.getTransaction().commit();
    }
}

void testInheritance() {
    try (var session = SessionProvider.getSession()) {
        session.beginTransaction();

        session.persist(new User("Dmitriy Barmuta"));
        session.persist(new Lecturer("Filip Kwiatkowski", "Computer Science"));

        session
            .createSelectionQuery("from User u", User.class)
            .getResultStream()
            .forEach(u -> {
                switch (u) {
                    case Lecturer l -> l.teach();
                    default -> u.greet();
                }
            });

        session.getTransaction().commit();
    }
}

void separator(String title) {
    println();
    println("============== " + title + " ==============");
    println();
}
