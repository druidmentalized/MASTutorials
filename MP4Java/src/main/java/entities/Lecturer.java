package entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static java.lang.IO.println;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Lecturers")
@PrimaryKeyJoinColumn(name = "user_id")
public class Lecturer extends User {
    @Column(nullable = false)
    private String specialization;

    public Lecturer(String name, String specialization) {
        super(name);
        this.specialization = specialization;
    }

    public void teach() {
        greet();
        println("I will teach you my favourite thing: " + specialization + "!");
    }
}
