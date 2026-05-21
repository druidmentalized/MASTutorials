package enitties;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

import static java.lang.IO.println;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "Courses")
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "course_id")
    private Integer id;

    @Column(nullable = false)
    private String title;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<CourseModule> modules;

    public Course(String title) {
        this.title = title;
    }

    public void summarize() {
        var moduleNames = modules.stream().map(CourseModule::getName).toList();
        println("This course is titled '" + title + "' and includes these modules: " + moduleNames);
    }
}
