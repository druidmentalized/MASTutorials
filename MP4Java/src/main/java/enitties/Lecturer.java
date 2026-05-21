package enitties;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import static java.lang.IO.println;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Slf4j
@Entity
public class Lecturer extends User {
    @Column(unique = true)
    private String specialization;

    public void teach() {
        greet();
        println("I will teach you my favourite thing: " + specialization + "!");
    }
}
