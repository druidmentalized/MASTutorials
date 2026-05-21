package enitties;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import lombok.extern.slf4j.Slf4j;

import static java.lang.IO.println;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Materials")
@Slf4j
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "module_id")
    private int id;

    @Column(nullable = false)
    private String url;

    public void study() {
        println("Study material at: " + url);
    }
}
