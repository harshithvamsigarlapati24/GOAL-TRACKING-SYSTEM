package test;

import model.*;
import service.GoalTrackingService;
import java.time.LocalDate;

public class GoalSystemTest {
    public static void main(String[] args) {
        testGoalAndMilestoneProgress();
        testAutoGoalAchievementSync();
        testHabitLoggingAndCategoryAggregation();
        testInputValidation();
        System.out.println("ALL GOAL TRACKING TESTS PASSED (4/4).");
    }
    private static void testGoalAndMilestoneProgress() {
        GoalTrackingService svc = new GoalTrackingService(1, "Test Workspace", 80.0);
        UserProfile u = svc.addUser("Ananya", "ADMIN", "ananya@test.local");
        Goal g = svc.addGoal(u.getUserId(), "Cloud Certification", "Career", "High", LocalDate.of(2026,12,18));
        MilestoneItem m1 = svc.addMilestone(g.getGoalId(), "Core Modules", 40);
        MilestoneItem m2 = svc.addMilestone(g.getGoalId(), "Practice Exams", 60);
        assert svc.getGoalProgress(g.getGoalId()) == 0 : "Initial progress should be 0%";
        svc.toggleMilestone(m1.getMilestoneId());
        assert svc.getGoalProgress(g.getGoalId()) == 40 : "Weighted progress should be 40%";
        svc.toggleMilestone(m2.getMilestoneId());
        assert svc.getGoalProgress(g.getGoalId()) == 100 : "Full completion should be 100%";
        svc.toggleMilestone(m2.getMilestoneId());
        assert svc.getGoalProgress(g.getGoalId()) == 40 : "Reverting milestone should restore 40%";
    }
    private static void testAutoGoalAchievementSync() {
        GoalTrackingService svc = new GoalTrackingService(2, "Sync Workspace", 70);
        Goal g = svc.addGoal(null, "Read 2 Technical Books", "Learning", "Low", LocalDate.of(2026,12,25));
        MilestoneItem m1 = svc.addMilestone(g.getGoalId(), "Book 1", 50);
        MilestoneItem m2 = svc.addMilestone(g.getGoalId(), "Book 2", 50);
        assert "IN_PROGRESS".equals(g.getStatus()) : "Goal should start IN_PROGRESS";
        svc.toggleMilestone(m1.getMilestoneId()); svc.toggleMilestone(m2.getMilestoneId());
        assert "ACHIEVED".equals(g.getStatus()) : "Goal should auto-transition to ACHIEVED";
    }
    private static void testHabitLoggingAndCategoryAggregation() {
        GoalTrackingService svc = new GoalTrackingService(3, "Habit Workspace", 75);
        Goal g1 = svc.addGoal(null, "GATE Preparation", "Academics", "High", LocalDate.of(2027,1,15));
        Goal g2 = svc.addGoal(null, "Strength Training", "Fitness", "Medium", LocalDate.of(2027,1,30));
        svc.logHabit(g1.getGoalId(), "OS Revision", 60, LocalDate.of(2026,11,20));
        svc.logHabit(g1.getGoalId(), "CN Numericals", 45, LocalDate.of(2026,11,21));
        svc.logHabit(g2.getGoalId(), "Evening Gym", 50, LocalDate.of(2026,11,21));
        assert svc.getTotalHabitMinutes() == 155 : "Total habit minutes should be 155";
        assert svc.getMinutesByCategory().get("Academics") == 105 : "Academics minutes should be 105";
    }
    private static void testInputValidation() {
        GoalTrackingService svc = new GoalTrackingService(4, "Validation Workspace", 75);
        boolean blank = false;
        try { svc.addGoal(null, " ", "Personal", "Low", LocalDate.of(2026,12,10)); }
        catch (IllegalArgumentException ex) { blank = true; }
        assert blank : "Blank goal title should throw IllegalArgumentException";
        boolean badMinutes = false;
        Goal g = svc.addGoal(null, "Valid Goal", "Personal", "Low", LocalDate.of(2026,12,10));
        try { svc.logHabit(g.getGoalId(), "Invalid Session", -15, LocalDate.of(2026,11,25)); }
        catch (IllegalArgumentException ex) { badMinutes = true; }
        assert badMinutes : "Negative habit minutes should throw IllegalArgumentException";
    }
}
