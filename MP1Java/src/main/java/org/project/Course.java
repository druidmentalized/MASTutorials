package org.project;

import lombok.*;
import org.jspecify.annotations.NonNull;

import java.io.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@EqualsAndHashCode(of = {"title", "createdAt"})
@Getter
public class Course implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private static final Set<Course> allCourses = new HashSet<>();

    private static final int MAX_TITLE_LENGTH = 100;

    @lombok.NonNull private String title;
    @Setter @lombok.NonNull private BigDecimal price;
    @Setter private String materialsUrl;

    private final LocalDateTime createdAt;
    private final List<String> categories = new ArrayList<>();

    private final Course precedingCourse;
    private final List<Course> followingCourses = new ArrayList<>();

    public boolean isFree() {
        return price.compareTo(BigDecimal.ZERO) == 0;
    }

    {
        allCourses.add(this);
    }

    private static String validateTitle(String title) {
        if (title.length() > MAX_TITLE_LENGTH) throw new IllegalArgumentException("Title too long. Maximum length is " + MAX_TITLE_LENGTH);
        return title;
    }

    private static BigDecimal validatePrice(BigDecimal price) {
        if (price.compareTo(BigDecimal.ZERO) < 0) throw new IllegalArgumentException("Price cannot be negative");
        return price;
    }

    private static List<String> validateCategories(List<String> categories) {
        if (categories.isEmpty()) throw new IllegalArgumentException("At least one category is required");
        return categories;
    }

    private Course(@NonNull @lombok.NonNull String title,
                   @NonNull @lombok.NonNull BigDecimal price,
                   @NonNull @lombok.NonNull List<String> categories,
                   LocalDateTime createdAt,
                   String materialsUrl,
                   Course precedingCourse) {
        this.title = validateTitle(title);
        this.price = validatePrice(price);
        this.categories.addAll(validateCategories(categories));
        this.createdAt = createdAt;
        this.materialsUrl = materialsUrl;
        this.precedingCourse = precedingCourse;
    }

    public Course(@NonNull @lombok.NonNull String title,
                  @NonNull @lombok.NonNull BigDecimal price,
                  @NonNull @lombok.NonNull List<String> categories) {
        this(title, price, categories, LocalDateTime.now(), null, null);
    }

    public static @NonNull Course createNext(@NonNull @lombok.NonNull String title,
                                             @NonNull @lombok.NonNull BigDecimal price,
                                             @NonNull @lombok.NonNull Course preceding) {
        return createNext(title, price, preceding, null);
    }

    public static @NonNull Course createNext(@NonNull @lombok.NonNull String title,
                                             @NonNull @lombok.NonNull BigDecimal price,
                                             @NonNull @lombok.NonNull Course preceding,
                                             String materialsUrl) {
        return createNext(title, price, List.of(), preceding, materialsUrl);
    }

    public static @NonNull Course createNext(@NonNull @lombok.NonNull String title,
                                             @NonNull @lombok.NonNull BigDecimal price,
                                             @NonNull @lombok.NonNull List<String> additionalCategories,
                                             @NonNull @lombok.NonNull Course preceding,
                                             String materialsUrl) {
        var categories = new ArrayList<>(List.copyOf(preceding.categories));
        categories.addAll(additionalCategories);

        var next = new Course(title, price, categories, LocalDateTime.now(), materialsUrl, preceding);
        preceding.followingCourses.add(next);

        return next;
    }

    @SneakyThrows
    public static void saveExtent(String filename) {
        try (var oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(allCourses);
        }
    }

    @SuppressWarnings("unchecked")
    @SneakyThrows
    public static void loadExtent(String filename) {
        try (var ois = new ObjectInputStream(new FileInputStream(filename))) {
            var loaded = (Set<Course>) ois.readObject();
            allCourses.clear();
            allCourses.addAll(loaded);
        }
    }

    @Override
    public String toString() {
        return String.format("Course{title='%s', categories=%s, createdAt=%s, price=%s, materialsUrl=%s, precedingCourse=%s}",
            title,  categories, createdAt,
            isFree() ? "free" : price,
            getMaterialsUrl().orElse("none"),
            getPrecedingCourse().map(c -> c.title).orElse("none"));
    }

    public Optional<String> getMaterialsUrl() {
        return Optional.ofNullable(materialsUrl);
    }

    public Optional<Course> getPrecedingCourse() {
        return Optional.ofNullable(precedingCourse);
    }

    public static List<Course> getExtent() {
        return List.copyOf(allCourses);
    }

    public void setTitle(@NonNull @lombok.NonNull String title) {
        this.title = validateTitle(title);
    }
}
