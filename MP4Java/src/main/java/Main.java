import enitties.Material;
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


        session.getTransaction().commit();
    }
}

void testBasicRelationship() {
    try (var session = SessionProvider.getSession()) {
        session.beginTransaction();



        session.getTransaction().commit();
    }
}

void testInheritance() {
    try (var session = SessionProvider.getSession()) {
        session.beginTransaction();



        session.getTransaction().commit();
    }
}

void separator(String title) {
    println();
    println("============== " + title + " ==============");
    println();
}
