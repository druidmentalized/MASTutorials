package enitties;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import static java.lang.IO.println;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Modules")
public class CourseModule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "module_id")
    private Integer id;

    @Column(nullable = false)
    private String name;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    public CourseModule(String name, Course course) {
        this.name = name;
        this.course = course;
    }

    public void describe() {
        println("This module will tell you about " + name);
    }
}
