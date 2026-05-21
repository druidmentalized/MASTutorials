package providers;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class SessionProvider {
    private SessionProvider() {}

    private static SessionFactory sf;

    public static Session getSession() {
        if (sf == null) sf = new Configuration().configure().buildSessionFactory();
        return sf.openSession();
    }
}
