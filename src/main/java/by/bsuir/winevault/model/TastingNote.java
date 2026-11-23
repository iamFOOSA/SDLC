package by.bsuir.winevault.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Органолептическая дегустационная заметка и персональная оценка.
 */
public class TastingNote {
    private LocalDate tastingDate;
    private int score;               // 1..100 (шкала Роберта Паркера)
    private String aromaProfile;     // Ароматический букет (ягоды, дуб, ваниль)
    private String palateProfile;    // Вкус, кислотность, танины
    private String sommelierComments;// Общие впечатления и гастрономическая сочетаемость

    public TastingNote() {
    }

    public TastingNote(LocalDate tastingDate, int score, String aromaProfile, String palateProfile, String sommelierComments) {
        if (score < 1 || score > 100) {
            throw new IllegalArgumentException("Critic score must be between 1 and 100");
        }
        this.tastingDate = Objects.requireNonNull(tastingDate, "Tasting date cannot be null");
        this.score = score;
        this.aromaProfile = aromaProfile;
        this.palateProfile = palateProfile;
        this.sommelierComments = sommelierComments;
    }

    public LocalDate getTastingDate() {
        return tastingDate;
    }

    public void setTastingDate(LocalDate tastingDate) {
        this.tastingDate = tastingDate;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        if (score < 1 || score > 100) {
            throw new IllegalArgumentException("Score must be between 1 and 100");
        }
        this.score = score;
    }

    public String getAromaProfile() {
        return aromaProfile;
    }

    public void setAromaProfile(String aromaProfile) {
        this.aromaProfile = aromaProfile;
    }

    public String getPalateProfile() {
        return palateProfile;
    }

    public void setPalateProfile(String palateProfile) {
        this.palateProfile = palateProfile;
    }

    public String getSommelierComments() {
        return sommelierComments;
    }

    public void setSommelierComments(String sommelierComments) {
        this.sommelierComments = sommelierComments;
    }
}
